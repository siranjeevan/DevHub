# Changelog

All notable changes for **Developer Control Center** (customized from [DevSwitch](https://github.com/retransmit/DevSwitch), GPL-3.0-or-later).

## [Unreleased] - feature/developer-control-center

### Added
- **Master Control** (`DevSettings.setMaster`, `MainViewModel.toggleMaster`): safe activation (`Developer options -> USB debugging -> Wireless debugging`) and deactivation (`Wireless debugging -> USB debugging -> Developer options`) sequence with honest partial-success and failure reporting.
- **4th Quick Settings Tile** (`MasterControlTile` in `ToggleTileService.kt`): native `TileService` registered in `AndroidManifest.xml` showing `On`, `Partial`, `Off`, or `Tap to set up`.
- **Device & Diagnostics card** in `MainScreen.kt`: displays device manufacturer/model, Android version, API level, `WRITE_SECURE_SETTINGS` grant status, and Shizuku connection status.
- **Quick Settings instructions card** in `MainScreen.kt`.
- Project documentation: `docs/PROJECT_ANALYSIS.md`, `docs/BUILD_INSTRUCTIONS.md`, `docs/SHIZUKU_SETUP.md`, `docs/QUICK_SETTINGS_SETUP.md`, `docs/OPPO_COMPATIBILITY.md`, `docs/TESTING.md`.

### Changed
- Renamed application label (`app_name`) to **Developer Control Center** in `app/src/main/res/values/strings.xml`.
- Updated `ready_body` to reference four Quick Settings tiles.
