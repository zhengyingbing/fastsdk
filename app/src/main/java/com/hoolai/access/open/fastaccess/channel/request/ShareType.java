package com.hoolai.access.open.fastaccess.channel.request;

public enum ShareType {
    /**
     * qq分享
     */
    QQ(1, "QQ分享"),
    /**
     * 微信分享
     */
    WX(2, "微信分享"),
    /**
     * 懂球帝分享
     */
    DQD(3, "懂球帝分享"),
    /**
     * facebook分享
     */
    FACEBOOK(4, "Facebook分享"),
    /**
     * 系统分享
     */
    SYSTEM(5, "系统分享");

    private int type;
    private String desc;

    ShareType(int type, String desc) {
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

    public enum ChildType{
        /**
         * 微信聊天
         */
        WX_CHAT(11, "微信聊天"),
        WX_CIRCLE(12, "微信朋友圈"),
        WX_FAVORITES(13, "微信收藏"),
        QQ_TEXT_AND_QQZONE(21, "分享文字且同步到到QQ空间"),
        QQ_IMG_AND_QQZONE(22, "分享图片且同步到到QQ空间"),
        QQ_TEXT(23, "分享文字"),
        QQ_IMG(24, "分享图片"),
        DQD(31, "懂球帝"),
        FACEBOOK_LINK(41, "facebook链接"),
        FACEBOOK_IMG(42, "facebook图片"),
        FACEBOOK_VIDEO(43, "facebook视频"),
        SYSTEM_TEXT(51, "系统分享文字链接"),
        SYSTEM_IMG(52, "系统分享图片"),
        SYSTEM_FILE(53, "系统分享文件"),
        ;
        private int childType;
        private String childDesc;
        ChildType(int childType, String childDesc) {
            this.childType = childType;
            this.childDesc = childDesc;
        }

        public int getChildType() {
            return childType;
        }

        public void setChildType(int childType) {
            this.childType = childType;
        }

        public String getChildDesc() {
            return childDesc;
        }

        public void setChildDesc(String childDesc) {
            this.childDesc = childDesc;
        }
    }
}
