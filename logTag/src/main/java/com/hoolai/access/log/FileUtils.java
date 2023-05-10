package com.hoolai.access.log;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.TimeZone;


/**
 * @author gaor
 * @date 2023/5/10
 * @description 类描述
 */
public class FileUtils {
    private static final long MAX_LOG_SIZE = 100 * 1024;

    public static void saveFile(String filePath, String msg) {
        int pid = android.os.Process.myPid();
        String log = getCurrentTime() + ":" + pid + ":" + msg + "\n";
        File file = new File(filePath);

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
            e.printStackTrace();
        }
    }

    private static String getCurrentTime() {
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        format.setTimeZone(TimeZone.getTimeZone("Asia/Shanghai"));
        return format.format(new Date());
    }

}
