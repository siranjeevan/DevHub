# Quick Settings Setup

Developer Control Center provides **four native Android Quick Settings tiles**:

1. **Developer options** (`DeveloperOptionsTile`)
2. **USB debugging** (`UsbDebuggingTile`)
3. **Wireless debugging** (`WirelessDebuggingTile`)
4. **Master control** (`MasterControlTile`)

## How to Add Tiles
1. Swipe down twice from the top of the screen to open the full Quick Settings panel.
2. Tap the **Edit** (pencil) icon.
3. Find **Developer options**, **USB debugging**, **Wireless debugging**, and **Master control**.
4. Drag the tiles into your active Quick Settings area.

## Behavior
- Tiles observe `Settings.Global` directly via `ContentObserver` and stay synced with the system state.
- Tiles refuse to toggle while the screen is locked and prompt to unlock first.
- If `WRITE_SECURE_SETTINGS` is not yet granted, tapping a tile opens the app to the setup card.
- **Master control** displays `On` (all enabled), `Partial` (some enabled), or `Off` (none enabled).
