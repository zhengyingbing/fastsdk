package com.hoolai.access.demo;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class PayAdapter extends RecyclerView.Adapter<PayAdapter.MyViewHolder>{
    List<Integer> list = new ArrayList<>();
    private Context context;
    PayDialog.ItemClickListener clickListener;
    public PayAdapter(Context context, PayDialog.ItemClickListener clickListener) {
        list.clear();
        this.context = context;
        this.clickListener = clickListener;
    }

    @Override
    public MyViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_pay, parent, false);
        return new MyViewHolder(view);
    }

    @Override
    public void onBindViewHolder(MyViewHolder holder, int position) {
        //设置textView显示内容为list里的对应项
        holder.hlTextView.setText("充值" + (list.get(position) / 100) + "元");
        //子项的点击事件监听
        holder.hlTextView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (clickListener != null){
                    clickListener.onItemClick(list.get(position));
                }
            }
        });
    }
    public void add(List<Integer> data){
        list = data;
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    //这里定义的是子项的类，不要在这里直接对获取对象进行操作
    public static class MyViewHolder extends RecyclerView.ViewHolder {

        TextView hlTextView;

        public MyViewHolder(View itemView) {
            super(itemView);
            hlTextView = itemView.findViewById(R.id.item_popup_dialog_tv);
        }
    }
}
