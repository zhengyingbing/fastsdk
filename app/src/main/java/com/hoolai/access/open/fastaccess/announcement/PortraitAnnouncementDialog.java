package com.hoolai.access.open.fastaccess.announcement;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.PorterDuff;
import android.graphics.drawable.BitmapDrawable;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.view.Gravity;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ImageView;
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
import com.hoolai.access.open.fastaccess.view.RoundLinearLayout;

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

    private AnnouncementTheme theme = new AnnouncementTheme.Builder().build();
    private int dialogWidth;
    private int dialogHeight;

    public PortraitAnnouncementDialog(@NonNull Context context, AnnouncementData announcementData) {
        super(context, ResUtils.getStyleId("GameDialogStyle"));
        this.context = context;
        if (announcementData == null) {
            announcements = new ArrayList<>();
            AnnouncementThemeManager.getInstance().addTheme(theme);
            dismiss();
            return;
        }
        //SDK 公告弹窗实现
        List<AnnouncementResult> data = new ArrayList<>();
        List<Announcement> list = announcementData.getAnnouncementInfo();
        if (list != null) {
            for (Announcement a : list) {
                String s = "<meta name='viewport' content='width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no'>" +
                        "<style>" +
                        "img {max-width:95vw; height:auto;object-fit: contain; border-radius:6px;}" +
                        "</style>";
                AnnouncementResult c = new AnnouncementResult(a.getUniqueId(), a.getTitle(), s + a.getContent());
                data.add(c);
            }
        }
        this.announcements = data;
        AnnouncementCSS announcementCss = announcementData.getAnnouncementCss();
        if (announcementCss != null) {
            CSSProperty titleCss = announcementCss.getTitle();
            CSSProperty itemtitleCss = announcementCss.getItemTitle();
            CSSProperty itemDetailCss = announcementCss.getItemDetail();
            CSSProperty backgroundCss = announcementCss.getBackground();
            theme = new AnnouncementTheme.Builder()
                    .bgStartColor(ColorUtils.parseColor(backgroundCss.getBackgroundColor()))
                    .bgEndColor(ColorUtils.parseColor(backgroundCss.getBackgroundColor()))
                    .bgTransparent(backgroundCss.getTransparent())
                    .titleColor(ColorUtils.parseColor(titleCss.getColor()))
                    .titleSize(titleCss.getSize())
                    .titleWeight(titleCss.getWeight())
                    .itemColor(ColorUtils.parseColor(itemtitleCss.getColor()))
                    .itemSelectColor(ColorUtils.parseColor(itemtitleCss.getSelectColor()))
                    .itemSize(itemtitleCss.getSize())
                    .itemWeight(itemtitleCss.getWeight())
                    .itemBgTransparent(itemtitleCss.getTransparent())
                    .itemBgColor(ColorUtils.parseColor(itemtitleCss.getBackgroundColor()))
                    .itemSelectBgColor(ColorUtils.parseColor(itemtitleCss.getSelectBackgroundColor()))
                    .bgImgUrl(backgroundCss.getBackgroundImg())
                    .itemSelectBgImage(backgroundCss.getSelectBackgroundImg())
                    .lineColor(ColorUtils.parseColor(itemtitleCss.getColor()))
                    .detailBgColor(ColorUtils.parseColor(itemDetailCss.getBackgroundColor()))
                    .detailBgTransparent(itemDetailCss.getTransparent())
                    .build();
        }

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
        Window window = getWindow();
        if (window != null) {
            WindowManager.LayoutParams params = window.getAttributes();
            // 计算固定尺寸
            dialogWidth = (int) (screenWidth * 0.9);
            dialogHeight = (int) (screenHeight * 0.6);

            params.width = dialogWidth;
            params.height = dialogHeight;
            params.gravity = Gravity.CENTER;
            window.setAttributes(params);
        }
    }

    private void setupView() {
        RoundLinearLayout parentLayout = findViewById(ResUtils.getViewId("dialog_announcement0_layout"));

        String bgImgUrl = theme.getBgImgUrl();
        if (TextUtils.isEmpty(bgImgUrl)) {
            parentLayout.setAlpha((int) (255 * theme.getBgTransparent()));
            parentLayout.setBackgroundColor(theme.getBgStartColor());
        } else {
//            Bitmap bitmap = BitmapFactory.decodeResource(context.getResources(), ResUtils.getMipmapId("dialog_bg"));
////            ImageLoader loader = new ImageLoader();
////            Bitmap bitmap2 = loader.loadLocalImg("/storage/emulated/0/DCIM/Screenshots/Screenshot_20251111_104813_73GR.jpg", dialogWidth, dialogHeight);
//            parentLayout.setBackground(new RoundBitmap(bitmap, 20));
            AnnouncementImageLoader loader = new AnnouncementImageLoader();
            loader.loadImg(bgImgUrl, 1000, new AnnouncementImageLoader.OnBitmapLoadedListener() {
                @Override
                public void onBitmapLoaded(Bitmap bitmap) {
                    parentLayout.setBackground(new BitmapDrawable(context.getResources(), bitmap));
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
        recyclerView.smoothScrollToPosition(1);
        adapter.setData(announcements);

        TextView titleView = findViewById(ResUtils.getViewId("dialog_announcement0_title"));
        titleView.setTextColor(theme.getTitleColor());
        titleView.setTextSize(theme.getTitleSize());

        ImageView btnClose = findViewById(ResUtils.getViewId("dialog_announcement0_close"));
        btnClose.setColorFilter(theme.getItemColor(), PorterDuff.Mode.SRC_IN);
        btnClose.setOnClickListener(v -> dismiss());


    }


}