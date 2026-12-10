# NFS Runtime Package Format v1

This format is an integration contract for a future ARM64 Wine/Box64 runtime. The app currently inspects packages only; it does not extract or execute them.

A ZIP package must contain one `nfs-runtime.json` at its root and the paths declared in that manifest.

Example:

```json
{
  "schemaVersion": 1,
  "id": "wine-box64-arm64",
  "version": "0.1.0",
  "hostAbi": "arm64-v8a",
  "guestArchitectures": ["x86", "x86_64"],
  "rootfs": "rootfs",
  "wineLauncher": "rootfs/usr/bin/wine",
  "box64Launcher": "rootfs/usr/bin/box64",
  "box86Launcher": "rootfs/usr/bin/box86"
}
```

Rules:
- Runtime host binaries must be built for Android ARM64 (Bionic), not just generic Linux ARM64.
- Box64 handles x86-64 Linux ELF execution; Wine supplies Windows API compatibility. A complete environment also needs a compatible Linux userspace/root filesystem and required native libraries.
- Include Box86 only when 32-bit x86 support is actually built and tested.
- Do not include proprietary Microsoft redistributables unless redistribution is explicitly permitted.
- Package inspection rejects absolute paths, parent traversal, duplicate manifests, unsupported ABI values and missing declared launchers.
- Import currently validates metadata and archive structure only. It does not install files, set executable permissions, bypass Android execution restrictions, or start Wine/Box64.
