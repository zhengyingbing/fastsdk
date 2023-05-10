package com.hoolai.access.log;

import android.text.TextUtils;

/**
 * @author gaor
 * @date 2023/5/10
 * @description 类描述
 */
public class LogUtils {

    private static volatile LogUtils sInstance;

    private LogUtils() {}

    public static LogUtils getInstance() {
        if (sInstance == null) {
            synchronized (LogUtils.class) {
                if (sInstance == null) {
                    sInstance = new LogUtils();
                }
            }
        }
        return sInstance;
    }

    /**
     * 设置过滤TAG
     * @param tag
     * @return
     */
    public LogUtils setTag(String tag){
        Logger.TAG = tag;
        return this;
    }

    /**
     * 设置日志输出开关
     * @param debug
     * @return
     */
    public LogUtils setDebug(Boolean debug){
        Logger.isDebug = debug;
        return this;
    }

    /**
     * 设置日志输出等级
     * @param level
     * @return
     */
    public LogUtils setLogLevel(LogLevel level){
        Logger.sLogLevel = level.getType();
        return this;
    }

    /**
     * 设置日志是否需要保存到本地
     * @param filePath 文件保存路径
     * @param fileName 文件名字
     * @param writeLocal 是否开启写入到本地
     * @return
     */
    public LogUtils setWirteLocalFile(String filePath,String fileName,boolean writeLocal){
        if (!TextUtils.isEmpty(filePath)&& !TextUtils.isEmpty(fileName)) {
            Logger.FILE_PATH = filePath;
            Logger.LOCAL_FILE_NAME = fileName;
            Logger.isWriteFile = writeLocal;
        }
        return this;
    }

    public static void i(String msg) {
        i(Logger.TAG, msg);
    }

    public static void i(String tag, String msg) {
        Logger.i(tag, msg);
    }

    public static void d(String msg) {
        d(Logger.TAG, msg);
    }

    public static void d(String tag, String msg) {
        Logger.d(tag, msg);
    }

    public static void v(String msg) {
        v(Logger.TAG, msg);
    }

    public static void v(String tag, String msg) {
        Logger.v(tag, msg);
    }

    public static void e(String msg) {
        e(Logger.TAG, msg);
    }

    public static void e(String tag, String msg) {
        Logger.e(tag, msg);
    }

    public static void w(String msg) {
        w(Logger.TAG, msg);
    }

    public static void w(String tag, String msg) {
        Logger.w(tag, msg);
    }
}
