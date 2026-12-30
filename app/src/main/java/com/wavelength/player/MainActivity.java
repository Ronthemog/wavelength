package com.wavelength.player;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.webkit.*;
import java.io.*;

public class MainActivity extends Activity {
  private WebView web;
  private ValueCallback<Uri[]> picker;

  @Override protected void onCreate(Bundle b) {
    super.onCreate(b);
    if (getActionBar() != null) getActionBar().hide();
    web = new WebView(this);
    setContentView(web);
    WebSettings s = web.getSettings();
    s.setJavaScriptEnabled(true);
    s.setDomStorageEnabled(true);
    s.setMediaPlaybackRequiresUserGesture(false);
    web.setWebChromeClient(new WebChromeClient() {
      @Override public boolean onShowFileChooser(WebView v, ValueCallback<Uri[]> cb, FileChooserParams p) {
        if (picker != null) picker.onReceiveValue(null);
        picker = cb;
        Intent i = new Intent(Intent.ACTION_GET_CONTENT).setType("audio/*")
            .addCategory(Intent.CATEGORY_OPENABLE).putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
        try { startActivityForResult(i, 1); }
        catch (ActivityNotFoundException e) { picker.onReceiveValue(null); picker = null; }
        return true;
      }
    });
    try (InputStream in = getAssets().open("index.html")) {
      ByteArrayOutputStream out = new ByteArrayOutputStream();
      byte[] buf = new byte[8192];
      for (int n; (n = in.read(buf)) > 0; ) out.write(buf, 0, n);
      web.loadDataWithBaseURL("https://wavelength.local/", out.toString("UTF-8"), "text/html", "UTF-8", null);
    } catch (IOException e) { throw new RuntimeException(e); }
  }

  @Override protected void onActivityResult(int code, int result, Intent data) {
    if (code != 1 || picker == null) return;
    Uri[] uris = null;
    if (result == RESULT_OK && data != null) {
      if (data.getClipData() != null) {
        uris = new Uri[data.getClipData().getItemCount()];
        for (int i = 0; i < uris.length; i++) uris[i] = data.getClipData().getItemAt(i).getUri();
      } else if (data.getData() != null) uris = new Uri[] { data.getData() };
    }
    picker.onReceiveValue(uris);
    picker = null;
  }

  @Override public void onBackPressed() {
    web.evaluateJavascript("(()=>{const f=document.getElementById('full');if(f.hidden)return false;f.hidden=true;return true})()",
        r -> { if (!"true".equals(r)) moveTaskToBack(true); });
  }
}
