package com.hoolai.access.trace;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Build;

import java.lang.reflect.Field;

/**
 * @author gaor
 * @date 2023/5/10
 * @description 类描述
 */
public class ExDevices {

    /**
     * 获取设备信息方法
     * @param context
     * @return
     */
    static String getDeviceInfo(Context context) {
        StringBuilder sb = new StringBuilder();
        try {
            PackageManager pm = context.getPackageManager();
            PackageInfo pi = pm.getPackageInfo(context.getPackageName(), PackageManager.GET_ACTIVITIES);
            if (pi != null) {
                String versionName = pi.versionName == null ? "null" : pi.versionName;
                String versionCode = pi.versionCode + "";
                sb.append("versionName: ").append(versionName);
                sb.append(" versionCode: ").append(versionCode).append("\n");
            }
            Field[] fields = Build.class.getDeclaredFields();
            for (Field field : fields) {
                field.setAccessible(true);
                sb.append(field.getName()).append(": ").append(field.get(null).toString()).append("\n");
            }
        } catch (Exception e){
            e.printStackTrace();
        }
        return sb.toString();
    }
}
