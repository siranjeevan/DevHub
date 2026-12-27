# Shizuku Setup

Developer Control Center uses the existing **Shizuku API (`13.1.5`)** integration (`ShizukuBridge.kt`, `ShellService.kt`) to grant `WRITE_SECURE_SETTINGS` on-device without a computer and to support wireless debugging pairing.

## Steps
1. Install **Shizuku** from [shizuku.rikka.app](https://shizuku.rikka.app/) or GitHub releases.
2. Start Shizuku using its **Wireless Debugging** flow (or via `adb` from a computer).
3. Open **Developer Control Center**.
4. In the setup card, tap **Allow Shizuku access** and confirm the permission prompt.
5. Tap **Grant with Shizuku** to grant `WRITE_SECURE_SETTINGS`.

## Notes
- Shizuku's privileged service runs with shell UID (`2000`) and must be restarted after a reboot if started via Wireless Debugging.
- Normal Android apps cannot silently grant themselves protected permissions; Shizuku or ADB is required for the one-time grant.
- If Shizuku is stopped or its binder dies, the **Device & diagnostics** card updates automatically via `OnBinderDeadListener`.
