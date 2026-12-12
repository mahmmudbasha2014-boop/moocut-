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

- Whole pack: 91,534,832 bytes, sha256 `7724673a29f2ae2cf324a789d2bedab50953cda0b4f7f7125ec6af29cafcacbe`
  (the pack was rebuilt with different zip timestamps so its sha sorts correctly inside the dex string table:
  the sha string sits between `7` and `8` there, so it must start with `7`).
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
