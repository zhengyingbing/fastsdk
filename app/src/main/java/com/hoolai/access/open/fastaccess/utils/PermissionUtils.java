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
import java.util.Arrays;
import java.util.concurrent.CopyOnWriteArraySet;

/**
 * @author: zhengyingbing
 * @desc: 反射调用权限
 * @date: 2022/10/20 16:23
 */
public class PermissionUtils {

    public static final String SHOW_REFUSED_TIP = "showRefusedTip";
    private static CopyOnWriteArraySet<String> permissionList = new CopyOnWriteArraySet<>();

    private static boolean isShowDialog;
    /**
     * 单个权限申请，当同时调用两次或多次时，确保只有第一次生效，其余的申请被拦截
     * @param activity
     * @param permission
     * @param showRefusedTip
     * @return
     */
    public static synchronized boolean checkPermission(Activity activity, String permission, boolean showRefusedTip){
        Logger.i("name：" + permission + ", show dialog：" + showRefusedTip);
        //1.检测该权限是否已被允许
        if (!checkPermissionGranted(activity, permission)){
            //2.判断是否申请过该权限
            if (SPUtils.getInstance().getStatus(permission)){
                //3.判断打开本次游戏后是否申请过
                if (!permissionList.contains(permission) && showRefusedTip && !isShowDialog) {
                    showDialog(activity, permission);
                }
            }else{
                permissionList.add(permission);
                SPUtils.getInstance().setStatus(permission, true);
                requestPermissions(activity, new String[]{permission});
            }
        }
        return true;
    }

    /**
     * 移除已申请的权限缓存，避免其他sdk申请时被拦截
     * @param permission
     */
    public static void removePermission(String permission) {
        permissionList.remove(permission);
    }

    /**
     * @param activity
     * @param permissions
     * @param showRefusedTip 表示只申请一次，被拒绝后提示自定义弹框
     */
    public static synchronized void checkPermissions(Activity activity, String[] permissions, boolean showRefusedTip){
        Logger.i("real check permissions: " + Arrays.toString(permissions));
        if (permissions.length <= 0){
            return;
        }
        for (String permission : permissions){
            if(!checkPermissionGranted(activity, permission)){
                if (SPUtils.getInstance().getStatus(permission)){
                    if (!permissionList.contains(permission) && showRefusedTip && !isShowDialog) {
                        showDialog(activity, permission);
                    }
                }else{
                    permissionList.add(permission);
                    SPUtils.getInstance().setStatus(permission, true);
                    requestPermissions(activity, new String[]{permission});
                }
            }
        }
    }

    /**
     * 批量权限申请
     * @param activity
     * @param permissions
     */
    private static void requestPermissions(Activity activity, String[] permissions){
        try {
            Logger.i("support-V4");
            int code = permissions[0].hashCode();
            Class<?> activityCompat = Class.forName("android.support.v4.app.ActivityCompat");
            Method requestPermissions = activityCompat.getMethod("requestPermissions", Activity.class, String[].class, int.class);
            requestPermissions.invoke(null, activity, permissions, Math.abs(code));
        }catch (Exception e){
            Logger.i("androidx");
            try {
                int code = permissions[0].hashCode();
                Class<?> activityCompat = Class.forName("androidx.core.app.ActivityCompat");
                Method requestPermissions = activityCompat.getMethod("requestPermissions", Activity.class, String[].class, int.class);
                requestPermissions.invoke(null, activity, permissions, Math.abs(code));
            }catch (Exception e1){
                ToastUtils.toast("未接入权限申请相关库，无法进行权限申请");
                e1.printStackTrace();
                Logger.i("未接入androidx.core相关库，无法进行权限申请\n" + e1.getMessage());
            }
        }
    }
    /**
     * 检测权限是否已被授予
     * @param activity
     * @param permission
     * @return
     */
    private static boolean checkPermissionGranted(Activity activity, String permission){
        try{
            Class<?> contextCompat = Class.forName("android.support.v4.content.ContextCompat");
            Method checkSelfPermission = contextCompat.getMethod("checkSelfPermission", Context.class, String.class);
            int permissionCheck = (Integer) checkSelfPermission.invoke(null, activity, permission);
            // 被拒过且必须授权时进行弹框提醒
            return permissionCheck == PackageManager.PERMISSION_GRANTED;
        }catch (Exception e){
            try {
                Class<?> contextCompat = Class.forName("androidx.core.content.ContextCompat");
                Method checkSelfPermission = contextCompat.getMethod("checkSelfPermission", Context.class, String.class);
                int permissionCheck = (Integer) checkSelfPermission.invoke(null, activity.getApplicationContext(), permission);
                // 被拒过且必须授权时进行弹框提醒
                return permissionCheck == PackageManager.PERMISSION_GRANTED;
            }catch (Exception ignore){

            }
        }
        return false;
    }

    /**
     * 自定义弹框提示
     * @param activity
     * @param permission
     */
    public static void showDialog(Activity activity, String permission){
        isShowDialog = true;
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
                        isShowDialog = false;
                        removePermission(permission);
                    }
                })
                .setCancelBtnStr("跳转到设置")
                .setCancelClickListener(new CommonDialog.OnCancelClickListener() {
                    @Override
                    public void cancel() {
                        isShowDialog = false;
                        Uri packageUri = Uri.parse("package:" + activity.getPackageName());
                        Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, packageUri);
                        if(intent.resolveActivity(activity.getPackageManager()) != null){
                            activity.startActivity(intent);
                        }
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
