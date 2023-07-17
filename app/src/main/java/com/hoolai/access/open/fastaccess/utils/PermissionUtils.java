package com.hoolai.access.open.fastaccess.utils;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.provider.Settings;
import android.text.TextUtils;

import com.access.platform.library.AccessFetchMgr;
import com.hoolai.access.open.fastaccess.view.CommonDialog;

import java.lang.reflect.Method;

/**
 * @author: zhengyingbing
 * @desc: 反射调用权限
 * @date: 2022/10/20 16:23
 */
public class PermissionUtils {

    public static final String SHOW_REFUSED_TIP = "showRefusedTip";
    private static final String FRAMEWORK_TYPE = "frameworkType";
    private static final int ANDROID_V4 = 1;
    private static final int ANDROIDX = 2;
    private static final int NO_SUPPORT = 0;
    private static boolean hasInit;


    public static boolean checkPermission(Activity activity, String permission, boolean showRefusedTip){
        Logger.i("该权限" + permission + "显示拒绝提示框：" + showRefusedTip);
        try {
            Logger.i("已接入Android support-V4,开始申请权限");
            Class contextCompat = Class.forName("android.support.v4.content.ContextCompat");
            Method checkSelfPermission = contextCompat.getMethod("checkSelfPermission", Context.class, String.class);
            int permissionCheck = (Integer) checkSelfPermission.invoke(null, activity, permission);
            if (permissionCheck != PackageManager.PERMISSION_GRANTED) {
                //判断是否弹出过该权限，未弹过才进行申请
                if (SPUtils.getInstance().getStatus(permission) && showRefusedTip){
                    showDialog(activity, permission);
                }else{
                    int code = permission.hashCode();
                    Class activityCompat = Class.forName("android.support.v4.app.ActivityCompat");
                    Method requestPermissions = activityCompat.getMethod("requestPermissions", Activity.class, String[].class, int.class);
                    requestPermissions.invoke(null, activity, new String[]{permission}, Math.abs(code));
                    SPUtils.getInstance().setStatus(permission, true);
                }
                return false;
            }
            return true;
        }catch (Exception ignore){
            Logger.i("未接入Android support-V4,开始检测androidx");
            try {
                Class contextCompat = Class.forName("androidx.core.content.ContextCompat");
                Method checkSelfPermission = contextCompat.getMethod("checkSelfPermission", Context.class, String.class);
                int permissionCheck = (Integer) checkSelfPermission.invoke(null, activity.getApplicationContext(), permission);
                if (permissionCheck != PackageManager.PERMISSION_GRANTED) {
                    if (SPUtils.getInstance().getStatus(permission) && showRefusedTip){
                        showDialog(activity, permission);
                    }else{
                        int code = permission.hashCode();
                        Class activityCompat = Class.forName("androidx.core.app.ActivityCompat");
                        Method requestPermissions = activityCompat.getMethod("requestPermissions", Activity.class, String[].class, int.class);
                        requestPermissions.invoke(null, activity, new String[]{permission}, Math.abs(code));
                        SPUtils.getInstance().setStatus(permission, true);
                    }
                    return false;
                }
                return true;
            }catch (Exception e1){
                ToastUtils.toast("未接入权限申请相关库，无法进行权限申请");
                Logger.i("未接入androidx.core相关库，无法进行权限申请\n" + e1.getLocalizedMessage());
                return false;
            }
        }
    }

