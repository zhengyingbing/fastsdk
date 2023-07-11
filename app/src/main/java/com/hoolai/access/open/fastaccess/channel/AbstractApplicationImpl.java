package com.hoolai.access.open.fastaccess.channel;

import android.app.Application;
import android.content.Context;
import android.content.res.Configuration;
import android.text.TextUtils;

import com.access.platform.library.AccessConfigMgr;
import com.access.platform.library.AccessDynamicMgr;
import com.access.platform.library.AccessFetchMgr;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.hoolai.access.hotfix.PatchManager;
import com.hoolai.access.open.fastaccess.utils.SPUtils;
import com.hoolai.access.log.LogUtils;
import com.hoolai.access.open.crash.CrashSightUtils;
import com.hoolai.access.open.fastaccess.utils.Logger;
import com.hoolai.access.open.fastaccess.utils.ThreadPoolManager;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Constructor;

/**
 * @author: zhengyingbing
 * @desc: 渠道SDKApplication实现基类
 * @date: 2021/10/20 17:22
 */
public abstract class AbstractApplicationImpl{

    private static AbstractApplicationImpl mInstance;

    // 空实现类
    private static class VoidApplicationImpl extends AbstractApplicationImpl {

        @Override
        public boolean isExtendChannelApplication(Application application) {
            return false;
        }
    }

    public static synchronized AbstractApplicationImpl getInstance(Application application) {
        if (mInstance == null) {
            LogUtils.getInstance().setDebug(true);
            try {
                String className = "com.hoolai.access.channel.impl.AccessApplicationImpl";
                Class<?> channelInterfaceImplClass = Class.forName(className);
                Constructor<?> constructor = channelInterfaceImplClass.getConstructor();
                mInstance = (AbstractApplicationImpl) constructor.newInstance();
                Logger.e("start copy resources..");

//                if(mInstance.isExtendChannelApplication(application)) {
//                    // 如果打包工具已经进行替换，这里就不需要处理了，使用空实现
//                    mInstance = new VoidApplicationImpl();
//                    Logger.i("VoidApplicationImpl.开始拷贝资源文件");
//                    mInstance.setConfig(application);
//                }
            } catch (Exception e) {
                // 没有新的实现方式，还按照之前的方式处理
                mInstance = new VoidApplicationImpl();
            }
            mInstance.setConfig(application);
        }
        return mInstance;
    }

    private static void initOtherCfg(Application application) {
        //ExCrashHandler.getInstance().init(application);
        Context context = application.getApplicationContext();
        if (context != null){
            SPUtils.getInstance().init(context);
            PatchManager.loadDex(context);
        }
    }

    /**
     * 判断是否已经继承了渠道指定的application
     *
     * @param application
     * @return
     */
    public abstract boolean isExtendChannelApplication(Application application);

    public void onApplicationCreate(Application application) {
        Logger.i("onApplicationCreate:"+application);
        initOtherCfg(application);
    }

    public void onApplicationTerminate(Application application) {
        Logger.i("onApplicationTerminate:"+application);
    }

    public void attachBaseContext(Application application, Context base) {
        Logger.i("attachBaseContext:"+application);
    }

    public void onConfigurationChanged(Application application, Configuration newConfig) {
        Logger.i("onConfigurationChanged:"+application);
    }

    private void setConfig(Application application){
        GlobalConfig.isSetCfg = true;
        //获取设备相关信息
        File filesDir = application.getFilesDir();
        String sandboxPath = filesDir.getAbsolutePath();
        String resPath = application.getExternalFilesDir("").getAbsolutePath();

        AccessConfigMgr.cfgInstance().SetContext(application);

        //获取代理配置文件并设置
        JSONObject jsonObject = JSON.parseObject(AssetCopyUtils.getProxyInfo(resPath));
        if (null != jsonObject){
            String host = jsonObject.getString("host");
            String port = jsonObject.getString("port");
            String pwd = jsonObject.getString("pwd");
            if (!TextUtils.isEmpty(host) && !TextUtils.isEmpty(port) && !TextUtils.isEmpty(pwd)) {
                AccessDynamicMgr.dynamicInstance().ConfigProxy(pwd, host, port);
                Logger.i("设置代理:" + host + ",pwd:" + pwd + ",prot:" + port);
            }
        }
        //设置c++日志级别 3:debug, 4:info, 5:warn, 6:error
        AccessDynamicMgr.dynamicInstance().SetOutputLevel(3);

        if (!copyAssetAndWrite(application, "access.config", resPath)
                || !copyAssetAndWrite(application, "access_localization.ini", resPath)) {
            Logger.e("配置文件不存在!");
            return;
        }
        ThreadPoolManager.CACHED_EXECUTOR.execute(() -> {
            Logger.i("init setConfig---"+Thread.currentThread().getName());
            AccessConfigMgr.cfgInstance().SetCfg(sandboxPath, resPath, false);
        });

        String areaUrl = AccessFetchMgr.fetchInstance().LocalConfigVal("androidCrashServerUrl");
        String crashAppId = AccessFetchMgr.fetchInstance().LocalConfigVal("androidCrashSightId");
        if (TextUtils.isEmpty(areaUrl) || TextUtils.isEmpty(crashAppId)){
            Logger.i("crash参数为空");
        }else{
            Logger.i("crash初始化url：" + areaUrl);
            Logger.i("crash初始化appId：" + crashAppId);
            CrashSightUtils.init(application, areaUrl, crashAppId, false);
        }
    }

    private static boolean copyAssetAndWrite(Context context, String fileName, String resPath) {
        try {
            File file = new File(resPath);
            file.delete();
            file.mkdirs();
            File outFile = new File(file, fileName);
            if (!outFile.exists()) {
                boolean res = outFile.createNewFile();
                if (!res) {
                    return false;
                }
            } else {
                if (outFile.length() > 10) {//表示已经写入一次
                    return true;
                }
            }
            InputStream is = context.getAssets().open(fileName);
            FileOutputStream fos = new FileOutputStream(outFile);
            byte[] buffer = new byte[1024];
            int byteCount;
            while ((byteCount = is.read(buffer)) != -1) {
                fos.write(buffer, 0, byteCount);
            }
            fos.flush();
            is.close();
            fos.close();
            return true;
        } catch (IOException e) {
            e.printStackTrace();
        }

        return false;
    }
}
