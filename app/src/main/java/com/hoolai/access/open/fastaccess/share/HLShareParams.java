package com.hoolai.access.open.fastaccess.share;

import android.graphics.Bitmap;

public class HLShareParams {

    private String title;
    private String content;
    private String picPath;//图片url
    private String shareUrl;
    private Bitmap bmp;//微信图片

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

    public Bitmap getBmp() {
        return bmp;
    }

    public void setBmp(Bitmap bmp) {
        this.bmp = bmp;
    }

    @Override
    public String toString() {
        return "HLShareParams{" +
                "title='" + title + '\'' +
                ", content='" + content + '\'' +
                ", picPath='" + picPath + '\'' +
                ", shareUrl='" + shareUrl + '\'' +
                ", bmp=" + bmp +
                '}';
    }
}
