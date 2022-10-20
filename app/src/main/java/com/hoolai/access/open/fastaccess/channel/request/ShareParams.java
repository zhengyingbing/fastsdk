package com.hoolai.access.open.fastaccess.channel.request;

import android.graphics.Bitmap;

public class ShareParams {

    /**
     * @author: zhengyingbing
     * @desc: 分享参数
     * @date: 2022/10/17 19:21
     */
    private String id;//懂球帝id
    private int wxType = 1; //1:聊天 2:朋友圈 3:收藏
    private int qqType = 1; //1:默认 2：纯图
    private boolean showQQZone = true; //1:展示到qq空间 2:不展示到qq空间
    private String title;
    private String content;
    private String picPath;//图片url
    private String shareUrl;
    private String callbackUrl;//懂球帝回调url
    private Bitmap bmp;//微信图片

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getPicPath() {
        return picPath;
    }

    public void setPicPath(String picPath) {
        this.picPath = picPath;
    }

    public String getShareUrl() {
        return shareUrl;
    }

    public void setShareUrl(String shareUrl) {
        this.shareUrl = shareUrl;
    }

    public String getCallbackUrl() {
        return callbackUrl;
    }

    public void setCallbackUrl(String callbackUrl) {
        this.callbackUrl = callbackUrl;
    }

    public int getQqType() {
        return qqType;
    }

    public void setQqType(int qqType) {
        this.qqType = qqType;
    }

    public boolean isShowQQZone() {
        return showQQZone;
    }

    public void setShowQQZone(boolean showQQZone) {
        this.showQQZone = showQQZone;
    }

    public int getWxType() {
        return wxType;
    }

    public void setWxType(int wxType) {
        this.wxType = wxType;
    }

    public Bitmap getBmp() {
        return bmp;
    }

    public void setBmp(Bitmap bmp) {
        this.bmp = bmp;
    }

    @Override
    public String toString() {
        return "ShareParams{" +
                "id='" + id + '\'' +
                ", wxType=" + wxType +
                ", qqType=" + qqType +
                ", showQQZone=" + showQQZone +
                ", title='" + title + '\'' +
                ", content='" + content + '\'' +
                ", picPath='" + picPath + '\'' +
                ", shareUrl='" + shareUrl + '\'' +
                ", callbackUrl='" + callbackUrl + '\'' +
                ", bmp=" + bmp +
                '}';
    }
}
