#!/usr/bin/env python3
"""unit：analyze 对坏 JSONL 行的降级（跳过 + 记录行号）。"""
import json
import os
import sys
import tempfile
from contextlib import redirect_stderr
from io import StringIO

HERE = os.path.dirname(os.path.abspath(__file__))
ATTACK = os.path.dirname(os.path.dirname(HERE))
sys.path.insert(0, ATTACK)
sys.path.insert(0, HERE)

from harness import run  # noqa: E402
import analyze  # noqa: E402


def make_run_dir():
    directory = tempfile.mkdtemp(prefix="attack-analyze-")
    with open(os.path.join(directory, "samples.jsonl"), "w", encoding="utf-8") as fh:
        fh.write(json.dumps({"ok": 1, "err": 0, "bytes": 10}) + "\n")
        fh.write("{bad json\n")
    return directory


def test_bad_line_is_skipped_and_logged():
    directory = make_run_dir()
    err = StringIO()
    with redirect_stderr(err):
        rows = analyze.load_samples(directory)
    assert len(rows) == 1, rows
    msg = err.getvalue()
    assert "[analyze]" in msg and "坏行" in msg and "第 2 行" in msg, msg


def test_summarize_does_not_crash_on_bad_line():
    directory = make_run_dir()
    err = StringIO()
    with redirect_stderr(err):
        data = analyze.summarize_run(directory)
    assert data is not None
    assert data["total_ok"] == 1


if __name__ == "__main__":
    sys.exit(run([
        ("坏行跳过并记录", test_bad_line_is_skipped_and_logged),
        ("汇总不因坏行崩溃", test_summarize_does_not_crash_on_bad_line),
    ]))
