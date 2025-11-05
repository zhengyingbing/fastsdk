package com.hoolai.access.open.fastaccess.share;

public enum HLShareType {
    /**
     * 微信分享
     */
    WX_CHAT(11, "微信聊天"),
    WX_CIRCLE(12, "微信朋友圈"),
    WX_FAVORITES(13, "微信收藏"),
    QQ_TEXT_AND_QQZONE(21, "分享文字且同步到到QQ空间"),
    QQ_IMG_AND_QQZONE(22, "分享图片且同步到到QQ空间"),
    FACEBOOK_LINK(41, "facebook链接"),
    FACEBOOK_IMG(42, "facebook图片"),
    FACEBOOK_VIDEO(43, "facebook视频"),
    SYSTEM_TEXT(51, "系统分享文字链接"),
    SYSTEM_IMG(52, "系统分享图片"),
    SYSTEM_FILE(53, "系统分享文件"),
    ;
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
