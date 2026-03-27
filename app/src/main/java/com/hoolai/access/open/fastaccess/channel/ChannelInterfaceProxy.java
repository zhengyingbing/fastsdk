package com.hoolai.access.open.fastaccess.channel;

import static java.util.regex.Pattern.compile;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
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
import com.hoolai.access.open.crash.CrashSightUtils;
import com.hoolai.access.open.fastaccess.channel.request.EventType;
import com.hoolai.access.open.fastaccess.channel.request.PayParams;
import com.hoolai.access.open.fastaccess.channel.request.PlayerInfo;
import com.hoolai.access.open.fastaccess.interf.OaidHandler;
import com.hoolai.access.open.fastaccess.listen.GlobalRegister;
import com.hoolai.access.open.fastaccess.listen.NotifyListener;
import com.hoolai.access.open.fastaccess.listen.PrivacyDialogNotify;
import com.hoolai.access.open.fastaccess.splash.LauncherActivity;
import com.hoolai.access.open.fastaccess.utils.AppUtils;
import com.hoolai.access.open.fastaccess.utils.Logger;
import com.hoolai.access.open.fastaccess.utils.NetUtils;
import com.hoolai.access.open.fastaccess.utils.PermissionUtils;
import com.hoolai.access.open.fastaccess.utils.ResUtils;
import com.hoolai.access.open.fastaccess.utils.SPUtils;
import com.hoolai.access.open.fastaccess.utils.SysUtil;
import com.hoolai.access.open.fastaccess.utils.VersionUtils;
import com.hoolai.access.open.fastaccess.view.HLAgreementDialog;
import com.hoolai.access.open.fastaccess.view.LoadingManager;
import com.hoolai.access.open.fastaccess.webview.HLBrowserActivity;

