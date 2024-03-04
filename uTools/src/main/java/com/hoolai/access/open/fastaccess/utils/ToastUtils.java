package com.hoolai.access.open.fastaccess.utils;

import android.animation.ObjectAnimator;
import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.res.Configuration;
import android.os.Build;
import android.os.Handler;
import android.os.Message;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.Display;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;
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
            toast_text.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13);
            toast_text.setText(text);
            toastView.setView(layout);
            Configuration mConfiguration = context.getResources().getConfiguration(); //获取设置的配置信息

            if(mConfiguration.orientation == Configuration.ORIENTATION_LANDSCAPE){
                //横屏
                toastView.setGravity(Gravity.CENTER_HORIZONTAL | Gravity.TOP, offsetValue(context) / 2, 40);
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

    //偏移值
    private static int offsetValue(Context context) {
        DisplayMetrics metrics = new DisplayMetrics();
        WindowManager wm = (WindowManager) context.getSystemService(Context.WINDOW_SERVICE);
        wm.getDefaultDisplay().getMetrics(metrics);
        int defaultWidth = metrics.widthPixels;
        int defaultHeight = metrics.heightPixels;
        //虚拟底部导航高度
        // 获取导航栏高度
        int navigationBarHeight = 0;
        int resourceId1 = context.getResources().getIdentifier("navigation_bar_height", "dimen", "android");
        if (resourceId1 > 0) {
            navigationBarHeight = context.getResources().getDimensionPixelSize(resourceId1);
        }
        int resourceId2 = context.getResources().getIdentifier("status_bar_height", "dimen", "android");
        int statusBarHeight = 0;
        if (resourceId2 > 0) {
            statusBarHeight = context.getResources().getDimensionPixelSize(resourceId2);
        }
        Logger.i("导航栏=" + navigationBarHeight + ", 状态栏=" + statusBarHeight);
        Display display = wm.getDefaultDisplay();
        display.getRealMetrics(metrics);
        int currentWidth = metrics.widthPixels;
        int currentHeight = metrics.heightPixels;
        Logger.i("默认分辨率：" + defaultWidth + ",  " + defaultHeight);
        Logger.i("当前分辨率：" + currentWidth + ",  " + currentHeight);
        String brand = Build.BRAND;
        Logger.i("品牌=" + brand);
        if (Build.BRAND.equalsIgnoreCase("HONOR")){
            return 0;
        }else if (brand.equalsIgnoreCase("vivo")){
            //宽度1541，1457，1438中只有1457需要特殊处理
            if (defaultWidth == 1457){
                return statusBarHeight / 2;
            }else{
                return -statusBarHeight;
            }
        }else if (brand.equalsIgnoreCase("oppo")){
            //导航栏：不显示=48，显示=132
            if (navigationBarHeight < 100){
                return -statusBarHeight;
            }
        }else if (brand.equalsIgnoreCase("Xiaomi") || brand.equalsIgnoreCase("Redmi")){
            //导航栏：不显示=56，显示=165
            if (navigationBarHeight < 100){
                return 0;
            }else{
                return navigationBarHeight;
            }
        }else if (brand.equalsIgnoreCase("huawei")){
            //横屏全屏时，实际宽度-默认宽度=导航栏高度
            if (currentWidth - defaultWidth == statusBarHeight){
                return -statusBarHeight;
            }
        }
        return navigationBarHeight - statusBarHeight;
    }
}
