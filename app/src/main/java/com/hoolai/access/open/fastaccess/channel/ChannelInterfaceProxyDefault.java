package com.hoolai.access.open.fastaccess.channel;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ApplicationInfo;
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
import com.access.platform.library.AccessDataMgr;
import com.access.platform.library.AccessDynamicMgr;
import com.access.platform.library.AccessFetchMgr;
import com.access.platform.library.AccessOptionMgr;
import com.access.platform.library.AccessPayMgr;
import com.access.platform.library.AccessUserMgr;
import com.access.platform.library.model.AccountType;
import com.access.platform.library.model.ActivityDataType;
import com.access.platform.library.model.ActivityType;
import com.access.platform.library.model.AdType;
import com.access.platform.library.model.AnnouncementData;
import com.access.platform.library.model.AppInfoType;
import com.access.platform.library.model.ChildAccount;
import com.access.platform.library.model.DataFlag;
import com.access.platform.library.model.DataType;
import com.access.platform.library.model.Dialog;
import com.access.platform.library.model.DialogService;
import com.access.platform.library.model.DialogType;
import com.access.platform.library.model.DynamicType;
import com.access.platform.library.model.ExecuteType;
import com.access.platform.library.model.GameCapabilityType;
import com.access.platform.library.model.GoodsItem;
import com.access.platform.library.model.InitInfo;
import com.access.platform.library.model.NotifyDataAdv;
import com.access.platform.library.model.OrderInfo;
import com.access.platform.library.model.PatchInfo;
import com.access.platform.library.model.PayInfo;
import com.access.platform.library.model.PayType;
import com.access.platform.library.model.SDKCapabilityType;
import com.access.platform.library.model.SDKPolicyInfo;
import com.access.platform.library.model.SDKPolicyType;
import com.access.platform.library.model.SdkViewFlag;
import com.access.platform.library.model.SelectZoneServer;
import com.access.platform.library.model.UserInfo;
import com.access.platform.library.model.UserZoneServer;
import com.access.platform.library.model.WebMode;
import com.access.platform.library.model.ZoneServerData;
import com.access.platform.library.model.notify.CoreDataNotify;
import com.access.platform.library.model.notify.CoreGameNotify;
import com.access.platform.library.model.notify.CorePayNotify;
import com.access.platform.library.model.notify.CoreSystemNotify;
import com.access.platform.library.model.notify.CoreUINotify;
import com.access.platform.library.model.notify.CoreUserNotify;
import com.access.platform.library.model.notify.jni.NotifyData;
import com.alibaba.fastjson.JSON;
import com.hoolai.access.open.crash.CrashSightUtils;
import com.hoolai.access.open.fastaccess.channel.request.AccessActivityDataInfo;
import com.hoolai.access.open.fastaccess.channel.request.AccessActivityType;
import com.hoolai.access.open.fastaccess.channel.request.EventType;
import com.hoolai.access.open.fastaccess.channel.request.GoodsInfo;
import com.hoolai.access.open.fastaccess.channel.request.PayParams;
import com.hoolai.access.open.fastaccess.channel.request.PlayerInfo;
import com.hoolai.access.open.fastaccess.channel.request.ShareParams;
import com.hoolai.access.open.fastaccess.channel.request.ShareType;
import com.hoolai.access.open.fastaccess.channel.request.ZoneServerInfo;
import com.hoolai.access.open.fastaccess.channel.result.InitResult;
import com.hoolai.access.open.fastaccess.channel.result.LoginResult;
import com.hoolai.access.open.fastaccess.channel.test.TestLoginActivity;
import com.hoolai.access.open.fastaccess.hotfix.PatchManipulateLocalImp;
import com.hoolai.access.open.fastaccess.hotfix.ReportTask;
import com.hoolai.access.open.fastaccess.hotfix.RobustCallBackLocal;
import com.hoolai.access.open.fastaccess.interf.HLShareListener;
import com.hoolai.access.open.fastaccess.interf.OaidHandler;
import com.hoolai.access.open.fastaccess.listen.GlobalRegister;
import com.hoolai.access.open.fastaccess.listen.NotifyListener;
import com.hoolai.access.open.fastaccess.listen.PrivacyDialogNotify;
import com.hoolai.access.open.fastaccess.share.HLShareContentType;
import com.hoolai.access.open.fastaccess.share.HLShareParams;
import com.hoolai.access.open.fastaccess.share.HLShareType;
import com.hoolai.access.open.fastaccess.splash.HLSplashActivity;
import com.hoolai.access.open.fastaccess.utils.AppUtils;
import com.hoolai.access.open.fastaccess.utils.Logger;
import com.hoolai.access.open.fastaccess.utils.NetUtils;
import com.hoolai.access.open.fastaccess.utils.PermissionUtils;
import com.hoolai.access.open.fastaccess.utils.ResUtils;
import com.hoolai.access.open.fastaccess.utils.SPUtils;
import com.hoolai.access.open.fastaccess.utils.SysUtil;
import com.hoolai.access.open.fastaccess.utils.ThreadPoolManager;
import com.hoolai.access.open.fastaccess.utils.ToastUtils;
import com.hoolai.access.open.fastaccess.utils.VersionUtils;
import com.hoolai.access.open.fastaccess.utils.ViewUtils;
import com.hoolai.access.open.fastaccess.view.CommonDialog;
import com.hoolai.access.open.fastaccess.view.GameToast;
import com.hoolai.access.open.fastaccess.view.HLAgreementDialog;
import com.hoolai.access.open.fastaccess.view.LoadingManager;
import com.hoolai.access.open.fastaccess.view.ReportDialog;
import com.hoolai.access.open.fastaccess.webview.HLBrowserActivity;
import com.hoolai.access.open.fastaccess.zoneserver.HLServerInfo;
import com.hoolai.robust.PatchExecutor;

