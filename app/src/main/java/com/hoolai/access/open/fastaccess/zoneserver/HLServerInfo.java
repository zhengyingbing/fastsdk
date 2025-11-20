package com.hoolai.access.open.fastaccess.zoneserver;

import java.util.Map;

public class HLServerInfo {

    private String serverId;
    private String serverName;
    //流程，拥挤，繁忙，维护
    private String serverStatus = "";
    private String url;
    private int level = -1;
    private String roleId;
    private String roleName;
    private String zoneId;
    private String zoneName;
    //维护/开启
    private boolean isMaintain;
    private Map<String, String> optInfo;

    public HLServerInfo(String serverId, String serverName) {
        this.serverId = serverId;
        this.serverName = serverName;
    }

    public HLServerInfo(String serverId, String serverName, String serverStatus) {
        this.serverId = serverId;
        this.serverName = serverName;
        this.serverStatus = serverStatus;
    }

    public String getServerId() {
        return serverId;
    }

    public void setServerId(String serverId) {
        this.serverId = serverId;
    }

    public String getServerName() {
        return serverName;
    }

    public void setServerName(String serverName) {
        this.serverName = serverName;
    }

    public String getServerStatus() {
        return serverStatus;
    }

    public void setServerStatus(String serverStatus) {
        this.serverStatus = serverStatus;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public Map<String, String> getOptInfo() {
        return optInfo;
    }

    public void setOptInfo(Map<String, String> optInfo) {
        this.optInfo = optInfo;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public String getRoleId() {
        return roleId;
    }

    public void setRoleId(String roleId) {
        this.roleId = roleId;
    }

    public String getRoleName() {
        return roleName;
    }

    public void setRoleName(String roleName) {
        this.roleName = roleName;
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

    public boolean isMaintain() {
        return isMaintain;
    }

    public void setMaintain(boolean maintain) {
        isMaintain = maintain;
    }

    @Override
    public String toString() {
        return "HLServerInfo{" +
                "serverId='" + serverId + '\'' +
                ", serverName='" + serverName + '\'' +
                ", serverStatus='" + serverStatus + '\'' +
                ", url='" + url + '\'' +
                ", level=" + level +
                ", roleId='" + roleId + '\'' +
                ", roleName='" + roleName + '\'' +
                ", zoneId='" + zoneId + '\'' +
                ", zoneName='" + zoneName + '\'' +
                ", isMaintain=" + isMaintain +
                ", optInfo=" + optInfo +
                '}';
    }

    public enum ServerStatus {
        MAINTAIN,
        NEW
    }
}
