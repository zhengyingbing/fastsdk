//package com.hoolai.access.open.fastaccess.zoneserver;
//
//import android.annotation.SuppressLint;
//import android.content.Context;
//import android.graphics.Color;
//import android.view.LayoutInflater;
//import android.view.View;
//import android.view.ViewGroup;
//import android.widget.TextView;
//
//import androidx.annotation.NonNull;
//import androidx.recyclerview.widget.RecyclerView;
//
//import com.hoolai.access.open.fastaccess.utils.ResUtils;
//
//import java.util.ArrayList;
//import java.util.List;
//
//public class ServerLeftAdapter extends RecyclerView.Adapter<ServerLeftAdapter.MyViewHolder> {
//    private final List<HLZoneInfo> data = new ArrayList<>();
//    private int selectedPosition = 0;
//    private final Context context;
//    private final int selectedColor;
//    private final int normalColor;
//
//    private OnItemClickListener onItemClickListener;
//
//    public ServerLeftAdapter(Context context) {
//        this.context = context;
////        titleTypeface = Typeface.createFromAsset(context.getAssets(), "fonts/title.ttf");
//        selectedColor = Color.parseColor("#6f333333");
//        normalColor = Color.parseColor("#00000000");
//    }
//
//    @NonNull
//    @Override
//    public ServerLeftAdapter.MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
//        View v = LayoutInflater.from(parent.getContext()).inflate(ResUtils.getLayoutId("item_server_left"), parent, false);
//        MyViewHolder holder = new MyViewHolder(v);
//        holder.leftTextView.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                int pos = holder.getBindingAdapterPosition();
//                if (pos != RecyclerView.NO_POSITION && onItemClickListener != null) {
//                    setSelectedPosition(pos);
//                    onItemClickListener.onItemClick(pos, data.get(pos));
//                }
//            }
//        });
//        return holder;
//    }
//
//    @SuppressLint("NotifyDataSetChanged")
//    @Override
//    public void onBindViewHolder(@NonNull ServerLeftAdapter.MyViewHolder holder, int position) {
//        HLZoneInfo HLZoneInfo = data.get(position);
//        holder.leftTextView.setText(HLZoneInfo.getZoneName());
//        holder.leftTextView.setBackgroundColor(position == selectedPosition ? selectedColor : normalColor);
//    }
//
//    @Override
//    public int getItemCount() {
//        return data.size();
//    }
//
//    public static class MyViewHolder extends RecyclerView.ViewHolder{
//        TextView leftTextView;
//        public MyViewHolder(@NonNull View itemView) {
//            super(itemView);
//            leftTextView = itemView.findViewById(ResUtils.getViewId("item_server_left_tv"));
//        }
//    }
//    public void addContent(List<HLZoneInfo> list){
//        data.addAll(list);
//    }
//
//    public void setContent(List<HLZoneInfo> list) {
//        data.clear();
//        data.addAll(list);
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
//        void onItemClick(int position, HLZoneInfo HLZoneInfo);
//    }
//
//
//    public void setOnItemClickListener(OnItemClickListener listener) {
//        this.onItemClickListener = listener;
//    }
//}