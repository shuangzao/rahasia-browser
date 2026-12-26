package com.dadan.rahasia;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/** Built-in ad + tracker host blocklist, embedded in the app. No downloads.
 *  Host + safe URL-pattern blocking: ads served from the same domain as the page
 *  (first-party) can still get through. Session counter proves it works. */
final class TrackerBlocker {
    private static final Set<String> BLOCKED = new HashSet<>(Arrays.asList(
            "doubleclick.net", "googlesyndication.com", "googleadservices.com",
            "google-analytics.com", "googletagmanager.com", "adservice.google.com",
            "connect.facebook.net",  "analytics.twitter.com",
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
            "sharethis.com",  "mc.yandex.ru", "metrika.yandex.ru",
            "ads.yahoo.com", "analytics.yahoo.com", "gemini.yahoo.com",
            "inmobi.com", "applovin.com", "unityads.unity3d.com", "vungle.com",
            "chartbeat.com", "parsely.com",  "nr-data.net",
               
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
            "ads-api.twitter.com",  "ads.reddit.com", "alb.reddit.com",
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
             
             "syndication.twitter.com",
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
             "sp.analytics.yahoo.com", 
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
              "widget.intercom.io",
            "api-iam.intercom.io",  "js.driftt.com",
             "client.crisp.chat",  "embed.tawk.to",
             "static.zdassets.com", "ekr.zdassets.com",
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
            "revenuecpmgate.com", "displaycontentnetwork.com",
            // v3.0 expansion: more ad networks, exchanges, SSP/DSP, native, push/pop
            "adkernel.com","adledge.com","admanmedia.com","admixer.net","adnimation.com",
            "adoperator.com","adpartner.pro","adreactor.com","adserver.org","adskeeper.com",
            "adskeeper.co.uk","adstract.com","adtarget.me","adtrue.com","advangelists.com",
            "advertserve.com","adverline.com","adwebster.com","adx1.com","affilired.com",
            "airpush.com","appnext.com","appodeal.com","aps.amazon-adsystem.com",
            "as.casalemedia.com","atemda.com","axonix.com","bidr.io","bidvertiser.com",
            "blogherads.com","blueadvertise.com","brightroll.com","bs.serving-sys.com",
            "buysellads.com","carbonads.net","cdn.carbonads.com","clickbooth.com",
            "clicksor.com","clicktale.net","coinzilla.com","contentabc.com","contextweb.com",
            "cpalead.com","cpamatica.com","cpmstar.com","datablocks.net","deliveryengine.com",
            "districtm.io","dspapi.com","dyntrk.com","e-planning.net","e-volution.ai",
            "easydynamics.com","elasticad.net","emxdgt.com","engagebdr.com","epom.com",
            "ero-advertising.com","etargetnet.com","exelator.com","exponential.com",
            "eyeota.net","fastclick.net","feedads.com","flashtalking.com","flexoffers.com",
            "freeskreen.com","gemius.pl","genericlink.com","getintent.com","gigya.com",
            "globalwebindex.com","goclick.com","go2affise.com","goodwaygroup.com",
            "grapeshot.co.uk","gravity.com","gumgum.com","gwallet.com","h12-media.com",
            "hbid.io","humanclick.com","ibillboard.com","id5-sync.com","id5.io",
            "imonomy.com","impactradius.com","improvedigital.com","infolinks.com",
            "innovid.com","insightexpress.com","intellitxt.com","intergi.com",
            "invibes.com","iponweb.com","jivox.com","juiceadv.com","jumboclicks.com",
            "kargo.com","kiosked.com","kontera.com","krux.com","kuvads.com",
            "lijit.com","liveintent.com","lockerdome.com","loopme.com","lotame.com",
            "luminate.com","madvertise.de","magnite.com","marfeel.com","mathtag.com",
            "maxpoint.com","mediabong.com","mediaforce.com","mediavine.com","megaclick.com",
            "merkle.com","mgid.co.il","minute.ly","mirando.de","mobfox.com",
            "mobpartner.com","mobsoc.com","mochimedia.com","monetizer101.com","monumetric.com",
            "mopub.com","mozes.com","multiscreen.com","mxptint.net","mybuys.com",
            "narrativ.com","nativeads.com","nativo.net","navegg.com","netaffiliation.com",
            "netmining.com","netseer.com","nexac.com","ngadcenter.net",
            "ninthdecimal.com","nitropay.com","nrelate.com","nsight.com","ntv.io",
            "nugg.ad","oascentral.com","omnitagjs.com","oneclickads.net","onefeed.co.uk",
            "onlinebudget.com","openads.org","opienetwork.com","optad360.com","oridian.com",
            "outbrainimg.com","p-n.io","pagefair.com","parrable.com","partner-ads.com",
            "payclick.com","perfectaudience.com","permutive.com","phunware.com",
            "pingmedia.com","pixfuture.com","playground.xyz","plista.com","pmkclicks.com",
            "popmyads.com","poponclick.com","popupads.net","postrelease.com","powerlinks.com",
            "premiumads.net","pressboard.ca","primis.tech","proclivitysystems.com",
            "programmaticx.com","proper.io","proxistore.com","publift.com","pulsepoint.com",
            "purposemedia.com","push.house","pushame.com","pushcrew.com","pushengage.com",
            "pushnami.com","pushwoosh.com","q1media.com","quantcast.com","quantum-advertising.com",
            "quentin.com","quigo.com","qzzr.com","r1-ads.com","raasnet.com",
            "reachnet.com","realclick.co.kr","realsrv.com","recoengine.com","redintelligence.net",
            "refinery89.com","relevad.com","remintrex.com","reson8.com","retargeter.com",
            "reviveads.com","revjet.com","rhythmone.com","richmediaads.com","ringrevenue.com",
            "riteadv.com","rocketfuel.com","rockyou.com","roost.com","rove.com",
            "rtbhouse.com","rtbsystem.com","ru4.com","rum1.com","rundsp.com",
            "s4m.io","salesdoubler.com","samba.tv","sapient.com","scenestealer.com",
            "scupio.com","seenthis.se","selectmedia.asia","sellers.guru","sensic.net",
            "serving-sys.com","sharethrough.com","shemedia.com","shift.com","signal.co",
            "simpli.fi","sitescout.com","skimresources.com","sklik.cz","smaato.net",
            "smartclip.com","smartshare.com","smartocto.com","smowtion.com","snigelweb.com",
            "sovrn.com","spotxchange.com","springserve.com","ssphwy.com","stackadapt.com",
            "stailamedia.com","startappservice.com","stickyadstv.com","streamrail.com",
            "strikead.com","sublime.xyz","sulvo.com","summerhamster.com","sundaysky.com",
            "superawesome.tv","survata.com","swoop.com","synacor.com","tabmo.io",
            "tappx.com","targetspot.com","teads.tv","tealiumiq.com","technorati.com",
            "telaria.com","teracent.com","theadsnetwork.com","themoneytizer.com","thunderhead.com",
            "tidaltv.com","tinypass.com","tiser.com","tmgclicks.com","toggl.com",
            "toro.com","totalmedia.net","tracdelight.com","trackonomics.net","tradeadexchange.com",
            "tradedoubler.com","trafficfactory.biz","trafficforce.com","trafficshop.com",
            "tremorhub.com","tremormedia.com","trendemon.com","triadretailmedia.com",
            "tribal360.com","tribalfusion.com","trioninteractive.com","triplelift.com",
            "trueffect.com","truoptik.com","trustx.org","tsyndicate.com","tube8.com",
            "turn.com","tweaq.com","twenga.com","ubertags.com",
            "ubimo.com","ucfunnel.com","udmserve.net","undertone.com","unibet.com",
            "unrulyx.com","upclick.com","upsight.com","urbanairship.com","urlcash.net",
            "userzoom.com","utarget.ru","v12group.com","valueclick.com","valuemedia.net",
            "vantagemedia.com","vcmedia.vn","veinteractive.com","ventivmedia.com",
            "vertoz.com","vibrantmedia.com","videoegg.com","videologygroup.com","viglink.com",
            "visiblemeasures.com","visualdna.com","vmmpxl.com","voicefive.com","voluum.com",
            "vonvon.me","vpon.com","vrvm.com","w55c.net","waldo.com",
            "webads.co.uk","weborama.com","webtrekk.com","widespace.com","wihp.com",
            "winwinadvertising.com","wywy.com","xad.com","xaxis.com",
            "xclaimwords.com","xplosion.de","xtendmedia.com","yabidos.com","yandexadexchange.net",
            "yieldlab.net","yieldmo.com","yieldoptimizer.com","yieldpro.com","yomedia.vn",
            "yottos.com","youboranqs01.com","zapunited.com","zeotap.com","ziffdavis.com",
            "zincx.com","zmedia.com","zoomin.tv","zypmedia.com",
            // More analytics, session replay, consent/identity trackers
            "acquia.com","adobe.com","adobedc.net","adobetag.com","agilone.com",
            "akstat.io","allocloud.com","alocdn.com",
            "analyticsengine.com","anametrix.com","apica.io","appdynamics.com","aptrinsic.com",
            "attentive.com","atwola.com","audienceinsights.com","audigent.com",
            "autopilot.com","avocet.io","b2c.com","barilliance.com",
            "bazaarvoice.com","beaconpush.com","bidtellect.com","bizible.com","bloomreach.com",
            "blueconic.com","bounceexchange.com","branch.io","braze.com","brightedge.com",
            "browsiprod.com","btstatic.com","bugherd.com","bunchbox.com",
            "cameralyze.com","capig.com","capturly.com","cardlytics.com","cartstack.com",
            "catchpoint.com","cedexis.com","celtra.com","certona.com","channeladvisor.com",
            "chatra.io","cheetahmail.com","churnzero.com","clarabridge.com","clickagy.com",
            "clickdimensions.com","clickfunnels.com","clickmeter.com","clicky.com",
            "cloudflareinsights.com","cognitivlabs.com",
            "collective.com","confiant.com","consentmanager.net","contently.com",
            "conversantmedia.com","convert.com","convertsocial.com","cookiebot.com",
            "cookielaw.org","coremetrics.com","coveo.com","crazyegg.com",
            "crosspixel.net","crowdtwist.com","ctnsnet.com","custora.com","cxense.com",
            "d41.co","dataapi.com","datacoral.com","dataex.com","datalogix.com",
            "dataroma.com","datastream.com","datavalidation.com","decibel.com","deepintent.com",
            "delighted.com","demandbase.com","demdex.net","deployads.com","deseret.com",
            "deviceatlas.com","dexi.io","dialogtech.com","digioh.com",
            "directrev.com","distillery.com","dmd.com",
            "dotomi.com","doublepimp.com","dstillery.com","dtm.com",
            "dynatrace.com","dyntrk.com","e2ma.net","ebaystatic.com","econda.com",
            "ekomi.com","eloqua.com",
            "emarsys.com","emediate.eu","emarsys.net","enecto.com",
            "engagio.com","ensighten.com","episerver.com","epsilon.com","equifax.com",
            "etracker.com","ethnio.com","eulerian.net","evergage.com","eversight.com",
            "evolv.com","exacttarget.com","exelate.com","experian.com","exponea.com",
            "extole.com","eyeviewads.com","ezakus.net","factset.com","fairing.co",
            "feedbackify.com","feedify.com","fetchback.com","filament.io","finteza.com",
            
            "first-id.fr","firstimpression.io","fizzy.io","flashpoint.com","fliptop.com",
            "flocktory.com","fomo.com","foresee.com",
            "fortunecookie.com","foursixty.com","freshchat.com","freshmarketer.com",
            "froala.com","fuelx.com","fullstory.com","funmobility.com","fusioncharts.com",
            "gainsight.com","gatherup.com","gaug.es","geckoboard.com",
            "genesys.com","geoplugin.net","getaccept.com","getadmiral.com","getambassador.com",
            "getbee.com","getdrip.com","getfeedback.com","getgist.com","getkudos.com",
            "getresponse.com","getsentry.com","getsitecontrol.com","getvero.com",
            "ghostery.com","gigya.com","giosg.com","gleam.io","glia.com",
            "global-e.com","glofox.com","glympse.com","goaffpro.com","gogetlinks.net",
            "goinflow.com","gokart.com","goldcast.io","gonative.io","gooddata.com",
            "googleoptimize.com","googletagmanager.com","gorgias.com","gosquared.com",
            "goto.com","gotsend.com","grabnetworks.com","graceful.io","gradual.com",
            "granify.com","gravityforms.com",
            "greenrope.com","groovehq.com","growbots.com","growthbook.io",
            "gumgum.com","guru.com","gwallet.com",
            "habitat.com","hackolade.com","haivision.com","halo.com","handshake.com",
            "happio.com","happyfox.com","harvest.com","hasoffers.com","hawksearch.com",
            "hazelcast.com","hbspt.com","headwayapp.co","heap.io","heapanalytics.com",
            "heatmap.com","hearth.com","hellobar.com",
            "helpshift.com","heyflow.com","hibu.com",
            "highcharts.com","highspot.com","hippo.com","hireology.com","hitwise.com",
            "hotjar.com","hover.com","hs-analytics.net","hs-banner.com",
            "hs-scripts.com","hscollectedforms.net",
            "hull.io","humanapi.co","hume.ai","hushly.com","hypeauditor.com",
            "ib-ibi.com","icims.com","iconosquare.com","icopyright.net","id.me",
            "idealmedia.com","idealo.de","identity.com","idg.com","idible.com",
            "idoodle.com","idsync.rlcdn.com","igodigital.com","ihrb.com","iinfo.com",
            "ilivid.com","illustrate.com","imago.com","imake.com",
            "impact.com","impactradius.com","impartner.com","impermium.com","impressiondesk.com",
            "improvedigital.com","inbenta.com","incentivibe.com","incredo.com",
            "indexexchange.com","indiegogo.com","infinario.com","inflow.com","influitive.com",
            "infogram.com","infolinks.com","infusionsoft.com","ingage.com","inmoment.com",
            "innovid.com","inoreader.com","inovid.com","inpath.com","inperson.com",
            "inplayer.com","inpref.com","inpwrd.com","inreach.com","inres.com",
            "inriver.com","insafe.com","insight.com","insightera.com","insightly.com",
            "insites.com","inskinmedia.com","insly.com","insomniac.com","insound.com",
            "inspiro.com","inspire.com","inspired.com","inspiring.com","inspirit.com",
            "insticator.com","instinct.com","instinctive.com","institute.com",
            "instrument.com","insuite.com","insure.com","insurgency.com","insurtech.com"
    ));

