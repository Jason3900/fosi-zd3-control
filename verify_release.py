"""Verify the signed Universal APK against a clean build from the same sources."""
from pathlib import Path
import re
import subprocess
import sys
import xml.etree.ElementTree as ET
import zipfile

from build import bt, java, run


CERTIFICATE = "a6f2942f7d467bc84d908e5b2cc5f92d24a12f81beb1d51f94f62cbba0c9793a"
SIGNATURE_FILES = {"META-INF/ANDROIDD.SF", "META-INF/ANDROIDD.RSA", "META-INF/MANIFEST.MF"}


def verify(apk):
    manifest = ET.parse("AndroidManifest.xml").getroot()
    version = manifest.attrib["{http://schemas.android.com/apk/res/android}versionName"]
    if apk.name != f"ZD3-{version}-universal.apk":
        raise SystemExit("APK filename must match the manifest version")

    run(bt / "zipalign", "-c", "4", apk)
    report = subprocess.check_output([
        java, "-jar", bt / "lib/apksigner.jar", "verify", "--print-certs", apk
    ], text=True)
    fingerprints = re.findall(r"^Signer #\d+ certificate SHA-256 digest: (\w+)$", report, re.M)
    if fingerprints != [CERTIFICATE]:
        raise SystemExit("Unexpected signing certificate")

    with zipfile.ZipFile("build/aligned.apk") as built, zipfile.ZipFile(apk) as signed:
        entries = signed.namelist()
        if len(set(entries)) != len(entries) or any(name.startswith("lib/") or name.endswith(".so")
                                                    for name in entries):
            raise SystemExit("Duplicate entries or native libraries in Universal APK")
        if set(entries) - SIGNATURE_FILES != set(built.namelist()):
            raise SystemExit("APK file list differs from source build")
        for name in built.namelist():
            if signed.read(name) != built.read(name):
                raise SystemExit(f"APK content differs from source build: {name}")
    print(f"Verified {apk.name} against the source build and signing certificate")


if __name__ == "__main__":
    verify(Path(sys.argv[1]))
