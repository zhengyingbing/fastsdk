package com.hoolai.access.demo;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.hoolai.access.open.fastaccess.channel.FastSdk;
import com.hoolai.access.open.fastaccess.channel.request.EventType;
import com.hoolai.access.open.fastaccess.channel.request.GoodsInfo;
import com.hoolai.access.open.fastaccess.channel.request.PayParams;
import com.hoolai.access.open.fastaccess.channel.request.PlayerInfo;
import com.hoolai.access.open.fastaccess.channel.result.InitResult;
import com.hoolai.access.open.fastaccess.channel.result.LoginResult;
import com.hoolai.access.open.fastaccess.interf.HLAccountListener;
import com.hoolai.access.open.fastaccess.interf.HLPaymentListener;
import com.hoolai.access.open.fastaccess.interf.HLShareListener;
import com.hoolai.access.open.fastaccess.interf.HLSystemListener;
import com.hoolai.access.open.fastaccess.utils.Logger;
import com.hoolai.access.open.fastaccess.utils.ToastUtils;
import com.hoolai.access.open.fastaccess.utils.VersionUtils;
import com.hoolai.access.open.fastaccess.view.LoadingManager;

import java.util.List;

public class MainActivity extends Activity {
    private boolean isInit, isLogin;
    private TextView textview;
    private Button initBtn;
    private ScrollView scrollView;
    private LinearLayout linearLayout;

    private String str = "";

    private int height;
    private int width;
    private EditText etIP, etPort;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        hideStatusNavigationBar();
        setContentView(R.layout.activity_main);
        textview = findViewById(R.id.textview);
        initBtn = findViewById(R.id.initBtn);
        scrollView = findViewById(R.id.main_scrollview);
        linearLayout = findViewById(R.id.main_linearlayout);
        etIP = findViewById(R.id.ip_et);
        etPort = findViewById(R.id.port_et);

