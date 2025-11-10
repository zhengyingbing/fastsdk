package com.hoolai.access.open.fastaccess.interf;

import com.access.platform.library.model.Announcement;
import com.access.platform.library.model.SDKCapabilityType;
import com.access.platform.library.model.SDKPolicyInfo;
import com.access.platform.library.model.ZoneInfo;
import java.util.List;

public interface HLGameListener {

    //公告
    void Announcements(List<Announcement> announcementInfo);

    //区服
    void ZoneServer(List<ZoneInfo> zoneServerInfo);

    // 回调游戏打开隐私协议
    void Policy(SDKPolicyInfo policyInfo);

    // 关闭回调
    void Close(SDKCapabilityType sdkCapabilityType);
}