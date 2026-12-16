package com.niteenkumar.bfplanner;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Base64;
import android.view.Window;
import android.webkit.JavascriptInterface;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;

public class MainActivity extends Activity {
    private WebView web;

    @Override
    protected void onCreate(Bundle state) {
        if (Build.VERSION.SDK_INT >= 29) setTheme(android.R.style.Theme_DeviceDefault_DayNight);
        else setTheme(android.R.style.Theme_DeviceDefault_Light_NoActionBar);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        super.onCreate(state);
        web = new WebView(this);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setAllowFileAccess(true);
        s.setLoadWithOverviewMode(true);
        s.setUseWideViewPort(true);
        s.setTextZoom(100);
        web.addJavascriptInterface(new Bridge(this), "NKApp");
        web.setWebViewClient(new Client());
        setContentView(web);
        if (state != null) web.restoreState(state);
        else web.loadUrl("file:///android_asset/index.html");
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        web.saveState(out);
    }

    @Override
    public void onBackPressed() {
        if (web.canGoBack()) web.goBack();
        else super.onBackPressed();
    }

    private class Client extends WebViewClient {
        private boolean open(String url) {
            if (url != null && (url.startsWith("http://") || url.startsWith("https://"))) {
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
                } catch (Exception e) { }
                return true;
            }
            return false;
        }
        @Override
        public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
            return open(r.getUrl().toString());
        }
        @Override
        @SuppressWarnings("deprecation")
        public boolean shouldOverrideUrlLoading(WebView v, String url) {
            return open(url);
        }
    }

    public static class Bridge {
        private final Activity act;
        Bridge(Activity a) { act = a; }

        private void toast(final String msg) {
            act.runOnUiThread(new Runnable() {
                public void run() { Toast.makeText(act, msg, Toast.LENGTH_LONG).show(); }
            });
        }

        @JavascriptInterface
        public boolean saveFile(String name, String b64) {
            try {
                String safe = name.replaceAll("[\\\\/:*?\"<>|]", "_");
                byte[] data = Base64.decode(b64, Base64.DEFAULT);
                String mime = "application/octet-stream";
                String low = safe.toLowerCase();
                if (low.endsWith(".xlsx")) mime = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
                else if (low.endsWith(".csv")) mime = "text/csv";
                else if (low.endsWith(".html")) mime = "text/html";
                else if (low.endsWith(".txt")) mime = "text/plain";
                if (Build.VERSION.SDK_INT >= 29) {
                    ContentResolver cr = act.getContentResolver();
                    ContentValues cv = new ContentValues();
                    cv.put(MediaStore.MediaColumns.DISPLAY_NAME, safe);
                    cv.put(MediaStore.MediaColumns.MIME_TYPE, mime);
                    cv.put(MediaStore.MediaColumns.RELATIVE_PATH, "Download/BF Planner");
                    Uri uri = cr.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, cv);
                    if (uri == null) throw new Exception("no uri");
                    OutputStream os = cr.openOutputStream(uri);
                    os.write(data);
                    os.close();
                    toast("Saved to Downloads/BF Planner/" + safe);
                } else {
                    File dir = act.getExternalFilesDir(null);
                    if (dir == null) dir = act.getFilesDir();
                    File f = new File(dir, safe);
                    FileOutputStream fo = new FileOutputStream(f);
                    fo.write(data);
                    fo.close();
                    toast("Saved to " + f.getAbsolutePath());
                }
                return true;
            } catch (Exception e) {
                toast("Could not save the file");
                return false;
            }
        }

        @JavascriptInterface
        public boolean copy(String text) {
            try {
                ClipboardManager cm = (ClipboardManager) act.getSystemService(Context.CLIPBOARD_SERVICE);
                cm.setPrimaryClip(ClipData.newPlainText("BF Planner", text));
                toast("Copied");
                return true;
            } catch (Exception e) {
                return false;
            }
        }
    }
}
