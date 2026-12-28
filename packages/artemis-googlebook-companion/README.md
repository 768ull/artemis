# ARTEMIS Googlebook Companion 2.0

O ARTEMIS Googlebook Companion é um painel Android nativo para o Googlebook OS. Ele reúne a configuração dos recursos nativos de integração com o telefone, o preparo do ambiente Debian Linux e os métodos de conexão ADB do ARTEMIS.

## Duas integrações distintas

### 1. Recursos nativos do Googlebook OS

O Googlebook já oferece recursos próprios de integração entre o computador e um telefone Android:

- **Cast My Apps:** abre e permite interagir com aplicativos do telefone na área de trabalho.
- **Arquivos do telefone:** mostra a pasta do aparelho no app Arquivos do Googlebook, permitindo transferir arquivos.
- **Notificações e continuidade:** recebe notificações e permite continuar tarefas do telefone.
- **Compartilhamento de internet:** integra a conectividade dos dispositivos.

Esses recursos são controlados pelo sistema operacional, não por este APK. O painel oferece instruções e atalhos para as configurações, mas não tenta imitar a transmissão de apps ou contornar as permissões do Googlebook.

Requisitos publicados pelo Google para os serviços entre dispositivos: Googlebook atualizado, telefone compatível com Android 17 ou superior, mesma Conta Google, Bluetooth e Wi-Fi ativos e os dois aparelhos na mesma rede ou hotspot. Algumas aplicações não podem ser transmitidas por causa de restrições de segurança ou conteúdo.

Caminho das configurações:
- Googlebook: **Configurações > Dispositivos conectados > Preferências de conexão > Serviços entre dispositivos**.
- Android: **Configurações > Google > Todos os serviços > Serviços entre dispositivos** (o caminho pode variar conforme o fabricante).

### 2. ARTEMIS executando na VM Debian Linux

O APK é o painel nativo de configuração e inicialização. O motor Python, a console completa e as ferramentas ADB continuam sendo executados na VM Debian do Terminal Linux do Googlebook.

O projeto usa recursos do Linux como `apt`, `git`, `ssh`, Python, runtimes e compiladores. O script de preparação instala as ferramentas locais necessárias:

```bash
bash packages/artemis-googlebook-companion/linux/googlebook-linux-setup.sh
```

Em seguida, dentro da raiz do repositório:

```bash
./start.sh
```

O Apps Lab é complementar: fornece aplicativos Linux gráficos em janelas próprias e integração de arquivos, mas não substitui o Terminal Linux usado pelo backend ARTEMIS.

## Métodos de conexão com o telefone — não apenas Wi-Fi

O ARTEMIS usa Android Debug Bridge (ADB). Escolha o transporte que o Googlebook/VM disponibiliza:

1. **USB-C:** ligue o telefone por cabo e execute `adb devices -l`. O controle cabeado não depende de Wi-Fi. A VM precisa receber o dispositivo USB; o pass-through USB para o Terminal Linux depende do suporte efetivo do modelo e da versão do Googlebook.
2. **Rede local por Ethernet:** o Googlebook pode usar Ethernet enquanto o telefone usa Wi-Fi, desde que ambos alcancem a mesma rede local e a VM Linux consiga chegar ao endereço e às portas ADB do telefone.
3. **Depuração sem fio:** Android 11+ permite parear pelo código exibido em Opções do desenvolvedor > Depuração sem fio. O helper pede o IP, a porta de pareamento e a porta principal de conexão.

O helper de conexões tem estes comandos:

```bash
bash packages/artemis-googlebook-companion/linux/artemis-device-connect.sh usb
bash packages/artemis-googlebook-companion/linux/artemis-device-connect.sh pair
bash packages/artemis-googlebook-companion/linux/artemis-device-connect.sh connect
bash packages/artemis-googlebook-companion/linux/artemis-device-connect.sh devices
```

Para o pareamento, use a porta de pareamento exibida no telefone. Depois, informe a porta principal mostrada na tela de Depuração sem fio. O helper executa `adb pair`, `adb connect` e `adb devices -l`.

**Bluetooth não é um transporte ADB.** Ele participa da descoberta e dos serviços entre dispositivos do Googlebook; a automação ARTEMIS usa USB quando disponível ou uma conexão ADB pela rede.

## Console ARTEMIS

Com o backend iniciado no Terminal Linux, o painel nativo abre a console original no navegador do sistema. O endereço padrão é `http://localhost:8000`, que depende do encaminhamento de portas localhost documentado pelo Googlebook para o navegador do host.

O APK não inclui o backend Python nem executa comandos Linux fora do sandbox. Essa separação respeita o limite de segurança da VM.

## Compilação

- Android Gradle Plugin 8.7.3
- Gradle 8.9
- JDK 17
- Android SDK 35
- APK Android nativo, sem WebView e sem dependências de interface de terceiros.

O pacote de release é assinado com chave de depuração para sideload. O APK não recebe permissões privilegiadas para controlar outro aparelho; a automação acontece pelo ADB do Linux.

## Documentação oficial

- [Serviços entre dispositivos](https://support.google.com/googlebook/answer/16945063)
- [Cast My Apps](https://support.google.com/googlebook/answer/16945281)
- [Arquivos do telefone no Googlebook](https://support.google.com/googlebook/answer/16941422)
- [ADB no Googlebook](https://developer.android.com/develop/adaptive-apps/guides/googlebook/adb-debugging)
- [Terminal Linux do Googlebook](https://developer.android.com/blog/posts/googlebook-linux-terminal-preview-vm)