    private static volatile boolean enabled = true;
    private static volatile int blockedCount = 0;
    private static volatile int popupBlockedCount = 0;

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

    static int popupBlockedCount() {
        return popupBlockedCount;
    }

    static void countPopupBlocked() {
        popupBlockedCount++;
    }

    static void resetCount() {
        blockedCount = 0;
    }

    static int listSize() {
        return BLOCKED.size();
    }

    // Safe ad URL path patterns (subresources only, never the main page).
    private static final String[] URL_PATTERNS = {
            "/pagead/", "/ads/", "/adserver/", "/adservice/", "/adserving/",
            "/googlesyndication", "/doubleclick", "/taboola", "/outbrain",
            "/popunder", "/popads", "/propellerads", "/adsterra", "/exoclick",
            "/banner_ads/", "/ad_banner", "/adsbygoogle", "/gpt.js",
            "/prebid", "/header-bidding", "/native-ads/", "/sponsored-content/",
            "/push-notification-ads", "/inpage-push", "/vignette-ads"
    };

    static boolean isBlocked(String host) {
        return isBlockedUrl(host, null, false);
    }

    /** True when host/path matches the ad list, without counting and
     *  regardless of the on/off toggle. Used to keep ad streams out of
     *  the detected-video list. */
    static boolean isAdUrl(String host, String path) {
        if (host == null) return false;
        String suffix = host.toLowerCase();
        while (true) {
            if (BLOCKED.contains(suffix)) return true;
            int dot = suffix.indexOf('.');
            if (dot < 0) break;
            suffix = suffix.substring(dot + 1);
            if (!suffix.contains(".")) break;
        }
        if (path != null) {
            String p = path.toLowerCase();
            for (String pattern : URL_PATTERNS) {
                if (p.contains(pattern)) return true;
            }
        }
        return false;
    }

    /** Counts each blocked request exactly once. */
    static boolean isBlockedUrl(String host, String path, boolean mainFrame) {
        if (!enabled || host == null || mainFrame) return false;
        if (isAdUrl(host, path)) { blockedCount++; return true; }
        return false;
    }
}
