package com.hoolai.access.open.fastaccess.announcement;

import android.app.Dialog;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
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

import com.hoolai.access.open.R;
import com.hoolai.access.open.fastaccess.channel.result.AnnouncementResult;
import com.hoolai.access.open.fastaccess.utils.ResUtils;

import java.util.List;
/**
 * @author: zyb
 * @desc: 联动弹框
 * @date:
 */
public class AnnouncementDialog extends Dialog {
    private final Context context;
    private final List<AnnouncementResult> announcements;
    private WebView webview;
    private final AnnouncementTheme theme;
    private int dialogWidth;
    private int dialogHeight;

    public AnnouncementDialog(@NonNull Context context, List<AnnouncementResult> announcements) {
        super(context, ResUtils.getStyleId("GameDialogStyle"));
        this.context = context;
        this.announcements = announcements;
        this.theme = AnnouncementThemeManager.getInstance().getCurrentTheme();
        setCancelable(false);
        setCanceledOnTouchOutside(false);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(ResUtils.getLayoutId("dialog_game_announcement"));
        setFixedSize();
        setupView();
        setupRightContent(0, announcements.get(0));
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
            dialogWidth = (int) (isLandscape ? screenWidth * 0.8 : screenWidth * 0.9);
            dialogHeight = (int) (isLandscape ? screenHeight * 0.8 : screenHeight * 0.5);

            params.width = dialogWidth;
            params.height = dialogHeight;
            params.gravity = Gravity.CENTER;
            window.setAttributes(params);
        }
    }

    private void setupView() {
        LinearLayout parentLayout = findViewById(ResUtils.getViewId("dialog_announcement_layout"));
        if (TextUtils.isEmpty(theme.getBgUrl())) {
            GradientDrawable drawable = new GradientDrawable();
            drawable.setCornerRadius(20);
            drawable.setGradientType(GradientDrawable.LINEAR_GRADIENT);
            drawable.setGradientRadius(800);
            drawable.setColors(new int[]{ theme.getBgStartColor(), theme.getBgEndColor()});
//            drawable.setGradientCenter(0.5f, 0.5f);
            parentLayout.setBackground(drawable);
        } else {
            Bitmap bitmap = BitmapFactory.decodeResource(context.getResources(), ResUtils.getMipmapId("dialog_bg"));
//            ImageLoader loader = new ImageLoader();
//            Bitmap bitmap2 = loader.loadLocalImg("/storage/emulated/0/DCIM/Screenshots/Screenshot_20251111_104813_73GR.jpg", dialogWidth, dialogHeight);
            parentLayout.setBackground(new RoundBitmap(bitmap, 20));
        }

        RecyclerView leftRecyclerView = findViewById(ResUtils.getViewId("dialog_announcement_recyclerview"));
        leftRecyclerView.setLayoutManager(new LinearLayoutManager(context, LinearLayoutManager.VERTICAL, false));

        webview = findViewById(ResUtils.getViewId("dialog_announcement_webview"));
        webview.setBackgroundColor(Color.TRANSPARENT);
        webview.setBackgroundResource(android.R.color.transparent);

        TextView titleView = findViewById(ResUtils.getViewId("dialog_announcement_title"));

        Typeface titleTypeface = Typeface.createFromAsset(context.getAssets(), "fonts/title.ttf");
        titleView.setTypeface(titleTypeface);
        titleView.setTextColor(theme.getTextColor());

        View lineView = findViewById(ResUtils.getViewId("dialog_announcement"));
        lineView.setBackgroundColor(theme.getLineColor());

        ImageView btnClose = findViewById(ResUtils.getViewId("dialog_announcement_close"));
        btnClose.setColorFilter(theme.getTextColor(), PorterDuff.Mode.SRC_IN);
        btnClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismiss();
            }
        });

        // 设置列表适配器
        AnnouncementAdapter adapter = new AnnouncementAdapter(context, theme);
        adapter.addContent(announcements);
        // 设置分割线
        AnnouncementDividerDecoration divider = new AnnouncementDividerDecoration.Builder(getContext())
                .setLineColor(theme.getTextSelectedColor()).build();
        divider.setOnDividerClickListener(new AnnouncementDividerDecoration.OnDividerClickListener() {
            @Override
            public void onDividerClick(int position) {
//                Logger.i("点击了位置：" + position);
            }
        });
        leftRecyclerView.addItemDecoration(divider);
        leftRecyclerView.setAdapter(adapter);
        adapter.setSelectedPosition(0);
        adapter.setOnItemClickListener(new AnnouncementAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(int position, AnnouncementResult result) {
                divider.handleItemClick(leftRecyclerView, position);
                setupRightContent(position, result);
            }
        });
    }

    private void setupRightContent(int position, AnnouncementResult result) {
        // 最重要的：启用透明背景开关
        webview.setLayerType(WebView.LAYER_TYPE_HARDWARE, null); // 硬件加速下的透明支持
        webview.loadDataWithBaseURL(null, result.getContent(), "text/html", "UTF-8", null);
    }


}