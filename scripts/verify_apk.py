#!/usr/bin/env python3
"""Check an existing APK against a trusted fingerprint, checksum and optional previous APK.

This inspects files locally. It does not publish artifacts, verify a live website, or
prove that Android will accept an upgrade on a device.
"""
import argparse
import hashlib
import hmac
import re
import subprocess
import sys
from pathlib import Path

APP_ID = "dev.cadence.app"
APK_NAME = "cadence-android-latest.apk"
HEX = re.compile(r"[0-9a-f]{64}\Z")


def normalize_fingerprint(value: str) -> str:
    normalized = value.strip().replace(":", "").lower()
    if not HEX.fullmatch(normalized):
        raise ValueError("Expected a SHA-256 certificate fingerprint (64 hex digits)")
    return normalized


def parse_signer(output: str) -> str:
    signers = re.findall(r"^Signer #(\d+) certificate SHA-256 digest:\s*([^\s]+)\s*$", output, re.MULTILINE)
    if len(signers) != 1 or signers[0][0] != "1":
        raise ValueError("Expected exactly one APK signer; inspect signing lineage separately")
    return normalize_fingerprint(signers[0][1])


def parse_badging(output: str) -> tuple[str, int, str]:
    match = re.search(r"^package: name='([^']+)' versionCode='([0-9]+)' versionName='([^']*)'", output, re.MULTILINE)
    if not match:
        raise ValueError("Could not parse aapt package/version metadata")
    return match.group(1), int(match.group(2)), match.group(3)


def parse_checksum(text: str) -> str:
    match = re.fullmatch(r"\s*([a-fA-F0-9]{64})[ \t]+\*?cadence-android-latest\.apk[ \t]*\r?\n?", text)
    if not match:
        raise ValueError("Checksum must contain exactly one SHA-256 line for " + APK_NAME)
    return match.group(1).lower()


def verify_compatibility(current: tuple[str, int, str], previous: tuple[str, int, str],
                         signer: str, previous_signer: str) -> None:
    if current[0] != APP_ID or previous[0] != APP_ID:
        raise ValueError("Application IDs differ from dev.cadence.app; private data cannot be shared")
    if current[1] <= previous[1]:
        raise ValueError("New versionCode must be strictly greater than the previously installed APK")
    if not hmac.compare_digest(signer, previous_signer):
        raise ValueError("Certificate fingerprints differ; in-place update cannot be assumed")


def run(command: list[str]) -> str:
    return subprocess.run(command, check=True, capture_output=True, text=True).stdout


def inspect(apk: Path, apksigner: str, aapt: str) -> tuple[tuple[str, int, str], str]:
    signer = parse_signer(run([apksigner, "verify", "--verbose", "--print-certs", str(apk)]))
    info = parse_badging(run([aapt, "dump", "badging", str(apk)]))
    return info, signer


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--apk", type=Path, required=True)
    parser.add_argument("--checksum", type=Path, required=True)
    parser.add_argument("--expected-fingerprint", required=True, help="Independently trusted release certificate SHA-256 fingerprint")
    parser.add_argument("--expected-version-code", type=int, required=True)
    parser.add_argument("--previous-apk", type=Path, help="Optional genuine previous dev.cadence.app APK")
    parser.add_argument("--apksigner", default="apksigner")
    parser.add_argument("--aapt", default="aapt")
    args = parser.parse_args()
    try:
        if args.apk.name != APK_NAME:
            raise ValueError("APK filename must be " + APK_NAME)
        trusted = normalize_fingerprint(args.expected_fingerprint)
        expected_sha = parse_checksum(args.checksum.read_text(encoding="utf-8"))
        with args.apk.open("rb") as source:
            actual_sha = hashlib.file_digest(source, "sha256").hexdigest()
        if not hmac.compare_digest(expected_sha, actual_sha):
            raise ValueError("APK SHA-256 does not match the sidecar")
        info, signer = inspect(args.apk, args.apksigner, args.aapt)
        if info[0] != APP_ID or info[1] != args.expected_version_code:
            raise ValueError("APK application ID or versionCode does not match the expected release")
        if not hmac.compare_digest(signer, trusted):
            raise ValueError("APK signing fingerprint does not match the independently trusted fingerprint")
        if args.previous_apk:
            old_info, old_signer = inspect(args.previous_apk, args.apksigner, args.aapt)
            verify_compatibility(info, old_info, signer, old_signer)
    except (OSError, ValueError, subprocess.CalledProcessError) as exc:
        print(f"APK verification failed: {exc}", file=sys.stderr)
        return 1
    print(f"APK checksum, signature, application ID and versionCode verified: {info[0]} {info[1]} ({info[2]})")
    print("Certificate SHA-256:", signer)
    print("Previous APK metadata/signature comparison passed; actual device upgrade still required." if args.previous_apk
          else "Previous APK not supplied; upgrade compatibility NOT checked.")
    return 0


if __name__ == "__main__":
    sys.exit(main())
