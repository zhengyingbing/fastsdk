package com.hoolai.access.open.fastaccess.interf;

import com.access.platform.library.model.Announcement;
import com.access.platform.library.model.SDKPolicyInfo;
import com.access.platform.library.model.SelectZoneServer;
import com.access.platform.library.model.UserZoneServer;
import com.hoolai.access.open.fastaccess.channel.request.ZoneServerInfo;

import java.util.List;

public interface HLGameListener {

    //公告
    void Announcements(List<Announcement> announcementInfo);

    //区服
    void ZoneServer(ZoneServerInfo zoneServerInfo);

    void StartGame(SelectZoneServer zs, List<UserZoneServer> list);

    // 回调游戏打开隐私协议
    void Policy(SDKPolicyInfo policyInfo);

    // 关闭回调
    void Close();
}