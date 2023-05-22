package com.hoolai.access.open.fastaccess.utils;


import android.content.Context;

public class ResUtils {

    private static Context mContext;

    public static void init(Context context){
        mContext = context;
    }

    public static int getStringId(String name) {
        return getValue("string", name);
    }

    public static int getLayoutId(String name) {
        return getValue("layout", name);
    }

    public static int getViewId(String name) {
        return getValue( "id", name);
    }

    public static int getDrawableId(String name) {
        return getValue( "drawable", name);
    }

    public static int getMipmapId(String name) {
        return getValue( "mipmap", name);
    }

    public static int getStyleId(String name) {
        return getValue( "style", name);
    }

    public static int getColorId(String name) {
        return getValue( "color", name);
    }

    public static int getDimenId(String name) {
        return getValue( "dimen", name);
    }
    
    private static int getValue(String type, String name){
        if (mContext == null){
            mContext = AppUtils.getApp();
        }
        return mContext.getResources().getIdentifier(name, type, mContext.getPackageName());
    }
}
