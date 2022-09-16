package com.hoolai.access.open.fastaccess.channel;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.widget.Toast;

import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.access.platform.library.AccessConfigMgr;
import com.access.platform.library.AccessDynamicMgr;
import com.access.platform.library.AccessFetchMgr;
import com.access.platform.library.AccessPayMgr;
import com.access.platform.library.AccessUserMgr;
import com.access.platform.library.SystemConfig;
import com.access.platform.library.model.ChildAccount;
import com.access.platform.library.model.Dialog;
import com.access.platform.library.model.DialogService;
import com.access.platform.library.model.DialogType;
import com.access.platform.library.model.GoodsItem;
import com.access.platform.library.model.GoodsType;
import com.access.platform.library.model.InitInfo;
import com.access.platform.library.model.OrderInfo;
import com.access.platform.library.model.PayType;
import com.access.platform.library.model.SdkViewFlag;
import com.access.platform.library.model.UserInfo;
import com.access.platform.library.model.notify.CorePayNotify;
import com.access.platform.library.model.notify.CoreSystemNotify;
import com.access.platform.library.model.notify.CoreUINotify;
import com.access.platform.library.model.notify.CoreUserNotify;
import com.alibaba.fastjson.JSON;
import com.hoolai.access.open.crash.CrashSightUtils;
import com.hoolai.access.open.fastaccess.channel.request.EventType;
import com.hoolai.access.open.fastaccess.channel.request.GoodsInfo;
import com.hoolai.access.open.fastaccess.channel.request.PayParams;
import com.hoolai.access.open.fastaccess.channel.request.PlayerInfo;
import com.hoolai.access.open.fastaccess.channel.result.LoginResult;
import com.hoolai.access.open.fastaccess.utils.Logger;
import com.hoolai.access.open.fastaccess.utils.SPUtils;
import com.hoolai.access.open.fastaccess.utils.ThreadPoolManager;
import com.hoolai.access.open.fastaccess.utils.ToastUtils;
import com.hoolai.access.open.fastaccess.view.LoadingManager;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * @author: zhengyingbing
 * @desc: 渠道实现类（网游）
 * @date: 2021/10/20 17:20
 */
public class ChannelInterfaceProxyUnion extends ChannelInterfaceProxy{

    private volatile String message = "";//来自JNI层的消息通知
    private Activity mTopActivity;//最顶层的Activity

    public ChannelInterfaceProxyUnion(AbstractChannelInterfaceImpl abstractChannelInterfaceImpl) {
        super(abstractChannelInterfaceImpl);
    }

    @Override
    protected void register(final Activity activity) {
        File filesDir = activity.getFilesDir();
        Logger.i("setting JNI ParentFile:"+filesDir.getParent());
        SystemConfig.INSTANCE.configDataDir(filesDir.getParent());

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
                    Toast.makeText(activity,message,Toast.LENGTH_SHORT).show();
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
                    mImpl.hlAccountListener.onLoginFailed(message);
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
                            ApplicationInfo applicationInfo = activity.getPackageManager().getApplicationInfo(activity.getPackageName(), 0);
                            String applicationName = (String) activity.getPackageManager().getApplicationLabel(applicationInfo);
                            String content = String.format(message, "《" + applicationName + "》");
                            String userUrl = dialog.getMap().get("user");
                            String privacyUrl = dialog.getMap().get("privacy");
                            showAgreementDialog(activity, privacyUrl, userUrl, content, () -> {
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
                                    Toast.makeText(activity,"ok",Toast.LENGTH_SHORT).show();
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
                CrashSightUtils.setUserId(mImpl.mOaid);
                GlobalConfig.uiType = initInfo.getUiType();
                activity.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        mImpl.initInfo = initInfo;
                        mImpl.applicationInit(activity);
                    }
                });
            }

            @Override
            public void InitFailed() {
                activity.runOnUiThread(() -> mImpl.hlSystemListener.onInitFailed("初始化失败!"));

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
                CrashSightUtils.setUserId(loginResult.getChannelUid());
                activity.runOnUiThread(() -> mImpl.hlAccountListener.onLoginSuccess(loginResult));
            }

            @Override
            public void RefreshUser(UserInfo userInfo) {
                Logger.i("RefreshUser:"+userInfo.toString());
                activity.runOnUiThread(() -> {
                    LoginResult loginResult = mImpl.loginSuccess(userInfo);
                    mImpl.hlAccountListener.onRefreshUser(loginResult);
                });
            }

            @Override
            public void LoginFailed() {
                Logger.i("登录失败");
                activity.runOnUiThread(() -> mImpl.hlAccountListener.onLoginFailed("登录失败"));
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
    public void onStart(Activity activity) {
        Logger.i("onStart");
        mImpl.onStart();
    }

    public static boolean isRefresh = false;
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
    public void onRestart(Activity activity) {
        Logger.i("onRestart");
        mImpl.onRestart();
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
    }

    @Override
    public void onDestroy(Activity activity) {
        Logger.i("onDestroy");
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
    public void login() {
        Logger.i("login");
        if (mImpl.isOfficial()){
            AccessUserMgr.userInstance().TokenAuth(0);
        }else{
            mImpl.login(SdkViewFlag.NO_VIEW);
        }
    }

    @Override
    public void logout() {
        Logger.i("logout");
        mImpl.logout();
    }

    @Override
    public void exit() {
        Logger.i("exit");
        mImpl.exit();
    }

    @Override
    public void pay(PayParams payParams) {
        Logger.i("pay:"+payParams.toString());
        mImpl.pay(payParams, mImpl.hlPaymentListener);
    }

    @Override
    public void report(EventType eventType, PlayerInfo playerInfo) {
        Logger.i("PlayerInfo:"+playerInfo.toString());
        mImpl.report(eventType, playerInfo);
    }

    @Override
    public void onConfigurationChanged(Activity activity, Configuration newConfig, Resources res) {
        Logger.i("onConfigurationChanged");
        if (newConfig.fontScale != 1)//非默认值
            getResources(res);
        mImpl.onConfigurationChanged(activity, newConfig);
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
        int permissionCheck = ContextCompat.checkSelfPermission(activity, permission);
        if (permissionCheck != PackageManager.PERMISSION_GRANTED) {
            int code = permission.hashCode();
            ActivityCompat.requestPermissions(activity, new String[]{permission}, code > 0 ? code : -code);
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
}
