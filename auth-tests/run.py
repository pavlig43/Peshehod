"""Collect only allowlisted test metadata. Raw runner output may contain credentials."""
import json
import os
import re
import subprocess
import sys
import time
from xml.etree import ElementTree as ET

import device
import mail
from local import ROOT, deno, status

names = dict(enumerate([
    "Новый VK ID", "Повторный вход VK", "Другой VK ID", "Потеря ответа VK",
    "Ошибка привязки", "Отказ VK", "Тайм-аут VK", "Ошибка создания ссылки",
    "Восстановление сессии", "Обновление токена", "Запуск без сети", "Возврат сети",
    "Повтор после HTTP 500", "Отказ обновления", "Выход без сети", "Перезапуск после выхода",
    "Смена аккаунта", "Регистрация по почте", "Повторный вход по почте", "Повторное открытие ссылки",
    "Просроченная ссылка", "Два письма", "Обрыв обмена PKCE", "Возврат после остановки процесса",
], 1))
for i, label in enumerate(["Вход гостя", "Временный сбой", "Потеря сессии", "Выход из профиля",
                           "Назад после выхода", "Назад в гостевом режиме"], 1):
    names[f"Н{i}"] = label
for provider in ("Google", "VK"):
    for i, label in enumerate(["Повторный вход", "Отмена", "Сбой сети", "Остановка процесса"], 1):
        names[f"{provider} Р{i}"] = label

PASS, FAIL, BLOCKED, SKIP = "пройден", "ошибка", "заблокирован", "не запускался"
results = {k: (SKIP, 0, "Вне выбранной группы") for k in names}
directory = ROOT / "build/reports/auth"
directory.mkdir(parents=True, exist_ok=True)


def save():
    suite = ET.Element("testsuite", name="Auth", tests=str(len(results)))
    lines = ["# Проверки входа", "", "| № | Сценарий | Итог | Секунды | Причина |", "|---|---|---|---:|---|"]
    for k, (state, seconds, reason) in results.items():
        lines.append(f"| {k} | {names[k]} | {state} | {seconds:.3f} | {reason} |")
        case = ET.SubElement(suite, "testcase", classname="Auth", name=f"{k} {names[k]}", time=f"{seconds:.3f}")
        if state != PASS:
            ET.SubElement(case, "failure" if state == FAIL else "skipped", message=state + " — " + reason)
    states = [r[0] for r in results.values()]
    suite.set("failures", str(states.count(FAIL)))
    suite.set("skipped", str(states.count(SKIP) + states.count(BLOCKED)))
    ET.ElementTree(suite).write(directory / "TEST-Auth.xml", encoding="utf-8", xml_declaration=True)
    summary = ", ".join(f"{s} {states.count(s)}" for s in (PASS, FAIL, BLOCKED, SKIP))
    lines.insert(1, "\n" + summary)
    (directory / "results.md").write_text("\n".join(lines) + "\n", encoding="utf-8")
    return summary


def record(k, state, seconds, reason=""):
    results[k] = state, seconds, reason
    print(k, names[k], state, reason)
    save()


def execute(k, action):
    start = time.monotonic()
    try:
        action()
    except mail.MailLimit as error:
        record(k, BLOCKED, time.monotonic() - start, str(error))
        return str(error)
    except device.Blocked as error:
        state, reason = BLOCKED, str(error)
    except AssertionError as error:
        state, reason = FAIL, str(error)
    except Exception as error:
        state, reason = FAIL, type(error).__name__
    else:
        state, reason = PASS, ""
    record(k, state, time.monotonic() - start, reason)


def email(n):
    if n != 24:
        mail.scenario(n)
    if n in (21, 23, 24):
        device.android_mail(n)


def host():
    for module in ("data/network", "feature/main", "composeApp"):
        for file in (ROOT / module / "build/test-results/testAndroidHostTest").glob("TEST-*.xml"):
            for case in ET.parse(file).iter("testcase"):
                match = re.match(r"([sn])(\d+)_", case.get("name"))
                if match:
                    k = int(match[2]) if match[1] == "s" else "Н" + match[2]
                    failed = len(case) > 0
                    record(k, FAIL if failed else PASS, float(case.get("time")),
                           "См. отчёт Gradle " + module if failed else "")


def vk():
    info = status()
    env = dict(os.environ, DB_URL=info["DB_URL"], SUPABASE_URL=info["API_URL"], VK_CLIENT_ID="1",
               SUPABASE_SECRET_KEY=info["SECRET_KEY"], SUPABASE_PUBLISHABLE_KEY=info["PUBLISHABLE_KEY"])
    folder = ROOT / "supabase/functions/vk-auth"
    result = subprocess.run([deno(), "test", "--no-lock", "--reporter=junit", "--allow-env",
                             "--allow-net=127.0.0.1:54321,127.0.0.1:54322", "index_test.ts"],
                            cwd=folder, env=env, capture_output=True, timeout=180)
    for case in ET.fromstring(result.stdout).iter("testcase"):
        k = int(case.get("name").removeprefix("vk"))
        failed = case.find("failure") is not None or case.find("error") is not None
        record(k, FAIL if failed else PASS, float(case.get("time")), "Сбой Deno Test vk" + str(k) if failed else "")
    if result.returncode and all(results[k][0] == PASS for k in range(1, 9)):
        raise RuntimeError("Deno Test")


def main(suite):
    basic = suite in ("main", "all")
    social = suite in ("social", "all")
    for i, key in enumerate(names):
        if basic and i < 30 or social and i >= 30:
            results[key] = SKIP, 0, "Ожидает запуска"
    save()
    if basic:
        host()
        try:
            vk()
        except Exception as error:
            for n in range(1, 9):
                record(n, FAIL, 0, "Deno Test — " + type(error).__name__)
        limit = None
        for n in (18, 19, 20, 22):
            if limit:
                record(n, BLOCKED, 0, limit)
            else:
                limit = execute(n, lambda: email(n))
    try:
        device.prepare()
    except Exception as error:
        reason = str(error) if isinstance(error, device.Blocked) else "Pixel 9 — " + type(error).__name__
        for key, (state, _, why) in results.items():
            if state == SKIP and why == "Ожидает запуска":
                record(key, BLOCKED, 0, reason)
    else:
        if basic:
            for n in (21, 23, 24):
                if limit:
                    record(n, BLOCKED, 0, limit)
                else:
                    limit = execute(n, lambda: email(n))
        if social:
            for provider in ("Google", "VK"):
                for n in range(1, 5):
                    execute(f"{provider} Р{n}", lambda: device.social(provider.lower(), n))
    print(save(), directory / "results.md")
    return int(any(state in (FAIL, BLOCKED) or reason == "Ожидает запуска"
                   for state, _, reason in results.values()))


if __name__ == "__main__":
    sys.exit(main(sys.argv[1]))
