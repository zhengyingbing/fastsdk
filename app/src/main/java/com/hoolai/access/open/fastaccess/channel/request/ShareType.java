package com.hoolai.access.open.fastaccess.channel.request;

public enum ShareType {
    QQ(1, "QQ分享"),
    WX(2, "微信分享"),
    DQD(3, "懂球帝分享");

    private int type;
    private String desc;

    ShareType(int type, String desc) {
        this.type = type;
        this.desc = desc;
    }

    public int getType() {
        return this.type;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }
}
