package com.hoolai.access.demo;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Process;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import com.access.platform.library.model.Announcement;
import com.access.platform.library.model.GameCapabilityType;
import com.access.platform.library.model.SDKPolicyInfo;
import com.access.platform.library.model.SDKPolicyType;
import com.access.platform.library.model.SelectZoneServer;
import com.access.platform.library.model.ServerInfo;
import com.access.platform.library.model.TagInfo;
import com.access.platform.library.model.UserZoneServer;
import com.access.platform.library.model.ZoneInfo;
import com.access.platform.library.model.ZoneServerStatus;
import com.hoolai.access.open.fastaccess.channel.FastSdk;
import com.hoolai.access.open.fastaccess.channel.request.EventType;
import com.hoolai.access.open.fastaccess.channel.request.GoodsInfo;
import com.hoolai.access.open.fastaccess.channel.request.PayParams;
import com.hoolai.access.open.fastaccess.channel.request.PlayerInfo;
import com.hoolai.access.open.fastaccess.channel.request.ZoneServerInfo;
import com.hoolai.access.open.fastaccess.channel.result.InitResult;
import com.hoolai.access.open.fastaccess.channel.result.LoginResult;
import com.hoolai.access.open.fastaccess.interf.HLAccountListener;
import com.hoolai.access.open.fastaccess.interf.HLAdListener;
import com.hoolai.access.open.fastaccess.interf.HLGameListener;
import com.hoolai.access.open.fastaccess.interf.HLPaymentListener;
import com.hoolai.access.open.fastaccess.interf.HLSystemListener;
import com.hoolai.access.open.fastaccess.utils.Logger;
import com.hoolai.access.open.fastaccess.utils.ToastUtils;
import com.hoolai.access.open.fastaccess.view.GameToast;
import com.hoolai.access.open.fastaccess.zoneserver.HLServerInfo;
import com.hoolai.access.open.fastaccess.zoneserver.HLZoneInfo;
import com.hoolai.access.open.fastaccess.zoneserver.ServerListDialog;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.UUID;

/**
 * Hoolai_sdk接入说明
 * 接入文档地址 http://support.hoolai.com/docs/#/android/complete
 */
public class GameActivity extends Activity {
    private final int REQUEST_CODE_SDCARD_READ = 1;

    private TextView contentTv;
    private LoginResult userResponse;
    private boolean isInit;

    private boolean isEnterGame;
    private StringBuffer sb = new StringBuffer();
    private ScrollView scrollView;
    private LinearLayout linearLayout;
    private int gameId = 0;
    private int roleLevel;

    private HLServerInfo hlServerInfo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        View decorView = getWindow().getDecorView();
        int uiOptions = View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN;
        decorView.setSystemUiVisibility(uiOptions);
        setContentView(R.layout.activity_main);

