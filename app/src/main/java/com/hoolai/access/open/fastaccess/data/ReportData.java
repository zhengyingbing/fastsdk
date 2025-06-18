package com.hoolai.access.open.fastaccess.data;

/**
 * @author gaor
 * @date 2025/3/20 14:32
 * @description reportInfo
 */
public class ReportData {
    private String md5;
    private String eventName;
    private String exceptionMsg;

    private Integer strategyId;

    public String getMd5() {
        return md5;
    }

    public void setMd5(String md5) {
        this.md5 = md5;
    }

    public String getEventName() {
        return eventName;
    }

    public void setEventName(String eventName) {
        this.eventName = eventName;
    }

    public String getExceptionMsg() {
        return exceptionMsg;
    }

    public void setExceptionMsg(String exceptionMsg) {
        this.exceptionMsg = exceptionMsg;
    }

    public Integer getStrategyId() {
        return strategyId;
    }

    public void setStrategyId(Integer strategyId) {
        this.strategyId = strategyId;
    }

    @Override
    public String toString() {
        return "md5:" + md5 + "\n" + "eventName:" + eventName + "\n" + "exceptionMsg:" + exceptionMsg+ "\n" + "strategyId:" + strategyId;
    }
}
