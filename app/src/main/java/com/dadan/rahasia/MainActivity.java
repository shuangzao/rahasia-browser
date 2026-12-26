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
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.graphics.Color;
import android.view.Gravity;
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
            + "<style>*{box-sizing:border-box}body{background:#000;color:#E8EEF2;"
            + "font-family:sans-serif;margin:0;padding:52px 20px 40px;text-align:center;"
            + "background-image:radial-gradient(circle at 20% 0%,rgba(47,191,155,.28),transparent 45%),"
            + "radial-gradient(circle at 85% 12%,rgba(124,92,255,.30),transparent 45%)}"
            + ".logo{width:82px;height:82px;margin:0 auto 16px;border-radius:26px;"
            + "background:linear-gradient(135deg,#2FBF9B,#159B7C 55%,#7C5CFF);"
            + "box-shadow:0 12px 34px rgba(47,191,155,.35);color:#04120D;"
            + "font-size:42px;line-height:82px;font-weight:bold}"
            + "h1{font-size:28px;margin:0 0 4px;letter-spacing:.2px}"
            + ".accent{background:linear-gradient(90deg,#2FBF9B,#7C5CFF);"
            + "-webkit-background-clip:text;background-clip:text;color:transparent}"
            + "p{color:#9FB0BE;font-size:14px;margin:0 0 26px}"
            + "form{max-width:460px;margin:0 auto}"
            + "input{width:100%;padding:16px 22px;border-radius:30px;"
            + "border:1px solid #2A343F;background:#10161D;color:#fff;font-size:16px;outline:none;"
            + "box-shadow:0 8px 26px rgba(0,0,0,.55)}"
            + "input:focus{border-color:#2FBF9B}"
            + ".grid{display:flex;flex-wrap:wrap;justify-content:center;gap:16px;"
            + "max-width:460px;margin:32px auto 0}"
            + ".sc{width:72px;text-decoration:none;color:#C7D2DB;font-size:12px}"
            + ".sc span{display:block;width:56px;height:56px;margin:0 auto 7px;"
            + "border-radius:19px;color:#fff;font-size:22px;line-height:56px;font-weight:bold;"
            + "box-shadow:0 8px 20px rgba(0,0,0,.5)}"
            + ".sc:active span{transform:scale(.93)}"
            + ".tips{max-width:460px;margin:34px auto 0;text-align:left;"
            + "background:#0D1218;border:1px solid #22303C;border-radius:20px;padding:16px 18px}"
            + ".tips b{color:#8FF5D8}.tips div{color:#C7D2DB;font-size:13px;margin:7px 0;line-height:1.45}"
            + "</style></head><body>"
            + "<div class='logo'>R</div>"
            + "<h1>Rahasia <span class='accent'>Browser</span></h1>"
            + "<p>Hitam, cepat, dan rahasia</p>"
            + "<form action='https://duckduckgo.com/' method='get'>"
            + "<input name='q' placeholder='Telusuri web secara rahasia' autocomplete='off'>"
            + "</form>"
            + "<div class='grid'>"
            + "<a class='sc' href='https://duckduckgo.com/'><span style='background:linear-gradient(135deg,#DE5833,#B23A1F)'>D</span>DuckDuckGo</a>"
            + "<a class='sc' href='https://id.wikipedia.org/'><span style='background:linear-gradient(135deg,#5B6B7A,#2E3B47)'>W</span>Wikipedia</a>"
            + "<a class='sc' href='https://www.youtube.com/'><span style='background:linear-gradient(135deg,#FF3B30,#B31217)'>Y</span>YouTube</a>"
            + "<a class='sc' href='https://github.com/'><span style='background:linear-gradient(135deg,#7C5CFF,#4B2FBF)'>G</span>GitHub</a>"
            + "<a class='sc' href='https://protonvpn.com/'><span style='background:linear-gradient(135deg,#6D4AFF,#3B1FD1)'>P</span>Proton VPN</a>"
            + "<a class='sc' href='https://windscribe.com/'><span style='background:linear-gradient(135deg,#2FBF9B,#117A63)'>W</span>Windscribe</a>"
            + "<a class='sc' href='https://www.google.com/'><span style='background:linear-gradient(135deg,#4285F4,#1A56C4)'>G</span>Google</a>"
            + "<a class='sc' href='https://id.quora.com/'><span style='background:linear-gradient(135deg,#B92B27,#7A1714)'>Q</span>Quora</a>"
            + "</div>"
            + "<div class='tips'><b>Privasi kamu</b>"
            + "<div>Riwayat tidak disimpan, cookie pihak ketiga ditolak, pelacak dikenal diblokir.</div>"
            + "<div>Ketuk ikon perisai untuk VPN WireGuard dan Mode Tor.</div></div>"
            + "</body></html>";

    private FrameLayout tabContainer;
    private EditText addressBar;
    private ProgressBar progress;
    private ImageView btnShield;
    private ImageView lockIcon;
    private ImageView btnBack;
    private ImageView btnForward;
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
        btnTabs = findViewById(R.id.btnTabs);
        btnShield = findViewById(R.id.btnShield);
        lockIcon = findViewById(R.id.lockIcon);
        btnBack = findViewById(R.id.btnBack);
        btnForward = findViewById(R.id.btnForward);

        CookieManager.getInstance().setAcceptCookie(true);
        TrackerBlocker.setEnabled(getSharedPreferences("rahasia", MODE_PRIVATE)
                .getBoolean("adblock", true));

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
        lockIcon.setOnClickListener(v -> showSiteInfo());
        View.OnClickListener openVpn = v ->
                startActivity(new Intent(this, VpnActivity.class));
        btnShield.setOnClickListener(openVpn);
        findViewById(R.id.btnVpnBar).setOnClickListener(openVpn);
        btnBack.setOnClickListener(v -> { WebView w = current(); if (w != null && w.canGoBack()) w.goBack(); });
        btnForward.setOnClickListener(v -> { WebView w = current(); if (w != null && w.canGoForward()) w.goForward(); });
        findViewById(R.id.btnHome).setOnClickListener(v -> { WebView w = current(); if (w != null) loadHome(w); });
        findViewById(R.id.btnReload).setOnClickListener(v -> { WebView w = current(); if (w != null) w.reload(); });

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

    /** Card tab switcher: tap card to open, x to close, big new-tab button. */
    private void showTabSwitcher() {
        ScrollView scroll = new ScrollView(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(18), dp(14), dp(18), dp(18));
        root.setBackgroundColor(0xFF000000);
        scroll.addView(root);

        AlertDialog dialog = new AlertDialog.Builder(this).setView(scroll).create();

        TextView title = new TextView(this);
        title.setText("Tab (" + tabs.size() + ")");
        title.setTextColor(Color.WHITE);
        title.setTextSize(20);
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        root.addView(title);

        for (int i = 0; i < tabs.size(); i++) {
            final int index = i;
            WebView w = tabs.get(i);
            String t = w.getTitle();
            String url = w.getUrl();
            if (t == null || t.isEmpty() || url == null || url.startsWith("data:")) {
                t = "Tab baru";
                url = "Beranda Rahasia Browser";
            }
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.HORIZONTAL);
            card.setGravity(Gravity.CENTER_VERTICAL);
            card.setPadding(dp(16), dp(14), dp(8), dp(14));
            card.setBackgroundResource(R.drawable.card_bg);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.topMargin = dp(12);
            card.setLayoutParams(lp);

            TextView dot = new TextView(this);
            dot.setText(i == currentTab ? "\u25cf" : "\u25cb");
            dot.setTextColor(i == currentTab ? 0xFF2FBF9B : 0xFF5B6B7A);
            dot.setTextSize(16);
            card.addView(dot);

            LinearLayout texts = new LinearLayout(this);
            texts.setOrientation(LinearLayout.VERTICAL);
            LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            tp.leftMargin = dp(12);
            texts.setLayoutParams(tp);
            TextView tt = new TextView(this);
            tt.setText(t);
            tt.setTextColor(Color.WHITE);
            tt.setTextSize(15);
            tt.setMaxLines(1);
            tt.setEllipsize(android.text.TextUtils.TruncateAt.END);
            TextView uu = new TextView(this);
            uu.setText(url);
            uu.setTextColor(0xFF9FB0BE);
            uu.setTextSize(12);
            uu.setMaxLines(1);
            uu.setEllipsize(android.text.TextUtils.TruncateAt.END);
            texts.addView(tt);
            texts.addView(uu);
            card.addView(texts);

            ImageView close = new ImageView(this);
            close.setImageResource(R.drawable.ic_close);
            close.setColorFilter(0xFF9FB0BE);
            close.setPadding(dp(10), dp(10), dp(10), dp(10));
            close.setLayoutParams(new LinearLayout.LayoutParams(dp(44), dp(44)));
            close.setOnClickListener(v -> {
                dialog.dismiss();
                closeTab(index);
            });
            card.addView(close);

            card.setOnClickListener(v -> {
                dialog.dismiss();
                switchTab(index);
            });
            root.addView(card);
        }

        android.widget.Button newTabBtn = new android.widget.Button(this);
        newTabBtn.setText("+  Tab baru");
        newTabBtn.setAllCaps(false);
        newTabBtn.setTextColor(0xFF04120D);
        newTabBtn.setTextSize(16);
        newTabBtn.setTypeface(null, android.graphics.Typeface.BOLD);
        newTabBtn.setBackgroundResource(R.drawable.btn_primary);
        LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(56));
        bp.topMargin = dp(16);
        newTabBtn.setLayoutParams(bp);
        newTabBtn.setOnClickListener(v -> {
            dialog.dismiss();
            newTab(null);
        });
        root.addView(newTabBtn);

        dialog.show();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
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
                    + "\n\nMode rahasia aktif. Ad blocker "
                    + (TrackerBlocker.isEnabled() ? "nyala" : "mati") + ", "
                    + TrackerBlocker.blockedCount()
                    + " iklan/pelacak diblokir sesi ini.";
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
        btnShield.setColorFilter(vpn || torEnabled ? 0xFF2FBF9B : 0xFF7E8B98);
        ImageView vpnBar = findViewById(R.id.btnVpnBar);
        if (vpnBar != null) vpnBar.setColorFilter(vpn ? 0xFF2FBF9B : 0xFFE8EEF2);
        btnTabs.setText(String.valueOf(Math.max(1, tabs.size())));
        WebView w = current();
        String url = w == null ? null : w.getUrl();
        if (url == null || url.startsWith("data:")) {
            lockIcon.setImageResource(R.drawable.ic_shield);
            lockIcon.setColorFilter(0xFF2FBF9B);
        } else if (url.startsWith("https://")) {
            lockIcon.setImageResource(R.drawable.ic_lock);
            lockIcon.setColorFilter(0xFF2FBF9B);
        } else {
            lockIcon.setImageResource(R.drawable.ic_lock_open);
            lockIcon.setColorFilter(0xFFFFB020);
        }
        if (btnBack != null) {
            boolean canBack = w != null && w.canGoBack();
            boolean canFwd = w != null && w.canGoForward();
            btnBack.setColorFilter(canBack ? 0xFFE8EEF2 : 0xFF46525E);
            btnForward.setColorFilter(canFwd ? 0xFFE8EEF2 : 0xFF46525E);
        }
    }

    private void showMenu(View anchor) {
        ScrollView scroll = new ScrollView(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(18), dp(16), dp(18), dp(18));
        root.setBackgroundColor(0xFF000000);
        scroll.addView(root);
        AlertDialog dialog = new AlertDialog.Builder(this).setView(scroll).create();

        boolean vpn = VpnManager.get(this).isUp();
        TextView status = new TextView(this);
        status.setText("Mode rahasia aktif"
                + (vpn ? "  \u2022  VPN aktif" : "")
                + (torEnabled ? "  \u2022  Tor aktif" : "")
                + "\nAd blocker " + (TrackerBlocker.isEnabled() ? "nyala" : "mati")
                + " \u2022 " + TrackerBlocker.blockedCount()
                + " iklan/pelacak diblokir sesi ini");
        status.setTextColor(0xFF8FF5D8);
        status.setTextSize(14);
        status.setTypeface(null, android.graphics.Typeface.BOLD);
        root.addView(status);

        // label, icon, tint, action id
        Object[][] items = {
                {"Tab baru", R.drawable.ic_plus, 0xFF2FBF9B, 1},
                {"Muat ulang", R.drawable.ic_refresh, 0xFF7C5CFF, 2},
                {"Beranda", R.drawable.ic_home, 0xFFFFB020, 3},
                {"VPN WireGuard", R.drawable.ic_shield, 0xFF2FBF9B, 4},
                {torEnabled ? "Matikan Tor" : "Mode Tor (Orbot)", R.drawable.ic_onion, 0xFFB388FF, 5},
                {"Bersihkan sekarang", R.drawable.ic_broom, 0xFF4FC3F7, 6},
                {"Info situs", R.drawable.ic_lock, 0xFF8FF5D8, 8},
                {TrackerBlocker.isEnabled() ? "Matikan ad blocker" : "Nyalakan ad blocker",
                        R.drawable.ic_shield, 0xFFFFB020, 9},
                {"Keluar & bersihkan", R.drawable.ic_exit, 0xFFFF8A75, 7},
        };
        for (int row = 0; row < items.length; row += 2) {
            LinearLayout line = new LinearLayout(this);
            line.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.topMargin = dp(12);
            line.setLayoutParams(lp);
            for (int col = 0; col < 2 && row + col < items.length; col++) {
                Object[] item = items[row + col];
                LinearLayout cell = new LinearLayout(this);
                cell.setOrientation(LinearLayout.VERTICAL);
                cell.setGravity(Gravity.CENTER);
                cell.setPadding(dp(10), dp(16), dp(10), dp(14));
                cell.setBackgroundResource(R.drawable.card_bg);
                LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(
                        0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
                if (col == 0) cp.rightMargin = dp(6); else cp.leftMargin = dp(6);
                cell.setLayoutParams(cp);
                ImageView icon = new ImageView(this);
                icon.setImageResource((Integer) item[1]);
                icon.setColorFilter((Integer) item[2]);
                icon.setLayoutParams(new LinearLayout.LayoutParams(dp(30), dp(30)));
                cell.addView(icon);
                TextView label = new TextView(this);
                label.setText((String) item[0]);
                label.setTextColor(Color.WHITE);
                label.setTextSize(13);
                label.setGravity(Gravity.CENTER);
                label.setPadding(0, dp(8), 0, 0);
                cell.addView(label);
                final int action = (Integer) item[3];
                cell.setOnClickListener(v -> {
                    dialog.dismiss();
                    onMenuAction(action);
                });
                line.addView(cell);
            }
            root.addView(line);
        }

        dialog.show();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }
    }

    private void onMenuAction(int action) {
        WebView webView = current();
        switch (action) {
            case 1: newTab(null); break;
            case 2: if (webView != null) webView.reload(); break;
            case 3: if (webView != null) loadHome(webView); break;
            case 4: startActivity(new Intent(this, VpnActivity.class)); break;
            case 5: toggleTor(); break;
            case 6:
                clearPrivateData();
                Toast.makeText(this, "Cookie, cache, dan riwayat dibersihkan",
                        Toast.LENGTH_SHORT).show();
                break;
            case 7:
                clearPrivateData();
                finishAndRemoveTask();
                break;
            case 8: showSiteInfo(); break;
            case 9: {
                boolean on = !TrackerBlocker.isEnabled();
                TrackerBlocker.setEnabled(on);
                getSharedPreferences("rahasia", MODE_PRIVATE)
                        .edit().putBoolean("adblock", on).apply();
                Toast.makeText(this, on
                        ? "Ad blocker nyala (" + TrackerBlocker.listSize() + " host dikenal)"
                        : "Ad blocker dimatikan", Toast.LENGTH_SHORT).show();
                WebView w = current();
                if (w != null) w.reload();
                break;
            }
            default: break;
        }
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
