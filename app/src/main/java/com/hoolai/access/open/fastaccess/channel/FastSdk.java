package com.hoolai.access.open.fastaccess.channel;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.annotation.NonNull;

import com.hoolai.access.open.fastaccess.channel.request.EventType;
import com.hoolai.access.open.fastaccess.channel.request.PayParams;
import com.hoolai.access.open.fastaccess.channel.request.PlayerInfo;
import com.hoolai.access.open.fastaccess.interf.HLAccountListener;
import com.hoolai.access.open.fastaccess.interf.HLPaymentListener;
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
        if (!isUiThread()){
            return;
        }
        if (hlSystemListener == null){
            ToastUtils.toast("请检查代码, 是否实例化初始化接口!");
            return;
        }
        AbsActivityManager.getInstance().popActivity(activity);
        getChannelInterface().onCreate(activity);
        getChannelInterface().setOutputLevel();
    }


    /**
     * 登录账号
     */
    public static void login() {
        if (!isUiThread()){
            return;
        }
        if (hlAccountListener == null){
            ToastUtils.toast("请检查代码, 是否实例化账号回调接口!");
            return;
        }
        if (!ViewUtils.isFastDoubleClick("fastSdkLogin")) {
            getChannelInterface().login();
        }
    }

    /**
     * 注销账号
     */
    public static void logout() {
        if (!isUiThread()){
            return;
        }
        getChannelInterface().logout();
    }

    /**
     * 支付
     * @param activity
     * @param payParams
     */
    public static void pay(Activity activity, PayParams payParams) {
        if (!isUiThread()){
            return;
        }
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
        if (!isUiThread()){
            return;
        }
        getChannelInterface().exit();
    }

    /**
     * 进服、创角、升级
     * @param eventType
     * @param playerInfo
     */
    public static void report(EventType eventType, PlayerInfo playerInfo) {
        if (!isUiThread()){
            return;
        }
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

    public static void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        getChannelInterface().onRequestPermissionsResult(requestCode,permissions,grantResults);
    }

    public static void onApplicationCreate(Application application){
        AbsActivityManager.getInstance().registerActivityListener(application);
        AbstractApplicationImpl.getInstance(application).onApplicationCreate(application);
    }
    public static void attachBaseContext(Application application, Context context){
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
        if (!isUiThread()){
            return;
        }
        Logger.i("设置rpc: pwd" + pwd+",host:"+host);
        getChannelInterface().setRpc(pwd, host);
    }

    public static void setProxy(String pwd, String host, String port){
        if (!isUiThread()){
            return;
        }
        Logger.i("设置代理结果：pwd:" +  pwd+",host:"+host+",port:"+port);
        getChannelInterface().setProxy(pwd, host, port);
    }

    //返回false，表示已经申请过不再申请，此时不执行权限回调方法
    public static boolean checkPermission(Activity activity, String permission){
        //判断是否弹出过该权限，未弹过才进行申请
        if (!SPUtils.getInstance().getStatus(permission)){
            getChannelInterface().checkPermission(activity, permission);
            return true;
        }
        return false;
    }

    // 判断当前线程是否是主线程
    private static boolean isUiThread(){
        if(Looper.getMainLooper().getThread() != Thread.currentThread()){
            Handler handler = new Handler(Looper.getMainLooper());
            handler.post(new Runnable() {
                @Override
                public void run() {
                    ToastUtils.toast("请在主线程中调用该方法");
                    return;
                }
            });
            return false;
        }
        return true;
    }
}
