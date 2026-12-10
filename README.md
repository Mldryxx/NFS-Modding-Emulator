# NFS Modding Emulator — Android foundation 0.4.0

Native Android workspace foundation for NFS modding. This is **not yet a complete Windows emulator or a full BIN editor**.

## Implemented
- Kotlin Android launcher and NFS working-folder selection through Storage Access Framework.
- Native BIN workspace: import large files with 256 KiB streaming buffers, preserve the source file, and work on an app-private copy.
- Automatic backup of an existing workspace copy before replacing it.
- SHA-256 fingerprint and first 16 bytes (hex) shown for each imported BIN.
- Byte-preserving streaming export to a user-selected destination.
- ZIP runtime manifest inspection for ARM64 packages.
- Streaming runtime extraction with path traversal checks, duplicate-path rejection, size/entry limits and staged directory promotion.
- ELF architecture validation for Box64/Box86 launchers and Wine launcher validation.
- Unit tests for archive paths and BIN filename sanitization.
- GitHub Actions runs unit tests before assembling the debug APK.

## Current BIN workspace limits
The workspace currently treats BIN as an opaque archive. It does not modify internal structures, decompress JDLZ/HUFF, parse TPK descriptors, or replace textures. This conservative behavior prevents unsupported BIN formats from being silently corrupted. Native format parsers and editors will be added as separate tested modules.

## Not yet implemented
- Launching Wine or Box64 processes from Android.
- A tested Android-compatible Wine + Box64 + Linux userspace package.
- x86/x64 Windows application execution.
- DirectX/VC++/.NET installers or automatic dependency resolution.
- Native NFS BIN/DDS/TPK/CFG editing engines.
- Transactional replacement of files inside the selected game folder.

A ZIP passing validation means only that its manifest, paths and launcher formats passed checks. It does **not** prove that the runtime can execute on a particular Android device.

## Build
1. Open this repository in Android Studio with JDK 17.
2. Install Android SDK Platform 35 and Build Tools 35.
3. Run `gradle testDebugUnitTest assembleDebug`.
4. The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

Package: `id.nfsmodding.emulator`

## Runtime package
See [Runtime Package Format v1](docs/RUNTIME_PACKAGE_FORMAT_V1.md). Runtime packages are stored under the app's private `noBackupFilesDir/runtimes` directory. Installed binaries are not executed yet.

## Architecture and licensing
The runtime backend is being designed around an ARM64 Android host, an x86/x86-64 translation layer, Wine, and a compatible Linux userspace. A generic Linux ARM64 executable is not automatically Android-compatible. Each binary must be built for the correct Android ABI and tested on-device.

Use third-party components according to their own licenses. Do not bundle proprietary Microsoft redistributables unless redistribution is explicitly permitted. Wine/Box64 runtime integration must retain required notices and source-offer obligations.

## Next milestone
Implement read-only NFS BIN structure detection and safe parser modules, beginning with known container signatures and bounded decompression. Add write support only after round-trip tests prove byte preservation for untouched chunks.
