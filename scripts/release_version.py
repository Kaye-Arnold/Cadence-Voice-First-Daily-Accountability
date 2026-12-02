#!/usr/bin/env python3
"""Derive a monotonically ordered Android versionCode from a public vM.m.p tag."""
import argparse
import re
import subprocess
import sys

TAG = re.compile(r"v(0|[1-9]\d*)\.(0|[1-9]\d*)\.(0|[1-9]\d*)\Z")


def version_code(tag: str) -> int:
    match = TAG.fullmatch(tag)
    if not match:
        raise ValueError("Tag must be vMAJOR.MINOR.PATCH without leading zeroes")
    major, minor, patch = map(int, match.groups())
    if major > 2099 or minor > 999 or patch > 999:
        raise ValueError("Tag components exceed the supported Android versionCode range")
    code = major * 1_000_000 + minor * 1_000 + patch
    if code <= 1:
        raise ValueError("versionCode must be greater than 1")
    return code


def validate(tag: str, existing_tags: list[str]) -> int:
    code = version_code(tag)
    for other in existing_tags:
        if other == tag:
            continue
        try:
            other_code = version_code(other)
        except ValueError:
            continue
        if other_code >= code:
            raise ValueError(f"An existing tag has an equal or higher versionCode: {other}")
    return code


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("tag")
    args = parser.parse_args()
    try:
        tags = subprocess.check_output(["git", "tag", "--list"], text=True).splitlines()
        code = validate(args.tag, tags)
    except (ValueError, subprocess.CalledProcessError) as exc:
        print(f"Release version validation failed: {exc}", file=sys.stderr)
        return 1
    print(f"CADENCE_VERSION_CODE={code}\nCADENCE_VERSION_NAME={args.tag[1:]}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
