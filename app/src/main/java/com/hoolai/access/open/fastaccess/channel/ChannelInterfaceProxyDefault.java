package com.hoolai.access.open.fastaccess.channel;

import android.app.Activity;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Color;
import android.os.Bundle;
import android.text.SpannableStringBuilder;
import android.text.TextPaint;
import android.text.style.ClickableSpan;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;

import com.access.platform.library.AccessFetchMgr;
import com.hoolai.access.open.fastaccess.channel.request.EventType;
import com.hoolai.access.open.fastaccess.channel.request.GoodsInfo;
import com.hoolai.access.open.fastaccess.channel.request.PayParams;
import com.hoolai.access.open.fastaccess.channel.request.PlayerInfo;
import com.hoolai.access.open.fastaccess.channel.test.TestActivity;
import com.hoolai.access.open.fastaccess.splash.HLSplashActivity;
import com.hoolai.access.open.fastaccess.utils.AppUtils;
import com.hoolai.access.open.fastaccess.utils.Logger;
import com.hoolai.access.open.fastaccess.utils.ResUtils;
import com.hoolai.access.open.fastaccess.utils.SPUtils;
import com.hoolai.access.open.fastaccess.view.AgreementDialog;
import com.hoolai.access.open.fastaccess.view.WebViewDialog;

import java.lang.reflect.Method;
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
public class ChannelInterfaceProxyDefault implements ChannelInterface{

    private Activity mTopActivity;//最顶层的Activity
    private boolean isShowedSplash;

    public ChannelInterfaceProxyDefault(AbstractChannelInterfaceImpl abstractChannelInterface) {
    }

    @Override
    public void onCreate(Activity activity) {
        HomeKeyReceiver receiver = new HomeKeyReceiver();
        activity.getApplicationContext().registerReceiver(receiver, new IntentFilter(Intent.ACTION_CLOSE_SYSTEM_DIALOGS));
        AppUtils.init(activity.getApplicationContext());
        ResUtils.init(activity.getApplicationContext());
        mTopActivity = activity;
        if (isShowedSplash){
            TestActivity.start(activity, 0);
        }else{
            isShowedSplash = true;
            Intent intent = new Intent(activity, HLSplashActivity.class);
            intent.putExtra(HLSplashActivity.IS_LANDSCAPE, true);
            intent.putExtra(HLSplashActivity.BACKGROUND_COLOR, android.R.color.white);
            activity.startActivityForResult(intent, AbstractChannelInterfaceImpl.SPLASH_REQUEST_CODE);
        }
    }

    @Override
    public void onStart(Activity activity) {
        Logger.i("default.onStart");
        HomeKeyReceiver.stop = false;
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
        HomeKeyReceiver.stop = true;
    }

    @Override
    public void onDestroy(Activity activity) {
        Logger.i("default.onDestroy");
    }

