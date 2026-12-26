package com.dadan.rahasia;

import android.app.Activity;
import android.app.AlertDialog;
import android.widget.Toast;

import com.developer.filepicker.model.DialogConfigs;
import com.developer.filepicker.model.DialogProperties;
import com.developer.filepicker.view.FilePickerDialog;

import java.io.File;

/**
 * In-app file manager picker using the open-source TutorialsAndroid
 * FilePicker library (Apache-2.0, Maven Central
 * io.github.tutorialsandroid:filepicker), themed to this app's black +
 * mint design. Replaces the Android system file picker everywhere.
 */
final class FilePickerHelper {
    interface Listener {
        void onPicked(File file);
    }

    private FilePickerHelper() {
    }

    static void pickFile(Activity activity, String title, String[] extensions,
                         Listener listener) {
        StorageAccess.explainAndChoose(activity,
                "Pilih file dari penyimpanan HP kamu.",
                new StorageAccess.Choice() {
                    @Override
                    public void onSharedStorage() {
                        show(activity, title, DialogConfigs.FILE_SELECT, extensions,
                                StorageAccess.sharedRoot(), listener);
                    }

                    @Override
                    public void onAppFolder() {
                        show(activity, title, DialogConfigs.FILE_SELECT, extensions,
                                StorageAccess.appFolder(activity), listener);
                    }
                });
    }

    static void pickFolder(Activity activity, String title, Listener listener) {
        StorageAccess.explainAndChoose(activity,
                "Pilih folder tujuan unduhan.",
                new StorageAccess.Choice() {
                    @Override
                    public void onSharedStorage() {
                        show(activity, title, DialogConfigs.DIR_SELECT, null,
                                StorageAccess.sharedRoot(), listener);
                    }

                    @Override
                    public void onAppFolder() {
                        show(activity, title, DialogConfigs.DIR_SELECT, null,
                                StorageAccess.appFolder(activity), listener);
                    }
                });
    }

    private static void show(Activity activity, String title, int selectionType,
                             String[] extensions, File root, Listener listener) {
        show(activity, title, selectionType, extensions, root, listener, true);
    }

    private static void show(Activity activity, String title, int selectionType,
                             String[] extensions, File root, Listener listener,
                             boolean allowFallback) {
        if (activity.isFinishing()) return;
        try {
            File start = root;
            if (start == null || !start.exists()) {
                if (start != null) start.mkdirs();
            }
            if (start == null || !start.isDirectory() || !start.canRead()) {
                throw new IllegalStateException(
                        "Folder awal tidak bisa dibaca: "
                                + (start == null ? "-" : start.getAbsolutePath()));
            }
            DialogProperties properties = new DialogProperties();
            properties.selection_mode = DialogConfigs.SINGLE_MODE;
            properties.selection_type = selectionType;
            properties.root = start;
            properties.offset = start;
            properties.error_dir = start;
            properties.extensions = normalize(extensions);
            properties.show_hidden_files = false;

            // Pass the Activity itself, not a ContextThemeWrapper: the
            // library casts its context to Activity for permission checks,
            // and a wrapper made the dialog fail before it ever opened.
            // The window background/buttons are tinted after show() so it
            // still matches the black + mint design.
            FilePickerDialog dialog = new FilePickerDialog(activity, properties);
            dialog.setTitle(title);
            dialog.setPositiveBtnName("Pilih");
            dialog.setNegativeBtnName("Batal");
            dialog.setDialogSelectionListener(files -> {
                if (files != null && files.length > 0 && files[0] != null) {
                    listener.onPicked(new File(files[0]));
                }
            });
            dialog.show();
            if (dialog.getWindow() != null) {
                dialog.getWindow().setBackgroundDrawableResource(R.drawable.dialog_bg);
            }
            android.widget.Button positive =
                    dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            if (positive != null) positive.setTextColor(0xFF34D399);
            android.widget.Button negative =
                    dialog.getButton(AlertDialog.BUTTON_NEGATIVE);
            if (negative != null) negative.setTextColor(0xFFA7A7B3);
        } catch (Exception e) {
            String detail = e.getMessage() == null
                    ? e.getClass().getSimpleName() : e.getMessage();
            File appFolder = StorageAccess.appFolder(activity);
            boolean canFallback = allowFallback && root != null
                    && !appFolder.getAbsolutePath().equals(root.getAbsolutePath());
            try {
                AlertDialog.Builder builder = new AlertDialog.Builder(activity)
                        .setTitle("File manager gagal dibuka")
                        .setMessage("Penyebab: " + detail
                                + (canFallback
                                ? "\n\nKamu bisa membuka folder khusus aplikasi "
                                + "ini saja, tanpa izin penyimpanan."
                                : "\n\nCoba lagi, atau periksa izin penyimpanan "
                                + "di Pengaturan Android."))
                        .setNegativeButton("Tutup", null);
                if (canFallback) {
                    builder.setPositiveButton("Folder aplikasi saja", (d, w) ->
                            show(activity, title, selectionType, extensions,
                                    appFolder, listener, false));
                }
                builder.show();
            } catch (Exception e2) {
                Toast.makeText(activity,
                        "File manager gagal dibuka: " + detail,
                        Toast.LENGTH_LONG).show();
                if (canFallback) {
                    show(activity, title, selectionType, extensions,
                            appFolder, listener, false);
                }
            }
        }
    }

    /** The library matches bare extensions ("conf"), not ".conf". */
    private static String[] normalize(String[] extensions) {
        if (extensions == null) return null;
        String[] out = new String[extensions.length];
        for (int i = 0; i < extensions.length; i++) {
            String ext = extensions[i] == null ? "" : extensions[i].trim();
            out[i] = ext.startsWith(".") ? ext.substring(1) : ext;
        }
        return out;
    }
}
