package com.hoolai.access.open.fastaccess.share;

public enum HLShareType {
    /**
     * 微信分享
     */
    WX_CHAT(0, "微信聊天"),
    WX_CIRCLE(1, "微信朋友圈"),
    QQ_LINK(2, "分享链接"),
    QQ_IMG(3, " 分享图片"),
    FACEBOOK_LINK(5, "facebook链接"),
    FACEBOOK_IMG(6, "facebook图片"),
    FACEBOOK_VIDEO(7, "facebook视频"),
    SYSTEM_SHARE(8,"系统分享"),

    WX_FAVORITES(10, "微信收藏"),//iOS 无此选项，待定接入

    SYSTEM_TEXT(22, "系统分享文字链接"),//待定
    SYSTEM_IMG(23, "系统分享图片"),//待定
    SYSTEM_FILE(24, "系统分享文件"),//待定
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