import java.io.File;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @author: zhengyingbing
 * @desc: 渠道实现类（默认）
 * @date: 2021/10/20 17:20
 */
public class ChannelInterfaceProxyDefault implements ChannelInterface {
    private volatile String message = "";//来自JNI层的消息通知
    private Activity mTopActivity;//最顶层的Activity
    private boolean isShowedSplash;
    private float amount;
    private static final Pattern pattern = Pattern.compile("《(.*?)》");
    private static final int TIRAMISU = 33;
    /**
     * 缓存网络探测过的url
     */
    List<String> urlList = new ArrayList<>();
    /**
     * cls网络探测功能需要解析的指定字段
     */
    private static final String[] urlKeys = {"gameResourceUrl", "gameLoginServerUrl", "gameServerUrl"};

    private boolean copyAccessConfig, copyAccessIni;

    public ChannelInterfaceProxyDefault(AbstractChannelInterfaceImpl abstractChannelInterface) {
    }

    @Override
    public void copyCfg(boolean cpyCfg, boolean cpyIni) {
        this.copyAccessConfig = cpyCfg;
        this.copyAccessIni = cpyIni;
    }

    @Override
    public void onCreate(Activity activity) {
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
        AppUtils.init(activity.getApplicationContext());
        ResUtils.init(activity.getApplicationContext());
        mTopActivity = activity;
        if (!isShowedSplash) {
            isShowedSplash = true;
            Intent intent = new Intent(activity, HLSplashActivity.class);
            intent.putExtra(HLSplashActivity.IS_GAME_APK, true);
            intent.putExtra(HLSplashActivity.BACKGROUND_COLOR, android.R.color.white);
            activity.startActivity(intent);
        }
        initJNI(activity);
    }

    @Override
    public void onStart(Activity activity) {
        Logger.i("default.onStart");
    }

    @Override
    public void onResume(Activity activity) {
        Logger.i("default.onResume");
    }

    @Override
    public void onRestart(Activity activity) {
        Logger.i("default.onRestart");
    }

    @Override
    public void onPause(Activity activity) {
        Logger.i("default.onPause");
    }

    @Override
    public void onStop(Activity activity) {
        Logger.i("default.onStop");
    }

    @Override
    public void onDestroy(Activity activity) {
        Logger.i("default.onDestroy");
    }

    @Override
    public void onActivityResult(Activity activity, int requestCode, int resultCode, Intent data) {
        Logger.i("default.onActivityResult");
        initJNI(activity);
    }

