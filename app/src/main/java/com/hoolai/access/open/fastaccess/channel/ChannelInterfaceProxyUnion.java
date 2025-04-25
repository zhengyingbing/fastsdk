package com.hoolai.access.open.fastaccess.channel;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.text.TextUtils;
import android.widget.Toast;

import com.access.platform.library.AccessChannelMgr;
import com.access.platform.library.AccessConfigMgr;
import com.access.platform.library.AccessDataMgr;
import com.access.platform.library.AccessDynamicMgr;
import com.access.platform.library.AccessFetchMgr;
import com.access.platform.library.AccessPayMgr;
import com.access.platform.library.AccessUserMgr;
import com.access.platform.library.model.AccountType;
import com.access.platform.library.model.AdType;
import com.access.platform.library.model.AppInfoType;
import com.access.platform.library.model.ChildAccount;
import com.access.platform.library.model.Dialog;
import com.access.platform.library.model.DialogService;
import com.access.platform.library.model.DialogType;
import com.access.platform.library.model.DynamicType;
import com.access.platform.library.model.GoodsItem;
import com.access.platform.library.model.InitInfo;
import com.access.platform.library.model.MethodInvoke;
import com.access.platform.library.model.OrderInfo;
import com.access.platform.library.model.PatchInfo;
import com.access.platform.library.model.PayInfo;
import com.access.platform.library.model.PayType;
import com.access.platform.library.model.SdkViewFlag;
import com.access.platform.library.model.UserInfo;
import com.access.platform.library.model.WebMode;
import com.access.platform.library.model.notify.CoreDataNotify;
import com.access.platform.library.model.notify.CorePayNotify;
import com.access.platform.library.model.notify.CoreSystemNotify;
import com.access.platform.library.model.notify.CoreUINotify;
import com.access.platform.library.model.notify.CoreUserNotify;
import com.access.platform.library.model.notify.jni.NotifyData;
import com.alibaba.fastjson.JSON;
import com.hoolai.access.open.crash.CrashSightUtils;
import com.hoolai.access.open.fastaccess.channel.interf.ChannelAccountListener;
import com.hoolai.access.open.fastaccess.channel.interf.ChannelAgreementListener;
import com.hoolai.access.open.fastaccess.channel.interf.ChannelDeepLinkListener;
import com.hoolai.access.open.fastaccess.channel.interf.ChannelPaymentListener;
import com.hoolai.access.open.fastaccess.channel.interf.ChannelSystemListener;
import com.hoolai.access.open.fastaccess.channel.request.AccessActivityDataInfo;
import com.hoolai.access.open.fastaccess.channel.request.AccessActivityType;
import com.hoolai.access.open.fastaccess.channel.request.EventType;
import com.hoolai.access.open.fastaccess.channel.request.GoodsInfo;
import com.hoolai.access.open.fastaccess.channel.request.PlayerInfo;
import com.hoolai.access.open.fastaccess.channel.request.ShareParams;
import com.hoolai.access.open.fastaccess.channel.request.ShareType;
import com.hoolai.access.open.fastaccess.channel.result.InitResult;
import com.hoolai.access.open.fastaccess.data.FzDataInfo;
import com.hoolai.access.open.fastaccess.hotfix.HotFixConstants;
import com.hoolai.access.open.fastaccess.hotfix.PatchManipulateLocalImp;
import com.hoolai.access.open.fastaccess.hotfix.ReportTask;
import com.hoolai.access.open.fastaccess.hotfix.RobustCallBackLocal;
import com.hoolai.access.open.fastaccess.interf.HLShareListener;
import com.hoolai.access.open.fastaccess.utils.AutoRunnerLogger;
import com.hoolai.access.open.fastaccess.utils.ClsUtils;
import com.hoolai.access.open.fastaccess.utils.Logger;
import com.hoolai.access.open.fastaccess.utils.MetaUtil;
import com.hoolai.access.open.fastaccess.utils.PermissionUtils;
import com.hoolai.access.open.fastaccess.utils.SPUtils;
import com.hoolai.access.open.fastaccess.utils.ThreadPoolManager;
import com.hoolai.access.open.fastaccess.utils.ToastUtils;
import com.hoolai.access.open.fastaccess.utils.VersionUtils;
import com.hoolai.access.open.fastaccess.view.CommonDialog;
import com.hoolai.access.open.fastaccess.view.LoadingManager;
import com.meituan.robust.PatchExecutor;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @author: zhengyingbing
 * @desc: 渠道实现类（网游）
 * @date: 2021/10/20 17:20
 */
