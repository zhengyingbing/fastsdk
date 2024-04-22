package com.hoolai.access.open.fastaccess.utils;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.text.TextUtils;

import com.access.platform.library.AccessDataMgr;
import com.access.platform.library.AccessFetchMgr;
import com.access.platform.library.model.AdType;
import com.access.platform.library.model.DataType;
import com.access.platform.library.model.notify.CoreDataNotify;
import com.access.platform.library.model.notify.jni.NotifyData;
import com.alibaba.fastjson.JSON;

import java.util.HashMap;
import java.util.Map;

public class AutoRunnerLogger {
    private static volatile AutoRunnerLogger instance;
    private String mVersionName;
    private String mRoleId;
    private String mRoleLevel;
    private String mServerId;
    private String mVip;
    private String mUid;
    private String mChannel;
    private final String mSnid = "200";
    private final String mAppSflyerId = "";
    public static String mGameId = "0";
    public static String mChannelId = "0";
    private String mPackageBelong = "";
    private String mHwAdChannel = "";


    public static AutoRunnerLogger getInstance() {
        if (instance == null) {
            synchronized (AutoRunnerLogger.class) {
                if (instance == null) {
                    instance = new AutoRunnerLogger();
                }
            }
        }
        return instance;
    }
    private final String TAG = "auto_runner_log";

//    public void register(Context context) {
//        AccessDataMgr.dataInstance().Register(AdType.Access, new CoreDataNotify() {
//            @Override
//            public void ReportData(NotifyData notifyData) {
//                try {
//                    Logger.data(TAG, "auto runner log data:" + JSON.toJSONString(notifyData));
//                    if (mChannelId.equals("0") || mGameId.equals("0")) {
//                        Map<String, String> gameData = notifyData.getGameData();
//                        if (gameData != null) {
//                            if (gameData.containsKey("productId")) {
//                                String productId = gameData.get("productId");
//                                if (!TextUtils.isEmpty(productId)) {
//                                    mGameId = productId;
//                                }
//                            }
//
//                            if (gameData.containsKey("channelId")) {
//                                String channelId = gameData.get("channelId");
//                                if (!TextUtils.isEmpty(channelId)) {
//                                    mChannelId = channelId;
//                                }
//                            }
//                        }
//                    }
//                    boolean baseEvent = notifyData.isBaseEvent();
//                    if (baseEvent) {
//                        DataType action = notifyData.getAction();
//                        if (action == DataType.CreateRole) {
//                            track(context, "create_role", notifyData);
//                        } else if (notifyData.getAction() == DataType.LevelUp) {
//                            track(context, "level_up", notifyData);
//                        } else if (notifyData.getAction() == DataType.EnterServer) {
//                            track(context, "enter_server", notifyData);
//                        }
//                    } else {
//                        String extendAction = notifyData.getExtendAction();
//                        track(context, extendAction, notifyData);
//                    }
//                } catch (Exception e) {
//                    Logger.data(TAG, "autoRunner print log exception:" + e.getMessage());
//                }
//            }
//        });
//    }

    public void registerAutoData(Context context, NotifyData notifyData) {
        try {
            Logger.data(TAG, "auto runner log data:" + JSON.toJSONString(notifyData));
            if (mChannelId.equals("0") || mGameId.equals("0")) {
                Map<String, String> gameData = notifyData.getGameData();
                if (gameData != null) {
                    if (gameData.containsKey("productId")) {
                        String productId = gameData.get("productId");
                        if (!TextUtils.isEmpty(productId)) {
                            mGameId = productId;
                        }
                    }

                    if (gameData.containsKey("channelId")) {
                        String channelId = gameData.get("channelId");
                        if (!TextUtils.isEmpty(channelId)) {
                            mChannelId = channelId;
                        }
                    }
                }
            }

            boolean baseEvent = notifyData.isBaseEvent();
            if (baseEvent) {
                DataType action = notifyData.getAction();
                if (action == DataType.CreateRole) {
                    track(context, "create_role", notifyData);
                } else if (notifyData.getAction() == DataType.LevelUp) {
                    track(context, "level_up", notifyData);
                } else if (notifyData.getAction() == DataType.EnterServer) {
                    track(context, "enter_server", notifyData);
                }
            } else {
                String extendAction = notifyData.getExtendAction();
                track(context, extendAction, notifyData);
            }
        } catch (Exception e) {
            Logger.data(TAG, "autoRunner print log exception:" + e.getMessage());
        }
    }

