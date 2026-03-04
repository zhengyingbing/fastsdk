//package com.hoolai.access.open.fastaccess.zoneserver;
//
//import android.app.Dialog;
//import android.content.Context;
//import android.content.res.Configuration;
//import android.graphics.Color;
//import android.graphics.Typeface;
//import android.graphics.drawable.GradientDrawable;
//import android.os.Build;
//import android.os.Bundle;
//import android.util.DisplayMetrics;
//import android.view.Gravity;
//import android.view.View;
//import android.view.Window;
//import android.view.WindowManager;
//import android.widget.Button;
//import android.widget.LinearLayout;
//import android.widget.TextView;
//
//import androidx.annotation.NonNull;
//import androidx.core.content.ContextCompat;
//import androidx.recyclerview.widget.GridLayoutManager;
//import androidx.recyclerview.widget.LinearLayoutManager;
//import androidx.recyclerview.widget.RecyclerView;
//
//import com.access.platform.library.model.ServerInfo;
//import com.access.platform.library.model.ZoneInfo;
//import com.hoolai.access.open.fastaccess.announcement.AnnouncementTheme;
//import com.hoolai.access.open.fastaccess.announcement.AnnouncementThemeManager;
//import com.hoolai.access.open.fastaccess.utils.Logger;
//import com.hoolai.access.open.fastaccess.utils.ResUtils;
//import com.hoolai.access.open.fastaccess.utils.ScreenUtils;
//import com.hoolai.access.open.fastaccess.utils.ThreadPoolManager;
//
//import java.util.ArrayList;
//import java.util.List;
//
//public class ServerListDialog extends Dialog {
//
//    private final Context context;
//    private final List<HLZoneInfo> zoneInfoList;
//    private boolean isLandscape = false;
//    private AnnouncementTheme theme;
//    private HLServerInfo currentServerInfo;
//
//    public ServerListDialog(@NonNull Context context, List<HLZoneInfo> list) {
//        super(context, ResUtils.getStyleId("GameDialogStyle"));
//        this.context = context;
//        this.zoneInfoList = list;
//        setCancelable(true);
//        setCanceledOnTouchOutside(true);
//    }
//
//    @Override
//    protected void onCreate(Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//        requestWindowFeature(Window.FEATURE_NO_TITLE);
//        theme = AnnouncementThemeManager.getInstance().getCurrentTheme();
//        setContentView(ResUtils.getLayoutId("dialog_server_list"));
//        setFixedSize();
//        setupView();
//
//    }
//
//    /**
//     * 设置固定的宽高尺寸
//     */
//    private void setFixedSize() {
//        DisplayMetrics displayMetrics = context.getResources().getDisplayMetrics();
//        int screenWidth = displayMetrics.widthPixels;
//        int screenHeight = displayMetrics.heightPixels;
//        isLandscape = context.getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE;
//
//        Window window = getWindow();
//        if (window != null) {
//            WindowManager.LayoutParams params = window.getAttributes();
//            // 计算固定尺寸
//            int dialogWidth = (int) (isLandscape ? screenWidth : screenWidth * 0.9);
//            ;
//            int dialogHeight = (int) (isLandscape ? screenHeight * 0.8 : screenHeight * 0.6);
//
//            params.width = dialogWidth;
//            params.height = dialogHeight;
//            params.gravity = Gravity.CENTER;
//            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
//                // 移除窗口周围的阴影
//                window.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
//            }
//            window.setAttributes(params);
//        }
//    }
//
//    private void setupView() {
//        LinearLayout parentLayout = findViewById(ResUtils.getViewId("dialog_server_layout"));
//
////        Bitmap bitmap = BitmapFactory.decodeResource(context.getResources(), ResUtils.getMipmapId("dialog_bg"));
////        parentLayout.setBackground(new RoundBitmap(bitmap, 20));
//        GradientDrawable layoutDrawable = new GradientDrawable();
//        layoutDrawable.setCornerRadius(20);
//        layoutDrawable.setGradientType(GradientDrawable.LINEAR_GRADIENT);
//        layoutDrawable.setGradientRadius(800);
//        layoutDrawable.setColors(new int[]{
//                ContextCompat.getColor(context, ResUtils.getColorId("hl_announcement_bg_start_1")),
//                ContextCompat.getColor(context, ResUtils.getColorId("hl_announcement_bg_end_1"))
//        });
//        parentLayout.setBackground(layoutDrawable);
//        RecyclerView leftRecyclerView = findViewById(ResUtils.getViewId("dialog_server_left_recyclerview"));
//        leftRecyclerView.setLayoutManager(new LinearLayoutManager(context, LinearLayoutManager.VERTICAL, false));
//        RecyclerView rightRecyclerView = findViewById(ResUtils.getViewId("dialog_server_right_recyclerview"));
//        RecyclerView rightTopRecyclerView = findViewById(ResUtils.getViewId("dialog_server_right_top_recyclerview"));
//        if (isLandscape) {
//            rightTopRecyclerView.setLayoutManager(new GridLayoutManager(context, 3));
//            rightRecyclerView.setLayoutManager(new GridLayoutManager(context, 3));
//        } else {
//            rightTopRecyclerView.setLayoutManager(new LinearLayoutManager(context, LinearLayoutManager.VERTICAL, false));
//            rightRecyclerView.setLayoutManager(new LinearLayoutManager(context, LinearLayoutManager.VERTICAL, false));
//        }
////        leftRecyclerView.setLayoutManager(new LinearLayoutManager(context, LinearLayoutManager.VERTICAL, false));
//
//        TextView titleView = findViewById(ResUtils.getViewId("dialog_server_title"));
//        titleView.setTextColor(Color.parseColor("#eeeeee"));
//
//        Button startGame = findViewById(ResUtils.getViewId("dialog_server_start"));
//
//        GradientDrawable btnDrawable = new GradientDrawable();
//        btnDrawable.setCornerRadius(20);
//        btnDrawable.setGradientType(GradientDrawable.LINEAR_GRADIENT);
////        btnDrawable.setGradientRadius(80);
//        btnDrawable.setColors(new int[]{
//                Color.parseColor("#aaaaaa"),
//                Color.parseColor("#cccccc")
//        });
//        startGame.setBackground(btnDrawable);
//        startGame.setTypeface(Typeface.DEFAULT_BOLD);
//        startGame.setTextSize(18);
//
//        LinearLayout lastSeverLayout = findViewById(ResUtils.getViewId("dialog_server_top_layout"));
////        HLServerButton lastServerItem = findViewById(ResUtils.getViewId("dialog_server_top_item"));
//        TextView lastSeverTitle = findViewById(ResUtils.getViewId("dialog_server_top_title"));
//        lastSeverTitle.setTextColor(Color.parseColor("#eeeeee"));
////        HLServerInfo serverInfo = zoneInfoList.get(0).getServerInfoList().get(0);
////        lastServerItem.setServerText(serverInfo.getServerName());
////        String roleText = serverInfo.getLevel() == -1 ? "" : "Lv." + serverInfo.getLevel() + " " + serverInfo.getRoleName();
////        lastServerItem.setRoleText(roleText);
////        lastServerItem.setRoleTextColor(Color.parseColor("#eeeeee"));//t1heme.getItemColor()
////        lastServerItem.setServerTextColor(Color.parseColor("#eeeeee"));
////        lastServerItem.setLeftImgSize(ScreenUtils.dp2px(context, 10));
////        lastServerItem.setBackgroundColor(theme.getBgEndColor());
//
//        HLServerButton topLeftBtn = findViewById(ResUtils.getViewId("button_top_left"));
//        HLServerButton topRightBtn = findViewById(ResUtils.getViewId("button_top_right"));
//        HLServerButton bottomLeftBtn = findViewById(ResUtils.getViewId("button_bottom_left"));
//        HLServerButton bottomRightBtn = findViewById(ResUtils.getViewId("button_bottom_right"));
//        HLServerButton[] serverButtons = {topLeftBtn, topRightBtn, bottomLeftBtn, bottomRightBtn};
//        for (HLServerButton serverButton : serverButtons) {
//            serverButton.setServerTextColor(Color.parseColor("#eeeeee"));
//            serverButton.hideStatus();
////            serverButton.setLeftImgSize(ScreenUtils.dp2px(context, 8));
////            serverButton.setServerTextSize(2);
//        }
//        topLeftBtn.setColorFilter(ContextCompat.getColor(context, ResUtils.getColorId("hl_zoneserver_green")));
//        topRightBtn.setColorFilter(ContextCompat.getColor(context, ResUtils.getColorId("hl_zoneserver_yellow")));
//        bottomLeftBtn.setColorFilter(ContextCompat.getColor(context, ResUtils.getColorId("hl_zoneserver_red")));
//        bottomRightBtn.setColorFilter(ContextCompat.getColor(context, ResUtils.getColorId("hl_zoneserver_grey")));
////        btnClose.setImageResource(theme.getCloseBtnId());
//        startGame.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                clickListener.enterGame(currentServerInfo);
//                dismiss();
//            }
//        });
//        // 右侧最近登录列表
//        ServerRightAdapter rightTopAdapter = new ServerRightAdapter(context);
//        if (zoneInfoList.size() == 0) {
//            Logger.i("大区数据为空");
//            return;
//        }
//        List<HLServerInfo> serverInfoList = zoneInfoList.get(0).getServerInfoList();
//        if (serverInfoList == null) {
//            Logger.i("服务器数据为空");
//            return;
//        }
//        if (serverInfoList.size() == 0) {
//            Logger.i("服务器数据为空");
//            return;
//        }
//        HLServerInfo serverInfo = zoneInfoList.get(0).getServerInfoList().get(0);
//        List<HLServerInfo> list = new ArrayList<>();
//        list.add(serverInfo);
//        rightTopAdapter.setContent(list);
//        rightTopRecyclerView.setAdapter(rightTopAdapter);
//
//        // 右侧服务器列表
//        ServerRightAdapter rightAdapter = new ServerRightAdapter(context);
//        rightAdapter.setContent(zoneInfoList.get(0).getServerInfoList());
//        rightRecyclerView.setAdapter(rightAdapter);
//        rightAdapter.setSelectedPosition(0);
//        rightAdapter.setOnItemClickListener(new ServerRightAdapter.OnItemClickListener() {
//            @Override
//            public void onItemClick(int position, HLServerInfo serverInfo) {
//                currentServerInfo = serverInfo;
//                Logger.i("选中了区服：" + serverInfo.getServerName());
//            }
//        });
//        currentServerInfo = zoneInfoList.get(0).getServerInfoList().get(0);
//
//        ServerLeftAdapter leftAdapter = new ServerLeftAdapter(context);
//        leftAdapter.setContent(zoneInfoList);
//        leftRecyclerView.setAdapter(leftAdapter);
//        leftAdapter.setOnItemClickListener(new ServerLeftAdapter.OnItemClickListener() {
//            @Override
//            public void onItemClick(int position, HLZoneInfo zoneInfo) {
//                Logger.i("点击了左侧位置：" + position);
//                if (position == 0) {
//                    lastSeverLayout.setVisibility(View.VISIBLE);
//                    List<HLServerInfo> list = new ArrayList<>();
//                    list.add(zoneInfo.getServerInfoList().get(0));
//                    rightTopAdapter.setContent(list);
//                } else {
//                    lastSeverLayout.setVisibility(View.GONE);
//                }
//                rightAdapter.setContent(zoneInfo.getServerInfoList());
//                currentServerInfo = zoneInfo.getServerInfoList().get(0);
//            }
//        });
//    }
//
//    private ClickListener clickListener;
//
//    public void setClickListener(ClickListener clickListener) {
//        this.clickListener = clickListener;
//    }
//
//    public interface ClickListener {
//        void enterGame(HLServerInfo serverInfo);
//    }
//
//}
