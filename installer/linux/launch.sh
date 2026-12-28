#!/usr/bin/env bash
# ARTEMIS Linux launcher. Resolves the packaged source into a writable
# per-user directory before running the project's original start.sh.
set -Eeuo pipefail

LAUNCHER_PATH="${BASH_SOURCE[0]}"
if command -v readlink >/dev/null 2>&1; then
    LAUNCHER_PATH="$(readlink -f -- "${LAUNCHER_PATH}" 2>/dev/null || printf '%s' "${LAUNCHER_PATH}")"
fi
SCRIPT_DIR="$(cd -- "$(dirname -- "${LAUNCHER_PATH}")" && pwd -P)"

if [[ -n "${ARTEMIS_APPDIR:-}" && -d "${ARTEMIS_APPDIR}/usr/lib/artemis" ]]; then
    SOURCE_DIR="${ARTEMIS_APPDIR}/usr/lib/artemis"
elif [[ -d "${SCRIPT_DIR}/../lib/artemis" ]]; then
    SOURCE_DIR="$(cd -- "${SCRIPT_DIR}/../lib/artemis" && pwd -P)"
else
    echo "ARTEMIS package files were not found." >&2
    echo "Reinstall the Linux package or extract the portable archive again." >&2
    exit 1
fi

if [[ ! -f "${SOURCE_DIR}/start.sh" || ! -f "${SOURCE_DIR}/pyproject.toml" ]]; then
    echo "The ARTEMIS installation is incomplete: start.sh or pyproject.toml is missing." >&2
    exit 1
fi

DATA_HOME="${XDG_DATA_HOME:-${HOME}/.local/share}"
APP_HOME="${DATA_HOME}/artemis"
SOURCE_VERSION="$(cat "${SOURCE_DIR}/.linux-package-version" 2>/dev/null || printf 'source')"
INSTALLED_VERSION=""
if [[ -f "${APP_HOME}/.linux-package-version" ]]; then
    INSTALLED_VERSION="$(cat "${APP_HOME}/.linux-package-version")"
fi

if [[ ! -f "${APP_HOME}/start.sh" || "${INSTALLED_VERSION}" != "${SOURCE_VERSION}" ]]; then
    mkdir -p "${APP_HOME}"
    echo "Preparing ARTEMIS ${SOURCE_VERSION} for this Linux user..."
    tar -C "${SOURCE_DIR}" \
        --exclude='./.git' \
        --exclude='./.venv' \
        --exclude='./.env' \
        --exclude='./traces' \
        --exclude='./scratch' \
        --exclude='./outputs' \
        --exclude='./dist' \
        --exclude='./apps/showcase_ui/node_modules' \
        --exclude='./apps/showcase_ui/.angular' \
        -cf - . | tar -C "${APP_HOME}" -xf -
    printf '%s\n' "${SOURCE_VERSION}" > "${APP_HOME}/.linux-package-version"
fi

export PYTHONUTF8=1
export PYTHONUNBUFFERED=1
cd "${APP_HOME}"
exec bash "${APP_HOME}/start.sh" "$@"
