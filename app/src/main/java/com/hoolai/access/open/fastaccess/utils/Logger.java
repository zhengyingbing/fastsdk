package com.hoolai.access.open.fastaccess.utils;

import android.content.Context;
import android.os.Build;
import android.os.Environment;
import android.os.StatFs;
import android.util.Log;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.PrintStream;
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
    private static final String TAG = "fastsdk";
    /**
     * 字符一次最大输出长度,超出切分输出
     */
    private static final int MAX_LEN = 3000;
    /**
     * true 开启写入日志到本地 false 关闭写入到本地
     */
    private static boolean isWriteLocalFile = false;
    private static String LOG_FILE = "log.txt";
    private static String LOG_DEBUG = "debug_write.txt";
    private static final long MAX_LOG_SIZE = 100 * 1024;
    public static String LOG_FILE_PATH;

    public static void init(String path) {
        LOG_FILE_PATH = path + File.separator + LOG_FILE;
        //判断是否开启debug日志
        File file = new File(path + File.separator + LOG_DEBUG);
        if (file.exists()){
            isDebug = true;
            if (file.getName().contains("_write")){
                isWriteLocalFile = true;
            }
        }
        i("开始初始化:" + LOG_FILE_PATH);
    }

    public static void i(String str) {
        boolean loggable = Log.isLoggable(TAG, Log.VERBOSE);
        if (!isDebug&&!loggable) return;
        int len = str.length();
        if (len < MAX_LEN) {
            Log.i(TAG, str);
            writeLocal(str);
        } else {
            for (int i = 0; i < len; i += MAX_LEN) {
                if (str.substring(i, len - 1).length() > MAX_LEN) {
                    String msg = str.substring(i, i + MAX_LEN);
                    Log.i(TAG, msg);
                    writeLocal(msg);
                } else {
                    String msg = str.substring(i);
                    Log.i(TAG, msg);
                    writeLocal(msg);
                }
            }
        }
    }

    public static void data(String tags, String str) {
        int len = str.length();
        if (len < MAX_LEN) {
            Log.i(tags, str);
            writeLocal(str);
        } else {
            for (int i = 0; i < len; i += MAX_LEN) {
                if (str.substring(i, len - 1).length() > MAX_LEN) {
                    String msg = str.substring(i, i + MAX_LEN);
                    Log.i(tags, msg);
                    writeLocal(msg);
                } else {
                    String msg = str.substring(i);
                    Log.i(tags, msg);
                    writeLocal(msg);
                }
            }
        }
    }

    public static void d(String str) {
        boolean loggable = Log.isLoggable(TAG, Log.VERBOSE);
        if (!isDebug&&!loggable) return;
        int len = str.length();
        if (len < MAX_LEN) {
            Log.d(TAG, str);
            writeLocal(str);
        } else {
            for (int i = 0; i < len; i += MAX_LEN) {
                if (str.substring(i, len - 1).length() > MAX_LEN) {
                    String msg = str.substring(i, i + MAX_LEN);
                    Log.d(TAG, msg);
                    writeLocal(msg);
                } else {
                    String msg = str.substring(i);
                    Log.d(TAG, msg);
                    writeLocal(msg);
                }
            }
        }
    }

    public static void e(String str) {
        int len = str.length();
        if (len < MAX_LEN) {
            Log.e(TAG, str);
            writeLocal(str);
        } else {
            for (int i = 0; i < len; i += MAX_LEN) {
                if (str.substring(i, len - 1).length() > MAX_LEN) {
                    String msg = str.substring(i, i + MAX_LEN);
                    writeLocal(msg);
                    Log.e(TAG, msg);
                } else {
                    String msg = str.substring(i);
                    Log.e(TAG, msg);
                    writeLocal(msg);
                }
            }
        }
    }

    private static void writeLocal(String msg) {
        if (!isWriteLocalFile) {
            return;
        }

        int pid = android.os.Process.myPid();
        String log = getCurrentTime() + ":" + pid + ":" + msg + "\n";
        File file = new File(LOG_FILE_PATH);

        /*if (!isWrite(file)){
            Log.e(TAG, "external storage is unavailable！");
            return;
        }*/

        if (!file.exists()) {
            //首次创建写入时间和路径以及文件大小限制
            log = "create file time:" + getCurrentTime() + "\n file path:" + file.getAbsolutePath()
                    + "\n file.size max log size:" + MAX_LOG_SIZE
                    + "\n" + log;
        } else {
            if (file.length() > MAX_LOG_SIZE) {
                file.delete();
                try {
                    file.createNewFile();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }

        try {
            FileOutputStream outputStream = new FileOutputStream(file, true);
            outputStream.write(log.getBytes());
            outputStream.close();
        } catch (Exception e) {
            e("本地日志写入失败!" + e.getMessage());
        }
    }

    private static String getCurrentTime() {
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        format.setTimeZone(TimeZone.getTimeZone("Asia/Shanghai"));
        return format.format(new Date());
    }

    /**
     * 设备存储大小判断,不同系统版本不一致,较为复杂且需要传入context,故不判断
     * @param file
     * @return
     */
    private static boolean _isWrite(File file) {
        boolean mountState = Environment.getExternalStorageState().equals(Environment.MEDIA_MOUNTED);
        StatFs statFs = new StatFs(file.getAbsolutePath());
        long blockSize = statFs.getBlockSizeLong();
        long availableBlocks = statFs.getAvailableBytes();
        if (!mountState || blockSize * availableBlocks < MAX_LOG_SIZE) {
            return false;
        }
        return true;
    }
}
