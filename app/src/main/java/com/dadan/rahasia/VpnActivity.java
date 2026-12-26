package com.dadan.rahasia;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.net.VpnService;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.widget.Button;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** WireGuard VPN screen: import .conf, start/stop, honest status, Tor info. */
public class VpnActivity extends AppCompatActivity {
    private static final int REQ_IMPORT = 41;
    private static final int REQ_VPN_PERMISSION = 42;

    private TextView vpnStatus;
    private TextView vpnHint;
    private TextView vpnPill;
    private TextView configName;
    private TextView torStatus;
    private Button btnToggle;
    private ImageView btnPower;
    private View powerRing;
    private boolean busy = false;
    private final ExecutorService io = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vpn);

        vpnStatus = findViewById(R.id.vpnStatus);
        vpnHint = findViewById(R.id.vpnHint);
        vpnPill = findViewById(R.id.vpnPill);
        configName = findViewById(R.id.configName);
        torStatus = findViewById(R.id.torStatus);
        btnToggle = findViewById(R.id.btnToggleVpn);
        btnPower = findViewById(R.id.btnPower);
        powerRing = findViewById(R.id.powerRing);

        findViewById(R.id.btnBackVpn).setOnClickListener(v -> finish());
        btnPower.setOnClickListener(v -> {
            pressAnim(v);
            toggleVpn();
        });
        findViewById(R.id.guideHeader).setOnClickListener(v -> {
            View body = findViewById(R.id.guideBody);
            TextView chevron = findViewById(R.id.guideChevron);
            boolean show = body.getVisibility() != View.VISIBLE;
            body.setVisibility(show ? View.VISIBLE : View.GONE);
            chevron.setText(show ? "\u25b4" : "\u25be");
            if (show) {
                body.setAlpha(0f);
                body.animate().alpha(1f).setDuration(220).start();
            }
        });
        findViewById(R.id.btnProton).setOnClickListener(v -> openUrl("https://protonvpn.com/"));
        findViewById(R.id.btnWindscribe).setOnClickListener(v -> openUrl("https://windscribe.com/"));
        findViewById(R.id.btnOrbot).setOnClickListener(v -> openOrbot());

        findViewById(R.id.btnImport).setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("*/*");
            startActivityForResult(intent, REQ_IMPORT);
        });

        btnToggle.setOnClickListener(v -> toggleVpn());

        findViewById(R.id.btnDeleteConfig).setOnClickListener(v -> {
            if (VpnManager.get(this).isUp()) {
                Toast.makeText(this, "Matikan VPN dulu sebelum menghapus konfigurasi",
                        Toast.LENGTH_LONG).show();
                return;
            }
            VpnManager.get(this).deleteConfig();
            refresh();
            Toast.makeText(this, "Konfigurasi dihapus", Toast.LENGTH_SHORT).show();
        });

        refresh();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }

    private void pressAnim(View v) {
        v.animate().scaleX(0.94f).scaleY(0.94f).setDuration(90)
                .withEndAction(() -> v.animate().scaleX(1f).scaleY(1f)
                        .setDuration(140).start()).start();
    }

    private void toggleVpn() {
        if (busy) return;
        if (VpnManager.get(this).isUp()) {
            setVpn(false);
        } else if (!VpnManager.get(this).hasConfig()) {
            Toast.makeText(this,
                    "Impor file .conf dulu — panduannya ada di bawah",
                    Toast.LENGTH_LONG).show();
            View body = findViewById(R.id.guideBody);
            body.setVisibility(View.VISIBLE);
            ((TextView) findViewById(R.id.guideChevron)).setText("\u25b4");
        } else {
            Intent prepare = VpnService.prepare(this);
            if (prepare != null) {
                startActivityForResult(prepare, REQ_VPN_PERMISSION);
            } else {
                setVpn(true);
            }
        }
    }

    private void openUrl(String url) {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (Exception e) {
            Toast.makeText(this, "Tidak ada browser untuk membuka " + url,
                    Toast.LENGTH_LONG).show();
        }
    }

    private void openOrbot() {
        Intent launch = getPackageManager()
                .getLaunchIntentForPackage("org.torproject.android");
        if (launch != null) {
            startActivity(launch);
        } else {
            openUrl("https://f-droid.org/packages/org.torproject.android/");
        }
    }

    private void refresh() {
        VpnManager vm = VpnManager.get(this);
        boolean up = vm.isUp();
        vpnStatus.setText(up ? "VPN aktif" : "VPN mati");
        vpnStatus.setTextColor(up ? 0xFF8FF5D8 : 0xFFFFFFFF);
        vpnHint.setText(up
                ? "Lalu lintasmu lewat terowongan WireGuard"
                : "Ketuk tombol daya untuk menyalakan");
        vpnPill.setText(up ? "AKTIF" : "MATI");
        vpnPill.setBackgroundResource(up ? R.drawable.chip_pill : R.drawable.chip_pill_off);
        vpnPill.setTextColor(up ? 0xFF8FF5D8 : 0xFF9FB0BE);
        btnPower.setBackgroundResource(up ? R.drawable.power_on : R.drawable.power_off);
        btnPower.setColorFilter(up ? 0xFF04120D : 0xFF9FB0BE);
        powerRing.setVisibility(up ? View.VISIBLE : View.INVISIBLE);
        if (up) {
            powerRing.animate().cancel();
            powerRing.setScaleX(1f); powerRing.setScaleY(1f); powerRing.setAlpha(1f);
            powerRing.animate().scaleX(1.12f).scaleY(1.12f).alpha(0.35f)
                    .setDuration(1100)
                    .withEndAction(() -> { if (VpnManager.get(this).isUp()) refresh(); })
                    .start();
        } else {
            powerRing.animate().cancel();
        }
        btnToggle.setText(up ? "Matikan VPN" : "Nyalakan VPN");
        String name = vm.configDisplayName();
        configName.setText(name == null
                ? "Belum ada konfigurasi — impor file .conf dari penyedia gratis"
                : name);

        boolean orbot;
        try {
            getPackageManager().getPackageInfo("org.torproject.android", 0);
            orbot = true;
        } catch (PackageManager.NameNotFoundException e) {
            orbot = false;
        }
        torStatus.setText(orbot
                ? "Orbot terpasang. Buka Orbot, ketuk Mulai sampai Tor tersambung, "
                  + "lalu kembali ke browser dan nyalakan Mode Tor dari menu ⋮."
                : "Orbot belum terpasang. Pasang Orbot (gratis, open source) dari "
                  + "Play Store atau F-Droid untuk memakai Mode Tor. "
                  + "Tanpa Orbot, Mode Tor tidak bisa aktif.");
    }

    private void setVpn(boolean up) {
        busy = true;
        btnToggle.setEnabled(false);
        vpnStatus.setText(up ? "Menyambungkan…" : "Mematikan…");
        vpnHint.setText("Sebentar ya");
        io.execute(() -> {
            String error = null;
            try {
                VpnManager.get(this).setUp(up);
            } catch (Exception e) {
                error = e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage();
            }
            String finalError = error;
            runOnUiThread(() -> {
                busy = false;
                btnToggle.setEnabled(true);
                refresh();
                if (finalError != null) {
                    Toast.makeText(this,
                            (up ? "VPN gagal menyala: " : "VPN gagal mati: ") + finalError,
                            Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(this, up ? "VPN aktif" : "VPN mati",
                            Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_VPN_PERMISSION) {
            if (resultCode == Activity.RESULT_OK) {
                setVpn(true);
            } else {
                Toast.makeText(this, "Izin VPN tidak diberikan, VPN tidak menyala",
                        Toast.LENGTH_LONG).show();
            }
            return;
        }
        if (requestCode != REQ_IMPORT || resultCode != Activity.RESULT_OK
                || data == null || data.getData() == null) {
            return;
        }
        Uri uri = data.getData();
        String displayName = queryDisplayName(uri);
        io.execute(() -> {
            String error = null;
            try (InputStream in = getContentResolver().openInputStream(uri)) {
                if (in == null) throw new IllegalStateException("File tidak bisa dibaca");
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                byte[] buf = new byte[8192];
                int n;
                while ((n = in.read(buf)) > 0) {
                    out.write(buf, 0, n);
                    if (out.size() > 1024 * 1024) {
                        throw new IllegalStateException("File terlalu besar untuk konfigurasi WireGuard");
                    }
                }
                String text = new String(out.toByteArray(), StandardCharsets.UTF_8);
                VpnManager.get(this).saveConfig(displayName, text);
            } catch (Exception e) {
                error = e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage();
            }
            String finalError = error;
            runOnUiThread(() -> {
                refresh();
                Toast.makeText(this,
                        finalError == null
                                ? "Konfigurasi terimpor: " + displayName
                                : "Konfigurasi tidak valid: " + finalError,
                        Toast.LENGTH_LONG).show();
            });
        });
    }

    private String queryDisplayName(Uri uri) {
        try (Cursor cursor = getContentResolver().query(
                uri, new String[]{OpenableColumns.DISPLAY_NAME}, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                String name = cursor.getString(0);
                if (name != null && !name.isEmpty()) return name;
            }
        } catch (Exception ignored) {
        }
        return "wireguard.conf";
    }

    @Override
    protected void onDestroy() {
        io.shutdownNow();
        super.onDestroy();
    }
}
