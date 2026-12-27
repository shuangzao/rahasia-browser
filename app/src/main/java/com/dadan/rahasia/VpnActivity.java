package com.dadan.rahasia;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.net.VpnService;
import android.os.Bundle;
import android.widget.Button;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import android.app.AlertDialog;
import android.text.InputType;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import java.net.HttpURLConnection;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.URL;
import java.util.List;

import androidx.appcompat.app.AppCompatActivity;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** WireGuard VPN screen: import .conf, start/stop, honest status, Tor info. */
public class VpnActivity extends AppCompatActivity {
    private static final int REQ_VPN_PERMISSION = 42;
    private static final int REQ_IMPORT_CONFIG = 43;

    private TextView vpnStatus;
    private TextView vpnHint;
    private TextView vpnPill;
    private TextView configName;
    private TextView torStatus;
    private Button btnToggle;
    private ImageView btnPower;
    private boolean busy = false;
    private View pageOverlay;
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

        ((ImageView) findViewById(R.id.btnBackVpn)).setColorFilter(0xFFF4F4F5);
        ((ImageView) findViewById(R.id.guideChevron)).setColorFilter(0xFFA7A7B3);
        findViewById(R.id.btnBackVpn).setOnClickListener(v -> finish());
        btnPower.setOnClickListener(v -> {
            pressAnim(v);
            toggleVpn();
        });
        findViewById(R.id.guideHeader).setOnClickListener(v -> {
            View body = findViewById(R.id.guideBody);
            ImageView chevron = findViewById(R.id.guideChevron);
            chevron.setColorFilter(0xFFA7A7B3);
            boolean show = body.getVisibility() != View.VISIBLE;
            body.setVisibility(show ? View.VISIBLE : View.GONE);
            chevron.animate().rotation(show ? 180f : 0f).setDuration(180).start();
            if (show) {
                body.setAlpha(0f);
                body.animate().alpha(1f).setDuration(220).start();
            }
        });
        findViewById(R.id.btnProton).setOnClickListener(v -> openUrl("https://protonvpn.com/"));
        findViewById(R.id.btnWindscribe).setOnClickListener(v -> openUrl("https://windscribe.com/"));
        findViewById(R.id.btnOrbot).setOnClickListener(v -> openOrbot());

