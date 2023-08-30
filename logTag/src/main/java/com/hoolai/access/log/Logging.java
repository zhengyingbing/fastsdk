package com.hoolai.access.log;

import android.text.TextUtils;
import android.util.Log;

import com.access.platform.library.AccessDataMgr;

import java.io.File;


/**
 * @author gaor
 * @date 2023/5/10
 * @description 类描述
 */
public class Logging {

    public static String TAG = "fastsdk";
    private static final int MAX_STR_LENGTH = 3000;
    public static int sLogLevel = LogLevel.INFO.getType();
    public static boolean isDebug = false;
    public static boolean isWriteFile = false;
    public static String LOCAL_FILE_NAME = "debug_log.txt";
    public static String FILE_PATH = "";

    public static void v(String tag, String msg){
        if (sLogLevel <= LogLevel.VERBOSE.getType() && isDebug) {
            if (msg.length() > MAX_STR_LENGTH) {
                splitsStr(tag, msg,LogLevel.VERBOSE.getType());
            } else {
                printLog(tag,msg, LogLevel.VERBOSE.getType());
            }
        }
    }

    public static void i(String tag, String msg){
        if (sLogLevel <= LogLevel.INFO.getType() && isDebug) {
            if (msg.length() > MAX_STR_LENGTH) {
                splitsStr(tag, msg,LogLevel.INFO.getType());
            } else {
                printLog(tag,msg, LogLevel.INFO.getType());
            }
        }
    }

    public static void d(String tag, String msg){
        if (sLogLevel <= LogLevel.DEBUG.getType() && isDebug) {
            if (msg.length() > MAX_STR_LENGTH) {
                splitsStr(tag, msg,LogLevel.DEBUG.getType());
            } else {
                printLog(tag,msg, LogLevel.DEBUG.getType());
            }
        }
    }

    public static void e(String tag, String msg){
        if (sLogLevel <= LogLevel.ERROR.getType() && isDebug) {
            if (msg.length() > MAX_STR_LENGTH) {
                splitsStr(tag, msg,LogLevel.ERROR.getType());
            } else {
                printLog(tag,msg, LogLevel.ERROR.getType());
            }
        }
    }

    public static void w(String tag, String msg){
        if (sLogLevel <= LogLevel.WARN.getType() && isDebug) {
            if (msg.length() > MAX_STR_LENGTH) {
                splitsStr(tag, msg,LogLevel.WARN.getType());
            } else {
                printLog(tag,msg, LogLevel.WARN.getType());
            }
        }
    }

    public static void printLog(String tag, String msg, int level){
        AccessDataMgr.dataInstance().SendLog(tag + ":" + msg);
        switch (level){
            case 1:
                Log.v(tag, msg);
                break;
            case 2:
                Log.d(tag, msg);
                break;
            case 3:
                Log.i(tag, msg);
                break;
            case 4:
                Log.w(tag, msg);
                break;
            case 5:
                Log.e(tag, msg);
                break;
            case 6:
                Log.println(Log.ASSERT,tag,msg);
                break;
            default:
        }
        String path = FILE_PATH+ File.separator+LOCAL_FILE_NAME;
        if (isWriteFile && !TextUtils.isEmpty(path)) {
            LogFiles.saveFile(path, msg);
        }
    }

    /**
     * 字符串过长时处理
     * @param tag
     * @param str
     * @param level
     */
    private static void splitsStr(String tag, String str, int level) {
        int len = str.length();
        for (int i = 0; i < len; i += MAX_STR_LENGTH) {
            if (str.substring(i, len - 1).length() > MAX_STR_LENGTH) {
                printLog(tag,str.substring(i, i + MAX_STR_LENGTH),level);
            } else {
                printLog(tag,str.substring(i),level);
            }
        }
    }

}
