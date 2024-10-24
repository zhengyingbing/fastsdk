package com.hoolai.access.open.fastaccess.channel.request;

public enum AccessActivityType {
    CD_KEY(1, "CD_KEY");

    private int type;
    private String desc;

    private AccessActivityType(int type, String desc) {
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
