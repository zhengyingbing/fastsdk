package com.hoolai.access.open.fastaccess.utils;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.text.TextUtils;
import android.view.View;

import com.hoolai.access.open.fastaccess.channel.GlobalConfig;

import java.util.HashMap;

public class ViewUtils {

    private static long lastClickTime = 0;
    //将不同的点击分别保存,避免不同按钮连续点击时被拦截
    private static HashMap<String, Long> map = new HashMap<>();
    /**
     * 处理快速双击，多击事件，在TIME时间内只执行一次事件
     *
     * @return
     */
    public static boolean isFastDoubleClick(String key) {
        return isFastDoubleClick(key, 1000);
    }

    public static boolean isFastDoubleClick(String key, long time) {

        if (map.containsKey(key)){
            lastClickTime = map.get(key);
        }else{
            lastClickTime = 0;
        }
        long currentTime = System.currentTimeMillis();
        long timeInterval = currentTime - lastClickTime;
        if (0 < timeInterval && timeInterval < time) {
            return true;
        }
        lastClickTime = currentTime;
        map.put(key, lastClickTime);
        return false;
    }

    /**
     * 根据主题获取对应的logo图标
     * @param context
     * @return
     */
    public static Drawable getImageView(Context context){
        if(TextUtils.equals(GlobalConfig.uiType, "hoolai") || TextUtils.equals(GlobalConfig.uiType, "wanda")){
            return context.getResources().getDrawable(ResUtils.getMipmapId("hl_account_logo_wanda"));
        }else{
            return context.getResources().getDrawable(ResUtils.getMipmapId("hl_account_logo_default"));
        }
    }

    /**
     * 隐藏底部菜单栏和顶部状态栏
     * @param view
     */
    public static void fullScreenImmersive(View view) {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {

            int uiOptions = View.SYSTEM_UI_FLAG_LAYOUT_STABLE

                    | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION

                    | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION

                    | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY

                    | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN

                    | View.SYSTEM_UI_FLAG_FULLSCREEN;

            view.setSystemUiVisibility(uiOptions);

        }
    }
}
