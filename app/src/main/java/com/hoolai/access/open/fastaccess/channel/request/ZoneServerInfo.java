package com.hoolai.access.open.fastaccess.channel.request;

import com.access.platform.library.model.ServerInfo;
import com.access.platform.library.model.UserZoneServer;
import com.access.platform.library.model.ZoneInfo;

import java.util.List;

public class ZoneServerInfo {

    private List<ZoneInfo> zoneInfos;
    private List<UserZoneServer> userZoneServers;
    private List<ServerInfo> tagServerList;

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

    public List<ServerInfo> getTagServerList() {
        return tagServerList;
    }

    public void setTagServerList(List<ServerInfo> tagServerList) {
        this.tagServerList = tagServerList;
    }

    @Override
    public String toString() {
        return "ZoneServerInfo{" +
                "zoneInfos=" + zoneInfos +
                ", userZoneServers=" + userZoneServers +
                ", tagServerList=" + tagServerList +
                '}';
    }
}
