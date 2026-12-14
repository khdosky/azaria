#!/usr/bin/env python3
"""Discover MP3 files in the configured public GitHub repositories."""
import json
import os
import re
import sys
import time
import urllib.error
import urllib.parse
import urllib.request
from datetime import datetime, timezone
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
CONFIG = json.loads((ROOT / "repositories.json").read_text(encoding="utf-8"))
OWNER = CONFIG["owner"]
REPOS = CONFIG["repositories"]
TOKEN = os.getenv("GITHUB_TOKEN", "").strip()
OUT = ROOT / "catalogue" / "catalogue.json"
API = "https://api.github.com"


def api_get(url):
    headers = {
        "Accept": "application/vnd.github+json",
        "User-Agent": "AlbaniyZaria-Catalogue-Builder",
        "X-GitHub-Api-Version": "2022-11-28",
    }
    if TOKEN:
        headers["Authorization"] = f"Bearer {TOKEN}"
    req = urllib.request.Request(url, headers=headers)
    for attempt in range(4):
        try:
            with urllib.request.urlopen(req, timeout=45) as response:
                return json.loads(response.read().decode("utf-8"))
        except urllib.error.HTTPError as exc:
            body = exc.read().decode("utf-8", errors="replace")
            if exc.code in (403, 429) and attempt < 3:
                wait = int(exc.headers.get("Retry-After", 10 * (attempt + 1)))
                print(f"Rate limited. Waiting {wait}s...", file=sys.stderr)
                time.sleep(wait)
                continue
            raise RuntimeError(f"GitHub API {exc.code} for {url}: {body[:500]}") from exc
        except Exception:
            if attempt == 3:
                raise
            time.sleep(2 * (attempt + 1))


def safe_id(value):
    value = re.sub(r"[^A-Za-z0-9_-]+", "-", value).strip("-")
    return value or "collection"


def encoded_path(path):
    # Encode spaces, apostrophes, parentheses and Unicode while retaining folders.
    return "/".join(urllib.parse.quote(part, safe="-._~") for part in path.split("/"))


collections = []
tracks = []
errors = []
for index, repo in enumerate(REPOS, start=1):
    print(f"[{index}/{len(REPOS)}] Scanning {OWNER}/{repo}")
    try:
        metadata = api_get(f"{API}/repos/{OWNER}/{urllib.parse.quote(repo, safe='')}")
        branch = metadata["default_branch"]
        branch_for_api = urllib.parse.quote(branch, safe="")
        tree = api_get(f"{API}/repos/{OWNER}/{urllib.parse.quote(repo, safe='')}/git/trees/{branch_for_api}?recursive=1")
        if tree.get("truncated"):
            raise RuntimeError("GitHub returned a truncated file tree. Catalogue generation stopped to avoid silently missing recordings.")
        collection_id = safe_id(repo)
        repo_tracks = []
        for item in tree.get("tree", []):
            path = item.get("path", "")
            if item.get("type") != "blob" or not path.lower().endswith(".mp3"):
                continue
            encoded = encoded_path(path)
            stream = f"https://cdn.jsdelivr.net/gh/{OWNER}/{repo}@{urllib.parse.quote(branch, safe='-._~')}/{encoded}"
            raw = f"https://raw.githubusercontent.com/{OWNER}/{repo}/{urllib.parse.quote(branch, safe='-._~')}/{encoded}"
            filename = path.rsplit("/", 1)[-1]
            title = re.sub(r"\.mp3$", "", filename, flags=re.IGNORECASE).replace("_", " ").replace("-", " ").strip()
            track = {
                "id": f"{collection_id}-{len(repo_tracks)+1:05d}",
                "collectionId": collection_id,
                "collectionName": repo,
                "title": title or filename,
                "fileName": filename,
                "repository": repo,
                "branch": branch,
                "path": path,
                "sizeBytes": item.get("size"),
                "streamUrl": stream,
                "fallbackUrl": raw
            }
            repo_tracks.append(track)
        collections.append({
            "id": collection_id,
            "name": repo,
            "repository": repo,
            "defaultBranch": branch,
            "trackCount": len(repo_tracks)
        })
        tracks.extend(repo_tracks)
        print(f"    Found {len(repo_tracks)} MP3 file(s)")
    except Exception as exc:
        errors.append({"repository": repo, "error": str(exc)})
        print(f"    ERROR: {exc}", file=sys.stderr)

# Never replace a previously good catalogue if a repository failed. This avoids
# publishing an incomplete archive when GitHub is temporarily unavailable.
if errors:
    print("\nCatalogue not written because one or more repositories failed:", file=sys.stderr)
    for err in errors:
        print(f"- {err['repository']}: {err['error']}", file=sys.stderr)
    sys.exit(1)

catalogue = {
    "schemaVersion": 1,
    "app": "Albaniy Zaria",
    "owner": OWNER,
    "generatedAt": datetime.now(timezone.utc).isoformat(),
    "repositoryCount": len(collections),
    "collectionCount": len(collections),
    "trackCount": len(tracks),
    "collections": collections,
    "tracks": tracks
}
OUT.parent.mkdir(parents=True, exist_ok=True)
OUT.write_text(json.dumps(catalogue, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
print(f"\nCreated {OUT.relative_to(ROOT)} with {len(collections)} collections and {len(tracks)} MP3 files.")
