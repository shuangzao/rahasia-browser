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
    private TextView configName;
    private TextView torStatus;
    private Button btnToggle;
    private final ExecutorService io = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vpn);

        vpnStatus = findViewById(R.id.vpnStatus);
        configName = findViewById(R.id.configName);
        torStatus = findViewById(R.id.torStatus);
        btnToggle = findViewById(R.id.btnToggleVpn);

        findViewById(R.id.btnImport).setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("*/*");
            startActivityForResult(intent, REQ_IMPORT);
        });

        btnToggle.setOnClickListener(v -> {
            if (VpnManager.get(this).isUp()) {
                setVpn(false);
            } else if (!VpnManager.get(this).hasConfig()) {
                Toast.makeText(this,
                        "Impor file .conf dulu — panduannya ada di bawah",
                        Toast.LENGTH_LONG).show();
            } else {
                Intent prepare = VpnService.prepare(this);
                if (prepare != null) {
                    startActivityForResult(prepare, REQ_VPN_PERMISSION);
                } else {
                    setVpn(true);
                }
            }
        });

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

    private void refresh() {
        VpnManager vm = VpnManager.get(this);
        boolean up = vm.isUp();
        vpnStatus.setText(up ? "Status: Aktif" : "Status: Mati");
        btnToggle.setText(up ? "Matikan VPN" : "Nyalakan VPN");
        String name = vm.configDisplayName();
        configName.setText(name == null
                ? "Konfigurasi: belum ada"
                : "Konfigurasi: " + name);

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
        btnToggle.setEnabled(false);
        vpnStatus.setText(up ? "Status: menyambungkan…" : "Status: mematikan…");
        io.execute(() -> {
            String error = null;
            try {
                VpnManager.get(this).setUp(up);
            } catch (Exception e) {
                error = e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage();
            }
            String finalError = error;
            runOnUiThread(() -> {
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
