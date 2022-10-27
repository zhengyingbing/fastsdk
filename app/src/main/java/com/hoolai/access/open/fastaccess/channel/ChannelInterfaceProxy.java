package com.hoolai.access.open.fastaccess.channel;

import android.app.Activity;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.res.AssetManager;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.LocaleList;
import android.text.SpannableStringBuilder;
import android.text.TextPaint;
import android.text.TextUtils;
import android.text.style.ClickableSpan;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import com.access.platform.library.AccessConfigMgr;
import com.access.platform.library.AccessDynamicMgr;
import com.access.platform.library.AccessFetchMgr;
import com.access.platform.library.model.AppStatus;
import com.access.platform.library.model.DynamicType;
import com.access.platform.library.model.MethodInvoke;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.hoolai.access.open.fastaccess.channel.request.EventType;
import com.hoolai.access.open.fastaccess.channel.request.PayParams;
import com.hoolai.access.open.fastaccess.channel.request.PlayerInfo;
import com.hoolai.access.open.fastaccess.interf.OaidHandler;
import com.hoolai.access.open.fastaccess.utils.AppUtils;
import com.hoolai.access.open.fastaccess.utils.Logger;
import com.hoolai.access.open.fastaccess.utils.ResUtils;
import com.hoolai.access.open.fastaccess.utils.SysUtil;
import com.hoolai.access.open.fastaccess.utils.ThreadPoolManager;
import com.hoolai.access.open.fastaccess.view.AgreementDialog;
import com.hoolai.access.open.fastaccess.view.LoadingManager;
import com.hoolai.access.open.fastaccess.view.WebViewDialog;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.net.NetworkInterface;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @author: zhengyingbing
 * @desc: 渠道接口实现基类
 * @date: 2021/10/20 17:20
 */
public abstract class ChannelInterfaceProxy implements ChannelInterface {

    AbstractChannelInterfaceImpl mImpl;
    private boolean isOaidCallback;

    public ChannelInterfaceProxy(AbstractChannelInterfaceImpl abstractChannelInterfaceImpl) {
        mImpl = abstractChannelInterfaceImpl;

    }

    @Override
    public void onCreate(Activity activity) {
        Logger.i("ChannelInterfaceProxy onCreate");
        AccessDynamicMgr.dynamicInstance().GameInvoke(MethodInvoke.M_INIT);
        mImpl.onCreate(activity);
//        activity.getApplicationContext().registerReceiver(mHomeKeyEventReceiver, new IntentFilter(Intent.ACTION_CLOSE_SYSTEM_DIALOGS));
        HomeKeyReceiver receiver = new HomeKeyReceiver();
        activity.getApplicationContext().registerReceiver(receiver, new IntentFilter(Intent.ACTION_CLOSE_SYSTEM_DIALOGS));
        AppUtils.init(activity.getApplicationContext());
        ResUtils.init(activity.getApplicationContext());
        setConfig(activity);
    }

    protected synchronized void setOaid(Activity activity){
        if (!TextUtils.isEmpty(mImpl.mOaid)){
            return;
        }
        Logger.i("开始获取oaid");
        long startTime = System.currentTimeMillis();
        try {
            Class<?> cls = Class.forName("com.hoolai.access.oaid.OaidUtils");
            Class<?> callback = Class.forName("com.hoolai.access.oaid.OaidInterface");
            OaidHandler mHandler = new OaidHandler(str -> {
                isOaidCallback = true;
                if (System.currentTimeMillis() - startTime <= 2000){
                    Logger.i("上传oaid:" + str);
                    if (!TextUtils.isEmpty(str)) {
                        mImpl.mOaid = str;
                        AccessDynamicMgr.dynamicInstance().UpdateDeviceInfo(DynamicType.Oaid, str);
                    }
                }
            });
            Object mObj = Proxy.newProxyInstance(getClass().getClassLoader(), new Class[]{callback}, mHandler);
            Method mMethod = cls.getDeclaredMethod("getOaid", new Class[]{Activity.class, callback});
            mMethod.invoke(cls.newInstance(), new Object[]{activity, mObj});
            Handler handler = new Handler();
            handler.postDelayed(() -> {
                if (!isOaidCallback){
                    Logger.i("未获取到oaid, 初始化assets配置");
                }
            }, 2000);

        } catch (Exception e) {
            Logger.i("未接入oaid, 初始化assets配置");
        }
    }

