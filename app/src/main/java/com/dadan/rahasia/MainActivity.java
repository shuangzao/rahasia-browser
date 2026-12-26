package com.dadan.rahasia;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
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
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.FrameLayout;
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
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Private browser with a Chrome-style layout pattern (rounded address pill,
 * tab count button, card tab switcher, three-dot menu, shortcut home page)
 * using this app's own name and icons. Incognito always on: no saved history,
 * cookies/cache wiped on exit and on demand, built-in tracker blocking,
 * optional Tor via Orbot.
 */
public class MainActivity extends AppCompatActivity {
    private static final String HOME_HTML =
            "<!DOCTYPE html><html lang='id'><head><meta charset='utf-8'>"
            + "<meta name='viewport' content='width=device-width,initial-scale=1'>"
            + "<style>body{background:#101418;color:#E8EEF2;font-family:sans-serif;"
            + "margin:0;padding:56px 20px;text-align:center}"
            + ".logo{width:76px;height:76px;margin:0 auto 14px;border-radius:22px;"
            + "background:#17302A;border:2px solid #2FBF9B;color:#2FBF9B;"
            + "font-size:40px;line-height:76px;font-weight:bold}"
            + "h1{font-size:26px;margin:0 0 4px}.accent{color:#2FBF9B}"
            + "p{color:#9FB0BE;font-size:14px;margin:0 0 26px}"
            + "form{max-width:460px;margin:0 auto}"
            + "input{width:100%;box-sizing:border-box;padding:15px 20px;border-radius:28px;"
            + "border:1px solid #2A343F;background:#1C232B;color:#fff;font-size:16px;outline:none}"
            + ".grid{display:flex;flex-wrap:wrap;justify-content:center;gap:18px;"
            + "max-width:460px;margin:30px auto 0}"
            + ".sc{width:68px;text-decoration:none;color:#C7D2DB;font-size:12px}"
            + ".sc span{display:block;width:52px;height:52px;margin:0 auto 6px;"
            + "border-radius:50%;background:#1C232B;border:1px solid #2A343F;"
            + "color:#2FBF9B;font-size:20px;line-height:52px;font-weight:bold}"
            + "</style></head><body>"
            + "<div class='logo'>R</div>"
            + "<h1>Rahasia <span class='accent'>Browser</span></h1>"
            + "<p>Mode rahasia selalu aktif</p>"
            + "<form action='https://duckduckgo.com/' method='get'>"
            + "<input name='q' placeholder='Telusuri web secara rahasia' autocomplete='off'>"
            + "</form>"
            + "<div class='grid'>"
            + "<a class='sc' href='https://duckduckgo.com/'><span>D</span>DuckDuckGo</a>"
            + "<a class='sc' href='https://id.wikipedia.org/'><span>W</span>Wikipedia</a>"
            + "<a class='sc' href='https://www.youtube.com/'><span>Y</span>YouTube</a>"
            + "<a class='sc' href='https://github.com/'><span>G</span>GitHub</a>"
            + "<a class='sc' href='https://protonvpn.com/'><span>P</span>Proton VPN</a>"
            + "<a class='sc' href='https://windscribe.com/'><span>W</span>Windscribe</a>"
            + "</div></body></html>";

    private FrameLayout tabContainer;
    private EditText addressBar;
    private ProgressBar progress;
    private TextView statusChip;
    private TextView btnTabs;
    private final List<WebView> tabs = new ArrayList<>();
    private int currentTab = 0;
    private boolean torEnabled = false;
    private final ExecutorService io = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tabContainer = findViewById(R.id.tabContainer);
        addressBar = findViewById(R.id.addressBar);
        progress = findViewById(R.id.progress);
        statusChip = findViewById(R.id.statusChip);
        btnTabs = findViewById(R.id.btnTabs);

        CookieManager.getInstance().setAcceptCookie(true);

