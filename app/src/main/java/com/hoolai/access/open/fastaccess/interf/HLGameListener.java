package com.hoolai.access.open.fastaccess.interf;

import com.access.platform.library.model.Announcement;
import com.access.platform.library.model.ZoneInfo;

import java.util.List;

public interface HLGameListener {

    void Announcements(List<Announcement> announcementInfo);

    void ZoneServer(List<ZoneInfo> zoneServerInfo);
}