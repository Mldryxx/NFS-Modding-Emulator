# Windows Engine Integration Plan

## Decision

The current Kotlin launcher is not a Windows compatibility layer. Do not extend it with placeholder process calls. The application needs a real Android Wine environment and its native runtime.

The selected upstream implementation to evaluate and integrate is Winlator:
- Android application: https://github.com/brunodev85/winlator
- Android app module: https://github.com/brunodev85/winlator-app
- The upstream repository uses submodules for its app, graphics (Gladio), and Vortek components.
- The app module includes container management, RootFS installation, Wine installation, Box64 integration, X server display, and input-control infrastructure.

The upstream Winlator project is LGPL-2.1. Preserve its license notices and provide corresponding source for modified LGPL components. Every bundled dependency must retain its own license. Do not redistribute Microsoft VC++/.NET/DirectX installers unless the applicable license explicitly allows it.

## Why the existing launcher cannot be called an emulator

The current MainActivity is a native Android screen. Its EXE picker only remembers the selected file; it does not invoke Wine. The keyboard overlay does not forward key events to a Windows process. The mouse code only selects Android's pointer icon. The virtual C: drive is explanatory text, not a mounted Wine prefix.

The runtime package inspector/installer is not a Wine runtime. A ZIP passing validation does not make its binaries executable on Android.

## Integration sequence

1. Replace the placeholder launcher as the execution backend with the Winlator Android application/runtime, retaining this repository's NFS-specific identity and workflows.
2. Integrate and pin the upstream app, Gladio and Vortek source revisions; initialize all submodules in CI.
3. Keep the host ABI restricted to arm64-v8a for the first target. Build and validate native components with the required Android NDK/CMake versions.
4. Use the upstream RootFS/Wine installation pipeline and container model. Make first-run provisioning automatic and visible in the app; do not ask users to locate/import arbitrary runtime ZIP files.
5. Create an NFS Modding profile with a lightweight desktop/container preset. Provide shortcuts only for EXE files selected by the user. Do not bundle Binary/Binarius, TexEd, CFG Installer or save editors.
6. Route Android IME text/key events, hardware keyboard events, mouse buttons, wheel, pointer movement and touchpad emulation through the X server/input-control layer.
7. Add dependency setup inside the container for Wine Mono and legally distributable components. Provide in-app links/install flows for proprietary Microsoft redistributables instead of bundling them without permission.
8. Verify on a physical ARM64 Android device: first-run RootFS setup, create container, launch known 32-bit and 64-bit Windows utilities, install an EXE, open/save files through shared storage, keyboard, mouse and restart persistence.
9. Only mark the emulator complete after the above on-device tests pass and publish a reproducible APK build with source/license notices.

## Acceptance criteria

- A user can install the APK, finish automatic first-run setup, and reach a real Wine desktop/container.
- A user can choose an arbitrary EXE and launch its installer/application.
- A Windows application can access the selected NFS game folder and save changes.
- Keyboard, mouse, touchpad, clipboard, and display scaling work in the Windows session.
- The APK does not bundle NFS modding utilities; users install their own copies.
- No completion claim is made based only on a successful Android launcher compilation.