public class ChannelInterfaceProxyUnion extends ChannelInterfaceProxy {

    private volatile String message = "";//来自JNI层的消息通知
    public InitInfo mInitInfo;
    public static boolean isRefresh = false;
    private Activity mTopActivity;//最顶层的Activity
    private boolean isCloudEnv;
    //初始化是否收到回调，5s内未收到会进行一次额外报送
    private boolean hasInitChannel;
    private float amount;

    public ChannelInterfaceProxyUnion(AbstractChannelInterfaceImpl abstractChannelInterfaceImpl) {
        super(abstractChannelInterfaceImpl);
    }

    @Override
    public void onCreate(Activity activity) {
        super.onCreate(activity);
        mImpl.hlSystemListener = systemListener;
        mImpl.hlAccountListener = accountListener;
        mImpl.hlPaymentListener = paymentListener;
        mImpl.hlDeepLinkListener = deepLinkListener;
        try {
            ApplicationInfo appInfo = activity.getPackageManager().getApplicationInfo(
                    activity.getPackageName(), PackageManager.GET_META_DATA);
            if (appInfo.metaData != null) {
                isCloudEnv = appInfo.metaData.getBoolean(GlobalConfig.CLOUD_ENV);
            }
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
        }
    }

    protected ChannelSystemListener systemListener = new ChannelSystemListener() {
        @Override
        public void onInitSuccess() {
            hasInitChannel = true;
            InitResult initResult = new InitResult();
            initResult.setChannelId(mInitInfo.getChannelId());
            initResult.setGameId(mInitInfo.getGameId());
            initResult.setChannel(mInitInfo.getChannel());
            mImpl.initSuccess(initResult);
            PlayerInfo playerInfo = new PlayerInfo();
            playerInfo.setClassField("ok");
            playerInfo.setExtendAction("channel_init_success");
            playerInfo.setPhylum("1.4");
            report(EventType.CustomerAction, playerInfo);
            Logger.i("callback init success status");
            FastSdk.hlSystemListener.onInitSuccess(initResult);
        }

        @Override
        public void onInitFailed(String reason) {
            hasInitChannel = true;
            PlayerInfo playerInfo = new PlayerInfo();
            playerInfo.setClassField(TextUtils.isEmpty(reason) ? "failed" : reason);
            playerInfo.setExtendAction("channel_init_failed");
            playerInfo.setPhylum("1.5");
            report(EventType.CustomerAction, playerInfo);
            mImpl.initFailed();
        }

        @Override
        public void onCustomExit() {
            FastSdk.hlSystemListener.onCustomExit();
        }

        @Override
        public void onExitSuccess(String result) {
            mImpl.exitSuccess(result);
        }

        @Override
        public void onUpdate(String data) {
            FastSdk.hlSystemListener.onUpdate(data);
        }
    };

    ChannelAgreementListener agreementListener = new ChannelAgreementListener() {
        @Override
        public void isAgree() {
            Logger.i("同意了渠道的隐私协议");
            AccessDynamicMgr.dynamicInstance().FinishDialog();
        }

        @Override
        public void noPolicy(Map<String, String> map) {
            if (isCloudEnv) {
                Logger.i("云环境，无隐私弹框");
                AccessDynamicMgr.dynamicInstance().FinishDialog();
            } else {
                Logger.i("无渠道隐私协议，开始执行自有隐私协议");
                try {
                    showAgreementDialog(mImpl.mActivity, map);
                } catch (Exception e) {
                    CrashSightUtils.report(mImpl.mActivity.getApplicationContext(), e);
                    Logger.i("关闭隐私弹框时异常：" + e.getMessage());
                }
            }
        }
    };

