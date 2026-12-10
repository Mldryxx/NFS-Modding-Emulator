# NFS Modding Emulator — Android workstation 0.6.0

Android ARM64 NFS modding workstation. The launcher is being redesigned around a Windows-like desktop and a user-managed EXE installation workflow. It is **not yet a complete Windows emulator**.

## Implemented
- Removed bundled shortcuts for Binary/Binarius, NFS TexEd, NFS-Cfg Installer and Savegame Editor; users provide their own Windows `.exe` installers.
- Added launcher entries for EXE selection, virtual C: drive concept, file manager and emulator settings.
- Runtime selection/import is no longer presented as a user-facing requirement; runtime is intended to be packaged and managed internally.

## Implemented
- Kotlin Android launcher and NFS working-folder selection through Storage Access Framework.
- Native BIN workspace: import large files with 256 KiB streaming buffers, preserve the source file, and work on an app-private copy.
- Automatic backup of an existing workspace copy before replacing it.
- SHA-256 fingerprint and first 16 bytes (hex) shown for each imported BIN.
- Read-only NFS BIN marker scanner: TPK v2/v3, observed NFS markers, JDLZ and HUFF labels with absolute offsets.
- Streaming scan with a 256 KiB buffer, 2 GiB scan cap and 20,000-hit limit.
- Byte-preserving streaming export to a user-selected destination.
- ZIP runtime manifest inspection for ARM64 packages.
- Streaming runtime extraction with path traversal checks, duplicate-path rejection, size/entry limits and staged directory promotion.
- ELF architecture validation for Box64/Box86 launchers and Wine launcher validation.
- Unit tests for archive paths and BIN filename sanitization.
- GitHub Actions runs unit tests before assembling the debug APK.

## Current BIN workspace limits
The first parser pass scans known markers and reports offsets. It does not validate complete TPK headers, parse descriptor tables, decompress JDLZ/HUFF, or replace textures. Marker hits are diagnostic clues, not proof that a chunk is valid. Input remains read-only.

## Not yet implemented
- Launching Wine or Box64 processes from Android.
- Actual EXE installation/execution and a complete Windows desktop shell.
- A tested Android-compatible Wine + Box64 + Linux userspace package.
- x86/x64 Windows application execution.
- DirectX/VC++/.NET installers or automatic dependency resolution.
- Native NFS DDS/TPK/CFG editing engines and BIN write-back.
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
Validate TPK header layouts and descriptor tables against known-good BIN samples, then add bounded decompression and read-only extraction. Enable write support only after round-trip tests prove byte preservation for untouched chunks.
