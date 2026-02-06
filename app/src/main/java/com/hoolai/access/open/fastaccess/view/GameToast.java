package com.hoolai.access.open.fastaccess.view;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import com.hoolai.access.open.fastaccess.utils.Logger;
import com.hoolai.access.open.fastaccess.utils.ResUtils;
import com.hoolai.access.open.fastaccess.utils.ScreenUtils;

public class GameToast extends Toast {

    private static final int DEFAULT_DURATION = 3000;
    private static final int ANIMATION_DURATION = 400;

    private final Handler mHandler;
    private final View mContentView;
    private final TextView mTextView;
    private boolean isShowing = false;

    @SuppressLint("ResourceType")
    public GameToast(Context context) {
        super(context);
        mHandler = new Handler(Looper.getMainLooper());

        LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        mContentView = inflater.inflate(ResUtils.getLayoutId("hl_game_toast"), null);
        mTextView = mContentView.findViewById(ResUtils.getViewId("hl_game_toast_content"));
        ViewGroup.LayoutParams params = mTextView.getLayoutParams();

        DisplayMetrics displayMetrics = context.getResources().getDisplayMetrics();
        params.width = displayMetrics.widthPixels;
        mTextView.setLayoutParams(params);
        setView(mContentView);
        int statusBarHeight = ScreenUtils.getStatusBarHeight((Activity) context);
        @SuppressLint("InternalInsetResource") int resourceId = context.getResources().getIdentifier("status_bar_height", "dimen", "android");
        if (resourceId > 0) {
            statusBarHeight = context.getResources().getDimensionPixelSize(resourceId);
        }
        Logger.i("状态栏高度 = " + statusBarHeight);
        setGravity(Gravity.CENTER, 0, -statusBarHeight / 2);
    }

    @Override
    public void show() {
        if (isShowing) {
            return;
        }
        isShowing = true;
        resetViewState();
        mHandler.postDelayed(() -> {
            startShowAnimation();
            mHandler.postDelayed(this::startHideAnimation, DEFAULT_DURATION);
        }, 50);
        super.show();
    }

    private void startHideAnimation() {
        if (mContentView != null) {
            mContentView.animate().alpha(0f).setDuration(ANIMATION_DURATION).withEndAction(this::onHideComplete).start();
        }
    }

    private void onHideComplete() {
        isShowing = false;
        try {
            super.cancel();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void startShowAnimation() {
        if (mContentView != null) {
            mContentView.animate().alpha(1f).setDuration(ANIMATION_DURATION).start();
        }
    }

    private void resetViewState() {
        if (mContentView != null) {
            mContentView.setAlpha(0f);
            super.show();
        }
    }

    @Override
    public void setText(CharSequence text) {
        if (TextUtils.isEmpty(text)) {
            text = "The system is busy, please try again later";
        }
        if (mTextView != null) {
            mTextView.setText(text);
        }
    }

    public void setBackground(int color) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setOrientation(GradientDrawable.Orientation.LEFT_RIGHT);
        drawable.setColors(new int[]{
                Color.parseColor("#00000000"),
                color,
                color,
                Color.parseColor("#00000000")
        });
        mContentView.setBackground(drawable);
    }

    public static GameToast makeText(Context context, CharSequence text, int duration) {
        GameToast gameToast = new GameToast(context);
        gameToast.setText(text);
        gameToast.setDuration(duration);
        return gameToast;
    }

    public static GameToast makeText(Context context, int color, CharSequence text) {
        GameToast gameToast = new GameToast(context);
        gameToast.setText(text);
        gameToast.setBackground(color);
        return gameToast;
    }

    public static void show(Context context, CharSequence text) {
        makeText(context, text, LENGTH_LONG).show();
    }

    public static void show(Context context, CharSequence text, int color) {
        makeText(context, color, text).show();
    }
}
