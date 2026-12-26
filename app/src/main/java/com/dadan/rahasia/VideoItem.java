package com.dadan.rahasia;

import android.net.Uri;

import java.util.Locale;

/** One video stream detected on a page. Only streams the site itself sends
 *  to the browser as a plain file or HLS/DASH manifest are collected;
 *  DRM-encrypted or paywalled video is never touched. */
final class VideoItem {
    static final String TYPE_MP4 = "MP4";
    static final String TYPE_WEBM = "WebM";
    static final String TYPE_MOV = "MOV";
    static final String TYPE_HLS = "HLS";
    static final String TYPE_DASH = "DASH";

    final String url;
    final String type;
    final String host;
    String pageTitle;
    String pageUrl;
    long sizeBytes = -1; // -1 = unknown

    VideoItem(String url, String type) {
        this.url = url;
        this.type = type;
        String h = Uri.parse(url).getHost();
        this.host = h == null ? "" : h;
    }

    boolean isStream() {
        return TYPE_HLS.equals(type) || TYPE_DASH.equals(type);
    }

    String mimeType() {
        switch (type) {
            case TYPE_HLS: return "application/x-mpegURL";
            case TYPE_DASH: return "application/dash+xml";
            case TYPE_WEBM: return "video/webm";
            case TYPE_MOV: return "video/quicktime";
            default: return "video/mp4";
        }
    }

    String extension() {
        switch (type) {
            case TYPE_WEBM: return "webm";
            case TYPE_MOV: return "mov";
            case TYPE_HLS: return "m3u8";
            case TYPE_DASH: return "mpd";
            default: return "mp4";
        }
    }

    String sizeLabel() {
        if (sizeBytes < 0) return null;
        if (sizeBytes < 1024) return sizeBytes + " B";
        if (sizeBytes < 1024 * 1024) return String.format(Locale.US, "%.0f KB", sizeBytes / 1024.0);
        if (sizeBytes < 1024L * 1024 * 1024) {
            return String.format(Locale.US, "%.1f MB", sizeBytes / 1048576.0);
        }
        return String.format(Locale.US, "%.2f GB", sizeBytes / 1073741824.0);
    }

    /** Classify a URL as a playable video, or null when it is not one.
     *  Extension based, query string ignored; ad hosts/patterns are
     *  filtered by the caller via TrackerBlocker. */
    static String classify(String rawUrl) {
        if (rawUrl == null) return null;
        String u = rawUrl.trim();
        if (!u.startsWith("http://") && !u.startsWith("https://")) return null;
        String path = Uri.parse(u).getPath();
        if (path == null) return null;
        String p = path.toLowerCase(Locale.US);
        if (p.endsWith(".m3u8")) return TYPE_HLS;
        if (p.endsWith(".mpd")) return TYPE_DASH;
        if (p.endsWith(".mp4") || p.endsWith(".m4v")) return TYPE_MP4;
        if (p.endsWith(".webm")) return TYPE_WEBM;
        if (p.endsWith(".mov")) return TYPE_MOV;
        // Some CDNs serve the manifest/file with the extension in a path
        // segment, e.g. /hls/master.m3u8/playlist or /video.mp4?token=...
        // (query already stripped by getPath). Segment checks stay narrow.
        if (p.contains(".m3u8/")) return TYPE_HLS;
        if (p.contains(".mpd/")) return TYPE_DASH;
        return null;
    }
}
