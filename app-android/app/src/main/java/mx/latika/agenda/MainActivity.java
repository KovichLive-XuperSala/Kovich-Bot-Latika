package mx.latika.agenda;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.webkit.CookieManager;
import android.webkit.JavascriptInterface;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * Agenda Latika: abre la agenda que corre en el celular servidor (Termux).
 * La primera vez pide la dirección (por ejemplo http://100.64.1.2:8080) y la recuerda.
 */
public class MainActivity extends Activity {

    private static final String PREFS = "latika";
    private static final String KEY_URL = "url";

    private WebView web;
    private LinearLayout panel;
    private TextView mensaje;
    private EditText campo;
    private Button reintentar;
    private String base = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(esNoche() ? Color.parseColor("#141a19") : Color.parseColor("#f6f5f2"));

        web = new WebView(this);
        root.addView(web, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        configurarWeb();

        panel = construirPanel();
        root.addView(panel, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

        setContentView(root);

        String guardada = prefs().getString(KEY_URL, "");
        if (guardada.isEmpty()) {
            mostrarPanel("Escribe la dirección de tu agenda (la muestra el celular servidor).", false);
        } else {
            cargar(guardada);
        }
    }

    // ---------------------------------------------------------------- WebView

    private void configurarWeb() {
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(true);
        CookieManager.getInstance().setAcceptCookie(true);

        web.addJavascriptInterface(new Puente(), "LatikaApp");
        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                Uri u = request.getUrl();
                if (!base.isEmpty() && u.toString().startsWith(base)) {
                    return false; // páginas de la propia agenda
                }
                try { // WhatsApp, mapas, teléfono, etc.: se abren fuera de la app
                    startActivity(new Intent(Intent.ACTION_VIEW, u));
                } catch (Exception ignorada) { }
                return true;
            }

            @Override
            public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                if (request.isForMainFrame()) {
                    mostrarPanel("No pude conectar con la agenda.\n\n"
                            + "Revisa que el celular servidor esté encendido, con la agenda abierta, "
                            + "y que este celular tenga Tailscale activo (o esté en la misma Wi-Fi).", true);
                }
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                CookieManager.getInstance().flush(); // conserva la sesión (contraseña) al cerrar la app
            }
        });
    }

    /** Puente para que la pantalla de Ajustes de la agenda pueda cambiar la dirección. */
    private class Puente {
        @JavascriptInterface
        public void cambiarDireccion() {
            runOnUiThread(() -> mostrarPanel("Cambia la dirección del servidor:", false));
        }
    }

    private void cargar(String direccion) {
        String url = normalizar(direccion);
        if (url.isEmpty()) {
            mostrarPanel("Escribe la dirección de tu agenda.", false);
            return;
        }
        base = url;
        prefs().edit().putString(KEY_URL, url).apply();
        panel.setVisibility(View.GONE);
        web.loadUrl(url);
    }

    private String normalizar(String texto) {
        String s = texto == null ? "" : texto.trim();
        while (s.endsWith("/")) {
            s = s.substring(0, s.length() - 1);
        }
        if (s.isEmpty()) {
            return s;
        }
        if (!s.toLowerCase().startsWith("http://") && !s.toLowerCase().startsWith("https://")) {
            s = "http://" + s;
        }
        if (s.toLowerCase().startsWith("http://") && Uri.parse(s).getPort() == -1) {
            s = s + ":8080"; // puerto de la agenda
        }
        return s;
    }

    // ---------------------------------------------------------------- Pantalla de dirección / error

    private LinearLayout construirPanel() {
        boolean noche = esNoche();
        int fondo = noche ? Color.parseColor("#141a19") : Color.parseColor("#f6f5f2");
        int texto = noche ? Color.parseColor("#e8eeed") : Color.parseColor("#1d2b2a");
        int acento = noche ? Color.parseColor("#3fb8a6") : Color.parseColor("#1f7a6d");

        LinearLayout p = new LinearLayout(this);
        p.setOrientation(LinearLayout.VERTICAL);
        p.setGravity(Gravity.CENTER);
        p.setPadding(dp(28), dp(28), dp(28), dp(28));
        p.setBackgroundColor(fondo);
        p.setClickable(true); // que no pasen toques a la página de abajo

        TextView titulo = new TextView(this);
        titulo.setText("Agenda Latika");
        titulo.setTextSize(26);
        titulo.setTextColor(texto);
        titulo.setGravity(Gravity.CENTER);
        p.addView(titulo);

        mensaje = new TextView(this);
        mensaje.setTextSize(15);
        mensaje.setTextColor(texto);
        mensaje.setGravity(Gravity.CENTER);
        mensaje.setPadding(0, dp(16), 0, dp(16));
        p.addView(mensaje);

        campo = new EditText(this);
        campo.setHint("http://100.64.1.2:8080");
        campo.setSingleLine(true);
        campo.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        campo.setImeOptions(EditorInfo.IME_ACTION_GO);
        campo.setTextColor(texto);
        campo.setHintTextColor(Color.GRAY);
        campo.setOnEditorActionListener((v, actionId, event) -> {
            cargar(campo.getText().toString());
            return true;
        });
        p.addView(campo, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        Button conectar = new Button(this);
        conectar.setText("Conectar");
        conectar.setBackgroundColor(acento);
        conectar.setTextColor(Color.WHITE);
        conectar.setOnClickListener(v -> cargar(campo.getText().toString()));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(16);
        p.addView(conectar, lp);

        reintentar = new Button(this);
        reintentar.setText("Reintentar");
        reintentar.setOnClickListener(v -> {
            if (!base.isEmpty()) {
                panel.setVisibility(View.GONE);
                web.loadUrl(base);
            }
        });
        LinearLayout.LayoutParams lp2 = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp2.topMargin = dp(8);
        p.addView(reintentar, lp2);

        return p;
    }

    private void mostrarPanel(String texto, boolean error) {
        mensaje.setText(texto);
        campo.setText(prefs().getString(KEY_URL, ""));
        reintentar.setVisibility(error ? View.VISIBLE : View.GONE);
        panel.setVisibility(View.VISIBLE);
    }

    // ---------------------------------------------------------------- Ciclo de vida

    @Override
    public void onBackPressed() {
        if (panel.getVisibility() == View.VISIBLE && !base.isEmpty()) {
            panel.setVisibility(View.GONE);
        } else if (web.canGoBack()) {
            web.goBack();
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        CookieManager.getInstance().flush();
        web.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        web.onResume();
    }

    // ---------------------------------------------------------------- Utilidades

    private SharedPreferences prefs() {
        return getSharedPreferences(PREFS, MODE_PRIVATE);
    }

    private boolean esNoche() {
        return (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
    }

    private int dp(int valor) {
        return Math.round(valor * getResources().getDisplayMetrics().density);
    }
}
