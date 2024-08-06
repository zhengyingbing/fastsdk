package com.hoolai.access.open.fastaccess.channel;

import android.app.Activity;
import android.app.Application;
import android.os.Build;
import android.os.Bundle;

import com.access.platform.library.AccessDynamicMgr;
import com.access.platform.library.model.AppStatus;
import com.hoolai.access.open.fastaccess.utils.Logger;
import com.hoolai.access.open.fastaccess.view.LoadingManager;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * @author gaor
 * @className: AbsActivityManager
 * @description TODO 描述
 * @date 2022/1/10 14:28
 */
public class AbsActivityManager {

    private static volatile AbsActivityManager instance;

    protected static List<Activity> mActivitys = Collections.synchronizedList(new LinkedList<Activity>());

    private AbsActivityManager() {
    }

    public static AbsActivityManager getInstance() {
        if (instance == null) {
            synchronized (AbsActivityManager.class) {
                if (instance == null) {
                    instance = new AbsActivityManager();
                }
            }
        }
        return instance;
    }

    public void registerActivityListener(Application application) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.ICE_CREAM_SANDWICH) {
            application.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
                @Override
                public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
                    Logger.i("监听到进入了新的activity:" + activity.getClass());
                }

                @Override
                public void onActivityStarted(Activity activity) {
                    //判断是否点击过home键，未点过则忽略
                    if (HomeKeyReceiver.isBackHome) {
                        Logger.i("程序进入前台");
                        AccessDynamicMgr.dynamicInstance().AppStatus(AppStatus.ACTIVE);
                        HomeKeyReceiver.isBackHome = false;
                    }
                    HomeKeyReceiver.stop = true;
                }

                @Override
                public void onActivityResumed(Activity activity) {

                }

                @Override
                public void onActivityPaused(Activity activity) {

                }

                @Override
                public void onActivityStopped(Activity activity) {

                }

                @Override
                public void onActivitySaveInstanceState(Activity activity, Bundle outState) {

                }

                @Override
                public void onActivityDestroyed(Activity activity) {
                    Logger.i("监听到Activity被销毁:" + activity.getClass());
                    if (mActivitys != null && !mActivitys.isEmpty()) {
                        if (mActivitys.contains(activity)) {
                            pushActivity(activity);
                        }
                    }
                }
            });
        }
    }

    /**
     * 添加一个Activity
     *
     * @param activity
     */
    public void popActivity(Activity activity) {
        Logger.i("添加Activity:" + activity.getClass());
        if (!mActivitys.contains(activity)) {
            mActivitys.add(activity);
        }
    }

    /**
     * 移除一个activity
     *
     * @param activity
     */
    public void pushActivity(Activity activity) {
        mActivitys.remove(activity);
    }

    /**
     * 获取当前Activity
     *
     * @return
     */
    public synchronized Activity getCurrentActivity() {
        if (mActivitys != null && !mActivitys.isEmpty()) {
            if (mActivitys.size() == 1) {
                return mActivitys.get(0);
            } else {
                return mActivitys.get(mActivitys.size() - 1);
            }
        }
        return null;
    }

    /**
     * 结束当前Activity
     */
    public void finishCurrentActivity() {
        if (mActivitys != null && !mActivitys.isEmpty()) {
            if (mActivitys.size() == 1) {
                finishActivity(mActivitys.get(0));
            } else {
                finishActivity(mActivitys.get(mActivitys.size() - 1));
            }
        }
    }

    /**
     * 结束指定的Activity
     *
     * @param activity
     */
    public void finishActivity(Activity activity) {
        if (mActivitys != null && !mActivitys.isEmpty()) {
            if (activity != null) {
                Logger.i("检测loading并关闭");
                LoadingManager.hide();
                mActivitys.remove(activity);
                activity.finish();
            }
        }
    }

    /**
     * 结束指定类名的activity
     *
     * @param cls
     */
    public void finishActivity(Class<?> cls) {
        Logger.i("关闭Activity界面:" + cls);
        if (mActivitys != null && !mActivitys.isEmpty()) {
            if (mActivitys.size() == 1) {
                if (mActivitys.get(0).getClass().equals(cls)) {
                    finishActivity(mActivitys.get(0));
                }
            } else {
                for (int i = mActivitys.size() - 1; i >= 0; i--) {
                    if (mActivitys.get(i).getClass().equals(cls)) {
                        finishActivity(mActivitys.get(i));
                    }
                }
            }
        }
    }

    /**
     * 结束所有的Activity
     */
    public void finishAllActivity() {
        if (mActivitys != null) {
            for (Activity activity : mActivitys) {
                finishActivity(activity);
            }
        }
        mActivitys.clear();
    }

    public List<Activity> getAllActivities() {
        return mActivitys;
    }
}
