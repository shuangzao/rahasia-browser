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

import org.json.JSONArray;

import androidx.appcompat.app.AppCompatActivity;
import androidx.webkit.ProxyConfig;
import androidx.webkit.ProxyController;
import androidx.webkit.WebViewFeature;

import java.io.ByteArrayInputStream;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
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
            + "<style>*{box-sizing:border-box}body{background:#000;color:#F4F4F5;"
            + "font-family:sans-serif;margin:0;padding:64px 24px 40px}"
            + ".wrap{max-width:440px;margin:0 auto}"
            + ".mark{width:56px;height:56px;border:1px solid #1E5C46;background:#0B1F17;"
            + "border-radius:18px;display:flex;align-items:center;justify-content:center;margin-bottom:20px}"
            + "h1{font-size:26px;margin:0 0 6px;font-weight:700;letter-spacing:-.3px}"
            + "p{color:#A7A7B3;font-size:14px;line-height:1.5;margin:0 0 28px}"
            + "form{display:flex;align-items:center;gap:10px;background:#17171C;"
            + "border:1px solid #26262E;border-radius:999px;padding:0 18px;height:52px}"
            + "form:focus-within{border-color:#34D399}"
            + "input{flex:1;background:none;border:0;outline:0;color:#F4F4F5;font-size:15px}"
            + "input::placeholder{color:#6E6E7A}"
            + ".label{color:#6E6E7A;font-size:11px;font-weight:700;letter-spacing:1.4px;margin:32px 4px 12px}"
            + ".grid{display:grid;grid-template-columns:repeat(4,1fr);gap:8px}"
            + ".sc{text-decoration:none;color:#A7A7B3;font-size:11px;text-align:center;padding:10px 2px;border-radius:16px}"
            + ".sc:active{background:#17171C}"
            + ".sc span{display:flex;align-items:center;justify-content:center;width:48px;height:48px;"
            + "margin:0 auto 8px;border-radius:50%;background:#17171C;border:1px solid #26262E;"
            + "color:#F4F4F5;font-size:17px;font-weight:600}"
            + ".note{margin-top:32px;background:#101013;border:1px solid #26262E;border-radius:20px;padding:16px}"
            + ".note b{font-size:14px}.note div{color:#A7A7B3;font-size:13px;line-height:1.55;margin-top:6px}"
            + ".dot{color:#34D399}"
            + "</style></head><body><div class='wrap'>"
            + "<div class='mark'><svg width='28' height='28' viewBox='0 0 24 24' fill='none' "
            + "stroke='#34D399' stroke-width='2' stroke-linecap='round' stroke-linejoin='round'>"
            + "<path d='M20 13c0 5-3.5 7.5-7.66 8.95a1 1 0 0 1-.67-.01C7.5 20.5 4 18 4 13V6a1 1 0 0 1 1-1c2 0 4.5-1.2 6.24-2.72a1.17 1.17 0 0 1 1.52 0C14.51 3.81 17 5 19 5a1 1 0 0 1 1 1z'/>"
            + "<path d='m9 12 2 2 4-4' stroke='#F4F4F5'/></svg></div>"
            + "<h1>Rahasia Browser</h1>"
            + "<p>Mode rahasia selalu aktif. Riwayat tidak disimpan, "
            + "pelacak dikenal diblokir.</p>"
            + "<form action='https://duckduckgo.com/' method='get'>"
            + "<svg width='20' height='20' viewBox='0 0 24 24' fill='none' stroke='#6E6E7A' "
            + "stroke-width='2' stroke-linecap='round'><circle cx='11' cy='11' r='8'/>"
            + "<path d='m21 21-4.3-4.3'/></svg>"
            + "<input name='q' placeholder='Telusuri web secara rahasia' autocomplete='off'>"
            + "</form>"
            + "<div class='label'>PINTASAN</div><div class='grid'>"
            + "<a class='sc' href='https://duckduckgo.com/'><span>D</span>DuckDuckGo</a>"
            + "<a class='sc' href='https://id.wikipedia.org/'><span>W</span>Wikipedia</a>"
            + "<a class='sc' href='https://www.youtube.com/'><span>Y</span>YouTube</a>"
            + "<a class='sc' href='https://github.com/'><span>G</span>GitHub</a>"
            + "<a class='sc' href='https://protonvpn.com/'><span>P</span>Proton VPN</a>"
            + "<a class='sc' href='https://windscribe.com/'><span>W</span>Windscribe</a>"
            + "<a class='sc' href='https://www.google.com/'><span>G</span>Google</a>"
            + "<a class='sc' href='https://id.quora.com/'><span>Q</span>Quora</a>"
            + "</div>"
            + "<div class='note'><b><span class='dot'>\u25cf</span> Privasi aktif</b>"
            + "<div>Cookie pihak ketiga ditolak dan data dibersihkan saat keluar. "
            + "Ketuk ikon perisai untuk VPN WireGuard dan Mode Tor.</div></div>"
            + "</div></body></html>";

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
    private ImageView btnVideoIcon;
    private TextView badgeVideo;
    /** Detected videos per tab, insertion ordered, deduplicated by URL. */
    private final Map<WebView, LinkedHashMap<String, VideoItem>> videosByTab =
            new WeakHashMap<>();
    private boolean popupProtection = true;
    private TextView popupBanner;
    private long lastPopupBannerAt = 0;
    /** Tabs created by window.open that have not loaded a real page yet. */
    private final java.util.Set<WebView> freshPopupTabs =
            java.util.Collections.newSetFromMap(new WeakHashMap<>());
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
        ((ImageView) findViewById(R.id.btnHome)).setColorFilter(0xFFF4F4F5);
        ((ImageView) findViewById(R.id.btnReload)).setColorFilter(0xFFF4F4F5);
        ((ImageView) findViewById(R.id.btnMenu)).setColorFilter(0xFFF4F4F5);
        btnVideoIcon = findViewById(R.id.btnVideoIcon);
        badgeVideo = findViewById(R.id.badgeVideo);
        btnVideoIcon.setColorFilter(0xFF6E6E7A);
        findViewById(R.id.btnVideo).setOnClickListener(v -> showVideoList());

        CookieManager.getInstance().setAcceptCookie(true);
        TrackerBlocker.setEnabled(getSharedPreferences("rahasia", MODE_PRIVATE)
                .getBoolean("adblock", true));
        popupProtection = getSharedPreferences("rahasia", MODE_PRIVATE)
                .getBoolean("popup_protection", true);
        popupBanner = findViewById(R.id.popupBanner);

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
        s.setSupportMultipleWindows(true);
        s.setJavaScriptCanOpenWindowsAutomatically(false);
        s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        s.setSafeBrowsingEnabled(true);
        CookieManager.getInstance().setAcceptThirdPartyCookies(webView, false);

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
                Uri u = request.getUrl();
                if (u != null && !request.isForMainFrame()) {
                    String type = VideoItem.classify(u.toString());
                    if (type != null && !TrackerBlocker.isAdUrl(u.getHost(), u.getPath())) {
                        addDetectedVideo(view, u.toString(), type);
                    }
                }
                if (u != null && TrackerBlocker.isBlockedUrl(u.getHost(), u.getPath(), request.isForMainFrame())) {
                    return new WebResourceResponse("text/plain", "utf-8",
                            new ByteArrayInputStream(new byte[0]));
                }
                return null;
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                String scheme = request.getUrl() == null ? "" : request.getUrl().getScheme();
                if ("http".equals(scheme) || "https".equals(scheme)) {
                    // Pop-under / auto-redirect to an ad host must not
                    // disturb the page being read.
                    if (popupProtection && request.isForMainFrame()
                            && TrackerBlocker.isAdUrl(request.getUrl().getHost(),
                            request.getUrl().getPath())) {
                        onPopupBlocked(view);
                        return true;
                    }
                    return false;
                }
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
                if (u != null && !u.startsWith("data:")) {
                    LinkedHashMap<String, VideoItem> list = videosByTab.get(view);
                    if (list != null) list.clear();
                    if (view == current()) updateVideoBadge();
                }
                if (view == current() && u != null && !u.startsWith("data:")) {
                    addressBar.setText(u);
                }
                updateChip();
            }

            @Override
            public void onPageFinished(WebView view, String u) {
                scanDomForVideos(view);
                if (popupProtection) injectPopupGuard(view);
                if (view == current()) {
                    if (u != null && !u.startsWith("data:")) addressBar.setText(u);
                    progress.animate().cancel();
                    progress.setAlpha(1f);
                    progress.setVisibility(View.GONE);
                }
                updateChip();
            }
        });
        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onCreateWindow(WebView view, boolean isDialog,
                                          boolean isUserGesture,
                                          android.os.Message resultMsg) {
                if (popupProtection && !isUserGesture) {
                    // window.open without a clear user tap: pop-up ad.
                    onPopupBlocked(view);
                    return false;
                }
                // Legit new tab from a user tap. If it turns out to be an
                // ad host, shouldOverrideUrlLoading blocks it and the
                // fresh popup tab is closed again.
                newTab(null);
                WebView popup = current();
                freshPopupTabs.add(popup);
                WebView.WebViewTransport transport =
                        (WebView.WebViewTransport) resultMsg.obj;
                transport.setWebView(popup);
                resultMsg.sendToTarget();
                return true;
            }

            @Override
            public void onProgressChanged(WebView view, int newProgress) {
                if (view != current()) return;
                if (newProgress >= 100) {
                    progress.setProgress(100);
                    progress.animate().alpha(0f).setDuration(180)
                            .withEndAction(() -> {
                                progress.animate().cancel();
                    progress.setAlpha(1f);
                    progress.setVisibility(View.GONE);
                                progress.setAlpha(1f);
                                progress.setProgress(0);
                            }).start();
                } else {
                    progress.animate().cancel();
                    progress.setAlpha(1f);
                    progress.setVisibility(View.VISIBLE);
                    int from = progress.getProgress();
                    if (newProgress > from) {
                        android.animation.ObjectAnimator.ofInt(progress, "progress", from, newProgress)
                                .setDuration(160).start();
                    } else {
                        progress.setProgress(newProgress);
                    }
                }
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
        updateVideoBadge();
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
        videosByTab.remove(removed);
        tabContainer.removeView(removed);
        removed.destroy();
        switchTab(Math.min(index, tabs.size() - 1));
    }

    /** Card tab switcher: tap card to open, x to close, new-tab row. */
    private void showTabSwitcher() {
        ScrollView scroll = new ScrollView(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(20), dp(20), dp(20));
        scroll.addView(root);
        AlertDialog dialog = new AlertDialog.Builder(this).setView(scroll).create();

        TextView title = new TextView(this);
        title.setText("Tab");
        title.setTextColor(0xFFF4F4F5);
        title.setTextSize(20);
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        root.addView(title);
        TextView sub = new TextView(this);
        sub.setText(tabs.size() + " tab terbuka \u00b7 mode rahasia");
        sub.setTextColor(0xFFA7A7B3);
        sub.setTextSize(13);
        sub.setPadding(0, dp(4), 0, dp(8));
        root.addView(sub);

        for (int i = 0; i < tabs.size(); i++) {
            final int index = i;
            WebView w = tabs.get(i);
            String t = w.getTitle();
            String url = w.getUrl();
            boolean home = url == null || url.startsWith("data:");
            if (t == null || t.isEmpty() || home) {
                t = "Tab baru";
                url = "Beranda Rahasia Browser";
            }
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.HORIZONTAL);
            card.setGravity(Gravity.CENTER_VERTICAL);
            card.setPadding(dp(14), dp(12), dp(6), dp(12));
            card.setBackgroundResource(i == currentTab
                    ? R.drawable.icon_tile_accent : R.drawable.row_bg);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.topMargin = dp(8);
            card.setLayoutParams(lp);

            ImageView fav = new ImageView(this);
            fav.setLayoutParams(new LinearLayout.LayoutParams(dp(36), dp(36)));
            fav.setBackgroundResource(R.drawable.icon_tile);
            fav.setPadding(dp(8), dp(8), dp(8), dp(8));
            Bitmap icon = w.getFavicon();
            if (icon != null && !home) {
                fav.setImageBitmap(icon);
                fav.setPadding(dp(6), dp(6), dp(6), dp(6));
            } else {
                fav.setImageResource(R.drawable.ic_globe);
                fav.setColorFilter(i == currentTab ? 0xFF34D399 : 0xFFA7A7B3);
            }
            card.addView(fav);

            LinearLayout texts = new LinearLayout(this);
            texts.setOrientation(LinearLayout.VERTICAL);
            LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            tp.leftMargin = dp(12);
            texts.setLayoutParams(tp);
            TextView tt = new TextView(this);
            tt.setText(t);
            tt.setTextColor(0xFFF4F4F5);
            tt.setTextSize(15);
            tt.setTypeface(null, android.graphics.Typeface.BOLD);
            tt.setMaxLines(1);
            tt.setEllipsize(android.text.TextUtils.TruncateAt.END);
            TextView uu = new TextView(this);
            uu.setText(url);
            uu.setTextColor(0xFFA7A7B3);
            uu.setTextSize(12);
            uu.setMaxLines(1);
            uu.setEllipsize(android.text.TextUtils.TruncateAt.END);
            uu.setPadding(0, dp(2), 0, 0);
            texts.addView(tt);
            texts.addView(uu);
            card.addView(texts);

            ImageView close = new ImageView(this);
            close.setImageResource(R.drawable.ic_x);
            close.setColorFilter(0xFFA7A7B3);
            close.setPadding(dp(12), dp(12), dp(12), dp(12));
            close.setLayoutParams(new LinearLayout.LayoutParams(dp(44), dp(44)));
            close.setContentDescription("Tutup tab");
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

        LinearLayout newRow = menuRow(R.drawable.ic_plus, "Tab baru", 0xFF34D399, null);
        LinearLayout.LayoutParams np = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(56));
        np.topMargin = dp(16);
        newRow.setLayoutParams(np);
        newRow.setBackgroundResource(R.drawable.row_ripple);
        newRow.setOnClickListener(v -> {
            dialog.dismiss();
            newTab(null);
        });
        root.addView(newRow);

        dialog.show();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(R.drawable.dialog_bg);
        }
    }

    /** One clean list row: Lucide icon, label, optional trailing status text. */
    private LinearLayout menuRow(int iconRes, String label, int iconTint, String trailing) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(14), 0, dp(14), 0);
        ImageView icon = new ImageView(this);
        icon.setImageResource(iconRes);
        icon.setColorFilter(iconTint);
        icon.setLayoutParams(new LinearLayout.LayoutParams(dp(22), dp(22)));
        row.addView(icon);
        TextView text = new TextView(this);
        text.setText(label);
        text.setTextColor(0xFFF4F4F5);
        text.setTextSize(15);
        LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        tp.leftMargin = dp(14);
        text.setLayoutParams(tp);
        row.addView(text);
        if (trailing != null) {
            TextView tr = new TextView(this);
            tr.setText(trailing);
            tr.setTextColor(0xFFA7A7B3);
            tr.setTextSize(13);
            row.addView(tr);
        }
        return row;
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
                    + " iklan/pelacak dan " + TrackerBlocker.popupBlockedCount()
                    + " pop-up/redirect diblokir sesi ini.";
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
        btnShield.setColorFilter(vpn || torEnabled ? 0xFF34D399 : 0xFFA7A7B3);
        ImageView vpnBar = findViewById(R.id.btnVpnBar);
        if (vpnBar != null) vpnBar.setColorFilter(vpn ? 0xFF34D399 : 0xFFF4F4F5);
        btnTabs.setText(String.valueOf(Math.max(1, tabs.size())));
        WebView w = current();
        String url = w == null ? null : w.getUrl();
        if (url == null || url.startsWith("data:")) {
            lockIcon.setImageResource(R.drawable.ic_shield_check);
            lockIcon.setColorFilter(0xFF34D399);
        } else if (url.startsWith("https://")) {
            lockIcon.setImageResource(R.drawable.ic_lock);
            lockIcon.setColorFilter(0xFF34D399);
        } else {
            lockIcon.setImageResource(R.drawable.ic_lock_open);
            lockIcon.setColorFilter(0xFFFBBF24);
        }
        if (btnBack != null) {
            boolean canBack = w != null && w.canGoBack();
            boolean canFwd = w != null && w.canGoForward();
            btnBack.setColorFilter(canBack ? 0xFFF4F4F5 : 0xFF3F3F4A);
            btnForward.setColorFilter(canFwd ? 0xFFF4F4F5 : 0xFF3F3F4A);
        }
    }

    private void showMenu(View anchor) {
        ScrollView scroll = new ScrollView(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(12), dp(16), dp(12), dp(12));
        scroll.addView(root);
        AlertDialog dialog = new AlertDialog.Builder(this).setView(scroll).create();

        boolean vpn = VpnManager.get(this).isUp();
        TextView status = new TextView(this);
        status.setText("Mode rahasia aktif"
                + (vpn ? " \u00b7 VPN aktif" : "")
                + (torEnabled ? " \u00b7 Tor aktif" : ""));
        status.setTextColor(0xFF34D399);
        status.setTextSize(13);
        status.setTypeface(null, android.graphics.Typeface.BOLD);
        status.setPadding(dp(14), 0, dp(14), dp(2));
        root.addView(status);
        TextView sub = new TextView(this);
        sub.setText("Ad blocker " + (TrackerBlocker.isEnabled() ? "nyala" : "mati")
                + " \u00b7 " + TrackerBlocker.blockedCount() + " diblokir"
                + " \u00b7 pop-up " + TrackerBlocker.popupBlockedCount() + " diblokir");
        sub.setTextColor(0xFFA7A7B3);
        sub.setTextSize(13);
        sub.setPadding(dp(14), 0, dp(14), dp(12));
        root.addView(sub);

        // label, Lucide icon, tint, trailing, action id
        Object[][] items = {
                {"Tab baru", R.drawable.ic_plus, 0xFFF4F4F5, null, 1},
                {"Muat ulang", R.drawable.ic_rotate_cw, 0xFFF4F4F5, null, 2},
                {"Beranda", R.drawable.ic_house, 0xFFF4F4F5, null, 3},
                {"VPN WireGuard", R.drawable.ic_shield, vpn ? 0xFF34D399 : 0xFFF4F4F5,
                        vpn ? "Aktif" : "Mati", 4},
                {torEnabled ? "Matikan Tor" : "Mode Tor (Orbot)", R.drawable.ic_orbit,
                        torEnabled ? 0xFFA78BFA : 0xFFF4F4F5, torEnabled ? "Aktif" : null, 5},
                {"Ad blocker", R.drawable.ic_ban, 0xFFF4F4F5,
                        TrackerBlocker.isEnabled() ? "Nyala" : "Mati", 9},
                {"Video di halaman ini", R.drawable.ic_clapperboard,
                        currentVideos().isEmpty() ? 0xFFF4F4F5 : 0xFF34D399,
                        currentVideos().isEmpty() ? null
                                : String.valueOf(currentVideos().size()), 10},
                {"Perlindungan pop-up", R.drawable.ic_shield_alert,
                        popupProtection ? 0xFF34D399 : 0xFFF4F4F5,
                        popupProtection ? "Nyala" : "Mati", 12},
                {"Unduhan & file", R.drawable.ic_folder_open, 0xFFF4F4F5, null, 11},
                {"Info situs", R.drawable.ic_info, 0xFFF4F4F5, null, 8},
                {"Bersihkan sekarang", R.drawable.ic_eraser, 0xFFF4F4F5, null, 6},
                {"Keluar & bersihkan", R.drawable.ic_log_out, 0xFFF87171, null, 7},
        };
        for (Object[] item : items) {
            LinearLayout row = menuRow((Integer) item[1], (String) item[0],
                    (Integer) item[2], (String) item[3]);
            if ((Integer) item[2] == 0xFFF87171) {
                ((TextView) row.getChildAt(1)).setTextColor(0xFFF87171);
            }
            row.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, dp(52)));
            row.setBackgroundResource(R.drawable.row_ripple);
            final int action = (Integer) item[4];
            row.setOnClickListener(v -> {
                dialog.dismiss();
                onMenuAction(action);
            });
            root.addView(row);
        }

        dialog.show();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(R.drawable.dialog_bg);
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
            case 10: showVideoList(); break;
            case 11: startActivity(new Intent(this, DownloadsActivity.class)); break;
            case 12: {
                popupProtection = !popupProtection;
                getSharedPreferences("rahasia", MODE_PRIVATE).edit()
                        .putBoolean("popup_protection", popupProtection).apply();
                Toast.makeText(this, popupProtection
                        ? "Perlindungan pop-up nyala: pop-up dan redirect iklan diblokir"
                        : "Perlindungan pop-up dimatikan",
                        Toast.LENGTH_SHORT).show();
                break;
            }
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

    // ---- Video extraction -------------------------------------------------
    // Detects plain video files/streams the site sends to the browser
    // (request sniffing + DOM scan), filters ad streams with the ad
    // blocker lists, and plays the user's pick in the built-in player
    // without site ads. DRM/paywalled video is never touched.

    private List<VideoItem> currentVideos() {
        WebView w = current();
        if (w == null) return new ArrayList<>();
        LinkedHashMap<String, VideoItem> list = videosByTab.get(w);
        return list == null ? new ArrayList<>() : new ArrayList<>(list.values());
    }

    private void addDetectedVideo(WebView view, String url, String type) {
        synchronized (videosByTab) {
            LinkedHashMap<String, VideoItem> list = videosByTab.get(view);
            if (list == null) {
                list = new LinkedHashMap<>();
                videosByTab.put(view, list);
            }
            if (list.containsKey(url) || list.size() >= 50) return;
            VideoItem item = new VideoItem(url, type);
            item.pageUrl = view.getUrl();
            item.pageTitle = view.getTitle();
            list.put(url, item);
        }
        if (view == current()) {
            runOnUiThread(this::updateVideoBadge);
        }
    }

    private void updateVideoBadge() {
        if (badgeVideo == null) return;
        int count = currentVideos().size();
        badgeVideo.setText(String.valueOf(count));
        badgeVideo.setVisibility(count > 0 ? View.VISIBLE : View.GONE);
        btnVideoIcon.setColorFilter(count > 0 ? 0xFF34D399 : 0xFF6E6E7A);
    }

    /** Scan <video>/<source> elements; safe read-only injection. */
    private void scanDomForVideos(WebView view) {
        if (view == null) return;
        String js = "(function(){var out=[];try{"
                + "var vs=document.querySelectorAll('video');"
                + "for(var i=0;i<vs.length;i++){var v=vs[i];"
                + "if(v.currentSrc)out.push(v.currentSrc);"
                + "if(v.src)out.push(v.src);"
                + "var ss=v.querySelectorAll('source');"
                + "for(var j=0;j<ss.length;j++){if(ss[j].src)out.push(ss[j].src);}}"
                + "}catch(e){}return JSON.stringify(out);})()";
        view.evaluateJavascript(js, value -> {
            if (value == null || "null".equals(value)) return;
            try {
                JSONArray array = new JSONArray(value);
                for (int i = 0; i < array.length(); i++) {
                    String url = array.optString(i, "");
                    String type = VideoItem.classify(url);
                    if (type == null) continue;
                    Uri u = Uri.parse(url);
                    if (TrackerBlocker.isAdUrl(u.getHost(), u.getPath())) continue;
                    addDetectedVideo(view, url, type);
                }
            } catch (Exception ignored) {
            }
            if (view == current()) updateVideoBadge();
        });
    }

    private void showVideoList() {
        WebView webView = current();
        if (webView != null) scanDomForVideos(webView);
        // Give the DOM scan a moment, then show whatever is known.
        new android.os.Handler(android.os.Looper.getMainLooper())
                .postDelayed(this::showVideoListNow, 350);
    }

    private void showVideoListNow() {
        List<VideoItem> videos = currentVideos();
        ScrollView scroll = new ScrollView(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(20), dp(20), dp(20));
        scroll.addView(root);
        AlertDialog dialog = new AlertDialog.Builder(this).setView(scroll).create();

        TextView title = new TextView(this);
        title.setText("Video di halaman ini");
        title.setTextColor(0xFFF4F4F5);
        title.setTextSize(20);
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        root.addView(title);
        TextView sub = new TextView(this);
        sub.setText(videos.isEmpty()
                ? "Belum ada video terdeteksi"
                : videos.size() + " video terdeteksi \u00b7 putar tanpa iklan situs");
        sub.setTextColor(0xFFA7A7B3);
        sub.setTextSize(13);
        sub.setPadding(0, dp(4), 0, dp(8));
        root.addView(sub);

        if (videos.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText("Buka halaman yang ada videonya, putar videonya sebentar "
                    + "di situsnya, lalu ketuk ikon video lagi. Video ber-DRM "
                    + "(Netflix, Disney+, dll.) dan video berbayar tidak bisa "
                    + "diekstrak.");
            empty.setTextColor(0xFFA7A7B3);
            empty.setTextSize(14);
            empty.setLineSpacing(0, 1.4f);
            empty.setPadding(0, dp(8), 0, dp(8));
            root.addView(empty);
        }

        for (VideoItem item : videos) {
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.HORIZONTAL);
            card.setGravity(Gravity.CENTER_VERTICAL);
            card.setPadding(dp(14), dp(12), dp(6), dp(12));
            card.setBackgroundResource(R.drawable.row_bg);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.topMargin = dp(8);
            card.setLayoutParams(lp);

            ImageView icon = new ImageView(this);
            icon.setLayoutParams(new LinearLayout.LayoutParams(dp(40), dp(40)));
            icon.setBackgroundResource(R.drawable.icon_tile_accent);
            icon.setPadding(dp(9), dp(9), dp(9), dp(9));
            icon.setImageResource(R.drawable.ic_play);
            icon.setColorFilter(0xFF34D399);
            card.addView(icon);

            LinearLayout texts = new LinearLayout(this);
            texts.setOrientation(LinearLayout.VERTICAL);
            LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            tp.leftMargin = dp(12);
            texts.setLayoutParams(tp);
            TextView tt = new TextView(this);
            String pageTitle = item.pageTitle;
            tt.setText(pageTitle == null || pageTitle.isEmpty()
                    ? "Video " + item.type : pageTitle);
            tt.setTextColor(0xFFF4F4F5);
            tt.setTextSize(15);
            tt.setTypeface(null, android.graphics.Typeface.BOLD);
            tt.setMaxLines(2);
            tt.setEllipsize(android.text.TextUtils.TruncateAt.END);
            TextView uu = new TextView(this);
            uu.setText(videoMetaLabel(item));
            uu.setTextColor(0xFFA7A7B3);
            uu.setTextSize(12);
            uu.setMaxLines(1);
            uu.setEllipsize(android.text.TextUtils.TruncateAt.END);
            uu.setPadding(0, dp(2), 0, 0);
            texts.addView(tt);
            texts.addView(uu);
            card.addView(texts);

            ImageView download = new ImageView(this);
            download.setImageResource(R.drawable.ic_download);
            download.setColorFilter(item.isStream() ? 0xFF3F3F4A : 0xFFA7A7B3);
            download.setPadding(dp(12), dp(12), dp(12), dp(12));
            download.setLayoutParams(new LinearLayout.LayoutParams(dp(44), dp(44)));
            download.setContentDescription("Unduh video");
            download.setOnClickListener(v -> VideoDownloader.download(
                    this, item, currentUserAgent()));
            card.addView(download);

            card.setOnClickListener(v -> {
                dialog.dismiss();
                playVideo(item);
            });
            root.addView(card);

            if (!item.isStream() && item.sizeBytes < 0) {
                fetchVideoSize(item, uu);
            }
        }

        TextView note = new TextView(this);
        note.setText("Yang bisa diputar: video yang dikirim situs ke browser "
                + "sebagai file/stream biasa (MP4, WebM, HLS, DASH). Video "
                + "ber-DRM, terenkripsi, atau di balik paywall tidak bisa "
                + "diekstrak dan tidak diakali. Unduh hanya untuk file "
                + "langsung; HLS/DASH hanya bisa diputar.");
        note.setTextColor(0xFF6E6E7A);
        note.setTextSize(12);
        note.setLineSpacing(0, 1.4f);
        note.setPadding(0, dp(16), 0, 0);
        root.addView(note);

        dialog.show();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(R.drawable.dialog_bg);
        }
    }

    private String videoMetaLabel(VideoItem item) {
        StringBuilder sb = new StringBuilder(item.type);
        if (!item.host.isEmpty()) sb.append(" \u00b7 ").append(item.host);
        String size = item.sizeLabel();
        if (size != null) sb.append(" \u00b7 ").append(size);
        if (item.isStream()) sb.append(" \u00b7 streaming");
        return sb.toString();
    }

    /** HEAD request for direct files so the list can show a real size. */
    private void fetchVideoSize(VideoItem item, TextView label) {
        io.execute(() -> {
            HttpURLConnection conn = null;
            try {
                conn = (HttpURLConnection) new URL(item.url).openConnection();
                conn.setRequestMethod("HEAD");
                conn.setConnectTimeout(5000);
                conn.setReadTimeout(5000);
                conn.setInstanceFollowRedirects(true);
                String ua = currentUserAgent();
                if (ua != null) conn.setRequestProperty("User-Agent", ua);
                if (item.pageUrl != null) {
                    conn.setRequestProperty("Referer", item.pageUrl);
                }
                String cookie = CookieManager.getInstance().getCookie(item.url);
                if (cookie != null && !cookie.isEmpty()) {
                    conn.setRequestProperty("Cookie", cookie);
                }
                long length = conn.getContentLengthLong();
                if (length > 0) {
                    item.sizeBytes = length;
                    runOnUiThread(() -> label.setText(videoMetaLabel(item)));
                }
            } catch (Exception ignored) {
            } finally {
                if (conn != null) conn.disconnect();
            }
        });
    }

    private String currentUserAgent() {
        WebView w = current();
        return w == null ? null : w.getSettings().getUserAgentString();
    }

    private void playVideo(VideoItem item) {
        WebView webView = current();
        if (webView != null) {
            // Pause any in-page playback so two audios do not overlap.
            webView.evaluateJavascript(
                    "(function(){var vs=document.querySelectorAll('video');"
                            + "for(var i=0;i<vs.length;i++){try{vs[i].pause();}catch(e){}}})()",
                    null);
            if (item.pageUrl == null) item.pageUrl = webView.getUrl();
            if (item.pageTitle == null) item.pageTitle = webView.getTitle();
        }
        Intent intent = new Intent(this, VideoPlayerActivity.class);
        intent.putExtra(VideoPlayerActivity.EXTRA_URL, item.url);
        intent.putExtra(VideoPlayerActivity.EXTRA_TYPE, item.type);
        intent.putExtra(VideoPlayerActivity.EXTRA_TITLE, item.pageTitle);
        intent.putExtra(VideoPlayerActivity.EXTRA_PAGE_URL, item.pageUrl);
        intent.putExtra(VideoPlayerActivity.EXTRA_USER_AGENT, currentUserAgent());
        startActivity(intent);
    }

    // ---- Pop-up / pop-under protection ------------------------------------
    // The page being read must not be disturbed: window.open without a
    // user gesture, main-frame redirects to ad hosts, and target=_blank
    // to ad hosts are blocked and counted. Legit new tabs from a clear
    // user tap to normal sites still work.

    private void onPopupBlocked(WebView view) {
        TrackerBlocker.countPopupBlocked();
        runOnUiThread(() -> {
            // A fresh popup tab that only tried to load an ad is closed
            // again so the user stays on the page they were reading.
            if (view != null && freshPopupTabs.contains(view)
                    && tabs.size() > 1 && tabs.contains(view)) {
                freshPopupTabs.remove(view);
                closeTab(tabs.indexOf(view));
            }
            long now = System.currentTimeMillis();
            if (popupBanner != null && now - lastPopupBannerAt > 3000) {
                lastPopupBannerAt = now;
                popupBanner.setText("Pop-up iklan diblokir \u00b7 "
                        + TrackerBlocker.popupBlockedCount() + " sesi ini");
                popupBanner.animate().cancel();
                popupBanner.setAlpha(0f);
                popupBanner.setVisibility(View.VISIBLE);
                popupBanner.animate().alpha(1f).setDuration(180)
                        .withEndAction(() -> popupBanner.animate()
                                .alpha(0f).setStartDelay(2200).setDuration(300)
                                .withEndAction(() -> {
                                    popupBanner.setVisibility(View.GONE);
                                    popupBanner.setAlpha(1f);
                                }).start())
                        .start();
            }
        });
    }

    /** Narrow in-page guard: block target=_blank clicks to obvious ad
     *  hosts/patterns and remove full-screen ad overlay iframes. Normal
     *  pages are left alone. */
    private void injectPopupGuard(WebView view) {
        String js = "(function(){if(window.__rahasiaPopupGuard)return;"
                + "window.__rahasiaPopupGuard=true;"
                + "var bad=['doubleclick','googlesyndication','popads','popcash',"
                + "'propellerads','adsterra','exoclick','juicyads','trafficjunky',"
                + "'taboola','outbrain','criteo','adnxs','popunder','onclickads',"
                + "'clickadu','hilltopads','admaven','evadav','galaksion'];"
                + "function isAd(u){if(!u)return false;u=String(u).toLowerCase();"
                + "for(var i=0;i<bad.length;i++){if(u.indexOf(bad[i])>=0)return true;}"
                + "return u.indexOf('/popunder')>=0||u.indexOf('/pagead/')>=0;}"
                + "document.addEventListener('click',function(e){"
                + "var a=e.target&&e.target.closest?e.target.closest('a'):null;"
                + "if(a&&a.target==='_blank'&&isAd(a.href)){"
                + "e.preventDefault();e.stopPropagation();}},true);"
                + "function clean(){try{var fs=document.querySelectorAll('iframe');"
                + "for(var i=0;i<fs.length;i++){var f=fs[i];"
                + "if(!isAd(f.src))continue;"
                + "var el=f;for(var d=0;d<3&&el.parentElement;d++){"
                + "var p=el.parentElement;var st=getComputedStyle(p);"
                + "var r=p.getBoundingClientRect();"
                + "if((st.position==='fixed'||st.position==='absolute')"
                + "&&r.width>innerWidth*0.5&&r.height>innerHeight*0.5){el=p;}"
                + "else break;}"
                + "if(el!==f||f.getBoundingClientRect().width>innerWidth*0.5){"
                + "el.remove();}}}catch(e){}}"
                + "clean();setTimeout(clean,1500);setTimeout(clean,4000);"
                + "})()";
        view.evaluateJavascript(js, null);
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
