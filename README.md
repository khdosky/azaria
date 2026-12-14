# Albaniy Zaria — The Scholarly Audio Archive

Native Android starter project using Kotlin, Jetpack Compose and AndroidX Media3, with an automated GitHub MP3 catalogue builder.

## Open in Android Studio

1. Extract this ZIP.
2. Open the `AlbaniyZaria` folder in Android Studio.
3. Allow Gradle sync to finish.
4. Connect an Android phone or start an emulator.
5. Run the `app` configuration.

## Complete audio library

The audio remains in the source repositories under the `AlbaniyCentre` GitHub account. The project includes a list of 40 repositories in `repositories.json` and a Python script that scans them for every `.mp3` file, including files inside subfolders.

The scanner generates `catalogue/catalogue.json`, containing one collection per repository and one track record per MP3. Each track has a jsDelivr streaming URL and a raw GitHub fallback URL. The audio files are not copied into the APK.

**Important:** The catalogue file in this starter is a placeholder until the first successful scan. Follow `MP3_CATALOGUE_SETUP.md` to run the scanner or configure the included GitHub Actions workflow. The app agent must connect the Android app to the published JSON URL after you create your catalogue repository.

## Automatic updates

The included workflow can be run manually, runs every 12 hours, and runs when the repository list or scanner changes. New MP3 files and repositories added to `repositories.json` will be included after the next successful refresh. The workflow refuses to publish a partial catalogue if a repository scan fails.

## Design

- Champagne gold, antique gold, silver and ivory.
- App name: Albaniy Zaria.
- Subtitle: The Scholarly Audio Archive.
- Use only an authentic, authorised Sheikh photograph when supplied.

## Android Studio agent

Give `ANDROID_STUDIO_AGENT_PROMPT.md` and the complete project folder to your Android Studio AI agent. The prompt explains how to connect the app to the generated catalogue and the remaining production requirements.

## Package name

`com.albaniyzaria.audio`
