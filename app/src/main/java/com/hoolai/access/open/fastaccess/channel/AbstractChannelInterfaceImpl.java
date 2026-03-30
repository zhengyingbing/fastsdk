package com.hoolai.access.open.fastaccess.channel;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.view.KeyEvent;
import android.view.MotionEvent;

import com.access.platform.library.AccessDataMgr;
import com.access.platform.library.AccessDynamicMgr;
import com.access.platform.library.AccessFetchMgr;
import com.access.platform.library.AccessPayMgr;
import com.access.platform.library.AccessUserMgr;
import com.access.platform.library.model.AccountType;
import com.access.platform.library.model.ActivityDataType;
import com.access.platform.library.model.ActivityType;
import com.access.platform.library.model.AnnouncementData;
import com.access.platform.library.model.AppStatus;
import com.access.platform.library.model.DataFlag;
import com.access.platform.library.model.DataType;
import com.access.platform.library.model.DialogType;
import com.access.platform.library.model.ExecuteType;
import com.access.platform.library.model.MethodInvoke;
import com.access.platform.library.model.OrderInfo;
import com.access.platform.library.model.PayInfo;
import com.access.platform.library.model.PayType;
import com.access.platform.library.model.SDKPolicyInfo;
import com.access.platform.library.model.SdkViewFlag;
import com.access.platform.library.model.SelectZoneServer;
import com.access.platform.library.model.UserInfo;
import com.access.platform.library.model.UserZoneServer;
import com.access.platform.library.model.ZoneServerData;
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
import com.hoolai.access.open.fastaccess.channel.request.PayParams;
import com.hoolai.access.open.fastaccess.channel.request.PlayerInfo;
import com.hoolai.access.open.fastaccess.channel.request.ShareParams;
import com.hoolai.access.open.fastaccess.channel.request.ShareType;
import com.hoolai.access.open.fastaccess.channel.request.ZoneServerInfo;
import com.hoolai.access.open.fastaccess.channel.result.InitResult;
import com.hoolai.access.open.fastaccess.channel.result.LoginResult;
import com.hoolai.access.open.fastaccess.data.FzDataInfo;
import com.hoolai.access.open.fastaccess.interf.HLShareListener;
import com.hoolai.access.open.fastaccess.share.HLShareContentType;
import com.hoolai.access.open.fastaccess.share.HLShareParams;
import com.hoolai.access.open.fastaccess.share.HLShareType;
import com.hoolai.access.open.fastaccess.splash.HLSplashActivity;
import com.hoolai.access.open.fastaccess.utils.Logger;
import com.hoolai.access.open.fastaccess.utils.ThreadPoolManager;
import com.hoolai.access.open.fastaccess.utils.ViewUtils;
import com.hoolai.access.open.fastaccess.view.CommonDialog;

import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author: zhengyingbing
 * @desc: 渠道SDK实现基类
 * @date: 2021/10/20 17:22
 */
public abstract class AbstractChannelInterfaceImpl {

    private static ChannelInterface singleton;
    protected ChannelDeepLinkListener hlDeepLinkListener;
    protected ChannelSystemListener hlSystemListener;
    protected ChannelAccountListener hlAccountListener;
    public ChannelPaymentListener hlPaymentListener;
    protected Activity mActivity;
    public String mOaid;

    private static String CHANNEL_IMPL_ClASS_NAME = "com.hoolai.access.channel.impl.AccessChannelImpl";
    private List<GoodsInfo> mGoodsInfo;