        DisplayMetrics displayMetrics = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getRealMetrics(displayMetrics);
        this.width = displayMetrics.widthPixels;
        this.height = displayMetrics.heightPixels;
        initSdk();
    }

    private void initSdk(){
        setText("调用初始化");
        String ip = etIP.getText().toString();
        String port = etPort.getText().toString();
        if (!TextUtils.isEmpty(ip) && !TextUtils.isEmpty(port)){

            FastSdk.setProxy("123456", ip, port);
        }
        Logger.i("版本号：--------------" + VersionUtils.getSdkVersion(this));
        //声明系统回调（初始化，退出，版本升级）监听
        FastSdk.hlSystemListener = new HLSystemListener() {
            @Override
            public void onInitSuccess(InitResult initResult) {
//                boolean hasAgreePermission = FastSdk.checkPermission(MainActivity.this,
//                        Manifest.permission.WRITE_EXTERNAL_STORAGE, false);
//                if (hasAgreePermission){
//                    //处理游戏下一步逻辑，如果该权限不会卡游戏，就在条件外面处理游戏逻辑
//                }

                isInit = true;
                Logger.data("fastsdkdemo","初始化成功");
                setText("    >>初始化成功");
                //FastSdk.checkPermission再次执行时会弹拒绝提示框

            }

            @Override
            public void onInitFailed(String reason) {
                Logger.data("fastsdkdemo","初始化失败:"+reason);
                setText("    >>初始化失败");
                initBtn.setVisibility(View.VISIBLE);
            }

            @Override
            public void onCustomExit() {
                Logger.data("fastsdkdemo","弹出游戏的退出界面");
                setText("    >>弹出游戏的退出界面");
                new AlertDialog.Builder(MainActivity.this)
                        .setTitle("游戏退出弹窗")
                        .setMessage("我是游戏的弹窗界面哦")
                        .setNegativeButton("取消", null)
                        .setPositiveButton("确定", (dialog, which) -> onExitSuccess(""))
                        .setCancelable(false).show();
            }

            @Override
            public void onExitSuccess(String result) {
                //当前渠道如果有退出界面，触发该回调
                //处理退出逻辑，
                moveTaskToBack(true);
                finish();
                //建议游戏按照下面代码逻辑，退出程序兼容性最好，否则可能会造成oppop、vivo等渠道退出不彻底，导致再次点击启动应用黑屏。
                Intent intent = new Intent(Intent.ACTION_MAIN);
                intent.addCategory(Intent.CATEGORY_HOME);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);
                android.os.Process.killProcess(android.os.Process.myPid());
            }

            @Override
            public void onUpdate(String data) {
                Logger.data("fastsdkdemo","升级：" + data);
            }
        };
        //声明账号回调监听
        FastSdk.hlAccountListener = new HLAccountListener() {
            @Override
            public void onRefreshUser(LoginResult result) {
                //没有小号可忽略
            }

            @Override
            public void onLoginSuccess(LoginResult result) {
                Logger.data("fastsdkdemo","登录成功：" + result);
                setText("    >>登录成功：" + result.toString() + "");
                isLogin = true;
                FastSdk.report(EventType.CreateRole, getPlayerInfo());
                setText("创角报送");
                setText("    >>创角报送成功：" + getPlayerInfo().toString());
                FastSdk.report(EventType.EnterServer, getPlayerInfo());
                setText("进服报送");
                setText("    >>进服报送成功：" + getPlayerInfo().toString());
                FastSdk.report(EventType.LevelUp, getPlayerInfo());
                setText("升级报送");
                setText("    >>升级报送成功：" + getPlayerInfo().toString());
            }

            @Override
            public void onLoginFailed(String reason) {
                Logger.data("fastsdkdemo","登录失败:" + reason);
                setText("    >>登录失败");
            }

            @Override
            public void onLogout(Object... var1) {
                Logger.data("fastsdkdemo","已登出");
                setText("    >>已登出");
                isLogin = false;
            }
        };
        FastSdk.hlPaymentListener = new HLPaymentListener() {
            @Override
            public void onPaySuccess(String result) {
                Logger.data("fastsdkdemo","支付成功 " + result);
                setText("    >>支付成功");
            }

            @Override
            public void onPayFailed(String reason) {
                Logger.data("fastsdkdemo","支付失败:" + reason);
                setText("    >>支付失败");
            }

            @Override
            public void onQuerySuccess(List<GoodsInfo> list) {
                Logger.data("fastsdkdemo","商品信息获取成功:" + list.toString());
                ProductUtils.showProducts(MainActivity.this, list);
                setText("    >>商品信息获取成功");
            }
        };
        FastSdk.hlShareListener = new HLShareListener() {
            @Override
            public void onShareSuccess() {

            }

            @Override
            public void onShareFailed(String reason) {

            }
        };
        FastSdk.onCreate(MainActivity.this);
    }
    private void hideStatusBar(){
        Window window = getWindow();
        window.setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
        window.getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN |
                View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
        WindowManager.LayoutParams lp = window.getAttributes();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P){
            lp.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
        }
        window.setAttributes(lp);
    }
    @Override
    public Resources.Theme getTheme() {
        Resources.Theme theme = super.getTheme();
        theme.applyStyle(android.R.style.Theme_Translucent_NoTitleBar_Fullscreen, true);
        return theme;
    }
    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        FastSdk.onSaveInstanceState(outState);
    }

    @Override
    protected void onStart() {
        super.onStart();
        FastSdk.onStart(this);
    }

    @Override
    protected void onResume() {
        Logger.data("fastsdkdemo","游戏页面onResume");
        super.onResume();
        FastSdk.onResume(this);
    }

    @Override
    protected void onStop() {
        super.onStop();
        FastSdk.onStop(this);
    }

    @Override
    protected void onPause() {
        super.onPause();
        FastSdk.onPause(this);
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        Logger.data("fastsdkdemo","游戏页面onRestart");
        FastSdk.onRestart(this);
    }


    @Override
    protected void onDestroy() {
        super.onDestroy();
        FastSdk.onDestroy(this);
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        FastSdk.onNewIntent(intent);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        FastSdk.onActivityResult(this, requestCode, resultCode, data);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        FastSdk.onRequestPermissionsResult(requestCode, permissions, grantResults);
        String permission = Manifest.permission.WRITE_EXTERNAL_STORAGE;
        if (requestCode == permission.hashCode()){
            if (grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Logger.i("您授权了权限");
                //处理游戏下一步逻辑，如果该权限不会卡游戏，就在条件外面处理游戏逻辑
//                FastSdk.login();
            }else{
                Logger.i("您拒绝了权限");
            }
        }
    }

