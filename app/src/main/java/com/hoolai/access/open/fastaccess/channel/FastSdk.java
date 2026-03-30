package com.hoolai.access.open.fastaccess.channel;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Bundle;

import com.access.platform.library.model.GameCapabilityType;
import com.access.platform.library.model.SDKPolicyType;
import com.hoolai.access.log.LogUtils;
import com.hoolai.access.open.fastaccess.channel.request.AccessActivityDataInfo;
import com.hoolai.access.open.fastaccess.channel.request.AccessActivityType;
import com.hoolai.access.open.fastaccess.channel.request.EventType;
import com.hoolai.access.open.fastaccess.channel.request.PayParams;
import com.hoolai.access.open.fastaccess.channel.request.PlayerInfo;
import com.hoolai.access.open.fastaccess.channel.request.ShareParams;
import com.hoolai.access.open.fastaccess.channel.request.ShareType;
import com.hoolai.access.open.fastaccess.interf.HLAccountListener;
import com.hoolai.access.open.fastaccess.interf.HLAdListener;
import com.hoolai.access.open.fastaccess.interf.HLDeepLinkListener;
import com.hoolai.access.open.fastaccess.interf.HLGameListener;
import com.hoolai.access.open.fastaccess.interf.HLPaymentListener;
import com.hoolai.access.open.fastaccess.interf.HLShareListener;
import com.hoolai.access.open.fastaccess.interf.HLSystemListener;
import com.hoolai.access.open.fastaccess.share.HLShareContentType;
import com.hoolai.access.open.fastaccess.share.HLShareParams;
import com.hoolai.access.open.fastaccess.share.HLShareType;
import com.hoolai.access.open.fastaccess.utils.Logger;
import com.hoolai.access.open.fastaccess.utils.ToastUtils;
import com.hoolai.access.open.fastaccess.utils.ViewUtils;
import com.hoolai.access.open.fastaccess.zoneserver.HLServerInfo;

import java.util.Arrays;
import java.util.Map;

/**
 * @author: zhengyingbing
 * @desc: 客户端统一调用工具类
 * @date: 2021/10/20 17:19
 */
public class FastSdk {

    public static HLSystemListener hlSystemListener;
    public static HLAccountListener hlAccountListener;
    public static HLPaymentListener hlPaymentListener;
    public static HLShareListener hlShareListener;
    public static HLDeepLinkListener hlDeepLinkListener;
    public static HLGameListener hlGameListener;
    public static HLAdListener hlAdListener;

    private static ChannelInterface channelInterface;

    private static final String TAG = "GAME_TRACE_ACTION";

    private static synchronized ChannelInterface getChannelInterface() {
        if (channelInterface == null) {
            channelInterface = AbstractChannelInterfaceImpl.getCurrentSingleton();
        }
        return channelInterface;
    }

    /**
     * 初始化
     *
     * @param activity
     */
    public static void onCreate(Activity activity) {
        Logger.data(TAG, "FastSdk.onCreate");
        activity.runOnUiThread(new Runnable() {
            @Override
            public void run() {
                if (hlSystemListener == null) {
                    ToastUtils.toast("请检查代码, 是否实例化初始化接口!");
                    return;
                }
                if (hlAccountListener == null) {
                    ToastUtils.toast("请先实例化登录接口!");
                    return;
                }
                AbsActivityManager.getInstance().popActivity(activity);
                getChannelInterface().onCreate(activity);
                getChannelInterface().setOutputLevel();
            }
        });
    }

    public static void copyCfg(boolean cpyCfg, boolean cpyIni) {
        getChannelInterface().copyCfg(cpyCfg, cpyIni);
    }

    /**
     * 登录账号
     */
    public static void login() {
        Logger.data(TAG, "FastSdk.login");
        if (!ViewUtils.isFastDoubleClick("fastSdkLogin")) {
            getChannelInterface().login();
        }
    }

    /**
     * 注销账号
     */
    public static void logout() {
        Logger.data(TAG, "FastSdk.logout");
        getChannelInterface().logout();
    }