        // System document picker: no storage permission needed. Type */*
        // because Android has no MIME type for .conf/.ovpn, so any narrower
        // filter greys the config files out and they cannot be selected.
        findViewById(R.id.btnImport).setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("*/*");
            intent.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{
                    "*/*", "text/plain", "application/octet-stream"});
            try {
                startActivityForResult(intent, REQ_IMPORT_CONFIG);
            } catch (Exception e) {
                Toast.makeText(this, "Pemilih file tidak bisa dibuka: "
                        + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        });

        btnToggle.setOnClickListener(v -> toggleVpn());
        findViewById(R.id.btnProfiles).setOnClickListener(v -> showProfiles());
        findViewById(R.id.btnManual).setOnClickListener(v -> manualForm(null));
        findViewById(R.id.btnCatalog).setOnClickListener(v -> showCatalog());
        findViewById(R.id.btnVpnStatus).setOnClickListener(v -> showStatus());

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
    public void onRequestPermissionsResult(int requestCode,
                                           String[] permissions,
                                           int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        StorageAccess.handlePermissionResult(this, requestCode, grantResults);
    }

    @Override
    protected void onResume() {
        super.onResume();
        StorageAccess.resumePending(this);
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
            ((ImageView) findViewById(R.id.guideChevron)).setRotation(180f);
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
        vpnStatus.setTextColor(up ? 0xFF34D399 : 0xFFF4F4F5);
        vpnHint.setText(up
                ? "Lalu lintasmu lewat terowongan WireGuard"
                : "Ketuk tombol daya untuk menyalakan");
        vpnPill.setText(up ? "AKTIF" : "MATI");
        vpnPill.setBackgroundResource(up ? R.drawable.chip_pill : R.drawable.chip_pill_off);
        vpnPill.setTextColor(up ? 0xFF34D399 : 0xFFA7A7B3);
        btnPower.setBackgroundResource(up ? R.drawable.power_on : R.drawable.power_off);
        btnPower.setColorFilter(up ? 0xFF34D399 : 0xFF6E6E7A);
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
                  + "lalu kembali ke browser dan nyalakan Mode Tor dari menu titik tiga."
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
                if (pendingProfile != null) { VpnProfiles.Profile p=pendingProfile; pendingProfile=null; doConnectProfile(p); }
                else setVpn(true);
            } else {
                Toast.makeText(this, "Izin VPN tidak diberikan, VPN tidak menyala",
                        Toast.LENGTH_LONG).show();
            }
            return;
        }
        if (requestCode == REQ_IMPORT_CONFIG) {
            if (resultCode != Activity.RESULT_OK || data == null || data.getData() == null) {
                Toast.makeText(this, "Impor dibatalkan, tidak ada file dipilih",
                        Toast.LENGTH_SHORT).show();
                return;
            }
            importConfigUri(data.getData());
        }
    }

    private void importConfigUri(Uri uri) {
        String displayName = "konfigurasi.conf";
        try (android.database.Cursor c = getContentResolver().query(uri,
                new String[]{android.provider.OpenableColumns.DISPLAY_NAME},
                null, null, null)) {
            if (c != null && c.moveToFirst()) {
                String n = c.getString(0);
                if (n != null && !n.trim().isEmpty()) displayName = n.trim();
            }
        } catch (Exception ignored) { }
        final String name = displayName;
        io.execute(() -> {
            String error = null;
            try (InputStream in = getContentResolver().openInputStream(uri)) {
                if (in == null) throw new IllegalStateException("File tidak bisa dibaca");
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                byte[] buf = new byte[8192]; int n;
                while ((n = in.read(buf)) > 0) {
                    out.write(buf, 0, n);
                    if (out.size() > 1024 * 1024)
                        throw new IllegalStateException("File terlalu besar untuk konfigurasi VPN");
                }
                String text = new String(out.toByteArray(), StandardCharsets.UTF_8);
                boolean ovpn = name.toLowerCase().endsWith(".ovpn")
                        || text.contains("client\n") && text.contains("remote ");
                VpnProfiles.Profile prof = new VpnProfiles.Profile();
                prof.name = name;
                prof.protocol = ovpn ? "OpenVPN" : "WireGuard";
                prof.config = text;
                if (!ovpn) VpnManager.get(this).saveConfig(name, text);
                VpnProfiles.upsert(this, prof);
            } catch (Exception e) {
                error = e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage();
            }
            String finalError = error;
            runOnUiThread(() -> {
                refresh();
                new AlertDialog.Builder(this)
                        .setTitle(finalError == null ? "Konfigurasi terimpor" : "Impor gagal")
                        .setMessage(finalError == null
                                ? name + " tersimpan sebagai profil VPN. Ketuk Profil untuk menyambungkannya."
                                : name + " tidak bisa diimpor.\n\nPenyebab: " + finalError)
                        .setPositiveButton("OK", null).show();
            });
        });
    }

    private void importConfigFile(java.io.File file) {
        String displayName = file.getName();
        io.execute(() -> {
            String error = null;
            try (InputStream in = new java.io.FileInputStream(file)) {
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
                if (displayName.toLowerCase().endsWith(".ovpn")) {
                    VpnProfiles.Profile prof = new VpnProfiles.Profile();
                    prof.name = displayName; prof.protocol = "OpenVPN"; prof.config = text;
                    VpnProfiles.upsert(this, prof);
                } else {
                    VpnManager.get(this).saveConfig(displayName, text);
                    VpnProfiles.Profile prof = new VpnProfiles.Profile();
                    prof.name = displayName; prof.protocol = "WireGuard"; prof.config = text;
                    VpnProfiles.upsert(this, prof);
                }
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



    private void showPage(String title, View content){
        closePage();
        LinearLayout page=new LinearLayout(this); page.setOrientation(LinearLayout.VERTICAL);
        page.setBackgroundColor(0xFF000000);
        LinearLayout bar=new LinearLayout(this); bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(android.view.Gravity.CENTER_VERTICAL); bar.setPadding(dp(8),dp(8),dp(16),dp(8));
        ImageView back=new ImageView(this); back.setImageResource(R.drawable.ic_arrow_left);
        back.setColorFilter(0xFFF4F4F5); back.setPadding(dp(12),dp(12),dp(12),dp(12));
        back.setLayoutParams(new LinearLayout.LayoutParams(dp(48),dp(48)));
        back.setOnClickListener(x->closePage()); bar.addView(back);
        TextView t=new TextView(this); t.setText(title); t.setTextColor(0xFFF4F4F5);
        t.setTextSize(20); t.setTypeface(null,android.graphics.Typeface.BOLD); bar.addView(t);
        page.addView(bar);
        page.addView(content,new LinearLayout.LayoutParams(-1,0,1f));
        pageOverlay=page;
        ((android.widget.FrameLayout)getWindow().getDecorView()).addView(page,new android.widget.FrameLayout.LayoutParams(-1,-1));
    }
    private void closePage(){
        if(pageOverlay!=null){ ((android.view.ViewGroup)pageOverlay.getParent()).removeView(pageOverlay); pageOverlay=null; }
    }
    @Override public void onBackPressed(){ if(pageOverlay!=null){closePage();return;} super.onBackPressed(); }

    // ---- VPN management: profiles, manual form, free catalog, status ----
    private int dp(int v){return Math.round(v*getResources().getDisplayMetrics().density);}
    private EditText field(LinearLayout root,String label,String hint,String value,boolean secret){
        TextView t=new TextView(this); t.setText(label); t.setTextColor(0xFFA7A7B3); t.setTextSize(12);
        t.setPadding(0,dp(12),0,dp(4)); root.addView(t);
        EditText e=new EditText(this); e.setHint(hint); e.setText(value==null?"":value);
        e.setTextColor(0xFFF4F4F5); e.setHintTextColor(0xFF6E6E7A); e.setTextSize(14);
        if(secret) e.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PASSWORD);
        root.addView(e); return e;
    }
    private void showProfiles(){
        List<VpnProfiles.Profile> list=VpnProfiles.list(this);
        if(list.isEmpty()){
            new AlertDialog.Builder(this).setTitle("Profil VPN saya")
                .setMessage("Belum ada profil. Tambah lewat impor .conf/.ovpn atau isi manual.")
                .setPositiveButton("Isi manual",(d,w)->manualForm(null))
                .setNegativeButton("Tutup",null).show(); return;
        }
        String[] labels=new String[list.size()];
        for(int i=0;i<list.size();i++){VpnProfiles.Profile p=list.get(i);
            labels[i]=(p.favorite?"★ ":"")+p.name+" · "+p.protocol+(p.country.isEmpty()?"":" · "+p.country);}
        new AlertDialog.Builder(this).setTitle("Profil VPN saya").setItems(labels,(d,which)->profileActions(list.get(which)))
            .setNegativeButton("Tutup",null).show();
    }
    private void profileActions(VpnProfiles.Profile p){
        String[] items={"Sambungkan","Uji ping server","Edit manual","Duplikat",
            p.favorite?"Hapus dari favorit":"Jadikan favorit","Hapus profil"};
        new AlertDialog.Builder(this).setTitle(p.name+" · "+p.protocol).setItems(items,(d,which)->{
            switch(which){
                case 0: connectProfile(p); break;
                case 1: pingProfile(p); break;
                case 2: manualForm(p); break;
                case 3: { VpnProfiles.Profile c=new VpnProfiles.Profile();
                    c.name=p.name+" (salinan)";c.protocol=p.protocol;c.config=p.config;c.country=p.country;
                    VpnProfiles.upsert(this,c); Toast.makeText(this,"Profil diduplikat",Toast.LENGTH_SHORT).show(); break; }
                case 4: p.favorite=!p.favorite; VpnProfiles.upsert(this,p); showProfiles(); break;
                case 5: VpnProfiles.delete(this,p.id); Toast.makeText(this,"Profil dihapus",Toast.LENGTH_SHORT).show(); break;
            }
        }).show();
    }
    private String endpointOf(VpnProfiles.Profile p){
        for(String line:p.config.split("\n")){
            String t=line.trim();
            if(t.toLowerCase().startsWith("endpoint")) return t.substring(t.indexOf('=')+1).trim();
            if(t.toLowerCase().startsWith("remote ")) return t.substring(7).trim().replace(' ',':');
        }
        return "";
    }
    private void pingProfile(VpnProfiles.Profile p){
        String ep=endpointOf(p);
        if(ep.isEmpty()){Toast.makeText(this,"Endpoint tidak ditemukan di profil",Toast.LENGTH_LONG).show();return;}
        String host=ep; int port=51820;
        int colon=ep.lastIndexOf(':');
        if(colon>0){host=ep.substring(0,colon); try{port=Integer.parseInt(ep.substring(colon+1).trim().split(" ")[0]);}catch(Exception ignored){}}
        final String h=host; final int po=port;
        Toast.makeText(this,"Menguji "+h+"…",Toast.LENGTH_SHORT).show();
        io.execute(()->{
            long start=System.currentTimeMillis(); String result;
            try(Socket sock=new Socket()){ sock.connect(new InetSocketAddress(h,po),4000);
                result=h+":"+po+" menjawab TCP dalam "+(System.currentTimeMillis()-start)+" ms. Catatan: WireGuard UDP bisa tetap jalan walau TCP tertutup.";
            }catch(Exception e){ result=h+":"+po+" tidak menjawab TCP ("+e.getClass().getSimpleName()+"). Server mungkin mati, atau hanya UDP yang terbuka (normal untuk WireGuard)."; }
            String r=result; runOnUiThread(()->new AlertDialog.Builder(this).setTitle("Uji ping").setMessage(r).setPositiveButton("Tutup",null).show());
        });
    }
    private VpnProfiles.Profile pendingProfile;
    private void connectProfile(VpnProfiles.Profile p){
        if("OpenVPN".equals(p.protocol)){
            new AlertDialog.Builder(this).setTitle("OpenVPN")
                .setMessage("Profil OpenVPN tersimpan aman, tetapi mesin OpenVPN belum tertanam di PBrowser 5.0. Untuk sekarang sambungkan profil WireGuard; profil OpenVPN bisa dipakai di aplikasi OpenVPN resmi.")
                .setPositiveButton("Mengerti",null).show(); return;
        }
        pendingProfile=p;
        Intent prepare=VpnService.prepare(this);
        if(prepare!=null) startActivityForResult(prepare,REQ_VPN_PERMISSION);
        else doConnectProfile(p);
    }
    private void doConnectProfile(VpnProfiles.Profile p){
        busy=true; vpnStatus.setText("Menyambungkan…");
        io.execute(()->{
            String error=null;
            try{ VpnManager.get(this).connectConfig(p.name,p.config);
                p.lastUsed=System.currentTimeMillis(); VpnProfiles.upsert(this,p);
                VpnProfiles.history(this,new java.util.Date()+" · tersambung · "+p.name);
            }catch(Exception e){ error=e.getMessage()==null?e.getClass().getSimpleName():e.getMessage();
                VpnProfiles.history(this,new java.util.Date()+" · gagal · "+p.name+" · "+error); }
            String fe=error;
            runOnUiThread(()->{busy=false;refresh();
                Toast.makeText(this,fe==null?"VPN aktif: "+p.name:"Gagal: "+fe,Toast.LENGTH_LONG).show();});
        });
    }
    private void manualForm(VpnProfiles.Profile existing){
        ScrollView scroll=new ScrollView(this);
        LinearLayout root=new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20),dp(8),dp(20),dp(20)); scroll.addView(root);
        TextView head=new TextView(this);
        head.setText("Isi manual konfigurasi VPN. Rahasia tersimpan terenkripsi di HP ini saja, tidak dikirim ke mana pun.");
        head.setTextColor(0xFFA7A7B3); head.setTextSize(13); root.addView(head);
        EditText name=field(root,"Nama profil","mis. Proton Belanda",existing==null?"":existing.name,false);
        TextView pl=new TextView(this); pl.setText("Protokol"); pl.setTextColor(0xFFA7A7B3); pl.setTextSize(12);
        pl.setPadding(0,dp(12),0,dp(4)); root.addView(pl);
        Spinner proto=new Spinner(this);
        proto.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,new String[]{"WireGuard","OpenVPN"}));
        if(existing!=null && "OpenVPN".equals(existing.protocol)) proto.setSelection(1);
        root.addView(proto);
        EditText country=field(root,"Negara (opsional)","Belanda",existing==null?"":existing.country,false);
        // WireGuard fields
        EditText priv=field(root,"WireGuard · Private key","kunci privat dari penyedia",extract(existing,"PrivateKey"),true);
        EditText addr=field(root,"WireGuard · Address","10.2.0.2/32",extract(existing,"Address"),false);
        EditText dns=field(root,"WireGuard · DNS","10.2.0.1",extract(existing,"DNS"),false);
        EditText mtu=field(root,"WireGuard · MTU (opsional)","1280",extract(existing,"MTU"),false);
        EditText pub=field(root,"WireGuard · Public key peer","kunci publik server",extract(existing,"PublicKey"),false);
        EditText psk=field(root,"WireGuard · Preshared key (opsional)","","",true);
        EditText endpoint=field(root,"Server / endpoint","host:51820 atau host",endpointOf(existing==null?new VpnProfiles.Profile():existing),false);
        EditText allowed=field(root,"WireGuard · Allowed IPs","0.0.0.0/0, ::/0","0.0.0.0/0, ::/0",false);
        EditText keep=field(root,"WireGuard · Persistent keepalive (opsional)","25",extract(existing,"PersistentKeepalive"),false);
        // OpenVPN fields
        EditText user=field(root,"OpenVPN · Username","","",false);
        EditText pass=field(root,"OpenVPN · Password","","",true);
        EditText ca=field(root,"OpenVPN · Sertifikat CA / config .ovpn ditempel","<ca>…</ca> atau seluruh isi .ovpn",
            existing!=null&&"OpenVPN".equals(existing.protocol)?existing.config:"",false);
        ca.setMinLines(3);
        CheckBox show=new CheckBox(this); show.setText("Tampilkan rahasia"); show.setTextColor(0xFFF4F4F5);
        show.setOnCheckedChangeListener((b,on)->{
            int type=on?InputType.TYPE_CLASS_TEXT:InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PASSWORD;
            priv.setInputType(type); psk.setInputType(type); pass.setInputType(type);
        });
        root.addView(show);
        Button saveBtn=new Button(this); saveBtn.setText("Simpan profil");
        root.addView(saveBtn);
        showPage(existing==null?"Tambah VPN manual":"Edit profil VPN",scroll);
        saveBtn.setOnClickListener(w->{
                String nm=name.getText().toString().trim();
                if(nm.isEmpty()){Toast.makeText(this,"Nama profil wajib diisi",Toast.LENGTH_LONG).show();return;}
                boolean wg=proto.getSelectedItemPosition()==0;
                VpnProfiles.Profile p=existing==null?new VpnProfiles.Profile():existing;
                p.name=nm; p.country=country.getText().toString().trim();
                p.protocol=wg?"WireGuard":"OpenVPN";
                if(wg){
                    if(priv.getText().toString().trim().isEmpty()||pub.getText().toString().trim().isEmpty()
                        ||endpoint.getText().toString().trim().isEmpty()||addr.getText().toString().trim().isEmpty()){
                        Toast.makeText(this,"WireGuard wajib: private key, public key, endpoint, address",Toast.LENGTH_LONG).show();return;}
                    StringBuilder c=new StringBuilder("[Interface]\n");
                    c.append("PrivateKey = ").append(priv.getText().toString().trim()).append("\n");
                    c.append("Address = ").append(addr.getText().toString().trim()).append("\n");
                    if(!dns.getText().toString().trim().isEmpty())c.append("DNS = ").append(dns.getText().toString().trim()).append("\n");
                    if(!mtu.getText().toString().trim().isEmpty())c.append("MTU = ").append(mtu.getText().toString().trim()).append("\n");
                    c.append("\n[Peer]\nPublicKey = ").append(pub.getText().toString().trim()).append("\n");
                    if(!psk.getText().toString().trim().isEmpty())c.append("PresharedKey = ").append(psk.getText().toString().trim()).append("\n");
                    c.append("Endpoint = ").append(endpoint.getText().toString().trim()).append("\n");
                    c.append("AllowedIPs = ").append(allowed.getText().toString().trim()).append("\n");
                    if(!keep.getText().toString().trim().isEmpty())c.append("PersistentKeepalive = ").append(keep.getText().toString().trim()).append("\n");
                    p.config=c.toString();
                    try{ VpnManager.validate(p.config); }
                    catch(Exception e){ Toast.makeText(this,"Konfigurasi tidak valid: "+e.getMessage(),Toast.LENGTH_LONG).show(); return; }
                } else {
                    String pasted=ca.getText().toString().trim();
                    if(pasted.contains("remote ")||pasted.contains("<ca>")) p.config=pasted;
                    else {
                        if(endpoint.getText().toString().trim().isEmpty()){Toast.makeText(this,"Server OpenVPN wajib diisi",Toast.LENGTH_LONG).show();return;}
                        p.config="client\ndev tun\nproto udp\nremote "+endpoint.getText().toString().trim().replace(':',' ')
                            +" 1194\nresolv-retry infinite\nnobind\npersist-key\npersist-tun\nauth-user-pass\n"
                            +(user.getText().toString().trim().isEmpty()?"":"# username: "+user.getText().toString().trim()+"\n")
                            +(pasted.isEmpty()?"":"<ca>\n"+pasted+"\n</ca>\n");
                    }
                }
                VpnProfiles.upsert(this,p);
                Toast.makeText(this,"Profil tersimpan terenkripsi: "+nm,Toast.LENGTH_LONG).show();
                closePage(); showProfiles();
            });
    }
    private String extract(VpnProfiles.Profile p,String key){
        if(p==null)return "";
        for(String line:p.config.split("\n")){String t=line.trim();
            if(t.toLowerCase().startsWith(key.toLowerCase())&&t.contains("="))
                return t.substring(t.indexOf('=')+1).trim();}
        return "";
    }
    private void showCatalog(){
        String[][] items={
            {"Proton VPN Free — WireGuard (akun gratis sendiri)","https://protonvpn.com/"},
            {"Windscribe Free — 10 GB/bln, config generator berbayar","https://windscribe.com/"},
            {"VPN Gate — server publik akademik, tanpa akun, log dicatat","https://www.vpngate.net/en/"},
            {"PrivadoVPN Free — akun gratis sendiri","https://privadovpn.com/"},
            {"hide.me Free — akun gratis sendiri","https://hide.me/en/"},
            {"Orbot / Tor — gratis open source","https://orbot.app/"}};
        String[] labels=new String[items.length];
        for(int i=0;i<items.length;i++)labels[i]=items[i][0];
        new AlertDialog.Builder(this).setTitle("Katalog VPN gratis (sumber sah)")
            .setMessage("Tidak ada kredensial curian/bocor yang dibundel. Proton: daftar akun gratis, unduh .conf WireGuard (10 negara, 1 perangkat), impor di sini — langsung jalan. VPN Gate: server publik relawan tanpa akun, tetapi log koneksi dicatat dan server bisa mati kapan saja. Windscribe free tidak memberi file config.")
            .setItems(labels,(d,which)->openUrl(items[which][1]))
            .setNegativeButton("Tutup",null).show();
    }
    private void showStatus(){
        VpnManager vm=VpnManager.get(this);
        boolean up=vm.isUp();
        StringBuilder sb=new StringBuilder();
        sb.append(up?"Terhubung":"Tidak terhubung");
        if(vm.activeName()!=null)sb.append(" · ").append(vm.activeName());
        if(up&&vm.connectedSince()>0){
            long sec=(System.currentTimeMillis()-vm.connectedSince())/1000;
            sb.append("\nUptime: ").append(sec/3600).append("j ").append((sec%3600)/60).append("m ").append(sec%60).append("d");
            long bytes=vm.totalBytes();
            if(bytes>=0)sb.append("\nData terpakai sesi: ").append(String.format("%.2f MB",bytes/1048576.0));
        }
        sb.append("\n\nKill switch & split tunneling per aplikasi: belum tertanam (butuh layanan VPN sendiri di luar backend WireGuard). Auto-reconnect: nyalakan ulang dari profil.\n\nRiwayat:\n")
          .append(VpnProfiles.history(this));
        AlertDialog dialog=new AlertDialog.Builder(this).setTitle("Status VPN").setMessage(sb.toString())
            .setPositiveButton("Cek IP publik",(d,w)->checkPublicIp())
            .setNegativeButton("Tutup",null).show();
    }
    private void checkPublicIp(){
        Toast.makeText(this,"Mengecek IP publik…",Toast.LENGTH_SHORT).show();
        io.execute(()->{
            String result;
            try{
                HttpURLConnection c=(HttpURLConnection)new URL("https://ipapi.co/json/").openConnection();
                c.setConnectTimeout(6000); c.setReadTimeout(6000);
                java.io.BufferedReader r=new java.io.BufferedReader(new java.io.InputStreamReader(c.getInputStream(),StandardCharsets.UTF_8));
                StringBuilder sb=new StringBuilder(); String line; while((line=r.readLine())!=null)sb.append(line);
                result=sb.toString();
            }catch(Exception e){ result="Gagal cek IP: "+e.getMessage(); }
            String r=result;
            runOnUiThread(()->new AlertDialog.Builder(this).setTitle("IP publik").setMessage(r).setPositiveButton("Tutup",null).show());
        });
    }

    @Override
    protected void onDestroy() {
        io.shutdownNow();
        super.onDestroy();
    }
}