        addressBar.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_GO
                    || (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER)) {
                loadInput(addressBar.getText().toString());
                return true;
            }
            return false;
        });

        btnTabs.setOnClickListener(v -> showTabSwitcher());
        findViewById(R.id.btnMenu).setOnClickListener(this::showMenu);
        findViewById(R.id.lockIcon).setOnClickListener(v -> showSiteInfo());

        Intent intent = getIntent();
        if (intent != null && Intent.ACTION_VIEW.equals(intent.getAction())
                && intent.getData() != null) {
            newTab(intent.getData().toString());
        } else {
            newTab(null);
        }
        updateChip();
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        if (intent != null && Intent.ACTION_VIEW.equals(intent.getAction())
                && intent.getData() != null) {
            newTab(intent.getData().toString());
        }
    }

    private WebView current() {
        return tabs.isEmpty() ? null : tabs.get(currentTab);
    }

    @SuppressLint("SetJavaScriptEnabled")
    private void newTab(String url) {
        WebView webView = new WebView(this);
        webView.setLayoutParams(new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT));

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
        CookieManager.getInstance().setAcceptThirdPartyCookies(webView, false);

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
                Uri u = request.getUrl();
                if (u != null && TrackerBlocker.isBlocked(u.getHost())) {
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
            public void onPageStarted(WebView view, String u, Bitmap favicon) {
                if (view == current() && u != null && !u.startsWith("data:")) {
                    addressBar.setText(u);
                }
                updateChip();
            }

            @Override
            public void onPageFinished(WebView view, String u) {
                if (view == current()) {
                    if (u != null && !u.startsWith("data:")) addressBar.setText(u);
                    progress.setVisibility(View.GONE);
                }
                updateChip();
            }
        });
        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView view, int newProgress) {
                if (view != current()) return;
                progress.setProgress(newProgress);
                progress.setVisibility(newProgress >= 100 ? View.GONE : View.VISIBLE);
            }
        });

        tabs.add(webView);
        tabContainer.addView(webView);
        switchTab(tabs.size() - 1);
        if (url != null) {
            webView.loadUrl(url);
        } else {
            loadHome(webView);
        }
    }

    private void switchTab(int index) {
        if (index < 0 || index >= tabs.size()) return;
        currentTab = index;
        for (int i = 0; i < tabs.size(); i++) {
            tabs.get(i).setVisibility(i == index ? View.VISIBLE : View.GONE);
        }
        btnTabs.setText(String.valueOf(tabs.size()));
        String url = current().getUrl();
        addressBar.setText(url == null || url.startsWith("data:") ? "" : url);
        updateChip();
    }

    private void closeTab(int index) {
        if (tabs.size() <= 1) {
            Toast.makeText(this, "Ini tab terakhir", Toast.LENGTH_SHORT).show();
            return;
        }
        WebView removed = tabs.remove(index);
        tabContainer.removeView(removed);
        removed.destroy();
        switchTab(Math.min(index, tabs.size() - 1));
    }

    /** Card-style tab switcher like Chrome: title + URL per card, tap to open. */
    private void showTabSwitcher() {
        List<String> labels = new ArrayList<>();
        for (int i = 0; i < tabs.size(); i++) {
            WebView w = tabs.get(i);
            String title = w.getTitle();
            String url = w.getUrl();
            if (title == null || title.isEmpty() || url == null || url.startsWith("data:")) {
                title = "Tab baru";
                url = "Beranda Rahasia Browser";
            }
            labels.add((i == currentTab ? "● " : "○ ") + title + "\n" + url);
        }
        labels.add("+  Tab baru");
        labels.add("×  Tutup tab ini");

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_list_item_1, labels);
        new AlertDialog.Builder(this)
                .setTitle("Tab (" + tabs.size() + ")")
                .setAdapter(adapter, (dialog, which) -> {
                    if (which == labels.size() - 2) {
                        newTab(null);
                    } else if (which == labels.size() - 1) {
                        closeTab(currentTab);
                    } else {
                        switchTab(which);
                    }
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    private void loadHome(WebView webView) {
        webView.loadDataWithBaseURL(null, HOME_HTML, "text/html", "utf-8", null);
        if (webView == current()) addressBar.setText("");
    }

    private void loadInput(String raw) {
        WebView webView = current();
        if (webView == null) return;
        String input = raw == null ? "" : raw.trim();
        if (input.isEmpty()) return;
        String url;
        if (input.startsWith("http://") || input.startsWith("https://")) {
            url = input;
        } else if (!input.contains(" ") && input.contains(".") && !input.endsWith(".")) {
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

    private void showSiteInfo() {
        WebView webView = current();
        String url = webView == null ? null : webView.getUrl();
        String message;
        if (url == null || url.startsWith("data:")) {
            message = "Halaman beranda Rahasia Browser.\nMode rahasia selalu aktif: "
                    + "riwayat tidak disimpan, cookie pihak ketiga ditolak.";
        } else if (url.startsWith("https://")) {
            message = "Koneksi terenkripsi (HTTPS).\n\n" + url
                    + "\n\nMode rahasia aktif, pelacak dikenal diblokir.";
        } else {
            message = "Koneksi TIDAK terenkripsi (HTTP). Hati-hati memasukkan "
                    + "kata sandi di situs ini.\n\n" + url;
        }
        new AlertDialog.Builder(this)
                .setTitle("Info situs")
                .setMessage(message)
                .setPositiveButton("Tutup", null)
                .show();
    }

    private void updateChip() {
        boolean vpn = VpnManager.get(this).isUp();
        statusChip.setText("Mode rahasia aktif"
                + (vpn ? " • VPN aktif" : "")
                + (torEnabled ? " • Tor aktif" : ""));
        btnTabs.setText(String.valueOf(Math.max(1, tabs.size())));
    }

    private void showMenu(View anchor) {
        PopupMenu menu = new PopupMenu(this, anchor);
        menu.getMenu().add(0, 1, 0, "Tab baru");
        menu.getMenu().add(0, 2, 1, "Muat ulang");
        menu.getMenu().add(0, 3, 2, "Beranda");
        menu.getMenu().add(0, 4, 3, "VPN WireGuard");
        menu.getMenu().add(0, 5, 4, torEnabled ? "Matikan Mode Tor" : "Nyalakan Mode Tor (Orbot)");
        menu.getMenu().add(0, 6, 5, "Bersihkan sekarang");
        menu.getMenu().add(0, 7, 6, "Keluar & bersihkan");
        menu.setOnMenuItemClickListener(item -> {
            WebView webView = current();
            switch (item.getItemId()) {
                case 1:
                    newTab(null);
                    return true;
                case 2:
                    if (webView != null) webView.reload();
                    return true;
                case 3:
                    if (webView != null) loadHome(webView);
                    return true;
                case 4:
                    startActivity(new Intent(this, VpnActivity.class));
                    return true;
                case 5:
                    toggleTor();
                    return true;
                case 6:
                    clearPrivateData();
                    Toast.makeText(this, "Cookie, cache, dan riwayat dibersihkan",
                            Toast.LENGTH_SHORT).show();
                    return true;
                case 7:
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
                            WebView w = current();
                            if (w != null) w.reload();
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
                        WebView w = current();
                        if (w != null) w.reload();
                        Toast.makeText(this, "Mode Tor aktif lewat Orbot",
                                Toast.LENGTH_SHORT).show();
                    }));
        });
    }

    private void clearPrivateData() {
        for (WebView w : tabs) {
            w.clearCache(true);
            w.clearHistory();
            w.clearFormData();
            w.clearSslPreferences();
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
        WebView webView = current();
        if (webView != null && webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onDestroy() {
        clearPrivateData();
        for (WebView w : tabs) w.destroy();
        tabs.clear();
        io.shutdownNow();
        super.onDestroy();
    }
}
