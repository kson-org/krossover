import os
import subprocess
import sys
import textwrap
from pathlib import Path

import mylib


def run_python(script: str) -> tuple[int, str, str]:
    process = subprocess.run(
        [sys.executable, "-c", script],
        env={**os.environ, "PYTHONPATH": str(Path(mylib.__file__).parents[1])},
        capture_output=True,
        text=True,
        timeout=60,
    )
    return process.returncode, process.stdout, process.stderr


FINALIZER = """\
from mylib import MyResult

class PrintsResultWhenFinalized:
    def __init__(self, result):
        self.result = result

    def __del__(self):
        print(self.result.value())
"""


def run_with_finalizer(script: str) -> tuple[int, str, str]:
    return run_python(FINALIZER + textwrap.dedent(script))


def test_jvm_is_not_destroyed_at_shutdown():
    script = """
        class Holder:
            finalizer = PrintsResultWhenFinalized(MyResult.Success(42))
    """
    assert run_with_finalizer(script) == (0, "42\n", "")


def test_global_refs_are_not_deleted_at_shutdown():
    script = """
        RESULT = MyResult.Success(42)

        class Holder:
            finalizer = PrintsResultWhenFinalized(RESULT)
    """
    assert run_with_finalizer(script) == (0, "42\n", "")
