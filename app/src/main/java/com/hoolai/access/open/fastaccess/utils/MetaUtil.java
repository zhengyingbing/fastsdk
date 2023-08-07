package com.hoolai.access.open.fastaccess.utils;

import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;

public class MetaUtil {
    public static boolean isWeiduanCloudGames(Context context) {
        boolean isCloudEnv = false;
        try {
            ApplicationInfo appInfo = context.getPackageManager().getApplicationInfo(
                    context.getPackageName(), PackageManager.GET_META_DATA);
            if (appInfo.metaData.containsKey("cloudEnv")) {
                //true:云游戏；
                isCloudEnv = appInfo.metaData.getBoolean("cloudEnv");
            }
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
        }
        return isCloudEnv;
    }
}
