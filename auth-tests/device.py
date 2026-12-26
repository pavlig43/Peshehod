"""Drive the installed local variant. No adb command can target a physical device."""
from contextlib import contextmanager, nullcontext
import json
import re
import shlex
import subprocess
from threading import Timer
import time
from xml.etree import ElementTree as ET

import mail
from local import ROOT, run
from mail import require
from proxy import disconnect

APP = "ru.pavlig43.peshehod.local"
MAIN = APP + "/ru.pavlig43.peshehod.MainActivity"
APK = ROOT / "androidApp/build/outputs/apk"


class Blocked(Exception):
    pass


def pixel():
    for serial in re.findall(r"^(emulator-\d+)\s+device\b", run("adb", "devices"), re.M):
        if run("adb", "-s", serial, "emu", "avd", "name").splitlines()[0] == "Pixel_9":
            return serial


def adb(*args, **kwargs):
    return run("adb", "-s", serial, *args, **kwargs)


def shell(*args, **kwargs):
    return adb("shell", *args, **kwargs)


def prepare():
    global serial
    serial = pixel()
    if not serial:
        run("android", "emulator", "start", "Pixel_9", timeout=330)
        serial = pixel()
    if not serial or shell("getprop", "sys.boot_completed") != "1":
        raise Blocked("Pixel 9 недоступен")
    if shell("pm", "list", "packages", APP) and user():
        raise Blocked("В приложении уже есть сеанс. Сохранили его")
    for file in ("local/androidApp-local.apk", "androidTest/local/androidApp-local-androidTest.apk"):
        require("Success" in adb("install", "-r", str(APK / file)), "Не удалось установить local")
    adb("reverse", "tcp:54321", "tcp:54321")


def user():
    prefs = "shared_prefs/" + APP + "_preferences.xml"
    xml = shell("run-as", APP, "sh", "-c", shlex.quote(f"if test -f {prefs}; then cat {prefs}; fi"))
    if xml:
        value = ET.fromstring(xml).findtext("string[@name='sb-127-0-0-1:54321-session']")
        if value:
            return json.loads(value)["user"]["id"]


def pid():
    try:
        return shell("pidof", APP)
    except subprocess.CalledProcessError:
        return ""


def wait(predicate, reason, timeout=15):
    end = time.monotonic() + timeout
    while time.monotonic() < end:
        result = predicate()
        if result:
            return result
        time.sleep(.2)
    raise AssertionError(reason)


def tree():
    xml = adb("exec-out", "uiautomator", "dump", "/dev/tty")
    if "</hierarchy>" in xml:
        return list(ET.fromstring(xml[:xml.index("</hierarchy>") + 12]).iter("node"))
    return []


def find(*labels, cls=None, timeout=12):
    def match():
        return next((n.attrib for n in tree() if n.get("package") == APP and
                     (not labels or n.get("text") in labels) and
                     (not cls or n.get("class") == "android.widget." + cls)), None)
    return wait(match, "Нет элемента " + (labels[0] if labels else cls), timeout)


