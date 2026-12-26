package com.dadan.rahasia;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/** Built-in ad + tracker host blocklist, embedded in the app. No downloads.
 *  Host-based blocking only: ads served from the same domain as the page
 *  (first-party) can still get through. Session counter proves it works. */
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
            "juicyads.com", "trafficjunky.net", "adsterra.com",
            // Ad networks & exchanges
            "adsafeprotected.com", "doubleverify.com", "integralads.com",
            "ias.com", "moat.com", "serving-sys.com", "sizmek.com",
            "adform.net", "adition.com", "adtech.de", "adblade.com",
            "adroll.com", "adcolony.com", "admob.com", "googleads.g.doubleclick.net",
            "pagead2.googlesyndication.com", "tpc.googlesyndication.com",
            "ads.google.com", "adwords.google.com", "afs.googlesyndication.com",
            "an.facebook.com", "ads.facebook.com", "pixel.facebook.com",
            "ads.linkedin.com", "px.ads.linkedin.com", "snap.licdn.com",
            "ads.pinterest.com", "ct.pinterest.com", "analytics.pinterest.com",
            "ads.tiktok.com", "analytics.tiktok.com", "business-api.tiktok.com",
            "ads-api.twitter.com", "t.co", "ads.reddit.com", "alb.reddit.com",
            "advertising.amazon.com", "assoc-amazon.com", "fls-na.amazon.com",
            "aax.amazon-adsystem.com", "s.amazon-adsystem.com",
            "media.net", "mgid.com", "revcontent.com", "content.ad",
            "zergnet.com", "nativo.com", "triplelift.com", "sharethrough.com",
            "indexww.com", "bidswitch.net", "smaato.net", "mopub.com",
            "inmobi.net", "supersonicads.com", "ironsrc.com", "tapjoy.com",
            "chartboost.com", "fyber.com", "digitalturbine.com", "startapp.com",
            "admost.com", "adcash.com", "clickadu.com", "richads.com",
            "pushground.com", "propush.me", "onclickads.net", "popunder.net",
            "adspyglass.com", "trafficstars.com", "clickaine.com", "evadav.com",
            "galaksion.com", "hilltopads.com", "admaven.com", "ad-maven.com",
            // Analytics & tracking
            "analytics.google.com", "ssl.google-analytics.com",
            "www.google-analytics.com", "stats.g.doubleclick.net",
            "tagmanager.google.com",
            "connect.facebook.com", "graph.facebook.com",
            "platform.twitter.com", "syndication.twitter.com",
            "platform.linkedin.com", "bat.bing.net", "c.bing.com",
            "clarity.microsoft.com", "cdn.clarity.ms",
            "script.hotjar.com", "vars.hotjar.com", "insights.hotjar.com",
            "api-js.mixpanel.com", "decide.mixpanel.com",
            "api.segment.io", "track.segment.com",
            "api2.amplitude.com", "region1.google-analytics.com",
            "rs.fullstory.com", "edge.fullstory.com",
            "cdn.mouseflow.com", "script.crazyegg.com",
            "cdn.taboola.com", "trc.taboola.com", "widgets.outbrain.com",
            "dis.criteo.com", "gum.criteo.com", "static.criteo.net",
            "ib.adnxs.com", "secure.adnxs.com", "prebid.adnxs.com",
            "fastlane.rubiconproject.com", "ads.pubmatic.com",
            "u.openx.net", "i.openx.net", "d.openx.net",
            "s0.2mdn.net", "2mdn.net", "ad.doubleclick.net",
            "cm.g.doubleclick.net", "securepubads.g.doubleclick.net",
            "pubads.g.doubleclick.net", "partner.googleadservices.com",
            "www.googletagservices.com", "googletagservices.com",
            "scorecardresearch.com", "sb.scorecardresearch.com",
            "pixel.quantserve.com", "rules.quantcount.com", "quantcount.com",
            "z.moatads.com", "px.moatads.com", "match.adsrvr.org",
            "insight.adsrvr.org", "dpm.demdex.net", "omtrdc.net",
            "2o7.net", "everesttech.net", "adobedtm.com", "demdex.com",
            "cdn.krxd.net", "beacon.krxd.net", "tags.bluekai.com",
            "load.exelator.com", "s7.addthis.com", "m.addthis.com",
            "platform-api.sharethis.com", "count-server.sharethis.com",
            "mc.yandex.com", "an.yandex.ru", "yandexmetrica.com",
            "s.yimg.com", "sp.analytics.yahoo.com", "geo.yahoo.com",
            "cdn.inmobi.com", "ads.inmobi.com", "res.applovin.com",
            "d.applovin.com", "ads.unityads.unity3d.com",
            "cdn.vungle.com", "ads.vungle.com",
            "static.chartbeat.com", "ping.chartbeat.net", "cdn.parsely.com",
            "js-agent.newrelic.com", "bam.nr-data.net", "bam-cell.nr-data.net",
            "browser.sentry-cdn.com", "notify.bugsnag.com", "sessions.bugsnag.com",
            "logs.loggly.com", "browser-intake-datadoghq.com",
            "rum.browser-intake-datadoghq.com",
            "heap.io", "heapanalytics.com", "cdn.heapanalytics.com",
            "logrocket.io", "cdn.logrocket.io", "smartlook.com",
            "rec.smartlook.com", "luckyorange.com", "cdn.luckyorange.com",
            "inspectlet.com", "cdn.inspectlet.com", "woopra.com",
            "static.woopra.com", "kissmetrics.com", "scripts.kissmetrics.io",
            "optimizely.com", "cdn.optimizely.com", "vwo.com",
            "dev.visualwebsiteoptimizer.com", "abtasty.com", "try.abtasty.com",
            "userlike.com", "intercom.io", "widget.intercom.io",
            "api-iam.intercom.io", "drift.com", "js.driftt.com",
            "crisp.chat", "client.crisp.chat", "tawk.to", "embed.tawk.to",
            "zopim.com", "static.zdassets.com", "ekr.zdassets.com",
            // Social widgets & fingerprinting
            "addtoany.com", "static.addtoany.com", "po.st", "shareaholic.com",
            "cdn.shareaholic.net", "fingerprintjs.com", "fpjs.io",
            "api.fpjs.io", "cdn.fpjs.io", "fingerprint.com",
            "deviceatlas.com", "51degrees.com", "iovation.com",
            "mpsnare.iesnare.com", "threatmetrix.com", "online-metrix.net",
            // Pop / push ad networks
            "c1.popads.net", "serve.popads.net", "cdn.popcash.net",
            "go.propellerads.com", "a.propellerads.com", "main.exoclick.com",
            "syndication.exoclick.com", "ads.exoclick.com",
            "www.juicyads.com", "poweredby.juicyads.com",
            "ads.trafficjunky.net", "media.trafficjunky.net",
            "hilltopads.net", "www.adsterra.com", "pl.adsterra.com",
            "highperformanceformat.com", "topcreativeformat.com",
            "effectivegatecpm.com", "profitableratecpm.com",
            "revenuecpmgate.com", "displaycontentnetwork.com"

    ));

    private static volatile boolean enabled = true;
    private static volatile int blockedCount = 0;

    private TrackerBlocker() {
    }

    static void setEnabled(boolean on) {
        enabled = on;
    }

    static boolean isEnabled() {
        return enabled;
    }

    static int blockedCount() {
        return blockedCount;
    }

    static void resetCount() {
        blockedCount = 0;
    }

    static int listSize() {
        return BLOCKED.size();
    }

    static boolean isBlocked(String host) {
        if (!enabled || host == null) return false;
        String h = host.toLowerCase();
        while (true) {
            if (BLOCKED.contains(h)) { blockedCount++; return true; }
            int dot = h.indexOf('.');
            if (dot < 0 || dot == h.length() - 1) return false;
            h = h.substring(dot + 1);
            if (!h.contains(".")) {
                boolean hit = BLOCKED.contains(h);
                if (hit) blockedCount++;
                return hit;
            }
        }
    }
}
