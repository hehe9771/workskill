#!/usr/bin/env python3
"""attack/lib/wal.py — run 级预写日志：状态快照 + 事件流。

  * state.json   原子写（tmp + os.replace），读它就知道「打到哪了」
  * events.jsonl 只追加，一行一个事件，给人看与事后复盘
  * 只有 controller 写 WAL；agent 无状态
"""
import json
import os
import time


def _now_iso():
    return time.strftime("%Y-%m-%dT%H:%M:%S%z")


class Wal(object):
    def __init__(self, run_dir):
        self.run_dir = run_dir
        self.state_path = os.path.join(run_dir, "state.json")
        self.events_path = os.path.join(run_dir, "events.jsonl")
        self.state = {}

    # ---- 基础 ------------------------------------------------------------- #
    def _ensure_dir(self):
        if not os.path.isdir(self.run_dir):
            os.makedirs(self.run_dir)

    def save(self):
        """原子写：先写 .tmp 再 replace，崩溃也不会留下半个 JSON。"""
        self._ensure_dir()
        self.state["updated_at"] = _now_iso()
        tmp = self.state_path + ".tmp"
        with open(tmp, "w", encoding="utf-8") as fh:
            json.dump(self.state, fh, ensure_ascii=False, indent=2, sort_keys=True)
            fh.flush()
            os.fsync(fh.fileno())
        os.replace(tmp, self.state_path)
        return self.state

    def event(self, kind, **fields):
        self._ensure_dir()
        row = {"ts": _now_iso(), "event": kind}
        row.update(fields)
        with open(self.events_path, "a", encoding="utf-8") as fh:
            fh.write(json.dumps(row, ensure_ascii=False) + "\n")
        return row

    # ---- 生命周期 --------------------------------------------------------- #
    def init(self, plan):
        self._ensure_dir()
        self.state = {
            "run_id": plan.get("run_id"),
            "phase": "INIT",
            "stage_index": 0,
            "stages_total": len(plan.get("stages") or []),
            "started_at": _now_iso(),
            "plan_hash": plan.get("plan_hash"),
            "target": "%s:%s" % (plan["target"]["host"], plan["target"]["port"]),
            "totals": {"ok": 0, "err": 0, "bytes": 0},
            "budget_spent": {"requests": 0, "bytes": 0, "seconds": 0.0},
            "stages": [],
            "stop_reason": None,
            "attempts": {},
        }
        self.save()
        self.event("run_init", run_id=self.state["run_id"],
                   plan_hash=self.state["plan_hash"], target=self.state["target"])
        return self.state

    def load(self):
        if not os.path.exists(self.state_path):
            raise IOError("WAL 不存在: %s" % self.state_path)
        with open(self.state_path, "r", encoding="utf-8") as fh:
            self.state = json.load(fh)
        return self.state

    def set_phase(self, phase, **fields):
        self.state["phase"] = phase
        self.state.update(fields)
        self.save()
        self.event("phase", phase=phase, **fields)
        return self.state

    def record_stage(self, summary):
        stages = self.state.setdefault("stages", [])
        stages.append(summary)
        totals = self.state.setdefault("totals", {"ok": 0, "err": 0, "bytes": 0})
        totals["ok"] += int(summary.get("ok_total") or 0)
        totals["err"] += int(summary.get("err_total") or 0)
        totals["bytes"] += int(summary.get("bytes_total") or 0)
        self.save()
        return stages

    def bump_attempt(self, stage_index):
        attempts = self.state.setdefault("attempts", {})
        key = str(stage_index)
        attempts[key] = int(attempts.get(key, 0)) + 1
        return attempts[key]

    def finish(self, stop_reason, summary=None):
        self.state["stop_reason"] = stop_reason
        if summary:
            self.state["summary"] = summary
        self.set_phase("DONE" if not stop_reason or stop_reason == "done" else "ABORTED",
                       stop_reason=stop_reason)
        self.event("run_end", stop_reason=stop_reason,
                   totals=self.state.get("totals"))
        return self.state