    protected ChannelAccountListener accountListener = new ChannelAccountListener() {

        @Override
        public void onLoginSuccess(String channelUid, String token, Map<String, String> optInfo) {
            AccessChannelMgr.cfgInstance().EndChannelAuth(true, "");
            ThreadPoolManager.CACHED_EXECUTOR.execute(new Runnable() {
                @Override
                public void run() {
                    Logger.i("channel login validate --- " + Thread.currentThread().getName());
                    if (optInfo == null) {
                        AccessChannelMgr.cfgInstance().ChannelLogin(channelUid, token);
                    } else {
                        AccessChannelMgr.cfgInstance().ChannelLogin(channelUid, token, optInfo);
                    }
                }
            });
        }

        @Override
        public void onLoginFailed(String reason) {
            AccessChannelMgr.cfgInstance().EndChannelAuth(false, reason);
            FastSdk.hlAccountListener.onLoginFailed(reason);
        }

        @Override
        public void onLogout(Object... var1) {
            Logger.i("ChannelInterfaceProxyUnion登出");
            AccessDynamicMgr.dynamicInstance().GameInvoke(MethodInvoke.M_LOGOUT);
            FastSdk.hlAccountListener.onLogout(var1);
        }
    };

    protected ChannelPaymentListener paymentListener = new ChannelPaymentListener() {
        @Deprecated
        @Override
        public void onPaySuccess() {
            FastSdk.hlPaymentListener.onPaySuccess("支付成功");
        }

        @Override
        public void onPaySuccess(String orderId) {
            Logger.i("支付成功通知底层，订单号： " + orderId);
            //此方法放到jni回调中，因为微信支付结果通过jni回调
//            mImpl.paySuccess("");
            if (TextUtils.isEmpty(orderId)) {
                AccessPayMgr.payInstance().FinishChannelOrder();
            } else {
                AccessPayMgr.payInstance().FinishOptOrder(orderId);
            }
        }

        @Override
        public void onPayFailed(String reason) {
            mImpl.payFailed(reason);
        }
    };

    protected ChannelDeepLinkListener deepLinkListener = new ChannelDeepLinkListener() {
        @Override
        public void deepLinkSuccess(String result) {
            FastSdk.hlDeepLinkListener.onDeepLinkSuccess(result);
        }
    };

    @Override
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

