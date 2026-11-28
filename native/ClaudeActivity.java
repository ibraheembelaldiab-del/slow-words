package com.ibraheem.slowwords.app;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.speech.tts.TextToSpeech;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.webkit.CookieManager;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Claude shown inside Slow Words. Gives the page a small bridge for phone voices and progress. */
public class ClaudeActivity extends Activity {
    static String progress = "";
    static final String UA = "Mozilla/5.0 (Linux; Android 14; Mobile) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36";

    private WebView web;
    private MediaPlayer player;
    private TextToSpeech tts;
    private boolean ttsReady = false;
    private int playId = 0;
    private final Handler ui = new Handler(Looper.getMainLooper());

    @SuppressLint({"SetJavaScriptEnabled", "AddJavascriptInterface"})
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        String url = getIntent().getStringExtra("url");
        String back = getIntent().getStringExtra("back");
        if (back == null) back = "Back";

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.parseColor("#efe8dc"));
        root.setOnApplyWindowInsetsListener((v, insets) -> {
            v.setPadding(0, insets.getSystemWindowInsetTop(), 0, insets.getSystemWindowInsetBottom());
            return insets;
        });

        TextView bar = new TextView(this);
        bar.setText("‹  " + back);
        bar.setTextSize(17);
        bar.setTextColor(Color.parseColor("#2b2a33"));
        bar.setPadding(dp(18), dp(12), dp(18), dp(12));
        bar.setOnClickListener(v -> finish());
        root.addView(bar, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        web = new WebView(this);
        root.addView(web, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        setContentView(root);

        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setJavaScriptCanOpenWindowsAutomatically(true);
        s.setSupportMultipleWindows(false);
        s.setUserAgentString(UA);
        CookieManager cm = CookieManager.getInstance();
        cm.setAcceptCookie(true);
        cm.setAcceptThirdPartyCookies(web, true);

        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                String u = r.getUrl().toString();
                if (u.startsWith("http:") || u.startsWith("https:")) return false; // pages and frames load normally
                try { startActivity(new Intent(Intent.ACTION_VIEW, r.getUrl())); } catch (Exception e) { }
                return true;
            }

            @Override
            public void onPageFinished(WebView v, String u) { CookieManager.getInstance().flush(); }
        });
        web.setWebChromeClient(new WebChromeClient());
        web.addJavascriptInterface(new Bridge(), "SlowWordsNative");
        tts = new TextToSpeech(this, st -> ttsReady = st == TextToSpeech.SUCCESS);
        web.loadUrl(url);
    }

    private int dp(int x) { return Math.round(x * getResources().getDisplayMetrics().density); }

    @Override
    public void onBackPressed() {
        if (web != null && web.canGoBack()) web.goBack();
        else super.onBackPressed();
    }

    @Override
    protected void onDestroy() {
        try { if (player != null) player.release(); } catch (Exception e) { }
        try { if (tts != null) tts.shutdown(); } catch (Exception e) { }
        try { if (web != null) web.destroy(); } catch (Exception e) { }
        super.onDestroy();
    }

    class Bridge {
        @JavascriptInterface public boolean isApp() { return true; }
        @JavascriptInterface public String progress() { String p = progress; progress = ""; return p; }
        @JavascriptInterface public void speak(String text, String lang) { ui.post(() -> play(text, lang)); }
    }

    // ---- voices: internet voices first (work in China), then the phone's own voice ----
    private static class Src { String url; String ref; Src(String u, String r) { url = u; ref = r; } }

    private List<Src> sources(String text, String lang) {
        List<Src> out = new ArrayList<>();
        String t;
        try { t = URLEncoder.encode(text, "UTF-8"); } catch (Exception e) { t = text; }
        Map<String, String> yd = new HashMap<>(); yd.put("zh", "&le=zh"); yd.put("en", "&type=2"); yd.put("fr", "&le=fr");
        Map<String, String> bd = new HashMap<>(); bd.put("zh", "zh"); bd.put("en", "en"); bd.put("fr", "fra"); bd.put("ar", "ara");
        Map<String, String> sg = new HashMap<>(); sg.put("zh", "zh-CHS"); sg.put("en", "en"); sg.put("fr", "fr"); sg.put("ar", "ar");
        if (yd.containsKey(lang)) out.add(new Src("https://dict.youdao.com/dictvoice?audio=" + t + yd.get(lang), null));
        if (bd.containsKey(lang)) out.add(new Src("https://fanyi.baidu.com/gettts?lan=" + bd.get(lang) + "&text=" + t + "&spd=5&source=web", "https://fanyi.baidu.com/"));
        if (sg.containsKey(lang)) out.add(new Src("https://fanyi.sogou.com/reventondc/synthesis?text=" + t + "&speed=1&lang=" + sg.get(lang) + "&from=translateweb&speaker=6", "https://fanyi.sogou.com/"));
        return out;
    }

    private void play(String text, String lang) {
        final int id = ++playId;
        tryNext(text, lang, sources(text, lang), 0, id);
    }

    private void tryNext(String text, String lang, List<Src> list, int i, int id) {
        if (id != playId) return;
        if (i >= list.size()) { phoneVoice(text, lang); return; }
        try { if (player != null) player.release(); } catch (Exception e) { }
        final boolean[] done = {false};
        try {
            MediaPlayer mp = new MediaPlayer();
            player = mp;
            mp.setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build());
            Map<String, String> h = new HashMap<>();
            h.put("User-Agent", UA);
            if (list.get(i).ref != null) h.put("Referer", list.get(i).ref);
            mp.setDataSource(this, Uri.parse(list.get(i).url), h);
            mp.setOnPreparedListener(p -> { if (done[0] || id != playId) return; done[0] = true; p.start(); });
            mp.setOnErrorListener((p, w, x) -> { if (!done[0]) { done[0] = true; tryNext(text, lang, list, i + 1, id); } return true; });
            mp.prepareAsync();
            ui.postDelayed(() -> { if (!done[0]) { done[0] = true; try { mp.reset(); } catch (Exception e) { } tryNext(text, lang, list, i + 1, id); } }, 5000);
        } catch (Exception e) {
            if (!done[0]) { done[0] = true; tryNext(text, lang, list, i + 1, id); }
        }
    }

    private void phoneVoice(String text, String lang) {
        if (tts == null || !ttsReady) return;
        Map<String, Locale> loc = new HashMap<>();
        loc.put("zh", Locale.SIMPLIFIED_CHINESE); loc.put("en", Locale.US); loc.put("fr", Locale.FRANCE); loc.put("ar", new Locale("ar", "SA"));
        Locale l = loc.containsKey(lang) ? loc.get(lang) : Locale.US;
        try { tts.setLanguage(l); tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "sw"); } catch (Exception e) { }
    }
}
