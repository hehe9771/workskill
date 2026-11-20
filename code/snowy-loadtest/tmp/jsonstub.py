import json
from http.server import BaseHTTPRequestHandler, HTTPServer

class H(BaseHTTPRequestHandler):
    def _send(self):
        body = {"code": 200, "msg": "ok", "data": {}}
        if "doLogin" in self.path:
            try:
                n = int(self.headers.get("Content-Length") or 0)
                raw = self.rfile.read(n) if n else b"{}"
                req = json.loads(raw or b"{}")
                acct = req.get("account", "?")
            except Exception:
                acct = "?"
            with open("/tmp/acct.log", "a") as f:
                f.write(acct + "\n")
            body["data"] = "tok-" + acct
        elif "clientPage" in self.path:
            body["data"] = {"records": [{"id": 123}], "total": 1}
        elif "trial" in self.path:
            body["data"] = {"requestNo": "req-test", "serviceFee": 0, "actualMoney": 100, "available": 50000000}
        raw = json.dumps(body).encode()
        self.send_response(200)
        self.send_header("Content-Type", "application/json")
        self.send_header("Content-Length", str(len(raw)))
        self.end_headers()
        self.wfile.write(raw)
    do_GET = _send
    do_POST = _send
    def log_message(self, *a):
        pass

HTTPServer(("0.0.0.0", 8081), H).serve_forever()
