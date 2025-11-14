package com.hoolai.access.open.fastaccess.utils;

import android.annotation.SuppressLint;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.text.TextUtils;
import android.util.TypedValue;

import com.access.platform.library.AccessFetchMgr;

/**
 * @author gaor
 * @className: ColorUtils
 * @description TODO 描述
 * @date 2021/12/3 18:24
 */
public class ColorUtils {

    private static float CORNERRADIUS = 5f;

    public static GradientDrawable getDrawableColor(String color) {
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setCornerRadius(pxToDp(CORNERRADIUS));
        if (color.startsWith("#")){
            gradientDrawable.setColor(Color.parseColor(color));
        }else{
            gradientDrawable.setColor(Color.parseColor("#" + color));
        }
        return gradientDrawable;
    }

    @SuppressLint("WrongConstant")
    public static StateListDrawable getStateListDrawable(String defaultColor, String pressedColor) {
        GradientDrawable normal = new GradientDrawable();
        if (defaultColor.startsWith("#")) {
            normal.setColor(Color.parseColor(defaultColor));
        } else {
            normal.setColor(Color.parseColor("#" + defaultColor));
        }
        normal.setCornerRadius(pxToDp(CORNERRADIUS));
        normal.setGradientType(GradientDrawable.RECTANGLE);

        GradientDrawable pressed = new GradientDrawable();
        if (pressedColor.startsWith("#")) {
            pressed.setColor(Color.parseColor(pressedColor));
        } else {
            pressed.setColor(Color.parseColor("#" + pressedColor));
        }
        pressed.setCornerRadius(pxToDp(CORNERRADIUS));
        pressed.setGradientType(GradientDrawable.RECTANGLE);

        StateListDrawable bg = new StateListDrawable();
        bg.addState(new int[]{android.R.attr.state_pressed}, pressed);
        bg.addState(new int[]{}, normal);
        return bg;
    }

    private static float pxToDp(float px){
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, px,
                AppUtils.getApp().getResources().getDisplayMetrics());
    }

    @SuppressLint("WrongConstant")
    public static StateListDrawable getBtnDrawable(boolean enabled) {
        StateListDrawable bg = new StateListDrawable();
        try{
            String unableColor = AccessFetchMgr.fetchInstance().LocalizationDes("button_background_unable_color");
            String pressedColor = AccessFetchMgr.fetchInstance().LocalizationDes("button_background_default_color");
            String defaultColor = AccessFetchMgr.fetchInstance().LocalizationDes("button_background_pressed_color");

            GradientDrawable unableDrawable = new GradientDrawable();
            if (unableColor.startsWith("#")) {
                unableDrawable.setColor(Color.parseColor(unableColor));
            } else {
                unableDrawable.setColor(Color.parseColor("#" + unableColor));
            }
            unableDrawable.setCornerRadius(pxToDp(CORNERRADIUS));
            unableDrawable.setGradientType(GradientDrawable.RECTANGLE);

            GradientDrawable defaultDrawable = new GradientDrawable();
            if (defaultColor.startsWith("#")) {
                defaultDrawable.setColor(Color.parseColor(defaultColor));
            } else {
                defaultDrawable.setColor(Color.parseColor("#" + defaultColor));
            }
            defaultDrawable.setCornerRadius(pxToDp(CORNERRADIUS));
            defaultDrawable.setGradientType(GradientDrawable.RECTANGLE);

            GradientDrawable pressedDrawable = new GradientDrawable();
            if (pressedColor.startsWith("#")) {
                pressedDrawable.setColor(Color.parseColor(pressedColor));
            } else {
                pressedDrawable.setColor(Color.parseColor("#" + pressedColor));
            }
            pressedDrawable.setCornerRadius(pxToDp(CORNERRADIUS));
            pressedDrawable.setGradientType(GradientDrawable.RECTANGLE);


            if (enabled){
                bg.addState(new int[]{android.R.attr.state_pressed}, pressedDrawable);
                bg.addState(new int[]{android.R.attr.state_enabled}, defaultDrawable);
                bg.addState(new int[]{}, defaultDrawable);
            }else{
                bg.addState(new int[]{android.R.attr.state_pressed}, unableDrawable);
                bg.addState(new int[]{android.R.attr.state_enabled}, unableDrawable);
                bg.addState(new int[]{}, unableDrawable);
            }
        }catch (Exception e){
            e.printStackTrace();
        }

        return bg;
    }

    public static StateListDrawable getBtnDrawable() {
        return getBtnDrawable(true);
    }

    public static int makeColorDarker(int color, float factor) {
        float[] hsv = new float[3];
        Color.colorToHSV(color, hsv);

        // 降低明度值 (Value)
        hsv[2] *= factor;

        return Color.HSVToColor(Color.alpha(color), hsv);
    }

    public static int parseColor(String color) {
        if (TextUtils.isEmpty(color)) {
            return Color.parseColor("#ff0000");
        }
        return  Color.parseColor(color);
    }
}
