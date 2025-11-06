package com.hoolai.access.open.fastaccess.share;
/**
 * @author: zyb
 * @desc: 分享实体类
 *      注意：分享图片/文字时，勿传链接；分享文字时，勿传链接和图片
 * @date:
 */
public class HLShareParams {

    private String title;
    private String content;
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
