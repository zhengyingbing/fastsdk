package com.hoolai.access.open.fastaccess.channel.result;
import java.util.Map;

/**
 * @author: zhengyingbing
 * @desc: 客户端登录回调实体类
 * @date: 2021/10/20 17:23
 */
public class LoginResult {
    private long uid;
    private String accessToken;
    private String nickName;
    private String channelUid;
    private String channel;
    private String serverArea;
    private Map<String, String> openOptInfo;

    public long getUid() {
        return uid;
    }

    public void setUid(long uid) {
        this.uid = uid;
    }

    public String getAccessToken() {
        return this.accessToken;
    }

    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }

    public String getNickName() {
        return this.nickName;
    }

    public void setNickName(String nickName) {
        this.nickName = nickName;
    }

    public String getChannelUid() {
        return this.channelUid;
    }

    public void setChannelUid(String channelUid) {
        this.channelUid = channelUid;
    }

    public String getChannel() {
        return this.channel;
    }

    public void setChannel(String channel) {
        this.channel = channel;
    }

    public String getServerArea() {
        return serverArea;
    }

    public void setServerArea(String serverArea) {
        this.serverArea = serverArea;
    }

    public Map<String, String> getOpenOptInfo() {
        return openOptInfo;
    }

    public void setOpenOptInfo(Map<String, String> openOptInfo) {
        this.openOptInfo = openOptInfo;
    }

    @Override
    public String toString() {
        return "LoginResult{" +
                "uid=" + uid +
                ", accessToken='" + accessToken + '\'' +
                ", nickName='" + nickName + '\'' +
                ", channelUid='" + channelUid + '\'' +
                ", channel='" + channel + '\'' +
                ", serverArea='" + serverArea + '\'' +
                '}';
    }

}
