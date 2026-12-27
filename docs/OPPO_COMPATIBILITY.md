# OPPO A59 5G (`CPH2617`) — ColorOS 15 Compatibility

## Target Device
- **Model**: OPPO A59 5G (`CPH2617`, `product:CPH2617IN`)
- **Android**: 15 (API 35)
- **ColorOS**: 15
- **Root**: Not available

## Verified Findings
- **Installation**: `.\gradlew.bat installDebug` installs cleanly on `CPH2617 - 15` (`app.devswitch`).
- **Permission Grant Restriction**: Running `adb shell pm grant app.devswitch android.permission.WRITE_SECURE_SETTINGS` fails with:
  ```text
  java.lang.SecurityException: grantRuntimePermission: Neither user 2000 nor current process has android.permission.GRANT_RUNTIME_PERMISSIONS.
  ```
  On ColorOS 15, this is caused by **permission monitoring**. Enable **Disable permission monitoring** near the bottom of **Settings → Additional settings → Developer options** before running `pm grant` via ADB or Shizuku.
- **Wireless Debugging**: Requires an active Wi-Fi connection; ColorOS/Android flips `adb_wifi_enabled` back to `0` if Wi-Fi drops.
- **Background Restrictions**: DevSwitch/Developer Control Center does not require a persistent background service once `WRITE_SECURE_SETTINGS` is granted. For Shizuku, disabling battery optimization helps keep the service alive longer.
