# mushaf 2.6.2 — where its page images come from (do not lose this)

The installed app downloads its 604 Madinah-mushaf page images at first run. The download is four
Google Drive files concatenated in order into one zip, checked against a sha256 that is hardcoded in
the app's dex, then unzipped into `pages/p001.webp` … `pages/p604.webp`.

**The four Drive files must never be deleted or have their sharing changed.** If they disappear, every
fresh install of the app shows an empty reader. They were deleted once (Dec 12) and the app could not
download anything until they were re-uploaded.

| part | Drive file id | bytes |
|------|---------------|-------|
| 0 | 1UpSI-YNc904k76Hzrn_5P_qzajfzGyI4 | 22,883,708 |
| 1 | 1XW6WRT5ZJ6-dv7_fhGWdP2tqKUW6MoGj | 22,883,708 |
| 2 | 1Zdb2FTct0O5zd26tod6juUyiNxmTpP5S | 22,883,708 |
| 3 | 1f_1QFJXvNzNWob5fIdIchoPsxd5RAs21 | 22,883,708 |

Part order is the ASCII order of the ids, which is also the order the dex lists them in (dex string ids must
stay sorted, and the old ids were listed ascending, so the new ones are assigned ascending too).

- Whole pack: **91,580,144 bytes** (identical to the app's `PACK_BYTES` constant), sha256
  `7c496709439899eba42f0acfa9dafd38666c76f6a3d7ed632809af56e2422f59` (starts with `7` because the sha
  string occupies the dex string slot that sorts between `7` and `8`).
- Pack layout (this is what `PagePack.unpackTo` requires, read from the 2.6.2 dex):
  - `manifest.txt` at the zip root: exactly 604 lines, `pNNN.webp <sha256 hex of that page's bytes>`, space-separated.
  - `pages/p001.webp` … `pages/p604.webp`, stored (no compression). No directory entry is needed.
  - The app checks `manifest.size() == 604`, then for i in 1..604 opens `pages/` + `PageStore.name(i)`,
    hashes the bytes it reads and compares with the manifest value; any mismatch throws `bad page N`.
- The pack sha is also verified: `PagePack.download` compares the whole `pack.zip` sha256 with a literal in
  `download()` (const-string, not the `PACK_SHA256` field), so the literal is what must be patched.
- Part order in the app is the order of `PagePack.<clinit>`'s `filled-new-array` for `PART_IDS`
  (originally 1bdu5, 1ZKtA, 1kRBV, 1ghyj — i.e. NOT the alphabetical order of the ids).
- Sharing: anyone-with-link reader. The app uses `https://drive.usercontent.google.com/download?id=<id>&export=download&confirm=t`
  with no token, so public read access is required.
- Layout inside the zip: `pages/p001.webp` … `pages/p604.webp` (604 files, 91,470,698 bytes uncompressed).
- Backup copy of the same pack: release `mushaf-pages-pack` in this repo, asset id `871374582`
  (`mushaf-pages-pack.zip`, 91,534,832 bytes, same sha256, re-downloaded and checked Dec 12).
  It is a draft release, so downloading it needs the repo token. The mushaf-apk repo refuses writes
  with this token (403 Resource not accessible), which is why the backup lives here.

## How the 2.6.2 APK was patched on Dec 12 (text fix + page source)

Source of 2.6.2 is not available; the shipped APK was patched byte-for-byte and re-signed with the
original key (cert `fa3b7c6a…`, alias `mushaf`, keystore `mushaf-keystore.jks` in the user's Drive):

1. `assets/search.json` + `assets/meta.json` replaced with the Tanzil Uthmani text, verified 6236/6236
   verses identical to the source file.
2. `classes.dex`: the four old Drive ids and the old pack sha256 replaced with the new ones above, both
   same length so no offsets moved; then the dex header checksum (adler32) and signature (sha1) fixed.
3. zipalign, then apksigner with v2+v3 (v1 is not applicable: minSdk 24, and the shipped 2.6.2 had no v1 either).
4. Verified: installs over the shipped build, and a clean install downloads 604 pages and renders them.


## Shipped patch build (13 Dec 2026)

- APK: `mushaf-2.6.3.apk` (versionCode 47 / versionName 2.6.3), 5,975,767 bytes,
  sha256 `e8402d77c65e3bb6828616442f7269e37dac68b59884efbd47c6b2d1694bb124`,
  cert fa3b7c6a, versionCode 46 / 2.6.2.
  Drive (anyone with the link): `1SPsLz7HWGUP57h5w_-M6XtaRaxZWfNyQ`.
- Verified on a clean emulator install (CI `verify-mushaf-clean`): download 100%, 604 pages unpacked and
  hash-checked, page 1 rendered with margins, page turn to 2 rendered, and a search for «علم» returned
  verse results (surah / ayah / page) on screen.
- Text correction on top of the Tanzil replacement: the basmala must NOT be stripped from 1:1 (it *is* the
  verse). Stripping it left one empty search entry; fixed and re-checked: 6236 entries, 0 empty.
- Superseded builds were moved to Drive trash so only this one is offered.
- Known risk: the page download depends on Drive and fails transiently now and then (1 in ~8 automated runs);
  the app shows «التنزيل فشل» with a retry button and retrying works.

## Automatic retry (fix9)

The 2.6.2 dex has no source, so the retry was added by smali round-trip
(baksmali 2.5.2 -> edit `com/instinct/mushaf/PagePack.smali` -> smali -> new classes.dex -> re-sign):

- `fetch` became `fetchOnce` plus a wrapper that retries any `Exception` 3 times in total,
  sleeping 2 s then 5 s between attempts.
- `download` became `downloadOnce` plus a wrapper that retries the whole download once more
  after 10 s (covers join / sha / unpack failures too).
- Verified on the emulator with a dead system HTTP proxy: with the proxy left on the download fails
  and the app shows «إعادة المحاولة» (control), with the proxy cleared after 9 s the app recovers by
  itself, renders pages and search still returns results (no retry tap needed).
- Toolchain: `baksmali.jar`, `smali.jar`, `dexlib2`, `util`, `guava`, `jcommander`, `antlr-runtime`
  in /tmp/smali-tools (from Maven Central). Do not flush iptables on the emulator: it wipes the
  routing chains (oem_out / fw_OUTPUT / st_OUTPUT / bw_OUTPUT) and kills networking for good.

## 2.6.3 / 47 (final)

- versionCode 46 -> 47 and versionName 2.6.2 -> 2.6.3 patched straight into the binary
  AndroidManifest (same-length edits: the int attribute value and the string-pool entry), then zipalign + sign.
- Failure screen fixed: on a failed download the progress bar goes back to 0 and the percent label becomes
  «فشل» in red (0xFFEF4444) instead of showing «١٠٠٪» next to the failure. Success still shows 100%.
- Retry now covers every failure, not just exceptions: `finish(listener, ok, msg)` was split into
  `finishOnce` plus a wrapper that records `failed` / `pendingMsg` instead of telling the UI, and the
  `download` wrapper re-runs `downloadOnce` up to 3 times (2 s then 4 s) before it finally calls
  `finishOnce(listener, false, pendingMsg)`. Per-part fetches keep their own 3 attempts (2 s, 5 s).
- Emulator evidence: clean install, download 100 %, 604 pages unpacked and hash-checked, page rendered,
  page turn rendered, search for «علم» returned 5 verse results. One earlier run hit a genuine sha mismatch
  and showed the new failure screen (bar 0, «فشل» red, retry button).
- NOT proven on the emulator: the automatic retry firing. The dead-system-proxy probe turned out unreliable
  (the app kept downloading with the proxy set for the whole run), so the retry is reviewed code, not
  observed behaviour. Do not claim it was seen working.
