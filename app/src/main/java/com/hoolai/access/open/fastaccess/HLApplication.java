package com.hoolai.access.open.fastaccess;

import android.app.Application;
import android.content.Context;
import android.content.res.Configuration;

import com.hoolai.access.open.fastaccess.channel.FastSdk;

public class HLApplication extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
//        File filesDir = getApplicationContext().getFilesDir();
//
//        Logger.i("setting JNI ParentFile:"+filesDir.getParent());
//        SystemConfig.INSTANCE.configDataDir(filesDir.getParent());
//
//        String sandboxPath = filesDir.getAbsolutePath();
//        String resPath = getApplicationContext().getExternalFilesDir("").getAbsolutePath();
//        AccessConfigMgr.cfgInstance().SetCfg(sandboxPath, resPath, false);
//
//        String areaUrl = AccessFetchMgr.fetchInstance().LocalConfigVal("androidCrashServerUrl");
//        String crashAppId = AccessFetchMgr.fetchInstance().LocalConfigVal("androidCrashSightId");
//        if (TextUtils.isEmpty(areaUrl) || TextUtils.isEmpty(crashAppId)){
//            Logger.i("crash参数为空");
//        }else{
//            Logger.i("crash初始化url：" + areaUrl);
//            Logger.i("crash初始化appId：" + crashAppId);
//            CrashSightUtils.init(getApplicationContext(), areaUrl, crashAppId, false);
//        }
        //如使用了Multidex 需要指定 hoolaisdk相关代码到主dex中
        //-keep com.hoolai.**
        FastSdk.onApplicationCreate(this);
    }

    @Override
    public void onTerminate() {
        super.onTerminate();
        FastSdk.onTerminate(this);
    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        FastSdk.onConfigurationChanged(this, newConfig);

    }

    @Override
    protected void attachBaseContext(Context context) {
        super.attachBaseContext(context);
        FastSdk.attachBaseContext(this, context);
    }

    @Override
    public void onTrimMemory(int level) {
        super.onTrimMemory(level);
        FastSdk.onTrimMemory(this, level);
    }
}
