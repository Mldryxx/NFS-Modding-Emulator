# NFS Modding Emulator — Android foundation 0.2.0

This is the initial native Android shell, not a completed Windows emulator.

## Included
- Kotlin Android launcher and navigation
- Persistent NFS working-folder selection using Storage Access Framework
- Target application catalog: Binary/Binarius, NFS TexEd, NFS-Cfg Installer, save editors
- Runtime/dependency catalog and per-component integration notes
- Storage/backup design entry point

## Not yet included
- Wine runtime, Box64/Box86 binaries, x86/x64 execution
- DirectX/VC++/.NET installers
- Windows application execution
- BIN/DDS/CFG parsing engines
- Automated backup/rollback engine

These require separate, tested native/runtime modules. Do not label the app compatible until each target application is tested.

## Build
1. Open this folder in Android Studio (JDK 17 recommended).
2. Allow Gradle sync; install Android SDK Platform 35 and Build Tools requested by Android Studio.
3. Build > Build APK(s).
4. Install the debug APK on Android 8.0+ (ARM64 device recommended).

Package: `id.nfsmodding.emulator`

## Runtime and licensing
Use Wine/Box64 and legally distributable runtime components. DirectX components must use an appropriate Wine implementation or legally obtained Microsoft redistributables where applicable. Do not redistribute proprietary Microsoft installers/DLLs without permission. Runtime versions should be selected per app profile, not installed all at once.

## Next engineering milestone
Integrate an ARM64 Wine/Box64 backend as an isolated module, then validate one known x86 editor at a time. Add dependency detection and app-specific prefixes before attempting broad compatibility.
