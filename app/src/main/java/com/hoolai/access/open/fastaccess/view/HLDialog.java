package com.hoolai.access.open.fastaccess.view;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.res.Configuration;
import android.graphics.drawable.GradientDrawable;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.TextView;

import com.hoolai.access.open.fastaccess.utils.ResUtils;

/**
 * 隐私协议弹框
 */
public class HLDialog extends Dialog {

    public HLDialog(Context context) {
        super(context);
    }

    public HLDialog(Context context, int theme) {
        super(context, theme);
    }

    public static class Builder {
        private Context context;
        private String title;
        private String content;
        private OnClickListener confirmClickListener;
        private OnClickListener cancelClickListener;

        public Builder(Context context) {
            this.context = context;
        }

        public Builder setMessage(String content) {
            this.content = content;
            return this;
        }

        public Builder setTitle(String title) {
            this.title = title;
            return this;
        }

        public Builder setPositiveButton(OnClickListener listener) {
            this.confirmClickListener = listener;
            return this;
        }

        public Builder setNegativeButton(OnClickListener listener) {
            this.cancelClickListener = listener;
            return this;
        }

        public void refresh(){
            if (null != dialog){
                DisplayMetrics metric = new DisplayMetrics();
                ((Activity)context).getWindowManager().getDefaultDisplay().getMetrics(metric);
                Window window = dialog.getWindow();
                WindowManager.LayoutParams params = window.getAttributes();
                params.width = pxToDp(330);
                params.height = pxToDp(330);
                window.setAttributes(params);
                window.setBackgroundDrawableResource(android.R.color.transparent);// 去掉dialog的默认背景
            }
        }
        HLDialog dialog;
        public HLDialog create() {

            dialog  = new HLDialog(context, android.R.style.Theme_NoTitleBar);

            View view = ((Activity)context).getLayoutInflater().inflate(ResUtils.getLayoutId("hl_account_dialog"), null);
            TextView titleView = view.findViewById(ResUtils.getViewId("hl_dialog_title"));
            TextView contentView = view.findViewById(ResUtils.getViewId("hl_dialog_content"));
            Button confirmBtn = view.findViewById(ResUtils.getViewId("hl_dialog_confirm"));
            Button cancelBtn = view.findViewById(ResUtils.getViewId("hl_dialog_cancel"));
            titleView.setText(title);
            contentView.setText(content);
            cancelBtn.setVisibility(cancelClickListener == null ? View.GONE : View.VISIBLE);
            confirmBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    confirmClickListener.onClick(dialog, DialogInterface.BUTTON_POSITIVE);
                }
            });
            cancelBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    cancelClickListener.onClick(dialog,
                            DialogInterface.BUTTON_NEGATIVE);
                }
            });
            dialog.setContentView(view);
            dialog.setCanceledOnTouchOutside(false);
            dialog.setCancelable(false);
            dialog.show();

            DisplayMetrics metric = new DisplayMetrics();
            ((Activity)context).getWindowManager().getDefaultDisplay().getMetrics(metric);
            Window window = dialog.getWindow();
            WindowManager.LayoutParams params = window.getAttributes();

            if(context.getResources().getConfiguration().orientation == Configuration.ORIENTATION_PORTRAIT){
                params.width = pxToDp(330);
                params.height = pxToDp(380);
            }else{
                params.width = pxToDp(330);
                params.height = pxToDp(300);
            }
            window.setBackgroundDrawableResource(android.R.color.transparent);
            window.setAttributes(params);
            return dialog;
        }

        /**
         * 创建背景颜色
         *
         * @param color       填充色
         * @param strokeColor 线条颜色
         * @param strokeWidth 线条宽度  单位px
         * @param radius      角度  px
         */
        public static GradientDrawable createRectangleDrawable(int color, int strokeColor, int strokeWidth, float radius) {
            try {
                GradientDrawable radiusBg = new GradientDrawable();
                //设置Shape类型
                radiusBg.setShape(GradientDrawable.RECTANGLE);
                //设置填充颜色
                radiusBg.setColor(color);
                //设置线条粗心和颜色,px
                radiusBg.setStroke(strokeWidth, strokeColor);
                //设置圆角角度,如果每个角度都一样,则使用此方法
                radiusBg.setCornerRadius(radius);
                return radiusBg;
            } catch (Exception e) {
                return new GradientDrawable();
            }
        }

        private int pxToDp(int px){
            return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, px,
                    context.getResources().getDisplayMetrics());
        }

        private float getPXValue(int size, float density) {
            return size + (density - 3) / 3 * size;
        }

    }

}
