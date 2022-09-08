package com.hoolai.access.open.fastaccess.utils;

import android.util.Log;

/**
 * @author: zhengyingbing
 * @desc: fast中间层日志工具类
 * @date: 2021/9/6 15:55
 */
public class Logger {

    //0：关闭 ， 1：开启
    public static boolean isDebug = true;
    private static final String TAG = "fastsdk";
    private static final int MAX_LEN = 3000;

    public static void i(String str){
        if (!isDebug) return;
        int len = str.length();
        if (len < MAX_LEN){
            Log.i(TAG, str);
        }else{
            for (int i = 0; i < len; i += MAX_LEN){
                if (str.substring(i, len - 1).length() > MAX_LEN){
                    Log.i(TAG, str.substring(i, i + MAX_LEN));
                }else {
                    Log.i(TAG, str.substring(i));
                }
            }
        }
    }

    public static void data(String tags, String str){
        if (!isDebug) return;
        int len = str.length();
        if (len < MAX_LEN){
            Log.i(tags, str);
        }else{
            for (int i = 0; i < len; i += MAX_LEN){
                if (str.substring(i, len - 1).length() > MAX_LEN){
                    Log.i(tags, str.substring(i, i + MAX_LEN));
                }else {
                    Log.i(tags, str.substring(i));
                }
            }
        }
    }

    public static void d(String str){
        int len = str.length();
        if (len < MAX_LEN){
            Log.d(TAG, str);
        }else{
            for (int i = 0; i < len; i += MAX_LEN){
                if (str.substring(i, len - 1).length() > MAX_LEN){
                    Log.d(TAG, str.substring(i, i + MAX_LEN));
                }else {
                    Log.d(TAG, str.substring(i));
                }
            }
        }
    }

    public static void e(String str){
        int len = str.length();
        if (len < MAX_LEN){
            Log.e(TAG, str);
        }else{
            for (int i = 0; i < len; i += MAX_LEN){
                if (str.substring(i, len - 1).length() > MAX_LEN){
                    Log.e(TAG, str.substring(i, i + MAX_LEN));
                }else {
                    Log.e(TAG, str.substring(i));
                }
            }
        }
    }

}
