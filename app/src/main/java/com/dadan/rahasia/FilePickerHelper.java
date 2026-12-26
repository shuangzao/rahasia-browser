package com.dadan.rahasia;

import android.app.Activity;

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
        DialogProperties properties = new DialogProperties();
        properties.selection_mode = DialogConfigs.SINGLE_MODE;
        properties.selection_type = selectionType;
        properties.root = root;
        properties.offset = root;
        properties.error_dir = root;
        properties.extensions = extensions;
        properties.show_hidden_files = false;

        // 9.2.5 has no theme constructor; wrap the context so the dialog
        // inherits this app's black + mint theme.
        android.content.Context themed = new android.view.ContextThemeWrapper(
                activity, R.style.Theme_Rahasia_FilePicker);
        FilePickerDialog dialog = new FilePickerDialog(themed, properties);
        dialog.setTitle(title);
        dialog.setPositiveBtnName("Pilih");
        dialog.setNegativeBtnName("Batal");
        dialog.setDialogSelectionListener(files -> {
            if (files != null && files.length > 0 && files[0] != null) {
                listener.onPicked(new File(files[0]));
            }
        });
        dialog.show();
    }
}
