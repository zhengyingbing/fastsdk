package com.hoolai.access.open.fastaccess.utils;

import android.app.Application;
import android.os.Process;
import android.text.TextUtils;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;

public class ProcessUtils {


    /**
     * 多进程判断,sdk已经做了处理,游戏可不做处理
     * @param application
     * @return
     */
    public static boolean getProcessPerform(Application application){
        String processName = getProcessName();
        int pid = Process.myPid();
        Logger.i("my pid:" + pid+",processName:" + processName);
        if(!TextUtils.isEmpty(processName) && processName.equals(application.getPackageName())){
            return true;
        }
        return false;
    }

    public static String getProcessName() {
        try {
            File file = new File("/proc/" + android.os.Process.myPid() + "/" + "cmdline");
            BufferedReader mBufferedReader = new BufferedReader(new FileReader(file));
            String processName = mBufferedReader.readLine().trim();
            mBufferedReader.close();
            return processName;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
