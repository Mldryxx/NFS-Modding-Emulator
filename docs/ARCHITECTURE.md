# Architecture roadmap

## Current Android application
- `app`: native launcher, folder access, runtime package inspection and staged installation.
- Runtime ZIPs are streamed into app-private storage. Archive paths are normalized and checked before writes.
- Box64/Box86 launcher files are checked for ELF64 little-endian AArch64 headers. Wine launcher may be an AArch64 ELF or a shebang script.
- Package installation is not process execution. The app does not yet launch Wine/Box64.

## Planned modules
- `runtime-wine`: Wine prefix lifecycle and Windows process launch.
- `runtime-box64`: Android ARM64 Box64 backend and ABI packaging.
- `runtime-rootfs`: compatible Linux userspace and required native libraries.
- `runtime-catalog`: versioned dependency manifests and license metadata.
- `file-engine`: streaming BIN/DDS/TPK operations, verification, atomic save and recovery.
- `cfg-installer`: installer manifest parser, GLOBALB patch plan, backup and rollback.
- `compat-tests`: per-tool smoke tests and device performance tests.

## Backend constraints
1. Box64 translates Linux x86-64 ELF programs; it is not itself a Windows compatibility layer.
2. Wine provides Windows API compatibility. A working stack also requires a compatible Linux userspace, loader and native libraries.
3. Host binaries must target Android ARM64 correctly. Generic Linux ARM64 binaries must not be assumed to run on Android.
4. Use a proven PRoot/glibc-style userspace or another explicitly supported Android backend; test startup on the target device before adding GUI integration.
5. Keep the launcher independent from the runtime backend.
6. Install only dependencies required by a selected application.
7. Keep each app's Wine prefix isolated; share immutable runtime payloads where safe.
8. Never overwrite a game file before a verified backup exists.
9. Save large files using streaming I/O and temporary files; verify before replace.
10. Record runtime version, app version, architecture and test result for every compatibility profile.

## Performance strategy
- Prefer native ARM64 implementations for repetitive NFS file operations (BIN/DDS/TPK/CFG) where practical.
- Reserve Wine/Box64 for Windows-only utilities that do not have a safe native replacement.
- Avoid starting a full desktop session for command-line or batch file tasks.
- Do not claim compatibility until the exact tool has passed import, edit, save, reopen and large-file tests on a physical Android device.

## Reference implementations
- Box64 build guidance: https://github.com/ptitSeb/box64/blob/main/docs/COMPILE.md
- Winlator Android integration reference: https://github.com/brunodev85/winlator
- Winlator app source and license: https://github.com/brunodev85/winlator-app

Third-party source and binaries must retain their applicable licenses and notices. These links are technical references, not bundled dependencies.
