# Releasing (maintainer notes)

## One-time: create the release signing key
Keep this file and its password **private and backed up** (password manager + offline copy).
Every future update must be signed with the same key, or users can't update.

```
keytool -genkeypair -keystore thor-bluetooth-lag-fix-release.jks -alias release \
  -keyalg RSA -keysize 4096 -validity 36500 -dname "CN=Thor Bluetooth Lag Fix"
```

Add these GitHub repo secrets (Settings → Secrets and variables → Actions):
- `KEYSTORE_B64`: output of `base64 -i thor-bluetooth-lag-fix-release.jks`
- `KS_PASS`: keystore password
- `KEY_ALIAS`: `release`
- `KEY_PASS`: key password (same as KS_PASS if you didn't set a separate one)

## Each release
1. Bump `android:versionCode` (+1) and `android:versionName` in `AndroidManifest.xml`.
2. Commit, then tag and push:
   ```
   git tag v0.3 && git push origin main v0.3
   ```
3. GitHub Actions builds, signs and creates the Release with the APK and SHA256SUMS.txt.
4. Check the release page, then post the link.
