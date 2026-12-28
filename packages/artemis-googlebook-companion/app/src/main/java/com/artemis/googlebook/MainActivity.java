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
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Locale;

/**
 * Native Googlebook companion. It hands off the ARTEMIS console to the system
 * browser so Googlebook's Linux-to-host-browser localhost forwarding can work.
 * It intentionally does not embed a WebView or attempt to cross the Linux VM
 * security boundary from inside an Android app.
 */
public final class MainActivity extends Activity {
    private static final String PREFS = "artemis_googlebook";
    private static final String SERVER_KEY = "console_url";
    private static final String DEFAULT_SERVER = "http://localhost:8000";

    private EditText serverInput;
    private SharedPreferences preferences;

    private final int background = Color.rgb(10, 17, 30);
    private final int panel = Color.rgb(20, 32, 50);
    private final int panelSoft = Color.rgb(25, 41, 62);
    private final int accent = Color.rgb(67, 220, 198);
    private final int blue = Color.rgb(113, 147, 255);
    private final int primaryText = Color.rgb(241, 246, 255);
    private final int secondaryText = Color.rgb(171, 188, 210);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(background);
        getWindow().setNavigationBarColor(background);
        getWindow().getDecorView().setSystemUiVisibility(0);
        preferences = getSharedPreferences(PREFS, MODE_PRIVATE);
        buildScreen();
    }

    private void buildScreen() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(background);

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(22), dp(22), dp(22), dp(30));
        page.setGravity(Gravity.CENTER_HORIZONTAL);
        scroll.addView(page, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setMaxWidth(dp(760));
        page.addView(content, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView eyebrow = text("GOOGLEBOOK COMPANION", 11, accent, true);
        eyebrow.setLetterSpacing(0.13f);
        add(content, eyebrow, 0, 8);

        TextView title = text("ARTEMIS", 34, primaryText, true);
        title.setLetterSpacing(0.02f);
        add(content, title, 0, 2);

        TextView subtitle = text(
                "Controle seu telefone Android usando o Googlebook.",
                16, secondaryText, false);
        add(content, subtitle, 0, 22);

        LinearLayout statusCard = card(content);
        TextView statusTitle = text("COMO O CONTROLE FUNCIONA", 12, accent, true);
        add(statusCard, statusTitle, 0, 10);

        TextView statusBody = text(
                "O motor ARTEMIS roda no Terminal Linux do Googlebook. " +
                "Este APK nativo abre o painel original no navegador do sistema, " +
                "aproveitando o encaminhamento local do Googlebook.",
                14, primaryText, false);
        statusBody.setLineSpacing(dp(3), 1f);
        add(statusCard, statusBody, 0, 0);

        LinearLayout stepsCard = card(content);
        add(stepsCard, text("PREPARAÇÃO", 12, blue, true), 0, 12);
        addStep(stepsCard, "1", "Abra o Terminal", 
                "No Googlebook, abra o aplicativo Terminal e inicie o ARTEMIS no ambiente Linux.");
        addStep(stepsCard, "2", "Conecte o telefone por Wi-Fi",
                "Deixe o Googlebook e o telefone na mesma rede. No telefone, ative Opções do desenvolvedor e Depuração sem fio (Android 11 ou superior).");
        addStep(stepsCard, "3", "Faça o pareamento ADB",
                "No Terminal Linux, use o código e a porta de pareamento mostrados em Depuração sem fio. Depois conecte usando a porta de conexão exibida pelo telefone.");
        addStep(stepsCard, "4", "Abra o painel",
                "Com o servidor ARTEMIS em execução, abra a central de controle abaixo. O painel original continua sendo a interface completa do projeto.");

        LinearLayout serverCard = card(content);
        add(serverCard, text("ENDEREÇO DO PAINEL", 12, accent, true), 0, 8);
        serverInput = new EditText(this);
        serverInput.setSingleLine(true);
        serverInput.setTextSize(15);
        serverInput.setTextColor(primaryText);
        serverInput.setHintTextColor(secondaryText);
        serverInput.setHint("http://localhost:8000");
        serverInput.setInputType( android.text.InputType.TYPE_CLASS_TEXT |
                android.text.InputType.TYPE_TEXT_VARIATION_URI);
        serverInput.setSelectAllOnFocus(false);
        serverInput.setPadding(dp(14), dp(12), dp(14), dp(12));
        serverInput.setText(preferences.getString(SERVER_KEY, DEFAULT_SERVER));
        serverInput.setBackground(roundRect(panelSoft, 12, 0, 0));
        add(serverCard, serverInput, 0, 14);

        TextView openButton = button("ABRIR CENTRAL DE CONTROLE", accent, background);
        add(serverCard, openButton, 0, 8);
        openButton.setOnClickListener(v -> openConsole());

        TextView copyButton = button("COPIAR COMANDO PARA O TERMINAL", panelSoft, primaryText);
        add(serverCard, copyButton, 0, 0);
        copyButton.setOnClickListener(v -> copyText("artemis",
                "Comando copiado. Execute 'artemis' no Terminal Linux."));

        LinearLayout notesCard = card(content);
        add(notesCard, text("IMPORTANTE", 12, blue, true), 0, 9);
        TextView note = text(
                "Este APK é o aplicativo companheiro do Googlebook, não uma conversão do " +
                "backend Python para Android. O Terminal Linux precisa estar aberto e o " +
                "servidor ARTEMIS precisa estar em execução. O caminho documentado nesta " +
                "versão é ADB sem fio; o acesso USB direto pela VM Linux ainda depende da " +
                "disponibilidade do recurso no Googlebook.",
                13, secondaryText, false);
        note.setLineSpacing(dp(3), 1f);
        add(notesCard, note, 0, 14);

        TextView adbGuide = link("Abrir documentação oficial de ADB sem fio");
        add(notesCard, adbGuide, 0, 10);
        adbGuide.setOnClickListener(v -> openExternal(
                "https://developer.android.com/tools/adb#connect-to-a-device-over-wi-fi"));

        TextView googlebookGuide = link("Ajuda oficial do Terminal Linux do Googlebook");
        add(notesCard, googlebookGuide, 0, 0);
        googlebookGuide.setOnClickListener(v -> openExternal(
                "https://support.google.com/googlebook/answer/18119222"));

        TextView footer = text("ARTEMIS · Googlebook Edition · 1.0.0", 11, secondaryText, false);
        footer.setGravity(Gravity.CENTER);
        add(content, footer, 0, 18);

        setContentView(scroll);
    }

    private void addStep(LinearLayout card, String number, String heading, String body) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.TOP);
        row.setPadding(0, dp(8), 0, dp(8));

        TextView marker = text(number, 14, background, true);
        marker.setGravity(Gravity.CENTER);
        marker.setBackground(roundRect(accent, 28, 0, 0));
        row.addView(marker, new LinearLayout.LayoutParams(dp(30), dp(30)));

        LinearLayout copy = new LinearLayout(this);
        copy.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams copyParams = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        copyParams.leftMargin = dp(12);
        row.addView(copy, copyParams);
        add(copy, text(heading, 15, primaryText, true), 0, 3);
        TextView detail = text(body, 13, secondaryText, false);
        detail.setLineSpacing(dp(2), 1f);
        add(copy, detail, 0, 0);
        card.addView(row, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
    }

    private LinearLayout card(LinearLayout parent) {
        LinearLayout item = new LinearLayout(this);
        item.setOrientation(LinearLayout.VERTICAL);
        item.setPadding(dp(17), dp(17), dp(17), dp(17));
        item.setBackground(roundRect(panel, 18, 0, 0));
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
        view.setTypeface(Typeface.create("sans-serif", bold ? Typeface.BOLD : Typeface.NORMAL));
        return view;
    }

    private TextView button(String value, int fill, int foreground) {
        TextView view = text(value, 13, foreground, true);
        view.setGravity(Gravity.CENTER);
        view.setPadding(dp(15), dp(15), dp(15), dp(15));
        view.setBackground(roundRect(fill, 12, 0, 0));
        view.setClickable(true);
        view.setFocusable(true);
        return view;
    }

    private TextView link(String value) {
        TextView view = text(value, 13, accent, true);
        view.setPadding(0, dp(7), 0, dp(7));
        view.setClickable(true);
        view.setFocusable(true);
        return view;
    }

    private void add(LinearLayout parent, View child, int top, int bottom) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.topMargin = dp(top);
        params.bottomMargin = dp(bottom);
        parent.addView(child, params);
    }

    private GradientDrawable roundRect(int fill, int radiusDp, int strokeWidth, int strokeColor) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(fill);
        drawable.setCornerRadius(dp(radiusDp));
        if (strokeWidth > 0) {
            drawable.setStroke(dp(strokeWidth), strokeColor);
        }
        return drawable;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private void openConsole() {
        String raw = serverInput.getText().toString().trim();
        if (raw.isEmpty()) {
            raw = DEFAULT_SERVER;
        }
        if (!raw.contains("://")) {
            raw = "http://" + raw;
        }

        Uri uri = Uri.parse(raw);
        String scheme = uri.getScheme();
        if (uri.getHost() == null || scheme == null ||
                !(scheme.equalsIgnoreCase("http") || scheme.equalsIgnoreCase("https"))) {
            Toast.makeText(this, "Informe um endereço HTTP ou HTTPS válido.", Toast.LENGTH_LONG).show();
            return;
        }

        String address = uri.toString();
        if (address.endsWith("/")) {
            address = address.substring(0, address.length() - 1);
        }
        preferences.edit().putString(SERVER_KEY, address).apply();

        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(address));
            intent.addCategory(Intent.CATEGORY_BROWSABLE);
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this,
                    "Não foi possível abrir o navegador deste Googlebook.",
                    Toast.LENGTH_LONG).show();
        }
    }

    private void copyText(String value, String message) {
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (clipboard != null) {
            clipboard.setPrimaryClip(ClipData.newPlainText("ARTEMIS", value));
            Toast.makeText(this, message, Toast.LENGTH_LONG).show();
        }
    }

    private void openExternal(String url) {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (Exception e) {
            Toast.makeText(this, "Não foi possível abrir o navegador.", Toast.LENGTH_LONG).show();
        }
    }
}
