package com.hoolai.access.open.fastaccess.utils;

import android.animation.ObjectAnimator;
import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.res.Configuration;
import android.os.Build;
import android.os.Handler;
import android.os.Message;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.reflect.Field;

public class ToastUtils extends Toast {

    private static Field sField_TN;
    private static Field sField_TN_Handler;

    private static ToastUtils toastView;

    static {
        //安卓7.0的做处理，其它版本系统的不用处理
        if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.N_MR1 && Build.VERSION.SDK_INT > Build.VERSION_CODES.M) {
            try {
                sField_TN = Toast.class.getDeclaredField("mTN");
                sField_TN.setAccessible(true);
                sField_TN_Handler = sField_TN.getType().getDeclaredField("mHandler");
                sField_TN_Handler.setAccessible(true);
            } catch (Exception ignore) {
            }
        }
    }
    /**
     * Construct an empty Toast object.  You must call {@link #setView} before you
     * can call {@link #show}.
     *
     * @param context The context to use.  Usually your {@link Application}
     *                or {@link Activity} object.
     */
    public ToastUtils(Context context) {
        super(context);
    }
    public static void cancelToast(){
        if (toastView != null){
            toastView.cancel();
        }
    }

    @Override
    public void cancel(){
        try{
            super.cancel();
        }catch (Exception ignore){

        }
    }

//    @Override
//    public void show() {
//        try{
//            super.show();
//        }catch (Exception e){
//            e.printStackTrace();
//        }
//    }

    private static void initToast(Context context, CharSequence text){
        try {
            toastView = new ToastUtils(context);
            setHook();
            // 获取LayoutInflater对象
            LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);

            // 由layout文件创建一个View对象
            View layout = inflater.inflate(ResUtils.getLayoutId("hl_toastview"), null);

            // 吐司上的文字
            TextView toast_text = layout.findViewById(ResUtils.getViewId("hl_toastview_tv"));
            ObjectAnimator animator = ObjectAnimator.ofFloat(toast_text, "translationX", 0, 10, -10,0);
            animator.setRepeatCount(5);
            animator.setDuration(100);
            animator.start();
            toast_text.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
            toast_text.setText(text);
            toastView.setView(layout);
            Configuration mConfiguration = context.getResources().getConfiguration(); //获取设置的配置信息

            if(mConfiguration.orientation == Configuration.ORIENTATION_LANDSCAPE){
                int resourceId = context.getResources().getIdentifier("status_bar_height", "dimen", "android");
                int dpValue = 0;
                if (resourceId > 0) {
                    int pxValue = context.getResources().getDimensionPixelSize(resourceId);
                    float scale = context.getResources().getDisplayMetrics().density;
                    dpValue =  (int) (pxValue / scale + 0.5f); // 四舍五入取整
                }
                //横屏
                toastView.setGravity(Gravity.CENTER_HORIZONTAL | Gravity.TOP, -dpValue, 0);
            }else if (mConfiguration.orientation == Configuration.ORIENTATION_PORTRAIT){
                //竖屏
                toastView.setGravity(Gravity.CENTER_HORIZONTAL | Gravity.TOP, 0, 40);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * show
     * @param text 自定义文本
     * @param time Toast.LENGTH_LONG or Toast.LENGTH_SHORT
     */
    public static void showToast(CharSequence text, int time) {
        // 初始化一个新的Toast对象
        initToast(AppUtils.getApp(), text);

        // 设置显示时长
        if (time == Toast.LENGTH_LONG) {
            toastView.setDuration(Toast.LENGTH_LONG);
        } else {
            toastView.setDuration(Toast.LENGTH_SHORT);
        }
        // 显示Toast
        toastView.show();
    }

    public static void toast(CharSequence text) {
        showToast(text, Toast.LENGTH_SHORT);
    }

    private static void setHook() {
        //安卓7.0的做处理，其它版本系统的不用处理
        if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.N_MR1 && Build.VERSION.SDK_INT > Build.VERSION_CODES.M) {
            Logger.i("适配android7.1");
            try {
                Object tn = sField_TN.get(toastView);
                Handler preHandler = (Handler) sField_TN_Handler.get(tn);
                sField_TN_Handler.set(tn, new SafelyHandlerWarpper(preHandler));
            } catch (Exception ignore) {
            }
        }
    }

    /****
     * 自定义Handler catch处理异常
     */
    public static class SafelyHandlerWarpper extends Handler {
        private Handler impl;

        public SafelyHandlerWarpper(Handler impl) {
            this.impl = impl;
        }

        @Override
        public void dispatchMessage(Message msg) {
            try {
                super.dispatchMessage(msg);
            } catch (Exception ignore) {
            }
        }

        @Override
        public void handleMessage(Message msg) {
            impl.handleMessage(msg);//需要委托给原Handler执行
        }
    }
}
