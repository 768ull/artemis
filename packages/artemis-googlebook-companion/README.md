# ARTEMIS Googlebook Companion (APK)

This is a native Android companion app for Googlebook OS. It is designed to be
installed on the Googlebook Android application environment and launch the
existing ARTEMIS control console in the system browser.

## Architecture

- The ARTEMIS Python engine stays in the isolated Debian Linux Terminal VM.
- Android device communication is performed by the Linux-side ADB tools.
- The APK provides a native Googlebook setup panel and launches the original
  ARTEMIS console through the system browser. It does not embed a WebView.
- The default console address is `http://localhost:8000`. Googlebook's Linux
  Terminal documentation describes automatic localhost forwarding to the
  host browser; the APK hands the URL to that browser rather than trying to
  cross the Linux VM boundary itself.

The APK does not contain Python, ADB, or the ARTEMIS backend. It is a companion
launcher, not a standalone conversion of the backend into an Android app.

## Googlebook workflow

1. Open the Googlebook Terminal app and finish its first-time Linux VM setup.
2. Install or prepare the ARTEMIS Linux package in that Debian environment.
3. Run `artemis` in the Linux Terminal and keep the server running.
4. Install and open `ARTEMIS-Googlebook-Companion.apk`.
5. Open the control console from the APK. The default address uses Googlebook's
   Linux-to-host-browser localhost forwarding.
6. Put the Googlebook and Android phone on the same Wi-Fi network. On the phone,
   enable Developer options and Wireless debugging (Android 11+). Pair and
   connect from the Linux Terminal using Android Platform Tools, then use the
   ARTEMIS console to run mobile tasks.

The wireless ADB workflow is the intended first target. Direct USB passthrough
from the Linux VM depends on Googlebook model and OS support; Google announced
USB passthrough and ADB-over-USB as upcoming capabilities in its Linux Terminal
preview post.

## Build

Build with Android Gradle Plugin 8.7.3, Gradle 8.9, JDK 17, and Android SDK 35:

```bash
gradle :app:assembleDebug
```

The APK is a sideloadable debug build. It uses only platform Android APIs and
does not request Internet, accessibility, storage, or device-control
permissions. Actual automation remains in ARTEMIS running inside the Linux VM.

## Limitations

- This is a Googlebook companion/launcher. It is not an independent replacement
  for the Linux backend or the existing full ARTEMIS web console.
- The APK uses Android's normal browser handoff. Googlebook's documented
  localhost forwarding is specifically described for the host browser.
- Wireless debugging must be enabled and explicitly paired on the target phone.
- It does not automate an iPhone or iOS device.
