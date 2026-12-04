# matube — build notes

Android downloader app (personal use). Kotlin, plain Android views, no Compose.

## What is in here
- `app/src/main/java/app/mahmoud/downloader/Core.kt` — download engine wrapper (yt-dlp), queue, MediaStore saving, gallery, prefs.
- `app/src/main/java/app/mahmoud/downloader/Main.kt` — the whole UI (home, in-app browser, downloads, files, settings).
- `app/src/main/java/app/mahmoud/downloader/DlService.kt` — foreground service + progress notification.
- `app/src/main/java/app/mahmoud/downloader/TikTok.kt` — TikTok reader: pulls the post out of the page data TikTok serves and downloads the file itself, so TikTok does not depend on the engine's extractor. Falls back to the engine when the page gives nothing.
- `app/src/main/java/app/mahmoud/downloader/Player.kt` — small video/audio player.
- `app/src/main/res/` — icons, launcher shortcuts, strings.
- `app/src/test/java/shot/` — Robolectric unit tests and the screenshot test that renders the four tabs to /tmp/shots.

## Requirements
- JDK 17
- Gradle 8.7 (or the wrapper)
- Android SDK: platform 34, build-tools 34.0.0

Create `local.properties` with `sdk.dir=/path/to/Android/Sdk`.

## Build
```
gradle assembleRelease -x lintVitalAnalyzeRelease -x lintVitalReportRelease -x lintVitalRelease
```
Then align and sign with your own key:
```
zipalign -f -p 4 app/build/outputs/apk/release/app-release-unsigned.apk aligned.apk
apksigner sign --ks your.jks --ks-key-alias matube --out matube.apk aligned.apk
```
Keep the same signing key between versions, otherwise an update will not install over the previous app.

## Test
```
gradle testDebugUnitTest
```
`shot.ShotTest` writes screenshots of the four tabs to `/tmp/shots`.

## Notes
- Downloads run through `youtubedl-android` (yt-dlp), except TikTok, which goes through `TikTok.kt` first. MP3 and 1080p merging need the ffmpeg package, which the app imports from the two `matube engine` helper apps.
- Files are saved through MediaStore into `Movies/matube`, `Music/matube`, `Pictures/matube`.
- Personal use only.
