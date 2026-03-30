package com.hoolai.access.open.fastaccess.channel.result;

import java.util.HashMap;
import java.util.Map;

public class InitResult {

    private int gameId;
    private String channel;
    private int channelId;
    private Map<String, String> opt = new HashMap<>();

    public int getGameId() {
        return gameId;
    }

    public void setGameId(int gameId) {
        this.gameId = gameId;
    }

    public String getChannel() {
        return channel;
    }

    public void setChannel(String channel) {
        this.channel = channel;
    }

    public int getChannelId() {
        return channelId;
    }

    public void setChannelId(int channelId) {
        this.channelId = channelId;
    }

    public Map<String, String> getOpt() {
        return opt;
    }

    @Override
    public String toString() {
        return "InitResult{" +
                "gameId=" + gameId +
                ", channel='" + channel + '\'' +
                ", channelId=" + channelId +
                ", opt=" + opt +
                '}';
    }
}
