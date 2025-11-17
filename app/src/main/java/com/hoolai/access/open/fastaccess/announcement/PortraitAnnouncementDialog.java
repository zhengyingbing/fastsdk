package com.hoolai.access.open.fastaccess.announcement;

import android.app.Dialog;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.webkit.WebView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.access.platform.library.model.Announcement;
import com.access.platform.library.model.AnnouncementCSS;
import com.access.platform.library.model.AnnouncementData;
import com.access.platform.library.model.CSSProperty;
import com.hoolai.access.open.fastaccess.channel.result.AnnouncementResult;
import com.hoolai.access.open.fastaccess.utils.ColorUtils;
import com.hoolai.access.open.fastaccess.utils.Logger;
import com.hoolai.access.open.fastaccess.utils.ResUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * @author: zyb
 * @desc: 游戏公告弹框-竖屏
 * @date:
 */
public class PortraitAnnouncementDialog extends Dialog {
    private final Context context;
    private final List<AnnouncementResult> announcements;

    private final AnnouncementTheme theme;
    private int dialogWidth;
    private int dialogHeight;

    public PortraitAnnouncementDialog(@NonNull Context context, AnnouncementData announcementData) {
        super(context, ResUtils.getStyleId("GameDialogStyle"));
        this.context = context;
        //SDK 公告弹窗实现
        List<AnnouncementResult> data = new ArrayList<>();
        List<Announcement> list = announcementData.getAnnouncementInfo();
        if (list != null) {
            Logger.i("获取通知公告数量：" + list.size());
            for (Announcement a : announcementData.getAnnouncementInfo()) {
                String s = "<meta name='viewport' content='width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no'>" +
                        "<style>" +
                        "img {max-width:95vw; height:auto;object-fit: contain; border-radius:6px;}" +
                        "</style>";
                AnnouncementResult c = new AnnouncementResult(a.getUniqueId(), a.getTitle(), s + a.getContent());
                data.add(c);
            }
        }
        this.announcements = data;
        CSSProperty titleCSS = announcementData.getAnnouncementCss().getTitle();
        CSSProperty itemTitleCSS = announcementData.getAnnouncementCss().getItemTitle();
        CSSProperty itemDetailCSS = announcementData.getAnnouncementCss().getItemDetail();
        CSSProperty backgroundCSS = announcementData.getAnnouncementCss().getBackground();
        theme = new AnnouncementTheme.Builder()
                .bgStartColor(ColorUtils.parseColor(backgroundCSS.getBackgroundColor()))
                .bgEndColor(ColorUtils.parseColor(backgroundCSS.getBackgroundColor()))
                .bgTransparent((int) (255 * backgroundCSS.getTransparent()))
                .titleColor(ColorUtils.parseColor(titleCSS.getColor()))
                .titleSize(titleCSS.getSize())
                .titleWeight(titleCSS.getWeight())
                .itemColor(ColorUtils.parseColor(itemTitleCSS.getColor()))
                .itemSelectColor(ColorUtils.parseColor(itemTitleCSS.getSelectColor()))
                .itemSize(itemTitleCSS.getSize())
                .itemWeight(itemTitleCSS.getWeight())
                .itemBgTransparent((int) (255 * itemTitleCSS.getTransparent()))
                .itemBgColor(ColorUtils.parseColor(itemTitleCSS.getBackgroundColor()))
                .itemSelectBgColor(ColorUtils.parseColor(itemTitleCSS.getSelectBackgroundColor()))
                .itemSelectBgImage(itemTitleCSS.getSelectBackgroundImg())
                .lineColor(ColorUtils.parseColor("#333333"))
                .bgImgUrl(backgroundCSS.getBackgroundImg())
                .build();
        AnnouncementThemeManager.getInstance().addTheme(theme);
        setCancelable(false);
        setCanceledOnTouchOutside(false);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(ResUtils.getLayoutId("dialog_portrait_announcement"));
        setFixedSize();
        setupView();
    }
    /**
     * 设置固定的宽高尺寸
     */
    private void setFixedSize() {
        DisplayMetrics displayMetrics = context.getResources().getDisplayMetrics();
        int screenWidth = displayMetrics.widthPixels;
        int screenHeight = displayMetrics.heightPixels;
        boolean isLandscape = context.getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE;

        Window window = getWindow();
        if (window != null) {
            WindowManager.LayoutParams params = window.getAttributes();
            // 计算固定尺寸
            dialogWidth = screenWidth;
            dialogHeight = (int) (screenHeight * 0.7);

            params.width = dialogWidth;
            params.height = dialogHeight;
            params.gravity = Gravity.CENTER;
            window.setAttributes(params);
        }
    }

    private void setupView() {
        LinearLayout parentLayout = findViewById(ResUtils.getViewId("dialog_announcement0_layout"));
        GradientDrawable drawable = new GradientDrawable();
        drawable.setCornerRadius(20);
        drawable.setGradientType(GradientDrawable.RADIAL_GRADIENT);
        drawable.setGradientRadius(800);
        drawable.setColors(new int[]{ theme.getBgStartColor(), theme.getBgEndColor()});
        drawable.setAlpha(theme.getBgTransparent());
        parentLayout.setBackground(drawable);

        String bgImgUrl = theme.getBgImgUrl();
        if (TextUtils.isEmpty(bgImgUrl)) {
            GradientDrawable drawable1 = new GradientDrawable();
            drawable1.setCornerRadius(20);
            drawable1.setGradientType(GradientDrawable.RADIAL_GRADIENT);
            drawable1.setGradientRadius(800);
            drawable1.setColors(new int[]{ theme.getBgStartColor(), theme.getBgEndColor()});
//            drawable.setGradientCenter(0.5f, 0.5f);
            parentLayout.setBackground(drawable1);
        } else {
//            Bitmap bitmap = BitmapFactory.decodeResource(context.getResources(), ResUtils.getMipmapId("dialog_bg"));
////            ImageLoader loader = new ImageLoader();
////            Bitmap bitmap2 = loader.loadLocalImg("/storage/emulated/0/DCIM/Screenshots/Screenshot_20251111_104813_73GR.jpg", dialogWidth, dialogHeight);
//            parentLayout.setBackground(new RoundBitmap(bitmap, 20));
            ImageLoader loader = new ImageLoader();
            loader.loadOnlineImg(bgImgUrl, new ImageLoader.OnBitmapLoadedListener() {
                @Override
                public void onBitmapLoaded(Bitmap bitmap) {
                    parentLayout.setBackground(new RoundBitmap(bitmap, 20));
                }

                @Override
                public void onFailure(Exception e) {
                    Logger.i("setting bgImage error!");
                }
            });
        }

        RecyclerView recyclerView = findViewById(ResUtils.getViewId("dialog_announcement0_recyclerview"));
        recyclerView.setLayoutManager(new LinearLayoutManager(context, LinearLayoutManager.VERTICAL, false));
        PortraitExpandableAdapter adapter = new PortraitExpandableAdapter(theme);
        recyclerView.setAdapter(adapter);
        adapter.setData(announcements);

        TextView titleView = findViewById(ResUtils.getViewId("dialog_announcement0_title"));
        titleView.setTextColor(theme.getTitleColor());


        ImageView btnClose = findViewById(ResUtils.getViewId("dialog_announcement0_close"));
        btnClose.setColorFilter(theme.getBgStartColor(), PorterDuff.Mode.SRC_IN);
//        btnClose.setColorFilter(theme.getMenuSelectedColor(), PorterDuff.Mode.SRC_IN);
        btnClose.setOnClickListener(v -> dismiss());


    }


}