#!/usr/bin/env bash
# Installs the portable ARTEMIS Linux archive for the current user.
set -Eeuo pipefail

ROOT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd -P)"
if [[ ! -d "${ROOT_DIR}/usr/lib/artemis" || ! -x "${ROOT_DIR}/usr/bin/artemis" ]]; then
    echo "This installer must be run from the extracted ARTEMIS-Linux archive." >&2
    exit 1
fi

DATA_HOME="${XDG_DATA_HOME:-${HOME}/.local/share}"
APP_BUNDLE="${DATA_HOME}/artemis-bundle"
BIN_HOME="${HOME}/.local/bin"
APP_HOME="${HOME}/.local/share/applications"
ICON_HOME="${HOME}/.local/share/icons/hicolor/scalable/apps"

mkdir -p "${APP_BUNDLE}/usr" "${BIN_HOME}" "${APP_HOME}" "${ICON_HOME}"
cp -a "${ROOT_DIR}/usr/." "${APP_BUNDLE}/usr/"
chmod 755 "${APP_BUNDLE}/usr/bin/artemis"
ln -sfn "${APP_BUNDLE}/usr/bin/artemis" "${BIN_HOME}/artemis"

if [[ -f "${APP_BUNDLE}/usr/share/icons/hicolor/scalable/apps/artemis.svg" ]]; then
    cp "${APP_BUNDLE}/usr/share/icons/hicolor/scalable/apps/artemis.svg" "${ICON_HOME}/artemis.svg"
fi

if [[ -f "${APP_BUNDLE}/usr/share/applications/artemis.desktop" ]]; then
    sed \
      -e "s|^Exec=artemis$|Exec=${BIN_HOME}/artemis|" \
      -e "s|^Icon=artemis$|Icon=${ICON_HOME}/artemis.svg|" \
      "${APP_BUNDLE}/usr/share/applications/artemis.desktop" > "${APP_HOME}/artemis.desktop"
    chmod 644 "${APP_HOME}/artemis.desktop"
fi

if command -v update-desktop-database >/dev/null 2>&1; then
    update-desktop-database "${APP_HOME}" >/dev/null 2>&1 || true
fi

echo
echo "ARTEMIS was installed for the current user."
echo "Launch it from the applications menu or run:"
echo "  ${BIN_HOME}/artemis"
echo
echo "No administrator password is needed for this installation."
echo "On first launch, ARTEMIS downloads its Python runtime/dependencies and checks Android tools."
