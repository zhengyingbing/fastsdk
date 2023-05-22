package com.hoolai.access.open.fastaccess.utils;

import android.os.Environment;
import android.os.StatFs;
import android.util.Log;

import com.hoolai.access.log.LogUtils;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.TimeZone;

/**
 * @author: zhengyingbing
 * @desc: fast中间层日志工具类
 * @date: 2021/9/6 15:55
 */
public class Logger {

    /**
     * false：关闭 ， true：开启
     */
    public static boolean isDebug = false;

    public static void i(String str) {
        LogUtils.i(str);
    }

    public static void data(String tags, String str) {
        LogUtils.i(tags, str);
    }

    public static void d(String str) {
        LogUtils.d(str);
    }

    public static void e(String str) {
        LogUtils.e(str);
    }
}
