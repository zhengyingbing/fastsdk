package com.hoolai.access.demo;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.hoolai.access.open.fastaccess.utils.ResUtils;

import java.util.Arrays;


/**
 * @author: zhengyingbing
 * @desc: 公共弹框
 * @date: 2022/10/20 15:28
 */
public class PayDialog extends Dialog {

    private Activity context;
    private ItemClickListener clickListener;

    //充值档位
    Integer[] items = {1, 100, 600, 1200, 1800, 3000, 6800, 9800, 12800, 16800, 19800, 25800, 32800,
            38800, 44800, 46800, 51800, 58800, 64800};

    public PayDialog(Activity context, ItemClickListener clickListener) {
        super(context, ResUtils.getStyleId("HlSplashTransparent"));
        this.context = context;
        this.clickListener = clickListener;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        View contentView = inflater.inflate(R.layout.dialog_paylist, null);
        setContentView(contentView);
        setCanceledOnTouchOutside(true);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_HIDE_NAVIGATION);
        getWindow().getDecorView().setOnSystemUiVisibilityChangeListener(new View.OnSystemUiVisibilityChangeListener() {
            @Override
            public void onSystemUiVisibilityChange(int visibility) {
                int uiOptions = View.SYSTEM_UI_FLAG_LAYOUT_STABLE |
                        //布局位于状态栏下方
                        View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION |
                        //全屏
                        View.SYSTEM_UI_FLAG_FULLSCREEN |
                        //隐藏导航栏
                        View.SYSTEM_UI_FLAG_HIDE_NAVIGATION |
                        View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN;
                uiOptions |= 0x00001000;
                getWindow().getDecorView().setSystemUiVisibility(uiOptions);
            }
        });
        PayAdapter adapter = new PayAdapter(context, new ItemClickListener() {
            @Override
            public void onItemClick(int amount) {
                dismiss();
                clickListener.onItemClick(amount);
            }
        });
        adapter.add(Arrays.asList(items));
        RecyclerView recyclerView = contentView.findViewById(R.id.dialog_recyclerView);
        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(context);
        linearLayoutManager.setOrientation(LinearLayoutManager.VERTICAL);
        recyclerView.setLayoutManager(linearLayoutManager);
        recyclerView.setAdapter(adapter);
    }
    public interface ItemClickListener {
        void onItemClick(int amount);
    }

}