    /**
     * 支付
     *
     * @param activity
     * @param payParams
     */
    @Deprecated
    public static void pay(Activity activity, PayParams payParams) {
        Logger.data(TAG, "FastSdk.oldPay - " + payParams.toString());
        pay(payParams);
    }

    /**
     * 支付
     *
     * @param payParams
     */
    public static void pay(PayParams payParams) {
        Logger.data(TAG, "FastSdk.pay - " + payParams.toString());
        if (hlPaymentListener == null) {
            ToastUtils.toast("请检查代码, 是否实例化支付回调接口!");
            return;
        }
        getChannelInterface().pay(payParams);
    }

    public static void queryGoodsInfo() {
        Logger.data(TAG, "FastSdk.queryGoodsInfo");
        if (hlPaymentListener == null) {
            ToastUtils.toast("请检查代码, 是否实例化商品列表回调接口!");
            return;
        }
        getChannelInterface().queryGoodsInfo();
    }

    /**
     * 退出程序
     */
    public static void exit() {
        Logger.data(TAG, "FastSdk.exit");
        getChannelInterface().exit();
    }

    /**
     * 进服、创角、升级
     *
     * @param eventType
     * @param playerInfo
     */
    public static void report(EventType eventType, PlayerInfo playerInfo) {
        Logger.data(TAG, "FastSdk.report - eventType:" + eventType + " " + playerInfo.toString());
        getChannelInterface().report(eventType, playerInfo);
    }

    /**
     * 是否支持公告
     *
     * @return true支持 false 不支持，预埋接口判断
     */
    public static boolean supportAnnouncement() {
        return true;
    }

    /**
     * 是否支持区服
     *
     * @return true支持 false 不支持，预埋接口判断
     */
    public static boolean supportGameCapability() {
        return true;
    }

    /**
     * 调用之前必须先调用supportGameCapability判断是否支持
     *
     * @param capabilityType G_ANNOUNCEMENT游戏公告
     */
    public static void gameCapability(GameCapabilityType capabilityType) {
        getChannelInterface().GameCapability(capabilityType);
    }

    /**
     * 是否支持协议
     *
     * @return
     */
    public static boolean supportPolicy() {
        return true;
    }

    public static void sdkPolicyCapability(SDKPolicyType policyType){
        getChannelInterface().SDKPolicyCapability(policyType);
    }

    public static void onStart(Activity activity) {
        Logger.data(TAG, "FastSdk.onStart");
        getChannelInterface().onStart(activity);
    }

    public static void onResume(Activity activity) {
        Logger.data(TAG, "FastSdk.onResume");
        getChannelInterface().onResume(activity);
    }

    public static void onPause(Activity activity) {
        Logger.data(TAG, "FastSdk.onPause");
        getChannelInterface().onPause(activity);
    }

    public static void onStop(Activity activity) {
        Logger.data(TAG, "FastSdk.onStop");
        getChannelInterface().onStop(activity);
    }

    public static void onRestart(Activity activity) {
        Logger.data(TAG, "FastSdk.onRestart");
        getChannelInterface().onRestart(activity);
    }

    public static void onDestroy(Activity activity) {
        Logger.data(TAG, "FastSdk.onDestroy");
        getChannelInterface().onDestroy(activity);
    }

    public static Resources getResources(Resources res) {
//        Logger.data(TAG, "FastSdk.getResources");
        return getChannelInterface().getResources(res);
    }

    public static void onActivityResult(Activity activity, int requestCode, int resultCode, Intent data) {
        Logger.data(TAG, "FastSdk.onActivityResult - " + requestCode + ", " + resultCode);
        getChannelInterface().onActivityResult(activity, requestCode, resultCode, data);
    }

    public static void onNewIntent(Intent intent) {
        Logger.data(TAG, "FastSdk.onNewIntent");
        getChannelInterface().onNewIntent(intent);
    }

