package com.hoolai.access.ex;

import android.content.Context;
import com.hoolai.access.log.LogUtils;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.TimeZone;

/**
 * @author gaor
 * @date 2023/5/10
 * @description 类描述
 */
public class ExFiles {

    private static volatile ExFiles sInstance;

    private ExFiles() {
    }

    public static ExFiles getInstance() {
        if (sInstance == null) {
            synchronized (ExFiles.class) {
                if (sInstance == null) {
                    sInstance = new ExFiles();
                }
            }
        }
        return sInstance;
    }

    public void saveCrashInfoToFile(Context context, Throwable e) {
        String fileName = "android";
        String path = context.getApplicationContext().getExternalFilesDir("").getAbsolutePath() + File.separator + "crash";
        File dir = new File(path);
        if (!dir.exists()) { // 如果目录不存在，则创建目录
            dir.mkdirs();
        }

        try {
            String fileName1 = e.getCause().getCause().getStackTrace()[0].getFileName();
            String[] split1 = fileName1.split("\\.java");
            String clsName = split1[0];
            String name = e.getClass().getName();
            String[] split = name.split("\\.");
            String exName = split[split.length - 1];
            fileName = fileName + "_" + getFormat(System.currentTimeMillis()) + "_" + clsName + "_" + exName + ".log";
        } catch (Exception exception) {
            fileName = fileName + "_" + getFormat(System.currentTimeMillis());
            exception.printStackTrace();
        }

        LogUtils.i("异常日志文件写入路径:" + path + File.separator + fileName);
        FileWriter fileWriter = null;
        PrintWriter printWriter = null;
        try {
            fileWriter = new FileWriter(path + File.separator + fileName); // 创建文件写入器
            printWriter = new PrintWriter(fileWriter); // 创建打印写入器
            printWriter.println("Crash Time: " + new Date().toString()); // 写入崩溃时间
            printWriter.println("Device Info: " + ExDevices.getDeviceInfo(context)); // 写入设备信息
            e.printStackTrace(printWriter); // 写入错误信息
            Throwable cause = e.getCause();
            while (cause != null) { // 写入错误原因信息
                cause.printStackTrace(printWriter);
                cause = cause.getCause();
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        } finally {
            try {
                fileWriter.close(); // 关闭文件写入器
                printWriter.close(); // 关闭打印写入器
            } catch (IOException ex) {
                ex.printStackTrace();
            }
        }
    }

    private static String getFormat(long timestamp) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
        sdf.setTimeZone(TimeZone.getTimeZone("Asia/Shanghai"));
        String dateTime = sdf.format(new Date(timestamp));
        return dateTime;
    }
}
