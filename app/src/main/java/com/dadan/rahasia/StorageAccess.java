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
import java.lang.ref.WeakReference;

/**
 * Storage access for the built-in file manager, asked only when needed
 * and always explained first. Android 11+ path-based browsing of shared
 * storage needs "All files access"; without it the app falls back to its
 * own app folder, which needs no permission at all.
 */
final class StorageAccess {
    static final int REQ_STORAGE = 61;

    // The action the user tapped before being sent to Android Settings /
    // the runtime-permission prompt. Without keeping it, returning from
    // Settings left the file manager silently unopened (v4.0 bug).
    private static WeakReference<Activity> pendingActivity;
    private static Choice pendingChoice;
    private static boolean awaitingSettings;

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
     *  broad access. The chosen action is kept pending while the user is
     *  in Android Settings / the permission prompt and is resumed by
     *  {@link #resumePending(Activity)} /
     *  {@link #handlePermissionResult(Activity, int, int[])}. */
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
                + "Setelah kamu menyalakannya dan kembali ke sini, file "
                + "manager langsung terbuka sendiri.\n\n"
                + "Tanpa izin itu, kamu tetap bisa memakai folder khusus "
                + "aplikasi ini (tanpa izin apa pun)."
                : "Untuk membaca file di penyimpanan bersama, Android "
                + "membutuhkan izin penyimpanan. Setelah izin diberikan, "
                + "file manager langsung terbuka sendiri. Tanpa izin itu, "
                + "kamu tetap bisa memakai folder khusus aplikasi ini.");
        try {
            new AlertDialog.Builder(activity)
                    .setTitle("Izin penyimpanan")
                    .setMessage(message)
                    .setPositiveButton("Beri akses", (d, w) -> {
                        pendingActivity = new WeakReference<>(activity);
                        pendingChoice = choice;
                        if (!requestAccess(activity)) {
                            clearPending();
                            showDenied(activity, choice,
                                    "Pengaturan izin tidak bisa dibuka otomatis "
                                    + "di HP ini.");
                        }
                    })
                    .setNeutralButton("Folder aplikasi saja", (d, w) -> choice.onAppFolder())
                    .setNegativeButton("Batal", null)
                    .show();
        } catch (Exception e) {
            Toast.makeText(activity,
                    "Dialog izin gagal dibuka, memakai folder aplikasi",
                    Toast.LENGTH_LONG).show();
            choice.onAppFolder();
        }
    }

    private static void clearPending() {
        pendingActivity = null;
        pendingChoice = null;
        awaitingSettings = false;
    }

    /** Call from onResume(): if the user just came back from the
     *  "All files access" Settings screen, continue the tapped action. */
    static void resumePending(Activity activity) {
        if (!awaitingSettings || pendingChoice == null) return;
        Activity owner = pendingActivity == null ? null : pendingActivity.get();
        if (owner != null && owner != activity) return;
        Choice choice = pendingChoice;
        clearPending();
        if (activity.isFinishing()) return;
        if (hasSharedAccess(activity)) {
            Toast.makeText(activity, "Akses diberikan, membuka file manager…",
                    Toast.LENGTH_SHORT).show();
            choice.onSharedStorage();
        } else {
            showDenied(activity, choice,
                    "Izin \"Akses semua file\" belum dinyalakan.");
        }
    }

    /** Call from onRequestPermissionsResult() (Android 10 and below). */
    static boolean handlePermissionResult(Activity activity, int requestCode,
                                          int[] grantResults) {
        if (requestCode != REQ_STORAGE) return false;
        Choice choice = pendingChoice;
        clearPending();
        if (choice == null || activity.isFinishing()) return true;
        boolean granted = grantResults.length > 0
                && grantResults[0] == PackageManager.PERMISSION_GRANTED;
        if (granted || hasSharedAccess(activity)) {
            choice.onSharedStorage();
        } else {
            showDenied(activity, choice, "Izin penyimpanan ditolak.");
        }
        return true;
    }

    private static void showDenied(Activity activity, Choice choice, String reason) {
        if (activity.isFinishing()) return;
        try {
            new AlertDialog.Builder(activity)
                    .setTitle("File manager belum bisa dibuka")
                    .setMessage(reason + "\n\nKamu bisa mencoba lagi memberi "
                            + "akses, atau langsung memakai folder khusus "
                            + "aplikasi ini tanpa izin apa pun.")
                    .setPositiveButton("Coba lagi", (d, w) -> {
                        pendingActivity = new WeakReference<>(activity);
                        pendingChoice = choice;
                        if (!requestAccess(activity)) {
                            clearPending();
                            Toast.makeText(activity,
                                    "Buka Pengaturan > Aplikasi > Rahasia Browser > "
                                            + "Izin > Akses semua file, lalu kembali",
                                    Toast.LENGTH_LONG).show();
                        }
                    })
                    .setNeutralButton("Folder aplikasi saja", (d, w) -> choice.onAppFolder())
                    .setNegativeButton("Batal", null)
                    .show();
        } catch (Exception e) {
            Toast.makeText(activity, reason + " Memakai folder aplikasi.",
                    Toast.LENGTH_LONG).show();
            choice.onAppFolder();
        }
    }

    /** @return true when Settings / the permission prompt was opened. */
    static boolean requestAccess(Activity activity) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            awaitingSettings = true;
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
                    awaitingSettings = false;
                    return false;
                }
            }
            Toast.makeText(activity,
                    "Nyalakan \"Akses semua file\", lalu kembali ke sini — "
                            + "file manager akan terbuka sendiri",
                    Toast.LENGTH_LONG).show();
            return true;
        }
        try {
            ActivityCompat.requestPermissions(activity,
                    new String[]{Manifest.permission.READ_EXTERNAL_STORAGE,
                            Manifest.permission.WRITE_EXTERNAL_STORAGE},
                    REQ_STORAGE);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
