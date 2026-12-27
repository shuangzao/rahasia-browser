package com.dadan.rahasia;

import android.content.Context;

import com.wireguard.android.backend.Backend;
import com.wireguard.android.backend.GoBackend;
import com.wireguard.android.backend.Tunnel;
import com.wireguard.config.Config;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;

/**
 * Single WireGuard tunnel backed by the official open-source
 * com.wireguard.android:tunnel library. The imported .conf text is kept in
 * app-private internal storage only; no server or credential is bundled.
 */
public final class VpnManager implements Tunnel {
    private static VpnManager instance;

    private final Context appContext;
    private final Backend backend;
    private volatile State lastState = State.DOWN;
    private volatile long connectedSince = 0;
    private volatile String activeName = null;

    private VpnManager(Context context) {
        appContext = context.getApplicationContext();
        backend = new GoBackend(appContext);
    }

    public static synchronized VpnManager get(Context context) {
        if (instance == null) instance = new VpnManager(context);
        return instance;
    }

    @Override
    public String getName() {
        return "rahasia";
    }

    @Override
    public void onStateChange(State newState) {
        lastState = newState;
    }

    public boolean isUp() {
        try {
            return backend.getState(this) == State.UP;
        } catch (Exception e) {
            return lastState == State.UP;
        }
    }

    private File configFile() {
        return new File(appContext.getFilesDir(), "wireguard.conf");
    }

    private File nameFile() {
        return new File(appContext.getFilesDir(), "wireguard-name.txt");
    }

    public boolean hasConfig() {
        return configFile().isFile() && configFile().length() > 0;
    }

    public String configDisplayName() {
        try (FileInputStream in = new FileInputStream(nameFile())) {
            byte[] buf = new byte[(int) nameFile().length()];
            int read = in.read(buf);
            if (read > 0) return new String(buf, 0, read, StandardCharsets.UTF_8).trim();
        } catch (Exception ignored) {
        }
        return hasConfig() ? "wireguard.conf" : null;
    }

    /** Validates the config with the WireGuard parser, then stores it privately. */
    public void saveConfig(String displayName, String configText) throws Exception {
        parse(configText); // throws on invalid config, nothing is stored then
        try (FileOutputStream out = new FileOutputStream(configFile())) {
            out.write(configText.getBytes(StandardCharsets.UTF_8));
        }
        try (FileOutputStream out = new FileOutputStream(nameFile())) {
            out.write((displayName == null ? "wireguard.conf" : displayName)
                    .getBytes(StandardCharsets.UTF_8));
        }
    }

    public void deleteConfig() {
        //noinspection ResultOfMethodCallIgnored
        configFile().delete();
        //noinspection ResultOfMethodCallIgnored
        nameFile().delete();
    }

    private Config parse(String text) throws Exception {
        try (BufferedReader reader = new BufferedReader(new StringReader(text))) {
            return Config.parse(reader);
        }
    }

    private Config loadConfig() throws Exception {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                new FileInputStream(configFile()), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) sb.append(line).append('\n');
        }
        return parse(sb.toString());
    }

    /** Blocking; call from a background thread. */
    public void setUp(boolean up) throws Exception {
        if (up) {
            backend.setState(this, State.UP, loadConfig());
            connectedSince = System.currentTimeMillis();
        } else {
            backend.setState(this, State.DOWN, null);
            connectedSince = 0; activeName = null;
        }
        lastState = up ? State.UP : State.DOWN;
    }
    public void connectConfig(String name, String configText) throws Exception {
        backend.setState(this, State.UP, parse(configText));
        connectedSince = System.currentTimeMillis();
        activeName = name;
        lastState = State.UP;
    }
    public long connectedSince(){ return connectedSince; }
    public String activeName(){ return activeName; }
    /** total rx+tx bytes, or -1 */
    public long totalBytes(){
        try{ com.wireguard.android.backend.Statistics st=backend.getStatistics(this);
            long total=0; for(com.wireguard.crypto.Key k: st.peers()){ total+=st.peer(k).getRxBytes()+st.peer(k).getTxBytes(); }
            return total;
        }catch(Exception e){ return -1; }
    }
    public static void validate(String configText) throws Exception {
        try(BufferedReader r=new BufferedReader(new StringReader(configText))){ Config.parse(r); }
    }
}
