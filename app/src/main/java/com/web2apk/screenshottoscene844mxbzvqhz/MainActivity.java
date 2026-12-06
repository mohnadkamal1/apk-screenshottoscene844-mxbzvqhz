package com.web2apk.screenshottoscene844mxbzvqhz;

import android.app.Activity;
import android.app.DownloadManager;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.webkit.*;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

public class MainActivity extends Activity {
  static final String START_URL = "https://screenshot-to-scene-8441.lovable.app/";
  private WebView web;
  private ValueCallback<Uri[]> fileCb;
  private SwipeRefreshLayout swipe;

  @Override protected void onCreate(Bundle b) {
    super.onCreate(b);
    web = new WebView(this);
    swipe = new SwipeRefreshLayout(this);
    swipe.addView(web);
    swipe.setOnRefreshListener(() -> web.reload());
    swipe.setOnChildScrollUpCallback((p, c) -> web.getScrollY() > 0);
    setContentView(swipe);
    WebSettings s = web.getSettings();
    s.setJavaScriptEnabled(true);
    s.setDomStorageEnabled(true);
    s.setDatabaseEnabled(true);
    s.setAllowFileAccess(true);
    s.setMediaPlaybackRequiresUserGesture(false);
    s.setMixedContentMode(WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE);
    CookieManager.getInstance().setAcceptCookie(true);
    CookieManager.getInstance().setAcceptThirdPartyCookies(web, true);
    web.setWebViewClient(new WebViewClient() {
      @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
        String u = r.getUrl().toString();
        if (u.startsWith("http://") || u.startsWith("https://")) return false;
        try { startActivity(new Intent(Intent.ACTION_VIEW, r.getUrl())); } catch (Exception e) {}
        return true;
      }
      @Override public void onPageFinished(WebView v, String u) { swipe.setRefreshing(false); CookieManager.getInstance().flush(); }
      @Override public void onReceivedError(WebView v, WebResourceRequest r, WebResourceError e) {
        if (r.isForMainFrame()) v.loadDataWithBaseURL(null, "<html><body style='font-family:sans-serif;text-align:center;padding-top:40%'><h2>No connection</h2><p>Pull down to retry</p></body></html>", "text/html", "utf-8", START_URL);
      }
    });
    web.setWebChromeClient(new WebChromeClient() {
      @Override public boolean onShowFileChooser(WebView v, ValueCallback<Uri[]> cb, FileChooserParams p) {
        fileCb = cb;
        try { startActivityForResult(p.createIntent(), 1); } catch (Exception e) { fileCb = null; return false; }
        return true;
      }
      @Override public void onPermissionRequest(PermissionRequest req) { req.grant(req.getResources()); }
    });
    web.setDownloadListener((dUrl, ua, cd, mime, len) -> {
      try {
        DownloadManager.Request r = new DownloadManager.Request(Uri.parse(dUrl));
        r.setMimeType(mime);
        r.addRequestHeader("cookie", CookieManager.getInstance().getCookie(dUrl));
        r.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
        r.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, URLUtil.guessFileName(dUrl, cd, mime));
        ((DownloadManager) getSystemService(DOWNLOAD_SERVICE)).enqueue(r);
      } catch (Exception e) {
        startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(dUrl)));
      }
    });
    if (b != null) web.restoreState(b); else web.loadUrl(START_URL);
  }

  @Override protected void onActivityResult(int rq, int rc, Intent d) {
    if (rq == 1 && fileCb != null) { fileCb.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(rc, d)); fileCb = null; }
    else super.onActivityResult(rq, rc, d);
  }
  @Override public void onBackPressed() { if (web.canGoBack()) web.goBack(); else super.onBackPressed(); }
  @Override protected void onSaveInstanceState(Bundle o) { super.onSaveInstanceState(o); web.saveState(o); }
}
