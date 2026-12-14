# Instructions for Android Studio AI Agent

Continue this project into a production-quality native Android audio archive.

## Product identity

- App name: **Albaniy Zaria**
- Subtitle: **The Scholarly Audio Archive**
- Reciter metadata: Sheikh Albaniy Zaria
- Visual direction: champagne gold, antique gold, brushed silver, warm ivory and charcoal. Do not use the previous dark-green design.
- The Sheikh's photograph is a replaceable placeholder. Do not create or imply an authentic likeness. Use a genuine image only when supplied and authorised.

## Critical catalogue requirement

The complete audio library is stored across the 40+ public GitHub repositories listed in `repositories.json` under `AlbaniyCentre`. The list is expected to grow.

The project now includes:
- `repositories.json`: authoritative source list of repositories.
- `scripts/build_catalogue.py`: scanner that discovers every MP3 in every listed repository, including nested folders.
- `.github/workflows/refresh-catalogue.yml`: scheduled and manual GitHub Actions workflow that regenerates `catalogue/catalogue.json`.
- `MP3_CATALOGUE_SETUP.md`: setup and publishing instructions.

**Do not hard-code the 40 repository names or a fixed set of tracks in Kotlin.** The app must load the generated catalogue JSON. Each collection corresponds to a source repository. Each track record includes its original repository, branch, exact relative path, filename, jsDelivr `streamUrl`, and raw GitHub `fallbackUrl`.

The catalogue JSON currently in this starter is a setup placeholder. It does not yet contain the complete MP3 inventory. Before testing the full catalogue, the project owner must push this project to GitHub and run the included workflow, or run `python scripts/build_catalogue.py` locally. Never claim that all MP3 links have been populated or verified until that scan has completed successfully.

Configure the Android app to fetch the published JSON from the owner's actual public catalogue repository. Use a placeholder in development configuration only, and document exactly where to set the final URL. Do not invent the owner's catalogue repository URL.

Use `streamUrl` first and try `fallbackUrl` if playback fails. Preserve paths and filenames. Never bundle the MP3 files in the APK. Cache the last known good catalogue and retain it when a refresh fails. A failed scan must not be interpreted as a repository containing zero recordings.

## Android application requirements

1. Home dashboard with featured collection, search, recently played and continue listening.
2. Collection/category screens with track counts and sorted recordings.
3. Search across all collections and tracks.
4. Full player with seek bar, elapsed/remaining time, waveform or equalizer animation, play/pause, previous/next, shuffle, repeat, playback speed, sleep timer, queue and favourites.
5. AndroidX Media3 `MediaSessionService` background playback with lock-screen and notification controls.
6. Persistent favourites, history, playlists, queue and playback position using Room and DataStore.
7. Remote catalogue loading, ETag/cache support, last-known-good fallback and manual refresh.
8. AdMob banner/native/interstitial/app-open placements, frequency caps and consent/privacy compliance. Keep ad settings remote-configurable and never interrupt active playback.
9. Light/dark/system themes. Dark theme should use charcoal, black, brushed gold and silver.
10. Offline/error states, retry, broken-link reporting, accessibility, tablet layouts and tests.

## Link validation and reliability

- Validate a representative set of generated stream URLs with HTTP range requests and confirm audio content types before release.
- Do not mark a URL as verified merely because it was constructed from a GitHub path.
- Handle CDN cache delay, 404, rate limits and temporary network failures gracefully.
- Do not scan all 40+ source repositories every time the app opens. The GitHub Actions workflow maintains the central JSON catalogue. The app downloads that one JSON file and caches it.
- Make sure new repositories and new MP3 uploads appear after the next catalogue refresh without an app update.

## Completion criteria

Make the app compile, run Gradle tests, test playback and background controls, and document any remaining TODOs. Keep the existing package name unless the owner explicitly changes it: `com.albaniyzaria.audio`.
