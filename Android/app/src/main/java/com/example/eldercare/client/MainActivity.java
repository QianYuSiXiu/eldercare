package com.example.eldercare.client;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.os.Vibrator;
import android.util.Log;
import android.view.View;
import android.webkit.ConsoleMessage;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;

/**
 * Hybrid 混合应用宿主容器。
 *
 * 承载打包进 assets/ 的 Vue 3 会员端（file:///android_asset/index.html），
 * 负责：页面生命周期托管、物理返回键与 Vue Router 后退栈联动、
 * 硬件加速渲染、Console 日志桥接到 Logcat、JSBridge 原生能力预留。
 *
 * 注意：本阶段（阶段一）已用 Retrofit + OkHttp 打通原生网络层，验证了
 * 10.0.2.2 通路与后端接口契约；本容器在此基础上以 WebView 复用 Vue 业务 UI，
 * 实现「Native 验证 → Hybrid 交付」的架构演进。
 */
public class MainActivity extends AppCompatActivity {

    private static final String TAG = "EldercareHybrid";
    private static final String LOCAL_ENTRY_URL = "file:///android_asset/index.html";

    private WebView webView;
    private ProgressBar pbLoading;
    private LinearLayout layoutError;
    private TextView tvErrorMsg;
    private Button btnRetry;

    @SuppressLint({"SetJavaScriptEnabled", "JavascriptInterface"})
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initViews();
        setupWebView();
        setupBackHandler();

        loadVueApp();
    }

    private void initViews() {
        webView = findViewById(R.id.web_view);
        pbLoading = findViewById(R.id.pb_web_loading);
        layoutError = findViewById(R.id.layout_error);
        tvErrorMsg = findViewById(R.id.tv_error_msg);
        btnRetry = findViewById(R.id.btn_retry);

        btnRetry.setOnClickListener(v -> {
            layoutError.setVisibility(View.GONE);
            loadVueApp();
        });
    }

    @SuppressLint("SetJavaScriptEnabled")
    private void setupWebView() {
        WebSettings settings = webView.getSettings();

        // 1. 核心特性支持
        settings.setJavaScriptEnabled(true);                 // 开启 JS（Vue 依赖）
        settings.setDomStorageEnabled(true);                 // 开启 DOM Storage（LocalStorage/Pinia 必备）
        settings.setDatabaseEnabled(true);                   // 开启本地存储
        settings.setAllowFileAccess(true);                   // 允许访问本地文件
        settings.setAllowContentAccess(true);
        settings.setAllowFileAccessFromFileURLs(true);       // file:// 下允许跨文件资源访问
        settings.setAllowUniversalAccessFromFileURLs(true);  // file:// 下允许访问 http 接口（10.0.2.2）

        // 2. 混合内容与安全策略
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);

        // 3. 视口与缩放（保持 App 原生质感，禁双指缩放避免误触）
        settings.setUseWideViewPort(true);
        settings.setLoadWithOverviewMode(true);
        settings.setSupportZoom(false);
        settings.setBuiltInZoomControls(false);

        // 4. 硬件加速渲染
        webView.setLayerType(View.LAYER_TYPE_HARDWARE, null);

        // 5. 注入 JSBridge（供 Vue 调用原生 Toast / 震动等能力）
        webView.addJavascriptInterface(new AndroidBridge(this), "AndroidBridge");

        // 6. WebViewClient：页面加载生命周期
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                // 所有路由切换（Hash）与超链接均在当前 WebView 内打开
                return false;
            }

            @Override
            public void onPageStarted(WebView view, String url, Bitmap favicon) {
                Log.d(TAG, "===> 页面开始加载: " + url);
                pbLoading.setVisibility(View.VISIBLE);
                layoutError.setVisibility(View.GONE);
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                Log.d(TAG, "===> 页面加载完成: " + url);
                pbLoading.setVisibility(View.GONE);
            }

            @Override
            public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                if (request.isForMainFrame()) {
                    Log.e(TAG, "❌ 主页面加载失败: " + error.getDescription());
                    pbLoading.setVisibility(View.GONE);
                    layoutError.setVisibility(View.VISIBLE);
                    tvErrorMsg.setText("加载错误: " + error.getDescription());
                }
            }
        });

        // 7. WebChromeClient：进度回调 + Vue Console 日志桥接
        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView view, int newProgress) {
                pbLoading.setProgress(newProgress);
                if (newProgress >= 100) {
                    pbLoading.setVisibility(View.GONE);
                }
            }

            @Override
            public boolean onConsoleMessage(ConsoleMessage consoleMessage) {
                Log.d(TAG, "[Vue Console] " + consoleMessage.message() +
                        " (来源: " + consoleMessage.sourceId() + ":" + consoleMessage.lineNumber() + ")");
                return true;
            }
        });
    }

    private void setupBackHandler() {
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            private long lastBackPressTime = 0;

            @Override
            public void handleOnBackPressed() {
                if (webView.canGoBack()) {
                    webView.goBack();
                } else {
                    long currentTime = System.currentTimeMillis();
                    if (currentTime - lastBackPressTime < 2000) {
                        finish();
                    } else {
                        lastBackPressTime = currentTime;
                        Toast.makeText(MainActivity.this, "再按一次退出智慧养老社区", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        });
    }

    private void loadVueApp() {
        webView.loadUrl(LOCAL_ENTRY_URL);
    }

    // ================== JSBridge 原生交互桥梁 ==================
    public static class AndroidBridge {
        private final Context context;

        public AndroidBridge(Context context) {
            this.context = context;
        }

        @JavascriptInterface
        public void showToast(String message) {
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show();
        }

        @JavascriptInterface
        public void vibrate(long milliseconds) {
            try {
                Vibrator vibrator = (Vibrator) context.getSystemService(Context.VIBRATOR_SERVICE);
                if (vibrator != null && vibrator.hasVibrator()) {
                    vibrator.vibrate(milliseconds);
                }
            } catch (Exception ignored) {
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (webView != null) webView.onResume();
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (webView != null) webView.onPause();
    }

    @Override
    protected void onDestroy() {
        if (webView != null) {
            webView.destroy();
        }
        super.onDestroy();
    }
}