    public static synchronized ChannelInterface getCurrentSingleton() {
        if (singleton != null) {
            return singleton;
        }
        try {
            Class<?> channelInterfaceImplClass = Class.forName(CHANNEL_IMPL_ClASS_NAME);
            Constructor<?> constructor = channelInterfaceImplClass.getConstructor();
            //TODO 此处目前只处理网游
            AbstractChannelInterfaceImpl impl = (AbstractChannelInterfaceImpl) constructor.newInstance();
            singleton = new ChannelInterfaceProxyUnion(impl);
            return singleton;
        } catch (Exception e) {
            singleton = new ChannelInterfaceProxyDefault(new AbstractChannelInterfaceImpl() {
                @Override
                protected void applicationInit(Activity activity) {
                }

                @Override
                protected void login(SdkViewFlag sdkViewFlag) {
                    Logger.i("default.login");
                    AccessDynamicMgr.dynamicInstance().GameInvoke(MethodInvoke.M_LOGIN);
                    AccessUserMgr.userInstance().UsernamePwdAuth("wushaojie", "123456");
                }

                @Override
                protected void pay(PayParams payParams) {
                }

                @Override
                protected void logout() {

                }
            });
            Logger.e("AbstractChannelInterfaceImpl.getCurrentSingleton: " + e.getMessage());
        }
        return singleton;
    }

    //此处注册底层报送的监听器
    protected void loadSystemSuccess(Activity activity) {

    }

    protected void updateResourceSuccess(Activity activity) {
        Logger.i("updateResourceSuccess -> 开始初始化三方报送模块");
        FzDataInfo.getInstance().init(activity);
        activity.runOnUiThread(new Runnable() {
            @Override
            public void run() {
                //crashsight 需在主线程初始化
                initCrashSight(activity.getApplicationContext());
                //ClsUtils.init(activity.getApplicationContext());
            }
        });
    }

    protected void initCrashSight(Context context) {
        try {
            String areaUrl = AccessFetchMgr.fetchInstance().LocalConfigVal("androidCrashServerUrl");
            String crashAppId = AccessFetchMgr.fetchInstance().LocalConfigVal("androidCrashSightId");
            if (TextUtils.isEmpty(areaUrl) || TextUtils.isEmpty(crashAppId)) {
                Logger.i("crash参数为空");
            } else {
                Logger.i("crash初始化url：" + areaUrl);
                Logger.i("crash初始化appId：" + crashAppId);
                if (context == null) {
                    Activity currentActivity = AbsActivityManager.getInstance().getCurrentActivity();
                    if (currentActivity != null) {
                        context = currentActivity.getApplicationContext();
                    } else {
                        Logger.e("crash初始化失败：无法获取有效的Context");
                        return;
                    }
                }
                if (context == null) {
                    Logger.e("crash初始化失败：Context为null");
                    return;
                }
                CrashSightUtils.init(context, areaUrl, crashAppId, false);

            }
            if (!TextUtils.isEmpty(mOaid)) {
                CrashSightUtils.setUserId(mOaid);
            }
        } catch (Exception e) {
            Logger.e("crashsight init exception:" + e.getMessage());
            e.printStackTrace();
        }
    }

    protected abstract void applicationInit(Activity activity);

    protected void initFinish() {
        hlSystemListener.onInitSuccess();
    }

    protected void initSuccess(InitResult initResult) {

    }

    /**
     * 由代理层调用，渠道需要报送此点位时需要重写此方法
     */
    protected void initFailed() {
        Logger.i("callback init failed status");
        mActivity.runOnUiThread(() -> FastSdk.hlSystemListener.onInitFailed("初始化失败!"));
    }

    private void showSplash() {
        Configuration mConfiguration = mActivity.getResources().getConfiguration();
        int ori = mConfiguration.orientation;
        boolean isLandscape = ori == Configuration.ORIENTATION_LANDSCAPE;
        String assetDir = "hl_splash_images";
        if (isLandscape) {
            assetDir += "/landscape";
        } else {
            assetDir += "/portrait";
        }
        try {
            String[] list = mActivity.getAssets().list(assetDir);
            if (list.length > 0) {
                Logger.i("开始闪屏页");
                Arrays.sort(list);
                Intent intent = new Intent(mActivity, HLSplashActivity.class);
                intent.putExtra(HLSplashActivity.BACKGROUND_COLOR, android.R.color.white);
                intent.putExtra(HLSplashActivity.ASSET_PATH, assetDir);
                intent.putExtra(HLSplashActivity.IMAGE_PATH, list);
                mActivity.startActivity(intent);
            }
        } catch (Exception e) {
            Logger.i("渠道无闪屏页:" + e.getMessage());
        }
    }

    protected abstract void login(SdkViewFlag sdkViewFlag);

