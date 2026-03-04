//package com.hoolai.access.open.fastaccess.announcement;
//
//import android.content.Context;
//
//import com.hoolai.access.open.fastaccess.utils.ResUtils;
//
//import java.util.HashMap;
//import java.util.Map;
//
///**
// * @author: zyb
// * @desc: 公告主题管理器
// * @date:
// */
//public class AnnouncementThemeManager {
//    private static AnnouncementThemeManager instance;
//    private AnnouncementTheme currentTheme;
//    private Map<String, AnnouncementTheme> themes = new HashMap<>();
//
//    // 私有构造器
//    private AnnouncementThemeManager() {
//    }
//
//    // 获取单例实例
//    public static synchronized AnnouncementThemeManager getInstance() {
//        if (instance == null) {
//            instance = new AnnouncementThemeManager();
//        }
//        return instance;
//    }
//
//    public void initializeThemes(Context context) {
//        themes.put("1", createTheme("1"));
//        // 添加更多主题...
//        currentTheme = themes.get("1");
//    }
//
//    // 获取当前主题
//    public AnnouncementTheme getCurrentTheme() {
//        return currentTheme;
//    }
//
//    public void switchTheme(String themeId) {
//        currentTheme = themes.get(themeId);
//        if (currentTheme == null) {
//            currentTheme = themes.get("1");
//        }
//    }
//
//    public void addTheme(AnnouncementTheme theme) {
//        themes.put("2", theme);
//        currentTheme = themes.get("2");
//    }
//
//    private AnnouncementTheme createTheme(String themeId) {
//        return new AnnouncementTheme.Builder()
//                .bgStartColor(ResUtils.getColorId("hl_announcement_bg_start_" + themeId))
//                .bgEndColor(ResUtils.getColorId("hl_announcement_bg_end_" + themeId))
//                .titleColor(ResUtils.getColorId("hl_announcement_text_" + themeId))
//                .itemColor(ResUtils.getColorId("hl_announcement_text_" + themeId))
//                .lineColor(ResUtils.getColorId("hl_announcement_line_" + themeId))
//                .itemBgColor(ResUtils.getColorId("hl_announcement_menu_selected_" + themeId)).build();
//    }
//}
