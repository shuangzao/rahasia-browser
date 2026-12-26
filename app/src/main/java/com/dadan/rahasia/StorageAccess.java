package com.dadan.rahasia;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.Settings;
import android.widget.Toast;

import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.io.File;

/**
 * Storage access for the built-in file manager, asked only when needed
 * and always explained first. Android 11+ path-based browsing of shared
 * storage needs "All files access"; without it the app falls back to its
 * own app folder, which needs no permission at all.
 */
final class StorageAccess {
    static final int REQ_STORAGE = 61;

    private StorageAccess() {
    }

    static boolean hasSharedAccess(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            return Environment.isExternalStorageManager();
        }
        return ContextCompat.checkSelfPermission(context,
                Manifest.permission.READ_EXTERNAL_STORAGE)
                == PackageManager.PERMISSION_GRANTED;
    }

    static File sharedRoot() {
        return Environment.getExternalStorageDirectory();
    }

    static File appFolder(Context context) {
        File dir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS);
        if (dir == null) dir = new File(context.getFilesDir(), "Download");
        if (!dir.exists()) dir.mkdirs();
        return dir;
    }

    static File defaultDownloadDir(Context context) {
        String saved = context.getSharedPreferences("rahasia", Context.MODE_PRIVATE)
                .getString("download_dir", null);
        if (saved != null && !saved.isEmpty()) return new File(saved);
        return new File(Environment.getExternalStorageDirectory(),
                Environment.DIRECTORY_DOWNLOADS);
    }

    static void saveDownloadDir(Context context, File dir) {
        context.getSharedPreferences("rahasia", Context.MODE_PRIVATE)
                .edit().putString("download_dir", dir.getAbsolutePath()).apply();
    }

    interface Choice {
        void onSharedStorage();
        void onAppFolder();
    }

    /** Explain first, then let the user choose. Never silently demand
     *  broad access. */
    static void explainAndChoose(Activity activity, String purpose, Choice choice) {
        if (hasSharedAccess(activity)) {
            choice.onSharedStorage();
            return;
        }
        String message = purpose + "\n\n"
                + (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R
                ? "Untuk menjelajah folder penyimpanan bersama (Download, "
                + "Dokumen, dll.) Android mewajibkan izin \"Akses semua file\". "
                + "Izin ini hanya dipakai file manager di aplikasi ini dan "
                + "bisa dicabut kapan saja di Pengaturan Android.\n\n"
                + "Tanpa izin itu, kamu tetap bisa memakai folder khusus "
                + "aplikasi ini (tanpa izin apa pun)."
                : "Untuk membaca file di penyimpanan bersama, Android "
                + "membutuhkan izin penyimpanan. Tanpa izin itu, kamu tetap "
                + "bisa memakai folder khusus aplikasi ini.");
        new AlertDialog.Builder(activity)
                .setTitle("Izin penyimpanan")
                .setMessage(message)
                .setPositiveButton("Beri akses", (d, w) -> requestAccess(activity))
                .setNeutralButton("Folder aplikasi saja", (d, w) -> choice.onAppFolder())
                .setNegativeButton("Batal", null)
                .show();
    }

    static void requestAccess(Activity activity) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            try {
                Intent intent = new Intent(
                        Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,
                        Uri.parse("package:" + activity.getPackageName()));
                activity.startActivity(intent);
            } catch (Exception e) {
                try {
                    activity.startActivity(new Intent(
                            Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION));
                } catch (Exception e2) {
                    Toast.makeText(activity,
                            "Buka Pengaturan > Aplikasi > Rahasia Browser > "
                                    + "Izin > Akses semua file",
                            Toast.LENGTH_LONG).show();
                }
            }
            Toast.makeText(activity,
                    "Nyalakan \"Akses semua file\", lalu kembali ke sini",
                    Toast.LENGTH_LONG).show();
        } else {
            ActivityCompat.requestPermissions(activity,
                    new String[]{Manifest.permission.READ_EXTERNAL_STORAGE,
                            Manifest.permission.WRITE_EXTERNAL_STORAGE},
                    REQ_STORAGE);
        }
    }
}
