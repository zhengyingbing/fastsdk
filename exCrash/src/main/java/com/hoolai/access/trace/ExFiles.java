package com.hoolai.access.trace;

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
        String fileName = "android_" + getFormat(System.currentTimeMillis());
        String path = context.getApplicationContext().getFilesDir().getAbsolutePath() + File.separator + "crash";
        File dir = new File(path);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        String clsName = "ClassSigAbrt";
        String exName = "ExAddr";
        try {
            String fileName1 = (e.getCause().getCause().getStackTrace())[1].getFileName();
            String[] split1 = fileName1.split("\\.java");
            clsName = split1[0];
            String name = e.getClass().getName();
            String[] split = name.split("\\.");
            exName = split[split.length - 1];
            fileName = fileName + "_" + clsName + "_" + exName + ".log";
        } catch (Exception exception) {
            fileName = fileName + "_" + clsName + "_" + exName + ".log";
            exception.printStackTrace();
        }

        LogUtils.i("异常日志文件写入路径:" + path + File.separator + fileName);
        FileWriter fileWriter = null;
        PrintWriter printWriter = null;
        try {
            fileWriter = new FileWriter(path + File.separator + fileName);
            printWriter = new PrintWriter(fileWriter);
            printWriter.println("Crash Time: " + new Date());
            printWriter.println("Device Info: " + ExDevices.getDeviceInfo(context));
            e.printStackTrace(printWriter);
            Throwable cause = e.getCause();
            while (cause != null) {
                cause.printStackTrace(printWriter);
                cause = cause.getCause();
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        } finally {
            try {
                if(fileWriter != null){
                    fileWriter.close(); // 关闭文件写入器
                }
                if(printWriter != null){
                    printWriter.close(); // 关闭打印写入器
                }
            } catch (IOException ex) {
                ex.printStackTrace();
            }
        }
    }

    private static String getFormat(long timestamp) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
        sdf.setTimeZone(TimeZone.getTimeZone("Asia/Shanghai"));
        return sdf.format(new Date(timestamp));
    }
}
