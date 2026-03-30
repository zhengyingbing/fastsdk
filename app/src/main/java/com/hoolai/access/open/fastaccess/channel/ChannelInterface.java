package com.hoolai.access.open.fastaccess.channel;

import android.app.Activity;
import android.content.Intent;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.MotionEvent;

import com.access.platform.library.model.GameCapabilityType;
import com.access.platform.library.model.SDKPolicyType;
import com.hoolai.access.open.fastaccess.channel.request.AccessActivityDataInfo;
import com.hoolai.access.open.fastaccess.channel.request.AccessActivityType;
import com.hoolai.access.open.fastaccess.channel.request.EventType;
import com.hoolai.access.open.fastaccess.channel.request.PayParams;
import com.hoolai.access.open.fastaccess.channel.request.PlayerInfo;
import com.hoolai.access.open.fastaccess.channel.request.ShareParams;
import com.hoolai.access.open.fastaccess.channel.request.ShareType;
import com.hoolai.access.open.fastaccess.interf.HLShareListener;
import com.hoolai.access.open.fastaccess.zoneserver.HLServerInfo;

import com.hoolai.access.open.fastaccess.share.HLShareContentType;
import com.hoolai.access.open.fastaccess.share.HLShareParams;
import com.hoolai.access.open.fastaccess.share.HLShareType;

import java.util.Map;

/**
 * @author: zhengyingbing
 * @desc: 中间层统一接口类
 * @date: 2021/10/20 17:21
 */
public interface ChannelInterface {

    void copyCfg(boolean cpyCfg,boolean cpyIni);

    void onCreate(Activity activity);

    void onStart(Activity activity);

    void onResume(Activity activity);

    void onRestart(Activity activity);

    void onPause(Activity activity);

    void onStop(Activity activity);

    void onDestroy(Activity activity);

    void onActivityResult(Activity activity, int requestCode, int resultCode, Intent data);

    void onNewIntent(Intent intent);

    void onSaveInstanceState(Bundle outState);

    void onRestoreInstanceState(Bundle bundle);

    void onWindowFocusChanged(boolean hasFocus);

    void onBackPressed();

    void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults);

    boolean dispatchKeyEvent(KeyEvent event);

    boolean dispatchTouchEvent(MotionEvent ev);

    void login();

    void logout();

    void exit();

    void pay(PayParams payParams);

    void report(EventType eventType, PlayerInfo playerInfo);

    void gameDataReport(String action, Map<String, Object> gameInfo);

    void onConfigurationChanged(Activity activity, Configuration newConfig, Resources res);

    void getChannelInterface();

    boolean checkPermission(Activity activity, String permission, boolean showRefusedTip);

    void checkPermissions(Activity activity, String[] permissions, boolean showRefusedTip);

    Resources getResources(Resources res);

    void queryGoodsInfo();

    void setRpc(String pwd, String host);

    void setProxy(int type, String pwd, String host, String port);

    void setOutputLevel();

    default void share(Activity activity, ShareType shareType, ShareParams shareParams,
               HLShareListener shareListener){};

    default void share(ShareType shareType, ShareType.ChildType childType, ShareParams shareParams,
                       HLShareListener shareListener){};

    default void share(HLShareType shareType, HLShareContentType contentType, HLShareParams shareParams, HLShareListener shareListener){};

    void openAccountCenter(Activity activity);

    void openService(Activity activity);

    void accessParticipate(AccessActivityType activityType, AccessActivityDataInfo activityDataType);

    void GameCapability(GameCapabilityType capabilityType);

    void SDKPolicyCapability(SDKPolicyType policyType);

    void StartGame(HLServerInfo policyType);

    void showAd(String placementId);
}
