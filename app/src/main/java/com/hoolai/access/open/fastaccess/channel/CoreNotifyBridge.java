package com.hoolai.access.open.fastaccess.channel;

import android.app.Activity;
import android.text.TextUtils;

import com.access.platform.library.AccessDynamicMgr;
import com.access.platform.library.AccessFetchMgr;
import com.hoolai.access.open.fastaccess.view.CommonDialog;

/**
 * @author gaor
 * @date 2025/6/10 14:55
 * @description JNI 自定义回调 View 桥接处理
 */
public class CoreNotifyBridge {

    private static volatile CoreNotifyBridge instance;

    private CoreNotifyBridge() {}

    public static CoreNotifyBridge getInstance() {
        if (instance == null) {
            synchronized (CoreNotifyBridge.class) {
                if (instance == null) {
                    instance = new CoreNotifyBridge();
                }
            }
        }
        return instance;
    }

    public void confirmInteraction(Activity activity, AbstractChannelInterfaceImpl mImpl, String message) {
        mImpl.confirmInteraction(activity, message);
        /*activity.runOnUiThread(new Runnable() {
            @Override
            public void run() {
                Activity activity = AbsActivityManager.getInstance().getCurrentActivity();
                String title = AccessFetchMgr.fetchInstance().LocalizationDes("tip");
                if (TextUtils.isEmpty(title)) {
                    title = "提示";
                }
                String sure = AccessFetchMgr.fetchInstance().LocalizationDes("sure");
                if (TextUtils.isEmpty(sure)) {
                    sure = "确定";
                }
                String cancel = AccessFetchMgr.fetchInstance().LocalizationDes("cancel");
                if (TextUtils.isEmpty(cancel)) {
                    cancel = "取消";
                }
                CommonDialog commonDialog = new CommonDialog(activity);
                commonDialog.setTitle(title).setContent(message).
                        setConfirmBtnStr(sure).setConfirmClickListener(() -> {
                            try {
                                Class<?> bindClass = Class.forName("com.hoolai.oversea.activity.BindAccountActivity");
                                AbsActivityManager.getInstance().finishActivity(bindClass);
                                Class<?> switchClass = Class.forName("com.hoolai.oversea.activity.SwitchAccountActivity");
                                AbsActivityManager.getInstance().finishActivity(switchClass);
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                            AccessDynamicMgr.dynamicInstance().FinishDialog();
                        }).setCancelBtnStr(cancel).setCancelClickListener(new CommonDialog.OnCancelClickListener() {
                            @Override
                            public void cancel() {
                                AccessDynamicMgr.dynamicInstance().CancelDialog();
                            }
                        }).show();
            }
        });*/
    }
}
