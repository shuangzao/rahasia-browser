package com.dadan.rahasia;

import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.webkit.MimeTypeMap;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/** Built-in file manager for downloads: list, open, share, delete, info,
 *  and choose the download folder with the in-app FilePicker library. */
public class DownloadsActivity extends AppCompatActivity {
    private LinearLayout list;
    private TextView dirLabel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_downloads);
        list = findViewById(R.id.downloadList);
        dirLabel = findViewById(R.id.downloadDirLabel);
        ((ImageView) findViewById(R.id.btnBackDownloads)).setColorFilter(0xFFF4F4F5);
        ((ImageView) findViewById(R.id.btnPickFolder)).setColorFilter(0xFF34D399);
        ((ImageView) findViewById(R.id.btnRefreshDownloads)).setColorFilter(0xFFF4F4F5);
        findViewById(R.id.btnBackDownloads).setOnClickListener(v -> finish());
        findViewById(R.id.btnRefreshDownloads).setOnClickListener(v -> refresh());
        findViewById(R.id.btnPickFolder).setOnClickListener(v ->
                FilePickerHelper.pickFolder(this, "Pilih folder unduhan", dir -> {
                    StorageAccess.saveDownloadDir(this, dir);
                    Toast.makeText(this, "Folder unduhan: " + dir.getAbsolutePath(),
                            Toast.LENGTH_LONG).show();
                    refresh();
                }));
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

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private void refresh() {
        File dir = StorageAccess.defaultDownloadDir(this);
        dirLabel.setText(dir.getAbsolutePath());
        list.removeAllViews();

        File[] files = dir.isDirectory() ? dir.listFiles() : null;
        List<File> items = new ArrayList<>();
        if (files != null) {
            for (File f : files) if (f.isFile()) items.add(f);
        }
        items.sort((a, b) -> Long.compare(b.lastModified(), a.lastModified()));

        if (items.isEmpty()) {
            TextView empty = new TextView(this);
            boolean readable = dir.isDirectory() && dir.canRead();
            empty.setText(readable
                    ? "Belum ada file di folder ini. Video yang kamu unduh "
                    + "dari pemutar akan muncul di sini."
                    : "Folder ini belum bisa dibaca. Beri akses penyimpanan "
                    + "agar file manager bisa menampilkan isinya, atau pilih "
                    + "folder aplikasi yang tidak butuh izin.");
            empty.setTextColor(0xFFA7A7B3);
            empty.setTextSize(14);
            empty.setLineSpacing(0, 1.4f);
            list.addView(empty);
            if (!readable) {
                Button grant = new Button(this);
                grant.setText("Beri akses penyimpanan");
                grant.setAllCaps(false);
                grant.setBackgroundResource(R.drawable.btn_primary);
                grant.setTextColor(0xFF04120C);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, dp(52));
                lp.topMargin = dp(16);
                grant.setLayoutParams(lp);
                grant.setOnClickListener(v -> StorageAccess.explainAndChoose(this,
                        "Menampilkan dan mengelola file unduhanmu.",
                        new StorageAccess.Choice() {
                            @Override
                            public void onSharedStorage() {
                                refresh();
                            }

                            @Override
                            public void onAppFolder() {
                                StorageAccess.saveDownloadDir(DownloadsActivity.this,
                                        StorageAccess.appFolder(DownloadsActivity.this));
                                refresh();
                            }
                        }));
                list.addView(grant);
            }
            return;
        }

        for (File file : items) {
            list.addView(fileRow(file));
        }
    }

    private LinearLayout fileRow(File file) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(14), dp(12), dp(6), dp(12));
        card.setBackgroundResource(R.drawable.row_bg);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(8);
        card.setLayoutParams(lp);

        boolean video = isVideo(file.getName());
        ImageView icon = new ImageView(this);
        icon.setLayoutParams(new LinearLayout.LayoutParams(dp(40), dp(40)));
        icon.setBackgroundResource(video
                ? R.drawable.icon_tile_accent : R.drawable.icon_tile);
        icon.setPadding(dp(9), dp(9), dp(9), dp(9));
        icon.setImageResource(video ? R.drawable.ic_film : R.drawable.ic_file);
        icon.setColorFilter(video ? 0xFF34D399 : 0xFFA7A7B3);
        card.addView(icon);

        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        tp.leftMargin = dp(12);
        texts.setLayoutParams(tp);
        TextView name = new TextView(this);
        name.setText(file.getName());
        name.setTextColor(0xFFF4F4F5);
        name.setTextSize(15);
        name.setTypeface(null, android.graphics.Typeface.BOLD);
        name.setMaxLines(2);
        name.setEllipsize(android.text.TextUtils.TruncateAt.END);
        TextView meta = new TextView(this);
        meta.setText(sizeLabel(file.length()) + " \u00b7 "
                + new SimpleDateFormat("d MMM yyyy HH:mm", new Locale("id", "ID"))
                .format(new Date(file.lastModified())));
        meta.setTextColor(0xFFA7A7B3);
        meta.setTextSize(12);
        meta.setPadding(0, dp(2), 0, 0);
        texts.addView(name);
        texts.addView(meta);
        card.addView(texts);

        card.addView(actionIcon(R.drawable.ic_share_2, "Bagikan",
                v -> shareFile(file)));
        card.addView(actionIcon(R.drawable.ic_info, "Info file",
                v -> showInfo(file)));
        card.addView(actionIcon(R.drawable.ic_trash_2, "Hapus",
                v -> confirmDelete(file)));
        card.setOnClickListener(v -> openFile(file));
        return card;
    }

    private ImageView actionIcon(int res, String desc,
                                 android.view.View.OnClickListener listener) {
        ImageView icon = new ImageView(this);
        icon.setImageResource(res);
        icon.setColorFilter(res == R.drawable.ic_trash_2 ? 0xFFF87171 : 0xFFA7A7B3);
        icon.setPadding(dp(11), dp(11), dp(11), dp(11));
        icon.setLayoutParams(new LinearLayout.LayoutParams(dp(44), dp(44)));
        icon.setContentDescription(desc);
        icon.setBackgroundResource(R.drawable.row_ripple);
        icon.setOnClickListener(listener);
        return icon;
    }

    private boolean isVideo(String name) {
        String n = name.toLowerCase(Locale.US);
        return n.endsWith(".mp4") || n.endsWith(".webm") || n.endsWith(".mov")
                || n.endsWith(".m4v") || n.endsWith(".mkv");
    }

    private String mimeOf(File file) {
        String name = file.getName();
        int dot = name.lastIndexOf('.');
        if (dot >= 0) {
            String mime = MimeTypeMap.getSingleton().getMimeTypeFromExtension(
                    name.substring(dot + 1).toLowerCase(Locale.US));
            if (mime != null) return mime;
        }
        return "*/*";
    }

    private Uri uriOf(File file) {
        return FileProvider.getUriForFile(this,
                getPackageName() + ".fileprovider", file);
    }

    private void openFile(File file) {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setDataAndType(uriOf(file), mimeOf(file));
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, "Tidak ada aplikasi untuk membuka file ini",
                    Toast.LENGTH_LONG).show();
        }
    }

    private void shareFile(File file) {
        try {
            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType(mimeOf(file));
            intent.putExtra(Intent.EXTRA_STREAM, uriOf(file));
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(Intent.createChooser(intent, "Bagikan " + file.getName()));
        } catch (Exception e) {
            Toast.makeText(this, "Gagal membagikan file", Toast.LENGTH_LONG).show();
        }
    }

    private void showInfo(File file) {
        new AlertDialog.Builder(this)
                .setTitle(file.getName())
                .setMessage("Ukuran: " + sizeLabel(file.length())
                        + "\nJenis: " + mimeOf(file)
                        + "\nDiubah: " + new SimpleDateFormat(
                        "d MMMM yyyy HH:mm", new Locale("id", "ID"))
                        .format(new Date(file.lastModified()))
                        + "\nLokasi: " + file.getAbsolutePath())
                .setPositiveButton("Tutup", null)
                .show();
    }

    private void confirmDelete(File file) {
        new AlertDialog.Builder(this)
                .setTitle("Hapus file?")
                .setMessage(file.getName() + " (" + sizeLabel(file.length())
                        + ") akan dihapus permanen.")
                .setPositiveButton("Hapus", (d, w) -> {
                    boolean ok = file.delete();
                    Toast.makeText(this, ok ? "File dihapus" : "Gagal menghapus file",
                            Toast.LENGTH_SHORT).show();
                    refresh();
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    static String sizeLabel(long bytes) {
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1024 * 1024) {
            return String.format(Locale.US, "%.0f KB", bytes / 1024.0);
        }
        if (bytes < 1024L * 1024 * 1024) {
            return String.format(Locale.US, "%.1f MB", bytes / 1048576.0);
        }
        return String.format(Locale.US, "%.2f GB", bytes / 1073741824.0);
    }
}
