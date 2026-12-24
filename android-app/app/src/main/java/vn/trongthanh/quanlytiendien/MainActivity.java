package vn.trongthanh.quanlytiendien;

import android.Manifest;
import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.hardware.biometrics.BiometricPrompt;
import android.hardware.fingerprint.FingerprintManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.CancellationSignal;
import android.security.keystore.KeyPermanentlyInvalidatedException;
import android.view.View;
import android.view.Window;
import android.webkit.CookieManager;
import android.webkit.PermissionRequest;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.JavascriptInterface;
import android.widget.FrameLayout;
import android.widget.ProgressBar;
import android.widget.Toast;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.Executor;

import javax.crypto.Cipher;

public class MainActivity extends Activity {
    private static final int FILE_CHOOSER_REQUEST = 4101;
    private static final int CAMERA_PERMISSION_REQUEST = 4102;
    private static final String WEBSITE_URL = websiteUrl();
    static final String EXTRA_DESTINATION = "website_destination";

    private WebView webView;
    private ProgressBar progressBar;
    private ValueCallback<Uri[]> filePathCallback;
    private PermissionRequest pendingPermissionRequest;
    private String mobileAppCss = "";
    private BiometricCredentialStore biometricCredentialStore;
    private final BiometricJavascriptBridge biometricJavascriptBridge = new BiometricJavascriptBridge();
    private volatile boolean trustedLoginPage;

    private static boolean isEmulator() {
        return Build.FINGERPRINT.startsWith("generic")
                || Build.FINGERPRINT.contains("emulator")
                || Build.MODEL.contains("Emulator")
                || Build.MODEL.contains("Android SDK built for");
    }

    private static String websiteUrl() {
        String configuredUrl = BuildConfig.WEBSITE_URL.trim();
        if (!configuredUrl.isEmpty()) {
            return configuredUrl.endsWith("/") ? configuredUrl : configuredUrl + "/";
        }

        return isEmulator()
            ? "http://10.0.2.2/quanlytiendien/"
            : "http://192.168.1.102/quanlytiendien/";
    }