    private void initJNI(Activity activity) {
        File filesDir = activity.getApplicationContext().getFilesDir();
        File externalFilesDir = activity.getApplicationContext().getExternalFilesDir("");
        if (externalFilesDir == null) {
            externalFilesDir = filesDir;
        }
        String sandboxPath = filesDir.getAbsolutePath();
        String resPath = externalFilesDir.getAbsolutePath();

        try {
            Intent intent = activity.getIntent();
            Uri uri = intent.getData();
            if (uri != null) {
                String secret = uri.getQueryParameter("secret");
                String host = uri.getQueryParameter("host");
                String port = uri.getQueryParameter("port");
                String type = uri.getQueryParameter("type");
                if (!TextUtils.isEmpty(secret) && !TextUtils.isEmpty(host) && !TextUtils.isEmpty(port)) {
                    Logger.e("secret：" + secret + "\nhost：" + host + "\nport：" + port + "\ntype：" + type);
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
            FastSdk.hlSystemListener.onInitFailed("初始化失败!配置文件不存在!");
        } else {
            AccessConfigMgr.cfgInstance().SetContext(activity.getApplicationContext());
            register(activity);
            reportActiveApp();
            Logger.i("init setConfig --- " + Thread.currentThread().getName());
            AccessConfigMgr.cfgInstance().SetCfg(sandboxPath, resPath, true);
        }
    }

    private void reportActiveApp() {
        PlayerInfo playerInfo = new PlayerInfo();
        playerInfo.setExtendAction("active_app");
        playerInfo.setPhylum("0.1");
        FastSdk.report(EventType.CustomerAction, playerInfo);
    }

    @Override
    public void onNewIntent(Intent intent) {
        Logger.i("default.onNewIntent");
    }

    @Override
    public void onSaveInstanceState(Bundle outState) {
        Logger.i("default.onSaveInstanceState");
    }

    @Override
    public void onRestoreInstanceState(Bundle bundle) {
        Logger.i("default.onRestoreInstanceState");
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        Logger.i("default.onWindowFocusChanged");
    }

    @Override
    public void onBackPressed() {
        Logger.i("default.onBackPressed");
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        Logger.i("default.onRequestPermissionsResult");
        for (String permission : permissions) {
            boolean showDialog = SPUtils.getInstance().getStatus(permission + PermissionUtils.SHOW_REFUSED_TIP);
            Logger.i(permission + "是否显示拒绝提示框:" + showDialog);
            if (requestCode == permission.hashCode() && grantResults[0] != PackageManager.PERMISSION_GRANTED
                    && showDialog) {
                PermissionUtils.showDialog(mTopActivity, permission);
            }
            PermissionUtils.removePermission(permission);
        }
    }

    @Override
    public boolean dispatchKeyEvent(KeyEvent event) {
        Logger.i("default.dispatchKeyEvent");
        return false;
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent ev) {
        Logger.i("default.dispatchTouchEvent");
        return false;
    }

    @Override
    public void login() {
        Logger.i("default.login");
        TestLoginActivity.start(mTopActivity);
    }

    @Override
    public void logout() {
        Logger.i("default.logout");
        AccessUserMgr.userInstance().Logout();
    }

    @Override
    public void exit() {
        Logger.i("default.exit");
        CommonDialog dialog = new CommonDialog(mTopActivity);
        dialog.setTitle("提示").setContent("请选择退出方式~")
                .setCancelBtnStr("自定义退出").setConfirmBtnStr("直接退出")
                .setCancelClickListener(new CommonDialog.OnCancelClickListener() {
                    @Override
                    public void cancel() {
                        FastSdk.hlSystemListener.onCustomExit();
                    }
                }).setConfirmClickListener(new CommonDialog.OnConfirmClickListener() {
                    @Override
                    public void confirm() {
                        FastSdk.hlSystemListener.onExitSuccess("退出成功");
                    }
                }).show();
    }

    @Override
    public void pay(PayParams payParams) {
        Logger.i("default.pay:" + payParams.toString());
        amount = Float.valueOf(payParams.getAmount()) / 100;
        PayInfo mPayInfo = new PayInfo();
        mPayInfo.setGoodsName(payParams.getItemName());
        mPayInfo.setGoodsId(payParams.getItemId());
        mPayInfo.setPrice(payParams.getAmount());
        String currency = payParams.getCurrency();
        mPayInfo.setCurrency(TextUtils.isEmpty(currency) ? "CNY" : currency);
        mPayInfo.setGameInfo(payParams.getCallbackInfo());
        mPayInfo.setNotifyUrl(payParams.getNotifyUrl());
        ThreadPoolManager.CACHED_EXECUTOR.execute(new Runnable() {
            @Override
            public void run() {
                Logger.i("check pay ---" + Thread.currentThread().getName());
                AccessPayMgr.payInstance().CheckPay(mPayInfo);
            }
        });
    }

    @Override
    public void report(EventType eventType, PlayerInfo playerInfo) {
        Logger.d("default.report.PlayerInfo:" + playerInfo.toString());
        Map<DataFlag, String> data = new HashMap<>();
        data.put(DataFlag.ZONE_NAME, playerInfo.getZoneName());
        data.put(DataFlag.ZONE_ID, playerInfo.getZoneId());
        data.put(DataFlag.SERVER_NAME, playerInfo.getServerName());
        data.put(DataFlag.SERVER_ID, playerInfo.getServerId());
        data.put(DataFlag.ROLE_NAME, playerInfo.getRoleName());
        data.put(DataFlag.ROLE_ID, playerInfo.getRoleId());
        data.put(DataFlag.ROLE_LEVEL, playerInfo.getRoleLevel());
        data.put(DataFlag.PARTYNAME, playerInfo.getPartyName());
        data.put(DataFlag.VIP, playerInfo.getVip());
        data.put(DataFlag.BALANCE, playerInfo.getBalance());
        data.put(DataFlag.CLASSFIELD, playerInfo.getClassField());
        data.put(DataFlag.EXTRA, playerInfo.getExtra());
        data.put(DataFlag.PHYLUM, playerInfo.getPhylum());
        data.put(DataFlag.EXTEND_ACTION, playerInfo.getExtendAction());
        DataType dataType = DataType.dataFlag(eventType.getType());
        Logger.i("开始报送：类型：" + eventType.getDesc() + "， 内容：" + data);
        AccessDataMgr.dataInstance().SendData(dataType, data);
        if (null != mTopActivity) {
            mTopActivity.runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    Activity activity = AbsActivityManager.getInstance().getCurrentActivity();
                    ReportDialog dialog = new ReportDialog(activity);
                    dialog.setTitle(eventType.getDesc()).setContent(playerInfo.format())
                            .setConfirmClickListener(new ReportDialog.OnConfirmClickListener() {
                                @Override
                                public void confirm() {

                                }
                            }).show();
                }
            });
        } else {
            ToastUtils.toast("mTopActivity是空的");
        }

