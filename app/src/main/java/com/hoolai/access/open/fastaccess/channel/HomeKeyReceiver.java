package com.hoolai.access.open.fastaccess.channel;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.access.platform.library.AccessDynamicMgr;
import com.access.platform.library.model.AppStatus;
import com.hoolai.access.open.fastaccess.utils.Logger;
import com.hoolai.access.open.fastaccess.utils.ThreadPoolManager;

public class HomeKeyReceiver extends BroadcastReceiver {

    public static volatile boolean stop;
    public static volatile boolean isBackHome;
    private long timeStamp = 0;
    private static final String SYSTEM_REASON = "reason";
    private static final String SYSTEM_HOME_KEY = "homekey";
    private static final String SYSTEM_RECENT_APPS = "recentapps";
    private static final String SYSTEM_LOCK = "lock";

    @Override
    public void onReceive(Context context, Intent intent) {
        String action = intent.getAction();
        if (action.equals(Intent.ACTION_CLOSE_SYSTEM_DIALOGS)) {
            String reason = intent.getStringExtra(SYSTEM_REASON);
            Logger.i("Homekey reason:" + reason);
            //按home键是立即到后台，其他键需要多等待一些时间
            ThreadPoolManager.CACHED_EXECUTOR.execute(new Runnable() {
                @Override
                public void run() {
                    synchronized (HomeKeyReceiver.class) {
                        boolean homeStatus = SYSTEM_RECENT_APPS.equals(reason) ? true : SYSTEM_HOME_KEY.equals(reason);
                        if (homeStatus && stop && System.currentTimeMillis() - timeStamp > 1000) {
                            stop = false;
                            timeStamp = System.currentTimeMillis();
                            AccessDynamicMgr.dynamicInstance().AppStatus(AppStatus.BACKGROUND);
                            Logger.i("程序进入后台");
                            isBackHome = true;
                        }
                    }
                }
            });
        }
    }
}
