"""Check the values in renovate.json (issue #53).

A wrong value there is silent: Renovate opens nothing, or a major or moved-tag update is
merged without a person, and no check goes red.
"""

import json
import pathlib
import re
import unittest

ROOT = pathlib.Path(__file__).resolve().parents[2]


def config():
    return json.loads((ROOT / "renovate.json").read_text(encoding="utf-8"))


def rules(key, value):
    return [rule for rule in config()["packageRules"] if rule.get(key) == value]


class RenovateConfigTest(unittest.TestCase):
    def test_runs_on_this_fork_for_actions_only(self):
        self.assertEqual(config()["forkProcessing"], "enabled")
        self.assertEqual(config()["enabledManagers"], ["github-actions"])
        self.assertFalse((ROOT / ".github" / "dependabot.yml").exists())

    def test_routine_updates_are_weekly_grouped_and_wait(self):
        self.assertEqual(config()["extends"], ["config:recommended", "schedule:weekly"])
        [rule] = rules("matchUpdateTypes", ["minor", "patch"])
        self.assertEqual(rule["groupName"], "GitHub Actions")
        self.assertEqual(rule["minimumReleaseAge"], "3 days")
        self.assertEqual(rule["labels"], ["hive-review"])

    def test_major_and_moved_tag_updates_wait_for_a_person(self):
        [rule] = rules("matchUpdateTypes", ["major", "digest"])
        self.assertEqual(rule["labels"], [])
        # No other setting may add the label back or merge without the hive.
        text = (ROOT / "renovate.json").read_text(encoding="utf-8")
        self.assertEqual(text.count('"hive-review"'), 1)
        self.assertNotIn("automerge", text)
        self.assertNotIn("addLabels", text)

    def test_geysermc_releases_are_followed(self):
        [rule] = rules("matchPackageNames", ["GeyserMC/actions"])
        self.assertEqual(rule["overrideDatasource"], "github-tags")
        # Renovate writes named groups as (?<name>), Python as (?P<name>).
        pattern = rule["versioning"].removeprefix("regex:").replace("(?<", "(?P<")
        self.assertEqual(re.fullmatch(pattern, "master-48")["major"], "48")


if __name__ == "__main__":
    unittest.main()
