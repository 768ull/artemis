# ARTEMIS for Windows 10

The Windows installer is produced by GitHub Actions. It installs the original ARTEMIS
repository into the current user's LocalAppData\Programs folder and creates a Start
menu shortcut. Administrator access is not required for the installer itself.

## First launch

1. Run ARTEMIS from the Start menu shortcut.
2. Keep the console window open while the initial setup runs.
3. ARTEMIS uses uv to provision Python 3.12+ and synchronize the locked project
   dependencies. The frontend is already built and included in the installer.
4. The existing Windows bootstrap checks for ADB, scrcpy and FFmpeg. ADB and
   scrcpy can be installed in the user profile when they are missing.
5. The local console opens in the default browser at http://localhost:8000.

An internet connection is required for the initial dependency setup. Connect an
Android device and enable USB debugging before attempting device automation.
The installer supports Windows 10/11 64-bit. It does not turn ARTEMIS into a
standalone native desktop interface: the original web console is opened locally
in the browser, exactly as the upstream project is designed to do.

## Build

The workflow builds the Angular frontend using the repository's locked npm
dependencies, then compiles the installer definition with Inno Setup 6. It publishes
ARTEMIS-Setup-Windows-x64.exe to the windows-installer GitHub Release and
also uploads a workflow artifact.
