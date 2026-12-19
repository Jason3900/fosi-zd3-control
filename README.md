# ZD3 Remote for Android

[![Latest release](https://img.shields.io/github/v/release/Jason3900/fosi-zd3-control?logo=github&color=1677D2)](https://github.com/Jason3900/fosi-zd3-control/releases/latest)
[![Release downloads](https://img.shields.io/github/downloads/Jason3900/fosi-zd3-control/total?color=00897B)](https://github.com/Jason3900/fosi-zd3-control/releases)
[![Android 8.0 or later](https://img.shields.io/badge/Android-8.0%2B-27874B?logo=android&logoColor=white)](#get-started)
[![Build status](https://img.shields.io/github/actions/workflow/status/Jason3900/fosi-zd3-control/universal.yml?branch=main&logo=githubactions&logoColor=white)](https://github.com/Jason3900/fosi-zd3-control/actions/workflows/universal.yml)
[![MIT License](https://img.shields.io/github/license/Jason3900/fosi-zd3-control?color=7856BD)](LICENSE)
[![GitHub stars](https://img.shields.io/github/stars/Jason3900/fosi-zd3-control?style=flat&color=E6A23C)](https://github.com/Jason3900/fosi-zd3-control)
[![Open issues](https://img.shields.io/github/issues/Jason3900/fosi-zd3-control?color=DF6C32)](https://github.com/Jason3900/fosi-zd3-control/issues)

**English** · [简体中文](README.zh-CN.md)

Control your **Fosi Audio ZD3** with your phone’s infrared emitter. Swipe the volume dial, scroll through five inputs, or use the home screen widget for quick access.

**[Download the latest APK](https://github.com/Jason3900/fosi-zd3-control/releases/latest)** · [All releases](https://github.com/Jason3900/fosi-zd3-control/releases) · [Report an issue](https://github.com/Jason3900/fosi-zd3-control/issues)

<p align="center">
  <img src="docs/remote.png" width="285" alt="ZD3 Remote with a volume dial, playback controls, and an input selector">
  &nbsp;&nbsp;
  <img src="docs/widget.png" width="299" alt="Android home screen widget with volume, mute, power, and five input buttons">
</p>

## Get started

1. **Check your phone.** You need Android 8.0 or later and an IR emitter accessible to apps through Android’s system API. The remote has been tested on a Xiaomi 17.
2. **Install the APK.** Under **Assets** on the release page, download and open the file ending in `-universal.apk`. The same APK works across CPU architectures.
3. **Test the connection.** Turn on the ZD3, point your phone’s IR emitter at its front panel, and tap the display icon next to the orange power button. The ZD3’s screen should toggle on or off.

The app works offline. The Bluetooth icon on the input selector switches the ZD3 to its Bluetooth input.

## Language

Tap the **globe** near the top right to choose a language or **System default**. Your choice is saved. On Android 13 and later, this also syncs with the app language in Android settings.

Available in English, Simplified Chinese, Traditional Chinese, German, Spanish, French, Indonesian, Italian, Japanese, Korean, Portuguese, and Russian.

## Controls

| Function | How to use it |
| --- | --- |
| Volume | Swipe up or down on the dial. Tap − or + for a single step, or hold for continuous adjustment. |
| Mute | Tap the center of the dial to mute. Tap again to restore sound. |
| Input | Swipe left or right. The ZD3 switches to the centered input when the wheel stops. You can also tap USB, HDMI ARC, optical, coaxial, or Bluetooth directly. |
| Playback | Use the previous, play/pause, and next buttons below the dial. Support depends on the input and playback device. |
| Power and display | Tap the orange button to toggle power or the adjacent display icon to toggle the screen. |

**Check the ZD3 for the current volume and input.** Infrared communication is one-way. “Sent” means your phone sent a command. The wheel starts on USB and sends an input command only when you interact with it.

## Home screen widget

Tap **Add home screen widget** at the bottom of the app and confirm. You can also press and hold a blank area of your home screen, open **Widgets**, and drag **ZD3 Remote** into a free space.

- **Compact (2 × 2)** — Scroll the icons on the right up or down, then tap an input to send the command. The left side controls power, mute, and volume.
- **Wide (4 × 2)** — Resize the widget horizontally to show all five inputs in one row. Tap any icon to switch directly.

Tap **ZD3** in either layout to open the remote. The launcher determines the exact size and available resize options.


## Troubleshooting

**Why does my Xiaomi phone skip the widget confirmation prompt?**

Tap **Permissions** in the app’s dialog. Under **其他权限** (Other permissions), set **桌面快捷方式** (Home screen shortcuts) to **始终允许** (Always allow), then try again. If the app reports success, check your other home screen pages.

**What does “No IR emitter detected” mean?**

Check whether your phone model includes an IR emitter. Some manufacturers restrict access to their own remote app, so Android may report the emitter as unavailable to other apps.

**Why does the app show “Sent” while the ZD3 stays unresponsive?**

Move closer, aim directly at the ZD3’s front panel, and check that your phone case or another object is clear of the emitter. Test again with the display button. If the problem persists, include your phone model, Android version, app version, and the affected buttons in an [issue](https://github.com/Jason3900/fosi-zd3-control/issues).

## Permissions and privacy

The app requests only `android.permission.TRANSMIT_IR` to send infrared signals. It processes all taps and gestures on your phone, works without an account or internet access, and collects no personal data. Xiaomi’s home screen shortcut permission is used only to add the widget.

## IR protocol and credits

The remote uses **NECext** at **38 kHz** with address bytes `FA 01`. The 13 command codes come from the community-maintained [Flipper-IRDB entry for the Fosi Audio ZD3](https://github.com/Lucaslhm/Flipper-IRDB/blob/main/Audio_and_Video_Receivers/Fosi_Audio/Fosi_Audio_ZD3.ir), available under [CC0 1.0](https://github.com/Lucaslhm/Flipper-IRDB/blob/main/LICENSE).

[Build and release guide (Chinese)](docs/build.md) · [GitHub Actions](https://github.com/Jason3900/fosi-zd3-control/actions/workflows/universal.yml) · [Command definitions](src/Key.java)

## License

© 2026 Jason3900. The project’s original code and UI assets are available under the [MIT License](LICENSE). You may use, modify, and distribute them, including commercially. Include the copyright and permission notices in all copies or substantial portions of the software.

This independent community project is unaffiliated with Fosi Audio. Product names and trademarks belong to their respective owners.
