#!/usr/bin/env python3
"""Task 4/5/6 单测：WAL、预算、审计。"""
import json
import os
import shutil
import sys
import tempfile

HERE = os.path.dirname(os.path.abspath(__file__))
ATTACK = os.path.dirname(os.path.dirname(HERE))
sys.path.insert(0, ATTACK)
sys.path.insert(0, HERE)

from harness import expect_raises, run  # noqa: E402
from lib import audit, budget, wal  # noqa: E402

TMP = tempfile.mkdtemp(prefix="attack-unit-")


def plan_stub():
    return {
        "run_id": "20261206-120000",
        "plan_hash": "sha256:" + "a" * 64,
        "target": {"host": "127.0.0.1", "port": 8080, "tls": False, "sni": "127.0.0.1",
                   "path": "/", "method": "GET"},
        "paths": ["/"],
        "stages": [{"index": 1, "conns": 10, "rps": 0, "duration": 1, "mode": "http"}],
        "budget": {"max_requests": 100, "max_bytes": 0, "max_total_seconds": 0},
        "window": {},
        "agents": [{"id": "a1", "kind": "local"}],
    }


# ---- WAL ------------------------------------------------------------------ #
def test_wal_init_and_load():
    d = os.path.join(TMP, "wal1")
    w = wal.Wal(d)
    state = w.init(plan_stub())
    assert state["phase"] == "INIT"
    assert os.path.exists(os.path.join(d, "state.json"))
    w2 = wal.Wal(d)
    loaded = w2.load()
    assert loaded["run_id"] == "20261206-120000"


def test_wal_set_phase_and_event():
    d = os.path.join(TMP, "wal2")
    w = wal.Wal(d)
    w.init(plan_stub())
    w.set_phase("STAGE_RUNNING", stage_index=2)
    assert wal.Wal(d).load()["stage_index"] == 2
    rows = [json.loads(l) for l in open(os.path.join(d, "events.jsonl"), encoding="utf-8")]
    assert [r["event"] for r in rows] == ["run_init", "phase"]
    assert "ts" in rows[0]


def test_wal_atomic_no_partial_file():
    d = os.path.join(TMP, "wal3")
    w = wal.Wal(d)
    w.init(plan_stub())
    # 写很多次，任何时刻 state.json 都必须是完整 JSON
    for i in range(20):
        w.set_phase("STAGE_RUNNING", stage_index=i)
        with open(os.path.join(d, "state.json"), encoding="utf-8") as fh:
            json.load(fh)
    assert not os.path.exists(os.path.join(d, "state.json.tmp"))


def test_wal_record_stage_totals():
    d = os.path.join(TMP, "wal4")
    w = wal.Wal(d)
    w.init(plan_stub())
    w.record_stage({"ok_total": 10, "err_total": 2, "bytes_total": 100})
    w.record_stage({"ok_total": 5, "err_total": 0, "bytes_total": 50})
    state = wal.Wal(d).load()
    assert state["totals"] == {"ok": 15, "err": 2, "bytes": 150}, state["totals"]


def test_wal_finish_sets_aborted():
    d = os.path.join(TMP, "wal5")
    w = wal.Wal(d)
    w.init(plan_stub())
    w.finish("budget:requests")
    st = wal.Wal(d).load()
    assert st["phase"] == "ABORTED" and st["stop_reason"] == "budget:requests"


def test_wal_load_missing_raises():
    expect_raises(IOError, lambda: wal.Wal(os.path.join(TMP, "nope")).load())


# ---- Budget --------------------------------------------------------------- #
def test_budget_requests_counts_ok_and_err():
    b = budget.Budget({"max_requests": 100})
    b.add(ok=60, err=40)
    assert b.check() == "budget:requests"


def test_budget_below_limit():
    b = budget.Budget({"max_requests": 100})
    b.add(ok=50, err=0)
    assert b.check() is None


def test_budget_bytes_outbound_only():
    b = budget.Budget({"max_bytes": 1000})
    b.add(ok=1, err=0, out_bytes=999)
    assert b.check() is None
    b.add(ok=0, err=0, out_bytes=1)
    assert b.check() == "budget:bytes"