    protected void setOaid(int timeout){
        if (TextUtils.isEmpty(mImpl.mOaid) && timeout <= 2000){
            Logger.i("检测oaid获取：" + timeout);
            try {
                Thread.sleep(500);
                setOaid(timeout + 500);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }

    @Override
    public void onStart(Activity activity) {
        Logger.i("onStart");
        mImpl.onStart();
        HomeKeyReceiver.stop = false;
    }


    @Override
    public void onRestart(Activity activity) {
        Logger.i("onRestart");
        mImpl.onRestart();
    }

    @Override
    public void onResume(Activity activity) {

    }

    @Override
    public void onPause(Activity activity) {
        Logger.i("onPause");
        mImpl.onPause();
    }

    @Override
    public void onStop(Activity activity) {
        Logger.i("onStop");
        mImpl.onStop();
        HomeKeyReceiver.stop = true;
    }

    @Override
    public void onDestroy(Activity activity) {
        Logger.i("onDestroy");
        Logger.i("程序终止");
        AccessDynamicMgr.dynamicInstance().AppStatus(AppStatus.TERMINATE);
        LoadingManager.hide();
        mImpl.onDestroy();
    }


    @Override
    public void onActivityResult(Activity activity, int requestCode, int resultCode, Intent data) {
        Logger.i("onActivityResult");
        mImpl.onActivityResult(requestCode, resultCode, data);
    }

    @Override
    public void onNewIntent(Intent intent) {
        Logger.i("onNewIntent");
        mImpl.onNewIntent(intent);
    }

    @Override
    public void onSaveInstanceState(Bundle outState) {
        Logger.i("onSaveInstanceState");
        mImpl.onSaveInstanceState(outState);
    }

    @Override
    public void onBackPressed() {
        Logger.i("onBackPressed");
        mImpl.onBackPressed();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        Logger.i("onRequestPermissionsResult");
        mImpl.onRequestPermissionsResult(requestCode, permissions, grantResults);
    }

    @Override
    public boolean dispatchKeyEvent(KeyEvent event) {
        Logger.i("dispatchKeyEvent");
        mImpl.dispatchKeyEvent(event);
        return false;
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent ev) {
        Logger.i("dispatchTouchEvent");
        mImpl.dispatchTouchEvent(ev);
        return false;
    }

    @Override
    public void onConfigurationChanged(Activity activity, Configuration newConfig, Resources res) {
        Logger.i("onConfigurationChanged");
        if (newConfig.fontScale != 1)//非默认值
            getResources(res);
        mImpl.onConfigurationChanged(activity, newConfig);
    }

    @Override
    public Resources getResources(Resources res) {
//        Resources res = super.getResources();
        if (res.getConfiguration().fontScale != 1) {//非默认值
            Configuration newConfig = new Configuration();
            newConfig.setToDefaults();//设置默认
            res.updateConfiguration(newConfig, res.getDisplayMetrics());
        }
        return res;
    }

    @Override
    public void logout() {
        Logger.i("logout");
        mImpl.mActivity.runOnUiThread(new Runnable() {
            @Override
            public void run() {
                mImpl.logout();
            }
        });
    }

    @Override
    public void exit() {
        Logger.i("exit");
        mImpl.exit();
    }

    @Override
    public void pay(PayParams payParams) {
        mImpl.mActivity.runOnUiThread(new Runnable() {
            @Override
            public void run() {
                Logger.i("pay:"+payParams.toString());
                AccessDynamicMgr.dynamicInstance().GameInvoke(MethodInvoke.M_PAY);
                mImpl.pay(payParams);
            }
        });
    }

    @Override
    public void report(EventType eventType, PlayerInfo playerInfo) {
        Logger.i("PlayerInfo:"+playerInfo.toString());
        mImpl.report(eventType, playerInfo);
    }

    //第三方统计报送的初始化时机
    protected abstract void register(Activity activity);

    protected void updateDeviceInfo(Activity activity) {
        AccessDynamicMgr.dynamicInstance().UpdateDeviceInfo(DynamicType.Mac, SysUtil.getMacFromHardware());
        AccessDynamicMgr.dynamicInstance().UpdateDeviceInfo(DynamicType.Disk, SysUtil.getSDCardMemory(activity, 0));
        AccessDynamicMgr.dynamicInstance().UpdateDeviceInfo(DynamicType.Ratio, SysUtil.getRatio(activity));
        AccessDynamicMgr.dynamicInstance().UpdateDeviceInfo(DynamicType.AvailableMemory, SysUtil.getAvailMemory(activity));
        AccessDynamicMgr.dynamicInstance().UpdateDeviceInfo(DynamicType.Memory, String.valueOf(SysUtil.getTotalMemory()));
        AccessDynamicMgr.dynamicInstance().UpdateDeviceInfo(DynamicType.Cpu, String.valueOf(SysUtil.getCpuInfo()));
        AccessDynamicMgr.dynamicInstance().UpdateDeviceInfo(DynamicType.Carrier, SysUtil.getCarrier(activity));
        AccessDynamicMgr.dynamicInstance().UpdateDeviceInfo(DynamicType.Imei, String.valueOf(SysUtil.getImei(activity)));
        AccessDynamicMgr.dynamicInstance().UpdateDeviceInfo(DynamicType.AppVersion, SysUtil.getAppVersionName(activity.getApplicationContext()));
        AccessDynamicMgr.dynamicInstance().UpdateDeviceInfo(DynamicType.SdkVersion, getSdkVersion(activity));
        LocaleList locales;
        String toLanguageTags = null;
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.N) {
            locales = activity.getResources().getConfiguration().getLocales();
            toLanguageTags = locales.toLanguageTags();
        }
        if (TextUtils.isEmpty(toLanguageTags)) {
            toLanguageTags = "zh-Hans-CN";
        }
        AccessDynamicMgr.dynamicInstance().UpdateDeviceInfo(DynamicType.Language, toLanguageTags);
    }

    protected static void showAgreementDialog(final Context context, Map<String, String> map,
        final OnAgreementListener onAgreementListener) {
        String message = map.get("message");
        //部分应用名带书名号，故只处理第一个逗号之后的内容
        String str0 = message.replace(message.substring(0, message.indexOf("，") + 1), "");
        SpannableStringBuilder ssb = new SpannableStringBuilder();
        ssb.append(message);
        Pattern pattern = Pattern.compile("《(.*?)》");
        Matcher matcher = pattern.matcher(str0);
        try{
            int i = 0;
            while(matcher.find()){
                String url = map.get(String.valueOf(i));
                String str = matcher.group();
                ssb.setSpan(new ClickableSpan() {
                    @Override
                    public void onClick(View widget) {
                        showWebViewDialog(context, str, url);
                    }
                    @Override
                    public void updateDrawState(TextPaint ds) {
                        super.updateDrawState(ds);
                        ds.setColor(Color.parseColor("#1992CF"));
                        ds.setUnderlineText(false);
                        ds.clearShadowLayer();
                    }
                },  message.indexOf(str), message.indexOf(str) + str.length(),0);
                i++;
            }
        }catch (Exception e){
            e.printStackTrace();
        }

//        String[] temp = str0.split("《");
//        for(int i = 0; i < temp.length; i++){
//            if (i > 0 && i < temp.length){
//                String url = map.get(String.valueOf(i - 1));
//                String str = temp[i].split("》")[0];
//                ssb.setSpan(new ClickableSpan() {
//                    @Override
//                    public void onClick(View widget) {
//                        showWebViewDialog(context, "《" + str + "》", url);
//                    }
//                    @Override
//                    public void updateDrawState(TextPaint ds) {
//                        super.updateDrawState(ds);
//                        ds.setColor(Color.parseColor("#1992CF"));
//                        ds.setUnderlineText(false);
//                        ds.clearShadowLayer();
//                    }
//                },  message.indexOf(str) - 1, message.indexOf(str) + str.length() + 1,0);
//            }
//        }

        //隐私协议弹框的建造器
        AgreementDialog.Builder builder = new AgreementDialog.Builder(context);
        builder.setMessage(ssb);
        builder.setTitle(AccessFetchMgr.fetchInstance().LocalizationDes("tip"));
        builder.setPositiveButton(new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
                onAgreementListener.agree();
            }
        });
        builder.setNegativeButton(new android.content.DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
                Intent intent = new Intent(Intent.ACTION_MAIN);
                intent.addCategory(Intent.CATEGORY_HOME);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                context.startActivity(intent);
                android.os.Process.killProcess(android.os.Process.myPid());
            }
        });
        builder.create();

    }

    public interface OnAgreementListener {
        void agree();
    }

    private static void showWebViewDialog(final Context context, final String title, final String url) {
        WebViewDialog.Builder builder = new WebViewDialog.Builder(context);
        builder.setMessage(url);
        builder.setTitle(title);
        builder.create();
    }

    public static String getMacFromHardware() {
        try {
            ArrayList<NetworkInterface> all = Collections.list(NetworkInterface.getNetworkInterfaces());
            for (NetworkInterface nif : all) {
                if (!nif.getName().equals("wlan0"))
                    continue;
                byte macBytes[] = nif.getHardwareAddress();
                if (macBytes == null) return "";
                StringBuilder res1 = new StringBuilder();
                for (Byte b : macBytes) {
                    res1.append(String.format("%02X:", b));
                }
                if (!TextUtils.isEmpty(res1)) {
                    res1.deleteCharAt(res1.length() - 1);
                }
                return res1.toString();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return "";
    }

    private String getSdkVersion(Context context) {
        AssetManager assets = context.getAssets();
        InputStream stream = null;
        try {
            stream = assets.open("sdk_version.cfg");
            BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(stream));
            String line = bufferedReader.readLine().trim().replace(" ", "");
            if (!TextUtils.isEmpty(line)){
                line = line.toUpperCase();
                int index = line.indexOf(":");
                String sdkversion = line.substring(index + 1);
                Logger.i("SDK_VERSION = " + sdkversion);
                return sdkversion;
            }
        } catch (IOException e) {
            return "unknown";
        }
        return "unknown";
    }

    private void setConfig(Activity activity){
        //获取设备相关信息
        File filesDir = activity.getApplicationContext().getFilesDir();
        String sandboxPath = filesDir.getAbsolutePath();
        String resPath = activity.getApplicationContext().getExternalFilesDir("").getAbsolutePath();

        AccessConfigMgr.cfgInstance().SetContext(activity.getApplicationContext());

        Logger.i("沙箱路径 ： " + sandboxPath);
        Logger.i("资源路径 ： " + resPath);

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

        if (!copyAssetAndWrite(activity.getApplicationContext(), "access.config", resPath)
                || !copyAssetAndWrite(activity.getApplicationContext(), "access_localization.ini", resPath)) {
            Logger.e("配置文件不存在!");
        }else{
            register(activity);
            AccessConfigMgr.cfgInstance().SetCfg(sandboxPath, resPath, true);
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
