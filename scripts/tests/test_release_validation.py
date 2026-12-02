import unittest

from scripts.release_version import validate, version_code
from scripts.verify_apk import normalize_fingerprint, parse_badging, parse_checksum, parse_signer, verify_compatibility


class ReleaseVersionTests(unittest.TestCase):
    def test_version_mapping_and_order(self):
        self.assertEqual(1_002_003, version_code("v1.2.3"))
        self.assertGreater(version_code("v1.3.0"), version_code("v1.2.999"))
        self.assertEqual(2_099_999_999, version_code("v2099.999.999"))
        self.assertEqual(1_002_003, validate("v1.2.3", ["v1.2.3", "v1.2.2", "other"]))

    def test_rejects_bad_or_non_monotonic_tags(self):
        for tag in ["v01.2.3", "v1.2.3-rc1", "v1.2", "1.2.3", "v2100.0.0", "v1.1000.0", "v0.0.1"]:
            with self.subTest(tag=tag), self.assertRaises(ValueError):
                version_code(tag)
        with self.assertRaises(ValueError):
            validate("v1.2.3", ["v1.2.4"])


class ApkVerificationTests(unittest.TestCase):
    sha = "ab" * 32

    def test_checksum_requires_the_exact_asset_name(self):
        self.assertEqual(self.sha, parse_checksum(f"{self.sha.upper()}  cadence-android-latest.apk\n"))
        self.assertEqual(self.sha, parse_checksum(f"{self.sha} *cadence-android-latest.apk\n"))
        for text in [f"{self.sha} other.apk\n", f"{self.sha}  cadence-android-latest.apk\n{self.sha}  other.apk\n", "bad"]:
            with self.subTest(text=text), self.assertRaises(ValueError):
                parse_checksum(text)

    def test_signer_and_metadata_parsing(self):
        self.assertEqual(self.sha, normalize_fingerprint(":".join(["AB"] * 32)))
        self.assertEqual(self.sha, parse_signer(f"Verified\nSigner #1 certificate SHA-256 digest: {self.sha}\n"))
        with self.assertRaises(ValueError):
            parse_signer(f"Signer #1 certificate SHA-256 digest: {self.sha}\nSigner #2 certificate SHA-256 digest: {self.sha}\n")
        self.assertEqual(("dev.cadence.app", 1000001, "1.0.1"), parse_badging("package: name='dev.cadence.app' versionCode='1000001' versionName='1.0.1' platformBuildVersionName='15'\n"))
        with self.assertRaises(ValueError):
            parse_badging("not a package")

    def test_upgrade_comparison_rejects_different_identity_version_or_signer(self):
        previous = ("dev.cadence.app", 1_000_000, "1.0.0")
        current = ("dev.cadence.app", 1_000_001, "1.0.1")
        verify_compatibility(current, previous, self.sha, self.sha)
        for new, old, a, b in [(current, ("com.cadence.accountability", 1, "1"), self.sha, self.sha),
                               (previous, previous, self.sha, self.sha),
                               (current, previous, self.sha, "cd" * 32)]:
            with self.assertRaises(ValueError):
                verify_compatibility(new, old, a, b)


if __name__ == "__main__":
    unittest.main()
