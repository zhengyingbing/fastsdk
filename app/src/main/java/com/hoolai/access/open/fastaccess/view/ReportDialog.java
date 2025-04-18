package com.hoolai.access.open.fastaccess.view;

import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.graphics.drawable.StateListDrawable;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.KeyEvent;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import com.hoolai.access.open.fastaccess.utils.AppUtils;
import com.hoolai.access.open.fastaccess.utils.ClipUtils;
import com.hoolai.access.open.fastaccess.utils.ColorUtils;
import com.hoolai.access.open.fastaccess.utils.ResUtils;

/**
 * @author: zhengyingbing
 * @desc: 公共弹框
 * @date: 2025/3/17 15:28
 */
public class ReportDialog extends Dialog {

    private Button confirmBtn;
    private TextView titleTv, contentTv;
    private String titleStr, contentStr, confirmBtnStr;
    private OnConfirmClickListener confirmClickListener;


    public ReportDialog(Context context) {
        super(context, ResUtils.getStyleId("HlSplashTransparent"));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(ResUtils.getLayoutId("hl_report_dialog"));
        setCanceledOnTouchOutside(false);
        setOnKeyListener(new OnKeyListener() {
            @Override
            public boolean onKey(DialogInterface dialog, int keyCode, KeyEvent event) {
                return true;
            }
        });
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
        initView();
        initData();
    }

    private void initView() {
        titleTv = findViewById(ResUtils.getViewId("hl_report_dialog_title"));
        contentTv = findViewById(ResUtils.getViewId("hl_report_dialog_content"));
        confirmBtn = findViewById(ResUtils.getViewId("hl_report_dialog_confirm"));

        StateListDrawable stateListDrawable = ColorUtils.getBtnDrawable();
        if (stateListDrawable.getState().length > 0){
            confirmBtn.setBackground(stateListDrawable);
        }
        titleTv.setText(titleStr);
        contentTv.setText(contentStr);

        if (!TextUtils.isEmpty(confirmBtnStr)){
            confirmBtn.setText(confirmBtnStr);
        }
    }

    private void initData(){
        if (confirmClickListener != null){
            confirmBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    confirmClickListener.confirm();
                    if (!confirmClickListener.reserveView()){
                        dismiss();
                    }
                }
            });
        }
        contentTv.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                ClipUtils.copyText(AppUtils.getApp(), contentTv.getText().toString());
                return false;
            }
        });
    }

    public ReportDialog setTitle(String title){
        if(TextUtils.isEmpty(title)){
            titleStr = "温馨提示";
        }else{
            titleStr = title;
        }
        return this;
    }

    public ReportDialog setContent(String content){
        contentStr = content;
        return this;
    }
    public ReportDialog setConfirmBtnStr(String str){
        if(!TextUtils.isEmpty(str)){
            confirmBtnStr = str;
        }
        return this;
    }

    public ReportDialog setConfirmClickListener(OnConfirmClickListener confirmClickListener) {
        this.confirmClickListener =  confirmClickListener;
        return this;
    }

    public interface OnConfirmClickListener{
        void confirm();
        default boolean reserveView(){
            return false;
        }
    }
}
