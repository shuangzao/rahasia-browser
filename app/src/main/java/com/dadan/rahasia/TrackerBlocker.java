package com.dadan.rahasia;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/** Small built-in tracker/ad host blocklist, embedded in the app. No downloads. */
final class TrackerBlocker {
    private static final Set<String> BLOCKED = new HashSet<>(Arrays.asList(
            "doubleclick.net", "googlesyndication.com", "googleadservices.com",
            "google-analytics.com", "googletagmanager.com", "adservice.google.com",
            "connect.facebook.net", "facebook.net", "analytics.twitter.com",
            "ads.twitter.com", "static.ads-twitter.com", "bat.bing.com",
            "clarity.ms", "hotjar.com", "static.hotjar.com", "mixpanel.com",
            "api.mixpanel.com", "segment.io", "cdn.segment.com", "amplitude.com",
            "api.amplitude.com", "fullstory.com", "mouseflow.com", "crazyegg.com",
            "taboola.com", "outbrain.com", "criteo.com", "criteo.net",
            "adnxs.com", "rubiconproject.com", "pubmatic.com", "openx.net",
            "casalemedia.com", "smartadserver.com", "advertising.com",
            "amazon-adsystem.com", "scorecardresearch.com", "quantserve.com",
            "moatads.com", "adsrvr.org", "rlcdn.com", "demdex.net",
            "krxd.net", "bluekai.com", "exelator.com", "addthis.com",
            "sharethis.com", "yandex.ru", "mc.yandex.ru", "metrika.yandex.ru",
            "ads.yahoo.com", "analytics.yahoo.com", "gemini.yahoo.com",
            "inmobi.com", "applovin.com", "unityads.unity3d.com", "vungle.com",
            "chartbeat.com", "parsely.com", "newrelic.com", "nr-data.net",
            "sentry.io", "bugsnag.com", "loggly.com", "datadoghq.com",
            "popads.net", "popcash.net", "propellerads.com", "exoclick.com",
            "juicyads.com", "trafficjunky.net", "hilltopads.net", "adsterra.com"
    ));

    private TrackerBlocker() {
    }

    static boolean isBlocked(String host) {
        if (host == null) return false;
        String h = host.toLowerCase();
        while (true) {
            if (BLOCKED.contains(h)) return true;
            int dot = h.indexOf('.');
            if (dot < 0 || dot == h.length() - 1) return false;
            h = h.substring(dot + 1);
            if (!h.contains(".")) return BLOCKED.contains(h);
        }
    }
}
