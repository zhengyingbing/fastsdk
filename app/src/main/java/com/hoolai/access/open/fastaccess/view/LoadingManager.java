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
            int width = dp2px(activity, 80);
            if (message.getBytes().length > 16){
                width = dp2px(activity, 100);
            }
            WindowManager.LayoutParams params = new WindowManager.LayoutParams(width, width,
                    WindowManager.LayoutParams.TYPE_APPLICATION,
                    WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE | WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                    PixelFormat.TRANSLUCENT);
            params.gravity = Gravity.CENTER;

            if (mLoadingView == null){
                mWindowManager = (WindowManager) activity.getSystemService(Context.WINDOW_SERVICE);
                mLoadingView = new HLLoadingView(activity.getApplicationContext());
                mLoadingView.setFitsSystemWindows(true);
                mLoadingView.setText(message);
                mLoadingView.invalidate();
            }
            mLoadingView.setVisibility(true);
            mWindowManager.addView(mLoadingView, params);
        }catch (Exception e){
            Logger.e("loading异常:"+e.getMessage());
        }
    }

    public static void hide() {
        try{
            if (null != mLoadingView) {
                Logger.i("mLoadingView设置隐藏");
                mLoadingView.setVisibility(false);
                mWindowManager.removeViewImmediate(mLoadingView);
                mLoadingView = null;
                mWindowManager = null;
            }else{
                Logger.i("mLoadingView为空了");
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
