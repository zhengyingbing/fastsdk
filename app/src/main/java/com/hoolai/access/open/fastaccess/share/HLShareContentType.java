package com.hoolai.access.open.fastaccess.share;

public enum HLShareContentType {
    TEXT(1, "文本"),
    IMG(2, "图片"),
    LINK(3, "链接"),
    VIDEO(4, "视频");

    private int type;
    private String desc;

    HLShareContentType(int type, String desc) {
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
