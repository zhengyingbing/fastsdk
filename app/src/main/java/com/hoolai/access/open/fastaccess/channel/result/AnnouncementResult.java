package com.hoolai.access.open.fastaccess.channel.result;

import java.util.Map;

/**
 * @author: zyb
 * @desc: 系统 更新 维护 活动公告
 * @date:
 */
public class AnnouncementResult {
    private String uniqueId;
    private String title;
    private String content;
    private Map<String, String> optInfo;
    private boolean isExpanded;

    public AnnouncementResult(String uniqueId, String title, String content) {
        this.uniqueId = uniqueId;
        this.title = title;
        this.content = content;
    }

    public String getUniqueId() {
        return uniqueId;
    }

    public void setUniqueId(String uniqueId) {
        this.uniqueId = uniqueId;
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

    public Map<String, String> getOptInfo() {
        return optInfo;
    }

    public void setOptInfo(Map<String, String> optInfo) {
        this.optInfo = optInfo;
    }

    public boolean isExpanded() {
        return isExpanded;
    }

    public void setExpanded(boolean expanded) {
        isExpanded = expanded;
    }
}
