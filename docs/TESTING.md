# Testing

## Unit Tests
Run the existing JVM unit tests (QR parser, network status, paired device decoding, self endpoint matching):
```powershell
.\gradlew.bat testDebugUnitTest
```

## On-Device Verification Checklist (OPPO A59 5G / ColorOS 15)
- [x] Baseline DevSwitch builds cleanly (`.\gradlew.bat assembleDebug`).
- [x] Baseline DevSwitch installs on `CPH2617 - 15`.
- [ ] `WRITE_SECURE_SETTINGS` granted (requires **Disable permission monitoring** ON in ColorOS 15 Developer options).
- [ ] App launches and displays **Developer Control Center** title and **Device & diagnostics** card.
- [ ] Individual switches toggle **Developer options**, **USB debugging**, and **Wireless debugging** accurately.
- [ ] **Master control** enables/disables all three in safe sequence and shows partial-success errors if any write fails.
- [ ] All four Quick Settings tiles appear in the tile editor and reflect real system state.
- [ ] Shizuku status updates accurately across installed/stopped/permission-needed/ready states.
