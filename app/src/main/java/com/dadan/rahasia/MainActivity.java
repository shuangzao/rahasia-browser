package com.dadan.rahasia;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.webkit.CookieManager;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebStorage;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.EditText;
import android.widget.PopupMenu;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.webkit.ProxyConfig;
import androidx.webkit.ProxyController;
import androidx.webkit.WebViewFeature;

import java.io.ByteArrayInputStream;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Private browser: incognito always on, no saved history, cookies/cache wiped
 * on exit and on demand, built-in tracker blocking, optional Tor via Orbot.
 */
public class MainActivity extends AppCompatActivity {
    private static final String HOME_HTML =
            "<!DOCTYPE html><html lang='id'><head><meta charset='utf-8'>"
            + "<meta name='viewport' content='width=device-width,initial-scale=1'>"
            + "<style>body{background:#101418;color:#E8EEF2;font-family:sans-serif;"
            + "margin:0;padding:48px 24px;text-align:center}"
            + "h1{font-size:28px;margin:0 0 8px}.accent{color:#2FBF9B}"
            + "p{color:#9FB0BE;line-height:1.5;font-size:15px}"
            + ".card{background:#171E25;border:1px solid #26313C;border-radius:16px;"
            + "padding:16px;margin:14px auto;max-width:420px;text-align:left;font-size:14px}"
            + ".card b{color:#fff}</style></head><body>"
            + "<h1>Rahasia <span class='accent'>Browser</span></h1>"
            + "<p>Mode rahasia selalu aktif. Riwayat tidak disimpan, "
            + "cookie dan cache dibersihkan saat aplikasi ditutup.</p>"
            + "<div class='card'><b>VPN WireGuard</b><br>Ketuk tombol VPN di bawah, "
            + "impor file .conf gratis dari Proton VPN atau Windscribe, lalu nyalakan.</div>"
            + "<div class='card'><b>Mode Tor</b><br>Pasang Orbot, nyalakan Tor di Orbot, "
            + "lalu aktifkan Mode Tor dari menu ⋮ di aplikasi ini.</div>"
            + "<div class='card'><b>Pemblokir pelacak</b><br>Aktif otomatis untuk "
            + "domain pelacak dan iklan yang dikenal.</div>"
            + "</body></html>";

    private WebView webView;
    private EditText addressBar;
    private ProgressBar progress;
    private TextView statusChip;
    private boolean torEnabled = false;
    private final ExecutorService io = Executors.newSingleThreadExecutor();

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        webView = findViewById(R.id.webView);
        addressBar = findViewById(R.id.addressBar);
        progress = findViewById(R.id.progress);
        statusChip = findViewById(R.id.statusChip);

        WebSettings s = webView.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(false);
        s.setCacheMode(WebSettings.LOAD_NO_CACHE);
        s.setSaveFormData(false);
        s.setSavePassword(false);
        s.setSupportZoom(true);
        s.setBuiltInZoomControls(true);
        s.setDisplayZoomControls(false);
        s.setLoadWithOverviewMode(true);
        s.setUseWideViewPort(true);
        s.setMediaPlaybackRequiresUserGesture(true);
        s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        s.setSafeBrowsingEnabled(true);

