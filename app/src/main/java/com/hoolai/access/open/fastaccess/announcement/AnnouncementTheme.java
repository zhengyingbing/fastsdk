package com.hoolai.access.open.fastaccess.announcement;

import android.annotation.SuppressLint;
import android.graphics.Color;

import androidx.annotation.ColorInt;

import com.hoolai.access.open.fastaccess.utils.ResUtils;
/**
 * @author: zyb
 * @desc: 公告主题实体
 * @date:
 */
public class AnnouncementTheme {

    // 容器背景
    private @ColorInt int bgStartColor;
    private @ColorInt int bgEndColor;
    private String bgImgUrl;
    private float bgTransparent;

    // 顶部标题
    private @ColorInt int titleColor;
    private int titleSize;
    private int titleWeight;

    // item标题
    private @ColorInt int itemColor;
    private int itemSize;
    private int itemWeight;

    // item按钮
    private @ColorInt int itemBgColor;
    private String itemBgImgUrl;
    private float itemBgTransparent;

    // item选中设置
    private @ColorInt int itemSelectColor;
    private @ColorInt int itemSelectBgColor;
    private String itemSelectBgImg;//暂时未定是网络地址还是本地路径

    // 分割线颜色
    private @ColorInt int lineColor;
    // webview父布局背景色
    private @ColorInt int detailBgColor;
    private float detailBgTransparent;

    private AnnouncementTheme(Builder builder) {
        this.bgStartColor = builder.bgStartColor;
        this.bgEndColor = builder.bgEndColor;
        this.bgImgUrl = builder.bgImgUrl;
        this.bgTransparent = builder.bgTransparent;
        this.titleColor = builder.titleColor;
        this.titleSize = builder.titleSize;
        this.titleWeight = builder.titleWeight;
        this.itemColor = builder.itemColor;
        this.itemSize = builder.itemSize;
        this.itemWeight = builder.itemWeight;
        this.itemBgColor = builder.itemBgColor;
        this.itemBgImgUrl = builder.itemBgImgUrl;
        this.itemBgTransparent = builder.itemBgTransparent;
        this.itemSelectColor = builder.itemSelectColor;
        this.itemSelectBgColor = builder.itemSelectBgColor;
        this.itemSelectBgImg = builder.itemSelectBgImage;
        this.lineColor = builder.lineColor;
        this.detailBgColor = builder.detailBgColor;
        this.detailBgTransparent = builder.detailBgTransparent;
    }

    public int getBgStartColor() {
        return bgStartColor;
    }

    public int getBgEndColor() {
        return bgEndColor;
    }

    public String getBgImgUrl() {
        return bgImgUrl;
    }

    public float getBgTransparent() {
        return bgTransparent;
    }

    public int getTitleColor() {
        return titleColor;
    }

    public int getTitleSize() {
        return titleSize;
    }

    public int getTitleWeight() {
        return titleWeight;
    }

    public int getItemColor() {
        return itemColor;
    }

    public int getItemSize() {
        return itemSize;
    }

    public int getItemWeight() {
        return itemWeight;
    }

    public int getItemBgColor() {
        return itemBgColor;
    }

    public String getItemBgImgUrl() {
        return itemBgImgUrl;
    }

    public float getItemBgTransparent() {
        return itemBgTransparent;
    }

    public int getItemSelectColor() {
        return itemSelectColor;
    }

    public int getItemSelectBgColor() {
        return itemSelectBgColor;
    }

    public String getItemSelectBgImg() {
        return itemSelectBgImg;
    }

    public int getLineColor() {
        return lineColor;
    }

    public int getDetailBgColor() {
        return detailBgColor;
    }

    public float getDetailBgTransparent() {
        return detailBgTransparent;
    }

    public static class Builder {

        // 容器背景
        private @ColorInt int bgStartColor = ResUtils.getColorId("hl_announcement_bg_start_1");
        private @ColorInt int bgEndColor = ResUtils.getColorId("hl_announcement_bg_end_1");
        private String bgImgUrl;
        private float bgTransparent = 0.5f;

        // 顶部标题
        private @ColorInt int titleColor = ResUtils.getColorId("hl_announcement_text_2");
        private int titleSize = 14;
        private int titleWeight;

        // item标题
        private @ColorInt int itemColor = ResUtils.getColorId("hl_announcement_text_2");
        private int itemSize = 10;
        private int itemWeight;

        // item按钮
        private @ColorInt int itemBgColor = ResUtils.getColorId("hl_announcement_menu_selected_2");
        private String itemBgImgUrl;
        private float itemBgTransparent = 0.5f;

        // item选中颜色
        private @ColorInt int itemSelectColor;
        private @ColorInt int itemSelectBgColor;
        private String itemSelectBgImage;

        // 分割线颜色
        private @ColorInt int lineColor = ResUtils.getColorId("hl_announcement_line_1");

        private @ColorInt int detailBgColor;
        private float detailBgTransparent = 0.5f;

        @SuppressLint("ResourceAsColor")
        public Builder bgStartColor(@ColorInt int bgStartColor) {
            if (bgStartColor == 0) {
                bgStartColor = Color.parseColor("000000");
            }
            this.bgStartColor = bgStartColor;
            return this;
        }

        public Builder bgEndColor(@ColorInt int bgEndColor) {
            if (bgEndColor == 0) {
                bgEndColor = Color.parseColor("000000");
            }
            this.bgEndColor = bgEndColor;
            return this;
        }

        public Builder bgImgUrl(String url) {
            this.bgImgUrl = url;
            return this;
        }

        public Builder bgTransparent(float trans) {
            this.bgTransparent = trans;
            return this;
        }

        public Builder titleColor(@ColorInt int color) {
            this.titleColor = color;
            return this;
        }

        public Builder titleSize(int size) {
            this.titleSize = size;
            return this;
        }

        public Builder titleWeight(int weight) {
            this.titleWeight = weight;
            return this;
        }

        public Builder itemColor(@ColorInt int color) {
            this.itemColor = color;
            return this;
        }

        public Builder itemSize(int size) {
            this.itemSize = size;
            return this;
        }

        public Builder itemWeight(int weight) {
            this.itemWeight = weight;
            return this;
        }

        public Builder itemBgColor(@ColorInt int color) {
            this.itemBgColor = color;
            return this;
        }

        public Builder itemBgImgUrl(String url) {
            this.itemBgImgUrl = url;
            return this;
        }

        public Builder itemBgTransparent(float trans) {
            this.itemBgTransparent = trans;
            return this;
        }

        public Builder itemSelectColor(@ColorInt int color) {
            this.itemSelectColor = color;
            return this;
        }

        public Builder itemSelectBgColor(@ColorInt int color) {
            this.itemSelectBgColor = color;
            return this;
        }

        public Builder itemSelectBgImage(String bgImgUrl) {
            this.itemSelectBgImage = bgImgUrl;
            return this;
        }

        public Builder lineColor(@ColorInt int lineColor) {
            if (lineColor == 0) {
                lineColor = Color.parseColor("#8F8888");
            }
            this.lineColor = lineColor;
            return this;
        }

        public Builder detailBgColor(@ColorInt int bgColor) {
            if (bgColor == 0) {
                lineColor = Color.parseColor("#8F8888");
            }
            this.detailBgColor = bgColor;
            return this;
        }

        public Builder detailBgTransparent(float bgTransparent) {
            this.detailBgTransparent = bgTransparent;
            return this;
        }

        public AnnouncementTheme build() {
            return new AnnouncementTheme(this);
        }
    }


}
