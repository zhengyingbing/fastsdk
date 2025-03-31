package com.hoolai.access.open.fastaccess.channel.request;

import com.access.platform.library.util.TypeUtil;

/**
 * @author: zhengyingbing
 * @desc: 客户端创角、升级请求实体类
 * @date: 2021/10/20 17:25
 */
public class PlayerInfo {

   private String roleId = "";
   private String roleName = "";
   private String roleLevel = "";
   private String zoneId = "";
   private String zoneName = "";

   private String serverId = "";
   private String serverName = "";
   private String balance = "";
   private String vip = "";
   private String partyName = "";
   private String appVersion = "";
   private String appResVersion = "";
   private String extendAction = "";
   private String roleCreateTime = "";
   private String phylum = "";
   private String classField = "";
   private String extra = "";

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

   public String getRoleLevel() {
      return roleLevel;
   }

   public void setRoleLevel(String roleLevel) {
      this.roleLevel = roleLevel;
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

   public String getBalance() {
      return balance;
   }

   public void setBalance(String balance) {
      this.balance = balance;
   }

   public String getVip() {
      return vip;
   }

   public void setVip(String vip) {
      this.vip = vip;
   }

   public String getAppVersion() {
      return appVersion;
   }

   public void setAppVersion(String appVersion) {
      this.appVersion = appVersion;
   }

   public String getAppResVersion() {
      return appResVersion;
   }

   public void setAppResVersion(String appResVersion) {
      this.appResVersion = appResVersion;
   }

   public String getExtendAction() {
      return extendAction;
   }

   public void setExtendAction(String extendAction) {
      this.extendAction = extendAction;
   }

   public String getRoleCreateTime() {
      return roleCreateTime;
   }

   public void setRoleCreateTime(String roleCreateTime) {
      this.roleCreateTime = roleCreateTime;
   }

   public String getPhylum() {
      return phylum;
   }

   public void setPhylum(String phylum) {
      this.phylum = phylum;
   }

   public String getPartyName() {
      return partyName;
   }

   public void setPartyName(String partyName) {
      this.partyName = partyName;
   }

   public String getClassField() {
      return classField;
   }

   public void setClassField(String classField) {
      this.classField = classField;
   }

   public String getExtra() {
      if (extra.endsWith(",")) {
         extra = extra.substring(0, extra.length() - 1);
      }
      return extra;
   }

   /**
    * 此方法已过时，请使用 {@link #addExtra(String|int|double)} 代替
    */
   @Deprecated
   public void setExtra(String extra) {
      this.extra += extra;
      if (!extra.endsWith(",")) {
         this.extra += ",";
      }
   }

   public void addExtra(String k, int v) {
      extra += k + ":" + TypeUtil.crateValue(v) + ",";
   }

   public void addExtra(String k, double v) {
      extra += k + ":" + TypeUtil.crateValue(v) + ",";
   }

   public void addExtra(String k, String v) {
      extra += k + ":" + TypeUtil.crateValue(v) + ",";
   }

   @Override
   public String toString() {
      return "PlayerInfo{" +
              "roleId='" + roleId + '\'' +
              ", roleName='" + roleName + '\'' +
              ", roleLevel='" + roleLevel + '\'' +
              ", zoneId='" + zoneId + '\'' +
              ", zoneName='" + zoneName + '\'' +
              ", serverId='" + serverId + '\'' +
              ", serverName='" + serverName + '\'' +
              ", balance='" + balance + '\'' +
              ", vip='" + vip + '\'' +
              ", partyName='" + partyName + '\'' +
              ", appVersion='" + appVersion + '\'' +
              ", appResVersion='" + appResVersion + '\'' +
              ", extendAction='" + extendAction + '\'' +
              ", roleCreateTime='" + roleCreateTime + '\'' +
              ", phylum='" + phylum + '\'' +
              ", classField='" + classField + '\'' +
              ", extra='" + getExtra() + '\'' +
              '}';
   }

   public String format() {
      return "roleId='" + roleId + '\'' +
              "\nroleName='" + roleName + '\'' +
              "\nroleLevel='" + roleLevel + '\'' +
              "\nzoneId='" + zoneId + '\'' +
              "\nzoneName='" + zoneName + '\'' +
              "\nserverId='" + serverId + '\'' +
              "\nserverName='" + serverName + '\'' +
              "\nbalance='" + balance + '\'' +
              "\nvip='" + vip + '\'' +
              "\npartyName='" + partyName + '\'' +
              "\nappVersion='" + appVersion + '\'' +
              "\nappResVersion='" + appResVersion + '\'' +
              "\nextendAction='" + extendAction + '\'' +
              "\nroleCreateTime='" + roleCreateTime + '\'' +
              "\nphylum='" + phylum + '\'' +
              "\nclassField='" + classField + '\'' +
              "\nextra='" + getExtra() + '\'';
   }
}