                AutoRunnerLogger.getInstance().registerAutoData(notifyData);
            }
        });

        //动态下发提示和弹窗
        AccessConfigMgr.cfgInstance().Register(new CoreUINotify() {
            @Override
            public void CloseCurrentView() {

            }

            @Override
            public void ShowSDKView(SdkViewFlag sdkViewFlag) {
                activity.runOnUiThread(() -> {
                    mImpl.login(sdkViewFlag);
                });

            }

            @Override
            public void PopAloneToast(String message) {
                Logger.i("register callback CoreUINotify PopAloneToast:" + message);
                if (TextUtils.isEmpty(message)) {
                    return;
                }
                activity.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        mTopActivity = AbsActivityManager.getInstance().getCurrentActivity();
                        ToastUtils.showToast(message, Toast.LENGTH_LONG);
                    }
                });
            }

            @Override
            public void PopViewToast(String message) {
                Logger.i("register callback CoreUINotify PopViewToast:" + message);
                if (TextUtils.isEmpty(message)) {
                    return;
                }
                Logger.i("popViewToast:" + message);
                activity.runOnUiThread(() -> {
                    ToastUtils.toast(message);
                    if (message.equals("授权信息不正确")) {
                        mImpl.loginFailed(message);
                    }
                });
            }

            @Override
            public void PopDialog(Dialog dialog) {
                DialogType type = dialog.getType();
                Map<String, String> map = dialog.getMap();

                if (map != null && map.containsKey("message")) {
                    message = map.get("message");
                }

                DialogService service = dialog.getService();
                Logger.i("register callback dialog:" + message + ",type:" + type + ",service:" + service);

                if (service == DialogService.POLICY_AUTH) {
                    activity.runOnUiThread(() -> {
                        if (MetaUtil.isWeiduanCloudGames(activity)) {
                            Logger.i("云端包不显示隐私协议");
                            AccessDynamicMgr.dynamicInstance().FinishDialog();
                        } else {
                            //是否使用渠道隐私弹框
                            String channelPolicy = AccessFetchMgr.fetchInstance().LocalConfigVal("channelPolicyType");
                            Logger.i("隐私弹框开关：" + channelPolicy);
                            //空字符串或none：使用自有弹框
                            //every：渠道隐私弹框每次都会调用
                            if (TextUtils.isEmpty(channelPolicy) || TextUtils.equals("none", channelPolicy)) {
                                agreementListener.noPolicy(dialog.getMap());
                            } else {
                                mImpl.showChannelAgreement(dialog.getMap(), agreementListener);
                            }
                        }
                    });
                } else if (service == DialogService.COMMON_TIP || service == DialogService.UPDATE_APP) {
                    Logger.i("关闭登录页面");
                    activity.runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            try {
                                AbsActivityManager.getInstance().finishActivity(Class.forName("com.hoolai.access.account.ui.HLAccountActivity"));
                            } catch (ClassNotFoundException e) {
                                Logger.i("未找到HLAccountActivity类：" + e.getMessage());
                            }
                        }
                    });

                    activity.runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            mTopActivity = AbsActivityManager.getInstance().getCurrentActivity();
                            String title = AccessFetchMgr.fetchInstance().LocalizationDes("tip");
                            if (TextUtils.isEmpty(title)) {
                                title = "提示";
                            }
                            String sure = AccessFetchMgr.fetchInstance().LocalizationDes("sure");
                            if (TextUtils.isEmpty(sure)) {
                                sure = "确定";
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
                    activity.runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            mTopActivity = AbsActivityManager.getInstance().getCurrentActivity();
                            //打开实名界面
                            mImpl.onRealName(activity);
                        }
                    });
                } else if (service == DialogService.CHILD_ACCOUNT) {
                    Logger.i("JNI通知开启小号HLSubAccountActivity界面");
                    //通知登录模块关闭登录界面
                    //closeLoginView();
                    //跳转小号选择界面
                    List<ChildAccount> childAccounts = AccessFetchMgr.fetchInstance().AccountChildren();
                    Logger.i("获取小号列表，数量：" + childAccounts.size());
                    if (childAccounts != null && childAccounts.size() > 0) {
                        //跳转到HLSubAccountActivity
                        activity.runOnUiThread(() ->
                                mImpl.startSubAccount(activity)
                        );
                    }
                    return;
                } else if (service == DialogService.CONFIRM_INTERACTION) {
                    activity.runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            mTopActivity = AbsActivityManager.getInstance().getCurrentActivity();
                            String title = AccessFetchMgr.fetchInstance().LocalizationDes("tip");
                            if (TextUtils.isEmpty(title)) {
                                title = "提示";
                            }
                            String sure = AccessFetchMgr.fetchInstance().LocalizationDes("sure");
                            if (TextUtils.isEmpty(sure)) {
                                sure = "确定";
                            }
                            String cancel = AccessFetchMgr.fetchInstance().LocalizationDes("cancel");
                            if (TextUtils.isEmpty(cancel)) {
                                cancel = "取消";
                            }
                            CommonDialog commonDialog = new CommonDialog(mTopActivity);
                            commonDialog.setTitle(title).setContent(message).
                                    setConfirmBtnStr(sure).setConfirmClickListener(() -> {
                                        try {
                                            Class<?> bindClass = Class.forName("com.hoolai.oversea.activity.BindAccountActivity");
                                            AbsActivityManager.getInstance().finishActivity(bindClass);
                                            Class<?> switchClass = Class.forName("com.hoolai.oversea.activity.SwitchAccountActivity");
                                            AbsActivityManager.getInstance().finishActivity(switchClass);
                                        } catch (Exception e) {
                                            e.printStackTrace();
                                        }
                                        AccessDynamicMgr.dynamicInstance().FinishDialog();
                                    }).setCancelBtnStr(cancel).setCancelClickListener(new CommonDialog.OnCancelClickListener() {
                                        @Override
                                        public void cancel() {
                                            AccessDynamicMgr.dynamicInstance().CancelDialog();
                                        }
                                    }).show();
                        }
                    });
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
                activity.runOnUiThread(() -> {
                    mTopActivity = AbsActivityManager.getInstance().getCurrentActivity();
                    Logger.i("当前栈顶Activity:" + mTopActivity.getClass());
                    LoadingManager.show(mTopActivity, message);
                });
            }

            @Override
            public void HideLoading() {
                Logger.i("hide loading...");
                activity.runOnUiThread(() -> {
                    LoadingManager.hide();
                });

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
                Logger.i("loadSystemSuccess");
                activity.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        initCrashSight(activity.getApplicationContext());
                        ClsUtils.init(activity.getApplicationContext());
                        /*try {
                            Class<?> cls = Class.forName("com.hoolai.access.open.fastaccess.utils.ClsUtils");
                            Method method = cls.getDeclaredMethod("init", new Class[]{Context.class});
                            method.invoke(cls.newInstance(), new Object[]{activity.getApplicationContext()});
                        } catch (Exception e) {
                            e.printStackTrace();
                        }*/
                    }
                });
                AccessConfigMgr.cfgInstance().SetContext(activity.getApplicationContext());

                updateDeviceInfo(activity);
                String oaid = SPUtils.getInstance().getStringValue("OAID");
                Logger.i("缓存的oaid:" + oaid);
                if (TextUtils.isEmpty(oaid)) {
                    SPUtils.getInstance().setStringValue("OAID", "0");
                    setOaid(activity);
                    setOaid(0);
                } else if ("0".equals(oaid)) {
                    setOaid(activity);
                    setOaid(2000);
                } else {
                    mImpl.mOaid = oaid;
                    CrashSightUtils.setUserId(oaid);
                    AccessDynamicMgr.dynamicInstance().UpdateDeviceInfo(DynamicType.Oaid, oaid);
                }

                registOtherDataSend(activity);

                activity.runOnUiThread(() -> {
                    mImpl.loadSystemSuccess(activity);
                });
            }

            private void registOtherDataSend(Activity activity) {
                FzDataInfo.getInstance().init(activity);
            }

            @Override
            public void InitSuccess(InitInfo initInfo) {
                Logger.i("JNI初始化成功，初始化结果：" + initInfo.toString());

                GlobalConfig.uiType = initInfo.getUiType();
                activity.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        mInitInfo = initInfo;
                        new Handler().postDelayed(new Runnable() {
                            @Override
                            public void run() {
                                if (!hasInitChannel) {
                                    PlayerInfo playerInfo = new PlayerInfo();
                                    playerInfo.setExtendAction("channel_init_timeout");
                                    playerInfo.setPhylum("1.6");
                                    report(EventType.CustomerAction, playerInfo);
                                }

                            }
                        }, 5000);
                        PlayerInfo playerInfo = new PlayerInfo();
                        playerInfo.setExtendAction("start_channel_init");
                        playerInfo.setPhylum("1.3");
                        playerInfo.setClassField("ok");
                        report(EventType.CustomerAction, playerInfo);
                        mImpl.applicationInit(activity);
                    }
                });

                ReportTask.getInstance().notifyStartReport();
            }

            @Override
            public void InitFailed() {
                Logger.i("JNI初始化失败");
                activity.runOnUiThread(() -> {
                    PlayerInfo playerInfo = new PlayerInfo();
                    playerInfo.setExtendAction("start_channel_init");
                    playerInfo.setPhylum("1.3");
                    playerInfo.setClassField("fail");
                    report(EventType.CustomerAction, playerInfo);
                    FastSdk.hlSystemListener.onInitFailed("JNI初始化失败");
                });
            }

            @Override
            public void LoadHotFix(String hotfixPath) {
//                Logger.i("loadHotFix：" + hotfixPath);
////                //clear dexFile md5 Exception cache
////                SPUtils.getInstance().setStatus(SPUtils.HOTFIX_DEX_EXCEPTION, false);
//                if (TextUtils.isEmpty(hotfixPath)) {
//                    Logger.e("receive clear dex md5 instructions！");
//                    //clear dex md5
//                    SPUtils.getInstance().setStringValue(HotFixConstants.HOTFIX_DEX_MD5, "");
//                    Logger.i("clear dex md5 ok!");
//                } else {
//                    String hotfix_md5 = SPUtils.getInstance().getStringValue(HotFixConstants.HOTFIX_DEX_MD5);
//                    if (!TextUtils.isEmpty(hotfix_md5)) {
//                        Logger.i("check oldDex hotfix_md5 is " + hotfix_md5);
//                    }
//                    File dexFile = new File(hotfixPath);
//                    if (dexFile.exists()) {
//                        String fileMd5 = com.hoolai.access.open.fastaccess.utils.FileUtils.getFileMD5(dexFile);
//                        if (!TextUtils.isEmpty(fileMd5)) {
//                            Logger.i("check new dexFile md5 is " + fileMd5);
//                            //mark dex md5
//                            SPUtils.getInstance().setStringValue("hotfix_md5", fileMd5);
//                            //cache dex path
//                            SPUtils.getInstance().setStringValue(fileMd5, dexFile.getAbsolutePath());
//                        } else {
//                            Logger.e("check dexFile md5 is empty!:" + fileMd5);
//                        }
//                    } else {
//                        Logger.e("check dexFile is not exist!");
//                    }
//                }
            }


            @Override
            public void LoadPatch(PatchInfo patchInfo) {
                if (patchInfo != null) {
                    Logger.i("patchInfo：{\"flag\":" + patchInfo.getFlag() + ",\"originPatchFingerprint\":"
                            + patchInfo.getOriginPatchFingerprint() + ",\"localPath\":" + patchInfo.getLocalPath() + "}");
                    new PatchExecutor(activity, new PatchManipulateLocalImp(patchInfo), new RobustCallBackLocal()).start();
                }
            }

            @Override
            public void OpenConfig(String s, WebMode webMode) {
                try {
                    if (TextUtils.isEmpty(s)) {
                        Logger.i("check browser s is null!");
                        return;
                    }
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
                } catch (Exception e) {
                    Logger.e("start browser error! e:" + e.getMessage());
                }
            }
        });

        //登录回调
        AccessConfigMgr.cfgInstance().Register(new CoreUserNotify() {
            @Override
            public void ChannelAuth(AccountType accountType) {
                activity.runOnUiThread(() -> {
                    mImpl.channelAuth(accountType);
                });
            }

            @Override
            public void LoginSuccess(UserInfo userInfo) {
                Logger.i("register 登录成功:" + userInfo.toString());
                //这里应该是去判断一下当前小号界面和登录界面是否已经关闭,如果未关闭需要执行关闭操作
                activity.runOnUiThread(() -> {
                    closeLoginView();
                    mImpl.loginSuccess(userInfo);
                    CrashSightUtils.setUserId(userInfo.getUid() + "");
                });
            }

            @Override
            public void RefreshUser(UserInfo userInfo) {
                Logger.i("RefreshUser:" + userInfo.toString());
                activity.runOnUiThread(() -> {
                    mImpl.refreshUser(userInfo);
                });
            }

            @Override
            public void LoginFailed() {
                Logger.i("登录失败");
                activity.runOnUiThread(() -> {
                    LoadingManager.hide();
                    mImpl.loginFailed("登录失败");
                });
            }

            @Override
            public void Logout() {
                Logger.i("登出logout");
                activity.runOnUiThread(() -> mImpl.sdkLogoutSuccess());
            }

            @Override
            public void Binding(AccountType accountType, boolean result) {
                Logger.i("bindAccount");
                activity.runOnUiThread(() -> mImpl.binding(accountType, result));
            }
        });

        //支付回调
        AccessConfigMgr.cfgInstance().Register(new CorePayNotify() {
            @Override
            public void CheckOk(List<PayType> payTypeList, PayInfo payInfo) {
                Logger.i("checkOk:" + JSON.toJSONString(payTypeList));
                //拉起微信/支付宝支付界面
                activity.runOnUiThread(() -> {
                    amount = (float) payInfo.getPrice() / 100;
                    mImpl.checkOkStartPay(payTypeList);
                    mImpl.checkOkStartPay(payTypeList, payInfo);
                });
            }

            @Override
            public void AttachmentSuccess(PayType payType, OrderInfo orderInfo) {
                Logger.i("AttachmentSuccess:" + orderInfo.toString());
                activity.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        String sandbox = orderInfo.getOptInfo().get("sandbox");
                        if (TextUtils.equals("true", sandbox)) {
                            String title = "测试";
                            StringBuffer sb = new StringBuffer();
                            sb.append("\n").append("角色ID：").append(orderInfo.getOptInfo().get("roleId"));
                            sb.append(", ").append("角色名称：").append(orderInfo.getOptInfo().get("roleName"));
                            sb.append("\n").append("角色等级：").append(orderInfo.getOptInfo().get("roleLevel"));
                            sb.append(", ").append("区服ID：").append(orderInfo.getOptInfo().get("zoneId"));
                            sb.append("\n").append("大区ID：").append(orderInfo.getOptInfo().get("serverId"));
                            sb.append(", ").append("充值金额：").append(amount);
                            final String str1 = sb.toString();
                            CommonDialog dialog = new CommonDialog(activity);
                            dialog.setTitle(title).setContent(str1).setConfirmClickListener(() -> {
                                AccessPayMgr.payInstance().FinishChannelOrder();
                            }).setCancelClickListener(() -> FastSdk.hlPaymentListener.onPayFailed("pay cancel")).show();
                        } else {
                            mImpl.createOrderIdSuccess(payType, orderInfo);
                        }
                    }
                });
            }

            @Override
            public void PaySuccess() {
                activity.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        mImpl.paySuccess("");
                    }
                });
            }

            @Override
            public void PayFailed() {
                activity.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        mImpl.payFailed("");
                    }
                });
            }

            @Override
            public void GoodsList(List<GoodsItem> items) {
                activity.runOnUiThread(() -> {
                    List<GoodsInfo> products = new ArrayList<>();
                    GoodsInfo productInfo;
                    for (GoodsItem item : items) {
                        productInfo = new GoodsInfo();
                        productInfo.setItemPrice(item.getItemPrice());
                        productInfo.setItemId(item.getItemId());
                        productInfo.setItemName(item.getItemName());
                        productInfo.setShowTag(item.getShowTag());
                        productInfo.setItemCount(item.getItemCount());
                        productInfo.setCurrency(item.getCurrency());
                        products.add(productInfo);
                    }
                    mImpl.queryGoodsInfo(products);
                });
            }
        });
    }


    /**
     * 关闭登录界面
     */
    private void closeLoginView() {
        try {
            Logger.i("关闭登录和小号界面!");
            AbsActivityManager.getInstance().finishActivity(Class.forName("com.hoolai.access.account.ui.HLSubAccountActivity"));
            AbsActivityManager.getInstance().finishActivity(Class.forName("com.hoolai.access.account.ui.HLAccountActivity"));
        } catch (ClassNotFoundException e) {
            Logger.i("非官网渠道:" + e.getMessage());
        }
    }

    @Override
    public void onResume(Activity activity) {
        if (isRefresh) {
            ThreadPoolManager.CACHED_EXECUTOR.execute(new Runnable() {
                @Override
                public void run() {
                    AccessPayMgr.payInstance().FinishChannelOrder();
                }
            });
            isRefresh = false;
        }
        mImpl.onResume();
    }

    @Override
    public void onRestoreInstanceState(Bundle bundle) {
        mImpl.onRestoreInstanceState(bundle);
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        mImpl.onWindowFocusChanged(hasFocus);
    }

    @Override
    public void login() {
        Logger.i("login");
        mImpl.mActivity.runOnUiThread(new Runnable() {
            @Override
            public void run() {
                if (FastSdk.hlAccountListener == null) {
                    ToastUtils.toast("请检查代码, 是否实例化账号回调接口!");
                    return;
                }
                AccessDynamicMgr.dynamicInstance().GameInvoke(MethodInvoke.M_LOGIN);
                if (mImpl.isOfficial()) {
                    ThreadPoolManager.CACHED_EXECUTOR.execute(new Runnable() {
                        @Override
                        public void run() {
                            Logger.i("start TokenAuth --- " + Thread.currentThread().getName());
                            AccessUserMgr.userInstance().TokenAuth(0);
                        }
                    });
                } else {
                    AccessChannelMgr.cfgInstance().StartChannelAuth();
                    mImpl.login(SdkViewFlag.NO_VIEW);
                }
            }
        });
    }

    @Override
    public void gameDataReport(String action, Map<String, Object> gameInfo) {
        FzDataInfo.getInstance().sendData(mImpl.mActivity, action, gameInfo);
    }

    @Override
    public void getChannelInterface() {

    }

    @Override
    public boolean checkPermission(Activity activity, String permission, boolean showRefusedTip) {
        if (activity == null) {
            Logger.i("checkPermission: Activity can not be null!");
            return false;
        }
        return PermissionUtils.checkPermission(activity, permission, showRefusedTip);
    }

    @Override
    public void checkPermissions(Activity activity, String[] permissions, boolean showRefusedTip) {
        if (activity == null) {
            Logger.i("checkPermission: Activity can not be null!");
            return;
        }
        PermissionUtils.checkPermissions(activity, permissions, showRefusedTip);
    }

    private void update(Activity activity) {
        activity.runOnUiThread(new Runnable() {
            @Override
            public void run() {
            }
        });
    }

    @Override
    public void queryGoodsInfo() {
        //AccessPayMgr.payInstance().FetchGoods(GoodsType.Wallet);
        mImpl.queryGoodsInfo();
    }

    @Override
    public void setRpc(String pwd, String host) {
        AccessDynamicMgr.dynamicInstance().ProxyRequest(pwd, host);
    }

    @Override
    public void setProxy(int type, String pwd, String host, String port) {
        if (type == 0) {
            AccessDynamicMgr.dynamicInstance().ConfigProxy(pwd, host, port);
        } else if (type == 1) {
            AccessConfigMgr.cfgInstance().StartSocket(host, Integer.parseInt(port), pwd);
        }
    }

    @Override
    public void setOutputLevel() {
        //设置c++日志级别 3:debug, 4:info, 5:warn, 6:error
        AccessDynamicMgr.dynamicInstance().SetOutputLevel(3);
    }

    @Override
    public void share(Activity activity, ShareType shareType, ShareParams shareParams, HLShareListener shareListener) {
        mImpl.share(activity, shareType, shareParams, shareListener);
    }

    @Override
    public void share(ShareType shareType, ShareType.ChildType childType, ShareParams shareParams, HLShareListener shareListener) {
        mImpl.share(shareType, childType, shareParams, shareListener);
    }

    @Override
    public void openAccountCenter(Activity activity) {
        mImpl.openAccountCenter(activity);
    }

    @Override
    public void openService(Activity activity) {
        mImpl.openService(activity);
    }

    @Override
    public void accessParticipate(AccessActivityType activityType, AccessActivityDataInfo activityDataType) {
        mImpl.accessParticipate(activityType, activityDataType);
    }
}
