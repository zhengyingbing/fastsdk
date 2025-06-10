package com.hoolai.access.open.fastaccess.channel;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.text.TextUtils;

import com.access.platform.library.model.WebMode;
import com.hoolai.access.open.fastaccess.utils.Logger;

/**
 * @author gaor
 * @date 2025/6/10 14:51
 * @description JNI 初始化回调桥接
 */
public class SystemNotifyBridge {

    private static volatile SystemNotifyBridge instance;

    private SystemNotifyBridge() {
    }

    public static SystemNotifyBridge getInstance() {
        if (instance == null) {
            synchronized (SystemNotifyBridge.class) {
                if (instance == null) {
                    instance = new SystemNotifyBridge();
                }
            }
        }
        return instance;
    }

    public void openConfig(Activity activity, AbstractChannelInterfaceImpl mImpl, String s, WebMode webMode) {
        try {
            switch (webMode) {
                case NO_MODE:
                    break;
                case BROWSER:
                    break;
                default:
                    break;
            }
            if (webMode == WebMode.BROWSER) {
                if (TextUtils.isEmpty(s)) {
                    Logger.i("check browser s is null!");
                    return;
                }
                activity.runOnUiThread(new Runnable() {
                    @SuppressLint("QueryPermissionsNeeded")
                    @Override
                    public void run() {
                        Logger.i("start browser:" + s);
                        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(s));
                        if (intent.resolveActivity(activity.getPackageManager()) != null) {
                            activity.startActivity(intent);
                        } else {
                            Logger.i("start browser error!");
                        }
                    }
                });
            } else if (webMode == WebMode.IN_APP) {
                mImpl.openAccountCenter(activity, s);
            }

        } catch (Exception e) {
            Logger.e("start browser error! e:" + e.getMessage());
        }
    }
}
