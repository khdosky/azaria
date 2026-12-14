# Complete MP3 catalogue setup

This project now includes an automated scanner for all 40 repositories listed in `repositories.json` under the `AlbaniyCentre` GitHub account.

## What it does

- Scans each repository's default branch using the GitHub API.
- Finds every file whose extension is `.mp3`, regardless of letter case.
- Includes MP3 files inside nested folders and preserves their exact relative paths.
- Creates one collection per repository and one track record per MP3.
- Builds jsDelivr streaming URLs and a `raw.githubusercontent.com` fallback URL.
- Stops without replacing the last good catalogue if any repository cannot be scanned or GitHub reports a truncated tree.

The MP3 files remain in their original GitHub repositories. The generated JSON is an index of all recordings and their stream URLs. It does not copy the audio files into the Android APK or into this project.

## Generate the catalogue locally

From the project root, run:

```bash
python scripts/build_catalogue.py
```

Python 3 is required. The script writes the complete result to:

```text
catalogue/catalogue.json
```

For public repositories, no personal access token is required for a one-off run, although GitHub applies API rate limits. If necessary, set `GITHUB_TOKEN` to a GitHub token with read access to the source repositories.

## Automatic refresh on GitHub

1. Create a new GitHub repository for this app's catalogue project, or push this project to an existing repository.
2. Keep the `repositories.json`, `scripts/` and `.github/workflows/` paths unchanged.
3. In the new repository, open **Settings → Actions → General**. Ensure workflows are allowed to run and the workflow has permission to write repository contents. The workflow file also requests `contents: write`.
4. Open **Actions → Refresh Albaniy Zaria MP3 catalogue → Run workflow**.
5. When it completes, check `catalogue/catalogue.json`. The workflow also refreshes it every 12 hours and when the repository list or scanner changes.
6. Make the catalogue repository public if the Android app is to download the JSON without authentication.

If the catalogue project repository is `YOUR_ACCOUNT/YOUR_CATALOGUE_REPO` and its default branch is `main`, the app can fetch:

```text
https://raw.githubusercontent.com/YOUR_ACCOUNT/YOUR_CATALOGUE_REPO/main/catalogue/catalogue.json
```

Replace the placeholders with the actual account and repository name. Do not leave placeholder URLs in the released app.

## Android Studio agent requirements

- Parse the `collections` and `tracks` arrays from the generated JSON.
- Use `streamUrl` as the primary playback URL and `fallbackUrl` only after a primary URL failure.
- Keep `collectionName`, `repository`, `path`, and `fileName` available for display, diagnostics and reporting.
- Do not assume the initial 40 repositories are the permanent limit. The agent should read the generated catalogue rather than hard-code the repository list in Kotlin.
- Cache the last successfully downloaded catalogue. If refresh fails, continue using that cached catalogue.
- Do not treat a failed repository scan as an empty collection. The generator fails the run rather than publishing an incomplete catalogue.
- Test representative URLs using HTTP range requests and confirm that the response is audio before release. A URL generated from a file path is not proof that the CDN currently serves it successfully.

## Adding more repositories

Add the exact repository name to the `repositories` array in `repositories.json`, commit and push. The workflow will scan it during the next run. Repository names must belong to the configured `owner` unless the script is deliberately extended to support multiple owners.