    /**
     * 创角,升级,进服以及扩展点位报送
     */
    public void track(Context context, String eventName, NotifyData notifyData) {
        String package_belong = notifyData.getGameData().get("package_belong");
        if (!TextUtils.isEmpty(package_belong)) {
            mPackageBelong = package_belong;
        }
        String adChannel = notifyData.getAdChannel();
        if (!TextUtils.isEmpty(adChannel)) {
            mChannel = adChannel;
        }

        if (eventName.equals("create_role") || eventName.equals("level_up") || eventName.equals("enter_server")) {
            mRoleId = notifyData.getRoleId();
            String roleLevel = notifyData.getRoleLevel();
            mRoleLevel = TextUtils.isEmpty(roleLevel) ? "" : roleLevel;
            String vip = notifyData.getVip();
            mVip = TextUtils.isEmpty(vip) ? "" : vip;
            mServerId = notifyData.getServerId();
            String roleName = notifyData.getRoleName();
            if (TextUtils.isEmpty(roleName)) {
                roleName = "";
            }
            HashMap<String, Object> map = new HashMap<>();
            map.put(AutoRunnerUserInfo.ROLE_ID, mRoleId);
            map.put(AutoRunnerUserInfo.ZONE_ID, mServerId);
            map.put(AutoRunnerUserInfo.VIP_LEVEL, mVip);
            map.put(AutoRunnerUserInfo.ROLE_LEVEL, mRoleLevel);
            track(context, eventName, map);
        } else {
            //扩展点位报送
            boolean result = notifyData.isResult();
            HashMap<String, Object> fzParams = new HashMap<>();
            if (eventName.equals("start_pay")) {
                String price = notifyData.getPrice();//分
                long money;
                try {
                    money = Long.parseLong(price);
                } catch (Exception e) {
                    money = 0L;
                }
                fzParams.put(AutoRunnerUserInfo.PRICE, money);
                Map<String, Object> payData = getPayData(notifyData);
                fzParams.putAll(payData);
            } else if (eventName.equals("login")) {
                mUid = notifyData.getUserId();
            } else if (eventName.equals("payment")) {
                fzParams.put(AutoRunnerUserInfo.FAIL_REASON, "");
                String currency = notifyData.getCurrency();
                fzParams.put(AutoRunnerUserInfo.CURRENCY, currency);
                String price = notifyData.getPrice();//分
                Long money;
                try {
                    money = Long.parseLong(price);
                } catch (Exception e) {
                    money = 0L;
                }
                fzParams.put(AutoRunnerUserInfo.PRICE, money);
                if (result) {
                    fzParams.put(AutoRunnerUserInfo.PAY_STATUS, "success");
                } else {
                    fzParams.put(AutoRunnerUserInfo.PAY_STATUS, "fail");
                }
                Map<String, String> gameData = notifyData.getGameData();
                String payType = gameData.get("payType");
                if (TextUtils.isEmpty(payType)) {
                    payType = "";
                }
                fzParams.put(AutoRunnerUserInfo.PROVIDER, payType);
                fzParams.put(AutoRunnerUserInfo.TRANSACTIONID, notifyData.getOrderId());
                Map<String, Object> payData = getPayData(notifyData);
                fzParams.putAll(payData);
            } else {
                Map<String, String> gameData = notifyData.getGameData();
                if (eventName.equals("huawei_ad")) {
                    String huaweiAdchanel = gameData.get("huawei_Adchanel");
                    if (!TextUtils.isEmpty(huaweiAdchanel)) {
                        mHwAdChannel = huaweiAdchanel;
                    }
                }
                fzParams.putAll(gameData);
            }
            track(context, eventName, fzParams);
        }
    }

    /**
     * start_pay and payment
     */
    private Map<String, Object> getPayData(NotifyData notifyData) {
        Map<String, Object> map = new HashMap<>();
        map.put(AutoRunnerUserInfo.ROLE_ID, mRoleId);
        map.put(AutoRunnerUserInfo.ROLE_LEVEL, mRoleLevel);
        map.put(AutoRunnerUserInfo.VIP_LEVEL, mVip);
        map.put(AutoRunnerUserInfo.ZONE_ID, mServerId);
        map.put(AutoRunnerUserInfo.ITEM_ID, notifyData.getItemId());
        map.put(AutoRunnerUserInfo.ITEM_NAME, notifyData.getItemName());
        //TODO 无此值传入,待约定
        map.put(AutoRunnerUserInfo.ITEM_COUNT, 1);
        return map;
    }


    /**
     * fangzhou SDK ReportSend
     */
    public void track(Context context, String eventName, Map<String, Object> event) {
        //获取通用属性
        Map<String, String> mInfo = getAttribute(context);
        event.putAll(mInfo);

        Map<String, Object> maps = deleteEmpty(event);

        String string = JSON.toJSONString(maps);
        Logger.data(TAG, "standard_data action:" + eventName + ", values:" + string);
//        Logger.data(TAG, "action:" + eventName + ", values:" + string);

    }

    private Map<String, Object> data = new HashMap<String, Object>();