    /**
     * 如果需要修改登录成功回调给游戏的参数实现下面接口即可
     *
     * @param userInfo
     * @return
     */
    protected LoginResult loginSuccess(UserInfo userInfo) {
        LoginResult loginResult = new LoginResult();
        long uid = userInfo.getUid();
        loginResult.setUid(uid);
        loginResult.setChannelUid(userInfo.getChannelUid());
        loginResult.setAccessToken(userInfo.getAccessToken());
        loginResult.setChannel(userInfo.getChannel());
        loginResult.setNickName(uid + "");
        loginResult.setServerArea(userInfo.getServerArea());
        loginResult.setOpenOptInfo(userInfo.getOpenOptInfo());
        mActivity.runOnUiThread(() -> FastSdk.hlAccountListener.onLoginSuccess(loginResult));
        return loginResult;
    }

    protected void refreshUser(UserInfo userInfo) {
        mActivity.runOnUiThread(() -> {
            LoginResult loginResult = loginSuccess(userInfo);
            FastSdk.hlAccountListener.onRefreshUser(loginResult);
        });
    }

    protected void loginFailed(String reason) {
        mActivity.runOnUiThread(() -> FastSdk.hlAccountListener.onLoginFailed(reason));
    }

    protected void pay(PayParams payParams) {
        ThreadPoolManager.CACHED_EXECUTOR.execute(new Runnable() {
            @Override
            public void run() {
                PayInfo mPayInfo = new PayInfo();
                mPayInfo.setGoodsName(payParams.getItemName());
                mPayInfo.setGoodsId(payParams.getItemId());
                mPayInfo.setPrice(payParams.getAmount());
                String currency = payParams.getCurrency();
                mPayInfo.setCurrency(TextUtils.isEmpty(currency) ? "CNY" : currency);
                mPayInfo.setGameInfo(payParams.getCallbackInfo());
                mPayInfo.setNotifyUrl(payParams.getNotifyUrl());
                AccessPayMgr.payInstance().CheckPay(mPayInfo);
            }
        });
    }

    protected abstract void logout();

    protected boolean checkParams(PayParams payParams) {

        String itemId = payParams.getItemId();
        int amount = payParams.getAmount();
        if (TextUtils.isEmpty(itemId) || amount <= 0) {
            hlPaymentListener.onPayFailed("支付参数不可为空");
            return false;
        }
        return true;
    }

    protected void exitSuccess(String result) {
        FastSdk.hlSystemListener.onExitSuccess(result);
    }

    /**
     * 显示渠道的隐私弹框
     *
     * @param map
     * @param agreementListener
     */
    protected void showChannelAgreement(Map<String, String> map, ChannelAgreementListener agreementListener) {
        agreementListener.noPolicy(map);
    }
    protected boolean showOverseaAgreement(Map<String, String> map) {
        return false;
    }
    protected void onCreate(Activity activity) {
        if (null == mActivity) {
            mActivity = activity;
            showSplash();
        }
    }

    protected void exit() {
        mActivity.runOnUiThread(new Runnable() {
            @Override
            public void run() {
                FastSdk.hlSystemListener.onExitSuccess("");
                Logger.i("程序终止");
                AccessDynamicMgr.dynamicInstance().AppStatus(AppStatus.TERMINATE);
            }
        });
    }

    protected void report(EventType eventType, PlayerInfo playerInfo) {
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
//        ThreadPoolManager.CACHED_EXECUTOR.execute(new Runnable() {
//            @Override
//            public void run() {
//
//            }
//        });
    }

    protected boolean dispatchTouchEvent(MotionEvent ev) {
        return false;
    }

    protected void onStart() {

    }

    protected void onPause() {

    }

    protected void onResume() {

    }

    protected void onRestart() {

    }

    protected void onStop() {

    }

    protected void onDestroy() {

    }

    protected void onActivityResult(int requestCode, int resultCode, Intent data) {

    }

    protected void onNewIntent(Intent intent) {

    }

    protected void onSaveInstanceState(Bundle outState) {

    }

    protected void onRestoreInstanceState(Bundle bundle) {

    }

    protected void onWindowFocusChanged(boolean hasFocus) {

    }

