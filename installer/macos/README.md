# ARTEMIS for macOS

This package runs the original ARTEMIS application on a Mac and uses that Mac to
automate a connected **Android** phone or Android emulator. ARTEMIS uses Android
ADB tooling; this package does not add iPhone/iOS automation support.

## Downloads

The GitHub Release provides separate builds for both Mac processor families:

- **Apple Silicon (M1, M2, M3, M4 and later):** files ending in arm64.
- **Intel Macs:** files ending in x64.

Each architecture includes a DMG, PKG installer, and ZIP copy of the application.

## Install

### DMG (recommended)

1. Open the matching DMG for your Mac.
2. Drag ARTEMIS.app into the Applications folder shortcut.
3. Open ARTEMIS from Applications. It launches Terminal to run the original setup.

### PKG

Open the matching PKG and follow the macOS installer. The installer places
ARTEMIS in /Applications.

### ZIP

Extract the matching ZIP and move ARTEMIS.app to Applications.

## First launch

The app opens Terminal because the original ARTEMIS bootstrap needs an interactive
terminal for first-time setup and optional MCP installation. It creates a writable
working copy in:

    ~/Library/Application Support/ARTEMIS

The first launch provisions Python 3.12+ and the project's dependencies with
uv. An internet connection is required. The app includes the already-built
Angular web console, so Node.js is not needed just to start the packaged release.

For Android device control, install Homebrew if it is not already present, then
install the Android tools:

    brew install android-platform-tools scrcpy ffmpeg

Connect the Android phone with a USB cable, enable Developer options and USB
debugging, then approve the computer's RSA authorization prompt on the phone.
ARTEMIS opens its local console at http://localhost:8000 in the default browser.

## Security notice

These CI-built packages are not signed with an Apple Developer ID and are not
notarized by Apple. macOS Gatekeeper may therefore show an unidentified-developer
warning. Only install software obtained from the project's official GitHub
Release. To open it, Control-click the app in Finder, choose Open, and
confirm the prompt. Do not disable Gatekeeper globally.

## Scope

This release targets macOS 13 or newer on Apple Silicon and Intel. It controls
Android devices from macOS; it does not control iPhones or iOS devices. The
ARTEMIS console remains the upstream local web interface opened in a browser.
## Build verification

The macOS workflow creates the AppleScript application bundle first, then upserts its standard bundle metadata (CFBundleIdentifier, CFBundleName, display name, and minimum macOS version) before packaging DMG, PKG, and ZIP variants. This keeps the build robust when Apple's osacompile emits a minimal Info.plist.
