#!/usr/bin/env bash
# Small ADB transport helper for Googlebook's Debian Linux VM.
set -Eeuo pipefail

if ! command -v adb >/dev/null 2>&1; then
  echo "ADB não encontrado. Execute primeiro:"
  echo "bash packages/artemis-googlebook-companion/linux/googlebook-linux-setup.sh"
  exit 1
fi

adb start-server

show_devices() {
  echo
  echo "Dispositivos visíveis:"
  adb devices -l
}

case "\${1:-menu}" in
  usb)
    echo "Conecte o Android ao Googlebook por USB-C e aceite a autorização RSA no telefone."
    echo "Se o Googlebook/Linux não oferecer USB pass-through, a VM não verá o aparelho."
    show_devices
    ;;
  pair)
    read -r -p "IP ou nome do telefone: " phone_host
    read -r -p "Porta de pareamento exibida em Depuração sem fio: " pair_port
    if [[ -z "$phone_host" || -z "$pair_port" ]]; then
      echo "IP e porta de pareamento são obrigatórios." >&2
      exit 2
    fi
    echo "O ADB solicitará o código de pareamento exibido no telefone."
    adb pair "\${phone_host}:\${pair_port}"
    read -r -p "Porta principal de conexão exibida no telefone: " connect_port
    if [[ -z "$connect_port" ]]; then
      echo "Porta de conexão obrigatória." >&2
      exit 2
    fi
    adb connect "\${phone_host}:\${connect_port}"
    show_devices
    ;;
  connect)
    read -r -p "IP:porta do telefone: " endpoint
    if [[ -z "$endpoint" ]]; then
      echo "Informe IP:porta." >&2
      exit 2
    fi
    adb connect "$endpoint"
    show_devices
    ;;
  disconnect)
    adb disconnect
    show_devices
    ;;
  devices|list)
    show_devices
    ;;
  menu|*)
    echo "ARTEMIS · Googlebook · Conexões ADB"
    echo
    echo "Uso:"
    echo "  bash $0 usb         - procurar telefone conectado por cabo USB"
    echo "  bash $0 pair        - parear com o código do Android (rede local)"
    echo "  bash $0 connect     - conectar a IP:porta já pareado"
    echo "  bash $0 devices     - listar os aparelhos detectados"
    echo "  bash $0 disconnect  - desconectar aparelhos de rede"
    echo
    echo "Ethernet: o Googlebook pode usar cabo Ethernet e o telefone Wi-Fi"
    echo "na mesma LAN. Use 'pair' e informe o IP do telefone, desde que a"
    echo "VM Linux consiga alcançar esse endereço e as portas ADB."
    echo
    echo "USB: depende de USB pass-through habilitado para a VM Linux."
    ;;
esac
