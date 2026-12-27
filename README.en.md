# Hisense Page Turn 1.2

[简体中文](README.md) · **English**

Turn pages on a Hisense Touch Lite with a single press of the AI key (墨智键). When a selected app is in the foreground, the helper simulates a tap on the right side of the screen. It works offline and requires no root access. This independent project is unaffiliated with Hisense or the makers of the reading apps.

[Download the signed APK](https://github.com/FLM210/HisensePageTurn/releases/download/v1.2/HisensePageTurn-1.2.apk) · [SHA256SUMS](https://github.com/FLM210/HisensePageTurn/releases/download/v1.2/SHA256SUMS) · [Release page](https://github.com/FLM210/HisensePageTurn/releases/tag/v1.2)

## Installation and setup

The app interface is in Chinese. The labels below match the controls on the device.

1. Download both files above. In PowerShell, run `Get-FileHash .\HisensePageTurn-1.2.apk -Algorithm SHA256` and compare the result with `SHA256SUMS` before installing. If Android asks, temporarily allow installations from the app you use to open the APK. You can revoke that permission afterward.
2. Open **墨屏翻页** (Hisense Page Turn). Tap **打开无障碍设置** (Open accessibility settings), find **墨屏翻页**, review the system prompt and enable the service. You can leave other services enabled.
3. Tap **选择生效应用** (Choose apps). Search by display name or package name. Each change is saved immediately. **全不选** clears all selections, including apps hidden by the search filter. **恢复默认** restores the two default readers. The list shows visible apps with launcher entries and excludes the helper, home screen and system UI.
4. Turn on **AI 键单按翻页** (Single press to turn pages). Reopen the reading screen. Check that tapping the right edge by hand advances a page, then press the AI key once. The simulated tap lands 88% across the screen and halfway down.

By default, the helper responds only on recognized reading screens in WeRead E Ink and Fanqie Novel. **In other selected apps, a press can activate a button on any regular screen.** Choose apps carefully. Android continues to handle double presses and long presses.

The main screen shows signals received and gestures completed during the current process. A completed gesture does not confirm a page change. To stop the helper, turn off its main switch or disable its accessibility service. You can uninstall it in Android app settings.

## Compatibility and troubleshooting

Tested on a Hisense Touch Lite **HITV205N running Android 11**. The minimum version is Android 11 (API 30). The firmware must send the `hmct.intent.action.aikey.shortpress` broadcast. Other models, firmware versions and reader updates may behave differently.

| Default reader | Tested version | Package |
| --- | --- | --- |
| WeRead E Ink (微信读书墨水屏版) | 2.1.2 | `com.tencent.weread.eink` |
| Fanqie Novel (番茄小说) | 4.9.0.99 | `com.dragon.read` |

The two default readers are matched by their reading Activity class names. Other apps need a recognizable Android Activity. The helper uses the latest window state event to identify the foreground app. Pop-ups, rapid app switching, multi-window mode and service reconnections can cause incorrect matches. If the key stops responding, leave the reading screen and reopen it.

The helper ignores signals for 320 ms after entering an eligible window and suppresses repeated triggers within 450 ms. It checks for a locked device or an inactive screen before sending a gesture.

## Permissions and privacy

The accessibility service uses package and class names from window state events and can simulate taps. Window content retrieval is disabled. The helper does not read book text, inspect page nodes or capture screenshots. It requests no internet permission and stores app selections locally. Diagnostic counts and status messages appear in Android system logs. On Android 11, other apps may also send a broadcast with the same action name.

## What was tested

Version 1.2 was tested on a physical device using simulated broadcasts directed at the helper. Checks covered gestures in both default readers, duplicate suppression, selecting and deselecting apps, persistence across process restarts, and exclusion of the home screen and helper itself.

In an earlier physical key test, the user reported successful page turns without a system message when the short-press setting was `12`. Version 1.2 was not separately tested with physical presses in each app. Actual page counts, lock-screen behavior, full device reboots and long-term background operation remain unverified.

## Optional workaround for the system message

**You can use the helper without changing the system key mapping.** On the tested firmware, a short press with the original value of `0` can repeatedly display a message saying the AI key has no assigned action. The helper cannot dismiss that system message.

The value `12` is unofficial and unassigned on the tested firmware. It changes short presses across the entire device, even when the helper is disabled or uninstalled. The settings screen may show no selected action, the system may reset the value, another function may be displaced, or a firmware update may assign a different action. The helper never changes or restores this value automatically.

Skip this workaround unless you need it, have the tested model and firmware, and can record an original value of `0`. Use ADB on a trusted computer with only the target device connected. Run the following commands in the same PowerShell session.

### Check the device and record the original value

```powershell
adb devices
$device = Read-Host 'Enter the target device serial number'
adb -s $device shell getprop ro.product.model
$before = adb -s $device shell settings get global eink_key_click
$before
```

Save the original value separately on your computer. Confirm the device model, serial number and original value before proceeding.

### Apply the optional change

```powershell
if ($before -ne '0') { throw 'The original value must be 0. Stop here.' }
adb -s $device shell settings put global eink_key_click 12
adb -s $device shell settings get global eink_key_click
```

### Restore the original value

Confirm that the same device is connected. If you opened a new PowerShell session, set `$device` again and enter `$before` from your saved record. Reading the current setting after changing it will give you the modified value. Uninstalling the helper will leave that setting in place.

```powershell
if ($before -ne '0') { throw 'Check the original value in your saved record first.' }
adb -s $device shell settings put global eink_key_click $before
adb -s $device shell settings get global eink_key_click
```

Verify that the returned value matches your record. You can then disable USB debugging.

## Building from source

See the [Windows build guide](BUILD.md) and [1.2 release notes](RELEASE.md), both in Chinese. Locally built test APKs use a separate signing certificate and cannot be installed over the published release.
