# Draft posts

## Reddit (r/SBCGaming, r/AYN)

**Title:** Thor Bluetooth audio lag comes from a hidden setting. This open-source app fixes it.

If game sounds feel late on your Thor with aptX Adaptive earbuds or headphones, the Bluetooth chip
isn't the cause. Qualcomm's aptX switcher puts them in High Quality mode for almost every game,
including emulators, GeForce NOW and GameNative. That mode is built for music and delays every sound.
Gaming Mode removes the delay, but AYN didn't ship a way to reach the setting.

I measured the round trip with a microphone:

- Thor speaker: 200 ms
- aptX Adaptive, Gaming Mode: 241 ms
- aptX Adaptive, High Quality: 521 ms

Thor Game Audio is a small open-source app with one button that opens the hidden setting. It needs
no permissions and has no internet access. You set Gaming Mode once, and it stays on after a restart.

Download and install steps: https://github.com/aashay/thor-game-audio

A few notes:

- The fix only applies to aptX Adaptive earbuds and headphones. You'll see an aptX Adaptive pop-up
  when they connect.
- Qualcomm's switcher sometimes misses GeForce NOW and GameNative. Reconnecting your earbuds while the
  game is open fixes it.
- In Gaming Mode, the Thor may not connect to new Bluetooth controllers while sound plays.
- Don't disable `com.qualcomm.qtil.aptxals` to fix the lag. It crashes at every boot and reboots the
  device.

The full technical write-up, including a bug report for AYN, is here: https://github.com/aashay/thor-game-audio/blob/main/docs/TECHNICAL.md

## AYN Discord

Thor owners with aptX Adaptive earbuds or headphones: the audio lag in games comes from a hidden
Qualcomm setting. It picks High Quality mode, which is built for music, instead of Gaming Mode.
Switching cut my measured round trip from 521 ms to 241 ms. This open-source app opens the hidden
setting and needs no permissions: https://github.com/aashay/thor-game-audio

AYN team: the write-up explains the cause and a suggested fix. aptxals should match audio by UID,
honour the user's override, and the setting belongs in Settings. https://github.com/aashay/thor-game-audio/blob/main/docs/TECHNICAL.md
