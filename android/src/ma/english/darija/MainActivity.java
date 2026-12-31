package ma.english.darija;

import android.Manifest;
import android.app.Activity;
import android.content.*;
import android.content.pm.PackageManager;
import android.media.*;
import android.net.Uri;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.webkit.*;
import android.widget.Toast;
import java.io.*;
import java.util.Locale;

public class MainActivity extends Activity {
    private WebView web;
    private TextToSpeech tts;
    private boolean ttsOk;
    private MediaRecorder rec;
    private MediaPlayer player;
    private String exportData;
    private ValueCallback<Uri[]> fileCb;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        web = new WebView(this);
        setContentView(web);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        web.setWebViewClient(new WebViewClient() {
            public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) { return true; }
        });
        web.setWebChromeClient(new WebChromeClient() {
            @Override public boolean onShowFileChooser(WebView v, ValueCallback<Uri[]> cb, FileChooserParams p) {
                if (fileCb != null) fileCb.onReceiveValue(null);
                fileCb = cb;
                Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*");
                startActivityForResult(i, 2);
                return true;
            }
        });
        web.addJavascriptInterface(new Bridge(), "Android");
        tts = new TextToSpeech(this, new TextToSpeech.OnInitListener() {
            @Override public void onInit(int status) {
                if (status == TextToSpeech.SUCCESS) ttsOk = tts.setLanguage(Locale.US) >= TextToSpeech.LANG_AVAILABLE;
            }
        });
        web.loadUrl("file:///android_asset/index.html");
    }

    private void toast(final String m) {
        runOnUiThread(new Runnable() { public void run() { Toast.makeText(MainActivity.this, m, Toast.LENGTH_LONG).show(); } });
    }
    private String recPath() { return new File(getCacheDir(), "voice.m4a").getPath(); }

    class Bridge {
        @JavascriptInterface public void speak(String text, float rate) {
            if (!ttsOk) { toast("الصوت الإنجليزي ماخدامش. قلب على Text-to-speech فالإعدادات."); return; }
            tts.setSpeechRate(rate);
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "s");
        }
        @JavascriptInterface public void copy(String text) {
            ((ClipboardManager) getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText("english", text));
        }
        @JavascriptInterface public void exportFile(String name, String data) {
            exportData = data;
            startActivityForResult(new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE)
                .setType("application/json").putExtra(Intent.EXTRA_TITLE, name), 1);
        }
        @JavascriptInterface public synchronized boolean recordStart() {
            if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, 3);
                return false;
            }
            try {
                release();
                rec = new MediaRecorder();
                rec.setAudioSource(MediaRecorder.AudioSource.MIC);
                rec.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4);
                rec.setAudioEncoder(MediaRecorder.AudioEncoder.AAC);
                rec.setOutputFile(recPath());
                rec.prepare();
                rec.start();
                return true;
            } catch (Exception e) { release(); toast("ماقدرتش نسجل."); return false; }
        }
        @JavascriptInterface public synchronized boolean recordStop() {
            try { if (rec == null) return false; rec.stop(); return true; }
            catch (Exception e) { return false; }
            finally { release(); }
        }
        @JavascriptInterface public synchronized void play() {
            try {
                if (player != null) player.release();
                player = new MediaPlayer();
                player.setDataSource(recPath());
                player.prepare();
                player.start();
            } catch (Exception e) { toast("ماكاين حتى تسجيل."); }
        }
    }

    private synchronized void release() { if (rec != null) { rec.release(); rec = null; } }

    @Override protected void onActivityResult(int code, int result, Intent data) {
        Uri u = (result == RESULT_OK && data != null) ? data.getData() : null;
        if (code == 1 && u != null) {
            try (OutputStream out = getContentResolver().openOutputStream(u)) {
                out.write(exportData.getBytes("UTF-8"));
                toast("تسجلات النسخة ✅");
            } catch (Exception e) { toast("ماتسجلاتش النسخة."); }
        }
        if (code == 2 && fileCb != null) { fileCb.onReceiveValue(u == null ? null : new Uri[]{u}); fileCb = null; }
    }

    @Override public void onBackPressed() {
        web.evaluateJavascript("goBack()", new ValueCallback<String>() {
            public void onReceiveValue(String handled) { if (!"true".equals(handled)) finish(); }
        });
    }

    @Override protected void onDestroy() {
        if (tts != null) tts.shutdown();
        if (player != null) player.release();
        release();
        web.destroy();
        super.onDestroy();
    }
}
