package com.hoolai.access.open.fastaccess.channel;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.res.AssetManager;
import android.graphics.Color;
import android.os.Handler;
import android.os.LocaleList;
import android.text.SpannableStringBuilder;
import android.text.TextPaint;
import android.text.TextUtils;
import android.text.style.ClickableSpan;
import android.view.View;

import androidx.annotation.NonNull;

import com.access.platform.library.AccessConfigMgr;
import com.access.platform.library.AccessDynamicMgr;
import com.access.platform.library.model.DynamicType;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.hoolai.access.open.fastaccess.interf.OaidHandler;
import com.hoolai.access.open.fastaccess.utils.Logger;
import com.hoolai.access.open.fastaccess.utils.SysUtil;
import com.hoolai.access.open.fastaccess.utils.ThreadPoolManager;
import com.hoolai.access.open.fastaccess.view.AgreementDialog;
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
        mImpl.hlSystemListener = FastSdk.hlSystemListener;
        mImpl.hlAccountListener = FastSdk.hlAccountListener;
        mImpl.hlPaymentListener = FastSdk.hlPaymentListener;
        mImpl.onCreate(activity);

        Logger.i("开始获取oaid");
        long startTime = System.currentTimeMillis();
        try {
            Class<?> cls = Class.forName("com.hoolai.access.oaid.OaidUtils");
            Class<?> callback = Class.forName("com.hoolai.access.oaid.OaidInterface");
            OaidHandler mHandler = new OaidHandler(str -> {
                mImpl.mOaid = str;
                isOaidCallback = true;

                if (System.currentTimeMillis() - startTime <= 2000){
                    Logger.i("上传oaid:" + str);
                    if (!TextUtils.isEmpty(str)) {
                        AccessDynamicMgr.dynamicInstance().UpdateDeviceInfo(DynamicType.Oaid, str);
                    }
                    Logger.i("初始化assets配置");
                    ThreadPoolManager.CACHED_EXECUTOR.execute(new Runnable() {
                        @Override
                        public void run() {
                            setConfig(activity);
//                            AccessConfigMgr.cfgInstance().InitServer();
                        }
                    });
                }
            });
            Object mObj = Proxy.newProxyInstance(getClass().getClassLoader(), new Class[]{callback}, mHandler);
            Method mMethod = cls.getDeclaredMethod("getOaid", new Class[]{Activity.class, callback});
            mMethod.invoke(cls.newInstance(), new Object[]{activity, mObj});

            Handler handler = new Handler();
            handler.postDelayed(() -> {
                if (!isOaidCallback){
                    Logger.i("未获取到oaid, 初始化assets配置");
                    setConfig(activity);
//                    AccessConfigMgr.cfgInstance().InitServer();
                }
            }, 2000);


        } catch (Exception e) {
            Logger.i("未接入oaid, 初始化assets配置");
            setConfig(activity);
//            AccessConfigMgr.cfgInstance().InitServer();
        }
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



    protected static void showAgreementDialog(final Context context, final String privacyUrl,
        final String userPrivacyUrl, final String str, final OnAgreementListener onAgreementListener) {
//        String str = "在您使用我们的服务前，请您务必审慎阅读、充分理解《用户协议》和《隐私政策》各条款。同时，您应当" +
//                "特别注意前述协议中免除或者减轻责任的条款、对您权利进行限制的条款、争议解决和司法管辖的条款。如您已" +
//                "经详细阅读并接受前述协议，请点击“同意”开始使用我们的服务。如您拒绝，将无法进入游戏。";
        SpannableStringBuilder ssb = new SpannableStringBuilder();
        ssb.append(str);
        ssb.setSpan(new ClickableSpan() {
            @Override
            public void onClick(View widget) {
                Logger.i("点击了用户协议");
                showWebViewDialog(context, "《用户服务协议》", userPrivacyUrl);
            }
            @Override
            public void updateDrawState(@NonNull TextPaint ds) {
                super.updateDrawState(ds);
                ds.setColor(Color.parseColor("#1992CF"));
                ds.setUnderlineText(false);
                ds.clearShadowLayer();
            }
        }, str.indexOf("《"), str.indexOf("》") + 1, 0);
        //最后一个出现的位置
        ssb.setSpan(new ClickableSpan() {
            @Override
            public void onClick(View widget) {
                Logger.i("点击了隐私协议");
                showWebViewDialog(context, "《隐私政策》", privacyUrl);
            }
            @Override
            public void updateDrawState(@NonNull TextPaint ds) {
                super.updateDrawState(ds);
                ds.setColor(Color.parseColor("#1992CF"));
                ds.setUnderlineText(false);
                ds.clearShadowLayer();
            }
        }, str.lastIndexOf("《"), str.lastIndexOf("》") + 1, 0);

        //隐私协议弹框的建造器
        AgreementDialog.Builder builder = new AgreementDialog.Builder(context);
        builder.setMessage(ssb);
        builder.setTitle("用户协议和隐私政策");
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
            return;
        }
        register(activity);
        AccessConfigMgr.cfgInstance().SetCfg(sandboxPath, resPath, true);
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
