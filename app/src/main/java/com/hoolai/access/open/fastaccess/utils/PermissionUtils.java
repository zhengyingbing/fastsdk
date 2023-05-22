package com.hoolai.access.open.fastaccess.utils;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.pm.PackageManager;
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

    public static void checkPermissions(Activity activity, String[] permissions, boolean showRefusedTip){
        String[] temp = new String[permissions.length];
        int index = 0;
        for (String permission : permissions){
            if (SPUtils.getInstance().getStatus(permission)){
                temp = new String[temp.length - 1];
                try{
                    Class contextCompat = Class.forName("android.support.v4.content.ContextCompat");
                    Method checkSelfPermission = contextCompat.getMethod("checkSelfPermission", Context.class, String.class);
                    int permissionCheck = (Integer) checkSelfPermission.invoke(null, activity, permission);
                    // 被拒过且必须授权时进行弹框提醒
                    if (permissionCheck != PackageManager.PERMISSION_GRANTED && showRefusedTip) {
                        showDialog(activity, permission);
                    }
                }catch (Exception e){
                    try {
                        Class contextCompat = Class.forName("androidx.core.content.ContextCompat");
                        Method checkSelfPermission = contextCompat.getMethod("checkSelfPermission", Context.class, String.class);
                        int permissionCheck = (Integer) checkSelfPermission.invoke(null, activity.getApplicationContext(), permission);
                        // 被拒过且必须授权时进行弹框提醒
                        if (permissionCheck != PackageManager.PERMISSION_GRANTED && showRefusedTip) {
                            showDialog(activity, permission);
                        }
                    }catch (Exception ignore){

                    }
                }
            }else{
                temp[index] = permission;
                index++;
                SPUtils.getInstance().setStatus(permission, true);
            }
        }

        if (temp.length <= 0){
            return;
        }
        StringBuffer sb = new StringBuffer();
        for (String p : temp){
            sb.append(p).append(", ");
        }
        Logger.i("真正申请的权限：" + sb.toString());
        try {
            Logger.i("support-V4申请权限");
            int code = permissions[0].hashCode();
            Class activityCompat = Class.forName("android.support.v4.app.ActivityCompat");
            Method requestPermissions = activityCompat.getMethod("requestPermissions", Activity.class, String[].class, int.class);
            requestPermissions.invoke(null, activity, temp, Math.abs(code));
        }catch (Exception e){
            Logger.i("androidx申请权限");
            try {
                int code = permissions[0].hashCode();
                Class activityCompat = Class.forName("androidx.core.app.ActivityCompat");
                Method requestPermissions = activityCompat.getMethod("requestPermissions", Activity.class, String[].class, int.class);
                requestPermissions.invoke(null, activity, temp, Math.abs(code));
            }catch (Exception e1){
                ToastUtils.toast("未接入权限申请相关库，无法进行权限申请");
                e1.printStackTrace();
                Logger.i("未接入androidx.core相关库，无法进行权限申请\n" + e1.getMessage());
            }
        }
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