    static String getWebsiteUrl() {
        return WEBSITE_URL;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Window window = getWindow();
        window.setStatusBarColor(Color.rgb(23, 63, 139));
        window.setNavigationBarColor(Color.WHITE);
        window.getDecorView().setSystemUiVisibility(0);

        FrameLayout root = new FrameLayout(this);
        webView = new WebView(this);
        progressBar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        progressBar.setIndeterminate(false);
        progressBar.setMax(100);
        progressBar.setProgressTintList(android.content.res.ColorStateList.valueOf(Color.rgb(255, 107, 0)));
        progressBar.setProgressBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(219, 234, 248)));
        progressBar.setVisibility(View.GONE);
        root.addView(webView, new FrameLayout.LayoutParams(-1, -1));
        root.addView(progressBar, new FrameLayout.LayoutParams(-1, dp(3)));
        setContentView(root);

        mobileAppCss = loadMobileAppCss();
        biometricCredentialStore = new BiometricCredentialStore(this);
        configureWebView();
        if (savedInstanceState == null) {
            webView.loadUrl(getInitialWebsiteUrl());
        } else {
            webView.restoreState(savedInstanceState);
        }
    }

    private String getInitialWebsiteUrl() {
        String destination = getIntent().getStringExtra(EXTRA_DESTINATION);
        if ("admin".equals(destination)) return WEBSITE_URL + "admin.html";
        if ("customer".equals(destination)) return WEBSITE_URL + "customer.php";
        return WEBSITE_URL;
    }

    private void configureWebView() {
        WebSettings settings = webView.getSettings();
        webView.addJavascriptInterface(biometricJavascriptBridge, "NativeBiometrics");
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setAllowFileAccess(true);
        settings.setAllowContentAccess(true);
        settings.setJavaScriptCanOpenWindowsAutomatically(true);
        settings.setSupportMultipleWindows(false);
        settings.setLoadWithOverviewMode(true);
        settings.setUseWideViewPort(true);
        settings.setBuiltInZoomControls(false);
        settings.setDisplayZoomControls(false);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        settings.setMediaPlaybackRequiresUserGesture(false);

        CookieManager cookies = CookieManager.getInstance();
        cookies.setAcceptCookie(true);
        cookies.setAcceptThirdPartyCookies(webView, true);

        webView.setBackgroundColor(Color.WHITE);
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                return handleNavigation(request.getUrl());
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                return handleNavigation(Uri.parse(url));
            }

            @Override
            public void onPageStarted(WebView view, String url, android.graphics.Bitmap favicon) {
                trustedLoginPage = isTrustedLoginPage(url);
                progressBar.setVisibility(View.VISIBLE);
                super.onPageStarted(view, url, favicon);
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                progressBar.setVisibility(View.GONE);
                CookieManager.getInstance().flush();
                applyMobileAppStyles(view);
                super.onPageFinished(view, url);
            }

            @Override
            public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                if (request.isForMainFrame()) {
                    progressBar.setVisibility(View.GONE);
                    showConnectionError();
                }
                super.onReceivedError(view, request, error);
            }
        });

        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView view, int newProgress) {
                progressBar.setProgress(newProgress);
                progressBar.setVisibility(newProgress >= 100 ? View.GONE : View.VISIBLE);
            }

            @Override
            public boolean onShowFileChooser(WebView view, ValueCallback<Uri[]> callback, FileChooserParams params) {
                if (filePathCallback != null) filePathCallback.onReceiveValue(null);
                filePathCallback = callback;
                try {
                    startActivityForResult(params.createIntent(), FILE_CHOOSER_REQUEST);
                    return true;
                } catch (ActivityNotFoundException exception) {
                    filePathCallback = null;
                    Toast.makeText(MainActivity.this, "Không tìm thấy ứng dụng chọn tệp.", Toast.LENGTH_SHORT).show();
                    return false;
                }
            }

            @Override
            public void onPermissionRequest(PermissionRequest request) {
                runOnUiThread(() -> requestWebPermission(request));
            }

            @Override
            public void onPermissionRequestCanceled(PermissionRequest request) {
                if (pendingPermissionRequest == request) pendingPermissionRequest = null;
            }
        });
    }

    private String loadMobileAppCss() {
        try (InputStream input = getAssets().open("mobile-app.css");
             ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[4096];
            int count;
            while ((count = input.read(buffer)) != -1) output.write(buffer, 0, count);
            return new String(output.toByteArray(), StandardCharsets.UTF_8);
        } catch (IOException exception) {
            return "";
        }
    }

    private void applyMobileAppStyles(WebView view) {
        if (mobileAppCss.isEmpty()) return;
        String css = JSONObject.quote(mobileAppCss);
        String script = "(function(){"
                + "document.documentElement.classList.add('native-mobile-app');"
                + "var style=document.getElementById('native-mobile-app-style');"
                + "if(!style){style=document.createElement('style');style.id='native-mobile-app-style';document.head.appendChild(style);}"
                + "style.textContent=" + css + ";"
                + "})();";
        view.evaluateJavascript(script, null);
    }

    private boolean handleNavigation(Uri uri) {
        String scheme = uri.getScheme() == null ? "" : uri.getScheme().toLowerCase();
        if (scheme.equals("http") || scheme.equals("https")) {
            String host = uri.getHost() == null ? "" : uri.getHost().toLowerCase();
            String appHost = Uri.parse(WEBSITE_URL).getHost().toLowerCase();
            if (host.equals(appHost) || (isEmulator() && host.equals("localhost"))) return false;
        }

        try {
            startActivity(new Intent(Intent.ACTION_VIEW, uri));
        } catch (ActivityNotFoundException exception) {
            Toast.makeText(this, "Không thể mở liên kết này.", Toast.LENGTH_SHORT).show();
        }
        return true;
    }

    private boolean isTrustedLoginPage(String url) {
        if (url == null) return false;
        Uri page = Uri.parse(url);
        Uri app = Uri.parse(WEBSITE_URL);
        String path = page.getPath() == null ? "" : page.getPath();
        return "https".equalsIgnoreCase(page.getScheme())
                && app.getHost() != null
                && app.getHost().equalsIgnoreCase(page.getHost())
                && path.endsWith("/login.html");
    }

    private boolean isFingerprintAvailable() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P
                || !getPackageManager().hasSystemFeature(PackageManager.FEATURE_FINGERPRINT)) return false;
        FingerprintManager fingerprintManager = getSystemService(FingerprintManager.class);
        return fingerprintManager != null
                && fingerprintManager.isHardwareDetected()
                && fingerprintManager.hasEnrolledFingerprints();
    }

    private void authenticateCredentials(String payload, boolean saving) {
        if (!trustedLoginPage) return;
        if (!isFingerprintAvailable()) {
            notifyBiometricResult("unavailable", null, null);
            return;
        }

        final Cipher cipher;
        try {
            if (saving) {
                cipher = biometricCredentialStore.createEncryptionCipher();
            } else {
                if (!biometricCredentialStore.hasCredentials()) {
                    notifyBiometricResult("missing", null, null);
                    return;
                }
                cipher = biometricCredentialStore.createDecryptionCipher();
            }
        } catch (KeyPermanentlyInvalidatedException exception) {
            biometricCredentialStore.clear();
            notifyBiometricResult("invalidated", null, null);
            return;
        } catch (Exception exception) {
            notifyBiometricResult("error", null, null);
            return;
        }

        Executor executor = getMainExecutor();
        BiometricPrompt prompt = new BiometricPrompt.Builder(this)
                .setTitle(getString(saving ? R.string.biometric_enable_title : R.string.biometric_login_title))
                .setSubtitle(getString(saving ? R.string.biometric_enable_subtitle : R.string.biometric_login_subtitle))
                .setNegativeButton(getString(R.string.biometric_cancel), executor,
                        (dialog, which) -> notifyBiometricResult("cancelled", null, null))
                .build();
        CancellationSignal cancellationSignal = new CancellationSignal();
        prompt.authenticate(new BiometricPrompt.CryptoObject(cipher), cancellationSignal, executor,
                new BiometricPrompt.AuthenticationCallback() {
                    @Override
                    public void onAuthenticationSucceeded(BiometricPrompt.AuthenticationResult result) {
                        super.onAuthenticationSucceeded(result);
                        try {
                            Cipher authenticatedCipher = result.getCryptoObject().getCipher();
                            if (saving) {
                                biometricCredentialStore.save(authenticatedCipher, payload);
                                notifyBiometricResult("enabled", payload, null);
                            } else {
                                notifyBiometricResult("login", null,
                                        biometricCredentialStore.decrypt(authenticatedCipher));
                            }
                        } catch (KeyPermanentlyInvalidatedException exception) {
                            biometricCredentialStore.clear();
                            notifyBiometricResult("invalidated", null, null);
                        } catch (Exception exception) {
                            notifyBiometricResult("error", null, null);
                        }
                    }

                    @Override
                    public void onAuthenticationError(int errorCode, CharSequence errString) {
                        super.onAuthenticationError(errorCode, errString);
                        if (errorCode == BiometricPrompt.BIOMETRIC_ERROR_USER_CANCELED
                            || errorCode == BiometricPrompt.BIOMETRIC_ERROR_CANCELED) {
                            notifyBiometricResult("cancelled", null, null);
                        } else {
                            notifyBiometricResult("error", null, errString == null
                                    ? getString(R.string.biometric_auth_failed) : errString.toString());
                        }
                    }
                });
    }

    private void notifyBiometricResult(String action, String payload, String message) {
        if (webView == null || !trustedLoginPage) return;
        try {
            JSONObject result = new JSONObject().put("action", action);
            if (payload != null) result.put("payload", payload);
            if (message != null) result.put("message", message);
            webView.evaluateJavascript("window.onNativeBiometricResult && window.onNativeBiometricResult("
                    + result + ");", null);
        } catch (Exception ignored) {
        }
    }

    private final class BiometricJavascriptBridge {
        @JavascriptInterface
        public boolean isFingerprintAvailable() {
            return trustedLoginPage && MainActivity.this.isFingerprintAvailable();
        }

        @JavascriptInterface
        public boolean hasSavedCredentials() {
            return trustedLoginPage && biometricCredentialStore.hasCredentials();
        }

        @JavascriptInterface
        public void enableFingerprintLogin(String payload) {
            if (!trustedLoginPage) return;
            runOnUiThread(() -> authenticateCredentials(payload, true));
        }

        @JavascriptInterface
        public void authenticateSavedCredentials() {
            if (!trustedLoginPage) return;
            runOnUiThread(() -> authenticateCredentials(null, false));
        }

        @JavascriptInterface
        public void clearSavedCredentials() {
            if (trustedLoginPage) biometricCredentialStore.clear();
        }
    }

    private void requestWebPermission(PermissionRequest request) {
        boolean requestsCamera = false;
        for (String resource : request.getResources()) {
            if (PermissionRequest.RESOURCE_VIDEO_CAPTURE.equals(resource)) requestsCamera = true;
        }
        if (!requestsCamera) {
            request.deny();
            return;
        }

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M
                || checkSelfPermission(Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            grantCamera(request);
            return;
        }

        pendingPermissionRequest = request;
        requestPermissions(new String[]{Manifest.permission.CAMERA}, CAMERA_PERMISSION_REQUEST);
    }

    private void grantCamera(PermissionRequest request) {
        for (String resource : request.getResources()) {
            if (!PermissionRequest.RESOURCE_VIDEO_CAPTURE.equals(resource)) {
                request.deny();
                return;
            }
        }
        request.grant(new String[]{PermissionRequest.RESOURCE_VIDEO_CAPTURE});
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode != CAMERA_PERMISSION_REQUEST || pendingPermissionRequest == null) return;
        PermissionRequest request = pendingPermissionRequest;
        pendingPermissionRequest = null;
        if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            grantCamera(request);
        } else {
            request.deny();
            Toast.makeText(this, "Cần quyền camera để dùng đăng nhập khuôn mặt.", Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != FILE_CHOOSER_REQUEST || filePathCallback == null) return;
        Uri[] results = WebChromeClient.FileChooserParams.parseResult(resultCode, data);
        filePathCallback.onReceiveValue(results);
        filePathCallback = null;
    }

    private void showConnectionError() {
        String html = "<html><meta name='viewport' content='width=device-width,initial-scale=1'>"
                + "<body style='font-family:sans-serif;background:#eef4f8;color:#172b4d;padding:32px'>"
                + "<button id='languageToggle' style='float:right;background:white;color:#173f8b;border:1px solid #ccd7e5;border-radius:8px;padding:10px 12px'></button>"
                + "<h2 id='offlineTitle'></h2>"
                + "<p id='offlineMessage'></p>"
                + "<button id='retryButton' style='background:#ff6b00;color:white;border:0;border-radius:8px;padding:14px 20px' "
                + "onclick='location.href=\"" + WEBSITE_URL + "\"'>Thử kết nối lại</button>"
                + "<script>"
                + "var language=localStorage.getItem('quanlytiendien-language')==='en'?'en':'vi';"
                + "var copy={vi:{title:'Không kết nối được máy chủ',message:'Hãy bật Apache trong XAMPP và kiểm tra điện thoại đang cùng Wi-Fi với máy tính.',retry:'Thử kết nối lại',toggle:'English'},en:{title:'Unable to connect to the server',message:'Start Apache in XAMPP and make sure your phone is on the same Wi-Fi network as your computer.',retry:'Try again',toggle:'Tiếng Việt'}};"
                + "function applyLanguage(){var text=copy[language];document.documentElement.lang=language;document.getElementById('offlineTitle').textContent=text.title;document.getElementById('offlineMessage').textContent=text.message;document.getElementById('retryButton').textContent=text.retry;document.getElementById('languageToggle').textContent=text.toggle;}"
                + "document.getElementById('languageToggle').onclick=function(){language=language==='en'?'vi':'en';localStorage.setItem('quanlytiendien-language',language);applyLanguage();};applyLanguage();"
                + "</script>"
                + "</body></html>";
        webView.loadDataWithBaseURL(WEBSITE_URL, html, "text/html", "UTF-8", null);
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        webView.saveState(outState);
        super.onSaveInstanceState(outState);
    }

    @Override
    protected void onPause() {
        CookieManager.getInstance().flush();
        webView.onPause();
        super.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        webView.onResume();
    }

    @Override
    public void onBackPressed() {
        if (webView != null && webView.canGoBack()) {
            webView.goBack();
            return;
        }
        super.onBackPressed();
    }

    @Override
    protected void onDestroy() {
        if (filePathCallback != null) filePathCallback.onReceiveValue(null);
        if (pendingPermissionRequest != null) pendingPermissionRequest.deny();
        if (webView != null) {
            webView.stopLoading();
            webView.setWebChromeClient(null);
            webView.setWebViewClient(null);
            webView.destroy();
        }
        super.onDestroy();
    }
}