        /*String extra = playerInfo.getExtra();
        if (!TextUtils.isEmpty(extra)) {
            clsTest(extra);
        }*/
    }

    /*private void clsTest(String extra) {
        try {
            if (extra.contains("gameResourceUrl") || extra.contains("gameLoginServerUrl") || extra.contains("gameServerUrl")) {
                Logger.i("start clsTest extra:" + extra);
                Map<String, String> map = new HashMap<>();
                String[] pairs = extra.split(",");
                for (String pair : pairs) {
                    String[] kv = pair.split(":");
                    map.put(kv[0].trim(), kv[1].trim());
                }
                for (String urlKey : urlKeys) {
                    String urlValue = map.get(urlKey);
                    if (!TextUtils.isEmpty(urlValue) && !urlList.contains(urlValue)) {
                        ClsUtils.ping(urlValue);
                        urlList.add(urlValue);
                    }
                }
            }
        } catch (Exception exception) {
            Logger.e("clsTest error:" + exception.getMessage());
        }
    }*/

    @Override
    public void gameDataReport(String action, Map<String, Object> gameInfo) {

    }

    @Override
    public void onConfigurationChanged(Activity activity, Configuration newConfig, Resources res) {
        Logger.i("default.onConfigurationChanged");
        if (newConfig.fontScale != 1) {
            getResources(res);
        }
    }

    @Override
    public void getChannelInterface() {

    }

    @Override
    public boolean checkPermission(Activity activity, String permission, boolean showRefusedTip) {
        if (activity == null) {
            Logger.i("default.checkPermission: Activity can not be null!");
            return false;
        }
        return PermissionUtils.checkPermission(activity, permission, showRefusedTip);
    }

    @Override
    public void checkPermissions(Activity activity, String[] permissions, boolean showRefusedTip) {
        if (activity == null) {
            Logger.i("checkPermission: Activity can not be null!");
        }
        PermissionUtils.checkPermissions(activity, permissions, showRefusedTip);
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
    public void queryGoodsInfo() {
        List<GoodsInfo> list = new ArrayList<>();
        for (int i = 1; i < 6; i++) {
            GoodsInfo info = new GoodsInfo();
            info.setItemName("商品" + i);
            info.setItemId("item_" + i);
            info.setItemPrice(i + "00");
            info.setItemCount("1");
            list.add(info);
        }
        FastSdk.hlPaymentListener.onQuerySuccess(list);
    }

    @Override
    public void setRpc(String pwd, String host) {
        Logger.i("设置代理setRpc：" + host);
        AccessDynamicMgr.dynamicInstance().ProxyRequest(pwd, host);
    }

    @Override
    public void setProxy(int type, String pwd, String host, String port) {
        Logger.i("设置代理setProxy：" + host);
        if (type == 0) {
            AccessDynamicMgr.dynamicInstance().ConfigProxy(pwd, host, port);
        } else if (type == 1) {
            AccessConfigMgr.cfgInstance().StartSocket(host, Integer.parseInt(port), pwd);
        }
    }

    @Override
    public void setOutputLevel() {
        Logger.i("default.设置jni日志级别");
        AccessDynamicMgr.dynamicInstance().SetOutputLevel(3);
    }

    protected static void showAgreementDialog(final Context context, Map<String, String> map) {
        String message = map.get("message");
        Logger.i("default.message:" + message);
        //部分应用名带书名号，故只处理第一个逗号之后的内容
        String str0 = message.replace(message.substring(0, message.indexOf("，") + 1), "");
        SpannableStringBuilder ssb = new SpannableStringBuilder();
        ssb.append(message);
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

        HLAgreementDialog dialog = new HLAgreementDialog(context);
        dialog.setTitle(AccessFetchMgr.fetchInstance().LocalizationDes("tip"))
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
                        ((Activity) context).moveTaskToBack(true);
                        ((Activity) context).finish();
                        //建议游戏按照下面代码逻辑，退出程序兼容性最好，否则可能会造成oppop、vivo等渠道退出不彻底，导致再次点击启动应用黑屏。
                        Intent intent = new Intent(Intent.ACTION_MAIN);
                        intent.addCategory(Intent.CATEGORY_HOME);
                        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                        ((Activity) context).startActivity(intent);
                        android.os.Process.killProcess(android.os.Process.myPid());
                        //AccessDynamicMgr.dynamicInstance().CancelDialog();
                    }
                }).show();
    }

    @Override
    public void share(Activity activity, ShareType shareType, ShareParams shareParams, HLShareListener shareListener) {
        if (null != activity && null != shareType && null != shareParams && null != shareParams.getShareUrl()) {
            ToastUtils.toast("分享功能已正确接入，接入渠道包方可测试完整功能");
        } else {
            ToastUtils.toast("请检查参数是否为空");
        }
    }

    @Override
    public void share(ShareType shareType, ShareType.ChildType childType, ShareParams shareParams, HLShareListener shareListener) {
        if (null != shareType && null != childType && null != shareParams && null != shareParams.getShareUrl()) {
            ToastUtils.toast("分享功能已正确接入，接入渠道包方可测试完整功能");
        } else {
            ToastUtils.toast("请检查参数是否为空");
        }
    }

    @Override
    public void share(HLShareType shareType, HLShareContentType contentType, HLShareParams shareParams, HLShareListener shareListener) {
        if (null != shareType && null != contentType && null != shareParams && null != shareParams.getShareUrl()) {
            ToastUtils.toast("分享功能已正确接入，接入渠道包方可测试完整功能");
        } else {
            ToastUtils.toast("请检查参数是否为空");
        }
    }

    @Override
    public void openAccountCenter(Activity activity) {

    }

    @Override
    public void openService(Activity activity) {

    }

    protected void register(final Activity activity) {

        try {
            ApplicationInfo applicationInfo = activity.getPackageManager().getApplicationInfo(activity.getPackageName(), 0);
            String applicationName = (String) activity.getPackageManager().getApplicationLabel(applicationInfo);
            AccessDynamicMgr.dynamicInstance().UpdateAppInfo(AppInfoType.AppName, applicationName);
            Logger.i("上传应用名称");
            AccessDynamicMgr.dynamicInstance().UpdateAppInfo(AppInfoType.AppBundleId, applicationInfo.packageName);
            Logger.i("上传应用包名");
        } catch (Exception e) {
            e.printStackTrace();
        }
        AccessDataMgr.dataInstance().Register(AdType.Access, new CoreDataNotify() {
            @Override
            public void ReportData(NotifyData notifyData) {
                Logger.i("收到报送回调: " + notifyData.getExtendAction());
                if ("open_app".equals(notifyData.getExtendAction())) {
                    String udid = String.valueOf(notifyData.getGameData().get("udid"));
                    if (TextUtils.isEmpty(udid) || "null".equalsIgnoreCase(udid)) {
                        Logger.i("注意：udid是null或'null'");
                    } else {
                        Logger.i("udid：" + udid);
                        CrashSightUtils.setUserId(udid);
                    }
                }
            }

            @Override
            public void ReportDataAdv(NotifyDataAdv notifyData) {
                Logger.i("NotifyDataAdv收到报送回调: " + JSON.toJSONString(notifyData.getGameDataAdv()));
            }
        });

        //动态下发提示和弹窗
        AccessConfigMgr.cfgInstance().Register(new CoreUINotify() {
            @Override
            public void CloseCurrentView() {

            }

            @Override
            public void ShowSDKView(SdkViewFlag sdkViewFlag) {
                TestLoginActivity.start(activity);
            }

            @Override
            public void PopAloneToast(String message) {
                Logger.i("register callback CoreUINotify PopAloneToast:" + message);
                if (TextUtils.isEmpty(message)) {
                    return;
                }
                activity.runOnUiThread(() -> {
                    ToastUtils.toast(message);
                });
            }

            @Override
            public void PopViewToast(String message) {
                Logger.i("register callback CoreUINotify PopViewToast:" + message);
                if (TextUtils.isEmpty(message)) {
                    return;
                }
                Logger.i("popViewToast:" + message);
                activity.runOnUiThread(() -> ToastUtils.toast(message));
            }

            @Override
            public void PopDialog(Dialog dialog) {
                DialogType type = dialog.getType();
                message = dialog.getMap().get("message");
                DialogService service = dialog.getService();
                Logger.i("register callback dialog:" + message + ",type:" + type + ",service:" + service);

                //统一关闭遮罩
                NotifyListener register = GlobalRegister.getInstance().getRegister(GlobalRegister.RegisterType.PrivacyDialogNotify);
                GlobalRegister.getInstance().status = true;
                if (register != null) {
                    PrivacyDialogNotify privacyDialogNotify = (PrivacyDialogNotify) register;
                    privacyDialogNotify.close("close activity");
                }

                if (service == DialogService.POLICY_AUTH) {
                    activity.runOnUiThread(() -> {
                        try {
                            showAgreementDialog(activity, dialog.getMap());
                        } catch (Exception e) {
                            CrashSightUtils.report(mTopActivity.getApplicationContext(), e);
                            Logger.i("关闭隐私弹框时异常：" + e.getMessage());
                        }
                    });
                } else if (service == DialogService.COMMON_TIP || service == DialogService.UPDATE_APP) {
                    mTopActivity.runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            String title = AccessFetchMgr.fetchInstance().LocalizationDes("tip");
                            if (TextUtils.isEmpty(title)) {
                                title = "提示";
                            }
                            CommonDialog commonDialog = new CommonDialog(mTopActivity);
                            commonDialog.setTitle(title).setContent(message).setConfirmClickListener(new CommonDialog.OnConfirmClickListener() {
                                @Override
                                public void confirm() {
                                    AccessDynamicMgr.dynamicInstance().FinishDialog();
                                }

                                @Override
                                public boolean reserveView() {
                                    return dialog.isReserveView();
                                }
                            });

                            if (type == DialogType.NON_MODAL) {
                                commonDialog.setCancelClickListener(new CommonDialog.OnCancelClickListener() {
                                    @Override
                                    public void cancel() {
                                        AccessDynamicMgr.dynamicInstance().CancelDialog();
                                    }
                                });
                            }
                            commonDialog.show();
                        }
                    });

                } else if (service == DialogService.REAL_AUTH_NAME) {
                    //打开实名界面
//                    mImpl.onRealName(activity);
                } else if (service == DialogService.CHILD_ACCOUNT) {
                    Logger.i("JNI通知开启小号HLSubAccountActivity界面");
                    //通知登录模块关闭登录界面
                    //closeLoginView();
                    //跳转小号选择界面
                    List<ChildAccount> childAccounts = AccessFetchMgr.fetchInstance().AccountChildren();
                    Logger.i("获取小号列表，数量：" + childAccounts.size());
//                    if (childAccounts.size() > 0){
                    //跳转到HLSubAccountActivity
//                    }
                } else {
                    if (TextUtils.isEmpty(message)) {
                        message = "这里展示了一个message回调为空的dialog通知";
                    }
                    String finalMessage = message;
                    activity.runOnUiThread(() -> {
                        //这里的弹窗模块和account/pay模块有联动,需要定义接口联动调用
                        new AlertDialog.Builder(activity)
                                .setMessage(finalMessage)
                                .setPositiveButton("OK", (dialog1, which) -> {
                                    ToastUtils.toast("ok");
                                    AccessDynamicMgr.dynamicInstance().FinishDialog();
                                }).show();
                    });
                }
            }

            @Override
            public void ShowLoading(String message) {
                Logger.i("show loading：" + message);
                Activity activity = AbsActivityManager.getInstance().getCurrentActivity();
                Logger.i("当前栈顶Activity:" + mTopActivity.getClass());
                activity.runOnUiThread(() -> {
                    LoadingManager.show(activity, message);
                });
            }

            @Override
            public void HideLoading() {
                Logger.i("hide loading...");
                mTopActivity.runOnUiThread(() -> {
                    LoadingManager.hide();
                });

            }

            @Override
            public void PopGameToast(String message) {
                activity.runOnUiThread(() -> GameToast.show(activity, message, Color.parseColor("#af334c4c")));
            }
        });

        //初始化回调
        AccessConfigMgr.cfgInstance().Register(new CoreSystemNotify() {
            @Override
            public void DoLoadingUI() {
                //这里有回调标识可以获取配色方案
            }

            @Override
            public void LoadSystemSuccess() {
                Logger.i("LoadSystemSuccess");
                //与隐私弹框时机相同，但只回调其中一个
                updateDeviceInfo(activity);
                AccessDynamicMgr.dynamicInstance().UpdateDeviceInfo(DynamicType.Oaid, "0");
            }

            @Override
            public void UpdateResourceSuccess() {
                activity.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        initCrashSight(activity.getApplicationContext());
//                        ClsUtils.init(activity.getApplicationContext());
                    }
                });
            }

            @Override
            public void InitSuccess(InitInfo initInfo) {
                Logger.i("JNI初始化成功，初始化结果：" + initInfo.toString());
//                AnnouncementThemeManager.getInstance().initializeThemes(activity);
                NotifyListener register = GlobalRegister.getInstance().getRegister(GlobalRegister.RegisterType.PrivacyDialogNotify);
                GlobalRegister.getInstance().status = true;
                if (register != null) {
                    PrivacyDialogNotify privacyDialogNotify = (PrivacyDialogNotify) register;
                    privacyDialogNotify.close("close activity");
                }
                GlobalConfig.uiType = initInfo.getUiType();
                activity.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        InitResult initResult = new InitResult();
                        initResult.setChannelId(initInfo.getChannelId());
                        initResult.setGameId(initInfo.getGameId());
                        initResult.setChannel(initInfo.getChannel());
                        FastSdk.hlSystemListener.onInitSuccess(initResult);
                    }
                });

                ReportTask.getInstance().notifyStartReport();
            }

            @Override
            public void InitFailed() {
                Logger.i("JNI初始化失败");
                NotifyListener register = GlobalRegister.getInstance().getRegister(GlobalRegister.RegisterType.PrivacyDialogNotify);
                GlobalRegister.getInstance().status = true;
                if (register != null) {
                    PrivacyDialogNotify privacyDialogNotify = (PrivacyDialogNotify) register;
                    privacyDialogNotify.close("close activity");
                }
                activity.runOnUiThread(() -> FastSdk.hlSystemListener.onInitFailed("初始化失败!"));

            }

            @Override
            public void LoadHotFix(String hotfixPath) {
                Logger.i("loadHotFix：" + hotfixPath);
            }

            @Override
            public void LoadPatch(List<PatchInfo> patchInfos) {
                if (patchInfos != null && patchInfos.size() > 0) {
                    Logger.i("patchInfo:" + JSON.toJSONString(patchInfos));
                    new PatchExecutor(activity, new PatchManipulateLocalImp(patchInfos), new RobustCallBackLocal()).start();
                }
            }

            @Override
            public void OpenConfig(String s, WebMode webMode) {
                try {
                    if (TextUtils.isEmpty(s)) {
                        Logger.i("check browser s is null!");
                        return;
                    }

                    if (webMode == WebMode.BROWSER) {
                        activity.runOnUiThread(new Runnable() {
                            @SuppressLint("QueryPermissionsNeeded")
                            @Override
                            public void run() {
                                Logger.i("start browser:" + s);
                                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(s));
                                if (intent.resolveActivity(activity.getPackageManager()) != null) {
                                    activity.startActivity(intent);
                                } else {
                                    Logger.i("start browser error!");
                                }
                            }
                        });
                    } else if (webMode == WebMode.IN_APP) {
                        HLBrowserActivity.start(activity, s);
                    } else if (webMode == WebMode.APP_OPEN) {
                        Intent intent = new Intent(activity, HLBrowserActivity.class);
                        Bundle extras = new Bundle();
                        extras.putString("webUrl", s);
                        extras.putString("gameNotify", "true");
                        intent.putExtras(extras);
                        HLBrowserActivity.start(activity, intent);
                        Logger.i("start APP_OPEN!");
                    }
                } catch (Exception e) {
                    Logger.e("start browser error! e:" + e.getMessage());
                }
            }
        });

        //登录回调
        AccessConfigMgr.cfgInstance().Register(new CoreUserNotify() {
            @Override
            public void ChannelAuth(AccountType accountType) {
                Logger.i("register ChannelAuth:" + accountType.toString());
            }

            @Override
            public void LoginSuccess(UserInfo userInfo) {
                Logger.i("register 登录成功:" + userInfo.toString());
                //这里应该是去判断一下当前小号界面和登录界面是否已经关闭,如果未关闭需要执行关闭操作

                try {
                    Logger.i("关闭登录和小号界面!");
                    TestLoginActivity.saveAccountInfo();
                    AbsActivityManager.getInstance().finishActivity(Class.forName("com.hoolai.access.open.fastaccess.channel.test.TestLoginActivity"));
                } catch (ClassNotFoundException e) {
                    e.printStackTrace();
                }
                LoginResult loginResult = new LoginResult();
                long uid = userInfo.getUid();
                loginResult.setUid(uid);
                loginResult.setChannelUid(userInfo.getChannelUid());
                loginResult.setAccessToken(userInfo.getAccessToken());
                loginResult.setChannel(userInfo.getChannel());
                loginResult.setNickName(uid + "");
                loginResult.setServerArea(userInfo.getServerArea());
                loginResult.setOpenOptInfo(userInfo.getOpenOptInfo());
                CrashSightUtils.setUserId(loginResult.getUid() + "");
                activity.runOnUiThread(() -> FastSdk.hlAccountListener.onLoginSuccess(loginResult));
            }

            @Override
            public void RefreshUser(UserInfo userInfo) {
                Logger.i("RefreshUser:" + userInfo.toString());
            }

            @Override
            public void LoginFailed() {
                Logger.i("登录失败");
                activity.runOnUiThread(() -> {
                    LoadingManager.hide();
                    FastSdk.hlAccountListener.onLoginFailed("登录失败");
                });
            }

            @Override
            public void Logout() {
                Logger.i("登出logout");
                activity.runOnUiThread(() -> {
                    FastSdk.hlAccountListener.onLogout("");
                    FastSdk.hlAccountListener.onLogout();
                });
            }

            @Override
            public void Binding(AccountType accountType, boolean result) {
                Logger.i("Binding:" + accountType.toString());
            }
        });

        //支付回调
        AccessConfigMgr.cfgInstance().Register(new CorePayNotify() {
            @Override
            public void CheckOk(List<PayType> payTypeList, PayInfo payInfo) {
                Logger.i("checkOk:" + JSON.toJSONString(payTypeList));
                //拉起微信/支付宝支付界面
            }

            @Override
            public void AttachmentSuccess(PayType payType, OrderInfo orderInfo) {
                Logger.i("AttachmentSuccess:" + orderInfo.toString());
                String sandbox = orderInfo.getOptInfo().get("sandbox");
                String title = TextUtils.equals("true", sandbox) ? "沙箱环境" : "正式环境";
                StringBuffer sb = new StringBuffer();
                sb.append("\n").append("角色ID：").append(orderInfo.getOptInfo().get("roleId"));
                sb.append(", ").append("角色名称：").append(orderInfo.getOptInfo().get("roleName"));
                sb.append("\n").append("角色等级：").append(orderInfo.getOptInfo().get("roleLevel"));
                sb.append(", ").append("区服ID：").append(orderInfo.getOptInfo().get("zoneId"));
                sb.append("\n").append("大区ID：").append(orderInfo.getOptInfo().get("serverId"));
                sb.append(", ").append("充值金额：").append(amount);
                final String str1 = sb.toString();
                activity.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        CommonDialog dialog = new CommonDialog(activity);
                        dialog.setTitle(title).setContent(str1).setConfirmClickListener(() -> {
                            AccessPayMgr.payInstance().FinishChannelOrder();
                        }).setCancelClickListener(() -> FastSdk.hlPaymentListener.onPayFailed("pay cancel")).show();
                    }
                });

            }

            @Override
            public void PaySuccess() {
                activity.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        FastSdk.hlPaymentListener.onPaySuccess("");
                    }
                });
            }

            @Override
            public void PayFailed() {
                activity.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        FastSdk.hlPaymentListener.onPayFailed("");
                    }
                });
            }

            @Override
            public void GoodsList(List<GoodsItem> items) {
                List<GoodsInfo> products = new ArrayList<>();
                GoodsInfo productInfo;
                for (GoodsItem item : items) {
                    productInfo = new GoodsInfo();
                    productInfo.setItemPrice(item.getItemPrice());
                    productInfo.setItemId(item.getItemId());
                    productInfo.setItemName(item.getItemName());
                    productInfo.setShowTag(item.getShowTag());
                    productInfo.setItemCount(item.getItemCount());
                    products.add(productInfo);
                }
                FastSdk.hlPaymentListener.onQuerySuccess(products);
            }

        });

        //游戏公告相关注册
        AccessConfigMgr.cfgInstance().Register(new CoreGameNotify() {
            @Override
            public void Announcements(ExecuteType executeType, AnnouncementData announcementData) {
                Logger.i("Announcements action type:" + executeType.name());
                Logger.i("公告数据：\n" + announcementData.getAnnouncementInfo());
                if (mTopActivity == null) {
                    mTopActivity = AbsActivityManager.getInstance().getCurrentActivity();
                }
                if (executeType == ExecuteType.GE_GAME) {
                    mTopActivity.runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            FastSdk.hlGameListener.Announcements(announcementData.getAnnouncementInfo());
                        }
                    });
                } else if (executeType == ExecuteType.GE_SDK) {
                    Logger.i("SDK暂无实现此功能");
//                    AnnouncementData data = new AnnouncementData();
//                    data.setAnnouncementCss(announcementData.getAnnouncementCss());
//                    data.setTemplateId(announcementData.getTemplateId());
//                    List<Announcement> infoList = new ArrayList<>();
//
//                    List<Announcement> list = announcementData.getAnnouncementInfo();
//                    if (list != null) {
//                        Logger.i("获取通知公告数量：" + list.size());
//                        for (Announcement a : announcementData.getAnnouncementInfo()) {
//                            String s = "<meta name='viewport' content='width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no'>" +
//                                    "<style>" +
//                                    "img {max-width:95vw; height:auto;object-fit: contain; border-radius:6px;}" +
//                                    "</style>";
//                            a.setContent(s + a.getContent());
//                            infoList.add(a);
//                        }
//                    }
//                    data.setAnnouncementInfo(infoList);
//                    //SDK 公告弹窗实现
//                    activity.runOnUiThread(() -> {
//                        AnnouncementThemeManager.getInstance().switchTheme("1");
////
//                        boolean isLandscape = activity.getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE;
//                        if (isLandscape) {
//                            AnnouncementDialog dialog = new AnnouncementDialog(activity, announcementData);
//                            dialog.show();
//                        } else {
//                            PortraitAnnouncementDialog dialog = new PortraitAnnouncementDialog(activity, announcementData);
//                            dialog.show();
//                        }
//                    });
                }
            }

            @Override
            public void ZoneServers(ExecuteType executeType, ZoneServerData zoneServerData) {
                Logger.i("ZoneServers action type:" + executeType.name());
                Logger.i("ZoneServers Data：\n" + zoneServerData.toString());
                if (mTopActivity == null) {
                    mTopActivity = AbsActivityManager.getInstance().getCurrentActivity();
                }
                if (executeType == ExecuteType.GE_GAME) {
                    mTopActivity.runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            ZoneServerInfo zoneServerInfo = new ZoneServerInfo();
                            zoneServerInfo.setZoneInfos(zoneServerData.getZoneInfos());
                            zoneServerInfo.setUserZoneServers(zoneServerData.getUserZoneServers());
                            zoneServerInfo.setTagServerList(zoneServerData.getTagServerInfo());
                            FastSdk.hlGameListener.ZoneServer(zoneServerInfo);
                        }
                    });
                } else if (executeType == ExecuteType.GE_SDK) {
//                    mTopActivity.runOnUiThread(() -> {
//                        List<HLZoneInfo> list = new ArrayList<>();
//                        //解析我的服务器
//                        List<UserZoneServer> list0 = zoneServerData.getUserZoneServers();
//                        if (list0 != null && list0.size() > 0) {
//                            List<HLServerInfo> userServerList = new ArrayList<>();
//                            for (UserZoneServer zoneServer : list0) {
//                                HLServerInfo serverInfo = new HLServerInfo(zoneServer.getServerId(), zoneServer.getServerName());
//                                serverInfo.setLevel(zoneServer.getLevel());
//                                serverInfo.setRoleId(zoneServer.getRoleId());
//                                serverInfo.setRoleName(zoneServer.getRoleName());
//                                serverInfo.setZoneId(zoneServer.getZoneId());
//                                serverInfo.setZoneName(zoneServer.getZoneName());
//                                userServerList.add(serverInfo);
//                            }
//                            HLZoneInfo userZoneInfo = new HLZoneInfo("-1", "我的服务器", userServerList);
//                            list.add(userZoneInfo);
//                        }
//                        //解析推荐服务器
//                        List<ServerInfo> list1 = zoneServerData.getTagServerInfo();
//                        HLZoneInfo userZoneInfo = getHLZoneInfo("-2", "推荐服务器", list1);
//                        if (userZoneInfo != null) {
//                            list.add(userZoneInfo);
//                        }
//                        //解析服务器列表
//                        List<ZoneInfo> zoneInfos = zoneServerData.getZoneInfos();
//                        if (zoneInfos != null && zoneInfos.size() > 0) {
//                            for (ZoneInfo zoneInfo : zoneInfos) {
//                                HLZoneInfo info = getHLZoneInfo(zoneInfo.getZoneId(), zoneInfo.getZoneName(), zoneInfo.getServerInfos());
//                                if (info != null) {
//                                    list.add(info);
//                                }
//                            }
//                        }
//                        ServerListDialog dialog = new ServerListDialog(activity, list);
//                        dialog.show();
//                    });
                }

            }


            @Override
            public void Policy(SDKPolicyInfo sdkPolicyInfo) {
                if (mTopActivity == null) {
                    mTopActivity = AbsActivityManager.getInstance().getCurrentActivity();
                }
                mTopActivity.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        FastSdk.hlGameListener.Policy(sdkPolicyInfo);
                    }
                });
            }

            @Override
            public void StartGame(SelectZoneServer zs, List<UserZoneServer> list) {
                mTopActivity.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        FastSdk.hlGameListener.StartGame(zs, list);
                    }
                });

            }
        });
    }

    public synchronized void setOaid(Activity activity) {
        Logger.i("default.开始获取oaid");
        long startTime = System.currentTimeMillis();
        try {
            Class<?> cls = Class.forName("com.hoolai.access.oaid.OaidUtils");
            Class<?> callback = Class.forName("com.hoolai.access.oaid.OaidInterface");
            OaidHandler mHandler = new OaidHandler(str -> {
                Logger.i("default callback oaid:" + str);
                if (TextUtils.isEmpty(str)) {
                    SPUtils.getInstance().setStringValue("OAID", str);
                    if (System.currentTimeMillis() - startTime <= 2000) {
                        if (!TextUtils.isEmpty(str)) {
                            AccessDynamicMgr.dynamicInstance().UpdateDeviceInfo(DynamicType.Oaid, str);
                        }
                    }
                }
            });
            Object mObj = Proxy.newProxyInstance(getClass().getClassLoader(), new Class[]{callback}, mHandler);
            Method mMethod = cls.getDeclaredMethod("getOaid", new Class[]{Activity.class, callback});
            mMethod.invoke(cls.newInstance(), new Object[]{activity, mObj});
        } catch (Exception e) {
            Logger.i("default.未接入oaid, 直接初始化assets配置");
        }
    }

    public void setOaid(int timeout) {
        if (timeout <= 2000) {
            Logger.i("default.检测oaid获取：" + timeout);
            try {
                Thread.sleep(500);
                setOaid(timeout + 500);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }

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


    @Override
    public void accessParticipate(AccessActivityType type, AccessActivityDataInfo info) {
        ThreadPoolManager.CACHED_EXECUTOR.execute(() -> {
            if (ViewUtils.isFastDoubleClick("accessParticipate")) {
                return;
            }
            if (TextUtils.isEmpty(info.getCode())) {
                Logger.i("cd_key code is null, return");
                return;
            }
            ActivityType activityType = ActivityType.activityTypeBy(type.getType());
            Map<ActivityDataType, String> map = new HashMap<>();
            map.put(ActivityDataType.CODE, info.getCode());
            Logger.i("accessActivityType：" + type.getDesc() + "， accessActivityDataInfo：" + map);
            AccessPayMgr.payInstance().Participate(activityType, map);
        });
    }

    @Override
    public void GameCapability(GameCapabilityType capabilityType) {
        AccessOptionMgr.optionInstance().GameCapability(capabilityType);
    }

    @Override
    public void SDKPolicyCapability(SDKPolicyType policyType) {
        AccessOptionMgr.optionInstance().SDKCapability(SDKCapabilityType.SC_POLICY, policyType);
    }

    @Override
    public void StartGame(HLServerInfo serverInfo) {
        AccessOptionMgr.optionInstance().StartGame(serverInfo.getZoneId(), serverInfo.getServerId());
    }

    @Override
    public void showAd(String placementId) {
        Logger.i("The advertising module has not been integrated in the domestic market.");
    }

    protected void initCrashSight(Context context) {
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

//    private HLZoneInfo getHLZoneInfo(String zoneId, String zoneName, List<ServerInfo> list1) {
//        if (list1 != null && list1.size() > 0) {
//            List<HLServerInfo> userServerList = new ArrayList<>();
//            for (ServerInfo serverInfo : list1) {
//                HLServerInfo info = new HLServerInfo(serverInfo.getServerId(), serverInfo.getServerName());
//                info.setLevel(-1);
//                info.setRoleId("");
//                info.setRoleName("");
//                info.setZoneId(serverInfo.getZoneId());
//                info.setZoneName(serverInfo.getZoneName());
//                userServerList.add(info);
//            }
//            return new HLZoneInfo(zoneId, zoneName, userServerList);
//        }
//        return null;
//    }

}