def test_budget_unlimited_never_triggers():
    b = budget.Budget({})
    b.add(ok=10 ** 9, err=10 ** 9, out_bytes=10 ** 12, seconds=10 ** 6)
    assert b.check() is None


def test_budget_resume_counts_prior_spend():
    b = budget.Budget({"max_requests": 100})
    b.commit_resume({"requests": 80, "bytes": 0, "seconds": 0})
    assert b.check() is None
    b.add(ok=20)
    assert b.check() == "budget:requests"


def test_budget_share_split():
    b = budget.Budget({"max_requests": 100, "max_bytes": 1000})
    share = b.share_for_agent(4)
    assert share["requests"] == 25 and share["bytes"] == 250


def test_budget_seconds():
    b = budget.Budget({"max_total_seconds": 10})
    b.add(ok=1, seconds=10.0)
    assert b.check() == "budget:seconds"


# ---- Audit ---------------------------------------------------------------- #
def test_audit_three_events():
    path = os.path.join(TMP, "audit1.jsonl")
    a = audit.Audit(path, "r1", operator_name="tester")
    a.run_start(plan_stub())
    a.stage_done(1, {"plan": {"conns": 10}, "ok_total": 5, "err_total": 0,
                     "bytes_total": 10, "elapsed_s": 1.0, "restarts": 0, "attempt": 1})
    a.run_end("done", {"ok": 5, "err": 0, "bytes": 10})
    rows = a.read_all()
    assert [r["event"] for r in rows] == ["run_start", "stage_done", "run_end"]
    assert rows[0]["plan_hash"] == plan_stub()["plan_hash"]
    assert rows[0]["operator"] == "tester"


def test_audit_scrubs_secrets():
    path = os.path.join(TMP, "audit2.jsonl")
    a = audit.Audit(path, "r2", operator_name="t")
    plan = plan_stub()
    plan["password"] = "hunter2"
    plan["agents"][0]["token"] = "abc123"
    a.run_start(plan)
    a.run_end("done", {"ok": 0}, extra={"secret": "leak-me"})
    text = open(path, encoding="utf-8").read()
    for leaked in ("hunter2", "abc123", "leak-me"):
        assert leaked not in text, leaked


def test_audit_append_only():
    path = os.path.join(TMP, "audit3.jsonl")
    a = audit.Audit(path, "r3", operator_name="t")
    a.run_start(plan_stub())
    a.run_start(plan_stub())
    assert len(a.read_all()) == 2


def test_audit_operator_default_is_anonymous():
    """默认不记录用户名：审计只记做了什么，不记哪台机器的谁。"""
    saved = os.environ.pop("ATTACK_AUDIT_OPERATOR", None)
    saved_user = os.environ.pop("USER", None)
    try:
        assert audit.operator() == "anonymous"
        os.environ["ATTACK_AUDIT_OPERATOR"] = "ticket-1234"
        assert audit.operator() == "ticket-1234"
    finally:
        os.environ.pop("ATTACK_AUDIT_OPERATOR", None)
        if saved:
            os.environ["ATTACK_AUDIT_OPERATOR"] = saved
        if saved_user:
            os.environ["USER"] = saved_user


def _cleanup():
    shutil.rmtree(TMP, ignore_errors=True)


if __name__ == "__main__":
    rc = run([
        ("wal init/load", test_wal_init_and_load),
        ("wal phase/events", test_wal_set_phase_and_event),
        ("wal atomic", test_wal_atomic_no_partial_file),
        ("wal totals", test_wal_record_stage_totals),
        ("wal finish aborted", test_wal_finish_sets_aborted),
        ("wal missing raises", test_wal_load_missing_raises),
        ("budget ok+err", test_budget_requests_counts_ok_and_err),
        ("budget below", test_budget_below_limit),
        ("budget bytes", test_budget_bytes_outbound_only),
        ("budget unlimited", test_budget_unlimited_never_triggers),
        ("budget resume", test_budget_resume_counts_prior_spend),
        ("budget share", test_budget_share_split),
        ("budget seconds", test_budget_seconds),
        ("audit three events", test_audit_three_events),
        ("audit scrubs secrets", test_audit_scrubs_secrets),
        ("audit append only", test_audit_append_only),
        ("audit operator anonymous", test_audit_operator_default_is_anonymous),
    ])
    _cleanup()
    sys.exit(rc)