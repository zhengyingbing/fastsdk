package com.hoolai.access.open.fastaccess.view;

import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Spannable;
import android.text.SpannableStringBuilder;
import android.text.TextUtils;
import android.text.style.ScaleXSpan;
import android.view.KeyEvent;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import com.hoolai.access.open.fastaccess.utils.ColorUtils;
import com.hoolai.access.open.fastaccess.utils.ResUtils;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @author: zhengyingbing
 * @desc: 隐私弹框
 * @date: 2022/10/20 15:28
 */
public class HLAgreementDialog extends Dialog {

    private Button cancelBtn, confirmBtn;
    private TextView titleTv, contentTv;
    private String titleStr;
    private OnConfirmClickListener confirmClickListener;
    private OnCancelClickListener cancelClickListener;
    private SpannableStringBuilder contentStr;

    public HLAgreementDialog(Context context) {
        super(context, ResUtils.getStyleId("HlSplashTransparent"));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(ResUtils.getLayoutId("hl_agreement_dialog"));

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
        titleTv = findViewById(ResUtils.getViewId("hl_agreement_dialog_title"));
        contentTv = findViewById(ResUtils.getViewId("hl_agreement_dialog_content"));
        cancelBtn = findViewById(ResUtils.getViewId("hl_agreement_dialog_cancel"));
        confirmBtn = findViewById(ResUtils.getViewId("hl_agreement_dialog_confirm"));
        confirmBtn.setBackground(ColorUtils.getBtnDrawable());
        titleTv.setText(titleStr);
        contentTv.setMovementMethod(new MovementMethod(Color.parseColor("#00000000"), Color.parseColor("#00000000")));
        contentTv.setText(contentStr, TextView.BufferType.SPANNABLE);
    }

    private void initData(){
        if (confirmClickListener != null){
            confirmBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    dismiss();
                    confirmClickListener.confirm();
                }
            });
        }

        if (cancelClickListener != null){
            cancelBtn.setVisibility(View.VISIBLE);
            cancelBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    dismiss();
                    cancelClickListener.cancel();
                }
            });
        }
    }

    public HLAgreementDialog setTitle(String title){
        if(TextUtils.isEmpty(title)){
            titleStr = "温馨提示";
        }else{
            titleStr = title;
        }
        return this;
    }

    public HLAgreementDialog setContent(SpannableStringBuilder content){
        contentStr = content;
        Pattern pattern = Pattern.compile("[《》]");
        Matcher matcher = pattern.matcher(content);
        while (matcher.find()) {
            int start = matcher.start();
            int end = matcher.end();
            contentStr.setSpan(new ScaleXSpan(0.9f), start, end,
                    Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        return this;
    }

    public HLAgreementDialog setConfirmClickListener(OnConfirmClickListener confirmClickListener) {
        this.confirmClickListener =  confirmClickListener;
        dismiss();
        return this;
    }

    public HLAgreementDialog setCancelClickListener(OnCancelClickListener cancelClickListener) {
        this.cancelClickListener =  cancelClickListener;
        dismiss();
        return this;
    }

    public interface OnConfirmClickListener{
        void confirm();
    }

    public interface OnCancelClickListener{
        void cancel();
    }

}
