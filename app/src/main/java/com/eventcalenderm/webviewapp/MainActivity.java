
package com.eventcalenderm.webviewapp;

import android.Manifest;
import android.app.Activity;
import android.app.DownloadManager;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.ClipData;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.net.Uri;
import android.net.http.SslError;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.database.Cursor;
import android.webkit.CookieManager;
import android.webkit.DownloadListener;
import android.webkit.PermissionRequest;
import android.webkit.SslErrorHandler;
import android.webkit.URLUtil;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Toast;
import android.view.KeyEvent;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends Activity {

    private static final String HOME_URL =
        "https://script.google.com/macros/s/AKfycbx10qxP0XUh3Yke0J2pU2mmDeHxSpeC4UbhluBQv6OJeOeeDXTZDrGEjOkrD_QzdhDq/exec";

    private static final int FILE_CHOOSER_REQUEST = 1001;
    private static final int WEB_PERMISSION_REQUEST = 1002;

    private static final String PREFS = "EventCalenderPrefs";
    private static final String DOWNLOAD_ID = "last_download_id";

    private WebView webView;
    private ProgressBar progressBar;

    private ValueCallback<Uri[]> filePathCallback;
    private PermissionRequest pendingWebPermission;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        createInterface();
        configureWebView();

        if (savedInstanceState == null) {
            webView.loadUrl(HOME_URL);
        } else {
            if (webView.restoreState(savedInstanceState) == null) {
                webView.loadUrl(HOME_URL);
            }
        }
    }

    private void createInterface() {

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.WHITE);

        LinearLayout toolbar = new LinearLayout(this);
        toolbar.setOrientation(LinearLayout.HORIZONTAL);
        toolbar.setPadding(4, 2, 4, 2);
        toolbar.setBackgroundColor(Color.rgb(18, 59, 104));

        Button homeButton = makeButton("হোম");
        Button reloadButton = makeButton("রিফ্রেশ");
        Button shareButton = makeButton("শেয়ার");

        toolbar.addView(homeButton,
            new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1));

        toolbar.addView(reloadButton,
            new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1));

        toolbar.addView(shareButton,
            new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1));

        progressBar = new ProgressBar(this, null,
            android.R.attr.progressBarStyleHorizontal);

        progressBar.setMax(100);
        progressBar.setVisibility(ProgressBar.GONE);

        webView = new WebView(this);

        root.addView(toolbar);

        root.addView(progressBar,
            new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 3));

        root.addView(webView,
            new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1));

        setContentView(root);

        homeButton.setOnClickListener(v -> webView.loadUrl(HOME_URL));

        reloadButton.setOnClickListener(v -> webView.reload());

        shareButton.setOnClickListener(v -> shareDownloadedPdfOrPage());
    }

    private Button makeButton(String text) {

        Button button = new Button(this);
        button.setText(text);
        button.setTextColor(Color.WHITE);
        button.setAllCaps(false);
        button.setTextSize(13);
        button.setBackgroundColor(Color.TRANSPARENT);

        return button;
    }

    private void configureWebView() {

        WebSettings settings = webView.getSettings();

        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setAllowContentAccess(true);
        settings.setAllowFileAccess(false);
        settings.setJavaScriptCanOpenWindowsAutomatically(true);
        settings.setSupportMultipleWindows(false);
        settings.setLoadWithOverviewMode(true);
        settings.setUseWideViewPort(true);
        settings.setBuiltInZoomControls(false);
        settings.setDisplayZoomControls(false);
        settings.setCacheMode(WebSettings.LOAD_DEFAULT);
        settings.setMixedContentMode(
            WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        settings.setGeolocationEnabled(false);

        CookieManager cookies = CookieManager.getInstance();
        cookies.setAcceptCookie(true);
        cookies.setAcceptThirdPartyCookies(webView, true);

        webView.setWebViewClient(new WebViewClient() {

            @Override
            public boolean shouldOverrideUrlLoading(
                    WebView view, WebResourceRequest request) {
                return handleUrl(request.getUrl());
            }

            @Override
            public boolean shouldOverrideUrlLoading(
                    WebView view, String url) {
                return handleUrl(Uri.parse(url));
            }

            @Override
            public void onReceivedSslError(
                    WebView view,
                    SslErrorHandler handler,
                    SslError error) {

                handler.cancel();

                Toast.makeText(MainActivity.this,
                    "নিরাপদ সংযোগ স্থাপন করা যায়নি। পরে আবার চেষ্টা করুন।",
                    Toast.LENGTH_LONG).show();
            }
        });

        webView.setWebChromeClient(new WebChromeClient() {

            @Override
            public void onProgressChanged(WebView view, int progress) {

                progressBar.setProgress(progress);

                progressBar.setVisibility(
                    progress >= 100
                        ? ProgressBar.GONE
                        : ProgressBar.VISIBLE);
            }

            @Override
            public boolean onShowFileChooser(
                    WebView view,
                    ValueCallback<Uri[]> callback,
                    FileChooserParams params) {

                if (filePathCallback != null) {
                    filePathCallback.onReceiveValue(null);
                }

                filePathCallback = callback;

                try {
                    Intent intent = params.createIntent();

                    startActivityForResult(
                        intent, FILE_CHOOSER_REQUEST);

                    return true;

                } catch (Exception e) {

                    filePathCallback = null;

                    Toast.makeText(MainActivity.this,
                        "ফাইল নির্বাচন করার অ্যাপ পাওয়া যায়নি",
                        Toast.LENGTH_LONG).show();

                    return false;
                }
            }

            @Override
            public void onPermissionRequest(PermissionRequest request) {
                runOnUiThread(() -> requestWebPermissions(request));
            }

            @Override
            public void onPermissionRequestCanceled(
                    PermissionRequest request) {

                if (pendingWebPermission == request) {
                    pendingWebPermission = null;
                }
            }
        });

        webView.setDownloadListener(
            (url, userAgent, contentDisposition, mimeType, length) ->
                downloadFile(url, userAgent, contentDisposition, mimeType)
        );
    }

    // Camera এবং Microphone Permission

    private void requestWebPermissions(PermissionRequest request) {

        List<String> permissions = new ArrayList<>();

        for (String resource : request.getResources()) {

            if (PermissionRequest.RESOURCE_VIDEO_CAPTURE.equals(resource)) {
                permissions.add(Manifest.permission.CAMERA);
            }

            if (PermissionRequest.RESOURCE_AUDIO_CAPTURE.equals(resource)) {
                permissions.add(Manifest.permission.RECORD_AUDIO);
            }
        }

        if (permissions.isEmpty()) {
            request.deny();
            return;
        }

        List<String> missing = new ArrayList<>();

        for (String permission : permissions) {

            if (checkSelfPermission(permission)
                    != PackageManager.PERMISSION_GRANTED) {

                missing.add(permission);
            }
        }

        if (!missing.isEmpty()
                && Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {

            pendingWebPermission = request;

            requestPermissions(
                missing.toArray(new String[0]),
                WEB_PERMISSION_REQUEST);

        } else {

            grantWebResourcesIfAllowed(request);
        }
    }

    private void grantWebResourcesIfAllowed(PermissionRequest request) {

        List<String> granted = new ArrayList<>();

        for (String resource : request.getResources()) {

            if (PermissionRequest.RESOURCE_VIDEO_CAPTURE.equals(resource)
                    && checkSelfPermission(Manifest.permission.CAMERA)
                    == PackageManager.PERMISSION_GRANTED) {

                granted.add(resource);
            }

            if (PermissionRequest.RESOURCE_AUDIO_CAPTURE.equals(resource)
                    && checkSelfPermission(Manifest.permission.RECORD_AUDIO)
                    == PackageManager.PERMISSION_GRANTED) {

                granted.add(resource);
            }
        }

        if (granted.isEmpty()) {
            request.deny();
        } else {
            request.grant(granted.toArray(new String[0]));
        }
    }

    // Web এবং External Link

    private boolean handleUrl(Uri uri) {

        String scheme = uri.getScheme() == null
            ? ""
            : uri.getScheme().toLowerCase();

        if ("http".equals(scheme) || "https".equals(scheme)) {

            String host = uri.getHost() == null
                ? ""
                : uri.getHost().toLowerCase();

            if (isAllowedWebHost(host)) {
                return false;
            }

            openExternal(new Intent(Intent.ACTION_VIEW, uri));
            return true;
        }

        if ("tel".equals(scheme)) {

            openExternal(new Intent(Intent.ACTION_DIAL, uri));
            return true;
        }

        if ("intent".equals(scheme)) {

            try {
                Intent intent = Intent.parseUri(
                    uri.toString(), Intent.URI_INTENT_SCHEME);

                intent.addCategory(Intent.CATEGORY_BROWSABLE);
                intent.setComponent(null);
                intent.setSelector(null);

                if (intent.resolveActivity(getPackageManager()) != null) {
                    startActivity(intent);
                } else {
                    String fallback = intent.getStringExtra(
                        "browser_fallback_url");

                    if (fallback != null) {
                        webView.loadUrl(fallback);
                    }
                }

            } catch (Exception e) {
                showMessage("লিংকটি খোলা যাচ্ছে না");
            }

            return true;
        }

        if ("mailto".equals(scheme)
                || "sms".equals(scheme)
                || "smsto".equals(scheme)
                || "geo".equals(scheme)
                || "whatsapp".equals(scheme)) {

            openExternal(new Intent(Intent.ACTION_VIEW, uri));
            return true;
        }

        return true;
    }

    private boolean isAllowedWebHost(String host) {

        return host.equals("script.google.com")
            || host.equals("script.googleusercontent.com")
            || host.equals("accounts.google.com")
            || host.equals("google.com")
            || host.endsWith(".google.com")
            || host.endsWith(".googleusercontent.com");
    }

    private void openExternal(Intent intent) {

        try {

            startActivity(intent);

        } catch (ActivityNotFoundException e) {

            showMessage("এই লিংক খোলার উপযুক্ত অ্যাপ পাওয়া যায়নি");
        }
    }

    // File Download

    private void downloadFile(
            String url,
            String userAgent,
            String contentDisposition,
            String mimeType) {

        try {

            DownloadManager.Request request =
                new DownloadManager.Request(Uri.parse(url));

            String fileName = URLUtil.guessFileName(
                url, contentDisposition, mimeType);

            fileName = fileName.replaceAll("[\\\\/:*?\"<>|]", "_");

            request.setTitle(fileName);
            request.setDescription(
                "Event Calender M থেকে ডাউনলোড হচ্ছে");

            if (mimeType != null) {
                request.setMimeType(mimeType);
            }

            if (userAgent != null) {
                request.addRequestHeader("User-Agent", userAgent);
            }

            String cookie = CookieManager.getInstance().getCookie(url);

            if (cookie != null) {
                request.addRequestHeader("Cookie", cookie);
            }

            request.setNotificationVisibility(
                DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);

            request.setDestinationInExternalPublicDir(
                Environment.DIRECTORY_DOWNLOADS, fileName);

            DownloadManager manager =
                (DownloadManager) getSystemService(DOWNLOAD_SERVICE);

            if (manager == null) {
                throw new IllegalStateException("Download service unavailable");
            }

            long id = manager.enqueue(request);

            SharedPreferences preferences =
                getSharedPreferences(PREFS, MODE_PRIVATE);

            preferences.edit().putLong(DOWNLOAD_ID, id).apply();

            showMessage("ডাউনলোড শুরু হয়েছে। Downloads ফোল্ডার দেখুন।");

        } catch (Exception e) {

            showMessage("ডাউনলোড শুরু করা যায়নি। আবার চেষ্টা করুন।");
        }
    }

    // Download করা PDF Share

    private void shareDownloadedPdfOrPage() {

        SharedPreferences preferences =
            getSharedPreferences(PREFS, MODE_PRIVATE);

        long id = preferences.getLong(DOWNLOAD_ID, -1);

        if (id != -1) {

            DownloadManager manager =
                (DownloadManager) getSystemService(DOWNLOAD_SERVICE);

            if (manager != null) {

                DownloadManager.Query query =
                    new DownloadManager.Query();

                query.setFilterById(id);

                try (Cursor cursor = manager.query(query)) {

                    if (cursor != null && cursor.moveToFirst()) {

                        int status = cursor.getInt(
                            cursor.getColumnIndexOrThrow(
                                DownloadManager.COLUMN_STATUS));

                        if (status == DownloadManager.STATUS_SUCCESSFUL) {

                            String mime = cursor.getString(
                                cursor.getColumnIndexOrThrow(
                                    DownloadManager.COLUMN_MEDIA_TYPE));

                            Uri fileUri = manager.getUriForDownloadedFile(id);

                            if (fileUri != null
                                    && (isPdf(mime) || isPdfUri(fileUri))) {

                                sharePdf(fileUri);
                                return;
                            }
                        }

                        if (status == DownloadManager.STATUS_RUNNING
                                || status == DownloadManager.STATUS_PENDING) {

                            showMessage("ডাউনলোড সম্পন্ন হলে PDF শেয়ার করুন।");
                            return;
                        }
                    }
                } catch (Exception e) {
                    // Fall back to webpage sharing
                }
            }
        }

        shareCurrentPage();
    }

    private boolean isPdf(String mime) {
        return mime != null && mime.toLowerCase().contains("pdf");
    }

    private boolean isPdfUri(Uri uri) {

        String name = uri.getLastPathSegment();

        return name != null && name.toLowerCase().endsWith(".pdf");
    }

    private void sharePdf(Uri uri) {

        Intent share = new Intent(Intent.ACTION_SEND);

        share.setType("application/pdf");
        share.putExtra(Intent.EXTRA_STREAM, uri);
        share.putExtra(Intent.EXTRA_SUBJECT, "Event Calender M PDF");

        share.setClipData(
            ClipData.newUri(getContentResolver(), "PDF", uri));

        share.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

        try {

            startActivity(Intent.createChooser(
                share, "PDF শেয়ার করুন"));

        } catch (ActivityNotFoundException e) {

            showMessage("PDF শেয়ার করার অ্যাপ পাওয়া যায়নি");
        }
    }

    // ওয়েবসাইটের লিংক Share

    private void shareCurrentPage() {

        String url = webView.getUrl() == null
            ? HOME_URL
            : webView.getUrl();

        Intent share = new Intent(Intent.ACTION_SEND);

        share.setType("text/plain");
        share.putExtra(Intent.EXTRA_SUBJECT, "Event Calender M");
        share.putExtra(Intent.EXTRA_TEXT, url);

        startActivity(Intent.createChooser(
            share, "লিংক শেয়ার করুন"));
    }

    private void showMessage(String message) {

        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }

    // File Chooser Result

    @Override
    protected void onActivityResult(
            int requestCode, int resultCode, Intent data) {

        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == FILE_CHOOSER_REQUEST
                && filePathCallback != null) {

            Uri[] results = null;

            if (resultCode == RESULT_OK && data != null) {

                if (data.getData() != null) {

                    results = new Uri[]{data.getData()};

                } else if (data.getClipData() != null) {

                    int count = data.getClipData().getItemCount();

                    results = new Uri[count];

                    for (int i = 0; i < count; i++) {
                        results[i] =
                            data.getClipData().getItemAt(i).getUri();
                    }
                }
            }

            filePathCallback.onReceiveValue(results);
            filePathCallback = null;
        }
    }

    // Permission Result

    @Override
    public void onRequestPermissionsResult(
            int requestCode,
            String[] permissions,
            int[] grantResults) {

        super.onRequestPermissionsResult(
            requestCode, permissions, grantResults);

        if (requestCode == WEB_PERMISSION_REQUEST
                && pendingWebPermission != null) {

            PermissionRequest request = pendingWebPermission;
            pendingWebPermission = null;

            grantWebResourcesIfAllowed(request);
        }
    }

    // Android Back Button

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {

        if (keyCode == KeyEvent.KEYCODE_BACK
                && webView != null
                && webView.canGoBack()) {

            webView.goBack();
            return true;
        }

        return super.onKeyDown(keyCode, event);
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {

        if (webView != null) {
            webView.saveState(outState);
        }

        super.onSaveInstanceState(outState);
    }

    @Override
    protected void onDestroy() {

        if (filePathCallback != null) {
            filePathCallback.onReceiveValue(null);
            filePathCallback = null;
        }

        if (pendingWebPermission != null) {
            pendingWebPermission.deny();
            pendingWebPermission = null;
        }

        if (webView != null) {

            webView.stopLoading();
            webView.setWebChromeClient(null);
            webView.setWebViewClient(null);
            webView.destroy();
            webView = null;
        }

        super.onDestroy();
    }
}
