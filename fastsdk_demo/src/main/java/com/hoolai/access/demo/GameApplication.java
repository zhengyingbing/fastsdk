package com.hoolai.access.demo;

import android.app.Application;
import android.content.Context;
import android.content.res.Configuration;
import android.os.Process;
import android.text.TextUtils;

import com.hoolai.access.ex.HaCrashHandler;
import com.hoolai.access.log.LogLevel;
import com.hoolai.access.log.LogUtils;
import com.hoolai.access.open.fastaccess.channel.FastSdk;
import com.hoolai.access.open.fastaccess.utils.Logger;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;

public class GameApplication extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        LogUtils.getInstance()
                .setDebug(true)
                .setTag("fastsdk")
                .setLogLevel(LogLevel.INFO)
                .setWirteLocalFile(this.getExternalFilesDir("").getAbsolutePath(), "logging.txt", true);

        HaCrashHandler.getInstance().init(this);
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
}
