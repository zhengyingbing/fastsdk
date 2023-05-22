package com.hoolai.access.trace;

import android.content.Context;
import com.hoolai.access.log.LogUtils;
import java.lang.reflect.InvocationTargetException;

/**
 * @author gaor
 * @date 2023/5/10
 * @description 类描述
 */
public class ExCrashHandler implements Thread.UncaughtExceptionHandler {

    private static ExCrashHandler instance; // 单例模式
    private Context mContext; // 上下文对象
    private Thread.UncaughtExceptionHandler defaultHandler; // 系统默认处理器

    // 私有构造方法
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
     *
     * @param context
     */
    public void init(Context context) {
        this.mContext = context;
        defaultHandler = Thread.getDefaultUncaughtExceptionHandler(); // 获取系统默认处理器
        Thread.setDefaultUncaughtExceptionHandler(this); // 设置当前类为默认处理器
        //NativeBreakpad.init(context.getFilesDir().getAbsolutePath()); // 初始化native层崩溃收集器
    }

    @Override
    public void uncaughtException(Thread t, Throwable e) {
        String name = t.getName();
        LogUtils.e("Exception ThreadId:" + t.getId() + ",ThreadName:" + name);
        if ("main".equals(name)) {
            mainThread(t, e);
        } else {
            LogUtils.e("save exception crash.log");
            ExFiles.getInstance().saveCrashInfoToFile(mContext, e);
            t.interrupt();
        }
    }

    private void mainThread(Thread t, Throwable e) {
        if (!handleException(e) && defaultHandler != null) {
            defaultHandler.uncaughtException(t, e);
        }
    }

    /**
     * 判断是否是自定义异常
     *
     * @param e
     * @return
     */
    private boolean handleException(Throwable e) {
        if (e == null) { // 如果没有异常，则返回false
            return false;
        }
        //记录当前异常信息
        ExFiles.getInstance().saveCrashInfoToFile(mContext, e);

        Throwable targetException = ((InvocationTargetException) e.getCause()).getTargetException();
        //如果是自定义异常重启应用或kill当前程序
        if (targetException instanceof ExCustomException) {
            killApp();
            /*int code = ((CustomException) targetException).getCode();
            if (code != CustomException.KNOWN_EXCEPTION) {
                restartApp();
            } else {
                killApp();
            }*/
            return true;
        }
        return false;
    }

    private void killApp() {
        LogUtils.e("拦截到自定义崩溃异常!程序即将kill退出");
        try {
            Thread.sleep(500); // 延迟1秒退出,确保当前确保当前异常信息已经保存到本地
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
