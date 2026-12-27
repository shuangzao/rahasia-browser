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
import android.Manifest;
import android.app.DownloadManager;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.pm.ShortcutInfo;
import android.content.pm.ShortcutManager;
import android.graphics.drawable.Icon;
import android.os.Build;
import android.os.Environment;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.ViewGroup;
import android.webkit.GeolocationPermissions;
import android.webkit.JsPromptResult;
import android.webkit.JsResult;
import android.webkit.PermissionRequest;
import android.webkit.URLUtil;
import android.webkit.ValueCallback;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.PopupWindow;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.webkit.WebSettingsCompat;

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
            + "<h1>PBrowser</h1>"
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
    private ValueCallback<Uri[]> filePathCallback;
    private static final int REQ_FILE_CHOOSER = 7001;
    private static final int REQ_SITE_PERM = 7002;
    private PermissionRequest pendingPermission;
    private GeolocationPermissions.Callback pendingGeoCallback;
    private String pendingGeoOrigin;
    private final java.util.Set<WebView> desktopTabs = java.util.Collections.newSetFromMap(new WeakHashMap<>());
    private View customView;
    private WebChromeClient.CustomViewCallback customViewCallback;
    private PopupWindow suggestionPopup;
    private View pageOverlay;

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
        TrackerBlocker.setEnabled(SafePrefs.getBoolean(this, "adblock", true));
        popupProtection = SafePrefs.getBoolean(this, "popup_protection", true);
        popupBanner = findViewById(R.id.popupBanner);

        addressBar.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_GO
                    || (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER)) {
                loadInput(addressBar.getText().toString());
                return true;
            }
            return false;
        });

        addressBar.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence c,int a,int b,int d){}
            public void onTextChanged(CharSequence c,int a,int b,int d){ if(addressBar.hasFocus()) showSuggestions(c.toString()); }
            public void afterTextChanged(Editable e){}
        });
        addressBar.setOnFocusChangeListener((v,has)->{ if(!has && suggestionPopup!=null) suggestionPopup.dismiss(); });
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
        WebView webView;
        try {
            webView = new WebView(this);
        } catch (Throwable t) {
            // Missing/disabled WebView provider (can happen on Android Go
            // while Chrome/WebView updates) must not crash-loop the app.
            TextView msg = new TextView(this);
            msg.setText("WebView Android tidak tersedia di HP ini.\n\n"
                    + "Aktifkan atau perbarui aplikasi Android System WebView / Chrome "
                    + "di Play Store, lalu buka PBrowser lagi.\n\nDetail: "
                    + t.getClass().getSimpleName());
            msg.setTextColor(0xFFF4F4F5); msg.setTextSize(16); msg.setPadding(dp(24),dp(24),dp(24),dp(24));
            tabContainer.removeAllViews(); tabContainer.addView(msg);
            return;
        }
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
        android.content.SharedPreferences prefs = getSharedPreferences("rahasia", MODE_PRIVATE);
        s.setTextZoom(SafePrefs.getInt(this, "text_zoom", 100));
        s.setGeolocationEnabled(true);
        if (WebViewFeature.isFeatureSupported(WebViewFeature.FORCE_DARK)) {
            WebSettingsCompat.setForceDark(s, SafePrefs.getBoolean(this, "force_dark", false)
                    ? WebSettingsCompat.FORCE_DARK_ON : WebSettingsCompat.FORCE_DARK_OFF);
        }
        webView.setDownloadListener((dlUrl, ua, disposition, mime, len) -> startDownload(dlUrl, ua, disposition, mime));
        webView.setOnLongClickListener(v -> { showContextMenu(webView); return true; });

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
                BrowserStore.record(view.getTitle(), u);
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
            public boolean onShowFileChooser(WebView view, ValueCallback<Uri[]> callback,
                                             FileChooserParams params) {
                if (filePathCallback != null) filePathCallback.onReceiveValue(null);
                filePathCallback = callback;
                try {
                    Intent intent = params.createIntent();
                    intent.addCategory(Intent.CATEGORY_OPENABLE);
                    if (params.getMode() == FileChooserParams.MODE_OPEN_MULTIPLE) {
                        intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
                    }
                    startActivityForResult(Intent.createChooser(intent, "Pilih file"), REQ_FILE_CHOOSER);
                } catch (Exception e) {
                    filePathCallback = null;
                    callback.onReceiveValue(null);
                    Toast.makeText(MainActivity.this, "Tidak ada aplikasi pemilih file", Toast.LENGTH_SHORT).show();
                }
                return true;
            }
            @Override public void onPermissionRequest(PermissionRequest request) { handleSitePermission(request); }
            @Override public void onGeolocationPermissionsShowPrompt(String origin, GeolocationPermissions.Callback cb) {
                if (ContextCompat.checkSelfPermission(MainActivity.this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                    cb.invoke(origin, true, false);
                } else {
                    pendingGeoCallback = cb; pendingGeoOrigin = origin;
                    ActivityCompat.requestPermissions(MainActivity.this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, REQ_SITE_PERM);
                }
            }
            @Override public boolean onJsAlert(WebView v,String u,String m,JsResult r){
                new AlertDialog.Builder(MainActivity.this).setMessage(m).setPositiveButton("OK",(d,w)->r.confirm()).setOnCancelListener(d->r.cancel()).show(); return true; }
            @Override public boolean onJsConfirm(WebView v,String u,String m,JsResult r){
                new AlertDialog.Builder(MainActivity.this).setMessage(m).setPositiveButton("OK",(d,w)->r.confirm()).setNegativeButton("Batal",(d,w)->r.cancel()).setOnCancelListener(d->r.cancel()).show(); return true; }
            @Override public boolean onJsPrompt(WebView v,String u,String m,String def,JsPromptResult r){
                EditText input=new EditText(MainActivity.this); input.setText(def==null?"":def);
                new AlertDialog.Builder(MainActivity.this).setMessage(m).setView(input)
                    .setPositiveButton("OK",(d,w)->r.confirm(input.getText().toString()))
                    .setNegativeButton("Batal",(d,w)->r.cancel()).setOnCancelListener(d->r.cancel()).show(); return true; }
            @Override public void onShowCustomView(View view, CustomViewCallback cb){
                if(customView!=null){cb.onCustomViewHidden();return;}
                customView=view; customViewCallback=cb;
                FrameLayout decor=(FrameLayout)getWindow().getDecorView();
                decor.addView(view,new FrameLayout.LayoutParams(-1,-1));
                getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_FULLSCREEN);
            }
            @Override public void onHideCustomView(){
                if(customView!=null){ ((ViewGroup)customView.getParent()).removeView(customView); customView=null; }
                getWindow().clearFlags(android.view.WindowManager.LayoutParams.FLAG_FULLSCREEN);
                if(customViewCallback!=null){customViewCallback.onCustomViewHidden();customViewCallback=null;}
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
                url = "Beranda PBrowser";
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
                closePage();
                closeTab(index);
            });
            card.addView(close);
            card.setOnClickListener(v -> {
                closePage();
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
            closePage();
            newTab(null);
        });
        root.addView(newRow);

        showPage(pageTitleFor(scroll), scroll);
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
        if (openInternal(input)) return;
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
            message = "Halaman beranda PBrowser.\nMode rahasia selalu aktif: "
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
                {"Bintangi halaman ini", R.drawable.ic_star, 0xFFFBBF24, null, 20},
                {"Bookmark", R.drawable.ic_bookmark, 0xFFF4F4F5, null, 21},
                {"Riwayat sesi ini", R.drawable.ic_history, 0xFFF4F4F5, null, 22},
                {"Cari di halaman", R.drawable.ic_search, 0xFFF4F4F5, null, 23},
                {"Bagikan…", R.drawable.ic_share_2, 0xFFF4F4F5, null, 24},
                {"Salin tautan", R.drawable.ic_link, 0xFFF4F4F5, null, 25},
                {"Situs desktop", R.drawable.ic_monitor, 0xFFF4F4F5,
                        webViewForMenu()!=null && desktopTabs.contains(webViewForMenu()) ? "Nyala" : "Mati", 26},
                {"Ukuran teks", R.drawable.ic_type, 0xFFF4F4F5,
                        SafePrefs.getInt(this, "text_zoom", 100)+"%", 27},
                {"Mode gelap situs", R.drawable.ic_moon, 0xFFF4F4F5,
                        SafePrefs.getBoolean(this, "force_dark", false) ? "Nyala" : "Mati", 28},
                {"Tambah ke layar utama", R.drawable.ic_pin, 0xFFF4F4F5, null, 29},
                {"Terjemahkan halaman", R.drawable.ic_languages, 0xFFF4F4F5, null, 30},
                {"Mode baca", R.drawable.ic_book_open_text, 0xFFF4F4F5, null, 31},
                {"Pengaturan", R.drawable.ic_settings, 0xFFF4F4F5, null, 32},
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
                closePage();
                onMenuAction(action);
            });
            root.addView(row);
        }

        showPage(pageTitleFor(scroll), scroll);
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
            case 20: toggleBookmark(); break;
            case 21: showEntries("Bookmark", BrowserStore.bookmarks(this), true); break;
            case 22: showEntries("Riwayat sesi ini", BrowserStore.history(), false); break;
            case 23: findInPage(); break;
            case 24: sharePage(); break;
            case 25: copyText(currentUrl(), "Tautan disalin"); break;
            case 26: toggleDesktop(); break;
            case 27: textZoomDialog(); break;
            case 28: toggleForceDark(); break;
            case 29: pinShortcut(); break;
            case 30: translatePage(); break;
            case 31: readerMode(); break;
            case 32: settingsDialog(); break;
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
                closePage();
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

        showPage(pageTitleFor(scroll), scroll);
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



    /** Chrome-style internal page: full screen, back closes it first. */
    private void showPage(String title, View content){
        closePage();
        LinearLayout page=new LinearLayout(this); page.setOrientation(LinearLayout.VERTICAL);
        page.setBackgroundColor(0xFF000000);
        LinearLayout bar=new LinearLayout(this); bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL); bar.setPadding(dp(8),dp(8),dp(16),dp(8));
        ImageView back=new ImageView(this); back.setImageResource(R.drawable.ic_arrow_left);
        back.setColorFilter(0xFFF4F4F5); back.setPadding(dp(12),dp(12),dp(12),dp(12));
        back.setLayoutParams(new LinearLayout.LayoutParams(dp(48),dp(48)));
        back.setContentDescription("Kembali"); back.setOnClickListener(v->closePage());
        bar.addView(back);
        TextView t=new TextView(this); t.setText(title); t.setTextColor(0xFFF4F4F5);
        t.setTextSize(20); t.setTypeface(null,android.graphics.Typeface.BOLD); bar.addView(t);
        page.addView(bar);
        page.addView(content,new LinearLayout.LayoutParams(-1,0,1f));
        pageOverlay=page;
        ((FrameLayout)getWindow().getDecorView()).addView(page,new FrameLayout.LayoutParams(-1,-1));
        page.setTranslationX(dp(40)); page.setAlpha(0f);
        page.animate().translationX(0).alpha(1f).setDuration(180).start();
    }
    private void closePage(){
        if(pageOverlay!=null){ ((ViewGroup)pageOverlay.getParent()).removeView(pageOverlay); pageOverlay=null; }
    }

    private String pageTitleFor(View v){ return "PBrowser"; }

    /** pbrowser:// internal pages, chrome:// mapped to equivalents. */
    private boolean openInternal(String raw){
        String u=raw.trim().toLowerCase();
        if(u.startsWith("chrome://")) u="pbrowser://"+u.substring(9);
        if(!u.startsWith("pbrowser://")) return false;
        String page=u.substring(11).replaceAll("/+$","");
        addressBar.setText("pbrowser://"+page);
        addressBar.clearFocus();
        switch(page){
            case "settings": settingsDialog(); break;
            case "history": showEntries("Riwayat sesi ini",BrowserStore.history(),false); break;
            case "bookmarks": showEntries("Bookmark",BrowserStore.bookmarks(this),true); break;
            case "downloads": startActivity(new Intent(this,DownloadsActivity.class)); break;
            case "vpn": startActivity(new Intent(this,VpnActivity.class)); break;
            case "tabs": showTabSwitcher(); break;
            case "version": internalInfo("Versi","PBrowser 5.0 (versionCode 6)\nApplication ID: com.dadan.rahasia\nWebView: "+webViewVersion()+"\nAndroid: "+android.os.Build.VERSION.RELEASE+" (API "+android.os.Build.VERSION.SDK_INT+")"); break;
            case "about": internalAbout(); break;
            case "flags": internalFlags(); break;
            case "gpu": case "system": internalInfo("Sistem",
                "Perangkat: "+android.os.Build.MANUFACTURER+" "+android.os.Build.MODEL
                +"\nAndroid: "+android.os.Build.VERSION.RELEASE+" (API "+android.os.Build.VERSION.SDK_INT+")"
                +"\nABI: "+java.util.Arrays.toString(android.os.Build.SUPPORTED_ABIS)
                +"\nWebView: "+webViewVersion()
                +"\nRAM aplikasi maks: "+(Runtime.getRuntime().maxMemory()/1048576)+" MB"
                +"\nLayar: "+getResources().getDisplayMetrics().widthPixels+"x"+getResources().getDisplayMetrics().heightPixels
                +" @"+getResources().getDisplayMetrics().density); break;
            case "net-internals": internalNet(); break;
            case "": case "newtab": { WebView w=current(); if(w!=null)loadHome(w); addressBar.setText(""); break; }
            default: internalInfo("Halaman tidak dikenal","pbrowser://"+page+" tidak ada.\n\nBuka pbrowser://about untuk daftar halaman internal."); break;
        }
        return true;
    }
    private String webViewVersion(){
        try{ android.content.pm.PackageInfo info=android.webkit.WebView.getCurrentWebViewPackage();
            return info==null?"tidak diketahui":info.packageName+" "+info.versionName;
        }catch(Exception e){ return "tidak diketahui"; }
    }
    private void internalInfo(String title,String body){
        ScrollView scroll=new ScrollView(this);
        TextView t=new TextView(this); t.setText(body); t.setTextColor(0xFFF4F4F5);
        t.setTextSize(15); t.setLineSpacing(0,1.5f); t.setPadding(dp(20),dp(16),dp(20),dp(20));
        scroll.addView(t); showPage(title,scroll);
    }
    private void internalAbout(){
        String[][] pages={{"settings","Pengaturan"},{"history","Riwayat sesi"},{"bookmarks","Bookmark"},
            {"downloads","Unduhan & file"},{"vpn","Manajemen VPN"},{"tabs","Tab"},
            {"version","Versi"},{"flags","Fitur eksperimen"},{"system","Info sistem"},
            {"net-internals","Jaringan"}};
        ScrollView scroll=new ScrollView(this);
        LinearLayout root=new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(12),dp(12),dp(12),dp(20)); scroll.addView(root);
        TextView head=new TextView(this); head.setText("Halaman internal PBrowser");
        head.setTextColor(0xFFA7A7B3); head.setTextSize(13); head.setPadding(dp(14),0,dp(14),dp(8)); root.addView(head);
        for(String[] pg:pages){
            LinearLayout row=menuRow(R.drawable.ic_globe,"pbrowser://"+pg[0],0xFF34D399,pg[1]);
            row.setLayoutParams(new LinearLayout.LayoutParams(-1,dp(56)));
            row.setBackgroundResource(R.drawable.row_ripple);
            row.setOnClickListener(v->openInternal("pbrowser://"+pg[0]));
            root.addView(row);
        }
        showPage("Tentang PBrowser",scroll);
    }
    private void internalFlags(){
        android.content.SharedPreferences prefs=getSharedPreferences("rahasia",MODE_PRIVATE);
        String[][] flags={
            {"desktop_default","Mode desktop sebagai bawaan tab baru"},
            {"adblock","Ad blocker"},
            {"popup_protection","Perlindungan pop-up"},
            {"force_dark","Mode gelap situs"},
            {"animations","Animasi halaman internal"}};
        ScrollView scroll=new ScrollView(this);
        LinearLayout root=new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(12),dp(12),dp(12),dp(20)); scroll.addView(root);
        TextView warn=new TextView(this);
        warn.setText("Fitur eksperimen berpengaruh nyata. Perubahan langsung diterapkan.");
        warn.setTextColor(0xFFFBBF24); warn.setTextSize(13); warn.setPadding(dp(14),0,dp(14),dp(8)); root.addView(warn);
        for(String[] f:flags){
            boolean on=prefs.getBoolean(f[0], !"desktop_default".equals(f[0]) && !"force_dark".equals(f[0]));
            LinearLayout row=menuRow(R.drawable.ic_settings,f[1],0xFFF4F4F5,on?"Nyala":"Mati");
            row.setLayoutParams(new LinearLayout.LayoutParams(-1,dp(56)));
            row.setBackgroundResource(R.drawable.row_ripple);
            row.setOnClickListener(v->{
                boolean now=!prefs.getBoolean(f[0],on);
                prefs.edit().putBoolean(f[0],now).apply();
                if("adblock".equals(f[0])) TrackerBlocker.setEnabled(now);
                if("popup_protection".equals(f[0])) popupProtection=now;
                Toast.makeText(this,f[1]+": "+(now?"nyala":"mati"),Toast.LENGTH_SHORT).show();
                internalFlags();
            });
            root.addView(row);
        }
        showPage("Flags",scroll);
    }
    private void internalNet(){
        boolean vpn=VpnManager.get(this).isUp();
        internalInfo("Net Internals","Memeriksa jaringan…\nVPN WireGuard: "+(vpn?"aktif":"mati")+"\nTor: "+(torEnabled?"aktif":"mati"));
        io.execute(()->{
            StringBuilder sb=new StringBuilder();
            sb.append("VPN WireGuard: ").append(vpn?"aktif":"mati")
              .append("\nTor: ").append(torEnabled?"aktif":"mati");
            try{
                android.net.ConnectivityManager cm=(android.net.ConnectivityManager)getSystemService(Context.CONNECTIVITY_SERVICE);
                android.net.Network net=cm.getActiveNetwork();
                android.net.LinkProperties lp=net==null?null:cm.getLinkProperties(net);
                if(lp!=null){
                    sb.append("\nAntarmuka: ").append(lp.getInterfaceName());
                    sb.append("\nDNS: ").append(lp.getDnsServers());
                    sb.append("\nAlamat: ").append(lp.getLinkAddresses());
                }
            }catch(Exception ignored){}
            try{
                java.net.HttpURLConnection c=(java.net.HttpURLConnection)new java.net.URL("https://api.ipify.org").openConnection();
                c.setConnectTimeout(6000); c.setReadTimeout(6000);
                java.io.BufferedReader r=new java.io.BufferedReader(new java.io.InputStreamReader(c.getInputStream(),StandardCharsets.UTF_8));
                sb.append("\nIP publik: ").append(r.readLine());
            }catch(Exception e){ sb.append("\nIP publik: gagal (").append(e.getClass().getSimpleName()).append(")"); }
            String body=sb.toString();
            runOnUiThread(()->internalInfo("Net Internals",body));
        });
    }

    private WebView webViewForMenu(){ return current(); }
    private String currentUrl(){ WebView w=current(); String u=w==null?null:w.getUrl(); return u==null||u.startsWith("data:")?"":u; }
    private void copyText(String text,String msg){
        if(text==null||text.isEmpty()){Toast.makeText(this,"Tidak ada tautan",Toast.LENGTH_SHORT).show();return;}
        ClipboardManager cm=(ClipboardManager)getSystemService(Context.CLIPBOARD_SERVICE);
        cm.setPrimaryClip(ClipData.newPlainText("tautan",text));
        Toast.makeText(this,msg,Toast.LENGTH_SHORT).show();
    }
    private void toggleBookmark(){
        String u=currentUrl(); if(u.isEmpty()){Toast.makeText(this,"Beranda tidak bisa dibintangi",Toast.LENGTH_SHORT).show();return;}
        boolean added=BrowserStore.toggleBookmark(this,current().getTitle(),u);
        Toast.makeText(this,added?"Ditambahkan ke bookmark":"Bookmark dihapus",Toast.LENGTH_SHORT).show();
    }
    private void showEntries(String title,List<BrowserStore.Entry> entries,boolean bookmark){
        ScrollView scroll=new ScrollView(this);
        LinearLayout root=new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20),dp(12),dp(20),dp(20)); scroll.addView(root);
        if(entries.isEmpty()){
            TextView empty=new TextView(this);
            empty.setText(bookmark?"Belum ada bookmark. Bintangi halaman lewat menu titik tiga.":"Belum ada riwayat sesi ini. Riwayat hanya sesi berjalan dan hilang saat keluar (mode rahasia).");
            empty.setTextColor(0xFFA7A7B3); empty.setTextSize(15); root.addView(empty);
        }
        for(BrowserStore.Entry e:entries){
            LinearLayout row=menuRow(bookmark?R.drawable.ic_bookmark:R.drawable.ic_history,e.title,0xFFF4F4F5,null);
            row.setLayoutParams(new LinearLayout.LayoutParams(-1,dp(56)));
            row.setBackgroundResource(R.drawable.row_ripple);
            row.setOnClickListener(v->{closePage(); WebView w=current(); if(w!=null)w.loadUrl(e.url);});
            root.addView(row);
            TextView u=new TextView(this); u.setText(e.url); u.setTextColor(0xFF6E6E7A); u.setTextSize(12);
            u.setPadding(dp(50),0,dp(14),dp(10)); root.addView(u);
        }
        if(!entries.isEmpty()){
            LinearLayout clear=menuRow(R.drawable.ic_trash_2,bookmark?"Hapus semua bookmark":"Bersihkan riwayat",0xFFF87171,null);
            clear.setLayoutParams(new LinearLayout.LayoutParams(-1,dp(56)));
            clear.setOnClickListener(v->{
                if(bookmark){for(BrowserStore.Entry e:entries)BrowserStore.removeBookmark(this,e.url);}
                else BrowserStore.clearHistory();
                closePage(); Toast.makeText(this,"Dibersihkan",Toast.LENGTH_SHORT).show();});
            root.addView(clear);
        }
        showPage(title,scroll);
    }
    private void findInPage(){
        WebView w=current(); if(w==null) return;
        EditText input=new EditText(this); input.setHint("Kata yang dicari");
        new AlertDialog.Builder(this).setTitle("Cari di halaman").setView(input)
            .setPositiveButton("Cari",(d,x)->{
                String q=input.getText().toString().trim(); if(q.isEmpty())return;
                w.findAllAsync(q);
                w.setFindListener((active,count,done)->{ if(done) Toast.makeText(this,
                    count==0?"Tidak ditemukan":(active+1)+" dari "+count+" — ketuk Cari lagi untuk berikutnya",Toast.LENGTH_SHORT).show(); });
            })
            .setNeutralButton("Berikutnya",(d,x)->w.findNext(true))
            .setNegativeButton("Selesai",(d,x)->w.clearMatches()).show();
    }
    private void sharePage(){
        String u=currentUrl(); if(u.isEmpty())return;
        Intent i=new Intent(Intent.ACTION_SEND); i.setType("text/plain");
        i.putExtra(Intent.EXTRA_SUBJECT,current().getTitle()); i.putExtra(Intent.EXTRA_TEXT,u);
        startActivity(Intent.createChooser(i,"Bagikan halaman"));
    }
    private void toggleDesktop(){
        WebView w=current(); if(w==null)return;
        boolean on=!desktopTabs.contains(w);
        if(on) desktopTabs.add(w); else desktopTabs.remove(w);
        w.getSettings().setUserAgentString(on
            ? "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0 Safari/537.36"
            : null);
        w.getSettings().setLoadWithOverviewMode(on);
        w.reload();
        Toast.makeText(this,on?"Situs desktop nyala":"Situs desktop mati",Toast.LENGTH_SHORT).show();
    }
    private void textZoomDialog(){
        int[] zooms={75,90,100,110,125,150,200};
        String[] labels={"75%","90%","100%","110%","125%","150%","200%"};
        new AlertDialog.Builder(this).setTitle("Ukuran teks").setItems(labels,(d,which)->{
            getSharedPreferences("rahasia",MODE_PRIVATE).edit().putInt("text_zoom",zooms[which]).apply();
            for(WebView w:tabs) w.getSettings().setTextZoom(zooms[which]);
        }).show();
    }
    private void toggleForceDark(){
        boolean on=!SafePrefs.getBoolean(this, "force_dark", false);
        getSharedPreferences("rahasia",MODE_PRIVATE).edit().putBoolean("force_dark",on).apply();
        if(WebViewFeature.isFeatureSupported(WebViewFeature.FORCE_DARK)){
            for(WebView w:tabs) WebSettingsCompat.setForceDark(w.getSettings(),
                on?WebSettingsCompat.FORCE_DARK_ON:WebSettingsCompat.FORCE_DARK_OFF);
            WebView w=current(); if(w!=null)w.reload();
        } else Toast.makeText(this,"WebView HP ini tidak mendukung mode gelap paksa",Toast.LENGTH_LONG).show();
    }
    private void pinShortcut(){
        String u=currentUrl(); if(u.isEmpty())return;
        if(Build.VERSION.SDK_INT>=26){
            ShortcutManager sm=getSystemService(ShortcutManager.class);
            if(sm!=null && sm.isRequestPinShortcutSupported()){
                Intent intent=new Intent(Intent.ACTION_VIEW,Uri.parse(u),this,MainActivity.class);
                ShortcutInfo info=new ShortcutInfo.Builder(this,"pin-"+u.hashCode())
                    .setShortLabel(current().getTitle()==null?"PBrowser":current().getTitle())
                    .setIcon(Icon.createWithResource(this,R.mipmap.ic_launcher))
                    .setIntent(intent).build();
                sm.requestPinShortcut(info,null); return;
            }
        }
        Toast.makeText(this,"Launcher HP ini tidak mendukung pintasan",Toast.LENGTH_SHORT).show();
    }
    private void translatePage(){
        String u=currentUrl(); if(u.isEmpty())return;
        try{ String enc=URLEncoder.encode(u,StandardCharsets.UTF_8.name());
            newTab("https://translate.google.com/translate?sl=auto&tl=id&u="+enc);
        }catch(Exception ignored){}
    }
    private void readerMode(){
        WebView w=current(); if(w==null)return;
        w.evaluateJavascript("(function(){var t=document.body.innerText||'';"
            +"document.body.innerHTML='<article style=\"max-width:680px;margin:0 auto;padding:28px 20px;"
            +"font:18px/1.7 sans-serif;background:#000;color:#F4F4F5;white-space:pre-wrap\">'"
            +"+t.replace(/&/g,'&amp;').replace(/</g,'&lt;')+'</article>';})()",null);
        Toast.makeText(this,"Mode baca: teks saja. Muat ulang untuk kembali.",Toast.LENGTH_SHORT).show();
    }
    private void settingsDialog(){
        String[] items={
            "Ad blocker: "+(TrackerBlocker.isEnabled()?"nyala":"mati"),
            "Perlindungan pop-up: "+(popupProtection?"nyala":"mati"),
            "Mode gelap situs: "+(SafePrefs.getBoolean(this, "force_dark", false)?"nyala":"mati"),
            "Ukuran teks: "+SafePrefs.getInt(this, "text_zoom", 100)+"%",
            "Mesin pencari: DuckDuckGo",
            "Bersihkan data sekarang",
            "Tentang PBrowser 5.0"};
        int[] icons={R.drawable.ic_ban,R.drawable.ic_shield_alert,R.drawable.ic_moon,R.drawable.ic_type,R.drawable.ic_search,R.drawable.ic_eraser,R.drawable.ic_info};
        ScrollView scroll=new ScrollView(this);
        LinearLayout root=new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(12),dp(12),dp(12),dp(20)); scroll.addView(root);
        for(int i=0;i<items.length;i++){
            final int which=i;
            LinearLayout row=menuRow(icons[i],items[i],0xFFF4F4F5,null);
            row.setLayoutParams(new LinearLayout.LayoutParams(-1,dp(56)));
            row.setBackgroundResource(R.drawable.row_ripple);
            row.setOnClickListener(v->{
                switch(which){
                    case 0: onMenuAction(9); settingsDialog(); break;
                    case 1: onMenuAction(12); settingsDialog(); break;
                    case 2: toggleForceDark(); settingsDialog(); break;
                    case 3: textZoomDialog(); break;
                    case 5: onMenuAction(6); break;
                    case 6: new AlertDialog.Builder(this).setTitle("PBrowser 5.0")
                        .setMessage("Browser private: mode rahasia selalu aktif, ad blocker, VPN WireGuard, Tor via Orbot, ekstraksi video.\n\nTidak ada sinkronisasi akun Google dan tidak ada ekstensi — WebView Android tidak mendukung keduanya.")
                        .setPositiveButton("Tutup",null).show(); break;
                    default: break;
                }
            });
            root.addView(row);
        }
        showPage("Pengaturan",scroll);
    }
    private void showSuggestions(String query){
        String q=query==null?"":query.trim().toLowerCase();
        if(q.isEmpty()){ if(suggestionPopup!=null)suggestionPopup.dismiss(); return; }
        List<BrowserStore.Entry> all=new ArrayList<>();
        all.addAll(BrowserStore.bookmarks(this)); all.addAll(BrowserStore.history());
        List<BrowserStore.Entry> matches=new ArrayList<>(); List<String> labels=new ArrayList<>();
        for(BrowserStore.Entry e:all){
            if(e.title.toLowerCase().contains(q)||e.url.toLowerCase().contains(q)){
                matches.add(e); labels.add(e.title+"\n"+e.url); if(matches.size()>=6)break;
            }
        }
        if(matches.isEmpty()){ if(suggestionPopup!=null)suggestionPopup.dismiss(); return; }
        ListView list=new ListView(this);
        list.setBackgroundResource(R.drawable.dialog_bg);
        list.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_list_item_1,labels));
        list.setOnItemClickListener((parent,view,pos,id)->{
            if(suggestionPopup!=null)suggestionPopup.dismiss();
            WebView w=current(); if(w!=null)w.loadUrl(matches.get(pos).url);
        });
        if(suggestionPopup!=null)suggestionPopup.dismiss();
        suggestionPopup=new PopupWindow(list,addressBar.getWidth(),ViewGroup.LayoutParams.WRAP_CONTENT,true);
        suggestionPopup.showAsDropDown(addressBar);
    }
    private void showContextMenu(WebView webView){
        WebView.HitTestResult hit=webView.getHitTestResult();
        String extra=hit==null?null:hit.getExtra();
        int type=hit==null?0:hit.getType();
        if(extra==null||extra.isEmpty()) return;
        boolean image=type==WebView.HitTestResult.IMAGE_TYPE||type==WebView.HitTestResult.SRC_IMAGE_ANCHOR_TYPE;
        String[] items=image
            ? new String[]{"Buka gambar di tab baru","Unduh gambar","Salin alamat gambar","Bagikan gambar"}
            : new String[]{"Buka di tab baru","Salin tautan","Bagikan tautan","Buka di aplikasi lain"};
        new AlertDialog.Builder(this).setTitle(extra).setItems(items,(d,which)->{
            if(which==0) newTab(extra);
            else if(which==1){ if(image) startDownload(extra,currentUserAgent(),null,"image/*"); else copyText(extra,"Tautan disalin"); }
            else if(which==2) copyText(extra,image?"Alamat gambar disalin":"Tautan disalin");
            else if(which==3){
                if(image){ Intent i=new Intent(Intent.ACTION_SEND); i.setType("text/plain"); i.putExtra(Intent.EXTRA_TEXT,extra);
                    startActivity(Intent.createChooser(i,"Bagikan gambar")); }
                else { try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(extra)));}
                    catch(Exception e){Toast.makeText(this,"Tidak ada aplikasi lain",Toast.LENGTH_SHORT).show();} }
            }
        }).show();
    }
    private void startDownload(String url,String ua,String disposition,String mime){
        try{
            String name=URLUtil.guessFileName(url,disposition,mime);
            DownloadManager.Request req=new DownloadManager.Request(Uri.parse(url));
            req.setTitle(name); req.setDescription("Mengunduh lewat PBrowser");
            req.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
            req.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS,name);
            if(ua!=null)req.addRequestHeader("User-Agent",ua);
            String cookie=CookieManager.getInstance().getCookie(url);
            if(cookie!=null&&!cookie.isEmpty())req.addRequestHeader("Cookie",cookie);
            DownloadManager dm=(DownloadManager)getSystemService(Context.DOWNLOAD_SERVICE);
            dm.enqueue(req);
            Toast.makeText(this,"Mengunduh "+name+" — lihat progres di notifikasi / Unduhan",Toast.LENGTH_LONG).show();
        }catch(Exception e){
            Toast.makeText(this,"Unduhan gagal dimulai: "+e.getMessage(),Toast.LENGTH_LONG).show();
        }
    }
    private void handleSitePermission(PermissionRequest request){
        List<String> needed=new ArrayList<>();
        for(String res:request.getResources()){
            if(PermissionRequest.RESOURCE_VIDEO_CAPTURE.equals(res)
                && ContextCompat.checkSelfPermission(this,Manifest.permission.CAMERA)!=PackageManager.PERMISSION_GRANTED)
                needed.add(Manifest.permission.CAMERA);
            if(PermissionRequest.RESOURCE_AUDIO_CAPTURE.equals(res)
                && ContextCompat.checkSelfPermission(this,Manifest.permission.RECORD_AUDIO)!=PackageManager.PERMISSION_GRANTED)
                needed.add(Manifest.permission.RECORD_AUDIO);
        }
        String origin=request.getOrigin()==null?"Situs ini":request.getOrigin().toString();
        new AlertDialog.Builder(this).setTitle("Izin situs")
            .setMessage(origin+" meminta akses kamera/mikrofon. Izinkan untuk sesi ini?")
            .setPositiveButton("Izinkan",(d,w)->{
                if(needed.isEmpty()) request.grant(request.getResources());
                else { pendingPermission=request;
                    ActivityCompat.requestPermissions(this,needed.toArray(new String[0]),REQ_SITE_PERM); }
            })
            .setNegativeButton("Tolak",(d,w)->request.deny())
            .setOnCancelListener(d->request.deny()).show();
    }
    @Override protected void onActivityResult(int requestCode,int resultCode,Intent data){
        super.onActivityResult(requestCode,resultCode,data);
        if(requestCode==REQ_FILE_CHOOSER){
            Uri[] result=null;
            if(resultCode==RESULT_OK && data!=null){
                if(data.getClipData()!=null){
                    result=new Uri[data.getClipData().getItemCount()];
                    for(int i=0;i<result.length;i++) result[i]=data.getClipData().getItemAt(i).getUri();
                } else if(data.getData()!=null) result=new Uri[]{data.getData()};
            }
            if(filePathCallback!=null){ filePathCallback.onReceiveValue(result); filePathCallback=null; }
        }
    }
    @Override public void onRequestPermissionsResult(int requestCode,String[] perms,int[] grants){
        super.onRequestPermissionsResult(requestCode,perms,grants);
        if(requestCode!=REQ_SITE_PERM) return;
        boolean ok=grants.length>0;
        for(int g:grants) if(g!=PackageManager.PERMISSION_GRANTED) ok=false;
        if(pendingPermission!=null){
            if(ok) pendingPermission.grant(pendingPermission.getResources()); else pendingPermission.deny();
            pendingPermission=null;
        }
        if(pendingGeoCallback!=null){
            pendingGeoCallback.invoke(pendingGeoOrigin,ok,false);
            pendingGeoCallback=null; pendingGeoOrigin=null;
        }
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
        BrowserStore.clearHistory();
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateChip();
    }

    @Override
    public void onBackPressed() {
        if (pageOverlay != null) { closePage(); return; }
        if (customView != null) { WebView w=current(); if(w!=null) w.evaluateJavascript("document.exitFullscreen&&document.exitFullscreen()",null); return; }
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
