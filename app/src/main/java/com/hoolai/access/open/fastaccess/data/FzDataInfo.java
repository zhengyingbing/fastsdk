package com.hoolai.access.open.fastaccess.data;

import android.app.Activity;
import android.text.TextUtils;
import com.hoolai.access.open.fastaccess.utils.Logger;
import java.lang.reflect.Method;
import java.util.Map;

/**
 * @author gaor
 * @description TODO fangzhou
 * @date 2023/9/18 17:04
 */
public class FzDataInfo {
    private static String FANGZHOU_SDK_CLASS_NAME = "com.hoolai.access.open.fastaccess.channel.data.FzDataReport";

    private static String FANGZHOU_SENDINFO_CLASS_NAME = "com.hoolai.access.open.fastaccess.channel.data.AnalyseSysUtil";

    private static FzDataInfo mFzDataInfo;
    private Class<?> fzClass;
    private Object mFzobj;

    public static FzDataInfo getInstance() {
        if (mFzDataInfo == null) {
            synchronized (FzDataInfo.class) {
                if (mFzDataInfo == null) {
                    mFzDataInfo = new FzDataInfo();
                }
            }
        }
        return mFzDataInfo;
    }

    /**
     * 方舟SDK初始化
     */
    public void init(Activity activity) {
        try {
            fzClass = Class.forName(FANGZHOU_SDK_CLASS_NAME);
            mFzobj = fzClass.newInstance();
            Method declaredMethod = fzClass.getMethod("fzInit", Activity.class);
            declaredMethod.invoke(mFzobj, activity);
        } catch (Exception e) {
            Logger.d(" fangzhou sdk configuration not exit!");
        }
    }
    /**
     * 方舟SDK注册监听
     */
    public void update(Activity activity) {
        try {
            if (fzClass == null && mFzobj == null){
                fzClass = Class.forName(FANGZHOU_SDK_CLASS_NAME);
                mFzobj = fzClass.newInstance();
            }
            Method declaredMethod = fzClass.getMethod("update", Activity.class);
            declaredMethod.invoke(mFzobj, activity);
        } catch (Exception e) {
            Logger.d(" fangzhou sdk configuration not exit!");
        }
    }

    /**
     * 发送数据到方舟SDK
     *
     * @param action
     * @param gameInfo
     */
    public void sendData(Activity activity, String action, Map<String, Object> gameInfo) {
        try {
            if (fzClass == null && mFzobj == null){
                Logger.i("fangzhou not init!");
            }

            if (activity == null){
                Logger.e("gameInfo sendData context is null!");
                return;
            }

            if (TextUtils.isEmpty(action)) {
                Logger.e("gameInfo sendData Action is null!");
                return;
            }

            if (gameInfo != null && gameInfo.size() == 0) {
                Logger.e("gameInfo sendData size is 0!");
                return;
            }
            Method declaredMethod = fzClass.getMethod("track", Activity.class, String.class, Map.class);
            declaredMethod.invoke(mFzobj, activity, action, gameInfo);
        } catch (Exception e) {
            e.printStackTrace();
            Logger.d("game sendData fangzhou error!");
        }
    }
}