import java.io.File;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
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
    /**
     * 缓存网络探测过的url
     */
    List<String> urlList = new ArrayList<>();
    /**
     * cls网络探测功能需要解析的指定字段
     */
    private static final String[] urlKeys = {"gameResourceUrl", "gameLoginServerUrl", "gameServerUrl"};
    private static final int TIRAMISU = 33;

    private boolean copyAccessConfig, copyAccessIni;

    @Override
    public void copyCfg(boolean cpyCfg, boolean cpyIni) {
        this.copyAccessConfig = cpyCfg;
        this.copyAccessIni = cpyIni;
    }
    public ChannelInterfaceProxy(AbstractChannelInterfaceImpl abstractChannelInterfaceImpl) {
        mImpl = abstractChannelInterfaceImpl;

    }

    @Override
    public void onCreate(Activity activity) {
        Logger.i("ChannelInterfaceProxy.onCreate");
        AccessDynamicMgr.dynamicInstance().GameInvoke(MethodInvoke.M_INIT);
        mImpl.onCreate(activity);
        HomeKeyReceiver receiver = new HomeKeyReceiver();
        IntentFilter filter = new IntentFilter();
        try {
            filter.addAction(Intent.ACTION_CLOSE_SYSTEM_DIALOGS);
            filter.addAction(Intent.ACTION_SCREEN_OFF);
            if (Build.VERSION.SDK_INT >= TIRAMISU) {
                int value = Context.class.getField("RECEIVER_NOT_EXPORTED").getInt(null);
                activity.getApplicationContext().registerReceiver(receiver, filter, value);
            } else {
                activity.getApplicationContext().registerReceiver(receiver, filter);
            }
        } catch (Exception ignore) {
            activity.getApplicationContext().registerReceiver(receiver, filter);
        }

        activity.startActivity(new Intent(activity, LauncherActivity.class));
        activity.overridePendingTransition(0, 0);

        AppUtils.init(activity.getApplicationContext());
        ResUtils.init(activity.getApplicationContext());
        setConfig(activity);
    }

    protected synchronized void setOaid(Activity activity) {
        if (!TextUtils.isEmpty(mImpl.mOaid)) {
            return;
        }
        Logger.i("ChannelInterfaceProxy.开始获取oaid");
        long startTime = System.currentTimeMillis();
        try {
            Class<?> cls = Class.forName("com.hoolai.access.oaid.OaidUtils");
            Class<?> callback = Class.forName("com.hoolai.access.oaid.OaidInterface");
            OaidHandler mHandler = new OaidHandler(str -> {
                Logger.i("ChannelInterfaceProxy.callback oaid:" + str);
                if (!TextUtils.isEmpty(str)){
                    SPUtils.getInstance().setStringValue("OAID", str);
                    if (System.currentTimeMillis() - startTime <= 2000) {
                        AccessDynamicMgr.dynamicInstance().UpdateDeviceInfo(DynamicType.Oaid, str);
                        mImpl.mOaid = str;
                    }
                } else {
                    SPUtils.getInstance().setStringValue("OAID", "0");
                    mImpl.mOaid = "0";
                }
            });
            Object mObj = Proxy.newProxyInstance(getClass().getClassLoader(), new Class[]{callback}, mHandler);
            Method mMethod = cls.getDeclaredMethod("getOaid", new Class[]{Activity.class, callback});
            mMethod.invoke(cls.newInstance(), new Object[]{activity, mObj});
        } catch (Exception e) {
            SPUtils.getInstance().setStringValue("OAID", "0");
            mImpl.mOaid = "0";
            e.printStackTrace();
            Logger.i("ChannelInterfaceProxy.未接入oaid, 初始化assets配置");
        }
    }

    protected void setOaid(int timeout) {
        if (TextUtils.isEmpty(mImpl.mOaid) && timeout <= 2000) {
            Logger.i("ChannelInterfaceProxy.检测oaid获取：" + timeout);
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
        Logger.i("ChannelInterfaceProxy.onStart");
        mImpl.onStart();
    }


    @Override
    public void onRestart(Activity activity) {
        Logger.i("ChannelInterfaceProxy.onRestart");
        mImpl.onRestart();
    }

    @Override
    public void onResume(Activity activity) {

    }

    @Override
    public void onPause(Activity activity) {
        Logger.i("ChannelInterfaceProxy.onPause");
        mImpl.onPause();
    }

    @Override
    public void onStop(Activity activity) {
        Logger.i("ChannelInterfaceProxy.onStop");
        mImpl.onStop();
    }

    @Override
    public void onDestroy(Activity activity) {
        Logger.i("ChannelInterfaceProxy.onDestroy");
        AccessDynamicMgr.dynamicInstance().AppStatus(AppStatus.TERMINATE);
        LoadingManager.hide();
        mImpl.onDestroy();
    }


    @Override
    public void onActivityResult(Activity activity, int requestCode, int resultCode, Intent data) {
        Logger.i("ChannelInterfaceProxy.onActivityResult");
        mImpl.onActivityResult(requestCode, resultCode, data);
    }

    @Override
    public void onNewIntent(Intent intent) {
        Logger.i("ChannelInterfaceProxy.onNewIntent");
        mImpl.onNewIntent(intent);
    }

    @Override
    public void onSaveInstanceState(Bundle outState) {
        Logger.i("ChannelInterfaceProxy.onSaveInstanceState");
        mImpl.onSaveInstanceState(outState);
    }

    @Override
    public void onBackPressed() {
        Logger.i("ChannelInterfaceProxy.onBackPressed");
        mImpl.onBackPressed();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        Logger.i("ChannelInterfaceProxy.onRequestPermissionsResult");
        for (String permission : permissions) {
            if (requestCode == permission.hashCode()) {
                if (grantResults[0] != PackageManager.PERMISSION_GRANTED) {
                    PermissionUtils.showDialog(mImpl.mActivity, permission);
                }
            }
            PermissionUtils.removePermission(permission);
        }
        mImpl.onRequestPermissionsResult(requestCode, permissions, grantResults);
    }

    @Override
    public boolean dispatchKeyEvent(KeyEvent event) {
        Logger.i("ChannelInterfaceProxy.dispatchKeyEvent");
        mImpl.dispatchKeyEvent(event);
        return false;
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent ev) {
        Logger.i("ChannelInterfaceProxy.dispatchTouchEvent");
        mImpl.dispatchTouchEvent(ev);
        return false;
    }

    @Override
    public void onConfigurationChanged(Activity activity, Configuration newConfig, Resources res) {
        Logger.i("ChannelInterfaceProxy.onConfigurationChanged");
        if (newConfig.fontScale != 1) {
            getResources(res);
        }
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
        Logger.i("ChannelInterfaceProxy.logout");
        mImpl.mActivity.runOnUiThread(new Runnable() {
            @Override
            public void run() {
                mImpl.logout();
            }
        });
    }

    @Override
    public void exit() {
        Logger.i("ChannelInterfaceProxy.exit");
        mImpl.exit();
    }

    @Override
    public void pay(PayParams payParams) {
        mImpl.mActivity.runOnUiThread(new Runnable() {
            @Override
            public void run() {
                Logger.i("ChannelInterfaceProxy.pay:" + payParams.toString());
                AccessDynamicMgr.dynamicInstance().GameInvoke(MethodInvoke.M_PAY);
                if (mImpl.checkParams(payParams)) {
                    mImpl.pay(payParams);
                }
            }
        });
    }

    @Override
    public void report(EventType eventType, PlayerInfo playerInfo) {
        Logger.i("ChannelInterfaceProxy.PlayerInfo:" + playerInfo.toString());
        mImpl.report(eventType, playerInfo);
        /*try {
            String extra = playerInfo.getExtra();
            if (TextUtils.isEmpty(extra)) {
                return;
            }
            if (extra.contains(urlKeys[0]) || extra.contains(urlKeys[1]) || extra.contains(urlKeys[2])) {
                clsReport(extra);
            }
        } catch (Exception ignore) {

        }*/
    }

    /*private synchronized void clsReport(String param) {
        Map<String, String> map = new HashMap<>();
        String[] pairs = param.split(",");
        for (String pair : pairs) {
            String[] kv = pair.split(":");
            map.put(kv[0].trim(), kv[1].trim());
        }
        for (String urlKey : urlKeys) {
            String urlValue = map.get(urlKey);
            if (!TextUtils.isEmpty(urlValue) && !urlList.contains(urlValue)) {
                ClsUtils.ping(urlValue);
//                    try {
//                        Class<?> cls = Class.forName("com.hoolai.access.open.fastaccess.utils.ClsUtils");
//                        Method method = cls.getDeclaredMethod("ping", new Class[]{String.class});
//                        method.invoke(cls.newInstance(), new Object[]{urlValue});
//                    } catch (Exception e) {
//                        e.printStackTrace();
//                    }
                urlList.add(urlValue);
            }
        }
    }*/

    //第三方统计报送的初始化时机
    protected abstract void register(Activity activity);

    protected void updateDeviceInfo(Activity activity) {
        AccessDynamicMgr.dynamicInstance().UpdateDeviceInfo(DynamicType.Mac, SysUtil.getMacFromHardware());
        AccessDynamicMgr.dynamicInstance().UpdateDeviceInfo(DynamicType.Disk, SysUtil.getSDCardMemory(activity, 0));
        AccessDynamicMgr.dynamicInstance().UpdateDeviceInfo(DynamicType.Ratio, SysUtil.getRatio(activity));
        AccessDynamicMgr.dynamicInstance().UpdateDeviceInfo(DynamicType.AvailableMemory, SysUtil.getAvailMemory(activity));
        AccessDynamicMgr.dynamicInstance().UpdateDeviceInfo(DynamicType.Memory, SysUtil.getTotalMemory());
        AccessDynamicMgr.dynamicInstance().UpdateDeviceInfo(DynamicType.Cpu, SysUtil.getCpuInfo());
        AccessDynamicMgr.dynamicInstance().UpdateDeviceInfo(DynamicType.Carrier, SysUtil.getCarrier(activity));
        AccessDynamicMgr.dynamicInstance().UpdateDeviceInfo(DynamicType.Imei, String.valueOf(SysUtil.getImei(activity)));
        AccessDynamicMgr.dynamicInstance().UpdateDeviceInfo(DynamicType.AppVersion, SysUtil.getAppVersionName(activity.getApplicationContext()));
        AccessDynamicMgr.dynamicInstance().UpdateDeviceInfo(DynamicType.SdkVersion, VersionUtils.getSdkVersion(activity));
        AccessDynamicMgr.dynamicInstance().UpdateDeviceInfo(DynamicType.Network, NetUtils.getNetWorkState(activity));
        AccessDynamicMgr.dynamicInstance().UpdateDeviceInfo(DynamicType.CountryCode, SysUtil.getCountryCode(activity));
        String androidId = SysUtil.getAndroidId(activity);
        if (!TextUtils.isEmpty(androidId)) {
            try {
                AccessDynamicMgr.dynamicInstance().UpdateDeviceInfo(DynamicType.AndroidId, androidId);
                Logger.i("获取androidId：" + androidId);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        Logger.i("网络类型 == " + NetUtils.getNetWorkState(activity));
        LocaleList locales;
        String toLanguageTags = null;
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.N) {
            locales = activity.getResources().getConfiguration().getLocales();
            toLanguageTags = locales.toLanguageTags();
        }
        if (TextUtils.isEmpty(toLanguageTags)) {
            toLanguageTags = "zh-Hans-CN";
        }
        if (toLanguageTags.contains(",")) {
            toLanguageTags = toLanguageTags.split(",")[0];
        }
        Logger.i("languageTags:" + toLanguageTags);
        AccessDynamicMgr.dynamicInstance().UpdateDeviceInfo(DynamicType.Language, toLanguageTags);
    }

    protected static void showAgreementDialog(final Activity context, Map<String, String> map) {
        if (map == null) {
            Logger.i("隐私协议map为空");
            return;
        }
        String message = map.get("message");
        if (message == null) {
            Logger.i("隐私协议message为空");
            return;
        }
        //部分应用名带书名号，故只处理第一个逗号之后的内容
        String str0 = message.replace(message.substring(0, message.indexOf("，") + 1), "");
        SpannableStringBuilder ssb = new SpannableStringBuilder();
        ssb.append(message);
        Pattern pattern = compile("《(.*?)》");
        Matcher matcher = pattern.matcher(str0);
        try {
            int i = 0;
            while (matcher.find()) {
                String url = map.get(String.valueOf(i));
                String str = matcher.group();
                ssb.setSpan(new ClickableSpan() {
                    @Override
                    public void onClick(View widget) {
//                        HLWebViewDialog dialog = new HLWebViewDialog(context);
//                        dialog.setTitle(str).setWebUrl(url).show();
                        HLBrowserActivity.start(context, url);
                    }

                    @Override
                    public void updateDrawState(TextPaint ds) {
                        super.updateDrawState(ds);
                        ds.setColor(Color.parseColor("#1992CF"));
                        ds.setUnderlineText(false);
                        ds.clearShadowLayer();
                    }
                }, message.indexOf(str), message.indexOf(str) + str.length(), 0);
                i++;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        String tip = AccessFetchMgr.fetchInstance().LocalizationDes("tip");
        if (TextUtils.isEmpty(tip)) {
            tip = "温馨提示";
        }
        GlobalRegister customRegister = GlobalRegister.getInstance();
        NotifyListener register = customRegister.getRegister(GlobalRegister.RegisterType.PrivacyDialogNotify);
        customRegister.status = true;
        if (register != null) {
            PrivacyDialogNotify privacyDialogNotify = (PrivacyDialogNotify) register;
            privacyDialogNotify.close("close activity");
        }
        HLAgreementDialog dialog = new HLAgreementDialog(context);
        dialog.setTitle(tip)
                .setContent(ssb)
                .setConfirmClickListener(new HLAgreementDialog.OnConfirmClickListener() {
                    @Override
                    public void confirm() {
                        AccessDynamicMgr.dynamicInstance().FinishDialog();
                    }
                }).setCancelClickListener(new HLAgreementDialog.OnCancelClickListener() {
                    @Override
                    public void cancel() {
                        Logger.i("开始执行退出");
                        context.moveTaskToBack(true);
                        context.finish();
                        //建议游戏按照下面代码逻辑，退出程序兼容性最好，否则可能会造成oppop、vivo等渠道退出不彻底，导致再次点击启动应用黑屏。
                        Intent intent = new Intent(Intent.ACTION_MAIN);
                        intent.addCategory(Intent.CATEGORY_HOME);
                        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                        context.startActivity(intent);
                        android.os.Process.killProcess(android.os.Process.myPid());
//                AccessDynamicMgr.dynamicInstance().CancelDialog();

                    }
                }).show();

    }

//    private String getSdkVersion(Context context) {
//        AssetManager assets = context.getAssets();
//        InputStream stream = null;
//        try {
//            stream = assets.open("sdk_version.cfg");
//            BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(stream));
//            String line = bufferedReader.readLine().trim().replace(" ", "");
//            if (!TextUtils.isEmpty(line)){
//                line = line.toUpperCase();
//                int index = line.indexOf(":");
//                String sdkversion = line.substring(index + 1);
//                Logger.i("ChannelInterfaceProxy.SDK_VERSION = " + sdkversion);
//                return sdkversion;
//            }
//        } catch (IOException e) {
//            return "unknown";
//        }
//        return "unknown";
//    }

    private void setConfig(Activity activity) {
        File filesDir = activity.getApplicationContext().getFilesDir();
        File externalFilesDir = activity.getApplicationContext().getExternalFilesDir("");
        if (externalFilesDir == null) {
            externalFilesDir = filesDir;
        }
        String sandboxPath = filesDir.getAbsolutePath();
        String resPath = externalFilesDir.getAbsolutePath();
        Logger.i("进行JNI代理设置");
        try {
            Intent intent = activity.getIntent();
            Uri uri = intent.getData();
            if (uri != null) {
                String secret = uri.getQueryParameter("secret");
                String host = uri.getQueryParameter("host");
                String port = uri.getQueryParameter("port");
                String type = uri.getQueryParameter("type");
                if (!TextUtils.isEmpty(secret) && !TextUtils.isEmpty(host) && !TextUtils.isEmpty(port)) {
                    secret = secret.replaceAll(" ", "+");
                    Logger.e("secret：" + secret + "\nhost：" + host + "\nport：" + port);
                    FastSdk.setProxy(TextUtils.isEmpty(type) ? 0 : 1, secret.replace(" ", "+"), host, port);
                    Logger.e("start print log..");
                    Logger.isDebug = true;
                }
            } else {
                Logger.e("no proxy..");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        if (!copyAccessConfig || !copyAccessIni) {
            Logger.e("配置文件不存在!");
            PlayerInfo playerInfo = new PlayerInfo();
            playerInfo.setClassField("configuration file does not exist!");
            playerInfo.setExtendAction("channel_init_failed");
            playerInfo.setPhylum("1.3");
            report(EventType.CustomerAction, playerInfo);
            FastSdk.hlSystemListener.onInitFailed("初始化失败!配置文件不存在!");
        } else {
            AccessConfigMgr.cfgInstance().SetContext(activity.getApplicationContext());
            register(activity);
            Logger.i("init setConfig ---" + Thread.currentThread().getName());
            reportActiveApp();
            AccessConfigMgr.cfgInstance().SetCfg(sandboxPath, resPath, true);
        }
    }

    private void reportActiveApp(){
        PlayerInfo playerInfo = new PlayerInfo();
        playerInfo.setExtendAction("active_app");
        playerInfo.setPhylum("0.1");
        FastSdk.report(EventType.CustomerAction, playerInfo);
    }

    public static void initCrashSight(Context context) {
        String areaUrl = AccessFetchMgr.fetchInstance().LocalConfigVal("androidCrashServerUrl");
        String crashAppId = AccessFetchMgr.fetchInstance().LocalConfigVal("androidCrashSightId");
        if (TextUtils.isEmpty(areaUrl) || TextUtils.isEmpty(crashAppId)) {
            Logger.i("crash参数为空");
        } else {
            Logger.i("crash初始化url：" + areaUrl);
            Logger.i("crash初始化appId：" + crashAppId);
            if (context == null) {
                context = AbsActivityManager.getInstance().getCurrentActivity().getApplicationContext();
            }
            CrashSightUtils.init(context, areaUrl, crashAppId, false);
        }
    }
}
