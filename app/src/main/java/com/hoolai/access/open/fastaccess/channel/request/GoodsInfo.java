package com.hoolai.access.open.fastaccess.channel.request;

import java.io.Serializable;

/**
 * @author: zhengyingbing
 * @desc: 客户端商品查询请求实体类
 * @date: 2021/10/20 17:25
 */
public class GoodsInfo implements Serializable {

    private static final long serialVersionUID = 2145480400650064160L;

    private String itemId;

    private String itemName;

    private String itemCount;

    private String itemPrice;

    private String showTag;

    private String currency;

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

    public String getItemCount() {
        return itemCount;
    }

    public void setItemCount(String itemCount) {
        this.itemCount = itemCount;
    }

    public String getItemPrice() {
        return itemPrice;
    }

    public void setItemPrice(String itemPrice) {
        this.itemPrice = itemPrice;
    }

    public String getShowTag() {
        return showTag;
    }

    public void setShowTag(String showTag) {
        this.showTag = showTag;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    @Override
    public String toString() {
        return "ProductInfo{" +
                "itemId='" + itemId + '\'' +
                ", itemName='" + itemName + '\'' +
                ", itermCount='" + itemCount + '\'' +
                ", itemPrice='" + itemPrice + '\'' +
                ", showTag='" + showTag + '\'' +
                ", currency='" + currency + '\'' +
                '}';
    }
}
