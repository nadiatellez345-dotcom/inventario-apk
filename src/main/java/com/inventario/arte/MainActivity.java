package com.inventario.arte;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.InputType;
import android.view.Menu;
import android.view.MenuItem;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.EditText;

public class MainActivity extends Activity {
    private WebView web;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences("config", MODE_PRIVATE);
        web = new WebView(this);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        web.setWebViewClient(new WebViewClient() {
            @Override
            public void onReceivedError(WebView v, WebResourceRequest req, WebResourceError err) {
                if (req.isForMainFrame()) pedirDireccion("No se pudo conectar con la PC. Revisa que el servidor esté encendido y que estés en el mismo Wi-Fi.");
            }
        });
        setContentView(web);
        String url = prefs.getString("url", "");
        if (url.isEmpty()) pedirDireccion("Escribe la dirección que aparece en la ventana negra de tu PC.");
        else web.loadUrl(url);
    }

    private void pedirDireccion(String mensaje) {
        EditText campo = new EditText(this);
        campo.setInputType(InputType.TYPE_TEXT_VARIATION_URI);
        campo.setText(prefs.getString("url", "http://192.168.1.70:5000"));
        new AlertDialog.Builder(this)
            .setTitle("Dirección del servidor")
            .setMessage(mensaje)
            .setView(campo)
            .setCancelable(false)
            .setPositiveButton("Conectar", (d, w) -> {
                String url = campo.getText().toString().trim();
                if (!url.startsWith("http")) url = "http://" + url;
                prefs.edit().putString("url", url).apply();
                web.loadUrl(url);
            })
            .show();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        menu.add(0, 1, 0, "Recargar");
        menu.add(0, 2, 0, "Cambiar dirección");
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == 1) web.reload();
        if (item.getItemId() == 2) pedirDireccion("Escribe la dirección que aparece en la ventana negra de tu PC.");
        return true;
    }

    @Override
    public void onBackPressed() {
        if (web.canGoBack()) web.goBack(); else super.onBackPressed();
    }
}
