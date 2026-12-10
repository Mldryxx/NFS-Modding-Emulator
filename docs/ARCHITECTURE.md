# Architecture roadmap

- `app`: native launcher, folder access, app profiles, runtime UI.
- `runtime-wine`: Wine prefix lifecycle and Windows process launch (future module).
- `runtime-box64`: ARM64 translation backend and ABI packaging (future module).
- `runtime-catalog`: versioned dependency manifests and license metadata.
- `file-engine`: streaming BIN/DDS/TPK operations, verification, atomic save and recovery.
- `cfg-installer`: installer manifest parser, GLOBALB patch plan, backup and rollback.
- `compat-tests`: per-tool smoke tests and device performance tests.

Design rules:
1. Keep the launcher independent from Wine.
2. Install only dependencies required by a selected application.
3. Keep each app's Wine prefix isolated; share immutable runtime payloads where safe.
4. Never overwrite a game file before a verified backup exists.
5. Save large files using streaming I/O and temporary files; verify before replace.
6. Record runtime version, app version, architecture and test result for every compatibility profile.
