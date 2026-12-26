"""Windows helpers for the local Peshehod test environment."""
import base64
import hashlib
import io
import json
from pathlib import Path
import shutil
import subprocess
import tarfile
from urllib.request import urlopen

ROOT = Path(__file__).resolve().parents[1]
BUILD = ROOT / "build" / "auth-tests"
API = "http://127.0.0.1:54321"
MAIL = "http://127.0.0.1:54324"


def run(*cmd, timeout=120, **kwargs):
    return subprocess.run(cmd, timeout=timeout, capture_output=True, check=True,
                          encoding="utf-8", errors="replace", **kwargs).stdout.strip()


def status():
    info = json.loads(run("supabase", "status", "-o", "json"))
    if info["API_URL"] != API or info["MAILPIT_URL"] != MAIL:
        raise RuntimeError("Expected local Supabase")
    return info


def deno():
    if installed := shutil.which("deno"):
        return installed
    binary = BUILD / "deno.exe"
    if not binary.exists():
        BUILD.mkdir(parents=True, exist_ok=True)
        url = "https://registry.npmjs.org/@deno/win32-x64/-/win32-x64-2.9.10.tgz"
        with urlopen(url, timeout=90) as response:
            archive = response.read()
        expected = "MNLQPWNm4DgeMOUIswIfBT5oyIhQJsMvlvYR6ARQ7t6Bv9EQXLc8X9iFTJ14fP13zbeTrMntCAHm0CebMZRF9w=="
        if hashlib.sha512(archive).digest() != base64.b64decode(expected):
            raise RuntimeError("Deno checksum mismatch")
        with tarfile.open(fileobj=io.BytesIO(archive)) as tar:
            binary.write_bytes(tar.extractfile("package/deno.exe").read())
    return str(binary)


if __name__ == "__main__":
    try:
        info = status()
    except subprocess.CalledProcessError:
        run("pwsh", "-NoProfile", "-File", "start-local.ps1", "-SkipAdb", timeout=360)
        info = status()
    key = ROOT / "supabase/.temp/publishable-key"
    if not key.exists() or key.read_text().strip() != info["PUBLISHABLE_KEY"]:
        key.write_text(info["PUBLISHABLE_KEY"], encoding="ascii")
