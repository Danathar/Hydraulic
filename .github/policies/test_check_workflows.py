"""Tests for check_workflows.py."""

import pathlib
import tempfile
import unittest

from check_workflows import RULE_1, RULE_2, check_directory

SHA = "0123456789abcdef0123456789abcdef01234567"
DIGEST = "0123456789abcdef" * 4

TOP = """\
on: push
permissions:
  contents: read
jobs:
  one:
    runs-on: ubuntu-latest
"""


def step(uses):
    return TOP + f"    steps:\n      - uses: {uses}\n"


def workflow(permissions):
    return f"on: push\n{permissions}\njobs: {{}}\n"


class CheckWorkflowsTest(unittest.TestCase):
    def check(self, text, name="bad.yml"):
        with tempfile.TemporaryDirectory() as directory:
            pathlib.Path(directory, name).write_text(text, encoding="utf-8")
            return check_directory(pathlib.Path(directory))

    def assert_breaks(self, rule, text, name="bad.yml"):
        problems = self.check(text, name)
        self.assertEqual(len(problems), 1, problems)
        # The message names the file and the rule.
        self.assertIn(name, problems[0])
        self.assertIn(rule, problems[0])

    def test_rule_1(self):
        cases = {
            "tag": step("actions/checkout@v7 # v7.0.0"),
            "short commit": step(f"actions/checkout@{SHA[:7]} # v7.0.0"),
            "no comment": step(f"actions/checkout@{SHA}"),
            "comment without version": step(f"actions/checkout@{SHA} # pinned"),
            "quoted key": TOP + '    steps:\n      - "uses": actions/checkout@v7 # v7\n',
            "flow style": TOP + "    steps: [{uses: actions/checkout@v7}] # v7\n",
            "reusable workflow": TOP + "    uses: o/r/.github/workflows/a.yml@main # v1\n",
            "image tag": step("docker://alpine:3.22 # 3.22"),
        }
        for label, text in cases.items():
            with self.subTest(label):
                self.assert_breaks(RULE_1, text)

    def test_rule_2(self):
        cases = {
            "not stated": "on: push\njobs: {}\n",
            "empty": workflow("permissions:"),
            "write-all": workflow("permissions: write-all"),
            "one write scope": workflow("permissions:\n  contents: write"),
            "quoted": workflow('"permissions": {"id-token": "write"}'),
            "repeated": workflow("permissions: {}\npermissions: write-all"),
        }
        for label, text in cases.items():
            with self.subTest(label):
                self.assert_breaks(RULE_2, text)

    def test_yaml_extension_is_checked(self):
        self.assert_breaks(RULE_2, workflow("permissions: write-all"), "bad.yaml")

    def test_unreadable_file_fails(self):
        problems = self.check("permissions: [\n")
        self.assertEqual(len(problems), 1, problems)
        self.assertIn("bad.yml", problems[0])

    def test_no_workflows_fails(self):
        self.assertEqual(len(self.check("", "notes.txt")), 1)

    def test_allowed(self):
        cases = {
            "pinned action": step(f"actions/checkout@{SHA} # v7.0.0"),
            "pinned branch build": step(f"'o/r/path@{SHA}' # master-48"),
            "local action": step("./.github/actions/setup"),
            "pinned image": step(f"docker://alpine@sha256:{DIGEST} # 3.22"),
            "no access": workflow("permissions: {}"),
            "read-all": workflow("permissions: read-all"),
            "write on a job": TOP + "    permissions:\n      contents: write\n    steps: []\n",
        }
        for label, text in cases.items():
            with self.subTest(label):
                self.assertEqual(self.check(text), [])


if __name__ == "__main__":
    unittest.main()
