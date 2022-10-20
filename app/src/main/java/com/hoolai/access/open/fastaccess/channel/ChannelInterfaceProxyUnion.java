package com.hoolai.access.open.fastaccess.channel;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.text.TextUtils;

import com.access.platform.library.AccessChannelMgr;
import com.access.platform.library.AccessConfigMgr;
import com.access.platform.library.AccessDataMgr;
import com.access.platform.library.AccessDynamicMgr;
import com.access.platform.library.AccessFetchMgr;
import com.access.platform.library.AccessPayMgr;
import com.access.platform.library.AccessUserMgr;
import com.access.platform.library.model.AdType;
import com.access.platform.library.model.AppInfoType;
import com.access.platform.library.model.ChildAccount;
import com.access.platform.library.model.DataType;
import com.access.platform.library.model.Dialog;
import com.access.platform.library.model.DialogService;
import com.access.platform.library.model.DialogType;
import com.access.platform.library.model.GoodsItem;
import com.access.platform.library.model.GoodsType;
import com.access.platform.library.model.InitInfo;
import com.access.platform.library.model.MethodInvoke;
import com.access.platform.library.model.OrderInfo;
import com.access.platform.library.model.PayType;
import com.access.platform.library.model.SdkViewFlag;
import com.access.platform.library.model.UserInfo;
import com.access.platform.library.model.notify.CoreDataNotify;
import com.access.platform.library.model.notify.CorePayNotify;
import com.access.platform.library.model.notify.CoreSystemNotify;
import com.access.platform.library.model.notify.CoreUINotify;
import com.access.platform.library.model.notify.CoreUserNotify;
import com.access.platform.library.model.notify.jni.NotifyData;
import com.alibaba.fastjson.JSON;
import com.hoolai.access.open.crash.CrashSightUtils;
import com.hoolai.access.open.fastaccess.channel.interf.ChannelAccountListener;
import com.hoolai.access.open.fastaccess.channel.interf.ChannelPaymentListener;
import com.hoolai.access.open.fastaccess.channel.interf.ChannelSystemListener;
import com.hoolai.access.open.fastaccess.channel.request.GoodsInfo;
import com.hoolai.access.open.fastaccess.channel.request.ShareParams;
import com.hoolai.access.open.fastaccess.channel.request.ShareType;
import com.hoolai.access.open.fastaccess.channel.result.InitResult;
import com.hoolai.access.open.fastaccess.channel.result.LoginResult;
import com.hoolai.access.open.fastaccess.interf.HLShareListener;
import com.hoolai.access.open.fastaccess.utils.Logger;
import com.hoolai.access.open.fastaccess.utils.SPUtils;
import com.hoolai.access.open.fastaccess.utils.ThreadPoolManager;
import com.hoolai.access.open.fastaccess.utils.ToastUtils;
import com.hoolai.access.open.fastaccess.view.LoadingManager;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @author: zhengyingbing
 * @desc: 渠道实现类（网游）
 * @date: 2021/10/20 17:20
 */
public class ChannelInterfaceProxyUnion extends ChannelInterfaceProxy{

    private volatile String message = "";//来自JNI层的消息通知
    private Activity mTopActivity;//最顶层的Activity
    public InitInfo mInitInfo;
    public static boolean isRefresh = false;

    public ChannelInterfaceProxyUnion(AbstractChannelInterfaceImpl abstractChannelInterfaceImpl) {
        super(abstractChannelInterfaceImpl);
    }

    @Override
    public void onCreate(Activity activity) {
        super.onCreate(activity);
        mImpl.hlSystemListener = systemListener;
        mImpl.hlAccountListener = accountListener;
        mImpl.hlPaymentListener = paymentListener;
    }

    protected ChannelSystemListener systemListener = new ChannelSystemListener() {
        @Override
        public void onInitSuccess() {
            InitResult initResult = new InitResult();
            initResult.setChannelId(mInitInfo.getChannelId());
            initResult.setGameId(mInitInfo.getGameId());
            initResult.setChannel(mInitInfo.getChannel());
            mImpl.initSuccess(initResult);
            FastSdk.hlSystemListener.onInitSuccess(initResult);
        }

        @Override
        public void onInitFailed(String reason) {
            FastSdk.hlSystemListener.onInitFailed(reason);
        }

        @Override
        public void onCustomExit() {
            FastSdk.hlSystemListener.onCustomExit();
        }

        @Override
        public void onExitSuccess(String result) {
            FastSdk.hlSystemListener.onExitSuccess(result);
        }

        @Override
        public void onUpdate(String data) {
            FastSdk.hlSystemListener.onUpdate(data);
        }
    };