    protected void onBackPressed() {

    }

    protected void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {

    }

    protected boolean dispatchKeyEvent(KeyEvent event) {
        return false;
    }

    protected void onConfigurationChanged(Activity activity, Configuration newConfig) {

    }

    private static String getOriginValue(String str) {
        java.util.regex.Pattern pattern = java.util.regex.Pattern.compile("[0-9]+.*");
        java.util.regex.Matcher match = pattern.matcher(str);
        if (match.matches()) {
            return "_" + str;
        }
        return str;
    }

    /**
     * channel sdk登出成功回调接口,sdk有登出功能则必须实现
     */
    protected void sdkLogoutSuccess() {

    }

    /**
     * 预订单接口回调
     *
     * @param orderInfo 预订单回调参数
     */
    public void createOrderIdSuccess(PayType payType, OrderInfo orderInfo) {
    }

    //官网，打开支付
    public void checkOkStartPay(List<PayType> payTypeList) {

    }

    public void checkOkStartPay(List<PayType> payTypeList, PayInfo payInfo) {

    }

    protected void paySuccess(String result) {
        FastSdk.hlPaymentListener.onPaySuccess(result);
    }

    protected void payFailed(String reason) {
        FastSdk.hlPaymentListener.onPayFailed(reason);
    }

    //联运：获取商品列表
    public void queryGoodsInfo(List<GoodsInfo> products) {
        this.mGoodsInfo = products;
    }

    /**
     * 需channel层实现回调给GameClient
     */
    public void queryGoodsInfo() {
        if (mGoodsInfo == null) {
            mGoodsInfo = new ArrayList<>();
        }
        FastSdk.hlPaymentListener.onQuerySuccess(mGoodsInfo);
    }

    //官网，打开小号界面
    protected void startSubAccount(Activity activity) {

    }

    //官网，打开实名界面
    protected void onRealName(Activity activity) {

    }

    protected boolean isOfficial() {
        return false;
    }

    protected void share(Activity activity, ShareType shareType, ShareParams shareParams, HLShareListener shareListener) {

    }

    protected void share(HLShareType shareType, HLShareContentType contentType, HLShareParams shareParams, HLShareListener shareListener) {

    }

    protected void share(ShareType shareType, ShareType.ChildType childType, ShareParams shareParams, HLShareListener shareListener) {

    }

    public void binding(AccountType accountType, boolean result) {

    }

    public void openAccountCenter(Activity activity) {

    }

    public void openAccountCenter(Activity activity, String url) {

    }

    public void openService(Activity activity) {

    }

    public void channelAuth(AccountType accountType) {

    }

