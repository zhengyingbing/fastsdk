package com.hoolai.access.open.fastaccess.view;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.ImageView;

import com.hoolai.access.open.fastaccess.utils.Logger;
import com.hoolai.access.open.fastaccess.utils.ResUtils;
import com.hoolai.access.open.fastaccess.utils.ScreenUtils;

/**
 * @author: zhengyingbing
 * @desc: 隐私协议弹框
 * @date: 2022/10/20 15:28
 */
public class HLWebViewDialog extends Dialog {

    private WebView webView;
    private String titleStr, url;
    private Context mContext;

    public HLWebViewDialog(Context context) {
        super(context, ResUtils.getStyleId("HlSplashTransparent"));
        mContext = context;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(ResUtils.getLayoutId("hl_webview_dialog"));
        setCanceledOnTouchOutside(false);
        initView();
    }

    private void initView() {
        FrameLayout frameLayout = findViewById(ResUtils.getViewId("hl_webview_dialog_layout"));
        webView = findViewById(ResUtils.getViewId("hl_webview_dialog_webview"));
        frameLayout.setPadding(0, ScreenUtils.getStatusBarHeight((Activity)mContext), 0, 0);
        frameLayout.postInvalidate();
        ImageView closeBtn = findViewById(ResUtils.getViewId("hl_webview_dialog_btn"));
        closeBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismiss();
            }
        });
        webView.loadUrl(url);
        WebSettings settings = webView.getSettings();
        settings.setTextZoom(100);//缩放比例
        settings.setUseWideViewPort(true);
        settings.setLoadWithOverviewMode(true);
        settings.setAllowContentAccess(true);
        webView.setWebViewClient(new WebViewClient(){

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                view.loadUrl(url);
                return true;
            }
        });
    }


    public HLWebViewDialog setTitle(String title){
        if(TextUtils.isEmpty(title)){
            titleStr = "温馨提示";
        }else{
            titleStr = title;
        }
        return this;
    }

    public HLWebViewDialog setWebUrl(String webUrl){
        if(TextUtils.isEmpty(webUrl)){
            Logger.i("链接为空了");
            dismiss();
        }else{
            url = webUrl;
        }
        return this;
    }

}
