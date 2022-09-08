package com.hoolai.access.open.fastaccess.view;

import android.app.Activity;
import android.content.Context;
import android.graphics.PixelFormat;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.WindowManager;

import com.hoolai.access.open.fastaccess.utils.Logger;

public class LoadingManager {

    private static WindowManager mWindowManager;
    public static HLLoadingView mLoadingView;

    public static void show(Activity activity, String message) {
        try{
            if (activity==null){
                return;
            }
            Logger.i("刷新中");
            if (mLoadingView == null){
                Logger.i("刷新中...");
                mWindowManager = (WindowManager) activity.getSystemService(Context.WINDOW_SERVICE);
                mLoadingView = new HLLoadingView(activity.getApplicationContext());
                mLoadingView.setVisibility(true);
                mLoadingView.setFitsSystemWindows(true);
                mLoadingView.setText(message);
                WindowManager.LayoutParams params = new WindowManager.LayoutParams(
                        dp2px(activity, 80), dp2px(activity, 80),
                        WindowManager.LayoutParams.TYPE_APPLICATION,
                        WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE | WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                        PixelFormat.TRANSLUCENT);
                params.gravity = Gravity.CENTER;
                mWindowManager.addView(mLoadingView, params);
                mLoadingView.invalidate();
            }
        }catch (Exception e){
            Logger.e("loading异常:"+e.getMessage());
        }
    }

    public static void hide() {
        try{
            if (null != mLoadingView) {
                mLoadingView.setVisibility(false);
                mWindowManager.removeViewImmediate(mLoadingView);
                mLoadingView = null;
            }
        }catch (Exception e){
            Logger.e("Loading hide异常 e:"+e.getMessage());
        }
    }

    private static int dp2px(Context context, float dpVal) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP,
                dpVal, context.getResources().getDisplayMetrics());
    }
}
