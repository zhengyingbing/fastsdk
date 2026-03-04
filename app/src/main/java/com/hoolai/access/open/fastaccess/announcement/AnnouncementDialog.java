//package com.hoolai.access.open.fastaccess.announcement;
//
//import android.app.Dialog;
//import android.content.Context;
//import android.graphics.Bitmap;
//import android.graphics.Color;
//import android.graphics.PorterDuff;
//import android.graphics.drawable.BitmapDrawable;
//import android.graphics.drawable.GradientDrawable;
//import android.os.Bundle;
//import android.text.TextUtils;
//import android.util.DisplayMetrics;
//import android.util.TypedValue;
//import android.view.Gravity;
//import android.view.View;
//import android.view.Window;
//import android.view.WindowManager;
//import android.webkit.WebResourceRequest;
//import android.webkit.WebSettings;
//import android.webkit.WebView;
//import android.webkit.WebViewClient;
//import android.widget.ImageView;
//import android.widget.LinearLayout;
//import android.widget.TextView;
//
//import androidx.annotation.NonNull;
//import androidx.recyclerview.widget.LinearLayoutManager;
//import androidx.recyclerview.widget.RecyclerView;
//
//import com.access.platform.library.model.Announcement;
//import com.access.platform.library.model.AnnouncementCSS;
//import com.access.platform.library.model.AnnouncementData;
//import com.access.platform.library.model.CSSProperty;
//import com.hoolai.access.open.fastaccess.channel.result.AnnouncementResult;
//import com.hoolai.access.open.fastaccess.utils.ColorUtils;
//import com.hoolai.access.open.fastaccess.utils.Logger;
//import com.hoolai.access.open.fastaccess.utils.ResUtils;
//import com.hoolai.access.open.fastaccess.view.RoundLinearLayout;
//import com.hoolai.access.open.fastaccess.view.RoundRecyclerView;
//
//import java.util.ArrayList;
//import java.util.List;
//
///**
// * @author: zyb
// * @desc: 横屏公告弹框
// * @date:
// */
//public class AnnouncementDialog extends Dialog {
//    private final Context context;
//    private final List<AnnouncementResult> announcements;
//    private WebView webView;
//    private AnnouncementTheme theme = new AnnouncementTheme.Builder().build();
//    private int dialogWidth;
//
//    public AnnouncementDialog(@NonNull Context context, AnnouncementData announcementData) {
//        super(context, ResUtils.getStyleId("GameDialogStyle"));
//        this.context = context;
//        if (announcementData == null) {
//            announcements = new ArrayList<>();
//            AnnouncementThemeManager.getInstance().addTheme(theme);
//            dismiss();
//            return;
//        }
//
//
//        //SDK 公告弹窗实现
//        List<AnnouncementResult> data = new ArrayList<>();
//        List<Announcement> list = announcementData.getAnnouncementInfo();
//        if (list != null) {
//            for (Announcement a : list) {
//                String s = "<meta name='viewport' content='width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no'>" +
//                        "<style>" +
//                        "img {max-width:95vw; height:auto;object-fit: contain; border-radius:6px;}" +
//                        "</style>";
//                AnnouncementResult c = new AnnouncementResult(a.getUniqueId(), a.getTitle(), s + a.getContent());
//                data.add(c);
//            }
//        }
//        this.announcements = data;
//        AnnouncementCSS announcementCSS = announcementData.getAnnouncementCss();
//        if (announcementCSS != null) {
//            CSSProperty titleCSS = announcementCSS.getTitle();
//            CSSProperty itemTitleCSS = announcementCSS.getItemTitle();
//            CSSProperty itemDetailCSS = announcementCSS.getItemDetail();
//            CSSProperty backgroundCSS = announcementCSS.getBackground();
//            itemTitleCSS.getWeight();
//            theme = new AnnouncementTheme.Builder()
//                    .bgStartColor(ColorUtils.parseColor(backgroundCSS.getBackgroundColor()))
//                    .bgEndColor(ColorUtils.parseColor(backgroundCSS.getBackgroundColor()))
//                    .bgTransparent(backgroundCSS.getTransparent())
//                    .titleColor(ColorUtils.parseColor(titleCSS.getColor()))
//                    .titleSize(titleCSS.getSize())
//                    .titleWeight(titleCSS.getWeight())
//                    .itemColor(ColorUtils.parseColor(itemTitleCSS.getColor()))
//                    .itemSelectColor(ColorUtils.parseColor(itemTitleCSS.getSelectColor()))
//                    .itemSize(itemTitleCSS.getSize())
//                    .itemWeight(itemTitleCSS.getWeight())
//                    .itemBgTransparent(itemTitleCSS.getTransparent())
//                    .itemBgColor(ColorUtils.parseColor(itemTitleCSS.getBackgroundColor()))
//                    .itemSelectBgColor(ColorUtils.parseColor(itemTitleCSS.getSelectBackgroundColor()))
//                    .bgImgUrl(backgroundCSS.getBackgroundImg())
//                    .itemSelectBgImage(backgroundCSS.getSelectBackgroundImg())
//                    .lineColor(ColorUtils.parseColor(itemTitleCSS.getColor()))
//                    .detailBgColor(ColorUtils.parseColor(itemDetailCSS.getBackgroundColor()))
//                    .detailBgTransparent(itemDetailCSS.getTransparent())
//                    .build();
//
//        }
//        AnnouncementThemeManager.getInstance().addTheme(theme);
//        setCancelable(false);
//        setCanceledOnTouchOutside(false);
//    }
//
//    @Override
//    protected void onCreate(Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//        setContentView(ResUtils.getLayoutId("dialog_game_announcement"));
//        setFixedSize();
//        setupView();
//        if (announcements.size() > 0) {
//            setupRightContent(0, announcements.get(0));
//        }
//    }
//
//    /**
//     * 设置固定的宽高尺寸
//     */
//    private void setFixedSize() {
//        DisplayMetrics displayMetrics = context.getResources().getDisplayMetrics();
//        int screenWidth = displayMetrics.widthPixels;
//        int screenHeight = displayMetrics.heightPixels;
//
//        Window window = getWindow();
//        if (window != null) {
//            WindowManager.LayoutParams params = window.getAttributes();
//            // 计算固定尺寸
//            dialogWidth = (int) (screenWidth * 0.8);
//            int dialogHeight = (int) (screenHeight * 0.8);
//
//            params.width = dialogWidth;
//            params.height = dialogHeight;
//            params.gravity = Gravity.CENTER;
//            window.setAttributes(params);
//        }
//    }
//
//    private void setupView() {
//        RoundLinearLayout parentLayout = findViewById(ResUtils.getViewId("dialog_announcement_layout"));
//        String bgImgUrl = theme.getBgImgUrl();
////        String bgImgUrl = "https://pic1.zhimg.com/v2-6910e3f88a5484360fe2fdf877d716d1_r.jpg";
////        String bgImgUrl = "/storage/emulated/0/0.jpg";
//        if (TextUtils.isEmpty(bgImgUrl)) {
//            parentLayout.setBackgroundColor(theme.getBgStartColor());
//            parentLayout.setAlpha((int) (255 * theme.getBgTransparent()));
//        } else {
//            Logger.i("弹框的宽度：" + dialogWidth);
//            AnnouncementImageLoader loader = new AnnouncementImageLoader();
//            loader.loadImg(bgImgUrl, dialogWidth, new AnnouncementImageLoader.OnBitmapLoadedListener() {
//                @Override
//                public void onBitmapLoaded(Bitmap bitmap) {
////                    parentLayout.setBackground(new RoundBitmap(bitmap, 20));
//                    parentLayout.setBackground(new BitmapDrawable(context.getResources(), bitmap));
//                }
//
//                @Override
//                public void onFailure(Exception e) {
//                    Logger.i("setting bgImage error! \n" + e.getMessage());
//                }
//            });
//        }
//
//        RoundRecyclerView leftRecyclerView = findViewById(ResUtils.getViewId("dialog_announcement_recyclerview"));
//        leftRecyclerView.setLayoutManager(new LinearLayoutManager(context, LinearLayoutManager.VERTICAL, false));
//
//        LinearLayout webViewLayout = findViewById(ResUtils.getViewId("dialog_announcement_webview_layout"));
////        webViewLayout.setBackgroundColor(theme.getDetailBgColor());
//        GradientDrawable drawable2 = new GradientDrawable();
//        drawable2.setColors(new int[]{theme.getDetailBgColor(), theme.getDetailBgColor()});
//        drawable2.setAlpha((int) (255 * theme.getDetailBgTransparent()));
//        drawable2.setCornerRadius(20);
//        webViewLayout.setBackground(drawable2);
//
//        webView = findViewById(ResUtils.getViewId("dialog_announcement_webview"));
//
//        WebSettings settings = webView.getSettings();
//        settings.setSupportZoom(false);
//        settings.setBuiltInZoomControls(false);
//        settings.setDisplayZoomControls(false);
//        // 禁用横向滚动
//        settings.setLayoutAlgorithm(WebSettings.LayoutAlgorithm.NORMAL);
//        // 设置WebView不占用额外空间
//        webView.setVerticalScrollBarEnabled(false);
//        webView.setHorizontalScrollBarEnabled(false);
//        webView.setWebViewClient(new WebViewClient() {
//            @Override
//            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
//                return true;
//            }
//
//            @Override
//            public boolean shouldOverrideUrlLoading(WebView view, String url) {
//                return true;
//            }
//        });
//        webView.setBackgroundColor(Color.TRANSPARENT);
//        webView.setBackgroundResource(android.R.color.transparent);
//
//        TextView titleView = findViewById(ResUtils.getViewId("dialog_announcement_title"));
//        titleView.setTextColor(theme.getTitleColor());
//        titleView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, theme.getTitleSize());
//
//        View lineView = findViewById(ResUtils.getViewId("dialog_announcement"));
//        lineView.setBackgroundColor(theme.getItemBgColor());
//
//        ImageView btnClose = findViewById(ResUtils.getViewId("dialog_announcement_close"));
//        btnClose.setColorFilter(theme.getItemColor(), PorterDuff.Mode.SRC_IN);
//        btnClose.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                dismiss();
//            }
//        });
//
//        // 设置列表适配器
//        AnnouncementAdapter adapter = new AnnouncementAdapter(theme);
//        adapter.addContent(announcements);
//        // 设置分割线
//        AnnouncementDividerDecoration divider = new AnnouncementDividerDecoration.Builder(getContext())
//                .setLineColor(theme.getItemColor())
//                .setShadowColor(theme.getItemBgColor(), theme.getItemBgColor())
//                .setLineHeight(1).build();
//
//        leftRecyclerView.addItemDecoration(divider);
//        leftRecyclerView.setAdapter(adapter);
//        adapter.setSelectedPosition(0);
//        adapter.setOnItemClickListener(new AnnouncementAdapter.OnItemClickListener() {
//            @Override
//            public void onItemClick(int position, AnnouncementResult result) {
//                divider.handleItemClick(leftRecyclerView, position);
//                setupRightContent(position, result);
//            }
//        });
//    }
//
//    private void setupRightContent(int position, AnnouncementResult result) {
//        //启用透明背景开关,硬件加速下的透明支持
//        webView.setLayerType(WebView.LAYER_TYPE_HARDWARE, null);
//        webView.loadDataWithBaseURL(null, result.getContent(), "text/html", "UTF-8", null);
//    }
//
//
//}