package com.hoolai.access.open.fastaccess.channel.request;

import com.access.platform.library.model.UserZoneServer;
import com.access.platform.library.model.ZoneInfo;

import java.util.List;

public class ZoneServerInfo {

    private List<ZoneInfo> zoneInfos;
    private List<UserZoneServer> userZoneServers;

    public List<ZoneInfo> getZoneInfos() {
        return zoneInfos;
    }

    public void setZoneInfos(List<ZoneInfo> zoneInfos) {
        this.zoneInfos = zoneInfos;
    }

    public List<UserZoneServer> getUserZoneServers() {
        return userZoneServers;
    }

    public void setUserZoneServers(List<UserZoneServer> userZoneServers) {
        this.userZoneServers = userZoneServers;
    }
}
