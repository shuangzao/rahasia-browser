package com.dadan.rahasia;

import android.Manifest;
import android.app.Activity;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;
import android.webkit.CookieManager;
import android.widget.Toast;

import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

/** Downloads a direct video file (MP4/WebM/MOV) into the folder chosen in
 *  the built-in file manager, with a progress notification. HLS/DASH are
 *  segment streams and are play-only, stated honestly. */
final class VideoDownloader {
    private static final ExecutorService IO = Executors.newCachedThreadPool();
    private static final AtomicInteger NEXT_ID = new AtomicInteger(7000);
    private static final String CHANNEL = "unduhan";

    private VideoDownloader() {
    }

    static void download(Context context, VideoItem item, String userAgent) {
        if (item.isStream()) {
            Toast.makeText(context,
                    "Video " + item.type + " adalah streaming segmen, "
                            + "tidak bisa diunduh sebagai satu file. Putar saja di pemutar bawaan.",
                    Toast.LENGTH_LONG).show();
            return;
        }
        if (Build.VERSION.SDK_INT >= 33 && context instanceof Activity
                && ContextCompat.checkSelfPermission(context,
                Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions((Activity) context,
                    new String[]{Manifest.permission.POST_NOTIFICATIONS}, 62);
        }
        File dir = StorageAccess.defaultDownloadDir(context);
        String name = fileName(item);
        Toast.makeText(context, "Mengunduh " + name + " ke " + dir.getAbsolutePath(),
                Toast.LENGTH_LONG).show();
        int notifId = NEXT_ID.incrementAndGet();
        IO.execute(() -> downloadNow(context.getApplicationContext(), item,
                userAgent, dir, name, notifId));
    }

    private static void downloadNow(Context context, VideoItem item, String userAgent,
                                    File dir, String name, int notifId) {
        NotificationManager manager = (NotificationManager)
                context.getSystemService(Context.NOTIFICATION_SERVICE);
        ensureChannel(manager);
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL)
                .setSmallIcon(R.drawable.ic_download)
                .setContentTitle(name)
                .setContentText("Mengunduh video…")
                .setOngoing(true)
                .setOnlyAlertOnce(true);
        notify(manager, notifId, builder);

        File target = uniqueFile(dir, name);
        HttpURLConnection conn = null;
        try {
            if (!dir.exists() && !dir.mkdirs()) {
                throw new IllegalStateException(
                        "Folder tujuan tidak bisa dibuat/ditulis. Beri akses "
                                + "penyimpanan di menu Unduhan & file, atau pilih "
                                + "folder aplikasi.");
            }
            conn = (HttpURLConnection) new URL(item.url).openConnection();
            conn.setConnectTimeout(15000);
            conn.setReadTimeout(30000);
            conn.setInstanceFollowRedirects(true);
            if (userAgent != null && !userAgent.isEmpty()) {
                conn.setRequestProperty("User-Agent", userAgent);
            }
            if (item.pageUrl != null && !item.pageUrl.isEmpty()) {
                conn.setRequestProperty("Referer", item.pageUrl);
            }
            String cookie = CookieManager.getInstance().getCookie(item.url);
            if (cookie != null && !cookie.isEmpty()) {
                conn.setRequestProperty("Cookie", cookie);
            }
            int code = conn.getResponseCode();
            if (code < 200 || code >= 300) {
                throw new IllegalStateException("Server menjawab HTTP " + code);
            }
            long total = conn.getContentLengthLong();
            long done = 0;
            int lastPercent = -1;
            try (InputStream in = conn.getInputStream();
                 FileOutputStream out = new FileOutputStream(target)) {
                byte[] buf = new byte[65536];
                int n;
                while ((n = in.read(buf)) > 0) {
                    out.write(buf, 0, n);
                    done += n;
                    if (total > 0) {
                        int percent = (int) (100 * done / total);
                        if (percent != lastPercent) {
                            lastPercent = percent;
                            builder.setProgress(100, percent, false)
                                    .setContentText("Mengunduh… " + percent + "% ("
                                            + DownloadsActivity.sizeLabel(done) + ")");
                            notify(manager, notifId, builder);
                        }
                    }
                }
            }
            builder.setOngoing(false)
                    .setProgress(0, 0, false)
                    .setContentText("Selesai · " + DownloadsActivity.sizeLabel(done)
                            + " · buka di menu Unduhan & file")
                    .setAutoCancel(true);
            notify(manager, notifId, builder);
            toast(context, "Unduhan selesai: " + target.getName());
        } catch (Exception e) {
            if (target.exists()) target.delete();
            String message = e.getMessage() == null
                    ? e.getClass().getSimpleName() : e.getMessage();
            builder.setOngoing(false)
                    .setProgress(0, 0, false)
                    .setContentText("Gagal: " + message)
                    .setAutoCancel(true);
            notify(manager, notifId, builder);
            toast(context, "Unduhan gagal: " + message);
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    private static void ensureChannel(NotificationManager manager) {
        if (manager == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return;
        if (manager.getNotificationChannel(CHANNEL) == null) {
            manager.createNotificationChannel(new NotificationChannel(
                    CHANNEL, "Unduhan", NotificationManager.IMPORTANCE_LOW));
        }
    }

    private static void notify(NotificationManager manager, int id,
                               NotificationCompat.Builder builder) {
        if (manager != null) {
            try {
                manager.notify(id, builder.build());
            } catch (Exception ignored) {
            }
        }
    }

    private static void toast(Context context, String message) {
        new android.os.Handler(android.os.Looper.getMainLooper()).post(() ->
                Toast.makeText(context, message, Toast.LENGTH_LONG).show());
    }

    private static File uniqueFile(File dir, String name) {
        File target = new File(dir, name);
        if (!target.exists()) return target;
        int dot = name.lastIndexOf('.');
        String base = dot > 0 ? name.substring(0, dot) : name;
        String ext = dot > 0 ? name.substring(dot) : "";
        for (int i = 1; i < 1000; i++) {
            target = new File(dir, base + " (" + i + ")" + ext);
            if (!target.exists()) return target;
        }
        return target;
    }

    private static String fileName(VideoItem item) {
        String base = null;
        String segment = android.net.Uri.parse(item.url).getLastPathSegment();
        if (segment != null && segment.contains(".")) {
            base = segment.substring(0, segment.lastIndexOf('.'));
        }
        if (base == null || base.trim().isEmpty()) {
            base = item.pageTitle != null && !item.pageTitle.trim().isEmpty()
                    ? item.pageTitle : "video";
        }
        base = base.replaceAll("[\\\\/:*?\"<>|]", " ").trim();
        if (base.length() > 60) base = base.substring(0, 60).trim();
        if (base.isEmpty()) base = "video";
        return base + "." + item.extension();
    }
}
