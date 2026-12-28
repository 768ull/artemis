# ARTEMIS for macOS

The macOS release is built on a Linux runner and is distributed as one
**universal ZIP** for both Apple Silicon (M1/M2/M3/M4 and later) and Intel Macs.
The package contains an ARTEMIS.app launcher bundle and a double-clickable
Start ARTEMIS.command fallback.

## Download and install

1. Download ARTEMIS-macOS-Universal.zip from the
   [official GitHub Release](https://github.com/768ull/artemis/releases/tag/macos-installer).
2. Extract the ZIP in Finder.
3. Move ARTEMIS.app to Applications.
4. Double-click ARTEMIS. It opens Terminal and starts the original ARTEMIS setup.
5. If Finder does not launch the app, double-click Start ARTEMIS.command
   from the extracted folder instead.

On first launch, Terminal prepares the original Python runtime and project
dependencies, then ARTEMIS opens its local console in the default browser at
http://localhost:8000. An internet connection is required for first-time setup.

## Android device control

This package runs ARTEMIS on the Mac and automates Android phones or Android
emulators through ADB. It does not add iPhone/iOS automation.

For a USB connection, enable Developer Options and USB debugging on the Android
phone, connect it to the Mac, and approve the computer's RSA authorization
prompt. Homebrew with these tools is recommended:

    brew install android-platform-tools scrcpy ffmpeg

ADB wireless debugging can also be used on supported Android versions.

## What the Linux-built package is (and is not)

The ZIP contains the original ARTEMIS source, its already-built Angular web
console, a script-based macOS application bundle, and a Terminal launcher.
It is architecture-independent, so the same ZIP works on Apple Silicon and
Intel; Python and native dependencies are installed for the actual Mac during
first launch.

Because the package is assembled on Linux, it does not use Apple's
osacompile, hdiutil, or pkgbuild. It therefore publishes a ZIP rather
than pretending to be a native DMG or PKG. The app's bundle executable is a
shell launcher, not a standalone Mach-O application binary.

The package is not signed with an Apple Developer ID and is not notarized.
macOS Gatekeeper may require Control-click > Open for the first launch.
Do not disable Gatekeeper globally. Download only from the official release.

## Supported system

- macOS 13 or newer
- Apple Silicon (arm64) and Intel (x64)
- An internet connection for first-time dependency setup
