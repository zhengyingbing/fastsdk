package com.hoolai.access.open.fastaccess.announcement;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.hoolai.access.open.fastaccess.channel.result.AnnouncementResult;
import com.hoolai.access.open.fastaccess.utils.ResUtils;

import java.util.ArrayList;
import java.util.List;
/**
 * @author: zyb
 * @desc: 左侧公告列表适配器
 * @date:
 */
public class AnnouncementAdapter extends RecyclerView.Adapter<AnnouncementAdapter.MyViewHolder> {
    private final List<AnnouncementResult> data = new ArrayList<>();
    private int selectedPosition = 0;
    private final Context context;
    private final AnnouncementTheme theme;

    private OnItemClickListener onItemClickListener;

    public AnnouncementAdapter(Context context, AnnouncementTheme theme) {
        this.context = context;
        this.theme = theme;
    }

    @NonNull
    @Override
    public AnnouncementAdapter.MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(ResUtils.getLayoutId("item_announcement_left"), parent, false);
        return new MyViewHolder(v);
    }

    @SuppressLint("NotifyDataSetChanged")
    @Override
    public void onBindViewHolder(@NonNull AnnouncementAdapter.MyViewHolder holder, @SuppressLint("RecyclerView") int position) {
//        Typeface titleTypeface = Typeface.createFromAsset(context.getAssets(), "fonts/title.ttf");
//        holder.tv.setTypeface(titleTypeface);
        holder.tv.setText(data.get(position).getTitle());
        if (position == selectedPosition) {
            int itemColor = theme.getItemSelectColor();
            if (itemColor !=0){
                holder.tv.setTextColor(itemColor);
            }else{
                holder.tv.setTextColor(theme.getItemColor());
            }
            int itemSelectBgColor = theme.getItemSelectBgColor();
            if (itemSelectBgColor!=0){
                holder.layoutItem.setBackgroundColor(itemSelectBgColor);
            }else{
                holder.layoutItem.setBackgroundColor(theme.getItemBgColor());
            }
        } else {
            holder.tv.setTextColor(theme.getItemColor());
            holder.layoutItem.setBackgroundColor(Color.parseColor("#00000000"));
        }
        holder.itemView.setOnClickListener(v -> {
            if (onItemClickListener != null) {
                selectedPosition = position;
                notifyDataSetChanged(); // 刷新以显示选中效果
                onItemClickListener.onItemClick(position, data.get(position));
            }
        });
    }

    @Override
    public int getItemCount() {
        return data.size();
    }

    public class MyViewHolder extends RecyclerView.ViewHolder{

        TextView tv;
        LinearLayout layoutItem;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            tv = itemView.findViewById(ResUtils.getViewId("left_item_title"));
            layoutItem = itemView.findViewById(ResUtils.getViewId("left_item_layout"));
        }
    }
    public void addContent(List<AnnouncementResult> list){
        data.addAll(list);
        notifyDataSetChanged();
    }

    public void setSelectedPosition(int position) {
        this.selectedPosition = position;
        notifyDataSetChanged();
    }

    // Item点击监听接口
    public interface OnItemClickListener {
        void onItemClick(int position, AnnouncementResult result);
    }


    public void setOnItemClickListener(OnItemClickListener listener) {
        this.onItemClickListener = listener;
    }
}