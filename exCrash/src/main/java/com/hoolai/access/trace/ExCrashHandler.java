package com.hoolai.access.trace;

import android.content.Context;
import com.hoolai.access.log.LogUtils;
import com.hoolai.access.open.fastaccess.utils.ThreadPoolManager;

/**
 * @author gaor
 * @date 2023/5/10
 * @description crash异常上报
 */
public class ExCrashHandler implements Thread.UncaughtExceptionHandler {

    private static ExCrashHandler instance;
    private Context mContext;
    private Thread.UncaughtExceptionHandler defaultHandler;
    private Thread.UncaughtExceptionHandler sysDefaultHandler;

    private ExCrashHandler() {
    }

    public static ExCrashHandler getInstance() {
        if (instance == null) {
            synchronized (ExCrashHandler.class) {
                if (instance == null) {
                    instance = new ExCrashHandler();
                }
            }
        }
        return instance;
    }

    /**
     * 初始化
     * @param context
     */
    public void init(Context context) {
        this.mContext = context;
        Thread.UncaughtExceptionHandler uncaughtExceptionHandler = Thread.getDefaultUncaughtExceptionHandler();
        if (uncaughtExceptionHandler != null) {
            String name = uncaughtExceptionHandler.getClass().getName();
            LogUtils.i("uncaughtExceptionHandler:" + name);
            if (getClass().getName().equals(uncaughtExceptionHandler.getClass().getName())) {
                return;
            }

            if ("com.android.internal.os.RuntimeInit$KillApplicationHandler".equals(name)) {
                LogUtils.i("backup system java handler:" + uncaughtExceptionHandler);
                sysDefaultHandler = uncaughtExceptionHandler;
            } else {
                LogUtils.i("backup java handler: :" + uncaughtExceptionHandler);
                defaultHandler = uncaughtExceptionHandler;
            }
        }
        Thread.setDefaultUncaughtExceptionHandler(this);
    }

    @Override
    public void uncaughtException(Thread thread, Throwable th) {
        LogUtils.e("Java Crash Happen cause by ThreadId:" + thread.getId() + ",ThreadName:" + thread.getName());
        try {
            ThreadPoolManager.CACHED_EXECUTOR.execute(() -> {
                LogUtils.i("save crashInfo");
                ExFiles.getInstance().saveCrashInfoToFile(mContext, th);
            });
        } catch (Exception e) {
            LogUtils.i("save crash exception:" + e);
        }
        if (sysDefaultHandler != null) {
            LogUtils.i("call system uncaughtException");
            Thread.setDefaultUncaughtExceptionHandler(sysDefaultHandler);
            sysDefaultHandler.uncaughtException(thread, th);
        } else if (defaultHandler != null) {
            Thread.setDefaultUncaughtExceptionHandler(defaultHandler);
            LogUtils.i("call defaultHandler uncaughtException");
            defaultHandler.uncaughtException(thread, th);
        } else {
            android.os.Process.killProcess(android.os.Process.myPid());
            System.exit(1);
        }
    }

    private void killApp() {
        LogUtils.e("拦截到自定义崩溃异常!程序即将kill退出");
        try {
            /**
             * 延迟1秒退出,确保当前确保当前异常信息已经保存到本地
             */
            Thread.sleep(500);
        } catch (InterruptedException interruptedException) {
            interruptedException.printStackTrace();
        }
        try {
            android.os.Process.killProcess(android.os.Process.myPid());
            System.exit(1);
        } catch (Throwable unused2) {
        }
    }
}
