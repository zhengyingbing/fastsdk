package com.hoolai.access.open.fastaccess.channel.request;

import java.util.Map;

/**
 * @author: zhengyingbing
 * @desc: 客户端支付请求实体类
 * @date: 2021/10/20 17:24
 */
public class PayParams {

    private int amount;//支付金额,单位人民币分
    private String itemId;
    private String itemName;//商品名称
    private int count;//购买数量
    private String callbackInfo;//自定义参数
    private String notifyUrl;//支付回调地址
    private String currency;//自定义参数
    private Map<String, String> opt;//留作扩展用

    public int getAmount() {
        return amount;
    }

    public void setAmount(int amount) {
        this.amount = amount;
    }

    public String getItemId() {
        return itemId;
    }

    public void setItemId(String itemId) {
        this.itemId = itemId;
    }

    public String getItemName() {
        return itemName;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    public int getCount() {
        return count;
    }

    public void setCount(int count) {
        this.count = count;
    }

    public String getCallbackInfo() {
        return callbackInfo;
    }

    public void setCallbackInfo(String callbackInfo) {
        this.callbackInfo = callbackInfo;
    }

    public String getNotifyUrl() {
        return notifyUrl;
    }

    public void setNotifyUrl(String notifyUrl) {
        this.notifyUrl = notifyUrl;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public Map<String, String> getOpt() {
        return opt;
    }

    public void setOpt(Map<String, String> opt) {
        this.opt = opt;
    }

    @Override
    public String toString() {
        return "PayParams{" +
                "amount=" + amount +
                ", itemId='" + itemId + '\'' +
                ", itemName='" + itemName + '\'' +
                ", count=" + count +
                ", callbackInfo='" + callbackInfo + '\'' +
                ", notifyUrl='" + notifyUrl + '\'' +
                ", currency='" + currency + '\'' +
                '}';
    }
}
