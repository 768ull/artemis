# ARTEMIS Googlebook Companion 2.1

O ARTEMIS Googlebook Companion é um painel Android nativo para o Googlebook OS. A partir desta versão, o APK também embute um arquivo compactado com o código-fonte completo do repositório ARTEMIS, que pode ser exportado para o app Arquivos e disponibilizado à VM Debian Linux.

## O que vem no APK

- Painel Android nativo, sem WebView.
- Instruções e atalhos para os recursos nativos do Googlebook: Cast My Apps, serviços entre dispositivos, notificações, continuidade e arquivos do telefone.
- Assistente de conexão ADB para USB-C, rede local/Ethernet e Depuração sem fio.
- Comandos para preparar o Debian Linux com ADB, Fastboot, scrcpy, FFmpeg e ferramentas de desenvolvimento.
- **Pacote Linux completo embutido:** exporte o arquivo `ARTEMIS-Googlebook-Linux-Kit.tar.gz` pelo seletor do sistema. O mesmo arquivo fica disponível como asset separado na página Releases.

## Integração nativa do Googlebook OS

O Googlebook possui recursos do próprio sistema operacional para:

- **Cast My Apps:** abrir e interagir com aplicativos do telefone na área de trabalho.
- **Arquivos do telefone:** mostrar a pasta do aparelho no app Arquivos e transferir arquivos.
- **Notificações e continuidade:** sincronizar notificações e continuar atividades.
- **Compartilhamento de internet:** permitir que os dispositivos compartilhem conectividade.

Esses recursos são controlados pelo Googlebook OS, não por este APK. O painel orienta a ativação e direciona às configurações, mas não imita a transmissão de apps nem contorna permissões do sistema.

Requisitos publicados pelo Google para os serviços entre dispositivos: Googlebook atualizado, telefone compatível com Android 17 ou superior, mesma Conta Google, Bluetooth e Wi-Fi ativos e os dois aparelhos na mesma rede ou hotspot. A compatibilidade e disponibilidade dos recursos variam conforme o dispositivo e o aplicativo.

Caminhos:
- Googlebook: **Configurações > Dispositivos conectados > Preferências de conexão > Serviços entre dispositivos**.
- Android: **Configurações > Google > Todos os serviços > Serviços entre dispositivos** (pode variar conforme o fabricante).

## Exportar e instalar o projeto completo no Linux

1. Abra o APK no Googlebook e toque em **Exportar pacote Linux completo para Arquivos**.
2. Salve `ARTEMIS-Googlebook-Linux-Kit.tar.gz` em Downloads ou em outra pasta escolhida no seletor.
3. No app Arquivos do Googlebook, compartilhe essa pasta com o Terminal Linux/VM (o Googlebook solicita permissão explícita para disponibilizar pastas ao Linux).
4. No Terminal Linux, crie uma pasta e extraia o arquivo compartilhado para ela.
5. Entre na pasta extraída e execute:

```bash
bash packages/artemis-googlebook-companion/linux/googlebook-linux-setup.sh
./start.sh
```

O preparador instala os pacotes Debian necessários e verifica as ferramentas. O script `start.sh` original do projeto prepara o ambiente Python e inicia o motor ARTEMIS. O arquivo compactado contém o código-fonte do repositório, mas não inclui a VM Debian, o runtime do sistema nem dependências binárias; elas são instaladas no Linux.

O Apps Lab é complementar: oferece aplicativos Linux gráficos em janelas próprias, integração de arquivos, copiar/colar e outras funções. Para executar o backend ARTEMIS, use o Terminal Linux/VM, não trate o Apps Lab como substituto do ambiente completo de desenvolvimento.

## Conectar o telefone sem ficar limitado ao Wi-Fi

O ARTEMIS usa Android Debug Bridge (ADB), com estes caminhos:

1. **USB-C:** conecte por cabo e execute `adb devices -l`. Funciona sem Wi-Fi quando o Googlebook expõe o dispositivo USB para a VM Linux. A passagem USB para a VM depende do modelo e da versão do sistema; não é universal.
2. **Ethernet + Wi-Fi:** o Googlebook pode estar ligado por cabo Ethernet e o telefone por Wi-Fi. Ambos precisam alcançar a mesma rede local, e a VM Linux precisa conseguir acessar o IP e as portas ADB do telefone.
3. **Depuração sem fio:** Android 11+ permite parear pelo código em Opções do desenvolvedor > Depuração sem fio. Depois do pareamento, use a porta de conexão mostrada pelo telefone.

Helper no Linux:

```bash
bash packages/artemis-googlebook-companion/linux/artemis-device-connect.sh usb
bash packages/artemis-googlebook-companion/linux/artemis-device-connect.sh pair
bash packages/artemis-googlebook-companion/linux/artemis-device-connect.sh connect
bash packages/artemis-googlebook-companion/linux/artemis-device-connect.sh devices
```

Bluetooth ajuda o Googlebook OS a descobrir aparelhos, mas não é um transporte ADB. Para automação ARTEMIS, use USB quando suportado ou uma ligação ADB pela rede.

## Console ARTEMIS

Com o servidor iniciado no Terminal Linux, o painel abre a console original no navegador do sistema. O endereço padrão é `http://localhost:8000`, aproveitando o encaminhamento localhost documentado pelo Googlebook para o navegador do host.

O APK não executa o backend Python fora do sandbox Android. A automação e o acesso ao ADB ficam dentro da VM Linux isolada, preservando a arquitetura de segurança do Googlebook.

## Compilação

- Android Gradle Plugin 8.7.3
- Gradle 8.9
- JDK 17
- Android SDK 35
- Java Android nativo, sem WebView ou framework visual de terceiros.
- APK assinado com chave de depuração para instalação manual.

## Documentação oficial

- [Serviços entre dispositivos](https://support.google.com/googlebook/answer/16945063)
- [Cast My Apps](https://support.google.com/googlebook/answer/16945281)
- [Arquivos do telefone no Googlebook](https://support.google.com/googlebook/answer/16941422)
- [ADB no Googlebook](https://developer.android.com/develop/adaptive-apps/guides/googlebook/adb-debugging)
- [Terminal Linux do Googlebook](https://developer.android.com/blog/posts/googlebook-linux-terminal-preview-vm)
