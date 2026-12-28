#!/usr/bin/env bash
# Runs the original ARTEMIS bootstrap in Terminal, preserving interactive setup.
set -u

SCRIPT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd -P)"
SOURCE_DIR="${SCRIPT_DIR}/artemis-source"
APP_HOME="${HOME}/Library/Application Support/ARTEMIS"

if [[ ! -f "${SOURCE_DIR}/start.sh" || ! -f "${SOURCE_DIR}/pyproject.toml" ]]; then
    echo "ARTEMIS application files were not found inside this app bundle." >&2
    read -r -p "Press Return to close this window..." _
    exit 1
fi

mkdir -p "${APP_HOME}"
/usr/bin/rsync -a \
    --exclude='.git/' \
    --exclude='.github/' \
    --exclude='.venv/' \
    --exclude='.env' \
    --exclude='traces/' \
    --exclude='scratch/' \
    --exclude='outputs/' \
    --exclude='dist/' \
    --exclude='build/' \
    --exclude='tests/' \
    --exclude='**/__pycache__/' \
    --exclude='**/*.pyc' \
    --exclude='apps/showcase_ui/node_modules/' \
    --exclude='apps/showcase_ui/.angular/' \
    "${SOURCE_DIR}/" "${APP_HOME}/"

chmod 755 "${APP_HOME}/start.sh"
# Homebrew uses different default prefixes on Apple Silicon and Intel Macs.
export PATH="/opt/homebrew/bin:/usr/local/bin:${HOME}/.local/bin:${PATH}"
export PYTHONUTF8=1
export PYTHONUNBUFFERED=1
cd "${APP_HOME}"

echo "======================================================"
echo "             ARTEMIS for macOS"
echo "======================================================"
echo "The original ARTEMIS setup will now start."
echo "Keep this Terminal window open while ARTEMIS is running."
echo

bash "${APP_HOME}/start.sh"
STATUS=$?

echo
if [[ "${STATUS}" -ne 0 ]]; then
    echo "ARTEMIS stopped with exit code ${STATUS}."
else
    echo "ARTEMIS has stopped."
fi
read -r -p "Press Return to close this window..." _
exit "${STATUS}"
