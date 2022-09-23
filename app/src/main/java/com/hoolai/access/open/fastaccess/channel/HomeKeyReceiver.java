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
    @Override
    public void onReceive(Context context, Intent intent) {
        String SYSTEM_REASON = "reason";
        String SYSTEM_HOME_KEY = "homekey";
        String SYSTEM_LOCK = "lock";

        String action = intent.getAction();
        String reason = intent.getStringExtra(SYSTEM_REASON);
        if (action.equals(Intent.ACTION_CLOSE_SYSTEM_DIALOGS)) {
            //if(!TextUtils.equals(reason, SYSTEM_HOME_KEY_LONG)){
            Logger.i("pressHomekey backgroup");
            //按home键是立即到后台，其他键需要多等待一些时间
            //SYSTEM_HOME_KEY如果能用到系统的常量应该是兼容性最好得，暂时没有发现
            Long sleepTime = SYSTEM_HOME_KEY.equals(reason) ? 2 * 1000l : 20 * 1000l;
            ThreadPoolManager.CACHED_EXECUTOR.execute(new Runnable() {
                @Override
                public void run() {
                    if (stop) {
                        AccessDynamicMgr.dynamicInstance().AppStatus(AppStatus.BACKGROUND);
                        Logger.i("程序进入后台");
                        isBackHome = true;
                        stop = false;
                        return;
                    }
                }
            });
        }
    }
}
