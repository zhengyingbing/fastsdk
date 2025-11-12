package com.hoolai.access.open.fastaccess.announcement;

import android.annotation.SuppressLint;
import android.content.Context;

import androidx.annotation.ColorRes;
import androidx.core.content.ContextCompat;

import com.hoolai.access.open.fastaccess.utils.ResUtils;
/**
 * @author: zyb
 * @desc: 公告主题实体
 * @date:
 */
public class AnnouncementTheme {

    private Context context;
    private @ColorRes int bgStartColor;
    private @ColorRes int bgEndColor;
    private @ColorRes int lineColor;
    private @ColorRes int textColor;
    private @ColorRes int textSelectedColor;
    private @ColorRes int menuSelectedColor;
    private String bgUrl;
    private int closeBtnId;

    private AnnouncementTheme(Builder builder, Context context) {
        this.bgStartColor = builder.bgStartColor;
        this.bgEndColor = builder.bgEndColor;
        this.lineColor = builder.lineColor;
        this.textColor = builder.textColor;
        this.textSelectedColor = builder.textSelectedColor;
        this.menuSelectedColor = builder.menuSelectedColor;
        this.bgUrl = builder.bgUrl;
        this.context = context;
    }

    public int getBgStartColor() {
        return ContextCompat.getColor(context, bgStartColor);
    }

    public void setBgStartColor(int bgStartColor) {
        this.bgStartColor = bgStartColor;
    }

    public int getBgEndColor() {
        return ContextCompat.getColor(context, bgEndColor);
    }

    public void setBgEndColor(int bgEndColor) {
        this.bgEndColor = bgEndColor;
    }

    public int getLineColor() {
        return ContextCompat.getColor(context, lineColor);
    }

    public void setLineColor(int lineColor) {
        this.lineColor = lineColor;
    }

    public int getTextColor() {
        return ContextCompat.getColor(context, textColor);
    }

    public void setTextColor(int textColor) {
        this.textColor = textColor;
    }

    public int getTextSelectedColor() {
        return ContextCompat.getColor(context, textSelectedColor);
    }

    public void setTextSelectedColor(int textSelectedColor) {
        this.textSelectedColor = textSelectedColor;
    }

    public int getMenuSelectedColor() {
        return ContextCompat.getColor(context, menuSelectedColor);
    }

    public void setMenuSelectedColor(int menuSelectedColor) {
        this.menuSelectedColor = menuSelectedColor;
    }

    public String getBgUrl() {
        return bgUrl;
    }

    public void setBgUrl(String bgUrl) {
        this.bgUrl = bgUrl;
    }

    public static class Builder {
        private @ColorRes int bgStartColor = ResUtils.getColorId("hl_announcement_bg_start_1");
        private @ColorRes int bgEndColor = ResUtils.getColorId("hl_announcement_bg_end_1");
        private @ColorRes int lineColor = ResUtils.getColorId("hl_announcement_line_1");
        private @ColorRes int textColor = ResUtils.getColorId("hl_announcement_text_2");
        private @ColorRes int textSelectedColor = ResUtils.getColorId("hl_announcement_text_selected_2");
        private @ColorRes int menuSelectedColor = ResUtils.getColorId("hl_announcement_menu_selected_2");
        private String bgUrl;

        @SuppressLint("ResourceAsColor")
        public Builder bgStartColor(@ColorRes int bgStartColor) {
            if (bgStartColor == 0) {
                bgStartColor = android.R.color.black;
            }
            this.bgStartColor = bgStartColor;
            return this;
        }
        public Builder bgEndColor(@ColorRes int bgEndColor) {
            if (bgEndColor == 0) {
                bgEndColor = android.R.color.black;
            }
            this.bgEndColor = bgEndColor;
            return this;
        }

        public Builder lineColor(@ColorRes int lineColor) {
            if (lineColor == 0) {
                lineColor = android.R.color.darker_gray;
            }
            this.lineColor = lineColor;
            return this;
        }

        public Builder textColor(@ColorRes int textColor) {
            if (textColor == 0) {
                textColor = android.R.color.white;
            }
            this.textColor = textColor;
            return this;
        }

        public Builder textSelectedColor(@ColorRes int textSelectedColor) {
            if (textSelectedColor == 0) {
                textSelectedColor = android.R.color.holo_orange_light;
            }
            this.textSelectedColor = textSelectedColor;
            return this;
        }

        public Builder menuSelectedColor(@ColorRes int menuSelectedColor) {
            if (menuSelectedColor == 0) {
                menuSelectedColor = android.R.color.black;
            }
            this.menuSelectedColor = menuSelectedColor;
            return this;
        }

        public Builder bgUrl(String bgUrl) {
            this.bgUrl = bgUrl;
            return this;
        }

        public AnnouncementTheme build(Context context) {
            return new AnnouncementTheme(this, context);
        }
    }


}
