# SMSAutoGrab

An Android app that automatically captures SMS verification codes and copies them to the clipboard. Runs as a persistent background service with full compatibility for Chinese OEM devices.

## Features

- **Auto-capture**: Intercepts SMS with high-priority BroadcastReceiver and extracts verification codes instantly
- **Smart extraction**: Built-in regex engine supporting Chinese + English SMS, numeric & alphanumeric codes (4-8 chars), bank and carrier formats
- **Clipboard auto-copy**: Copies code to clipboard with configurable auto-clear timeout (30s ~ 300s)
- **Notification display**: Shows verification code in notification bar with one-tap copy
- **Auto-fill**: Automatically fills verification code into the focused input field via AccessibilityService
- **Background keep-alive**: Foreground Service with silent notification, boot auto-start, and battery optimization bypass
- **Shizuku/Magisk detection**: Detects advanced tools for enhanced service persistence
- **Xiaomi compatibility**: Built-in guide for MIUI auto-start, battery optimization, and background lock settings
- **Permission wizard**: Step-by-step guided authorization for SMS, notification, battery optimization, and accessibility

## Screenshots

> Main screen with toggle switch and code history list

## Requirements

- Android 7.0 (API 24) or above
- SMS permission (`RECEIVE_SMS`, `READ_SMS`)
- Notification permission (Android 13+)
- Battery optimization bypass recommended
- Accessibility service (optional, for auto-fill)

## Tech Stack

- **Language**: Kotlin
- **Min SDK**: 24 (Android 7.0)
- **Target SDK**: 34 (Android 14)
- **Architecture**: MVVM-like with Room, LifecycleService, BroadcastReceiver
- **Libraries**:
  - AndroidX Core / AppCompat / Material Components
  - Room (SQLite ORM)
  - Lifecycle Service
  - Preference KTX
  - Kotlin Coroutines

## Build

```bash
./gradlew assembleDebug
```

The debug APK will be at `app/build/outputs/apk/debug/app-debug.apk`.

## Project Structure

```
app/src/main/java/com/smscodereader/
├── App.kt                          # Application, notification channels
├── data/
│   ├── CodeHistory.kt              # Room entity
│   ├── CodeHistoryDao.kt           # DAO
│   └── CodeHistoryDatabase.kt      # Room database
├── receiver/
│   ├── SmsReceiver.kt              # SMS broadcast receiver (priority 999)
│   └── BootReceiver.kt             # Boot completed receiver
├── service/
│   ├── SmsMonitorService.kt        # Foreground service for keep-alive
│   ├── CodeAutoFillService.kt      # AccessibilityService for auto-fill
│   └── NotificationActionReceiver.kt
├── ui/
│   ├── MainActivity.kt             # Main screen
│   ├── SettingsActivity.kt          # Preferences
│   ├── PermissionGuideActivity.kt   # Permission wizard
│   └── CodeHistoryAdapter.kt       # RecyclerView adapter
└── util/
    ├── CodeExtractor.kt            # Regex-based code extraction engine
    ├── ClipboardHelper.kt          # Clipboard copy + auto-clear
    ├── Prefs.kt                    # SharedPreferences wrapper
    └── RootHelper.kt               # Shizuku/Magisk detection
```

## Supported Verification Code Formats

| Type | Example |
|------|---------|
| Chinese numeric | `验证码：123456` |
| Chinese descriptive | `您的验证码为123456` |
| English | `Your verification code is 123456` |
| Bank dynamic password | `尾号1234的动态密码：654321` |
| Carrier | `短信验证码：123456` |
| Alphanumeric | `验证码：AB12CD` |

## OEM Compatibility (Phase 1: Xiaomi)

- Auto-start permission guide (MIUI Security Center)
- Battery optimization bypass
- Background lock guide (Recent tasks pull-down)

Future phases will add support for Huawei, OPPO, vivo, and Samsung.

## License

MIT License