    @Override
    public void onActivityResult(Activity activity, int requestCode, int resultCode, Intent data) {
        Logger.i("default.onActivityResult");
        if (!SPUtils.getInstance().getStatus("showAgreement")){
            Map<String, String> map = new HashMap<>();
            map.put("0", "https://www.baidu.com");
            map.put("1", "https://www.baidu.com");
            map.put("2", "https://www.baidu.com");
            map.put("message", "《用户服务协议0》，欢迎使用重构官网，在您使用前，请认真阅读《用户服务协议》和《隐私政策》，以了解我们的服务...");
            showAgreementDialog(activity, map, new OnAgreementListener() {
                @Override
                public void agree() {
                    SPUtils.getInstance().setStatus("showAgreement", true);
                    TestActivity.start(activity, 0);
                }
            });
        }else{
            TestActivity.start(activity, 0);
        }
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
    public void onBackPressed() {
        Logger.i("default.onBackPressed");
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        Logger.i("default.onRequestPermissionsResult");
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
        TestActivity.start(mTopActivity, 1);
    }

    @Override
    public void logout() {
        Logger.i("default.logout");
        FastSdk.hlAccountListener.onLogout();
    }

    @Override
    public void exit() {
        Logger.i("default.exit");
        FastSdk.hlSystemListener.onCustomExit();
    }

    @Override
    public void pay(PayParams payParams) {
        Logger.i("default.pay:"+payParams.toString());
        TestActivity.start(mTopActivity, 2);
    }

    @Override
    public void report(EventType eventType, PlayerInfo playerInfo) {
        Logger.i("default.report.PlayerInfo:" + playerInfo.toString());
    }

    @Override
    public void onConfigurationChanged(Activity activity, Configuration newConfig, Resources res) {
        Logger.i("default.onConfigurationChanged");
        if (newConfig.fontScale != 1)//非默认值
            getResources(res);
    }

    @Override
    public void getChannelInterface() {

    }

    @Override
    public void checkPermission(Activity activity, String permission) {
        if (activity == null){
            Logger.i("default.checkPermission: Activity can not be null!");
            return;
        }

        try {
            Logger.i("已接入Android support-V4,开始申请权限");
            Class contextCompat = Class.forName("android.support.v4.content.ContextCompat");
            Method checkSelfPermission = contextCompat.getMethod("checkSelfPermission", Context.class, String.class);
            int permissionCheck = (Integer) checkSelfPermission.invoke(null, activity, permission);
            if (permissionCheck != PackageManager.PERMISSION_GRANTED) {
                int code = permission.hashCode();
                Class activityCompat = Class.forName("android.support.v4.app.ActivityCompat");
                Method requestPermissions = activityCompat.getMethod("requestPermissions", Activity.class, String[].class, int.class);
                requestPermissions.invoke(null, activity, new String[]{permission}, code > 0 ? code : -code);
                SPUtils.getInstance().setStatus(permission, true);
            }
        }catch (Exception e){
            Logger.i("未接入Android support-V4,开始检测androidx");
            try {
                Class contextCompat = Class.forName("androidx.core.content.ContextCompat");
                Method checkSelfPermission = contextCompat.getMethod("checkSelfPermission", Context.class, String.class);
                int permissionCheck = (Integer) checkSelfPermission.invoke(null, activity.getApplicationContext(), permission);
                if (permissionCheck != PackageManager.PERMISSION_GRANTED) {
                    int code = permission.hashCode();
                    Class activityCompat = Class.forName("androidx.core.app.ActivityCompat");
                    Method requestPermissions = activityCompat.getMethod("requestPermissions", Activity.class, String[].class, int.class);
                    requestPermissions.invoke(null, activity, new String[]{permission}, code > 0 ? code : -code);
                    SPUtils.getInstance().setStatus(permission, true);
                }
            }catch (Exception e1){
                e1.printStackTrace();
                Logger.i("未接入androidx.core相关库，无法进行权限申请\n" + e1.getMessage());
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
        for (int i=0; i<6; i++){
            GoodsInfo info = new GoodsInfo();
            info.setItemName("商品" + i);
            info.setItemId("item_" + i);
            info.setItemPrice(i + "00");
            list.add(info);
        }
        FastSdk.hlPaymentListener.onQuerySuccess(list);
    }

    @Override
    public void setRpc(String pwd, String host) {

    }

    @Override
    public void setProxy(String pwd, String host, String port) {

    }

    @Override
    public void setOutputLevel() {

    }

    protected static void showAgreementDialog(final Context context, Map<String, String> map,
                                              final OnAgreementListener onAgreementListener) {
        String message = map.get("message");
        //部分应用名带书名号，故只处理第一个逗号之后的内容
        String str0 = message.replace(message.substring(0, message.indexOf("，") + 1), "");
        SpannableStringBuilder ssb = new SpannableStringBuilder();
        ssb.append(message);
        Pattern pattern = Pattern.compile("《(.*?)》");
        Matcher matcher = pattern.matcher(str0);
        try{
            int i = 0;
            while(matcher.find()){
                String url = map.get(String.valueOf(i));
                String str = matcher.group();
                ssb.setSpan(new ClickableSpan() {
                    @Override
                    public void onClick(View widget) {
                        showWebViewDialog(context, str, url);
                    }
                    @Override
                    public void updateDrawState(TextPaint ds) {
                        super.updateDrawState(ds);
                        ds.setColor(Color.parseColor("#1992CF"));
                        ds.setUnderlineText(false);
                        ds.clearShadowLayer();
                    }
                },  message.indexOf(str), message.indexOf(str) + str.length(),0);
                i++;
            }
        }catch (Exception e){
            e.printStackTrace();
        }

        //隐私协议弹框的建造器
        AgreementDialog.Builder builder = new AgreementDialog.Builder(context);
        builder.setMessage(ssb);
        builder.setTitle(AccessFetchMgr.fetchInstance().LocalizationDes("tip"));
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
}
