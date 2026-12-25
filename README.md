# Thor Bluetooth Lag Fix

<img src="docs/img/icon.png" width="96" alt="Thor Bluetooth Lag Fix icon">

Fix late game sounds on aptX Adaptive earbuds and headphones on the AYN Thor.

The Thor puts aptX Adaptive earbuds and headphones in High Quality mode for most games. That mode is
built for music and delays every sound by about half a second. Gaming Mode removes the delay, but AYN
didn't ship a way to reach its setting. This app adds a button that opens Qualcomm's hidden settings
screen, which is already on every Thor.

1. Press **Open the sound setting**.
2. Tap **Set audio profile preference**.

   ![Step 2: tap Set audio profile preference](docs/img/step2.png)

3. Pick **Gaming Mode**.

   ![Step 3: pick Gaming Mode](docs/img/step3.png)

4. Go back. The setting stays on after a restart.

To undo it, pick **Auto-adjust** on the same screen.

To skip the guide, press and hold the app icon and tap **Open setting directly**. You can drag that
shortcut to your home screen.

## You don't need this app

The app only opens a screen that's already on your Thor. If you're comfortable with other tools, open
it yourself:

- **Activity launcher:** Install Activity Launcher from the Play Store, search for **aptxacu**, and
  open **aptxacuSettingsActivity**. You can also pin it to your home screen as a shortcut.
- **adb:** Run this command:
  ```
  adb shell am start -n com.qualcomm.qtil.aptxacu/.aptxacuSettingsActivity
  ```

Then tap **Set audio profile preference** and change it from **Auto-adjust** to **Gaming Mode**.

## Install

### On your Thor
1. Open Chrome on your Thor and go to **github.com/aashay/thor-bluetooth-lag-fix/releases/latest**.
2. Under **Assets**, tap the file that ends in **.apk** to download it.
3. Tap **Open** when the download finishes.
4. If Android blocks the install, tap **Settings**, turn on **Allow from this source**, and go back.
5. Tap **Install**. If Play Protect warns you about an unknown app, tap **More details**, then
   **Install anyway**. Play Protect shows this warning for every app that isn't in the Play Store.
6. Open **Thor Bluetooth Lag Fix** and press the green button.

### Obtainium
Tap **Add App**, paste `https://github.com/aashay/thor-bluetooth-lag-fix`, tap **Add**, then **Install**.
Obtainium will tell you when a new version is out.

### adb
```
adb install thor-bluetooth-lag-fix-v0.4.apk
```

## Which earbuds and headphones?

Only aptX Adaptive ones. If an aptX Adaptive pop-up appears when they connect, the fix works for you.
The setting doesn't affect devices that use AAC, SBC, LDAC or LE Audio.

## Measured results

I measured the round trip from the app to a microphone on a Thor with Genki Waveform earbuds.

| Output | Round trip |
|---|---|
| Thor speaker | 200 ms |
| aptX Adaptive, Gaming Mode | 241 ms |
| aptX Adaptive, High Quality | 521 ms |

High Quality also makes some apps queue about 380 ms of extra audio, so those games gain even more.
[Read the technical write-up](docs/TECHNICAL.md) for the cause, the evidence and a bug report for AYN.

## Is it safe?

The app requests no permissions; `AndroidManifest.xml` has no `<uses-permission>` lines. It has no
internet access, collects nothing and runs no background service. Its only action is to open
`com.qualcomm.qtil.aptxacu/.aptxacuSettingsActivity`, Qualcomm's own screen, where you make the change
yourself. The whole app is one file, `src/com/thorgameaudio/MainActivity.java`.

GitHub Actions builds every release from this source (`.github/workflows/release.yml`). Each release
lists the APK's SHA-256 checksum and the signing certificate's fingerprint.

## Known limits

- Qualcomm's switcher sometimes misses the audio of GeForce NOW and GameNative and falls back to
  High Quality. Reconnect your earbuds or headphones while the game is open to fix it.
- In Gaming Mode, the Thor may not connect to new Bluetooth controllers while sound plays. Pick
  Auto-adjust if a controller won't connect.
- Don't disable `com.qualcomm.qtil.aptxals`. It's a persistent system app; disabling it makes it crash
  at every boot, and Android's Rescue Party reboots the device.

## Build from source

You need JDK 17 or newer and the Android SDK with `build-tools;34.0.0` and `platforms;android-34`.
The build uses no Gradle and no third-party code.

```
ANDROID_SDK=/path/to/android-sdk ./build.sh
```

The APK lands in `build/thor-bluetooth-lag-fix.apk`. To sign a release, set `KEYSTORE`, `KS_PASS`,
`KEY_ALIAS` and, optionally, `KEY_PASS`. Without them, the script signs with a throwaway debug key.

## Disclaimer

This is a personal project, unrelated to my employer. It isn't affiliated with AYN or Qualcomm.
aptX is a trademark of Qualcomm Technologies.