    public static void onSaveInstanceState(Bundle outState) {
        Logger.data(TAG, "FastSdk.onSaveInstanceState");
        getChannelInterface().onSaveInstanceState(outState);
    }

    public static void onBackPressed() {
        Logger.data(TAG, "FastSdk.onBackPressed");
        getChannelInterface().onBackPressed();
    }

    public static void onRestoreInstanceState(Bundle savedInstanceState) {
        Logger.data(TAG, "FastSdk.onRestoreInstanceState");
        getChannelInterface().onRestoreInstanceState(savedInstanceState);
    }

    public static void onWindowFocusChanged(boolean hasFocus) {
        Logger.data(TAG, "FastSdk.onWindowFocusChanged hasFocus:" + hasFocus);
        getChannelInterface().onWindowFocusChanged(hasFocus);
    }

    public static void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        Logger.data(TAG, "FastSdk.onRequestPermissionsResult - " + Arrays.toString(permissions));
        getChannelInterface().onRequestPermissionsResult(requestCode, permissions, grantResults);
    }

    public static boolean hasPermission(int requestCode, String permission, int[] grantResults) {
        Logger.data(TAG, "FastSdk.hasPermission - " + permission);
        if (requestCode == Math.abs(permission.hashCode())) {
            return grantResults[0] == PackageManager.PERMISSION_GRANTED;
        }
        return false;
    }

    public static boolean hasPermission(int requestCode, int position, String[] permissions, int[] grantResults) {
        Logger.data(TAG, "FastSdk.hasPermission - " + Arrays.toString(permissions));
        int code = Math.abs(permissions[0].hashCode());
        if (requestCode == code) {
            return grantResults[position] == PackageManager.PERMISSION_GRANTED;
        }
        return false;
    }

    public static void onApplicationCreate(Application application) {
        Logger.data(TAG, "FastSdk.onApplicationCreate");
        AbsActivityManager.getInstance().registerActivityListener(application);
        AbstractApplicationImpl.getInstance(application).onApplicationCreate(application);
    }

    public static void attachBaseContext(Application application, Context context) {
        LogUtils.getInstance().setDebug(true);
        Logger.data(TAG, "FastSdk.attachBaseContext");
        AbstractApplicationImpl.getInstance(application).attachBaseContext(application, context);
    }

    public static void onTrimMemory(Application application, int level) {
        Logger.data(TAG, "FastSdk.onTrimMemory");
        AbstractApplicationImpl.getInstance(application).onTrimMemory(application, level);
    }

    public static void onConfigurationChanged(Activity activity, Configuration configuration, Resources res) {
        Logger.data(TAG, "FastSdk.onConfigurationChanged");
        getChannelInterface().onConfigurationChanged(activity, configuration, res);
    }

    public static void onConfigurationChanged(Application application, Configuration configuration) {
        Logger.data(TAG, "FastSdk.onConfigurationChanged");
        AbstractApplicationImpl.getInstance(application).onConfigurationChanged(application, configuration);

    }

    public static void onTerminate(Application application) {
        Logger.data(TAG, "FastSdk.onTerminate");
        AbstractApplicationImpl.getInstance(application).onApplicationTerminate(application);
    }

    public static void setRpc(String pwd, String host) {
        Logger.data(TAG, "setRpc - pwd" + pwd + ", host: " + host);
        getChannelInterface().setRpc(pwd, host);
    }

    public static void setProxy(int type, String pwd, String host, String port) {
        Logger.data(TAG, "setProxy - pwd: " + pwd + ", host: " + host + ", port: " + port + ", type: " + type);
        getChannelInterface().setProxy(type, pwd, host, port);
    }

    //返回false，表示已经申请过不再申请，此时不执行权限回调方法
    public static boolean checkPermission(Activity activity, String permission) {
        Logger.data(TAG, "FastSdk.checkPermission - " + permission);
        return getChannelInterface().checkPermission(activity, permission, false);
    }

    /**
     * 单个权限申请，被拒绝后设置是否弹出提示框
     * 当该权限不影响功能运行时，值为false，表示不显示拒绝提示框
     *
     * @param activity
     * @param permission
     * @param showRefusedTip
     * @return 返回授权结果
     */
    public static boolean checkPermission(Activity activity, String permission, boolean showRefusedTip) {
        Logger.data(TAG, "FastSdk.checkPermission - " + permission + ", showRefusedTip: " + showRefusedTip);
        return getChannelInterface().checkPermission(activity, permission, showRefusedTip);
    }

    //当该权限不影响功能运行时，值为false，表示不显示拒绝提示框
    public static void checkPermissions(Activity activity, String[] permissions, boolean showRefusedTip) {
        Logger.data(TAG, "FastSdk.checkPermissions - " + Arrays.toString(permissions) + ", showRefusedTip: " + showRefusedTip);
        getChannelInterface().checkPermissions(activity, permissions, showRefusedTip);
    }

    public static void checkPermissions(Activity activity, String[] permissions) {
        Logger.data(TAG, "FastSdk.checkPermissions - " + Arrays.toString(permissions));
        getChannelInterface().checkPermissions(activity, permissions, false);
    }

    //第三方分享
    @Deprecated
    public static void share(Activity activity, ShareType shareType, ShareParams shareParams) {
        Logger.data(TAG, "share params - " + shareType.getDesc() + ", " + shareParams.toString());
        activity.runOnUiThread(new Runnable() {
            @Override
            public void run() {
                if (hlShareListener == null) {
                    ToastUtils.toast("请先实例化分享接口!");
                    return;
                }
                getChannelInterface().share(activity, shareType, shareParams, hlShareListener);
            }
        });

    }

    @Deprecated
    public static void share(ShareType shareType, ShareType.ChildType childType, ShareParams shareParams) {
        Logger.i("share params: " + shareType.getDesc() + "， " + shareParams.toString());
        if (hlShareListener == null) {
            Logger.i("客户端未创建分享回调");
            hlShareListener = new HLShareListener() {
                @Override
                public void onShareSuccess() {

                }

                @Override
                public void onShareFailed(String reason) {

                }
            };
        }
        getChannelInterface().share(shareType, childType, shareParams, hlShareListener);

    }

    /**
     * 数据报送
     *
     * @param action   事件名称 action 不可为空或为null
     * @param gameInfo Map<String, Object> 注意value字段不可为空或null
     */
    public static void gameDataReport(String action, Map<String, Object> gameInfo) {
        Logger.data(TAG, "gameDataReport action - " + action);
        getChannelInterface().gameDataReport(action, gameInfo);
    }

    //第三方分享
    public static void share(HLShareType shareType, HLShareContentType contentType, HLShareParams shareParams) {
        if (hlShareListener == null) {
            Logger.i("客户端未创建分享回调");
            hlShareListener = new HLShareListener() {
                @Override
                public void onShareSuccess() {

                }

                @Override
                public void onShareFailed(String reason) {

                }
            };
        }
        getChannelInterface().share(shareType, contentType, shareParams, hlShareListener);

    }

    public static void openAccountCenter(Activity activity) {
        Logger.data(TAG, "openAccountCenter");
        getChannelInterface().openAccountCenter(activity);
    }

    public static void openService(Activity activity) {
        Logger.data(TAG, "openService");
        getChannelInterface().openService(activity);
    }

    public static void accessParticipate(AccessActivityType activityType, AccessActivityDataInfo activityDataType) {
        Logger.data(TAG, "accessParticipate type:" + activityType.getDesc() + " info:" + activityDataType.toString());
        getChannelInterface().accessParticipate(activityType, activityDataType);
    }

    public static void startGame(HLServerInfo serverInfo) {
        Logger.data(TAG, "StartGame");
        getChannelInterface().StartGame(serverInfo);
    }

    public static boolean supportStartGame() {
        return true;
    }

    public static void showAd(String placementId) {
        Logger.data(TAG, "showAd - placementId: " + placementId);
        getChannelInterface().showAd(placementId);
    }
}
