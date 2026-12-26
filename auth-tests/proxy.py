from contextlib import contextmanager
from http.client import HTTPConnection
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from threading import Thread
from urllib.parse import parse_qs, urlsplit


def matches(path, target):
    if not target:
        return False
    # The SDK can add redirect_to or other options to a token request.
    actual, expected = urlsplit(path), urlsplit(target)
    params = parse_qs(actual.query)
    return actual.path == expected.path and all(
        params.get(k) == values for k, values in parse_qs(expected.query).items()
    )


class Handler(BaseHTTPRequestHandler):
    def log_message(self, *args):
        pass

    def forward(self):
        body = self.rfile.read(int(self.headers.get("Content-Length", 0)))
        if self.command == "POST" and matches(self.path, self.server.target):
            self.server.dropped = True
            self.close_connection = True
            return
        conn = HTTPConnection("127.0.0.1", 54321, timeout=20)
        try:
            conn.request(self.command, self.path, body, dict(self.headers))
            response = conn.getresponse()
            content = response.read()
            self.send_response(response.status)
            for name, value in response.getheaders():
                if name.lower() not in ("transfer-encoding", "connection", "content-length"):
                    self.send_header(name, value)
            self.send_header("Content-Length", str(len(content)))
            self.end_headers()
            self.wfile.write(content)
        finally:
            conn.close()

    do_GET = do_POST = do_PUT = do_DELETE = forward


@contextmanager
def disconnect(target):
    with ThreadingHTTPServer(("127.0.0.1", 0), Handler) as proxy:
        proxy.target = target
        proxy.dropped = False
        thread = Thread(target=proxy.serve_forever, daemon=True)
        thread.start()
        try:
            yield proxy
        finally:
            proxy.shutdown()
            thread.join()
