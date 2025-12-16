package com.hoolai.access.open.fastaccess.channel;

import android.app.Activity;

import com.access.platform.library.model.AnnouncementData;
import com.access.platform.library.model.ExecuteType;
import com.access.platform.library.model.SDKPolicyInfo;
import com.access.platform.library.model.SelectZoneServer;
import com.access.platform.library.model.UserZoneServer;
import com.access.platform.library.model.ZoneServerData;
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
    public void Announcements(ExecuteType executeType, AnnouncementData announcementData) {
        mImpl.Announcements(mActivity, executeType, announcementData);
    }

    @Override
    public void ZoneServers(ExecuteType executeType, ZoneServerData zoneServerData) {
        mImpl.ZoneServers(mActivity, executeType, zoneServerData);
    }

    @Override
    public void Policy(SDKPolicyInfo sdkPolicyInfo) {
        mImpl.Policy(mActivity, sdkPolicyInfo);
    }

    @Override
    public void StartGame(SelectZoneServer zs, List<UserZoneServer> list) {
        mImpl.startGame(mActivity, zs, list);
    }
}
