package com.hoolai.access.open.fastaccess.view;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.util.DisplayMetrics;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ImageView;
import android.widget.LinearLayout;

import com.hoolai.access.open.fastaccess.utils.ResUtils;

/**
 * 隐私协议弹框
 */
public class WebViewDialog extends Dialog {

    public WebViewDialog(Context context) {
        super(context);
    }

    public WebViewDialog(Context context, int theme) {
        super(context, theme);
    }

    public static class Builder {
        private Context context;
        private String title;
        private String content;

        public Builder(Context context) {
            this.context = context;
        }

        public Builder setMessage(String content) {
            this.content = content;
            return this;
        }

        public Builder setTitle(String title) {
            this.title = title;
            return this;
        }

        public void refresh(){
            if (null != dialog){
                DisplayMetrics metric = new DisplayMetrics();
                ((Activity)context).getWindowManager().getDefaultDisplay().getMetrics(metric);
                int metricWidth = metric.widthPixels; // 屏幕宽度（像素）
                int metricHeight = metric.heightPixels; // 屏幕高度（像素）
//                dialog.dismiss();
                Window window = dialog.getWindow();
                if (window != null){
                    window.setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
                    window.getDecorView().setPadding(0, 0, 0, 0);
                    WindowManager.LayoutParams params = window.getAttributes();
                    params.width = metricWidth;
                    params.height = metricHeight;
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P){
                        WindowManager.LayoutParams lp = window.getAttributes();
                        lp.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
                        window.setAttributes(lp);
                        final View decorView = window.getDecorView();
                        decorView.setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
                    }
                    window.setAttributes(params);
                }

                window.setBackgroundDrawableResource(android.R.color.white);// 去掉dialog的默认背景
            }
        }
        WebViewDialog dialog;
        public WebViewDialog create() {
            dialog  = new WebViewDialog(context, android.R.style.Theme_Translucent_NoTitleBar_Fullscreen);
            LinearLayout parentLayout = new LinearLayout(context);
            parentLayout.setOrientation(LinearLayout.VERTICAL);
            parentLayout.setPadding(20, 20, 20, 20);
            parentLayout.setBackgroundColor(Color.WHITE);
            parentLayout.setGravity(Gravity.CENTER_HORIZONTAL);
            parentLayout.setBackground(createRectangleDrawable(Color.parseColor("#ffffff"),
                    Color.parseColor("#dfe0e5"), 0, 4));
            LinearLayout.LayoutParams lp1 = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            Drawable mLoginBt = context.getResources().getDrawable(ResUtils.getDrawableId("icon_hl_del"));
            ImageView btnImg = new ImageView(context);
            btnImg.setImageDrawable(mLoginBt);
            lp1.gravity = Gravity.LEFT;
            lp1.setMargins(40, 0, 0, 0);
            lp1.width = 80;
            lp1.height = 80;
            btnImg.setLayoutParams(lp1);
            btnImg.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    dialog.dismiss();
                }
            });

            parentLayout.addView(btnImg);

            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT);
            lp.weight = 1;

            WebView webView = new WebView(context);
            webView.setLayoutParams(lp);
            webView.loadUrl(content);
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
            parentLayout.addView(webView);
//            ViewUtils.fullScreenImmersive(parentLayout);
            dialog.setContentView(parentLayout);
            dialog.setCanceledOnTouchOutside(false);
//            dialog.setCancelable(false);
            dialog.show();

            refresh();
            return dialog;
        }

        /**
         * 创建背景颜色
         *
         * @param color       填充色
         * @param strokeColor 线条颜色
         * @param strokeWidth 线条宽度  单位px
         * @param radius      角度  px
         */
        public static GradientDrawable createRectangleDrawable(int color, int strokeColor, int strokeWidth, float radius) {
            try {
                GradientDrawable radiusBg = new GradientDrawable();
                //设置Shape类型
                radiusBg.setShape(GradientDrawable.RECTANGLE);
                //设置填充颜色
                radiusBg.setColor(color);
                //设置线条粗心和颜色,px
                radiusBg.setStroke(strokeWidth, strokeColor);
                //设置圆角角度,如果每个角度都一样,则使用此方法
                radiusBg.setCornerRadius(radius);
                return radiusBg;
            } catch (Exception e) {
                return new GradientDrawable();
            }
        }
    }

}
