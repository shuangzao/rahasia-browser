package com.dadan.rahasia;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/** Bookmarks persist; history is session-only in memory (incognito). */
final class BrowserStore {
    static final class Entry {
        final String title; final String url; final long time;
        Entry(String t, String u, long time) { title=t; url=u; this.time=time; }
    }
    private static final List<Entry> sessionHistory = new ArrayList<>();
    private BrowserStore() {}

    static synchronized void record(String title, String url) {
        if (url == null || url.startsWith("data:") || url.startsWith("about:")) return;
        if (!sessionHistory.isEmpty() && sessionHistory.get(0).url.equals(url)) return;
        sessionHistory.add(0, new Entry(title == null || title.isEmpty() ? url : title, url, System.currentTimeMillis()));
        while (sessionHistory.size() > 200) sessionHistory.remove(sessionHistory.size()-1);
    }
    static synchronized List<Entry> history() { return new ArrayList<>(sessionHistory); }
    static synchronized void clearHistory() { sessionHistory.clear(); }

    private static SharedPreferences prefs(Context c) { return c.getSharedPreferences("rahasia", Context.MODE_PRIVATE); }
    static List<Entry> bookmarks(Context c) {
        List<Entry> out = new ArrayList<>();
        try {
            JSONArray a = new JSONArray(SafePrefs.getString(c, "bookmarks", "[]"));
            for (int i=0;i<a.length();i++){ JSONObject o=a.getJSONObject(i);
                out.add(new Entry(o.optString("t"), o.optString("u"), o.optLong("time"))); }
        } catch (Exception ignored) {}
        return out;
    }
    static boolean isBookmarked(Context c, String url) {
        for (Entry e : bookmarks(c)) if (e.url.equals(url)) return true;
        return false;
    }
    /** @return true if now bookmarked */
    static boolean toggleBookmark(Context c, String title, String url) {
        List<Entry> list = bookmarks(c);
        boolean added = true;
        for (int i=0;i<list.size();i++) if (list.get(i).url.equals(url)) { list.remove(i); added=false; break; }
        if (added) list.add(0, new Entry(title==null||title.isEmpty()?url:title, url, System.currentTimeMillis()));
        save(c, list);
        return added;
    }
    static void removeBookmark(Context c, String url) {
        List<Entry> list = bookmarks(c);
        list.removeIf(e -> e.url.equals(url));
        save(c, list);
    }
    private static void save(Context c, List<Entry> list) {
        try {
            JSONArray a = new JSONArray();
            for (Entry e : list) a.put(new JSONObject().put("t",e.title).put("u",e.url).put("time",e.time));
            prefs(c).edit().putString("bookmarks", a.toString()).apply();
        } catch (Exception ignored) {}
    }
}
