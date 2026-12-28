# ARTEMIS for Linux

The Linux packages keep the original ARTEMIS application and its existing
`start.sh` bootstrap. The Angular console is built before packaging, so Node.js
is not needed just to launch an installed release.

## Available formats

- **AppImage** — convenient single-file launcher for many desktop Linux systems.
- **DEB** — Debian, Ubuntu, Linux Mint, Pop!_OS and other Debian-based distributions.
- **RPM** — Fedora, RHEL, Rocky Linux, AlmaLinux and openSUSE.
- **Portable TAR.GZ** — for other distributions or users who prefer a per-user install.

The published packages target **64-bit x86_64 Linux** and standard glibc-based
desktop distributions. They are not 32-bit builds; Alpine/musl and ARM devices
are not covered by this release. The portable archive is the fallback when a
distribution does not use DEB or RPM.

## Install

### AppImage

Download `ARTEMIS-Linux-x86_64.AppImage`, make it executable, and launch it:

```bash
chmod +x ARTEMIS-Linux-x86_64.AppImage
./ARTEMIS-Linux-x86_64.AppImage
```

Some older systems may need FUSE 2. If AppImage cannot mount, use the portable
TAR.GZ package instead.

### Debian / Ubuntu

```bash
sudo apt install ./artemis_amd64.deb
```

### Fedora / RHEL / openSUSE

```bash
sudo dnf install ./artemis-*.noarch.rpm
```

On openSUSE, use `sudo zypper install ./artemis-*.noarch.rpm`.

### Other distributions (portable)

1. Extract `ARTEMIS-Linux-x86_64.tar.gz`.
2. Open the extracted folder in a terminal.
3. Run `./install.sh`.

The portable installer places ARTEMIS under the current user's
`~/.local/share`, creates a launcher in `~/.local/bin`, and adds an application
menu entry. It does not require administrator access. Add `~/.local/bin` to
your `PATH` if your desktop environment does not already include it.

## First launch and Android tools

On the first launch, ARTEMIS provisions its Python 3.12+ runtime with `uv`,
synchronizes the Python dependencies, and checks ADB, scrcpy and FFmpeg. An
internet connection is needed for this setup. The existing Linux bootstrap
tries the available system package manager where supported and has user-space
fallbacks for important Android tools.

Connect an Android device with USB debugging enabled. Accept the RSA
authorization prompt on the phone. The local ARTEMIS console opens in the
default browser at `http://localhost:8000`.

The Linux package does not replace the web console with a separate native GUI;
it launches the original ARTEMIS console locally in the browser.
