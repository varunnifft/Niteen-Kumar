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
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.HashMap;
import java.util.Map;

public class MainActivity extends Activity {
    private WebView web;
    private ValueCallback<Uri[]> pick;
    private static final int PICK_FILE = 41;
    // the page is served from the app's own assets at this https address so the photo reader's worker can run
    static final String HOST = "appassets.androidplatform.net";
    static final String HOME = "https://" + HOST + "/assets/index.html";
    private Uri camUri;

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
        web.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onShowFileChooser(WebView v, ValueCallback<Uri[]> cb, FileChooserParams p) {
                if (pick != null) pick.onReceiveValue(null);
                pick = cb;
                camUri = null;
                boolean images = false;
                if (p != null && p.getAcceptTypes() != null)
                    for (String t : p.getAcceptTypes()) if (t != null && t.startsWith("image")) images = true;
                boolean captureOnly = p != null && p.isCaptureEnabled();
                Intent cam = null;
                if (images || captureOnly) {
                    try {
                        File dir = new File(getCacheDir(), "camera");
                        dir.mkdirs();
                        File[] old = dir.listFiles();
                        if (old != null) for (File f : old) f.delete();
                        String name = "sheet-" + System.currentTimeMillis() + ".jpg";
                        new File(dir, name).createNewFile();
                        camUri = Uri.parse("content://" + CamProvider.AUTH + "/" + name);
                        cam = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
                        cam.putExtra(MediaStore.EXTRA_OUTPUT, camUri);
                        cam.setClipData(ClipData.newRawUri("", camUri));
                        cam.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION | Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    } catch (Exception e) {
                        cam = null;
                        camUri = null;
                    }
                }
                if (captureOnly && cam != null) {
                    try {
                        startActivityForResult(cam, PICK_FILE);
                        return true;
                    } catch (Exception e) {
                        Toast.makeText(MainActivity.this, "No camera app found, choose a photo instead", Toast.LENGTH_LONG).show();
                    }
                }
                Intent i = new Intent(Intent.ACTION_GET_CONTENT);
                i.addCategory(Intent.CATEGORY_OPENABLE);
                i.setType("*/*");
                i.putExtra(Intent.EXTRA_MIME_TYPES, new String[] {
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                    "application/vnd.ms-excel", "application/vnd.ms-excel.sheet.macroEnabled.12",
                    "application/vnd.oasis.opendocument.spreadsheet", "application/pdf",
                    "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                    "application/msword", "application/vnd.oasis.opendocument.text",
                    "text/plain", "text/csv", "text/comma-separated-values", "text/tab-separated-values",
                    "text/html", "image/jpeg", "image/png", "image/webp", "application/octet-stream" });
                if (captureOnly) i.setType("image/*");
                if (captureOnly) i.removeExtra(Intent.EXTRA_MIME_TYPES);
                i.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, p != null && p.getMode() == FileChooserParams.MODE_OPEN_MULTIPLE);
                Intent ch = Intent.createChooser(i, captureOnly ? "Choose a photo" : "Choose a file");
                if (cam != null) ch.putExtra(Intent.EXTRA_INITIAL_INTENTS, new Intent[] { cam });
                try {
                    startActivityForResult(ch, PICK_FILE);
                } catch (Exception e) {
                    pick = null;
                    Toast.makeText(MainActivity.this, "No file app found", Toast.LENGTH_LONG).show();
                    return false;
                }
                return true;
            }
        });
        setContentView(web);
        if (state != null) web.restoreState(state);
        else web.loadUrl(HOME);
    }

    @Override
    protected void onActivityResult(int req, int res, Intent data) {
        if (req == PICK_FILE) {
            Uri[] out = null;
            if (res == RESULT_OK && data != null && data.getClipData() != null
                    && !(camUri != null && data.getClipData().getItemCount() == 1 && camUri.equals(data.getClipData().getItemAt(0).getUri()))) {
                int n = data.getClipData().getItemCount();
                out = new Uri[n];
                for (int k = 0; k < n; k++) out[k] = data.getClipData().getItemAt(k).getUri();
            } else if (res == RESULT_OK && data != null && data.getData() != null && !"inline-data".equals(data.getAction())) {
                out = new Uri[] { data.getData() };
            } else if (res == RESULT_OK && camUri != null) {
                File f = new File(new File(getCacheDir(), "camera"), camUri.getLastPathSegment());
                if (f.length() > 0) out = new Uri[] { camUri };
            }
            if (pick != null) pick.onReceiveValue(out);
            pick = null;
            return;
        }
        super.onActivityResult(req, res, data);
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
                if (HOST.equals(Uri.parse(url).getHost())) return false;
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
        @Override
        public WebResourceResponse shouldInterceptRequest(WebView v, WebResourceRequest r) {
            return asset(r.getUrl());
        }
        @Override
        @SuppressWarnings("deprecation")
        public WebResourceResponse shouldInterceptRequest(WebView v, String url) {
            return asset(Uri.parse(url));
        }
        private WebResourceResponse asset(Uri u) {
            if (u == null || !"https".equals(u.getScheme()) || !HOST.equals(u.getHost())) return null;
            String path = u.getPath();
            Map<String, String> h = new HashMap<>();
            h.put("Access-Control-Allow-Origin", "*");
            h.put("Cache-Control", "no-cache");
            if (path == null || !path.startsWith("/assets/") || path.contains("..")) {
                return new WebResourceResponse("text/plain", "utf-8", 404, "Not Found", h, null);
            }
            String name = path.substring(8);
            try {
                InputStream in;
                try {
                    in = getAssets().open(name);
                } catch (Exception notFound) {
                    // the build tools may store a .gz asset either way: serve the unzipped data
                    in = new java.util.zip.GZIPInputStream(getAssets().open(name + ".gz"));
                }
                return new WebResourceResponse(mime(name), mime(name).startsWith("text") || mime(name).endsWith("javascript") ? "utf-8" : null, 200, "OK", h, in);
            } catch (Exception e) {
                return new WebResourceResponse("text/plain", "utf-8", 404, "Not Found", h, null);
            }
        }
        private String mime(String n) {
            n = n.toLowerCase();
            if (n.endsWith(".html")) return "text/html";
            if (n.endsWith(".js")) return "application/javascript";
            if (n.endsWith(".wasm")) return "application/wasm";
            if (n.endsWith(".png")) return "image/png";
            if (n.endsWith(".json")) return "application/json";
            if (n.endsWith(".css")) return "text/css";
            return "application/octet-stream";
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