    /**
     * @param activity
     * @param permissions
     * @param showRefusedTip 表示只申请一次，被拒绝后提示自定义弹框
     */
    public static void checkPermissions(Activity activity, String[] permissions, boolean showRefusedTip){
        if (!hasInit){
            init();
        }
        Logger.i("真正申请的权限：" + permissions.toString());
        if (permissions.length <= 0){
            return;
        }
        for (String permission : permissions){
            if (SPUtils.getInstance().getStatus(permission)){
                if(!checkPermissionGranted(activity, permission) && showRefusedTip){
                    showDialog(activity, permission);
                }else{
                    //TODO 被拒绝且不显示拒绝弹框，用于非必须的权限
                }
            }else{
                //设置该权限
                SPUtils.getInstance().setStatus(permission, true);
            }
        }
        try {
            Logger.i("support-V4申请权限");
            int code = permissions[0].hashCode();
            Class activityCompat = Class.forName("android.support.v4.app.ActivityCompat");
            Method requestPermissions = activityCompat.getMethod("requestPermissions", Activity.class, String[].class, int.class);
            requestPermissions.invoke(null, activity, permissions, Math.abs(code));
        }catch (Exception e){
            Logger.i("androidx申请权限");
            try {
                int code = permissions[0].hashCode();
                Class activityCompat = Class.forName("androidx.core.app.ActivityCompat");
                Method requestPermissions = activityCompat.getMethod("requestPermissions", Activity.class, String[].class, int.class);
                requestPermissions.invoke(null, activity, permissions, Math.abs(code));
            }catch (Exception e1){
                ToastUtils.toast("未接入权限申请相关库，无法进行权限申请");
                e1.printStackTrace();
                Logger.i("未接入androidx.core相关库，无法进行权限申请\n" + e1.getMessage());
            }
        }
    }

    public static void init(){
        hasInit = true;
        try {
            Class.forName("android.support.v4.content.ContextCompat");
            SPUtils.getInstance().setIntValue(FRAMEWORK_TYPE, ANDROID_V4);
        } catch (ClassNotFoundException ignore) {
            try {
                Class.forName("androidx.core.content.ContextCompat");
                SPUtils.getInstance().setIntValue(FRAMEWORK_TYPE, ANDROIDX);
            } catch (ClassNotFoundException ignore2) {
                SPUtils.getInstance().setIntValue(FRAMEWORK_TYPE, NO_SUPPORT);
            }
        }
    }
    private static boolean checkPermissionGranted(Activity activity, String permission){
        try{
            Class contextCompat = Class.forName("android.support.v4.content.ContextCompat");
            Method checkSelfPermission = contextCompat.getMethod("checkSelfPermission", Context.class, String.class);
            int permissionCheck = (Integer) checkSelfPermission.invoke(null, activity, permission);
            // 被拒过且必须授权时进行弹框提醒
            if (permissionCheck != PackageManager.PERMISSION_GRANTED) {
                return false;
            }
        }catch (Exception e){
            try {
                Class contextCompat = Class.forName("androidx.core.content.ContextCompat");
                Method checkSelfPermission = contextCompat.getMethod("checkSelfPermission", Context.class, String.class);
                int permissionCheck = (Integer) checkSelfPermission.invoke(null, activity.getApplicationContext(), permission);
                // 被拒过且必须授权时进行弹框提醒
                if (permissionCheck != PackageManager.PERMISSION_GRANTED) {
                    return false;
                }
            }catch (Exception ignore){

            }
        }
        return true;
    }

    public static void showDialog(Activity activity, String permission){
        String content = AccessFetchMgr.fetchInstance().LocalizationDes("checkPermissionTip");
        if (TextUtils.isEmpty(content)){
            content = "由于您已拒绝%权限，开启该功能需要打开“设置”>“权限管理”进行授权";
        }
        content = content.replace("%", getPermissionName(permission));
        String title = AccessFetchMgr.fetchInstance().LocalizationDes("tip");
        if (TextUtils.isEmpty(title)){
            title = "温馨提示";
        }
        new CommonDialog(activity).setTitle(title)
                .setContent(content)
                .setConfirmClickListener(new CommonDialog.OnConfirmClickListener() {
                    @Override
                    public void confirm() {

                    }
                })
                .setCancelBtnStr("跳转到设置")
                .setCancelClickListener(new CommonDialog.OnCancelClickListener() {
                    @Override
                    public void cancel() {
                        Uri packageURI = Uri.parse("package:" + activity.getPackageName());
                        Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, packageURI);
                        activity.startActivity(intent);
                    }
                })
                .show();
    }

    private static String getPermissionName(String permission){
        switch (permission){
            case Manifest.permission.READ_EXTERNAL_STORAGE:
                return "读写手机存储";
            case Manifest.permission.WRITE_EXTERNAL_STORAGE:
                return "读写手机存储";
            case Manifest.permission.READ_PHONE_STATE:
                return "获取手机状态";
            case Manifest.permission.ACCESS_FINE_LOCATION:
                return "获取位置信息";
            case Manifest.permission.CAMERA:
                return "拍照";
            default:
                return "该功能用到的";
        }
    }

}
