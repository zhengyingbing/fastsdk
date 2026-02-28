//package com.hoolai.access.open.fastaccess.zoneserver;
//
//import android.annotation.SuppressLint;
//import android.content.Context;
//import android.graphics.Color;
//import android.text.TextUtils;
//import android.view.LayoutInflater;
//import android.view.View;
//import android.view.ViewGroup;
//
//import androidx.annotation.NonNull;
//import androidx.recyclerview.widget.RecyclerView;
//
//import com.hoolai.access.open.fastaccess.announcement.AnnouncementTheme;
//import com.hoolai.access.open.fastaccess.announcement.AnnouncementThemeManager;
//import com.hoolai.access.open.fastaccess.utils.ResUtils;
//import com.hoolai.access.open.fastaccess.utils.ScreenUtils;
//
//import java.util.ArrayList;
//import java.util.List;
//
//public class ServerRightAdapter extends RecyclerView.Adapter<ServerRightAdapter.MyViewHolder> {
//    private final List<HLServerInfo> data = new ArrayList<>();
//    private int selectedPosition = 0;
//    private final Context context;
//    //    private final Typeface titleTypeface;
//    private final int selectedColor;
//    private final int normalColor;
//    private AnnouncementTheme theme;
//    private OnItemClickListener onItemClickListener;
//
//    public ServerRightAdapter(Context context) {
//        this.context = context;
//        theme = AnnouncementThemeManager.getInstance().getCurrentTheme();
////        titleTypeface = Typeface.createFromAsset(context.getAssets(), "fonts/title.ttf");
//        selectedColor = Color.parseColor("#111111");
//        normalColor = Color.parseColor("#333333");
////        selectedColor = theme.getBgEndColor();
////        normalColor = theme.getBgStartColor();
//    }
//
//    @NonNull
//    @Override
//    public ServerRightAdapter.MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
//        View v = LayoutInflater.from(parent.getContext()).inflate(ResUtils.getLayoutId("item_server_right"), parent, false);
//        MyViewHolder holder = new MyViewHolder(v);
//        holder.hlServerButton.setTextClickListener(new HLServerButton.OnTextClickListener() {
//            @Override
//            public void onTextClick() {
//                if (onItemClickListener != null) {
//                    int position = holder.getBindingAdapterPosition();
//                    if (position != RecyclerView.NO_POSITION && onItemClickListener != null && position != selectedPosition) {
//                        setSelectedPosition(position);
//                        onItemClickListener.onItemClick(position, data.get(position));
//                    }
//                }
//            }
//        });
//        return holder;
//    }
//
//    @SuppressLint("NotifyDataSetChanged")
//    @Override
//    public void onBindViewHolder(@NonNull ServerRightAdapter.MyViewHolder holder, @SuppressLint("RecyclerView") int position) {
//        HLServerInfo serverInfo = data.get(position);
//        holder.hlServerButton.setServerText(serverInfo.getServerName());
//        String roleText = serverInfo.getLevel() == -1 ? "" : "Lv." + serverInfo.getLevel() + " " + serverInfo.getRoleName();
//        holder.hlServerButton.setRoleText(roleText);
//        holder.hlServerButton.setRoleTextColor(Color.parseColor("#eeeeee"));
//        holder.hlServerButton.setServerTextColor(Color.parseColor("#eeeeee"));
//        holder.hlServerButton.setLeftImgSize(ScreenUtils.dp2px(context, 10));
//        holder.hlServerButton.setBgColor(position == selectedPosition ? selectedColor : normalColor);
////        holder.hlServerButton.setBackgroundColor(position == selectedPosition ? selectedColor : normalColor);
//        String tag = serverInfo.getServerTag();
//
//        if (serverInfo.isMaintain()) {
//            holder.hlServerButton.setStatusBgColor(Color.parseColor("#aaaaaa"));
//            holder.hlServerButton.setStatus("维护");
//        } else {
//            holder.hlServerButton.setStatus(tag);
//            if (TextUtils.equals(tag, "推荐")) {
//                holder.hlServerButton.setStatusBgColor(Color.parseColor("#15BD18"));
//            } else if (TextUtils.equals(tag, "火爆")) {
//                holder.hlServerButton.setStatusBgColor(Color.parseColor("#ff0000"));
//            } else if (TextUtils.equals(tag, "爆满")) {
//                holder.hlServerButton.setStatusBgColor(Color.parseColor("#A51818"));
//            } else if (TextUtils.equals(tag, "繁忙")) {
//                holder.hlServerButton.setStatusBgColor(Color.parseColor("#ECB937"));
//            } else if (TextUtils.equals(tag, "新服")) {
//                holder.hlServerButton.setStatusBgColor(Color.parseColor("#5288C3"));
//            }
//        }
//
////        holder.hlServerButton.setStatusDrawable(drawable1);
////        if (TextUtils.equals(serverInfo.getServerStatus(), "维护")) {
////            holder.hlServerButton.setColorFilter(ResUtils.getColorId("icon_grey"));
////        } else if (TextUtils.equals(serverInfo.getServerStatus(), "流畅")) {
////            holder.hlServerButton.setColorFilter(ResUtils.getColorId("icon_green"));
////        } else if (TextUtils.equals(serverInfo.getServerStatus(), "拥挤")) {
////            holder.hlServerButton.setColorFilter(ResUtils.getColorId("icon_yellow"));
////        } else if (TextUtils.equals(serverInfo.getServerStatus(), "繁忙")) {
////            holder.hlServerButton.setColorFilter(ResUtils.getColorId("icon_red"));
////        } else {
////            holder.hlServerButton.setColorFilter(ResUtils.getColorId("icon_green"));
////        }
//
//    }
//
//    @Override
//    public int getItemCount() {
//        return data.size();
//    }
//
//    public static class MyViewHolder extends RecyclerView.ViewHolder {
//
//        HLServerButton hlServerButton;
//
//        public MyViewHolder(@NonNull View itemView) {
//            super(itemView);
//            hlServerButton = itemView.findViewById(ResUtils.getViewId("item_server_button"));
//        }
//    }
//
//    public void addContent(List<HLServerInfo> list) {
//        data.addAll(list);
//    }
//
//    public void setContent(List<HLServerInfo> list) {
//        data.clear();
//        data.addAll(list);
//        selectedPosition = 0;
//
//        notifyDataSetChanged();
//    }
//
//    public void setSelectedPosition(int position) {
//        int oldPos = this.selectedPosition;
//        this.selectedPosition = position;
//        if (oldPos != -1) {
//            notifyItemChanged(oldPos);
//        }
//        notifyItemChanged(selectedPosition);
//    }
//
//    // Item点击监听接口
//    public interface OnItemClickListener {
//        void onItemClick(int position, HLServerInfo serverInfo);
//    }
//
//
//    public void setOnItemClickListener(OnItemClickListener listener) {
//        this.onItemClickListener = listener;
//    }
//}