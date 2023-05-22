package com.hoolai.access.trace;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Build;

import java.lang.reflect.Field;

/**
 * @author gaorui
 * @date 2023/5/10
 * @description 类描述
 */
public class ExDevices {

    // 获取设备信息方法
    static String getDeviceInfo(Context context) {
        StringBuilder sb = new StringBuilder();
        try {
            PackageManager pm = context.getPackageManager(); // 获取包管理器
            PackageInfo pi = pm.getPackageInfo(context.getPackageName(), PackageManager.GET_ACTIVITIES); // 获取包信息
            if (pi != null) {
                String versionName = pi.versionName == null ? "null" : pi.versionName; // 获取版本名
                String versionCode = pi.versionCode + ""; // 获取版本号
                sb.append("versionName: ").append(versionName);
                sb.append(" versionCode: ").append(versionCode).append("\n");
            }
            Field[] fields = Build.class.getDeclaredFields(); // 获取Build类中的所有字段（设备信息）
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
