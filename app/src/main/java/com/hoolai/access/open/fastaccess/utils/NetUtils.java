package com.hoolai.access.open.fastaccess.utils;

import android.app.Activity;
import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Build;
import android.telephony.ServiceState;
import android.telephony.SubscriptionManager;
import android.telephony.TelephonyManager;
import android.text.TextUtils;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

public class NetUtils {
    public static final String NETWORK_NONE = "errorNetwork";
    public static final String NETWORK_WIFI = "wifi";
    public static final String NETWORK_UNKNOWN = "unknown";
    public static final String NETWORK_2G = "2G";
    public static final String NETWORK_3G = "3G";
    public static final String NETWORK_4G = "4G";
    public static final String NETWORK_5G = "5G";

    @Deprecated
    public static boolean isWifi(Context context) {
        ConnectivityManager connectivityManager = (ConnectivityManager) context
                .getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo wifiNetworkInfo = connectivityManager
                .getNetworkInfo(ConnectivityManager.TYPE_WIFI);
        if (wifiNetworkInfo.isConnected()) {
            return true;
        }
        return false;
    }

    public static String getNetWorkState(Activity activity) {
        ConnectivityManager manager = (ConnectivityManager) activity.getSystemService(Context.CONNECTIVITY_SERVICE);
        if (null == manager) {
            return NETWORK_NONE;
        }
        NetworkInfo networkInfo = manager.getActiveNetworkInfo();
        if (null == networkInfo || !networkInfo.isAvailable()) {
            return NETWORK_NONE;
        }
        NetworkInfo wifiInfo = manager.getNetworkInfo(ConnectivityManager.TYPE_WIFI);
        if (null != wifiInfo) {
            NetworkInfo.State state = wifiInfo.getState();
            if (null != state) {
                if (state == NetworkInfo.State.CONNECTED || state == NetworkInfo.State.CONNECTING) {
                    return NETWORK_WIFI;
                }
            }
        }
        int networkType = 0;
        if (Build.VERSION.SDK_INT >= 29) {
            NetworkInfo mobileInfo = manager.getNetworkInfo(ConnectivityManager.TYPE_MOBILE);
            if (null != mobileInfo) {
                NetworkInfo.State state = mobileInfo.getState();
                String typeName = mobileInfo.getSubtypeName();
                int subType = networkInfo.getSubtype();
                String subTypeName = networkInfo.getSubtypeName();
                if (null != state) {
                    if (state == NetworkInfo.State.CONNECTED || state == NetworkInfo.State.CONNECTING) {
                        networkType = networkInfo.getSubtype();
                        if (typeName.equalsIgnoreCase("TD-SCDMA") || typeName.equalsIgnoreCase("WCDMA") ||
                                typeName.equalsIgnoreCase("CDMA2000")) {
                            return NETWORK_3G;
                        }
                    }
                }
            }
        } else {
            TelephonyManager telephonyManager = (TelephonyManager) activity.getSystemService(Context.TELEPHONY_SERVICE);
            networkType = telephonyManager.getNetworkType();
        }
        return getNetType(activity, networkType);
    }

    private static String getNetType(Activity activity, int networkType) {
        switch (networkType) {
            case TelephonyManager.NETWORK_TYPE_GPRS:
            case TelephonyManager.NETWORK_TYPE_CDMA:
            case TelephonyManager.NETWORK_TYPE_EDGE:
            case TelephonyManager.NETWORK_TYPE_1xRTT:
            case TelephonyManager.NETWORK_TYPE_IDEN:
                return NETWORK_2G;
            case TelephonyManager.NETWORK_TYPE_EVDO_A:
            case TelephonyManager.NETWORK_TYPE_EVDO_0:
            case TelephonyManager.NETWORK_TYPE_EVDO_B:
            case TelephonyManager.NETWORK_TYPE_EHRPD:
            case TelephonyManager.NETWORK_TYPE_HSPA:
            case TelephonyManager.NETWORK_TYPE_HSDPA:
            case TelephonyManager.NETWORK_TYPE_HSPAP:
            case TelephonyManager.NETWORK_TYPE_HSUPA:
            case TelephonyManager.NETWORK_TYPE_UMTS:
                return NETWORK_3G;
            case TelephonyManager.NETWORK_TYPE_LTE:
                return adjustNetworkType(activity);
            case TelephonyManager.NETWORK_TYPE_NR:
                return NETWORK_5G;
            default:
                return NETWORK_UNKNOWN;
        }
    }

    private static String adjustNetworkType(Activity context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ServiceState ss = null;
            try {
                Class<TelephonyManager> cls = TelephonyManager.class;
                Constructor constructor = cls.getConstructor(Context.class);

                TelephonyManager telephonyManager = (TelephonyManager) constructor.newInstance(context);
                Method method = TelephonyManager.class.getDeclaredMethod("getServiceState");
                method.setAccessible(true);
                Method[] methods = TelephonyManager.class.getDeclaredMethods();
                        for (Method m : methods){
                            Logger.i(m.getName());
                        }
                ss = (ServiceState) method.invoke(telephonyManager);
                if(ss != null && isServiceStateFiveGAvailable(ss.toString())){
                    return NETWORK_5G;
                }
//            int defaultDataSubId = getSubId();
//            TelephonyManager tm = (TelephonyManager) context.getSystemService(Context.TELEPHONY_SERVICE);
//                if (defaultDataSubId == -1) {
//                    if(PermissionUtils.checkPermission(context, "android.permission.READ_PHONE_STATE", false)){
//                        ss = tm.getServiceState();
//                    }
//                }else {
//                    try {
//                        Class<TelephonyManager> cls = TelephonyManager.class;
//                        Method[] methods = TelephonyManager.class.getDeclaredMethods();
//                        for (Method m : methods){
//                            Logger.i(m.getName());
//                        }
//                        Method method = cls.getDeclaredMethod("getServiceStateForSubscriber", new Class[]{int.class});
//                        method.setAccessible(true);
//                        ss = (ServiceState) method.invoke(tm, defaultDataSubId);
//                    }catch (Throwable t){
//                        t.printStackTrace();
//                    }
//                    if(ss == null){
//                        ss = tm.getServiceState();//telephonyManager.getServiceState
//                    }
//                }
//                if(ss != null && isServiceStateFiveGAvailable(ss.toString())){
//                    return NETWORK_5G;
//                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return NETWORK_4G;
    }

    private static int getSubId(){
        int defaultDataSubId = -1;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N){
            defaultDataSubId = SubscriptionManager.getDefaultDataSubscriptionId();
        }
        return defaultDataSubId;
    }

    private static boolean isServiceStateFiveGAvailable(String ss){
        if (!TextUtils.isEmpty(ss) && (ss.contains("nrState=NOT_RESTRICTED") || ss.contains("nrState=CONNECTED"))){
            return true;
        }
        return false;
    }
}