        contentTv = findViewById(R.id.main_tv);
        scrollView = findViewById(R.id.main_scrollview);
        linearLayout = findViewById(R.id.main_linearlayout);
        DisplayMetrics displayMetrics = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getRealMetrics(displayMetrics);
    }

    @Override
    public Resources.Theme getTheme() {
        Resources.Theme theme = super.getTheme();
        theme.applyStyle(android.R.style.Theme_NoTitleBar_Fullscreen, true);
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
        Logger.i("游戏页面onResume");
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
        Logger.i("游戏页面onRestart");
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
        Logger.d("asdasda");
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        FastSdk.onActivityResult(this, requestCode, resultCode, data);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        FastSdk.onRequestPermissionsResult(requestCode, permissions, grantResults);

    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        FastSdk.onConfigurationChanged(this, newConfig, getResources());
        ViewGroup rootView = (ViewGroup) findViewById(android.R.id.content);
        // 清空当前布局
        rootView.removeAllViews();
        // 加载新的布局
        LayoutInflater inflater = LayoutInflater.from(this);
        View newLayout = inflater.inflate(R.layout.activity_main, rootView, false);
        contentTv = newLayout.findViewById(R.id.main_tv);
        scrollView = newLayout.findViewById(R.id.main_scrollview);
        linearLayout = newLayout.findViewById(R.id.main_linearlayout);
        Logger.i("重新创建view...");
        rootView.addView(newLayout);
        refreshView();
        getWindow().onConfigurationChanged(newConfig);
    }

    @Override
    public void onBackPressed() {
//        super.onBackPressed();
        //如果游戏需要捕获返回事件,请在这里做逻辑判断调用FastSdk.onBackPressed();
        FastSdk.exit();
    }

    /**
     * hoolai sdk初始化,必须放到onCreate中,并且在主线程中调用
     */
    public void init(View view) {
        FastSdk.hlSystemListener = new HLSystemListener() {
            @Override
            public void onInitSuccess(InitResult result) {
                gameId = result.getGameId();
                isInit = true;
                if (contentTv != null && !contentTv.getText().toString().contains("登录成功")) {
                    sb.append("初始化成功!初始化结果：\n" + result.toString());
                    refreshView();
                }
                LogUtil.i("Hoolai sdk初始化成功:");
            }

            @Override
            public void onInitFailed(String reason) {
                LogUtil.i("Hoolai sdk初始化失败:" + reason);
                Toast.makeText(GameActivity.this, "初始化失败:" + reason, Toast.LENGTH_SHORT).show();
                //sdk初始化失败
                //注意初始化未成功不得调用sdk任何接口,游戏可在这里做提示或者重新初始化操作

            }

            @Override
            public void onCustomExit() {
                Toast.makeText(GameActivity.this, "弹出游戏的退出界面", Toast.LENGTH_SHORT).show();
                /**
                 * demo 只作为参考，游戏应该根据自己所需逻辑实现
                 * 渠道没有退出二次确认框
                 * 根据需要加二次确认框
                 */
                // 渠道不存在退出界面，如百度移动游戏等，此时需在此处弹出游戏退出确认界面，否则会出现渠道审核不通过情况
                // 游戏实现自己的退出界面 ，实现退出逻辑，请勿直接照搬demo
                // 根据需要加二次确认框
                new AlertDialog.Builder(GameActivity.this)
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
                Process.killProcess(Process.myPid());
            }

            @Override
            public void onUpdate(String data) {

            }
        };
        FastSdk.hlAccountListener = new HLAccountListener() {
            @Override
            public void onRefreshUser(LoginResult result) {
                LogUtil.i("Hoolai refreshUser:" + result.toString());
                Toast.makeText(GameActivity.this, "小号切换成功" + result.getNickName(), Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onLoginSuccess(LoginResult result) {
                GameActivity.this.userResponse = result;
                sb.append("登录成功:" + result.toString());
                refreshView();
            }

            @Override
            public void onLoginFailed(String reason) {
                LogUtil.i("登录失败:" + reason);
                runOnUiThread(() -> {
                    sb.append(reason);
                    refreshView();
                });
            }

            @Override
            public void onLogout(Object... var1) {
                sb.append("已登出");
                refreshView();
            }
        };
        FastSdk.hlPaymentListener = new HLPaymentListener() {
            @Override
            public void onPaySuccess(String result) {
                sb.append("支付成功：" + result);
                refreshView();
            }

            @Override
            public void onPayFailed(String reason) {
                LogUtil.i("支付失败:" + reason);
                sb.append("支付失败：" + reason);
                refreshView();
            }

            @Override
            public void onQuerySuccess(final List<GoodsInfo> list) {
                LogUtil.i("商品信息获取成功:" + list.toString());
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (list.size() == 0) {
                            Toast.makeText(GameActivity.this, "商品信息获取为空", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        //游戏获取到商品信息之后可以展示到游戏商品界面
                        //游戏需要有一套默认的商品信息配置,如果通过此接口获取不到商品信息时使用默认的商品配置

                        //---------------以下是demo代码-----------------------------------------------
                        AlertDialog.Builder builder = new AlertDialog.Builder(GameActivity.this);
                        ListView listView = new ListView(GameActivity.this);
                        listView.setAdapter(new ArrayAdapter(GameActivity.this, R.layout.item_pay, R.id.item_pay_tv, list));
                        listView.setOnItemClickListener((parent, view1, position, id) -> {
                            GoodsInfo payInfo = list.get(position);
                            // 游戏支付时需要传的参数 示例
                            PayParams payParams = new PayParams();
                            payParams.setItemId(payInfo.getItemId());
                            payParams.setItemName(payInfo.getItemName());
                            payParams.setAmount(Integer.parseInt(payInfo.getItemPrice()));
                            payParams.setCount(Integer.valueOf(payInfo.getItemCount()));
                            //扩展信息，回调时原样返回,因为各渠道回调参数限制不一致。回调参数暂时只支持长度50。callBackInfo中不要使用这些符号：“|”、“=”、“+”、“/”。
                            payParams.setCallbackInfo("支付扩展信息,游戏透传参数" + UUID.randomUUID().toString().replace("-", ""));
//                    payParams.addExtendParam("isSupportThirdPayment", "true");//是否支持google之外的三方支付
//                    payParams.addExtendParam("payType", "1");// 1 钱包(默认此类型) 2 点卡,短代类支付,需要通过FastSdk.supportShortterm查询
//                    payParams.addExtendParam("currency", payInfo.getShowTag());//币种
                            FastSdk.pay(payParams);
                        });
                        builder.setView(listView);
                        builder.show();
                    }
                });
            }
        };
        FastSdk.hlGameListener = new HLGameListener() {
            @Override
            public void Announcements(List<Announcement> announcementInfo) {
                int size = announcementInfo.size();
                ToastUtils.showToast("游戏收到打开公告通知 size:" + size, Toast.LENGTH_LONG);
            }

            @Override
            public void ZoneServer(ZoneServerInfo zoneServerInfo) {

                GameActivity.this.runOnUiThread(() -> {
                    Logger.i("=======================我的服务器===========================");
                    List<HLZoneInfo> list = new ArrayList<>();
                    //解析我的服务器
                    List<UserZoneServer> list0 = zoneServerInfo.getUserZoneServers();
                    if (list0 != null && list0.size() > 0) {
                        List<HLServerInfo> userServerList = new ArrayList<>();
                        for (UserZoneServer zoneServer : list0) {
                            Logger.i(toUserZoneServerString(zoneServer));
                            HLServerInfo serverInfo = new HLServerInfo(zoneServer.getServerId(), zoneServer.getServerName());
                            serverInfo.setLevel(zoneServer.getLevel());
                            serverInfo.setRoleId(zoneServer.getRoleId());
                            serverInfo.setRoleName(zoneServer.getRoleName());
                            serverInfo.setZoneId(zoneServer.getZoneId());
                            serverInfo.setZoneName(zoneServer.getZoneName());
                            userServerList.add(serverInfo);
                        }
                        HLZoneInfo userZoneInfo = new HLZoneInfo("-1", "我的服务器", userServerList);
                        list.add(userZoneInfo);
                    }
                    Logger.i("=======================推荐服务器===========================");
                    //解析推荐服务器
                    List<ServerInfo> list1 = zoneServerInfo.getTagServerList();
                    HLZoneInfo userZoneInfo = getHLZoneInfo("-2", "推荐服务器", list1);
                    if (userZoneInfo != null) {
                        list.add(userZoneInfo);
                    }
                    Logger.i("=====================服务器列表=============================");
                    //解析服务器列表
                    List<ZoneInfo> zoneInfos = zoneServerInfo.getZoneInfos();
                    if (zoneInfos != null && zoneInfos.size() > 0) {
                        for (ZoneInfo zoneInfo : zoneInfos) {
                            Logger.i("  --  (zoneId: " + zoneInfo.getZoneId() + ", zoneName: " + zoneInfo.getZoneName()
                                    + ", zoneType: " + zoneInfo.getZoneType().getName() + ")  --");
                            HLZoneInfo info = getHLZoneInfo(zoneInfo.getZoneId(), zoneInfo.getZoneName(), zoneInfo.getServerInfos());
                            if (info != null) {
                                list.add(info);
                            }
                        }
                    }
                    // 弹框显示区服列表
                    ServerListDialog dialog = new ServerListDialog(GameActivity.this, list);
                    dialog.setClickListener(new ServerListDialog.ClickListener() {
                        @Override
                        public void enterGame(HLServerInfo serverInfo) {
                            sb.append("选中了区服：\n" + serverInfo);
                            refreshView();
//                            hlServerInfo = serverInfo;
                            Logger.i("上报进服：" + serverInfo.toString());
                            isEnterGame = true;
                            if (TextUtils.isEmpty(serverInfo.getRoleId())) {
                                serverInfo.setRoleId(null);
                            }
                            if (TextUtils.isEmpty(serverInfo.getRoleName())) {
                                serverInfo.setRoleName(null);
                            }
                            FastSdk.startGame(serverInfo);
                        }
                    });
                    dialog.show();
                });
            }

            @Override
            public void StartGame(SelectZoneServer zs, List<UserZoneServer> list) {
                Logger.i("SelectZoneServer: " + zs.toString());
                CreateRoleDialog dialog = new CreateRoleDialog(GameActivity.this, list, new CreateRoleDialog.ItemClickListener() {
                    @Override
                    public void onItemClick(String id, String name, String level) {
                        hlServerInfo = new HLServerInfo(zs.getServerId(), zs.getServerName());

                        hlServerInfo.setZoneId(zs.getZoneId());
                        hlServerInfo.setZoneName(zs.getZoneName());
                        hlServerInfo.setRoleId(id);
                        hlServerInfo.setRoleName(name);
                        hlServerInfo.setLevel(Integer.parseInt(level));
                        roleLevel = Integer.parseInt(level);
                        Logger.i("上报进服");
                        isEnterGame = true;
                        sendPlayRoleInfo(EventType.EnterServer);

                    }
                });
                dialog.show();
            }

            @Override
            public void Policy(SDKPolicyInfo policyInfo) {
                ToastUtils.showToast("游戏收到打开合规通知跳转浏览器", Toast.LENGTH_LONG);
                String url = policyInfo.getUrl();
                Logger.i("Game start browser:" + url);
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                if (intent.resolveActivity(GameActivity.this.getPackageManager()) != null) {
                    GameActivity.this.startActivity(intent);
                } else {
                    Logger.i("Game start browser error!");
                }
            }

            @Override
            public void Close() {
                ToastUtils.showToast("游戏收到合规关闭通知", Toast.LENGTH_LONG);
            }
        };
        FastSdk.hlAdListener = new HLAdListener() {
            @Override
            public void onAdShowed(String placementId, String adType) {
                ToastUtils.showToast("展示广告回调 placementId:" + placementId + ", adType:" + adType, Toast.LENGTH_LONG);
            }

            @Override
            public void onAdShowFailed(String placementId, String adType, String code, String message) {
                ToastUtils.showToast("展示广告失败回调 placementId:" + placementId + ", adType:" + adType + ", code:" + code + ", message:" + message, Toast.LENGTH_LONG);

            }

            @Override
            public void onAdClosed(String placementId, String adType) {
                ToastUtils.showToast("广告关闭回调 placementId:" + placementId + ", adType:" + adType, Toast.LENGTH_LONG);

            }

            @Override
            public void onUserEarnedReward(String placementId, String rewardType, int rewardAmount) {
                ToastUtils.showToast("广告奖励回调 placementId:" + placementId + ", rewardType:" + rewardType + ",rewardAmount:" + rewardAmount, Toast.LENGTH_LONG);
            }
        };
        FastSdk.onCreate(GameActivity.this);
    }

    //=========================以下是模拟游戏调用,都是必接接口========================================


    /**
     * 登录调用，必接
     *
     * @param view
     */
    public void login(View view) {
        if (isInit) {
            FastSdk.login();
        } else {
            ToastUtils.toast("请初始化完成后操作");
        }
    }

    public void logout(View view) {
        if (isInit) {
            FastSdk.logout();
            if (userResponse != null) {
            } else {
                Toast.makeText(GameActivity.this, "请先登录", Toast.LENGTH_SHORT).show();
            }
        }
    }

    /**
     * 海外版sdk需要通过此接口获取商品信息进行UI展示,商品信息会根据区域自动转化币种
     * 上国内渠道此接口可不接入，海外版必接
     */
    public void getPriceInfo(View view) {
        if (userResponse == null) {
            Toast.makeText(this, "请先登录!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (TextUtils.isEmpty(userResponse.getUid() + "")) {
            Toast.makeText(this, "请先登录!", Toast.LENGTH_SHORT).show();
            return;
        }
        FastSdk.queryGoodsInfo();
    }

    public void pay(View view) {
        if (userResponse == null) {
            Toast.makeText(this, "请先登录!", Toast.LENGTH_SHORT).show();
            return;
        }
        PayDialog dialog = new PayDialog(this, new PayDialog.ItemClickListener() {
            @Override
            public void onItemClick(int amount) {
                Logger.i("支付金额 = " + amount);
                pay(amount);
            }
        });
        dialog.show();

    }

    public void pay1(View v) {
        pay(100);
    }

    public void pay6(View v) {
        pay(600);
    }

    private void pay(int amount) {
        if (userResponse == null) {
            Toast.makeText(this, "请先登录!", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!isEnterGame) {
            Toast.makeText(this, "请先进服!", Toast.LENGTH_SHORT).show();
            return;
        }
        String itemId = "goodId_demo_" + amount;
        if (gameId == 3007) {
            itemId = "qin_gift_" + amount / 100 + "_gn";
        }
        PayParams payParams = new PayParams();
        payParams.setItemId(itemId);//商品，要保证游戏内各个商品唯一（可以不传）
        //ItemName要求：这些特殊符号都不要有: + % # “ & / ? $ ^ *:) \ < > , |。否则会造成某些渠道支付报错如：华为渠道
        payParams.setItemName("钻石");//购买物品名称
        payParams.setAmount(amount);//金额(分)
        payParams.setCount(1);//购买商品数量，例如50元宝，传值50
//        payParams.setCallbackInfo("{\"sid\":\"18583\", \"oid\":\"2615334114762293248\", \"rid\":\"658189921338011648\", \"pid\":\"qin_gift_6_gn\"}");//扩展信息，回调时原样返回,因为各渠道回调参数限制不一致。回调参数暂时只支持长度50。callBackInfo中不要使用这些符号：“|”、“=”、“+”、“/”。
        payParams.setCallbackInfo(System.currentTimeMillis() + "");//扩展信息，回调时原样返回,因为各渠道回调参数限制不一致。回调参数暂时只支持长度50。callBackInfo中不要使用这些符号：“|”、“=”、“+”、“/”。
        payParams.setCurrency("CNY");//国内可不传或CNY
//        payParams.setNotifyUrl("https://sdkhub-test.webapp.163.com/api/v1/test/notify/aebfw63ihmaaaaab");
//        payParams.setNotifyUrl("");
//        Map<String, String> map = new HashMap<>();
//        map.put("key", "");
//        payParams.setOpt(map);
        FastSdk.pay(GameActivity.this, payParams);
        //支付服务端回调地址,请在产品信息里配置。
    }

    public void exit(View view) {
        if (isInit) {
            FastSdk.exit();
        } else {
            ToastUtils.toast("请初始化完成后操作");
        }
    }


    /**
     * 数据上报,必接
     *
     * @param view
     */
    public void createRole(View view) {
        if (userResponse == null) {
            Toast.makeText(this, "请先登录!", Toast.LENGTH_SHORT).show();
            return;
        }
        Logger.i("上报创角");
        sendPlayRoleInfo(EventType.CreateRole);
    }

    public void enterSever(View view) {
        if (userResponse == null) {
            Toast.makeText(this, "请先登录!", Toast.LENGTH_SHORT).show();
            return;
        }
        hlServerInfo = new HLServerInfo("2", "服务器2");
        hlServerInfo.setZoneId("1");
        hlServerInfo.setZoneName("大区1");
        hlServerInfo.setRoleId("1231");
        hlServerInfo.setRoleName("测试用户");
        hlServerInfo.setLevel(Integer.parseInt("100"));
        roleLevel = Integer.parseInt("100");
        Logger.i("上报进服");
        isEnterGame = true;
        sendPlayRoleInfo(EventType.EnterServer);
    }

    public void levelUp(View view) {
        if (userResponse == null) {
            Toast.makeText(this, "请先登录!", Toast.LENGTH_SHORT).show();
            return;
        }
        Logger.i("上报升级");
        roleLevel = roleLevel + 1;
        hlServerInfo.setLevel(roleLevel);
        sendPlayRoleInfo(EventType.LevelUp);
    }

    public void openUserCenter(View view) {
        FastSdk.openAccountCenter(this);
    }

    public void openService(View view) {
        FastSdk.openService(this);
    }

    private void sendPlayRoleInfo(EventType eventType) {
        if (hlServerInfo == null) {
            ToastUtils.toast("请先设置区服及角色信息");
            return;
        }
        PlayerInfo playerInfo = new PlayerInfo();
        playerInfo.setRoleId(hlServerInfo.getRoleId());//角色唯一标识id
        playerInfo.setRoleName(hlServerInfo.getRoleName());
        playerInfo.setRoleLevel(hlServerInfo.getLevel() + "");
        playerInfo.setZoneId(hlServerInfo.getZoneId());
        playerInfo.setZoneName(hlServerInfo.getZoneName());
        playerInfo.setServerId(hlServerInfo.getServerId());
        playerInfo.setServerName(hlServerInfo.getServerName());
        playerInfo.setBalance("66");
        playerInfo.setVip("1");
        playerInfo.setPartyName("帮派名称");
        playerInfo.setClassField("aaaa");
        playerInfo.setExtendAction("aaaatest");
        playerInfo.setRoleCreateTime(System.currentTimeMillis() + "");
        playerInfo.addExtra("a", 1);
        playerInfo.addExtra("b", 2.0);
        playerInfo.addExtra("c", "3");

//        playerInfo.setExtra("a:arm,b:bom");//扩展信息,格式:key:value,key:value
        playerInfo.setPhylum("1");
        //对于sdk海外版自定义事件报送，需要在传ACTION的时候做如下处理，中文版可以忽略
        //userExtData.put(UserExtDataKeys.ACTION, "oversea_custom");
        //userExtData.put(UserExtDataKeys.CUSTOM_KEY,"海外版自定义事件名称");
        sb.append(eventType.getDesc() + "：\n" + playerInfo);
        refreshView();
        FastSdk.report(eventType, playerInfo);
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_BACK) {

        }
        return super.onKeyDown(keyCode, event);
    }

    private void refreshView() {
        sb.append("\n");
        if (contentTv != null) {
            contentTv.setText(sb);
        }
        Handler mHandler = new Handler();
        mHandler.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (scrollView == null || linearLayout == null) {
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

    public void customInfo(View view) {
        sendPlayRoleInfo(EventType.CustomerAction);
        sendAdEvent(0.0015);
        sendAdEvent(-0.0015);
        sendAdEvent(100.0015);
    }

    public void policy(View view) {
        List<String> list = new ArrayList<>();
        list.add("隐私合规");
        list.add("用户协议");
        list.add("儿童保护");
        list.add("三方协议");
        AlertDialog.Builder builder = new AlertDialog.Builder(GameActivity.this);
        ListView listView = new ListView(GameActivity.this);
        listView.setAdapter(new ArrayAdapter(GameActivity.this, R.layout.item_pay, R.id.item_pay_tv, list));
        // 先创建对话框
        AlertDialog alertDialog = builder.setView(listView).create();
        listView.setOnItemClickListener((parent, view1, position, id) -> {
            if (FastSdk.supportPolicy()) {
                switch (position) {
                    case 0:
                        FastSdk.sdkPolicyCapability(SDKPolicyType.SP_PRIVACY);
                        break;
                    case 1:
                        FastSdk.sdkPolicyCapability(SDKPolicyType.SP_USER);
                        break;
                    case 2:
                        FastSdk.sdkPolicyCapability(SDKPolicyType.SP_CHILD);
                        break;
                    case 3:
                        FastSdk.sdkPolicyCapability(SDKPolicyType.SP_THIRD);
                        break;
                }
            }
            // 点击后关闭对话框
            if (alertDialog != null && alertDialog.isShowing()) {
                alertDialog.dismiss();
            }
        });
        alertDialog.show();
    }

    public void capability(View view) {
        if (FastSdk.supportAnnouncement()) {
            FastSdk.gameCapability(GameCapabilityType.G_ANNOUNCEMENT);
        }
    }

    public void zoneserver(View view) {
        if (FastSdk.supportGameCapability()) {
        }
        FastSdk.gameCapability(GameCapabilityType.G_ZONESERVERLIST);
    }

    private HLZoneInfo getHLZoneInfo(String zoneId, String zoneName, List<ServerInfo> list1) {
        if (list1 != null && list1.size() > 0) {
            List<HLServerInfo> userServerList = new ArrayList<>();
            for (ServerInfo serverInfo : list1) {
                Logger.i(toServerInfoString(serverInfo));
                HLServerInfo info = new HLServerInfo(serverInfo.getServerId(), serverInfo.getServerName());
                info.setLevel(-1);
                info.setRoleId("");
                info.setRoleName("");
                info.setServerId(serverInfo.getServerId());
                info.setServerName(serverInfo.getServerName());
                info.setServerStatus(serverInfo.getStatus().name());
                if (serverInfo.getTags() != null && serverInfo.getTags().size() > 0) {
                    info.setServerTag(serverInfo.getTags().get(0).getTagName());
                }
                info.setMaintain(serverInfo.getStatus() == ZoneServerStatus.ZS_MAINTAIN);
                info.setZoneId(zoneId);
                info.setZoneName(zoneName);
                userServerList.add(info);
            }
            return new HLZoneInfo(zoneId, zoneName, userServerList);
        }
        return null;
    }

    public String toServerInfoString(ServerInfo serverInfo) {
        List<TagInfo> tagInfoList = serverInfo.getTags();
        StringBuilder sb = new StringBuilder();
        for (TagInfo info : tagInfoList) {
            sb.append(info.getTagName()).append("，");
        }
        return "ServerInfo{" +
                "zoneId='" + serverInfo.getZoneId() + '\'' +
                ", zoneName='" + serverInfo.getZoneName() + '\'' +
                ", serverId='" + serverInfo.getServerId() + '\'' +
                ", serverName='" + serverInfo.getServerName() + '\'' +
                ", serverType=" + serverInfo.getServerType().getName() +
                ", status=" + serverInfo.getStatus() +
                ", url='" + serverInfo.getUrl() + '\'' +
                ", tags=" + sb.toString() +
                ", optInfo=" + serverInfo.getOptInfo() +
                '}';
    }

    public String toUserZoneServerString(UserZoneServer serverInfo) {
        return "ZoneServer{" +
                "zoneId='" + serverInfo.getZoneId() + '\'' +
                ", zoneName='" + serverInfo.getZoneName() + '\'' +
                ", serverId='" + serverInfo.getServerId() + '\'' +
                ", serverName='" + serverInfo.getServerName() + '\'' +
                ", roleId=" + serverInfo.getRoleId() +
                ", roleName=" + serverInfo.getRoleName() +
                ", level='" + serverInfo.getLevel() + '\'' +
                '}';
    }

    private String text = "游戏吐司测试";
    private int textIndex = 0;

    public void gameToast(View v) {
        if (textIndex < 5) {
            textIndex += 1;
            text = text + text;
        } else {
            textIndex = 0;
            text = "游戏吐司测试";
        }
        Random random = new Random();
        int red = random.nextInt(256);
        int green = random.nextInt(256);
        int blue = random.nextInt(256);

//        Toast.makeText(this, text, Toast.LENGTH_LONG).show();
        GameToast.show(this, text, Color.parseColor("#333333"));
//        GameToast.showLong(this, text, Color.rgb(red, green, blue));
//        GameToast.showLong(this, text);
    }


    private void sendAdEvent(double revenue) {
        PlayerInfo playerInfo = new PlayerInfo();
        playerInfo.setExtendAction("adRevenue");
        //https://developers.google.com/admob/android/reference/com/google/android/gms/ads/AdValue#public-long-getvaluemicros
        playerInfo.addExtra("revenue", revenue);// Double 收益金额 必传 注意Admob广告一般 adValue一般提供的price是微分，要除以 1000000价格传入，注意该值币种必须为USD类型
        playerInfo.addExtra("ironsource", "Admob");// String 广告变现来源 必传
        playerInfo.addExtra("adUnit", "adVauleKey");// String 广告单元 可选
        playerInfo.addExtra("adType", "Banner");// String 广告类型，比如"Banner"（可选）
        playerInfo.addExtra("place", "关卡结束");// String  场景，比如关卡结束（可选）

        sb.append("adRevenue" + "：\n" + playerInfo);
        refreshView();
        FastSdk.report(EventType.CustomerAction, playerInfo);
    }

}