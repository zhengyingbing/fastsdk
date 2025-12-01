package com.hoolai.access.demo;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.access.platform.library.model.UserZoneServer;
import com.hoolai.access.open.fastaccess.utils.ResUtils;

import java.util.ArrayList;
import java.util.List;

public class RoleAdapter extends RecyclerView.Adapter<RoleAdapter.RoleViewHolder> {
    List<UserZoneServer> list = new ArrayList<>();
    private Context context;
    ItemClickListener clickListener;

    public RoleAdapter(Context context, ItemClickListener clickListener) {
        this.context = context;
        this.clickListener = clickListener;
    }

    @NonNull
    @Override
    public RoleViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(ResUtils.getLayoutId("item_role"), parent, false);
        return new RoleViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull RoleViewHolder holder, @SuppressLint("RecyclerView") int position) {

        holder.textView.setText(list.get(position).getRoleName());
        holder.textView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (clickListener != null){
                    clickListener.onItemClick(list.get(position));
                }
            }
        });
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public void set(List<UserZoneServer> data){
        list = data;
    }

    public static class RoleViewHolder extends RecyclerView.ViewHolder {
        TextView textView;
        public RoleViewHolder(View view) {
            super(view);
            textView = view.findViewById(R.id.item_tv_role);
        }
    }

    public interface ItemClickListener {
        void onItemClick(UserZoneServer userZoneServer);
    }
}
