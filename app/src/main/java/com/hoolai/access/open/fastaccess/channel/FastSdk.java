package com.hoolai.access.open.fastaccess.channel;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Bundle;
import com.hoolai.access.hotfix.PatchManager;
import com.hoolai.access.open.fastaccess.channel.request.EventType;
import com.hoolai.access.open.fastaccess.channel.request.PayParams;
import com.hoolai.access.open.fastaccess.channel.request.PlayerInfo;
import com.hoolai.access.open.fastaccess.channel.request.ShareParams;
import com.hoolai.access.open.fastaccess.channel.request.ShareType;
import com.hoolai.access.open.fastaccess.interf.HLAccountListener;
import com.hoolai.access.open.fastaccess.interf.HLPaymentListener;
import com.hoolai.access.open.fastaccess.interf.HLShareListener;
import com.hoolai.access.open.fastaccess.interf.HLSystemListener;
import com.hoolai.access.open.fastaccess.utils.Logger;
import com.hoolai.access.open.fastaccess.utils.SPUtils;
import com.hoolai.access.open.fastaccess.utils.ToastUtils;
import com.hoolai.access.open.fastaccess.utils.ViewUtils;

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

    private static ChannelInterface channelInterface;

    private static synchronized ChannelInterface getChannelInterface() {
        if (channelInterface == null) {
            channelInterface = AbstractChannelInterfaceImpl.getCurrentSingleton();
        }
        return channelInterface;
    }

    /**
     * 初始化
     * @param activity
     */
    public static void onCreate(Activity activity) {
        activity.runOnUiThread(new Runnable() {
            @Override
            public void run() {
                if (hlSystemListener == null){
                    ToastUtils.toast("请检查代码, 是否实例化初始化接口!");
                    return;
                }
                if (hlAccountListener == null){{
                    ToastUtils.toast("请先实例化登录接口!");
                    return;
                }}
                AbsActivityManager.getInstance().popActivity(activity);
                getChannelInterface().onCreate(activity);
                getChannelInterface().setOutputLevel();
            }
        });
    }


    /**
     * 登录账号
     */
    public static void login() {
        if (!ViewUtils.isFastDoubleClick("fastSdkLogin")) {
            getChannelInterface().login();
        }
    }

    /**
     * 注销账号
     */
    public static void logout() {
        getChannelInterface().logout();
    }

    /**
     * 支付
     * @param activity
     * @param payParams
     */
    public static void pay(Activity activity, PayParams payParams) {
        if (hlPaymentListener == null){
            ToastUtils.toast("请检查代码, 是否实例化支付回调接口!");
            return;
        }
        getChannelInterface().pay(payParams);
    }

    public static void queryGoodsInfo(){
        if (hlPaymentListener == null){
            ToastUtils.toast("请检查代码, 是否实例化商品列表回调接口!");
            return;
        }
        getChannelInterface().queryGoodsInfo();
    }
    /**
     * 退出程序
     */
    public static void exit() {
        getChannelInterface().exit();
    }

    /**
     * 进服、创角、升级
     * @param eventType
     * @param playerInfo
     */
    public static void report(EventType eventType, PlayerInfo playerInfo) {
        getChannelInterface().report(eventType, playerInfo);
    }

    public static void onStart(Activity activity) {
        getChannelInterface().onStart(activity);
    }

    public static void onResume(Activity activity) {
        getChannelInterface().onResume(activity);
    }

    public static void onPause(Activity activity) {
        getChannelInterface().onPause(activity);
    }

    public static void onStop(Activity activity) {
        getChannelInterface().onStop(activity);
    }

    public static void onRestart(Activity activity) {
        getChannelInterface().onRestart(activity);
    }

    public static void onDestroy(Activity activity) {
        getChannelInterface().onDestroy(activity);
    }

    public static Resources getResources(Resources res) {
        return getChannelInterface().getResources(res);
    }

    public static void onActivityResult(Activity activity, int requestCode, int resultCode, Intent data) {
        getChannelInterface().onActivityResult(activity, requestCode, resultCode, data);
    }

    public static void onNewIntent(Intent intent) {
        getChannelInterface().onNewIntent(intent);
    }

    public static void onSaveInstanceState(Bundle outState) {
        getChannelInterface().onSaveInstanceState(outState);
    }

    public static void onBackPressed() {
        getChannelInterface().onBackPressed();
    }

    public static void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        getChannelInterface().onRequestPermissionsResult(requestCode,permissions,grantResults);
    }

    public static boolean hasPermission(int requestCode, String permission, int[] grantResults) {
        if (requestCode == Math.abs(permission.hashCode())){
            return grantResults[0] == PackageManager.PERMISSION_GRANTED;
        }
        return false;
    }
    public static boolean hasPermission(int requestCode, int position, String[] permissions, int[] grantResults) {
        int code = Math.abs(permissions[0].hashCode());
        if (requestCode == code){
            return grantResults[position] == PackageManager.PERMISSION_GRANTED;
        }
        return false;
    }

    public static void onApplicationCreate(Application application){
        AbsActivityManager.getInstance().registerActivityListener(application);
        AbstractApplicationImpl.getInstance(application).onApplicationCreate(application);
    }
    public static void attachBaseContext(Application application, Context context){
        Context context1 = application.getBaseContext();
        SPUtils.getInstance().init(context1);
        PatchManager.loadDex(context1);
        AbstractApplicationImpl.getInstance(application).attachBaseContext(application, context);
    }
    public static void onConfigurationChanged(Activity activity, Configuration configuration, Resources res) {
        getChannelInterface().onConfigurationChanged(activity, configuration, res);
    }
    public static void onConfigurationChanged(Application application, Configuration configuration) {
        AbstractApplicationImpl.getInstance(application).onConfigurationChanged(application, configuration);

    }

    public static void onTerminate(Application application){
        AbstractApplicationImpl.getInstance(application).onApplicationTerminate(application);
    }

    public static void setRpc(String pwd, String host){
        Logger.i("设置rpc: pwd" + pwd+",host:"+host);
        getChannelInterface().setRpc(pwd, host);
    }

    public static void setProxy(String pwd, String host, String port){
        Logger.i("设置代理结果：pwd:" +  pwd+",host:"+host+",port:"+port);
        getChannelInterface().setProxy(pwd, host, port);
    }

    //返回false，表示已经申请过不再申请，此时不执行权限回调方法
    public static boolean checkPermission(Activity activity, String permission){
        return getChannelInterface().checkPermission(activity, permission, false);
    }

    //当该权限不影响功能运行时，值为false，表示不显示拒绝提示框
    /*
    单个权限申请，被拒绝后设置是否弹出提示框
     */
    public static boolean checkPermission(Activity activity, String permission, boolean showRefusedTip){
        return getChannelInterface().checkPermission(activity, permission, showRefusedTip);
    }

    //当该权限不影响功能运行时，值为false，表示不显示拒绝提示框
    public static void checkPermissions(Activity activity, String[] permissions, boolean showRefusedTip){
        getChannelInterface().checkPermissions(activity, permissions, showRefusedTip);
    }

    //第三方分享
    public static void share(Activity activity, ShareType shareType, ShareParams shareParams){
        Logger.i("share params: " + shareType.getDesc() + "， " + shareParams.toString());
        activity.runOnUiThread(new Runnable() {
            @Override
            public void run() {
                if (hlShareListener == null){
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
                getChannelInterface().share(activity, shareType, shareParams, hlShareListener);
            }
        });

    }
}