def tap(node):
    x, y, right, bottom = map(int, re.findall(r"\d+", node["bounds"]))
    shell("input", "tap", str((x + right) // 2), str((y + bottom) // 2))


def logout(expected):
    require(user() == expected, "Неожиданный пользователь перед выходом")
    shell("am", "start", "-n", MAIN)
    tap(find("Profile", "Профиль"))
    # DraftProfile has a single, unlabelled button.
    tap(find(cls="Button"))
    find("Sign in", "Войти")
    require(not user(), "Сессия не удалена")


@contextmanager
def interrupt(target):
    with disconnect(target) as proxy:
        adb("reverse", "tcp:54321", "tcp:" + str(proxy.server_port))
        try:
            yield proxy
        finally:
            adb("reverse", "tcp:54321", "tcp:54321")


def open_link(redirect):
    # Keep the callback out of command lines, logs and test reports.
    command = "am start -W -a android.intent.action.VIEW -d " + shlex.quote(redirect) + " " + APP
    shell("sh", input=command + "\n")


def stop_background():
    process = pid()
    require(process.isdecimal(), "Нет процесса приложения")
    shell("run-as", APP, "kill", "-9", process)
    wait(lambda: not pid(), "Процесс остался в памяти", 4)
    return process


def android_mail(number):
    if user():
        raise Blocked("В приложении уже есть сеанс")
    with mail.mailbox() as address:
        expected = None

        def send():
            nonlocal expected
            before = {m["ID"] for m in mail.inbox(address)}
            mail.age(address)
            shell("am", "force-stop", APP)
            shell("am", "start", "-n", MAIN)
            field = find(cls="EditText")
            tap(field)
            shell("input", "text", address)
            shell("input", "keyevent", "BACK")
            tap(find("Sign in", "Войти"))
            link = mail.letter(address, before, expected is not None and number != 21)
            expected = expected or mail.owner(address)
            require(expected, "Не создан пользователь Android")
            return link

        def verify(link, cold=False):
            shell("input", "keyevent", "HOME")
            previous = stop_background() if cold else pid()
            open_link(mail.callback(link))
            wait(lambda: user() == expected, "Нет ожидаемой сессии Android")
            require(mail.sessions(address) == 1, "Лишняя сессия Android")
            require(bool(previous and pid()) and (pid() != previous) == cold, "Неверный процесс Android")
            logout(expected)

        try:
            if number != 23:
                link = send()
            if number == 24:
                verify(link, cold=True)
            elif number == 21:
                mail.age(address, expired=True)
                open_link(mail.callback(link, expired=True))
                find("This link is invalid or has expired. Request a new one.",
                     "Ссылка неверна или устарела. Запросите новую.", timeout=5)
            elif number == 23:
                with interrupt("/auth/v1/token?grant_type=pkce") as proxy:
                    redirect = mail.callback(send())
                    open_link(redirect)
                    find("Network connection error", "Ошибка сетевого подключения", timeout=7)
                    require(proxy.dropped, "Не перехвачен обмен PKCE")
            require(not user() and not mail.sessions(address), "Сессия после отказа или выхода")
            verify(send())
        finally:
            if expected and user() == expected:
                logout(expected)


def social(provider, number):
    if user():
        raise Blocked("В приложении уже есть сеанс")
    method = provider + str(number)
    component = APP + ".test/androidx.test.runner.AndroidJUnitRunner"
    test = "ru.pavlig43.peshehod.SocialAuthTest#" + method
    target = "/functions/v1/vk-auth" if provider == "vk" else "/auth/v1/token?grant_type=id_token"
    reasons = {
        "confirmation": "Провайдер требует подтверждение",
        "chooser": "Нет доступного окна выбора аккаунта",
        "multiple": "Несколько аккаунтов, выбор неоднозначен",
        "occupied": "Приложение уже авторизовано",
        "automatic": "Провайдер вошёл без окна выбора",
    }

    def users():
        return set(mail.query("select id from auth.users").splitlines())

    before = users()
    with interrupt(target) if number == 3 else nullcontext() as proxy:
        with subprocess.Popen(["adb", "-s", serial, "shell", "am", "instrument", "-w", "-r",
                               "-e", "class", test, component], stdout=subprocess.PIPE,
                              stderr=subprocess.STDOUT, text=True, encoding="utf-8", errors="replace") as process:
            timer = Timer(110, process.kill)
            timer.start()
            ok = False
            blocked = None
            previous = None
            try:
                for line in process.stdout:
                    if "INSTRUMENTATION_STATUS_CODE: 0" in line:
                        ok = True
                    if "INSTRUMENTATION_STATUS: authStage=" not in line:
                        continue
                    stage = line.strip().split("=")[-1]
                    if stage == "retry" and proxy and proxy.dropped:
                        proxy.target = None
                    elif stage == "external" and number == 4:
                        previous = stop_background()
                    elif stage in reasons:
                        blocked = reasons[stage]
            finally:
                timer.cancel()
    if blocked:
        shell("input", "keyevent", "HOME")
        raise Blocked(blocked)
    if number == 4:
        require(previous, "Не дождались окна провайдера")
        shell("input", "keyevent", "BACK")
        shell("am", "start", "-n", MAIN)
        find("Sign in with Google", "Войти через Google")
        require(pid() and previous != pid() and not user(), "Не удалось вернуться к форме")
        tap(find(cls="EditText"))
        require(find(cls="EditText")["focused"] == "true", "Форма недоступна")
        shell("input", "keyevent", "BACK")
    else:
        require(ok, "Сбой AndroidJUnitRunner в " + method)
    if proxy:
        require(proxy.dropped, "Не перехвачен запрос входа")
    after = users()
    require(before <= after, "Исчез существующий пользователь")
    require(len(after - before) <= (1 if number in (1, 3) else 0), "Лишние пользователи")
    require(not user(), "После теста осталась сессия")
