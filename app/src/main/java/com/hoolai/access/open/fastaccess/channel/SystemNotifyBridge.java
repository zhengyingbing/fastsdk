package com.hoolai.access.open.fastaccess.channel;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;

import com.access.platform.library.model.WebMode;
import com.hoolai.access.open.fastaccess.utils.Logger;
import com.hoolai.access.open.fastaccess.webview.HLBrowserActivity;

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
            if (activity == null) {
                Logger.i("check activity is null!");
                return;
            }
            if (TextUtils.isEmpty(s)) {
                Logger.i("check browser s is null!");
                return;
            }

            if (webMode == WebMode.BROWSER) {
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
                mImpl.openWebMode(activity, s);
            } else if (webMode == WebMode.APP_OPEN) {
                activity.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        Intent intent = new Intent(activity, HLBrowserActivity.class);
                        Bundle extras = new Bundle();
                        extras.putString("webUrl", s);
                        extras.putString("gameNotify", "true");
                        intent.putExtras(extras);
                        HLBrowserActivity.start(activity, intent);
                        Logger.i("start APP_OPEN!");
                    }
                });
            }

        } catch (Exception e) {
            Logger.e("start browser error! e:" + e.getMessage());
        }
    }
}
