# NFS Modding Runtime Profile

This profile is for desktop modding utilities, not running NFS games inside the emulator. It deliberately avoids game-oriented graphics features unless an individual Windows tool requires them.

## Default lightweight profile

- Host ABI: ARM64 only.
- Guest: x86 first; enable x86-64 only for a utility that requires it.
- Desktop resolution: 1024x768 initially; allow 1280x720 as an optional setting.
- Frame pacing: 30 FPS for the desktop session; no game-oriented high-FPS mode.
- Box translation: stability/compatibility preset for installers and editors; use performance preset only for a measured bottleneck.
- Graphics: use the compatible OpenGL/Vulkan backend detected for the device. Do not force Qualcomm Turnip on a Mali GPU. Keep DXVK/VKD3D disabled by default for ordinary Win32 editors; enable only per application when Direct3D is required.
- Audio: disabled by default for file editors; enable on demand.
- Background services: no game controller polling, game overlay, telemetry, or persistent container process when the desktop is closed.
- RootFS: one shared base image, with per-container writable data. Do not duplicate the full runtime for each profile.
- Windows components: install Wine Mono and required components only when a selected application needs them. Microsoft redistributables must be downloaded/installed through a user-approved flow consistent with their license.

## Storage and memory policy

- Keep runtime binaries and shared system libraries in one app-private runtime directory.
- Keep each container's prefix separate from the shared runtime.
- Provide a storage usage screen and a clean-cache action that never deletes user documents, installed applications, or container prefixes.
- Do not preload optional graphics drivers or multiple Wine builds into memory.
- Stop the X server and guest processes when the user exits the Windows desktop.
- Do not set a fixed RAM cap without device testing; Android's memory pressure and the actual selected Windows tool determine safe limits.

## NFS folder access

Use Android's Storage Access Framework to grant access to the user-selected NFS game folder. Expose that folder inside the Wine container as a stable drive mapping. Keep source files unchanged by default and make backups before any write operation.

## Device compatibility gate

The target handset is ARM64 Android with 6 GB RAM. The exact GPU backend must be detected on-device; do not assume Adreno. The first release should validate simple 32-bit Win32 utilities before adding 64-bit support or optional DirectX translation. A successful Gradle build is not an execution test.

## Release gate

A release is acceptable only after a physical-device test proves: runtime provisioning, Wine prefix creation, launching a real Win32 executable, file picker access to the NFS folder, save/reopen, keyboard input, external mouse and touchpad, and clean process shutdown. Record APK size, installed runtime size, idle RAM, and peak RAM during an editor session.
