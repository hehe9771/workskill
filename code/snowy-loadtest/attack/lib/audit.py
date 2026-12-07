#!/usr/bin/env python3
"""attack/lib/audit.py — append-only 审计台账。

一次 run 一个 audit.jsonl，只追加，不覆盖：
  run_start → stage_done × N → run_end

原则：
  * 不写任何凭据（password/token/secret/key 等键在落盘前剔除）
  * plan_hash 进账，事后能核对「这次到底按什么配置打的」
  * 写失败不致命，但要在 stderr 明确报出来（静默失败比没有台账更危险）
"""
import datetime
import json
import os
import sys

SENSITIVE_KEYS = ("password", "passwd", "token", "secret", "key", "pass", "credential")


def operator():
    """默认匿名：审计只记录「做了什么」，不记录「哪台机器上的哪个用户」。

    需要追溯操作者时显式设置 ATTACK_AUDIT_OPERATOR=<工号/姓名>。
    """
    return os.environ.get("ATTACK_AUDIT_OPERATOR") or "anonymous"


def _scrub(value):
    if isinstance(value, dict):
        out = {}
        for k, v in value.items():
            if any(s in str(k).lower() for s in SENSITIVE_KEYS):
                continue
            out[k] = _scrub(v)
        return out
    if isinstance(value, list):
        return [_scrub(v) for v in value]
    return value


class Audit(object):
    def __init__(self, path, run_id, operator_name=None):
        self.path = path
        self.run_id = run_id
        self.operator = operator_name or operator()
        d = os.path.dirname(os.path.abspath(path))
        if d and not os.path.isdir(d):
            os.makedirs(d)

    def _append(self, event, **fields):
        row = {
            "v": 1,
            "ts": datetime.datetime.now().astimezone().isoformat(timespec="seconds"),
            "event": event,
            "run_id": self.run_id,
            "operator": self.operator,
        }
        row.update(_scrub(fields))
        try:
            with open(self.path, "a", encoding="utf-8") as fh:
                fh.write(json.dumps(row, ensure_ascii=False) + "\n")
        except Exception as exc:  # noqa: BLE001 - 台账写失败必须吼出来
            print("[audit] 写入失败 %s: %s" % (self.path, exc), file=sys.stderr)
            return None
        return row

    def run_start(self, plan):
        return self._append(
            "run_start",
            target="%s:%s" % (plan["target"]["host"], plan["target"]["port"]),
            scheme=plan["target"].get("sni") and "tls" or ("https" if plan["target"].get("tls") else "http"),
            plan_hash=plan.get("plan_hash"),
            scenario=plan.get("scenario"),
            consent=plan.get("consent"),
            profile_stages=len(plan.get("stages") or []),
            agents=[a.get("id") for a in plan.get("agents") or []],
            paths=plan.get("paths"),
            budget=plan.get("budget"),
            window=plan.get("window"),
        )

    def stage_done(self, stage_index, summary):
        return self._append(
            "stage_done",
            stage=stage_index,
            plan=summary.get("plan"),
            actual={"ok": summary.get("ok_total"), "err": summary.get("err_total"),
                    "bytes": summary.get("bytes_total"),
                    "server_err": summary.get("server_err_total"),
                    "blocked": summary.get("blocked_total"),
                    "client_err": summary.get("client_err_total"),
                    "requests": summary.get("requests_total"),
                    "p95_ms": summary.get("p95_ms"),
                    "status_counts": summary.get("status_counts")},
            elapsed_s=summary.get("elapsed_s"),
            restarts=summary.get("restarts"),
            attempts=summary.get("attempt"),
        )

    def run_end(self, stop_reason, totals, extra=None):
        payload = {"stop_reason": stop_reason, "totals": totals}
        payload.update(extra or {})
        return self._append("run_end", **payload)

    def read_all(self):
        if not os.path.exists(self.path):
            return []
        rows = []
        with open(self.path, "r", encoding="utf-8") as fh:
            for line in fh:
                line = line.strip()
                if line:
                    rows.append(json.loads(line))
        return rows