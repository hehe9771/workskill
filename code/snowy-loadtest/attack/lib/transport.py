#!/usr/bin/env python3
"""attack/lib/transport.py — controller ↔ agent 的两种同构通道。

  * LocalChannel：本地子进程管道（单机运行 + 全部自检用例，无需 SSH）
  * SSHChannel  ：paramiko channel（多机；paramiko 延迟 import，本地模式不需要）

协议：一行一个 JSON，UTF-8，单行上限 1 MiB。读到的残行/非法 JSON 抛 FrameError，
绝不静默当成合法报文（否则半行会被误判成 lease）。
"""
import json
import os
import queue
import shlex
import subprocess
import sys
import threading

MAX_LINE_BYTES = 1 << 20
QUEUE_MAX = 2000          # 有界队列：满了丢最旧，绝不无限吃内存


class FrameError(Exception):
    """协议分帧错误：半行、超长行、非法 JSON。"""


class Channel(object):
    """统一读写接口。子类只需实现 _send_bytes / _pump。"""

    def __init__(self, name="channel"):
        self.name = name
        self.eof = False
        self.dropped = 0
        self._q = queue.Queue(maxsize=QUEUE_MAX)
        self._reader = threading.Thread(target=self._pump, daemon=True)
        self._reader.start()

    # ---- 子类实现 --------------------------------------------------------- #
    def _pump(self):
        raise NotImplementedError

    def _push(self, line):
        """有界入队：满则丢最旧并计数（丢弃量要能被看见，不能静默）。"""
        try:
            self._q.put_nowait(line)
        except queue.Full:
            try:
                self._q.get_nowait()
            except queue.Empty:
                pass
            self.dropped += 1
            try:
                self._q.put_nowait(line)
            except queue.Full:
                self.dropped += 1

    def _send_bytes(self, data):
        raise NotImplementedError

    def _shutdown(self):
        raise NotImplementedError

    # ---- 公共 ------------------------------------------------------------- #
    def write_line(self, obj):
        if self.eof:
            raise IOError("通道已关闭: %s" % self.name)
        data = json.dumps(obj, ensure_ascii=False) + "\n"
        encoded = data.encode("utf-8")
        if len(encoded) > MAX_LINE_BYTES:
            raise FrameError("单行超过 1 MiB: %s" % self.name)
        self._send_bytes(encoded)

    def read_line(self, timeout=5.0):
        """返回 dict；超时返回 None；EOF 置 self.eof 并返回 None；坏行抛 FrameError。"""
        try:
            line = self._q.get(timeout=timeout)
        except queue.Empty:
            return None
        if line is None:
            self.eof = True
            return None
        text = line.strip()
        if not text:
            return {}
        try:
            return json.loads(text)
        except ValueError:
            raise FrameError("非法 JSON 行（%s）: %r" % (self.name, text[:160]))

    def close(self, grace=2.0):
        try:
            self._shutdown()
        finally:
            self.eof = True

    @property
    def alive(self):
        return not self.eof

    def __enter__(self):
        return self

    def __exit__(self, *exc):
        self.close()
        return False


# --------------------------------------------------------------------------- #
# 本地子进程
# --------------------------------------------------------------------------- #
class LocalChannel(Channel):
    def __init__(self, argv, cwd=None, env=None, stderr=None):
        self.proc = subprocess.Popen(
            argv, cwd=cwd, env=env,
            stdin=subprocess.PIPE, stdout=subprocess.PIPE,
            stderr=stderr,
            text=True, encoding="utf-8", errors="replace", bufsize=1)
        self.argv = list(argv)
        Channel.__init__(self, "local:%s" % os.path.basename(str(argv[1] if len(argv) > 1 else argv[0])))

    def _pump(self):
        try:
            for line in self.proc.stdout:
                self._push(line)
        except Exception:  # noqa: BLE001 - 管道断裂即 EOF
            pass
        finally:
            self._q.put(None)

    def _send_bytes(self, data):
        if self.proc.poll() is not None:
            self.eof = True
            raise IOError("agent 已退出 rc=%s: %s" % (self.proc.returncode, self.argv))
        self.proc.stdin.write(data.decode("utf-8"))
        self.proc.stdin.flush()

    def _shutdown(self):
        try:
            if self.proc.stdin and not self.proc.stdin.closed:
                self.proc.stdin.close()
        except Exception:  # noqa: BLE001
            pass
        if self.proc.poll() is None:
            try:
                self.proc.terminate()
                self.proc.wait(timeout=2.0)
            except Exception:  # noqa: BLE001
                try:
                    self.proc.kill()
                except Exception:  # noqa: BLE001
                    pass
        return self.proc.returncode


# --------------------------------------------------------------------------- #
# SSH（paramiko 延迟 import）
# --------------------------------------------------------------------------- #
class SSHChannel(Channel):
    def __init__(self, spec, argv, connect_timeout=15):
        import paramiko  # 只在真的走 SSH 时才需要

        self.client = paramiko.SSHClient()
        self.client.set_missing_host_key_policy(paramiko.AutoAddPolicy())
        password = os.environ.get("REMOTE_PASS")
        key_file = os.environ.get("SSH_KEY")
        self.client.connect(
            hostname=spec["host"],
            username=spec.get("user") or "root",
            password=password,
            key_filename=key_file,
            timeout=connect_timeout,
            banner_timeout=connect_timeout,
            auth_timeout=connect_timeout,
            look_for_keys=bool(key_file),
            allow_agent=True,
        )
        self.transport_chan = self.client.get_transport().open_session()
        self.transport_chan.settimeout(None)
        cmd = "cd %s && exec %s" % (shlex.quote(spec.get("dir") or "/opt/snowy-attack"),
                                    " ".join(shlex.quote(str(a)) for a in argv))
        self.transport_chan.exec_command(cmd)
        self._stdin = self.transport_chan.makefile("wb")
        self._stdout = self.transport_chan.makefile("rb")
        Channel.__init__(self, "ssh:%s" % spec["host"])
        self._reader = threading.Thread(target=self._pump, daemon=True)
        self._reader.start()

    def _pump(self):
        try:
            for raw in self._stdout:
                self._push(raw.decode("utf-8", "replace"))
        except Exception:  # noqa: BLE001
            pass
        finally:
            self._q.put(None)

    def _send_bytes(self, data):
        self._stdin.write(data)
        self._stdin.flush()

    def _shutdown(self):
        try:
            self._stdin.write(b'{"v":1,"type":"bye"}\n')
            self._stdin.flush()
            self._stdin.close()
        except Exception:  # noqa: BLE001
            pass
        try:
            self.transport_chan.close()
        finally:
            self.client.close()


def open_channel(spec, argv, cwd=None, stderr=None):
    """spec: {id, kind: local|ssh, host, user, dir, python}"""
    kind = (spec or {}).get("kind", "local")
    if kind == "ssh":
        return SSHChannel(spec, argv)
    return LocalChannel(argv, cwd=cwd, stderr=stderr)