# Project Analysis — DevSwitch (Baseline for Developer Control Center)

## 1. Repository Information

- **Original Repository**: `https://github.com/retransmit/DevSwitch`
- **Local Clone Path**: `C:\AndroidProjects\DevSwitch`
- **Active Branch**: `feature/developer-control-center`
- **Base Commit**: `f613401` (`Add Buy Me a Coffee funding option`)
- **Latest Release Tag/Commit**: `ccd2b3e` (`Release 1.4`, `versionCode = 6`, `versionName = "1.4"`)
- **License**: `GPL-3.0-or-later` (Copyright (C) 2026 Lennox)

## 2. Build & SDK Configuration

From `build.gradle.kts`, `app/build.gradle.kts`, `gradle.properties`, and `gradle/wrapper/gradle-wrapper.properties`:

- **Gradle Wrapper**: `9.8.0` (`gradle-9.8.0-bin.zip`)
- **Android Gradle Plugin (AGP)**: `9.4.1` (with `android.builtInKotlin=true` and `android.newDsl=true`)
- **Kotlin / Compose Compiler Plugin**: `2.4.20`
- **Java Compatibility**: `JavaVersion.VERSION_17`
- **Namespace / Application ID**: `app.devswitch`
- **SDK Levels**:
  - `compileSdk`: `37`
  - `minSdk`: `26`
  - `targetSdk`: `36`
- **Build Features**: `compose = true`, `buildConfig = true`, `aidl = true`
- **JVM Args**: `org.gradle.jvmargs=-Xmx4g -Dfile.encoding=UTF-8`
- **Local Environment Verified**:
  - Git `2.56.1.windows.2`
  - OpenJDK `17.0.21.1` (`C:\Program Files\Microsoft\jdk-17.0.21.103-hotspot`)
  - Android SDK (`C:\Users\Jeevith\AppData\Local\Android\Sdk`) with platforms `android-31`, `android-34`, `android-35`, `android-36` and build-tools `35.0.0`, `36.0.0`
  - ADB `1.0.41` (`37.0.3-16887417`)
  - Connected Device: `OPPO A59 5G` (`CPH2617`, `product:CPH2617IN`) via wireless debugging

## 3. Existing Architecture & Key Files

```text
app/src/main/
├── AndroidManifest.xml                  # Permissions, ShizukuProvider, widget, shortcuts, 3 QS tile services
├── aidl/app/devswitch/IShellService.aidl # AIDL interface for Shizuku shell-uid user service
└── java/app/devswitch/
    ├── DevSwitchApp.kt                  # Application class
    ├── DevSettings.kt                   # Read/write/observe Settings.Global keys
    ├── MainActivity.kt                  # Entry point Activity hosting Compose UI
    ├── MainViewModel.kt                 # Switches UI state, toggling, permission grant paths
    ├── WirelessViewModel.kt             # mDNS discovery, IPv4 info, wireless pairing
    ├── privilege/
    │   └── RootGrant.kt                 # Root `su -c pm grant` helper
    ├── quick/
    │   ├── QuickToggle.kt               # Shared toggle logic for widget/shortcuts
    │   ├── SwitchesWidget.kt            # Home screen AppWidgetProvider
    │   ├── ToggleActivity.kt            # NoDisplay shortcut trampoline Activity
    │   └── WidgetToggleReceiver.kt      # Private BroadcastReceiver for widget taps
    ├── shizuku/
    │   ├── ShizukuBridge.kt             # Shizuku status, permission request, user-service binding
    │   └── ShellService.kt              # Shell-uid service for `pm grant` and hidden IAdbManager calls
    ├── tiles/
    │   └── ToggleTileService.kt         # Abstract TileService + 3 concrete tiles:
    │                                    #   DeveloperOptionsTile, UsbDebuggingTile, WirelessDebuggingTile
    ├── ui/
    │   ├── KeepScreenOn.kt              # Keep screen on composable helper
    │   ├── MainScreen.kt                # Switches dashboard tab
    │   ├── QrScanner.kt                 # CameraX + ZXing QR scanner
    │   ├── Theme.kt                     # Material 3 dark/light theme
    │   └── WirelessScreen.kt            # Wireless debugging & pairing tab
    └── wireless/
        ├── AdbPairingQr.kt              # Parses WIFI:T:ADB pairing QR strings
        ├── DeviceDiscovery.kt           # NsdManager mDNS discovery for ADB endpoints
        ├── PairedDevice.kt              # Paired computer model & decoder
        ├── SelfEndpoint.kt              # Local ADB endpoint matching
        └── WirelessInfo.kt              # Device IPv4 address enumeration
```

## 4. Existing Unit Tests

Located under `app/src/test/java/app/devswitch/wireless/`:
- `AdbPairingQrTest.kt`
- `NetworkStatusTest.kt`
- `PairedDeviceTest.kt`
- `SelfEndpointTest.kt`

## 5. Permissions Declared in `AndroidManifest.xml`

- `android.permission.WRITE_SECURE_SETTINGS` (granted once via ADB, Shizuku, or root)
- `android.permission.ACCESS_NETWORK_STATE`
- `android.permission.INTERNET` (required by `NsdService` for mDNS discovery)
- `android.permission.CAMERA` (optional, for scanning Android Studio's pairing QR)
- `<queries>` entry for `moe.shizuku.privileged.api`

## 6. Already Implemented vs. Customization Plan

### Already Implemented in Original DevSwitch
- Individual reading, writing, and `ContentObserver` monitoring for:
  - Developer options (`development_settings_enabled`)
  - USB debugging (`adb_enabled`)
  - Wireless debugging (`adb_wifi_enabled`, API 30+)
- Three native Quick Settings tiles (`DeveloperOptionsTile`, `UsbDebuggingTile`, `WirelessDebuggingTile`)
- Full Shizuku API (`13.1.5`) integration via `ShizukuBridge` and `ShellService`
- Root grant path (`RootGrant`)
- Jetpack Compose Material 3 UI with Switches and Wireless tabs
- Home screen widget and launcher shortcuts

### Planned Minimal Customizations for Developer Control Center
1. **App Branding**: Rename app to **Developer Control Center** in `strings.xml` (preserving GPL-3.0-or-later license and attribution).
2. **Master Control**: Add a safe Master Control toggle in `DevSettings.kt` (and UI/tile) that handles activation/deactivation sequences, partial success, and never reports success for failed operations.
3. **4th Quick Settings Tile**: Add `MasterControlTile` in `ToggleTileService.kt` (or alongside it) and register it in `AndroidManifest.xml`.
4. **Enhanced Dashboard & Diagnostics**: Add device info (model, Android version, SDK level, manufacturer), Shizuku connection diagnostics, and Quick Settings setup instructions to the Compose UI.
5. **Documentation**: Add `CHANGELOG.md`, `docs/BUILD_INSTRUCTIONS.md`, `docs/SHIZUKU_SETUP.md`, `docs/QUICK_SETTINGS_SETUP.md`, `docs/OPPO_COMPATIBILITY.md`, and `docs/TESTING.md`.
