package com.artemis.googlebook;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * Native Googlebook companion dashboard for the ARTEMIS Linux engine.
 *
 * Googlebook's Cross-device Services, Cast My Apps and phone-files integration
 * belong to Googlebook OS itself. This app guides users to those OS features
 * and provides a native setup/control dashboard for the ARTEMIS engine running
 * in the isolated Debian Linux Terminal VM.
 */
public final class MainActivity extends Activity {
    private static final String PREFS = "artemis_googlebook";
    private static final String SERVER_KEY = "console_url";
    private static final String DEFAULT_SERVER = "http://localhost:8000";
    private static final int CREATE_LINUX_KIT_REQUEST = 2101;

    private EditText serverInput;

    private final int background = Color.rgb(8, 15, 28);
    private final int panel = Color.rgb(18, 31, 49);
    private final int panelSoft = Color.rgb(27, 44, 65);
    private final int accent = Color.rgb(67, 220, 198);
    private final int blue = Color.rgb(113, 147, 255);
    private final int orange = Color.rgb(255, 190, 105);
    private final int primaryText = Color.rgb(241, 246, 255);
    private final int secondaryText = Color.rgb(171, 188, 210);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(background);
        getWindow().setNavigationBarColor(background);
        getWindow().getDecorView().setSystemUiVisibility(0);
        buildScreen();
    }

    private void buildScreen() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(background);

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(22), dp(24), dp(22), dp(34));
        page.setGravity(Gravity.CENTER_HORIZONTAL);
        scroll.addView(page, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        page.addView(content, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView eyebrow = text("GOOGLEBOOK EDITION · ANDROID + LINUX", 11, accent, true);
        eyebrow.setLetterSpacing(0.10f);
        add(content, eyebrow, 0, 7);

        TextView title = text("ARTEMIS", 36, primaryText, true);
        title.setLetterSpacing(0.02f);
        add(content, title, 0, 3);

        TextView subtitle = text(
                "Central nativa para conectar, preparar e automatizar dispositivos Android.",
                15, secondaryText, false);
        subtitle.setLineSpacing(dp(3), 1f);
        add(content, subtitle, 0, 20);

        LinearLayout engine = card(content);
        add(engine, text("MOTOR DE AUTOMAÇÃO", 12, accent, true), 0, 8);
        add(engine, text(
                "O ARTEMIS completo continua executando dentro da VM Debian do Terminal Linux. " +
                "O APK é o painel nativo do Googlebook; ele não substitui a VM nem tenta contornar " +
                "o isolamento de segurança do sistema.",
                14, primaryText, false), 0, 12);
        addAction(engine, "ABRIR PAINEL ARTEMIS NO NAVEGADOR", accent, background,
                this::openConsole);
        addAction(engine, "COPIAR: ./start.sh", panelSoft, primaryText,
                () -> copyText("./start.sh", "Comando copiado. Execute na pasta do ARTEMIS no Terminal Linux."));

        LinearLayout os = card(content);
        add(os, text("INTEGRAÇÃO NATIVA COM SEU CELULAR", 12, blue, true), 0, 8);
        add(os, text(
                "O Googlebook já possui serviços do próprio sistema para reconhecer seu telefone, " +
                "continuar atividades, mostrar notificações, acessar arquivos e transmitir apps " +
                "do Android para a área de trabalho. O ARTEMIS não precisa nem consegue substituir " +
                "esses serviços do sistema.",
                14, primaryText, false), 0, 10);
        addBullet(os, "Apps do telefone: abra o ícone de apps do telefone na barra de tarefas para usar Cast My Apps.");
        addBullet(os, "Arquivos: no app Arquivos do Googlebook, selecione a pasta com o nome do telefone.");
        addBullet(os, "Notificações e continuidade: ative os recursos desejados em Serviços entre dispositivos.");
        add(os, text(
                "Requisitos publicados pelo Google: telefone compatível com Android 17 ou superior, " +
                "mesma Conta Google, Bluetooth e Wi-Fi ativos e os dois dispositivos na mesma rede. " +
                "A disponibilidade de alguns recursos varia por app.",
                12, orange, false), 0, 12);
        addAction(os, "ABRIR CONFIGURAÇÕES DO GOOGLEBOOK", panelSoft, primaryText,
                this::openSystemSettings);
        addLink(os, "Guia oficial: serviços entre dispositivos",
                "https://support.google.com/googlebook/answer/16945063");
        addLink(os, "Guia oficial: transmitir apps do telefone (Cast My Apps)",
                "https://support.google.com/googlebook/answer/16945281");
        addLink(os, "Guia oficial: arquivos do telefone no app Arquivos",
                "https://support.google.com/googlebook/answer/16941422");

        LinearLayout connections = card(content);
        add(connections, text("CONECTAR O ANDROID AO ARTEMIS", 12, accent, true), 0, 8);
        add(connections, text(
                "O ARTEMIS usa ADB dentro do Linux. Escolha o transporte que o seu Googlebook " +
                "realmente disponibiliza. Wi-Fi não é a única opção.",
                14, primaryText, false), 0, 12);

        addMethod(connections, "1 · USB-C / CABO",
                "Conexão direta, sem depender de Wi-Fi. Ligue o telefone ao Googlebook e execute " +
                "o comando abaixo no Terminal. Isso só funcionará quando a passagem USB estiver " +
                "disponível para a VM Linux no modelo e na versão do Googlebook usados.",
                "adb devices -l\nadb get-state",
                "COPIAR TESTE USB");
        addMethod(connections, "2 · REDE LOCAL / ETHERNET",
                "Não é obrigatório que o Googlebook use Wi-Fi. Por exemplo: o telefone pode ficar " +
                "no Wi-Fi enquanto o Googlebook usa cabo Ethernet ou um adaptador de rede, desde " +
                "que ambos alcancem a mesma rede local e a VM Linux consiga acessar o IP do telefone.",
                "adb pair IP_DO_TELEFONE:PORTA_DE_PAREAMENTO\n" +
                "adb connect IP_DO_TELEFONE:PORTA_DE_CONEXAO\n" +
                "adb devices -l",
                "COPIAR COMANDOS DE REDE");
        addMethod(connections, "3 · DEPURAÇÃO SEM FIO",
                "No telefone Android 11 ou superior, abra Opções do desenvolvedor > Depuração sem fio. " +
                "Use primeiro o endereço e a porta de pareamento com o código mostrado no telefone; " +
                "depois conecte usando a porta principal exibida na mesma tela.",
                "adb pair IP_DO_TELEFONE:PORTA_DE_PAREAMENTO\n" +
                "adb connect IP_DO_TELEFONE:PORTA_DE_CONEXAO\n" +
                "adb devices -l",
                "COPIAR COMANDOS ADB");
        add(connections, text(
                "Bluetooth ajuda os serviços nativos do Googlebook a descobrir dispositivos, mas " +
                "não é um transporte ADB para controlar o telefone. Para ADB, use USB quando " +
                "pass-through estiver disponível ou uma conexão de rede alcançável.",
                12, secondaryText, false), 0, 0);
        addLink(connections, "Documentação oficial: ADB no Googlebook",
                "https://developer.android.com/develop/adaptive-apps/guides/googlebook/adb-debugging");

        LinearLayout linux = card(content);
        add(linux, text("LINUX: PREPARAR O AMBIENTE COMPLETO", 12, blue, true), 0, 8);
        add(linux, text(
                "Use o Terminal Linux para executar o backend, instalar ferramentas e deixar " +
                "o ARTEMIS trabalhar com o ecossistema Debian. O Apps Lab é complementar: ele " +
                "instala aplicativos Linux gráficos em janelas próprias, mas não substitui a VM " +
                "de desenvolvimento usada pelo motor do ARTEMIS.",
                14, primaryText, false), 0, 12);
        add(linux, text("1. Dependências do Android e multimídia:", 13, secondaryText, true), 0, 5);
        addAction(linux, "COPIAR COMANDO DE INSTALAÇÃO DO LINUX", panelSoft, primaryText,
                () -> copyText(
                        "sudo apt update && sudo apt install -y adb fastboot scrcpy ffmpeg git curl ca-certificates python3 python3-venv python3-pip build-essential",
                        "Comando de dependências copiado."));
        add(linux, text("2. Baixar o projeto (se ainda não estiver instalado):", 13, secondaryText, true), 12, 5);
        addAction(linux, "COPIAR COMANDO GIT CLONE", panelSoft, primaryText,
                () -> copyText(
                        "git clone https://github.com/768ull/artemis.git && cd artemis",
                        "Comando Git copiado."));
        add(linux, text("3. Dentro da pasta do projeto:", 13, secondaryText, true), 12, 5);
        addAction(linux, "COPIAR: bash packages/artemis-googlebook-companion/linux/googlebook-linux-setup.sh",
                panelSoft, primaryText,
                () -> copyText(
                        "bash packages/artemis-googlebook-companion/linux/googlebook-linux-setup.sh",
                        "Preparador Linux copiado."));
        addAction(linux, "COPIAR: ./start.sh", accent, background,
                () -> copyText("./start.sh", "Comando de inicialização copiado."));
        add(linux, text(
                "O APK também inclui um arquivo compactado com o código-fonte completo do ARTEMIS " +
                "no Linux. Exporte esse pacote para o app Arquivos, compartilhe a pasta com a VM " +
                "Linux e extraia o conteúdo para executar o motor sem precisar clonar o projeto " +
                "novamente. As dependências do Debian ainda são instaladas na VM.",
                12, secondaryText, false), 0, 10);
        addAction(linux, "EXPORTAR PACOTE LINUX COMPLETO PARA ARQUIVOS", accent, background,
                this::exportLinuxKit);
        add(linux, text(
                "O preparador instala ferramentas do sistema e verifica o ADB. O inicializador " +
                "original do ARTEMIS continua responsável pelo ambiente Python e pelo backend.",
                12, secondaryText, false), 0, 0);
        addLink(linux, "Googlebook Linux Terminal: documentação oficial",
                "https://developer.android.com/blog/posts/googlebook-linux-terminal-preview-vm");

        LinearLayout lab = card(content);
        add(lab, text("APPS LAB E APLICATIVOS LINUX GRÁFICOS", 12, blue, true), 0, 8);
        add(lab, text(
                "No update de dezembro de 2026, o Apps Lab é uma prévia experimental do Googlebook " +
                "Labs. Ele prepara Debian 13 e oferece um catálogo de aplicativos Linux gráficos, " +
                "com janelas redimensionáveis, integração de arquivos e copiar/colar entre apps. " +
                "Ative em Configurações > Sistema > Avançado > Googlebook Labs, se o dispositivo " +
                "e a conta forem compatíveis.",
                14, primaryText, false), 0, 10);
        addLink(lab, "Informações recentes sobre o Apps Lab",
                "https://www.androidauthority.com/googlebooks-apps-lab-linux-3747898/");

        LinearLayout console = card(content);
        add(console, text("ENDEREÇO DO PAINEL", 12, accent, true), 0, 8);
        serverInput = new EditText(this);
        serverInput.setSingleLine(true);
        serverInput.setTextSize(15);
        serverInput.setTextColor(primaryText);
        serverInput.setHintTextColor(secondaryText);
        serverInput.setHint(DEFAULT_SERVER);
        serverInput.setInputType(android.text.InputType.TYPE_CLASS_TEXT |
                android.text.InputType.TYPE_TEXT_VARIATION_URI);
        serverInput.setPadding(dp(14), dp(12), dp(14), dp(12));
        serverInput.setText(getSharedPreferences(PREFS, MODE_PRIVATE)
                .getString(SERVER_KEY, DEFAULT_SERVER));
        serverInput.setBackground(roundRect(panelSoft, 12));
        add(console, serverInput, 0, 10);
        addAction(console, "ABRIR NO NAVEGADOR DO SISTEMA", accent, background,
                this::openConsole);
        addAction(console, "COPIAR ENDEREÇO", panelSoft, primaryText,
                () -> copyText(serverInput.getText().toString().trim(), "Endereço copiado."));

        TextView footer = text("ARTEMIS · GOOGLEBOOK EDITION · 2.1.0", 11, secondaryText, false);
        footer.setGravity(Gravity.CENTER);
        add(content, footer, 0, 18);

        setContentView(scroll);
    }

    private void addMethod(LinearLayout parent, String heading, String detail,
                           String command, String buttonLabel) {
        LinearLayout block = new LinearLayout(this);
        block.setOrientation(LinearLayout.VERTICAL);
        block.setPadding(dp(12), dp(12), dp(12), dp(12));
        block.setBackground(roundRect(panelSoft, 13));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.bottomMargin = dp(10);
        parent.addView(block, params);
        add(block, text(heading, 14, primaryText, true), 0, 6);
        TextView body = text(detail, 12, secondaryText, false);
        body.setLineSpacing(dp(2), 1f);
        add(block, body, 0, 9);
        addAction(block, buttonLabel, panel, accent, () -> copyText(command,
                "Comandos copiados. Revise os endereços e as portas antes de executar."));
    }

    private void addBullet(LinearLayout parent, String value) {
        TextView bullet = text("•  " + value, 13, primaryText, false);
        bullet.setLineSpacing(dp(2), 1f);
        add(parent, bullet, 0, 8);
    }

    private void addLink(LinearLayout parent, String label, String url) {
        TextView link = text(label + "  ↗", 13, accent, true);
        link.setPadding(0, dp(7), 0, dp(7));
        link.setClickable(true);
        link.setFocusable(true);
        add(parent, link, 0, 0);
        link.setOnClickListener(v -> openExternal(url));
    }

    private void addAction(LinearLayout parent, String label, int fill, int foreground,
                           Runnable action) {
        TextView button = text(label, 12, foreground, true);
        button.setGravity(Gravity.CENTER);
        button.setPadding(dp(14), dp(14), dp(14), dp(14));
        button.setBackground(roundRect(fill, 12));
        button.setClickable(true);
        button.setFocusable(true);
        add(parent, button, 0, 8);
        button.setOnClickListener(v -> action.run());
    }

    private LinearLayout card(LinearLayout parent) {
        LinearLayout item = new LinearLayout(this);
        item.setOrientation(LinearLayout.VERTICAL);
        item.setPadding(dp(17), dp(17), dp(17), dp(17));
        item.setBackground(roundRect(panel, 18));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.bottomMargin = dp(14);
        parent.addView(item, params);
        return item;
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        view.setTypeface(Typeface.create("sans-serif",
                bold ? Typeface.BOLD : Typeface.NORMAL));
        return view;
    }

    private void add(LinearLayout parent, View child, int top, int bottom) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.topMargin = dp(top);
        params.bottomMargin = dp(bottom);
        parent.addView(child, params);
    }

    private GradientDrawable roundRect(int fill, int radiusDp) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(fill);
        drawable.setCornerRadius(dp(radiusDp));
        return drawable;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private void exportLinuxKit() {
        try {
            Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("application/gzip");
            intent.putExtra(Intent.EXTRA_TITLE, "ARTEMIS-Googlebook-Linux-Kit.tar.gz");
            startActivityForResult(intent, CREATE_LINUX_KIT_REQUEST);
        } catch (Exception e) {
            Toast.makeText(this, "Não foi possível abrir o seletor de arquivos.",
                    Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != CREATE_LINUX_KIT_REQUEST || resultCode != RESULT_OK ||
                data == null || data.getData() == null) {
            return;
        }

        long written = 0;
        try (InputStream input = getAssets().open("ARTEMIS-Googlebook-Linux-Kit.tar.gz");
             OutputStream output = getContentResolver().openOutputStream(data.getData(), "wt")) {
            if (output == null) {
                throw new IOException("O provedor de arquivos não abriu o destino.");
            }
            byte[] buffer = new byte[64 * 1024];
            int count;
            while ((count = input.read(buffer)) != -1) {
                output.write(buffer, 0, count);
                written += count;
            }
            output.flush();
            Toast.makeText(this,
                    "Pacote Linux exportado (" + written + " bytes). Agora compartilhe a pasta com o Terminal Linux.",
                    Toast.LENGTH_LONG).show();
        } catch (IOException e) {
            Toast.makeText(this, "Falha ao exportar o pacote Linux: " + e.getMessage(),
                    Toast.LENGTH_LONG).show();
        }
    }

    private void openConsole() {
        String raw = serverInput.getText().toString().trim();
        if (raw.isEmpty()) raw = DEFAULT_SERVER;
        if (!raw.contains("://")) raw = "http://" + raw;

        Uri uri = Uri.parse(raw);
        String scheme = uri.getScheme();
        if (uri.getHost() == null || scheme == null ||
                !(scheme.equalsIgnoreCase("http") || scheme.equalsIgnoreCase("https"))) {
            Toast.makeText(this, "Informe um endereço HTTP ou HTTPS válido.",
                    Toast.LENGTH_LONG).show();
            return;
        }

        String address = uri.toString();
        while (address.endsWith("/")) {
            address = address.substring(0, address.length() - 1);
        }
        getSharedPreferences(PREFS, MODE_PRIVATE).edit()
                .putString(SERVER_KEY, address).apply();
        openExternal(address);
    }

    private void openSystemSettings() {
        try {
            startActivity(new Intent(Settings.ACTION_SETTINGS));
        } catch (Exception e) {
            Toast.makeText(this, "Não foi possível abrir as configurações.",
                    Toast.LENGTH_LONG).show();
        }
    }

    private void copyText(String value, String message) {
        ClipboardManager clipboard = (ClipboardManager)
                getSystemService(Context.CLIPBOARD_SERVICE);
        if (clipboard != null) {
            clipboard.setPrimaryClip(ClipData.newPlainText("ARTEMIS", value));
            Toast.makeText(this, message, Toast.LENGTH_LONG).show();
        }
    }

    private void openExternal(String url) {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            intent.addCategory(Intent.CATEGORY_BROWSABLE);
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, "Não foi possível abrir o navegador.",
                    Toast.LENGTH_LONG).show();
        }
    }
}
