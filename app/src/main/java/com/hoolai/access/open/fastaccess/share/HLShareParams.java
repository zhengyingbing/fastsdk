package com.hoolai.access.open.fastaccess.share;

import android.util.Log;

/**
 * @author: zyb
 * @desc: 分享实体类
 * 注意：分享图片/文字时，勿传链接；分享文字时，勿传链接和图片
 * @date:
 */
public class HLShareParams {

    private String title;
    private String content;
    private volatile int SHARE_TYPE = 0;//1 文字分享 2 图片分享 3 链接分享
    /**
     * 图片url(注意微信分享只能是本地图片链接)
     */
    private String picPath;
    /**
     * 分享链接，仅分享链接时传入
     */
    private String shareUrl;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        if (SHARE_TYPE == 0) {
            SHARE_TYPE = 1;
        }
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        if (SHARE_TYPE == 0) {
            SHARE_TYPE = 1;
        }
        this.content = content;
    }

    public String getPicPath() {
        return picPath;
    }

    public void setPicPath(String picPath) {
        if (SHARE_TYPE == 0) {
            SHARE_TYPE = 2;
        }
        if (SHARE_TYPE == 1) {
            Log.e("HLShareParams", "分享文字时，图片参数不能同时传入，拦截参数设置");
            return;
        }
        this.picPath = picPath;
    }

    public String getShareUrl() {
        return shareUrl;
    }

    public void setShareUrl(String shareUrl) {
        if (SHARE_TYPE == 0) {
            SHARE_TYPE = 3;
        }

        if (SHARE_TYPE == 1) {
            Log.e("HLShareParams", "分享文字时，链接参数不能同时传入，拦截参数设置");
            return;
        }

        if (SHARE_TYPE == 2) {
            Log.e("HLShareParams", "分享图片时，链接参数不能同时传入，拦截参数设置");
            return;
        }

        this.shareUrl = shareUrl;
    }

    @Override
    public String toString() {
        return "HLShareParams{" +
                "title='" + title + '\'' +
                ", content='" + content + '\'' +
                ", picPath='" + picPath + '\'' +
                ", shareUrl='" + shareUrl + '\'' +
                '}';
    }
}
