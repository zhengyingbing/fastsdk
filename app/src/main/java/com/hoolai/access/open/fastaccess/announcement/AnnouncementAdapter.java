package com.hoolai.access.open.fastaccess.announcement;

import android.annotation.SuppressLint;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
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
import java.util.Arrays;
import java.util.List;

/**
 * @author: zyb
 * @desc: 横屏公告左侧列表适配器
 * @date:
 */
public class AnnouncementAdapter extends RecyclerView.Adapter<AnnouncementAdapter.MyViewHolder> {
    private final List<AnnouncementResult> data = new ArrayList<>();
    private int selectedPosition = 0;
    private final AnnouncementTheme theme;

    private OnItemClickListener onItemClickListener;

    public AnnouncementAdapter(AnnouncementTheme theme) {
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
        GradientDrawable drawable = new GradientDrawable();
        int cornerRadius = 20;
        int count = getItemCount();
        float[] radii = new float[8];
        if (count == 1) {
            Arrays.fill(radii, cornerRadius);
        } else if (position == 0) {
            // 第一个 item：左上+右上圆角
            radii[0] = cornerRadius;
            // top-left
            radii[1] = cornerRadius;
            radii[2] = cornerRadius;
            // top-right
            radii[3] = cornerRadius;
        } else if (position == count - 1) {
            // 最后一个 item：左下+右下圆角
            radii[4] = cornerRadius;
            // bottom-right
            radii[5] = cornerRadius;
            radii[6] = cornerRadius;
            // bottom-left
            radii[7] = cornerRadius;
        }
        drawable.setCornerRadii(radii);

        holder.tv.setText(data.get(position).getTitle());
        holder.tv.setTextColor(theme.getItemColor());
        holder.tv.setTypeface(null, Typeface.BOLD);

        if (position == selectedPosition) {
            drawable.setColor(theme.getItemSelectBgColor());
        } else {
            drawable.setColor(Color.parseColor("#00000000"));
        }
        holder.layoutItem.setBackground(drawable);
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

    public static class MyViewHolder extends RecyclerView.ViewHolder {

        TextView tv;
        LinearLayout layoutItem;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            tv = itemView.findViewById(ResUtils.getViewId("left_item_title"));
            layoutItem = itemView.findViewById(ResUtils.getViewId("left_item_layout"));
        }
    }

    public void addContent(List<AnnouncementResult> list) {
        data.addAll(list);
    }

    public void setSelectedPosition(int position) {
        this.selectedPosition = position;
    }

    // Item点击监听接口
    public interface OnItemClickListener {
        void onItemClick(int position, AnnouncementResult result);
    }


    public void setOnItemClickListener(OnItemClickListener listener) {
        this.onItemClickListener = listener;
    }
}