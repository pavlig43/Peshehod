import base64
import hashlib
import html
import json
import re
import secrets
import time
import uuid
from contextlib import contextmanager
from http.client import HTTPConnection, RemoteDisconnected
from urllib.parse import parse_qs, urlsplit

from local import API, MAIL, run, status

CALLBACK = "ru.pavlig43.peshehod.local://auth"


class MailLimit(Exception):
    pass


def require(condition, reason):
    if not condition:
        raise AssertionError(reason)


def query(statement):
    return run("docker", "exec", "-i", "supabase_db_peshehod", "psql", "-U", "postgres",
               "-XAtq", "-v", "ON_ERROR_STOP=1", input=statement)


def request(url, data=None, key=None, token=None, method=None, port=None):
    parts = urlsplit(url)
    require(parts.scheme == "http" and parts.netloc in (urlsplit(API).netloc, urlsplit(MAIL).netloc),
            "Ожидался локальный адрес")
    conn = HTTPConnection("127.0.0.1", port or parts.port, timeout=12)
    headers = {"Content-Type": "application/json"}
    if key:
        headers["apikey"] = key
    if token:
        headers["Authorization"] = "Bearer " + token
    try:
        path = parts.path + ("?" + parts.query if parts.query else "")
        conn.request(method or ("POST" if data is not None else "GET"), path,
                     None if data is None else json.dumps(data), headers)
        response = conn.getresponse()
        body = response.read()
        if response.status in (302, 303):
            link = response.getheader("Location")
            require(link.split("?")[0].split("#")[0] == CALLBACK, "Чужой адрес возврата")
            return link
        if parts.path == "/auth/v1/otp" and response.status == 429:
            if json.loads(body).get("error_code") == "over_email_send_rate_limit":
                raise MailLimit("Исчерпан часовой лимит писем Supabase Auth")
        require(200 <= response.status < 300, f"{parts.path} HTTP {response.status}")
        return json.loads(body) if body and method != "DELETE" else None
    finally:
        conn.close()


@contextmanager
def mailbox():
    address = "auth" + uuid.uuid4().hex + "@peshehod.test"
    require(not owner(address), "Адрес уже занят")
    try:
        yield address
    finally:
        try:
            messages = inbox(address)
            if messages:
                request(MAIL + "/api/v1/messages", {"IDs": [m["ID"] for m in messages]}, method="DELETE")
                require(not inbox(address), "Письмо осталось в Mailpit")
        finally:
            query(f"delete from auth.users where email='{address}'")
            require(not owner(address), "Тестовый аккаунт остался в БД")


def owner(address):
    return query(f"select id from auth.users where email='{address}'")


def sessions(address):
    return int(query("select count(*) from auth.sessions s join auth.users u on s.user_id=u.id "
                     f"where u.email='{address}'"))


def age(address, expired=False):
    interval = "2 days" if expired else "2 minutes"
    query(f"update auth.users set confirmation_sent_at=now()-interval '{interval}', "
          f"recovery_sent_at=now()-interval '{interval}' where email='{address}'")


def inbox(address):
    result = request(MAIL + "/api/v1/search?query=to:" + address)
    return [m for m in result["messages"] if [a["Address"] for a in m["To"]] == [address]]


def letter(address, before, registered):
    for _ in range(60):
        new = [m for m in inbox(address) if m["ID"] not in before]
        if new:
            message, = new
            expected = "ссылка для входа" if registered else "подтверждение почты"
            require(expected in message["Subject"], "Неверный шаблон письма")
            body = request(MAIL + "/api/v1/message/" + message["ID"])["HTML"]
            link = html.unescape(re.search(r'href="([^"]+)"', body)[1])
            require(link.startswith(API + "/auth/v1/verify?"), "Неверная ссылка в письме")
            return link
        time.sleep(.2)
    raise AssertionError("Письмо не пришло")


def callback(link, expired=False):
    redirect = request(link)
    parts = urlsplit(redirect)
    args = parse_qs(parts.query) | parse_qs(parts.fragment)
    if expired:
        require(args.get("error_code") == ["otp_expired"] and "code" not in args, "Нет otp_expired")
    else:
        require(args.get("code"), "Нет кода PKCE")
    return redirect


def scenario(number):
    key = status()["PUBLISHABLE_KEY"]
    with mailbox() as address:
        def send(registered=True):
            age(address)
            before = {m["ID"] for m in inbox(address)}
            verifier = secrets.token_urlsafe(48)
            challenge = base64.urlsafe_b64encode(hashlib.sha256(verifier.encode()).digest()).decode().rstrip("=")
            request(API + "/auth/v1/otp?redirect_to=" + CALLBACK, {
                "email": address, "create_user": True,
                "code_challenge": challenge, "code_challenge_method": "s256",
            }, key)
            return letter(address, before, registered), verifier

        def login(pair, port=None):
            link, verifier = pair
            code = parse_qs(urlsplit(callback(link)).query)["code"][0]
            session = request(API + "/auth/v1/token?grant_type=pkce",
                              {"auth_code": code, "code_verifier": verifier}, key, port=port)
            require(session["user"]["id"] == expected and sessions(address) == 1, "Чужая или лишняя сессия")
            request(API + "/auth/v1/logout?scope=local", {}, key, session["access_token"])
            require(sessions(address) == 0, "Сессия сохранилась после выхода")

        first = send(False)
        expected = owner(address)
        require(expected, "Нет записи Auth")
        login(first)
        if number == 18:
            return
        if number == 20:
            callback(first[0], expired=True)
        if number == 21:
            old = send()
            age(address, expired=True)
            callback(old[0], expired=True)
        if number == 22:
            old, latest = send(), send()
            callback(old[0], expired=True)
            login(latest)
            send()  # Control: open only the second message.
        if number == 23:
            from proxy import disconnect
            with disconnect("/auth/v1/token?grant_type=pkce") as proxy:
                try:
                    login(send(), proxy.server_port)
                except RemoteDisconnected:
                    require(proxy.dropped, "Сбой произошёл до обмена")
                else:
                    raise AssertionError("Обмен прошёл без сети")
        require(sessions(address) == 0, "Лишняя сессия")
        login(send())
