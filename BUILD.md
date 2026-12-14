# matube — build notes

Android downloader app (personal use). Kotlin, plain Android views, no Compose.

## What is in here
- `app/src/main/java/app/mahmoud/downloader/Theme.kt` — design tokens copied from OpenTubeX's `src/renderer/themes.css` (`.openTubeXDark`): bg #0F0F0F, card #1F1F1F, side nav #121212, text #EEE/#DDD/#999, accent #F34132, primary #C0453A. Also the shared widgets (chips, pills, cards, icon tiles, accent switch) and the thumbnail loader.
- `app/src/main/java/app/mahmoud/downloader/Sources.kt` — the multi-source layer: YouTube and SoundCloud search through the bundled yt-dlp engine, Twitch search and top streams over its public web endpoint, PeerTube through Sepia Search, podcasts through the Apple directory, plus an RSS/Atom reader and local subscriptions. No account or sign-in anywhere.
- `app/src/main/java/app/mahmoud/downloader/Core.kt` — download engine wrapper (yt-dlp), queue, MediaStore saving, gallery, prefs.
- `app/src/main/java/app/mahmoud/downloader/Main.kt` — the UI, laid out like OpenTubeX's phone app: dark top bar, five-tab bottom bar with the active pill (home, subscriptions, downloads with a counter, files, more), home grid with source chips, subscriptions list, download cards, files grid, settings sections.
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
`shot.ShotTest` writes screenshots of every tab, the player, the download sheet and a seeded result grid to `/tmp/shots`.

## Notes
- Downloads run through `youtubedl-android` (yt-dlp), except TikTok, which goes through `TikTok.kt` first. MP3 and 1080p merging need the ffmpeg package, which the app imports from the two `matube engine` helper apps.
- Files are saved through MediaStore into `Movies/matube`, `Music/matube`, `Pictures/matube`.
- Personal use only.