        CookieManager.getInstance().setAcceptCookie(true);
        CookieManager.getInstance().setAcceptThirdPartyCookies(webView, false);

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
                Uri url = request.getUrl();
                if (url != null && TrackerBlocker.isBlocked(url.getHost())) {
                    return new WebResourceResponse("text/plain", "utf-8",
                            new ByteArrayInputStream(new byte[0]));
                }
                return null;
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                String scheme = request.getUrl() == null ? "" : request.getUrl().getScheme();
                if ("http".equals(scheme) || "https".equals(scheme)) return false;
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW, request.getUrl()));
                } catch (Exception e) {
                    Toast.makeText(MainActivity.this,
                            "Tidak ada aplikasi untuk membuka tautan itu", Toast.LENGTH_SHORT).show();
                }
                return true;
            }

            @Override
            public void onPageStarted(WebView view, String url, Bitmap favicon) {
                if (url != null && !url.startsWith("data:")) addressBar.setText(url);
                updateChip();
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                if (url != null && !url.startsWith("data:")) addressBar.setText(url);
                progress.setVisibility(View.GONE);
                updateChip();
            }
        });
        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView view, int newProgress) {
                progress.setProgress(newProgress);
                progress.setVisibility(newProgress >= 100 ? View.GONE : View.VISIBLE);
            }
        });

        addressBar.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_GO
                    || (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER)) {
                loadInput(addressBar.getText().toString());
                return true;
            }
            return false;
        });

        findViewById(R.id.btnBack).setOnClickListener(v -> {
            if (webView.canGoBack()) webView.goBack();
        });
        findViewById(R.id.btnForward).setOnClickListener(v -> {
            if (webView.canGoForward()) webView.goForward();
        });
        findViewById(R.id.btnReload).setOnClickListener(v -> webView.reload());
        findViewById(R.id.btnHome).setOnClickListener(v -> loadHome());
        findViewById(R.id.btnVpn).setOnClickListener(v ->
                startActivity(new Intent(this, VpnActivity.class)));
        findViewById(R.id.btnMenu).setOnClickListener(this::showMenu);

        Intent intent = getIntent();
        if (intent != null && Intent.ACTION_VIEW.equals(intent.getAction())
                && intent.getData() != null) {
            webView.loadUrl(intent.getData().toString());
        } else {
            loadHome();
        }
        updateChip();
    }

    private void loadHome() {
        webView.loadDataWithBaseURL(null, HOME_HTML, "text/html", "utf-8", null);
        addressBar.setText("");
    }

    private void loadInput(String raw) {
        String input = raw == null ? "" : raw.trim();
        if (input.isEmpty()) return;
        String url;
        if (input.startsWith("http://") || input.startsWith("https://")) {
            url = input;
        } else if (!input.contains(" ") && input.contains(".")
                && !input.endsWith(".")) {
            url = "https://" + input;
        } else {
            try {
                url = "https://duckduckgo.com/?q="
                        + URLEncoder.encode(input, StandardCharsets.UTF_8.name());
            } catch (Exception e) {
                url = "https://duckduckgo.com/";
            }
        }
        webView.loadUrl(url);
        addressBar.clearFocus();
    }

    private void updateChip() {
        boolean vpn = VpnManager.get(this).isUp();
        String text = "Mode rahasia"
                + (vpn ? " • VPN aktif" : "")
                + (torEnabled ? " • Tor aktif" : "");
        statusChip.setText(text);
    }

    private void showMenu(View anchor) {
        PopupMenu menu = new PopupMenu(this, anchor);
        menu.getMenu().add(0, 1, 0, "VPN WireGuard");
        menu.getMenu().add(0, 2, 1, torEnabled ? "Matikan Mode Tor" : "Nyalakan Mode Tor (Orbot)");
        menu.getMenu().add(0, 3, 2, "Bersihkan sekarang");
        menu.getMenu().add(0, 4, 3, "Keluar & bersihkan");
        menu.setOnMenuItemClickListener(item -> {
            switch (item.getItemId()) {
                case 1:
                    startActivity(new Intent(this, VpnActivity.class));
                    return true;
                case 2:
                    toggleTor();
                    return true;
                case 3:
                    clearPrivateData();
                    Toast.makeText(this, "Cookie, cache, dan riwayat dibersihkan",
                            Toast.LENGTH_SHORT).show();
                    return true;
                case 4:
                    clearPrivateData();
                    finishAndRemoveTask();
                    return true;
                default:
                    return false;
            }
        });
        menu.show();
    }

    private void toggleTor() {
        if (torEnabled) {
            if (WebViewFeature.isFeatureSupported(WebViewFeature.PROXY_OVERRIDE)) {
                ProxyController.getInstance().clearProxyOverride(
                        Runnable::run, () -> runOnUiThread(() -> {
                            torEnabled = false;
                            updateChip();
                            webView.reload();
                            Toast.makeText(this, "Mode Tor dimatikan", Toast.LENGTH_SHORT).show();
                        }));
            } else {
                torEnabled = false;
                updateChip();
            }
            return;
        }
        boolean orbotInstalled;
        try {
            getPackageManager().getPackageInfo("org.torproject.android", 0);
            orbotInstalled = true;
        } catch (PackageManager.NameNotFoundException e) {
            orbotInstalled = false;
        }
        if (!orbotInstalled) {
            Toast.makeText(this,
                    "Orbot belum terpasang. Pasang Orbot dari Play Store/F-Droid, "
                            + "nyalakan Tor di sana, lalu coba lagi.",
                    Toast.LENGTH_LONG).show();
            return;
        }
        if (!WebViewFeature.isFeatureSupported(WebViewFeature.PROXY_OVERRIDE)) {
            Toast.makeText(this, "WebView di HP ini tidak mendukung proksi Tor",
                    Toast.LENGTH_LONG).show();
            return;
        }
        Toast.makeText(this, "Memeriksa koneksi Tor Orbot…", Toast.LENGTH_SHORT).show();
        io.execute(() -> {
            boolean reachable = false;
            try (Socket socket = new Socket()) {
                socket.connect(new InetSocketAddress("127.0.0.1", 9050), 2500);
                reachable = true;
            } catch (Exception ignored) {
            }
            if (!reachable) {
                runOnUiThread(() -> Toast.makeText(this,
                        "Orbot terpasang tapi Tor belum jalan (port 9050 tidak menjawab). "
                                + "Buka Orbot dan ketuk Mulai dulu.",
                        Toast.LENGTH_LONG).show());
                return;
            }
            ProxyConfig config = new ProxyConfig.Builder()
                    .addProxyRule("socks5://127.0.0.1:9050")
                    .addDirect()
                    .build();
            ProxyController.getInstance().setProxyOverride(config, Runnable::run,
                    () -> runOnUiThread(() -> {
                        torEnabled = true;
                        updateChip();
                        webView.reload();
                        Toast.makeText(this, "Mode Tor aktif lewat Orbot",
                                Toast.LENGTH_SHORT).show();
                    }));
        });
    }

    private void clearPrivateData() {
        if (webView != null) {
            webView.clearCache(true);
            webView.clearHistory();
            webView.clearFormData();
            webView.clearSslPreferences();
        }
        CookieManager cm = CookieManager.getInstance();
        cm.removeAllCookies(null);
        cm.flush();
        WebStorage.getInstance().deleteAllData();
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateChip();
    }

    @Override
    public void onBackPressed() {
        if (webView != null && webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onDestroy() {
        clearPrivateData();
        if (webView != null) webView.destroy();
        io.shutdownNow();
        super.onDestroy();
    }
}
