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

## Signing
`app/build.gradle` signs release with `KS_FILE` / `KS_PASS_FILE` (defaults `/workspace/keys/keyboard.jks`
and `.pass`). Those files are not in this workspace, so local builds are debug-signed: installing one
over a differently-signed build needs an uninstall first. The repository's GitHub token cannot write
Actions secrets, so a workflow-signed APK needs the keystore supplied another way.
