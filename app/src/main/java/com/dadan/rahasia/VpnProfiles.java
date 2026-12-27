package com.dadan.rahasia;

import android.content.Context;
import android.content.SharedPreferences;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.Base64;

import org.json.JSONArray;
import org.json.JSONObject;

import java.nio.charset.StandardCharsets;
import java.security.KeyStore;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

/** VPN profiles encrypted at rest with an Android Keystore AES-GCM key. */
final class VpnProfiles {
    static final class Profile {
        String id = UUID.randomUUID().toString();
        String name = "", protocol = "WireGuard", config = "", country = "";
        boolean favorite;
        long lastUsed;
    }
    private VpnProfiles() {}
    private static SharedPreferences prefs(Context c){return c.getSharedPreferences("rahasia",Context.MODE_PRIVATE);}

    private static SecretKey key() throws Exception {
        KeyStore ks=KeyStore.getInstance("AndroidKeyStore"); ks.load(null);
        if(ks.containsAlias("pbrowser_vpn")) return (SecretKey)ks.getKey("pbrowser_vpn",null);
        KeyGenerator g=KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES,"AndroidKeyStore");
        g.init(new KeyGenParameterSpec.Builder("pbrowser_vpn",
            KeyProperties.PURPOSE_ENCRYPT|KeyProperties.PURPOSE_DECRYPT)
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE).build());
        return g.generateKey();
    }
    private static String encrypt(String plain) throws Exception {
        Cipher c=Cipher.getInstance("AES/GCM/NoPadding"); c.init(Cipher.ENCRYPT_MODE,key());
        byte[] iv=c.getIV(), out=c.doFinal(plain.getBytes(StandardCharsets.UTF_8));
        return Base64.encodeToString(iv,Base64.NO_WRAP)+":"+Base64.encodeToString(out,Base64.NO_WRAP);
    }
    private static String decrypt(String stored) throws Exception {
        String[] parts=stored.split(":",2);
        Cipher c=Cipher.getInstance("AES/GCM/NoPadding");
        c.init(Cipher.DECRYPT_MODE,key(),new GCMParameterSpec(128,Base64.decode(parts[0],Base64.NO_WRAP)));
        return new String(c.doFinal(Base64.decode(parts[1],Base64.NO_WRAP)),StandardCharsets.UTF_8);
    }
    static List<Profile> list(Context ctx){
        List<Profile> out=new ArrayList<>();
        String stored=SafePrefs.getString(ctx, "vpn_profiles_enc", "");
        if(stored.isEmpty()) return out;
        try{
            JSONArray a=new JSONArray(decrypt(stored));
            for(int i=0;i<a.length();i++){JSONObject o=a.getJSONObject(i);Profile p=new Profile();
                p.id=o.optString("id",p.id);p.name=o.optString("name");p.protocol=o.optString("protocol","WireGuard");
                p.config=o.optString("config");p.country=o.optString("country");
                p.favorite=o.optBoolean("fav");p.lastUsed=o.optLong("last");out.add(p);}
        }catch(Exception ignored){}
        out.sort((x,y)-> x.favorite!=y.favorite ? (x.favorite?-1:1) : Long.compare(y.lastUsed,x.lastUsed));
        return out;
    }
    static void saveAll(Context ctx,List<Profile> list){
        try{
            JSONArray a=new JSONArray();
            for(Profile p:list) a.put(new JSONObject().put("id",p.id).put("name",p.name)
                .put("protocol",p.protocol).put("config",p.config).put("country",p.country)
                .put("fav",p.favorite).put("last",p.lastUsed));
            prefs(ctx).edit().putString("vpn_profiles_enc",encrypt(a.toString())).apply();
        }catch(Exception e){ throw new RuntimeException("Gagal menyimpan profil terenkripsi",e); }
    }
    static void upsert(Context ctx,Profile p){
        List<Profile> list=list(ctx);
        boolean found=false;
        for(int i=0;i<list.size();i++) if(list.get(i).id.equals(p.id)){list.set(i,p);found=true;break;}
        if(!found)list.add(0,p);
        saveAll(ctx,list);
    }
    static void delete(Context ctx,String id){
        List<Profile> list=list(ctx); list.removeIf(p->p.id.equals(id)); saveAll(ctx,list);
    }
    static void history(Context ctx,String entry){
        String h=SafePrefs.getString(ctx, "vpn_history", "");
        prefs(ctx).edit().putString("vpn_history",(entry+"\n"+h).substring(0,Math.min(4000,entry.length()+1+h.length()))).apply();
    }
    static String history(Context ctx){return SafePrefs.getString(ctx, "vpn_history", "Belum ada riwayat koneksi.");}
}
