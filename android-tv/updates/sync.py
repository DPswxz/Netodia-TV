#!/usr/bin/env python3
"""Mirror the newest compatible Netodia TV release, keeping the preceding APK."""
import hashlib
import json
import os
from pathlib import Path
import re
import tempfile
from urllib.request import Request, urlopen

ROOT = Path("/srv/netodia-updates")
PUBLIC = ROOT / "public"
REPO = "DPswxz/Netodia-TV"
NAME = re.compile(r"Netodia-TV-v([0-9]+\.[0-9]+\.[0-9]+-tv)-([1-9][0-9]{0,8})-armeabi-v7a\.apk")


def fetch(url):
    response = urlopen(Request(url, headers={"User-Agent": "Netodia-TV-mirror"}), timeout=30)
    if not response.url.startswith(("https://api.github.com/", "https://github.com/",
                                    "https://release-assets.githubusercontent.com/")):
        response.close()
        raise ValueError("Untrusted release host")
    return response


def candidates(releases):
    for release in releases:
        if release["draft"]:
            continue
        for asset in release["assets"]:
            match = NAME.fullmatch(asset["name"])
            if not match or asset["state"] != "uploaded":
                continue
            version, code = match.groups()
            if release["tag_name"] != "v" + version:
                continue
            url = f"https://github.com/{REPO}/releases/download/v{version}/{match[0]}"
            if (asset["browser_download_url"] != url or not 0 < asset["size"] <= 100 * 1024**2
                    or not re.fullmatch(r"sha256:[a-f0-9]{64}", asset["digest"] or "")):
                raise ValueError("Invalid asset metadata")
            yield dict(packageName="com.netodia.tv", version=version, versionCode=int(code),
                       size=asset["size"], apk=match[0], sha256=asset["digest"][7:])


def save(path, data):
    with tempfile.NamedTemporaryFile(dir=ROOT) as tmp:
        tmp.write(data)
        tmp.flush()
        os.fsync(tmp.fileno())
        os.fchmod(tmp.fileno(), 0o644)
        os.link(tmp.name, tmp.name + ".ready")
        os.replace(tmp.name + ".ready", path)


def sync():
    with fetch(f"https://api.github.com/repos/{REPO}/releases?per_page=10") as response:
        releases = json.loads(response.read(1024 * 1024))
    record = max(candidates(releases), key=lambda item: item["versionCode"])
    manifest = PUBLIC / "latest.json"
    previous = json.loads(manifest.read_text()) if manifest.exists() else None
    apk = PUBLIC / record["apk"]
    if previous:
        if previous["versionCode"] >= record["versionCode"] and previous != record:
            raise ValueError("Refusing rollback or conflicting version code")
        if previous == record and apk.is_file() and apk.stat().st_size == record["size"]:
            with apk.open("rb") as stream:
                if hashlib.file_digest(stream, "sha256").hexdigest() == record["sha256"]:
                    return
    url = f"https://github.com/{REPO}/releases/download/v{record['version']}/{apk.name}"
    with fetch(url) as response:
        data = response.read(record["size"] + 1)
    if len(data) != record["size"] or hashlib.sha256(data).hexdigest() != record["sha256"]:
        raise ValueError("Release verification failed")
    save(apk, data)
    save(manifest, (json.dumps(record, indent=2) + "\n").encode())
    for path in PUBLIC.iterdir():
        if NAME.fullmatch(path.name) and path != apk and previous and path.name != previous["apk"]:
            path.unlink()
    print("Published", apk.name)


if __name__ == "__main__":
    sync()
