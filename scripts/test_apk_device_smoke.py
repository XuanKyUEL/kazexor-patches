#!/usr/bin/env python3
"""Offline safety checks for the manual attached-device APK smoke runner."""
import pathlib
import subprocess
import sys
import tempfile
import unittest

ROOT = pathlib.Path(__file__).resolve().parents[1]


class ApkDeviceSmokeTest(unittest.TestCase):
    def test_help_is_available_without_adb_or_device(self):
        result = subprocess.run([sys.executable, str(ROOT / "scripts/apk_device_smoke.py"), "--help"],
                                capture_output=True, text=True)
        self.assertEqual(result.returncode, 0, result.stderr)
        self.assertIn("--serial", result.stdout)
        self.assertIn("--report", result.stdout)

    def test_rejects_missing_apk_before_calling_adb(self):
        with tempfile.TemporaryDirectory() as directory:
            report = pathlib.Path(directory) / "result.json"
            result = subprocess.run([sys.executable, str(ROOT / "scripts/apk_device_smoke.py"),
                                     "--serial", "offline", "--apk", str(pathlib.Path(directory) / "missing.apk"),
                                     "--package", "com.example.app", "--report", str(report)],
                                    capture_output=True, text=True)
            self.assertEqual(result.returncode, 2)
            self.assertIn("APK does not exist", result.stderr)


if __name__ == "__main__":
    unittest.main()