//    @Override
//    public Resources.Theme getTheme() {
//        Resources.Theme theme = super.getTheme();
//        theme.applyStyle(android.R.style.Theme_Translucent_NoTitleBar_Fullscreen, true);
//        return theme;
//    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        FastSdk.onConfigurationChanged(this, newConfig, getResources());
        ViewGroup.LayoutParams layoutParams = getWindow().getDecorView().getLayoutParams();
        if (layoutParams.width >= layoutParams.height){
            layoutParams.width = width;
            layoutParams.height = height;
        }else{
            layoutParams.width = height;
            layoutParams.height = width;
        }
    }

    @Override
    public void onBackPressed() {
        setText("调用返回");
        FastSdk.exit();
    }

    public void init(View v){

        initSdk();
    }

    public void login(View v){
        if (isInit){
//            if (FastSdk.checkPermission(this, Manifest.permission.CAMERA)){
//
//            }
            setText("调用登录");
            FastSdk.login();
        }else{
            ToastUtils.toast("请先初始化请先初始化请先初始化请先初始化请先初始化");
        }
    }

    public void createRole(View v){
        if (isLogin){
            setText("创角报送");
            setText("    >>创角报送成功：" + getPlayerInfo().toString());
            FastSdk.report(EventType.CreateRole, getPlayerInfo());
        }else{
            ToastUtils.toast("请先登录");
        }
    }

    public void enterSever(View v){
        if (isLogin){
            setText("进服报送");
            setText("    >>进服报送成功：" + getPlayerInfo().toString());
            FastSdk.report(EventType.EnterServer, getPlayerInfo());
        }else{
            ToastUtils.toast("请先登录");
        }
    }

    public void levelUp(View v){
        if (isLogin){
            setText("升级报送");
            setText("    >>升级报送成功：" + getPlayerInfo().toString());
            FastSdk.report(EventType.LevelUp, getPlayerInfo());
        }else{
            ToastUtils.toast("请先登录");
        }
    }

    public void customTrack(View v){
        if (isInit){
            setText("自定义报送：...");
            FastSdk.report(EventType.CustomerAction, getPlayerInfo());
        }else{
            ToastUtils.toast("请先初始化");
        }
    }

    public void logout(View v){
        if (isLogin){
            setText("调用登出");
            FastSdk.logout();
        }else{
            ToastUtils.toast("请先登录");
        }
    }

    public void getPriceInfo(View v){
        if (isLogin){
            setText("查询商品");
            FastSdk.queryGoodsInfo();
        }else{
            ToastUtils.toast("请先登录");
        }
    }

    public void doPay(View v){
        if (isLogin){
            int amount = 1;//单位：分
            setText("调用支付");
            FastSdk.pay(this, getPayParams(amount));
        }else{
            ToastUtils.toast("请先登录");
        }
    }

    public void onExit(View v){
        setText("调用退出");
        FastSdk.exit();
    }

    private PlayerInfo getPlayerInfo(){
        PlayerInfo playerInfo = new PlayerInfo();
        playerInfo.setRoleId("1235761");//角色唯一标识id
        playerInfo.setRoleName("昵称2");
        playerInfo.setRoleLevel("11");
        playerInfo.setZoneId("100");
        playerInfo.setZoneName("华东大区");
        playerInfo.setServerId("100");
        playerInfo.setServerName("大唐战机");
        playerInfo.setBalance("66");
        playerInfo.setVip("1");
        playerInfo.setPartyName("帮派名称");
        playerInfo.setClassField("aaaa");
        playerInfo.setExtendAction("aaaatest");
        playerInfo.setExtra("a:arm,b:bom");//扩展信息,格式:key:value,key:value
        playerInfo.setPhylum("1");
        return playerInfo;
    }

    private PayParams getPayParams(int amount){
        PayParams payParams = new PayParams();
        payParams.setItemId("aaa.bbb.cc");//商品，要保证游戏内各个商品唯一（可以不传）
        //ItemName要求：这些特殊符号都不要有: + % # “ & / ? $ ^ *:) \ < > , |。否则会造成某些渠道支付报错如：华为渠道
        payParams.setItemName("钻石");//购买物品名称
        payParams.setAmount(amount);//金额(分)
        payParams.setCount(1);//购买商品数量，例如50元宝，传值50
        payParams.setCallbackInfo("callbackInfo");//扩展信息，回调时原样返回,因为各渠道回调参数限制不一致。回调参数暂时只支持长度50。callBackInfo中不要使用这些符号：“|”、“=”、“+”、“/”。
        payParams.setCurrency("CNY");//国内可不传或CNY
        return payParams;
    }

    public void show(View v){
        LoadingManager.show(this, "飞行中...");
    }

    public void hide(View v){
        LoadingManager.hide();
    }

    //隐身导航栏
    private void hideStatusNavigationBar() {
        if (Build.VERSION.SDK_INT >= 19) {
            View decorView = getWindow().getDecorView();
            int uiOptions = View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                    | View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN;
            decorView.setSystemUiVisibility(uiOptions);
        }
    }

    private void setText(String temp){
        str = str + temp + "\n";
        textview.setText(str);
        Handler mHandler = new Handler();
        mHandler.postDelayed(new Runnable() {
            public void run() {
                if (scrollView== null || linearLayout == null) {
                    return;
                }
                //end要显示的位置，可以根据自己的需要来计算
                int end = (linearLayout.getMeasuredHeight() - scrollView.getHeight());
                if (end < 0) {
                    end = 0;
                }
                scrollView.scrollTo(0, end);
            }
        }, 500);//延迟500ms启动
    }
}