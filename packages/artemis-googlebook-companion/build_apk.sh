#!/usr/bin/env bash
# Build the native ARTEMIS Googlebook Companion APK using Android SDK tools.
# This mirrors the lightweight AAPT2/D8 build path already used by the
# ARTEMIS accessibility helper and avoids a Gradle download in CI.
set -Eeuo pipefail

ROOT="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd -P)"
cd "$ROOT"

SDK_ROOT="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-}}"
if [[ -z "$SDK_ROOT" || ! -d "$SDK_ROOT" ]]; then
  echo "Android SDK not found. Set ANDROID_HOME." >&2
  exit 1
fi

PLATFORM="$SDK_ROOT/platforms/android-35"
if [[ ! -f "$PLATFORM/android.jar" ]]; then
  echo "Android SDK platform 35 is not installed: $PLATFORM" >&2
  exit 1
fi

BUILD_TOOLS="$SDK_ROOT/build-tools/35.0.0"
for tool in aapt2 d8 zipalign apksigner; do
  if [[ ! -x "$BUILD_TOOLS/$tool" ]]; then
    echo "Android build tool not found: $BUILD_TOOLS/$tool" >&2
    exit 1
  fi
done

if ! command -v javac >/dev/null 2>&1; then
  echo "javac not found. Install JDK 17." >&2
  exit 1
fi
PYTHON_BIN="$(command -v python3 || true)"
if [[ -z "$PYTHON_BIN" ]]; then
  echo "python3 is required to package classes.dex." >&2
  exit 1
fi

VERSION_CODE=3
VERSION_NAME="2.1.0"
BUILD="$ROOT/build"
rm -rf "$BUILD"
mkdir -p "$BUILD/gen" "$BUILD/classes" "$BUILD/res" "$BUILD/apk"

echo "Compiling Android resources with AAPT2..."
"$BUILD_TOOLS/aapt2" compile --dir app/src/main/res -o "$BUILD/res/resources.zip"

echo "Linking Android manifest and resources..."
"$BUILD_TOOLS/aapt2" link \
  -I "$PLATFORM/android.jar" \
  --manifest app/src/main/AndroidManifest.xml \
  --min-sdk-version 26 \
  --target-sdk-version 35 \
  --version-code "$VERSION_CODE" \
  --version-name "$VERSION_NAME" \
  --java "$BUILD/gen" \
  -o "$BUILD/apk/unaligned.apk" \
  "$BUILD/res/resources.zip"

echo "Compiling native Android Java source..."
mapfile -t JAVA_FILES < <(find "$BUILD/gen" app/src/main/java -type f -name '*.java' | sort)
if [[ "${#JAVA_FILES[@]}" -eq 0 ]]; then
  echo "No Java source files were found." >&2
  exit 1
fi
javac -encoding UTF-8 -source 8 -target 8 -Xlint:-options \
  -cp "$PLATFORM/android.jar" \
  -d "$BUILD/classes" \
  "${JAVA_FILES[@]}"

echo "Converting Java bytecode to DEX..."
mapfile -t CLASS_FILES < <(find "$BUILD/classes" -type f -name '*.class' | sort)
"$BUILD_TOOLS/d8" \
  --lib "$PLATFORM/android.jar" \
  --output "$BUILD/apk" \
  --min-api 26 \
  "${CLASS_FILES[@]}"

echo "Adding DEX to APK..."
"$PYTHON_BIN" - "$BUILD/apk/unaligned.apk" "$BUILD/apk/classes.dex" <<'PY'
import os
import sys
import zipfile

apk_path, dex_path = sys.argv[1:]
root = os.path.dirname(os.path.dirname(os.path.abspath(__file__))) if "__file__" in globals() else os.getcwd()
asset_path = os.path.join(root, "app", "src", "main", "assets", "ARTEMIS-Googlebook-Linux-Kit.tar.gz")
with zipfile.ZipFile(apk_path, "a", compression=zipfile.ZIP_DEFLATED) as apk:
    apk.write(dex_path, "classes.dex")
    if os.path.isfile(asset_path) and os.path.getsize(asset_path) > 0:
        apk.write(asset_path, "assets/ARTEMIS-Googlebook-Linux-Kit.tar.gz",
                  compress_type=zipfile.ZIP_STORED)
        print("Embedded ARTEMIS Googlebook Linux source kit.")
    else:
        print("Linux source kit not found; building without offline export asset.")
PY

echo "Zipaligning APK..."
"$BUILD_TOOLS/zipalign" -f -p 4 \
  "$BUILD/apk/unaligned.apk" "$BUILD/apk/aligned.apk"

KEYSTORE="${ANDROID_DEBUG_KEYSTORE:-$HOME/.android/debug.keystore}"
mkdir -p "$(dirname "$KEYSTORE")"
if [[ ! -f "$KEYSTORE" ]]; then
  echo "Creating a local Android debug signing key..."
  keytool -genkeypair -v \
    -keystore "$KEYSTORE" \
    -storepass android \
    -alias androiddebugkey \
    -keypass android \
    -keyalg RSA -keysize 2048 -validity 10000 \
    -dname "CN=Android Debug,O=ARTEMIS,C=US"
fi

echo "Signing APK..."
"$BUILD_TOOLS/apksigner" sign \
  --ks "$KEYSTORE" \
  --ks-pass pass:android \
  --key-pass pass:android \
  --ks-key-alias androiddebugkey \
  --out ARTEMIS-Googlebook-Companion.apk \
  "$BUILD/apk/aligned.apk"

echo "Verifying APK signature..."
"$BUILD_TOOLS/apksigner" verify --verbose ARTEMIS-Googlebook-Companion.apk
sha256sum ARTEMIS-Googlebook-Companion.apk
ls -lh ARTEMIS-Googlebook-Companion.apk
