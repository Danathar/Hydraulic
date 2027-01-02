"""Check that the Gradle download is pinned by checksum.

`gradlew` downloads Gradle and runs it. Without distributionSha256Sum it runs
whatever the download returns, and updating the version by hand drops the line
without any check going red.
"""

import pathlib
import unittest

ROOT = pathlib.Path(__file__).resolve().parents[2]


def properties():
    text = (ROOT / "gradle/wrapper/gradle-wrapper.properties").read_text(encoding="utf-8")
    return dict(line.split("=", 1) for line in text.splitlines() if "=" in line)


class GradleWrapperTest(unittest.TestCase):
    def test_download_comes_from_gradle(self):
        self.assertRegex(
            properties()["distributionUrl"],
            r"^https\\://services\.gradle\.org/distributions/gradle-[0-9.]+-bin\.zip$",
        )

    def test_download_has_a_checksum(self):
        self.assertRegex(properties().get("distributionSha256Sum", ""), r"^[0-9a-f]{64}$")


if __name__ == "__main__":
    unittest.main()