    protected void accessParticipate(AccessActivityType type, AccessActivityDataInfo info) {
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
            Logger.i("开始报送：类型：" + type.getDesc() + "， 内容：" + map);
            AccessPayMgr.payInstance().Participate(activityType, map);
        });
    }

    public void confirmInteraction(Activity activity, String message) {
        activity.runOnUiThread(new Runnable() {
            @Override
            public void run() {
                Activity activity = AbsActivityManager.getInstance().getCurrentActivity();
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
                CommonDialog commonDialog = new CommonDialog(activity);
                commonDialog.setTitle(title).setContent(message).setConfirmBtnStr(sure).setConfirmClickListener(() -> {
                    new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            AccessDynamicMgr.dynamicInstance().FinishDialog();
                        }
                    }, 50);
                }).setCancelBtnStr(cancel).setCancelClickListener(new CommonDialog.OnCancelClickListener() {
                    @Override
                    public void cancel() {
                        ThreadPoolManager.EXECUTOR.execute(() -> {
                            AccessDynamicMgr.dynamicInstance().CancelDialog();
                        });
                    }
                }).show();
            }
        });
    }

    public void showPopDialog(Activity activity, String cancelDesc, String message, DialogType type, boolean reserveView) {
        String title = AccessFetchMgr.fetchInstance().LocalizationDes("tip");
        if (TextUtils.isEmpty(title)) {
            title = "提示";
        }
        String sure = AccessFetchMgr.fetchInstance().LocalizationDes("sure");
        if (TextUtils.isEmpty(sure)) {
            sure = "确定";
        }
        CommonDialog commonDialog = new CommonDialog(activity);

        commonDialog.setConfirmBtnStr(sure).setTitle(title).setContent(message).setConfirmClickListener(new CommonDialog.OnConfirmClickListener() {
            @Override
            public void confirm() {
                AccessDynamicMgr.dynamicInstance().FinishDialog();
            }

            @Override
            public boolean reserveView() {
                return reserveView;
            }
        });

        if (type == DialogType.NON_MODAL) {
            if (!TextUtils.isEmpty(cancelDesc)) {
                commonDialog.setCancelBtnStr(cancelDesc);
            }
            commonDialog.setCancelClickListener(new CommonDialog.OnCancelClickListener() {
                @Override
                public void cancel() {
                    AccessDynamicMgr.dynamicInstance().CancelDialog();
                }
            });
        }
        commonDialog.show();
    }

    /**
     * 打开web模式
     *
     * @param activity
     * @param s        url
     */
    public void openWebMode(Activity activity, String s) {

    }

    /**
     * 处理渠道业务逻辑，比如官网防沉迷需要关闭登录页面
     *
     * @param activity
     * @param message
     */
    public void channelCustom(Activity activity, String message) {

    }

    /**
     * 回调接口新增 ExecuteType参数：
     *
     * @param activity
     * @param executeType      GE_SDK SDK显示公告弹窗 GE_GAME游戏显示公告弹窗
     * @param announcementData
     */
    public void Announcements(Activity activity, ExecuteType executeType, AnnouncementData announcementData) {
        Logger.i("Announcements action type:" + executeType.name());
        Logger.i("公告数据：\n" + announcementData.getAnnouncementInfo());
        if (executeType == ExecuteType.GE_GAME) {
            if (FastSdk.hlGameListener == null) {
                Logger.e("Announcements action Exception. hlGameListener is null.");
                return;
            }
            mActivity.runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    FastSdk.hlGameListener.Announcements(announcementData.getAnnouncementInfo());
                }
            });
        } else {
            Logger.i("SDK暂无实现此功能");
            //SDK 公告弹窗实现
//            activity.runOnUiThread(new Runnable() {
//                @Override
//                public void run() {
////                    AnnouncementThemeManager.getInstance().switchTheme(announcementData.getTemplateId());
//                    boolean isLandscape = activity.getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE;
//                    if (isLandscape) {
//                        AnnouncementDialog dialog = new AnnouncementDialog(activity, announcementData);
//                        dialog.show();
//                    } else {
//                        PortraitAnnouncementDialog dialog = new PortraitAnnouncementDialog(activity, announcementData);
//                        dialog.show();
//                    }
//                }
//            });
        }
    }

    public void ZoneServers(Activity activity, ExecuteType executeType, ZoneServerData zoneServerData) {
        Logger.i("ZoneServers action type:" + executeType.name());
        Logger.i("ZoneServers Data：\n" + zoneServerData.toString());
        if (executeType == ExecuteType.GE_GAME) {
            if (FastSdk.hlGameListener == null) {
                Logger.e("ZoneServers action Exception. hlGameListener is null.");
                return;
            }
            mActivity.runOnUiThread(new Runnable() {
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

        } else {

        }
    }

    public void Policy(Activity activity, SDKPolicyInfo sdkPolicyInfo) {
        if (FastSdk.hlGameListener == null) {
            Logger.e("Policy action Exception. hlGameListener is null.");
            return;
        }
        activity.runOnUiThread(new Runnable() {
            @Override
            public void run() {
                FastSdk.hlGameListener.Policy(sdkPolicyInfo);
            }
        });
    }

    public void startGame(Activity activity, SelectZoneServer zs, List<UserZoneServer> list) {
        if (FastSdk.hlGameListener == null) {
            Logger.e("StartGame Exception. hlGameListener is null.");
            return;
        }
        activity.runOnUiThread(new Runnable() {
            @Override
            public void run() {
                FastSdk.hlGameListener.StartGame(zs, list);
            }
        });
    }

    public void showAd(String placementId){

    }
}
