package com.hoolai.access.open.fastaccess.zoneserver;

import java.util.List;
import java.util.Map;

public class HLZoneInfo {
    private String zoneId;
    private String zoneName;
    List<HLServerInfo> serverInfoList;
    Map<String, String> optInfo;

    public HLZoneInfo(String zoneId, String zoneName, List<HLServerInfo> serverInfoList) {
        this.zoneId = zoneId;
        this.zoneName = zoneName;
        this.serverInfoList = serverInfoList;
    }

    public String getZoneId() {
        return zoneId;
    }

    public void setZoneId(String zoneId) {
        this.zoneId = zoneId;
    }

    public String getZoneName() {
        return zoneName;
    }

    public void setZoneName(String zoneName) {
        this.zoneName = zoneName;
    }

    public List<HLServerInfo> getServerInfoList() {
        return serverInfoList;
    }

    public void setServerInfoList(List<HLServerInfo> serverInfoList) {
        this.serverInfoList = serverInfoList;
    }

    public Map<String, String> getOptInfo() {
        return optInfo;
    }

    public void setOptInfo(Map<String, String> optInfo) {
        this.optInfo = optInfo;
    }

    @Override
    public String toString() {
        return "ZoneInfo{" +
                "zoneId='" + zoneId + '\'' +
                ", zoneName='" + zoneName + '\'' +
                ", serverInfoList=" + serverInfoList +
                ", optInfo=" + optInfo +
                '}';
    }
}
