# NFS Modding Emulator — Android foundation 0.3.0

A native Android launcher and runtime-package staging foundation for NFS modding tools. This is **not yet a working Windows emulator**.

## Implemented
- Kotlin Android launcher and NFS working-folder selection through Storage Access Framework.
- Tool catalog for Binary/Binarius, NFS TexEd, NFS-Cfg Installer and save editors.
- ZIP runtime manifest inspection for ARM64 packages.
- Streaming runtime extraction into app-private storage with path traversal checks, duplicate-path rejection, size/entry limits and staged directory promotion.
- ELF architecture validation for Box64/Box86 launchers and Wine launcher validation.
- Unit tests for archive path validation.
- GitHub Actions workflow for debug APK builds.

## Not yet implemented
- Launching Wine or Box64 processes from Android.
- A tested Android-compatible Wine + Box64 + Linux userspace package.
- x86/x64 Windows application execution.
- DirectX/VC++/.NET installers or automatic dependency resolution.
- Native BIN/DDS/TPK/CFG editing engines.
- Full backup and rollback engine.

A ZIP passing validation means only that its manifest, paths and launcher formats passed checks. It does **not** prove that the runtime can execute on a particular Android device.

## Build
1. Open this repository in Android Studio with JDK 17.
2. Install Android SDK Platform 35 and Build Tools 35.
3. Run the Gradle task `assembleDebug`.
4. The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

Package: `id.nfsmodding.emulator`

## Runtime package
See [Runtime Package Format v1](docs/RUNTIME_PACKAGE_FORMAT_V1.md). The installer stores packages under the app's private `noBackupFilesDir/runtimes` directory. It does not currently execute installed binaries.

## Architecture and licensing
The runtime backend is being designed around an ARM64 Android host, an x86/x86-64 translation layer, Wine, and a compatible Linux userspace. A generic Linux ARM64 executable is not automatically Android-compatible. Each binary must be built for the correct Android ABI and tested on-device.

Use third-party components according to their own licenses. Do not bundle proprietary Microsoft redistributables unless redistribution is explicitly permitted. Wine/Box64 runtime integration must retain required notices and source-offer obligations.

## Next milestone
Add an isolated runtime process backend and validate it with a minimal ARM64 test runtime before attempting to start a Windows editor. In parallel, prioritize native ARM64 NFS file engines for large BIN/DDS work to avoid unnecessary emulation overhead.
