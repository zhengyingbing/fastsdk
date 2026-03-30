package com.hoolai.access.open.fastaccess.share;

public enum HLShareType {
    /**
     * 微信分享
     */
    WX_CHAT(1, "微信聊天"),
    WX_CIRCLE(2, "微信朋友圈"),
    WX_FAVORITES(3, "微信收藏"),
    QQ(4, "QQ"),
    FACEBOOK(5, "Facebook"),
    SYSTEM(6, "系统分享");
    private int type;
    private String desc;

    HLShareType(int type, String desc) {
        this.type = type;
        this.desc = desc;
    }

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }
}
