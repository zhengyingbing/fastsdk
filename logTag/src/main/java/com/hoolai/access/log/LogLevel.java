package com.hoolai.access.log;

/**
 * @author gaor
 * @date 2023/5/10
 * @description 类描述
 */
public enum LogLevel {
    VERBOSE(1),
    DEBUG(2),
    INFO(3),
    WARN(4),
    ERROR(5),
    ASSERT(6);

    private int type;
    LogLevel(int type) {
        this.type = type;
    }

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }
}
