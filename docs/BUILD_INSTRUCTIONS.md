# Build Instructions

## Prerequisites
- **OS**: Windows 11
- **JDK**: Java 17 or newer (`JAVA_HOME` configured)
- **Android SDK**: Installed at `%LOCALAPPDATA%\Android\Sdk` (with `ANDROID_HOME` set)
- **ADB**: `platform-tools` in `PATH`

## Build Debug APK
```powershell
cd C:\AndroidProjects\DevSwitch
.\gradlew.bat assembleDebug
```
Output APK: `app\build\outputs\apk\debug\app-debug.apk`

## Run Unit Tests
```powershell
.\gradlew.bat testDebugUnitTest
```

## Install on Connected Physical Device
```powershell
adb devices -l
adb install -r app\build\outputs\apk\debug\app-debug.apk
```

## One-Time Permission Grant
```powershell
adb shell pm grant app.devswitch android.permission.WRITE_SECURE_SETTINGS
```
*(On OPPO / ColorOS 15, enable **Disable permission monitoring** in Developer options first.)*
