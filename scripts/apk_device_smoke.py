#!/usr/bin/env python3
"""Install a supplied patched APK on an attached Android device and smoke its launch."""
from __future__ import annotations

import argparse
import json
import pathlib
import re
import subprocess
import sys
import time
from datetime import datetime, timezone


def adb_run(adb: str, serial: str, *args: str, timeout: int = 45) -> str:
    proc = subprocess.run([adb, "-s", serial, *args], text=True, capture_output=True, timeout=timeout)
    if proc.returncode:
        raise RuntimeError(f"adb {args[0]} failed ({proc.returncode}): {proc.stderr.strip()[:1200]}")
    return proc.stdout.strip()


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--adb", default="adb")
    parser.add_argument("--aapt", default="aapt")
    parser.add_argument("--serial", required=True)
    parser.add_argument("--apk", required=True, type=pathlib.Path)
    parser.add_argument("--package", required=True)
    parser.add_argument("--locales", default="en-US,vi-VN,ar")
    parser.add_argument("--screenshots", type=pathlib.Path)
    parser.add_argument("--launch-seconds", type=int, default=8)
    parser.add_argument("--report", type=pathlib.Path, required=True)
    args = parser.parse_args()
    if not args.apk.is_file():
        parser.error(f"APK does not exist: {args.apk}")
    if not re.fullmatch(r"[A-Za-z0-9_.]+", args.package):
        parser.error("--package must be an Android package name")
    result = {"serial": args.serial, "package": args.package, "apk": args.apk.name,
              "started_at": datetime.now(timezone.utc).isoformat(), "locales": [], "status": "failed"}
    try:
        manifest = subprocess.run([args.aapt, "dump", "badging", str(args.apk)], text=True,
                                  capture_output=True, timeout=30)
        package_match = re.search(r"^package: name='([^']+)'", manifest.stdout, re.M)
        if manifest.returncode or not package_match:
            raise RuntimeError("Could not read APK application id with aapt")
        if package_match.group(1) != args.package:
            raise RuntimeError(f"APK package {package_match.group(1)} does not match requested {args.package}")
        devices = subprocess.run([args.adb, "devices"], text=True, capture_output=True, check=True).stdout
        if not re.search(rf"^{re.escape(args.serial)}\s+device$", devices, re.M):
            raise RuntimeError(f"Device {args.serial} is not attached and authorized")
        result["model"] = adb_run(args.adb, args.serial, "shell", "getprop", "ro.product.model")
        result["android"] = adb_run(args.adb, args.serial, "shell", "getprop", "ro.build.version.release")
        result["api"] = adb_run(args.adb, args.serial, "shell", "getprop", "ro.build.version.sdk")
        installed = adb_run(args.adb, args.serial, "shell", "pm", "path", args.package)
        if not installed.startswith("package:"):
            raise RuntimeError(f"Baseline app {args.package} must already be installed; no APK is uninstalled")
        adb_run(args.adb, args.serial, "logcat", "-c")
        install_output = adb_run(args.adb, args.serial, "install", "-r", "-t", str(args.apk), timeout=180)
        if "Success" not in install_output:
            raise RuntimeError(f"APK install did not report success: {install_output[:400]}")
        resolved = adb_run(args.adb, args.serial, "shell", "cmd", "package", "resolve-activity", "--brief", args.package)
        component = next((line for line in reversed(resolved.splitlines()) if "/" in line and args.package in line), "")
        if not component:
            raise RuntimeError(f"No launch activity resolved for {args.package}: {resolved[:500]}")
        for locale in (item.strip() for item in args.locales.split(",") if item.strip()):
            if not re.fullmatch(r"[A-Za-z]{2,3}(?:-[A-Za-z0-9]{2,8})*", locale):
                raise RuntimeError(f"Invalid locale tag: {locale}")
            adb_run(args.adb, args.serial, "shell", "am", "force-stop", args.package)
            # Android 13+ supports per-app locales. Older releases use the system locale only
            # when the caller has configured a dedicated test device accordingly.
            if int(result["api"]) >= 33:
                adb_run(args.adb, args.serial, "shell", "cmd", "locale", "set-app-locales",
                        args.package, "--user", "0", "--locales", locale)
            adb_run(args.adb, args.serial, "shell", "am", "start", "-W", "-n", component, timeout=60)
            time.sleep(max(1, min(args.launch_seconds, 30)))
            if args.screenshots:
                args.screenshots.mkdir(parents=True, exist_ok=True)
                safe = re.sub(r"[^A-Za-z0-9_-]", "_", locale)
                remote = f"/sdcard/zaxor-smoke-{safe}.png"
                adb_run(args.adb, args.serial, "shell", "screencap", "-p", remote)
                adb_run(args.adb, args.serial, "pull", remote, str(args.screenshots / f"{safe}.png"))
                adb_run(args.adb, args.serial, "shell", "rm", "-f", remote)
            args_log = adb_run(args.adb, args.serial, "logcat", "-d", "-t", "1500", "AndroidRuntime:E", "*:S")
            if re.search(rf"FATAL EXCEPTION.*?Process:\s*{re.escape(args.package)}(?:,|\s)", args_log, re.S):
                raise RuntimeError(f"Fatal AndroidRuntime crash after launch at locale {locale}")
            result["locales"].append({"locale": locale, "launched": True,
                                       "screenshot": f"{re.sub(r'[^A-Za-z0-9_-]', '_', locale)}.png" if args.screenshots else None})
        result["status"] = "passed"
    except Exception as exc:
        result["error"] = str(exc)
    finally:
        args.report.parent.mkdir(parents=True, exist_ok=True)
        args.report.write_text(json.dumps(result, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")
    print(json.dumps(result, indent=2, ensure_ascii=False))
    return 0 if result["status"] == "passed" else 1


if __name__ == "__main__":
    raise SystemExit(main())
