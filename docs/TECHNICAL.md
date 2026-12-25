# Why Bluetooth game audio lags on the AYN Thor

This write-up explains the cause, the evidence and the fix. It also includes a bug report for AYN and
Qualcomm. **Confirmed** claims are backed by code, logs or measurements. **Inferred** claims are
likely but unproven.

Test setup: AYN Thor (Android 13, Snapdragon 8 Gen 2), Genki Waveform earbuds (aptX Adaptive),
December 2026.

## Summary

The Bluetooth radio isn't the problem. Qualcomm's aptX switcher, `com.qualcomm.qtil.aptxals`
(a system app, version 5.0.33), picks the aptX Adaptive **High Quality** profile for almost every game.
High Quality adds about 320 ms in the codec. In many apps it also inflates the app's audio buffer by
about 380 ms. **Gaming Mode** removes both penalties, but the switcher rarely picks it, and AYN ships
no visible way to change the setting.

## Cause

1. **Confirmed.** On Auto-adjust, the switcher picks Gaming Mode only if the focused app's audio
   track runs on Android's FAST mixer. It never checks whether the app is a game. Emulators,
   GeForce NOW and GameNative use normal tracks, so they get High Quality.
2. **Confirmed.** In High Quality, the Bluetooth stack logs
   `btif_av_get_audio_delay: Updating Aptx Adaptive specific delay: 3200` (320 ms). In Gaming Mode
   it logs `700` (70 ms).
3. **Confirmed.** AYN ships the switcher's per-app list empty. Qualcomm's settings screen,
   `com.qualcomm.qtil.aptxacu/.aptxacuSettingsActivity`, exists on the Thor but has no icon and no
   entry in Settings.
4. **Confirmed.** Android's standard low-latency switch doesn't work on the Thor's Bluetooth audio
   driver (`setLatencyMode(LOW) returned -38`), so the usual game path can't help.

## Why High Quality costs twice

Android sizes a normal app's audio buffer from the latency the output reports when its stream opens.
The Bluetooth output reports 341 ms when it opens in High Quality and 91 ms in Gaming Mode. Apps that
keep their buffer full therefore queue about 380 ms of extra sound in High Quality.

Hades II through GameNative:

| Output when the stream opened | App buffer | Reported output latency |
|---|---|---|
| Bluetooth, High Quality | 18,278 frames (381 ms) | 341 ms |
| Bluetooth, Gaming Mode | 5,772 frames (120 ms) | 91 ms |
| Thor speaker | 2,886 frames (60 ms) | 21 ms |

Switching modes mid-stream fixes the codec delay but not the buffer. **Gaming Mode must be on when
the sound starts.** GeForce NOW showed the same 381 ms buffer; NVIDIA's app isn't the cause.

## Measurements

A test app played a chirp and recorded it through the Thor's microphone. Each result is the median
of 20 detections, with an interquartile range under 0.2 ms.

| Output | Round trip | Compared with the speaker |
|---|---|---|
| Thor speaker, normal track | 199.9 ms | — |
| Thor speaker, FAST track | 58.0 ms | −142 ms |
| aptX Adaptive, High Quality | 520.9 ms | +321 ms |
| aptX Adaptive, Gaming Mode | 241.2 ms | +41 ms |

Listening tests matched: melonDS, Azahar and Hades II sounded in sync with Gaming Mode and late with
High Quality.

## Fix

1. Open `com.qualcomm.qtil.aptxacu/.aptxacuSettingsActivity` with the Thor Bluetooth Lag Fix app, any
   activity launcher, or adb:
   ```
   adb shell am start -n com.qualcomm.qtil.aptxacu/.aptxacuSettingsActivity
   ```
2. Tap **Set audio profile preference** and pick **Gaming Mode**. The setting survives reconnects and
   restarts (confirmed). To undo it, pick **Auto-adjust**.

To limit the change to chosen games, use **Set application audio profile preference** instead. The
per-app list only works for apps whose audio the switcher can see (see below).

The fix only applies to aptX Adaptive earbuds and headphones. AAC, SBC, LDAC and LE Audio devices
don't use this setting.

**Trade-off (confirmed in logs).** In Gaming Mode, the switcher sets Bluetooth to `SCAN_MODE_NONE`.
That may stop Bluetooth controllers from connecting while headphones play (inferred). Built-in
controls and USB controllers are unaffected.

## Known gaps

1. **Confirmed.** If the focused app has no audio playing, the switcher always picks High Quality.
   It ignores both the global setting and the per-app list.
2. **Confirmed.** The switcher checks only the first process it finds for the focused app.
   GeForce NOW plays sound from `com.nvidia.geforcenow:RemoteVideoProcess`, and GameNative plays it
   from a native PulseAudio process. The switcher often concludes these apps are silent, so it picks
   High Quality and flips back and forth, with a short dropout on each flip.
3. **Confirmed.** GeForce NOW keeps its audio buffer when the output changes, so a stream that started
   in High Quality stays slow until you start a new session. GameNative rebuilds its buffer when the
   output changes.
4. **Inferred.** A switch from High Quality to Gaming Mode during playback once silenced the earbuds
   until they reconnected.

**Workaround.** If a game still sounds late, reconnect your earbuds or headphones while the game is
open. For GeForce NOW, connect them before you start the game session.

## Don't disable the switcher

Don't run `pm disable-user com.qualcomm.qtil.aptxals`. It's a persistent system app, so Android
starts it anyway. With its components disabled, it crashes at boot
(`Tried to schedule job for non-existent component ... aptxalsNotify`), and Android's Rescue Party
reboots the device. Repeated crashes escalate toward a settings reset and a factory-reset prompt.
This happened during testing and was reversed immediately.

## Bug report for AYN and Qualcomm

**Title:** aptX Adaptive stays in High Quality for games. The switcher misses multi-process apps and
ignores the user's override.

**Steps:** Pair aptX Adaptive headphones. Open melonDS, Azahar, GeForce NOW or GameNative and play a
sound. Run `adb shell dumpsys activity service com.qualcomm.qtil.aptxals/.aptxalsService`. It reports
`HIGH_QUALITY`, and logcat shows `Aptx Adaptive specific delay: 3200`.

**Expected:** A gaming handheld uses Gaming Mode for games.

**Suggested fixes, in priority order:**
1. In `aptxalsAudioMonitor.checkFocusedProcess`, match audio by UID, covering every process of the app
   (including native children), not just the first process found.
2. Honour the user's global and per-app setting even when the app is briefly silent.
3. Default to Gaming Mode, or ship a per-app list, for the emulators and streaming apps the Thor is
   sold for. Treat `android:appCategory="game"` as a Gaming signal.
4. Add a Settings entry for the aptX screen, which already exists.
5. Optionally, implement `setLatencyMode` in the Bluetooth audio driver.

## Ruled out

- **Wi-Fi interference, A2DP offload and Bluetooth firmware.** Gaming Mode on the same hardware
  measured only 41 ms slower than the speaker.
- **NVIDIA and GameNative.** Their large buffers come from Android's sizing rule described above.

## Open questions

- Why the Odin 2 Portal feels faster, even with non-aptX headphones. One hypothesis (inferred) is that
  the Thor's Bluetooth output reports high latency for every codec, which inflates app buffers.
- How LE Audio headphones such as the Sony WH-1000XM6 perform on the Thor.
- How Bluetooth controllers behave with Gaming Mode always on.