    protected ChannelAccountListener accountListener = new ChannelAccountListener() {

        @Override
        public void onLoginSuccess(String channelUid, String token, Map<String, String> optInfo) {
            AccessChannelMgr.cfgInstance().EndChannelAuth(true, "");
            if (optInfo == null){
                AccessChannelMgr.cfgInstance().ChannelLogin(channelUid, token);
            }else {
                AccessChannelMgr.cfgInstance().ChannelLogin(channelUid, token, optInfo);
            }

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
        @Override
        public void onPaySuccess() {
            FastSdk.hlPaymentListener.onPaySuccess("支付成功");
        }

        @Override
        public void onPayFailed(String reason) {
            FastSdk.hlPaymentListener.onPayFailed(reason);
        }
    };

    @Override
    protected void register(final Activity activity) {

        try {
            ApplicationInfo applicationInfo = activity.getPackageManager().getApplicationInfo(activity.getPackageName(), 0);
            String applicationName = (String) activity.getPackageManager().getApplicationLabel(applicationInfo);
            AccessDynamicMgr.dynamicInstance().UpdateAppInfo(AppInfoType.AppName, applicationName);
            Logger.i("上传应用名称");
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
        }
        AccessDataMgr.dataInstance().Register(AdType.Access, new CoreDataNotify() {
            @Override
            public void ReportData(NotifyData notifyData) {
                Logger.i("收到报送回调: " + notifyData.getExtendAction());
                if ("open_app".equals(notifyData.getExtendAction())){
                    String udid = String.valueOf(notifyData.getGameData().get("udid"));
                    if (TextUtils.isEmpty(udid) || "null".equalsIgnoreCase(udid)){
                        Logger.i("注意：udid是null或'null'");
                    }else{
                        Logger.i("udid：" + udid);
                        CrashSightUtils.setUserId(udid);
                    }
                }
            }
        });

        //动态下发提示和弹窗
        AccessConfigMgr.cfgInstance().Register(new CoreUINotify() {
            @Override
            public void CloseCurrentView() {

            }

            @Override
            public void ShowSDKView(SdkViewFlag sdkViewFlag) {
                mImpl.login(sdkViewFlag);
            }

            @Override
            public void PopAloneToast(String message) {
                Logger.i("register callback CoreUINotify PopAloneToast:"+message);
                if (TextUtils.isEmpty(message)){
                    return;
                }
                activity.runOnUiThread(() -> {
                    ToastUtils.toast(message);
                });
            }

            @Override
            public void PopViewToast(String message) {
                Logger.i("register callback CoreUINotify PopViewToast:"+message);
                if (TextUtils.isEmpty(message)){
                    return;
                }
                Logger.i("popViewToast:"+message);
                activity.runOnUiThread(() -> ToastUtils.toast(message));
                if (message.equals("授权信息不正确")){
                    FastSdk.hlAccountListener.onLoginFailed(message);
                }
            }

            @Override
            public void PopDialog(Dialog dialog) {
                DialogType type = dialog.getType();
                message = dialog.getMap().get("message");
                DialogService service = dialog.getService();
                Logger.i("register callback dialog:"+ message+",type:"+type+",service:"+service);

                if (service == DialogService.POLICY_AUTH){
                    activity.runOnUiThread(() -> {
                        try {
                            showAgreementDialog(activity, dialog.getMap(), () -> {
                                setOaid(activity);
                                updateDeviceInfo(activity);
                                AccessDynamicMgr.dynamicInstance().FinishDialog();
                            });
                        }catch (Exception e){
                            CrashSightUtils.report(mTopActivity.getApplicationContext(), e);
                            Logger.i("关闭隐私弹框时异常：" + e.getMessage());
                        }
                    });
                    return;
                }else if (service == DialogService.COMMON_TIP){
                    mTopActivity = AbsActivityManager.getInstance().getCurrentActivity();

                    if (mTopActivity==null){
                        mTopActivity = activity;
                    }
                    Intent intent = new Intent(mTopActivity, ChannelDialogActivity.class);
                    intent.putExtra("message", message);
                    intent.putExtra("modal", type == DialogType.MODAL);
                    ChannelDialogActivity.start(mTopActivity, intent);
                    try {
                        Class cls = Class.forName("com.hoolai.access.account.ui.HLAccountActivity");
                        AbsActivityManager.getInstance().finishActivity(cls);
                    } catch (ClassNotFoundException e) {
                        CrashSightUtils.report(mTopActivity.getApplicationContext(), e);
                    }
                    return;
                }else if (service == DialogService.REAL_AUTH_NAME){
                    //打开实名界面
                    mTopActivity = AbsActivityManager.getInstance().getCurrentActivity();
                    mImpl.onRealName(activity);
                    return;
                }else if (service == DialogService.CHILD_ACCOUNT){
                    Logger.i("JNI通知开启小号HLSubAccountActivity界面");
                    //通知登录模块关闭登录界面
                    //closeLoginView();
                    //跳转小号选择界面
                    List<ChildAccount> childAccounts = AccessFetchMgr.fetchInstance().AccountChildren();
                    Logger.i("获取小号列表，数量：" + childAccounts.size());
                    if (childAccounts.size() > 0){
                        //跳转到HLSubAccountActivity
                        activity.runOnUiThread(() ->
                                mImpl.startSubAccount(activity)
                        );
                    }
                    return;
                }else{
                    if (TextUtils.isEmpty(message)){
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
                mTopActivity = AbsActivityManager.getInstance().getCurrentActivity();
                Logger.i("当前栈顶Activity:"+mTopActivity.getClass());
                mTopActivity.runOnUiThread(() -> {
                    LoadingManager.show(mTopActivity, message);
                });
            }

            @Override
            public void HideLoading() {
                Logger.i("hide loading...");
                mTopActivity.runOnUiThread(() -> {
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
                mImpl.loadSystemSuccess(activity);
            }

            @Override
            public void InitSuccess(InitInfo initInfo) {
                Logger.i("JNI初始化成功，初始化结果：" + initInfo.toString());
                String areaUrl = "https://android.crashsight.qq.com/rqd/pb/async";
                CrashSightUtils.init(mTopActivity.getApplicationContext(), areaUrl, "d7182d9308");
                Logger.i("crash初始化url：" + areaUrl);
                Logger.i("crash初始化appId：" + "d7182d9308");
                GlobalConfig.uiType = initInfo.getUiType();
                setOaid(mTopActivity);
                activity.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        mInitInfo = initInfo;
                        mImpl.applicationInit(activity);
                    }
                });
            }

            @Override
            public void InitFailed() {
                Logger.i("JNI初始化失败");
                activity.runOnUiThread(() -> FastSdk.hlSystemListener.onInitFailed("初始化失败!"));

            }
        });

        //登录回调
        AccessConfigMgr.cfgInstance().Register(new CoreUserNotify() {
            @Override
            public void LoginSuccess(UserInfo userInfo) {
                Logger.i("register 登录成功:"+userInfo.toString());
                //这里应该是去判断一下当前小号界面和登录界面是否已经关闭,如果未关闭需要执行关闭操作
                closeLoginView();
                LoginResult loginResult = mImpl.loginSuccess(userInfo);
                CrashSightUtils.setUserId(loginResult.getUid() + "");
                activity.runOnUiThread(() -> FastSdk.hlAccountListener.onLoginSuccess(loginResult));
            }

            @Override
            public void RefreshUser(UserInfo userInfo) {
                Logger.i("RefreshUser:"+userInfo.toString());
                activity.runOnUiThread(() -> {
                    LoginResult loginResult = mImpl.loginSuccess(userInfo);
                    FastSdk.hlAccountListener.onRefreshUser(loginResult);
                });
            }

            @Override
            public void LoginFailed() {
                Logger.i("登录失败");
                activity.runOnUiThread(() -> FastSdk.hlAccountListener.onLoginFailed("登录失败"));
            }

            @Override
            public void Logout() {
                Logger.i("登出logout");
                activity.runOnUiThread(() -> mImpl.sdkLogoutSuccess());
            }
        });

        //支付回调
        AccessConfigMgr.cfgInstance().Register(new CorePayNotify() {
            @Override
            public void CheckOk(List<PayType> payTypeList) {
                Logger.i("checkOk:"+JSON.toJSONString(payTypeList));
                //拉起微信/支付宝支付界面
                mImpl.checkOkStartPay(payTypeList);
            }

            @Override
            public void AttachmentSuccess(PayType payType, OrderInfo orderInfo) {
                Logger.i("预订单成功回调:" + orderInfo.toString());
                mImpl.createOrderIdSuccess(payType, orderInfo);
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
                for (GoodsItem item : items){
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
    }

    //关闭登录界面
    private void closeLoginView() {

        try {
            Logger.i("关闭登录和小号界面!");
            AbsActivityManager.getInstance().finishActivity(Class.forName("com.hoolai.access.account.ui.HLSubAccountActivity"));
            AbsActivityManager.getInstance().finishActivity(Class.forName("com.hoolai.access.account.ui.HLAccountActivity"));
        }catch (ClassNotFoundException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onResume(Activity activity) {
        if (isRefresh){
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
    public void login() {
        Logger.i("login");
        mImpl.mActivity.runOnUiThread(new Runnable() {
            @Override
            public void run() {
                if (FastSdk.hlAccountListener == null){
                    ToastUtils.toast("请检查代码, 是否实例化账号回调接口!");
                    return;
                }
                AccessDynamicMgr.dynamicInstance().GameInvoke(MethodInvoke.M_LOGIN);
                if (mImpl.isOfficial()){
                    AccessUserMgr.userInstance().TokenAuth(0);
                }else{
                    AccessChannelMgr.cfgInstance().StartChannelAuth();
                    mImpl.login(SdkViewFlag.NO_VIEW);
                }
            }
        });
    }

    @Override
    public void getChannelInterface() {

    }

    @Override
    public void checkPermission(Activity activity, String permission) {
        if (activity == null){
            Logger.i("checkPermission: Activity can not be null!");
            return;
        }
        SPUtils.getInstance().setStatus(permission, true);
        try {
            Class contextCompat = Class.forName("android.support.v4.content.ContextCompat");
            Method checkSelfPermission = contextCompat.getMethod("checkSelfPermission", Context.class, String.class);
            int permissionCheck = (Integer) checkSelfPermission.invoke(activity,permission);
            if (permissionCheck != PackageManager.PERMISSION_GRANTED) {
                int code = permission.hashCode();
                Class activityCompat = Class.forName("android.support.v4.app.ActivityCompat");
                Method requestPermissions = activityCompat.getMethod("requestPermissions", Activity.class, String[].class, int.class);
                requestPermissions.invoke(activity, new String[]{permission}, code > 0 ? code : -code);
            }
        }catch (Exception e){
           Logger.i("未接入Android support-V4,开始检测androidx");
            try {
                Class contextCompat = Class.forName("androidx.core.content.ContextCompat");
                Method checkSelfPermission = contextCompat.getMethod("checkSelfPermission", Context.class, String.class);
                int permissionCheck = (Integer) checkSelfPermission.invoke(activity,permission);
                if (permissionCheck != PackageManager.PERMISSION_GRANTED) {
                    int code = permission.hashCode();
                    Class activityCompat = Class.forName("androidx.core.app.ActivityCompat");
                    Method requestPermissions = activityCompat.getMethod("requestPermissions", Activity.class, String[].class, int.class);
                    requestPermissions.invoke(activity, new String[]{permission}, code > 0 ? code : -code);
                }
            }catch (Exception e1){
                Logger.i("未接入androidx.core相关库，无法进行权限申请");
            }
        }
    }

    private void update(Activity activity){
        activity.runOnUiThread(new Runnable() {
            @Override
            public void run() {
            }
        });
    }

    @Override
    public void queryGoodsInfo() {
        AccessPayMgr.payInstance().FetchGoods(GoodsType.Wallet);
    }

    @Override
    public void setRpc(String pwd, String host) {
        AccessDynamicMgr.dynamicInstance().ProxyRequest(pwd, host);
    }

    @Override
    public void setProxy(String pwd, String host, String port) {
        AccessDynamicMgr.dynamicInstance().ConfigProxy(pwd, host, port);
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
}
