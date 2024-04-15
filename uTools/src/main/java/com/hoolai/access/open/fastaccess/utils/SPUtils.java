package com.hoolai.access.open.fastaccess.utils;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.TextUtils;

import java.util.HashMap;
import java.util.Map;

public class SPUtils {

    private static Map<String, SPUtils> SP_UTILS_MAP = new HashMap<>();
    /**
     * 是否发生异常
     */
    public static final String HOTFIX_DEX_EXCEPTION = "hotfixException";
    private SharedPreferences sharedPreferences;
    private static String PREFERENCE_NAME = "hoolaiSP";

    public static SPUtils getInstance() {
        PREFERENCE_NAME = "hoolaiSP";
        SPUtils spUtils = SP_UTILS_MAP.get(PREFERENCE_NAME);
        if (spUtils == null) {
            synchronized (SPUtils.class) {
                if (spUtils == null) {
                    spUtils = new SPUtils();
                    SP_UTILS_MAP.put(PREFERENCE_NAME, spUtils);
                }
            }
        }
        return spUtils;
    }
    public static SPUtils getInstance(String fileName) {
        if (!TextUtils.isEmpty(fileName)){
            PREFERENCE_NAME = fileName;
        }
        SPUtils spUtils = SP_UTILS_MAP.get(PREFERENCE_NAME);
        if (spUtils == null) {
            synchronized (SPUtils.class) {
                if (spUtils == null) {
                    spUtils = new SPUtils();
                    SP_UTILS_MAP.put(PREFERENCE_NAME, spUtils);
                }
            }
        }
        return spUtils;
    }

    private SPUtils() {
    }

    public SPUtils init(Context context){
        sharedPreferences = context.getSharedPreferences(PREFERENCE_NAME, Context.MODE_PRIVATE);
        return this;
    }

//    public void putPermissionStatus(final boolean value) {
//        sharedPreferences.edit().putBoolean("permission_status", value).apply();
//    }
//
//    public boolean getPermissionStatus(){
//        return sharedPreferences.getBoolean("permission_status", false);
//    }

    public void setStatus(String key, final boolean value) {
        sharedPreferences.edit().putBoolean(key, value).apply();
    }

    public boolean getStatus(String key){
        return sharedPreferences.getBoolean(key, false);
    }

    public void setStringValue(String key, String value) {
        sharedPreferences.edit().putString(key, value).apply();
    }

    public String getStringValue(String key){
        return sharedPreferences.getString(key, "");
    }

    public void setIntValue(String key, final int value) {
        sharedPreferences.edit().putInt(key, value).apply();
    }

    public int getIntValue(String key){
        return sharedPreferences.getInt(key, -1);
    }
}
