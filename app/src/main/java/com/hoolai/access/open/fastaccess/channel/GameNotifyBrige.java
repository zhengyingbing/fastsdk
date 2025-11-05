package com.hoolai.access.open.fastaccess.channel;

import android.app.Activity;

import com.access.platform.library.model.Announcement;
import com.access.platform.library.model.ExecuteType;
import com.access.platform.library.model.notify.CoreGameNotify;

import java.util.List;

/**
 * @author gaor
 * @date 2025/11/5 09:59
 * @description
 */
public class GameNotifyBrige implements CoreGameNotify {

    private Activity mActivity;
    private AbstractChannelInterfaceImpl mImpl;

    public GameNotifyBrige(Activity activity, AbstractChannelInterfaceImpl impl) {
        this.mActivity = activity;
        this.mImpl = impl;
    }

    @Override
    public void Announcements(ExecuteType executeType, List<Announcement> list) {
        mImpl.Announcements(mActivity,executeType,list);
    }
}
