# Keyboard CI runbook

## A new keyboard on a fresh emulator: install, reboot, list, set
The input method manager reads its IME list at boot. A package installed afterwards can be
present and correct (manifest, service, subtypes) and still never appear in `ime list`, so
`ime enable` answers "Unknown input method".

The order that works, every time:

1. `adb install -r <apk>`
2. `adb reboot` and wait for `sys.boot_completed=1`, then sleep ~10 s
3. `adb shell ime list -a -s`   # the package must be listed now
4. `adb shell ime enable <pkg>/.KeyboardService`
5. `adb shell ime set <pkg>/.KeyboardService`
6. check `settings get secure default_input_method` reads the same component

Without the reboot step the rest is noise. This was the whole story on 20 Dec: the manifest
had always been correct.

## Tapping keys: coordinates, not node text
KeyPadView draws its keys on a canvas, so uiautomator sees no text nodes and `tapKey "<letter>"`
finds nothing. Tap by coordinates. The user presses with a finger, not with an accessibility node.

## Signing — the release key of record
Created 20 Dec 2026. Every build from 1.1 on is signed with it, so updates install over each other.

| what | value |
|---|---|
| keystore | `/workspace/keys/keyboard-release.jks` (alias `keyboard`, RSA 4096, SHA384withRSA) |
| password | `/workspace/keys/keyboard-release.pass` (mode 600) and the vault item `keyboard release keystore (com.mahmoud.bigkeyboard)` |
| backup | encrypted with AES-256-CBC / PBKDF2 200k and stored in Drive `bashahana642@gmail.com` as `keyboard-release.jks.enc` |
| certificate SHA-256 | `F9:C5:DB:16:03:0D:D6:F5:2C:CC:55:57:A4:B8:40:73:FF:A3:F6:AA:B8:51:29:F9:4F:C7:9F:40:18:6C:35:87` |
| SHA-1 | `28:A3:A0:11:0B:8C:E4:E5:55:22:D4:F0:CF:2E:CF:25:22:17:23:CE` |
| MD5 | `CE:07:84:19:DB:C1:6D:C6:A9:28:00:0A:5D:5E:A0:99` |
| valid | 20 Dec 2026 → 12 Dec 2056 |

If the key is ever lost, this fingerprint is what to look for: an installed APK whose signer digest
matches it came from this key; one that does not cannot be updated in place.

Build a release APK:

```
KS_FILE=/workspace/keys/keyboard-release.jks KS_PASS_FILE=/workspace/keys/keyboard-release.pass \
ANDROID_HOME=... JAVA_HOME=... ./gradlew assembleRelease
```

The repository's GitHub token cannot write Actions secrets (`403 Resource not accessible by personal
access token` on `/actions/secrets`), so the workflow cannot sign by itself; it ships a prebuilt APK.
