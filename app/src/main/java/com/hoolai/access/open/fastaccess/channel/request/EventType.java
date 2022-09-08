package com.hoolai.access.open.fastaccess.channel.request;

public enum EventType {
    EnterServer(1, "进服数据"),
    LevelUp(2, "升级数据"),
    CreateRole(3, "创角色"),
    CustomerAction(4, "自定义打点");

    private int type;
    private String desc;

    private EventType(int type, String desc) {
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
