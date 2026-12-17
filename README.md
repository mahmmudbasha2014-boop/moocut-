# salawati 2.11 patch (16 Dec 2026)

Gap found: BootReceiver and WatchdogReceiver never started KeepAliveService, so after a reboot (or after MIUI kills the app) the foreground keep-alive service stayed down until Mahmoud opened the app manually.

Patch (smali, applied to a full apktool decode of salawati-2.10.apk, sha256 d4e80d07...90eb):
- BootReceiver.onReceive: after `Jobs.schedule(p1)` add `invoke-static {p1}, Lapp/mahmoud/muezzin/KeepAliveService;->ensureRunning(Landroid/content/Context;)V`
- WatchdogReceiver.onReceive: same call at method start
- apktool.yml: versionCode 21, versionName 2.11

Build: apktool b -> zipalign (LD_LIBRARY_PATH=/tmp/tooling/sdk/platform-tools/lib64 for libc++) -> apksigner with muezzin-release.jks.
Blocker: the vault passphrase for "مؤذن: كلمة سر مفتاح توقيع التطبيق (Drive muezzin-release.jks)" does NOT open the keystore (keytool: keystore password was incorrect). 2.10 cert SHA-256 = a613fe176c2a1f4340ad9124d73a5b2fa41f92d5be2fb32dc3b657f21c91f9c9 (SHA-1 072dceefdced225ce7d7252e192001a3a84fbfff).
Unsigned patched APK kept at /workspace/salawati-2.11-unsigned.apk (13,907,040 bytes).
