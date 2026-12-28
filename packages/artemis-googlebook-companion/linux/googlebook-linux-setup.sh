#!/usr/bin/env bash
# Prepare the Googlebook Debian Linux Terminal VM for ARTEMIS.
set -Eeuo pipefail

if [[ ! -r /etc/os-release ]]; then
  echo "Não foi possível identificar a distribuição Linux." >&2
  exit 1
fi
. /etc/os-release
if [[ "\${ID:-}" != "debian" && "\${ID_LIKE:-}" != *debian* ]]; then
  echo "Este preparador foi feito para a VM Debian do Googlebook." >&2
  echo "Distribuição detectada: \${PRETTY_NAME:-desconhecida}" >&2
  exit 1
fi

if [[ "\${EUID}" -eq 0 ]]; then
  SUDO=()
elif command -v sudo >/dev/null 2>&1; then
  SUDO=(sudo)
else
  echo "Execute como root ou instale sudo para preparar a VM." >&2
  exit 1
fi

echo "==> Atualizando os índices Debian..."
"\${SUDO[@]}" apt-get update

echo "==> Instalando ADB, Fastboot, scrcpy, FFmpeg e ferramentas de desenvolvimento..."
"\${SUDO[@]}" apt-get install -y \
  adb fastboot scrcpy ffmpeg git curl ca-certificates \
  python3 python3-venv python3-pip python3-dev build-essential

if ! command -v uv >/dev/null 2>&1; then
  echo "==> Instalando uv para o usuário atual..."
  curl -LsSf https://astral.sh/uv/install.sh | sh
  export PATH="$HOME/.local/bin:$HOME/.cargo/bin:$PATH"
fi

echo
echo "==> Verificação das ferramentas"
adb version
if command -v scrcpy >/dev/null 2>&1; then scrcpy --version | head -n 1; fi
if command -v ffmpeg >/dev/null 2>&1; then ffmpeg -version | head -n 1; fi
if command -v uv >/dev/null 2>&1; then uv --version; fi

echo
echo "==> Dispositivos ADB visíveis para a VM"
adb start-server
adb devices -l

echo
echo "Preparação concluída."
echo "Entre na pasta raiz do repositório ARTEMIS e execute: ./start.sh"
echo "Para o assistente de conexões: bash packages/artemis-googlebook-companion/linux/artemis-device-connect.sh"
echo
echo "Observação: ADB USB só aparecerá se a passagem USB para a VM estiver"
echo "disponível no modelo/versão do Googlebook. ADB por rede também pode"
echo "funcionar com o Googlebook via Ethernet e o telefone no Wi-Fi, desde"
echo "que ambos estejam alcançáveis na mesma rede local."
