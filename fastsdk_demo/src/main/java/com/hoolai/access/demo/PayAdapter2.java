package com.hoolai.access.demo;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.hoolai.aaa.bbb.R;

import java.util.ArrayList;
import java.util.List;

public class PayAdapter2 extends BaseAdapter {
    List<Integer> list = new ArrayList<>();
    private Context context;
    PayDialog.ItemClickListener clickListener;

    public PayAdapter2(Context context, PayDialog.ItemClickListener clickListener) {
        this.context = context;
        this.clickListener = clickListener;
    }
    @Override
    public int getCount() {
        return list.size();
    }

    @Override
    public Object getItem(int position) {
        return list.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    public void add(List<Integer> data){
        list = data;
    }
    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_pay, parent, false);
            holder = new ViewHolder(convertView);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        holder.textView.setText("充值" + (list.get(position) / 100) + "元");
        holder.textView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (clickListener != null){
                    clickListener.onItemClick(list.get(position));
                }
            }
        });
        return convertView;
    }
    private static class ViewHolder {
        TextView textView;

        public ViewHolder(View view) {
            textView = view.findViewById(R.id.item_popup_dialog_tv);
        }
    }
}
