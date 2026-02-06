package com.hoolai.access.open.fastaccess.webview;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.res.Resources;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ImageView;

import com.hoolai.access.open.fastaccess.channel.FastSdk;
import com.hoolai.access.open.fastaccess.utils.Logger;
import com.hoolai.access.open.fastaccess.utils.ResUtils;

public class HLBrowserActivity extends Activity {

    private static final String URL = "webUrl";
    private WebView webView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        View decorView = getWindow().getDecorView();
        int uiOptions = View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN;
        decorView.setSystemUiVisibility(uiOptions);
        setContentView(ResUtils.getLayoutId("hl_webview_dialog"));
        webView = findViewById(ResUtils.getViewId("hl_webview_dialog_webview"));
        ImageView closeBtn = findViewById(ResUtils.getViewId("hl_webview_dialog_btn"));

        Intent intent = getIntent();
        String url = intent.getStringExtra(URL);
        if (TextUtils.isEmpty(url)) {
            Logger.i("url is null");
            finish();
        }
        String gameNotify = intent.getStringExtra("gameNotify");
        closeBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!TextUtils.isEmpty(gameNotify) && "true".equals(gameNotify)) {
                    if (FastSdk.hlGameListener != null) {
                        FastSdk.hlGameListener.Close();
                    }
                }
                finish();
            }
        });
        webView.loadUrl(url);
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setTextZoom(100);//缩放比例
        settings.setUseWideViewPort(true);
        settings.setLoadWithOverviewMode(true);
        settings.setAllowContentAccess(true);
        settings.setDomStorageEnabled(true);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);

        webView.setWebViewClient(new WebViewClient() {

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                view.loadUrl(url);
                return true;
            }
        });
    }

    public static void start(Context context, String url) {
        Intent starter = new Intent(context, HLBrowserActivity.class);
        starter.putExtra(URL, url);
        context.startActivity(starter);
    }

    public static void start(Activity activity, Intent intent) {
        activity.startActivity(intent);
    }


    @Override
    public Resources.Theme getTheme() {
        Resources.Theme theme = super.getTheme();
        theme.applyStyle(android.R.style.Theme_NoTitleBar_Fullscreen, true);
        return theme;
    }

}