    private Map<String, Object> deleteEmpty(Map<String, Object> event) {
        data.clear();
        try {
            for (Map.Entry<String, Object> entry : event.entrySet()) {
                String key = entry.getKey();
                Object value = entry.getValue();
                String params = String.valueOf(value);
                if (!params.trim().isEmpty()) {
                    data.put(key, value);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            return event;
        }
        return data;
    }


    /**
     * 获取通用上报属性
     */
    private Map<String, String> getAttribute(Context context) {
        Map<String, String> info = new HashMap<>();
        //通用属性
        String sdkVersion = VersionUtils.getSdkVersion(context);
        if (TextUtils.isEmpty(sdkVersion)) {
            sdkVersion = "1.0";
        }
        info.put(AutoRunnerUserInfo.SDK_VERSION, sdkVersion);//sdk版本
        if (TextUtils.isEmpty(mVersionName)) {
            mVersionName = getVersionName(context);
        }
        info.put(AutoRunnerUserInfo.GAME_VERSION, mVersionName);//游戏版本

        if (!TextUtils.isEmpty(mUid)) {
            info.put(AutoRunnerUserInfo.HOOLAI_ID, mUid + "");
        } else {
            info.put(AutoRunnerUserInfo.HOOLAI_ID, "");
        }
        info.put(AutoRunnerUserInfo.SNID, mSnid);
        info.put(AutoRunnerUserInfo.GAMEID, mGameId);

        String packageName = getPackageName(context);
        info.put(AutoRunnerUserInfo.PACKAGE_NAME, packageName);
        info.put(AutoRunnerUserInfo.CHANNEL, mChannel);

        info.put(AutoRunnerUserInfo.CHANNELID, mChannelId);
        info.put(AutoRunnerUserInfo.APPSFLYER_ID, mAppSflyerId);
        info.put(AutoRunnerUserInfo.PACKAGE_BELONG, mPackageBelong);
        info.put(AutoRunnerUserInfo.HUAWEIADCHANNEL, mHwAdChannel);
        return info;
    }

    private String getPackageName(Context context) {
        PackageManager packageManager = context.getPackageManager();
        PackageInfo packageInfo;
        String packageName = "";
        try {
            packageInfo = packageManager.getPackageInfo(context.getPackageName(), 0);
            packageName = packageInfo.packageName;
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
        }
        return packageName;
    }

    private String getVersionName(Context context) {
        PackageManager packageManager = context.getPackageManager();
        PackageInfo packageInfo;
        String versionName = "";
        try {
            packageInfo = packageManager.getPackageInfo(context.getPackageName(), 0);
            versionName = packageInfo.versionName;
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
        }
        return versionName;
    }


    class AutoRunnerUserInfo {
        //用户属性
        public final static String ROLE_ID = "role_id";
        public final static String ROLE_LEVEL = "role_level";
        public final static String ROLE_NAME = "role_name";
        public final static String VIP_LEVEL = "vip_level";
        public final static String SERVER = "server";
        public final static String ZONE_ID = "zone_id";
        public final static String INSTALL_DATE = "install_date";
        public final static String LAST_LOGIN_DATE = "last_login_date";
        public final static String FIRST_PAY_TIME = "first_pay_time";
        public final static String FIRST_PAY_AMOUNT = "first_pay_amount";
        public final static String FIRST_DAY_PAY = "first_day_pay";
        public final static String TOTAL_PAYMENT = "total_payment";
        public final static String INSTALL_CREATIVE = "install_creative";

        //公用属性
        public final static String SNID = "snid";
        public final static String GAMEID = "gameid";

        public final static String PACKAGE_BELONG = "package_belong";
        public final static String APPSFLYER_ID = "appsflyer_id";

        //通用属性
        public final static String SDK_VERSION = "sdk_version";
        public final static String GAME_VERSION = "game_version";
        public final static String HOOLAI_ID = "hoolai_id";
        public final static String PACKAGE_NAME = "package_name";
        public final static String CHANNEL = "channel";
        public final static String CHANNELID = "channelid";

        //打点事件名称
        public final static String ENTER_SERVER = "enter_server";
        public final static String CREATE_ROLE = "create_role";
        public final static String LEVEL_UP = "level_up";
        public final static String START_PAY = "start_pay";
        public final static String PAYMENT = "payment";

        //pay属性
        public final static String PRICE = "price";
        public final static String ITEM_ID = "item_id";
        public final static String ITEM_NAME = "item_name";
        public final static String ITEM_COUNT = "item_count";
        public final static String CURRENCY = "currency";
        public final static String FAIL_REASON = "fail_reason";
        public final static String PAY_STATUS = "pay_status";
        public final static String PROVIDER = "provider";
        public final static String TRANSACTIONID = "transactionid";
        public final static String HUAWEIADCHANNEL = "huawei_Adchanel";

    }

}
