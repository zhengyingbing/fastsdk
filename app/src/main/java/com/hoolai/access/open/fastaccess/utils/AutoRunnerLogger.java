package com.hoolai.access.open.fastaccess.utils;

import android.text.TextUtils;

import com.access.platform.library.model.DataType;
import com.access.platform.library.model.notify.jni.NotifyData;
import com.alibaba.fastjson.JSON;

public class AutoRunnerLogger {
    private static volatile AutoRunnerLogger instance;

    public static AutoRunnerLogger getInstance() {
        if (instance == null) {
            synchronized (AutoRunnerLogger.class) {
                if (instance == null) {
                    instance = new AutoRunnerLogger();
                }
            }
        }
        return instance;
    }

    private final String TAG = "auto_runner_log";

    public void registerAutoData(NotifyData notifyData) {
        try {
            String eventName = "";
            boolean baseEvent = notifyData.isBaseEvent();
            if (baseEvent) {
                DataType action = notifyData.getAction();
                if (action == DataType.CreateRole) {
                    eventName = "create_role";
                } else if (notifyData.getAction() == DataType.LevelUp) {
                    eventName = "level_up";
                } else if (notifyData.getAction() == DataType.EnterServer) {
                    eventName = "enter_server";
                }
            } else {
                eventName = notifyData.getExtendAction();
            }

            if (!TextUtils.isEmpty(eventName)) {
                Logger.data(TAG, "action:" + eventName + ", values:" + JSON.toJSONString(notifyData));
            }

        } catch (Exception e) {
            Logger.data(TAG, "autoRunner print log exception:" + e.getMessage());
        }
    }
}
