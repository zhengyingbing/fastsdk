package com.hoolai.access.open.fastaccess.view;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.SpannableStringBuilder;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.hoolai.access.open.fastaccess.utils.Logger;
import com.hoolai.access.open.fastaccess.utils.ViewUtils;

/**
 * 隐私协议弹框
 */
public class AgreementDialog extends Dialog {

    public AgreementDialog(Context context) {
        super(context);
    }

    public AgreementDialog(Context context, int theme) {
        super(context, theme);
    }

    public static class Builder {
        private Context context;
        private String title;
        private SpannableStringBuilder content;
        private OnClickListener confirmClickListener;
        private OnClickListener cancelClickListener;

        public Builder(Context context) {
            this.context = context;
        }

        public Builder setMessage(SpannableStringBuilder content) {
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
                int metricWidth = metric.widthPixels; // 屏幕宽度（像素）
                int metricHeight = metric.heightPixels; // 屏幕高度（像素）
                Window window = dialog.getWindow();
                WindowManager.LayoutParams params = window.getAttributes();
                if(context.getResources().getConfiguration().orientation == Configuration.ORIENTATION_PORTRAIT){
                    params.width = metricWidth * 3 / 4;
                    params.height = metricHeight * 1 / 3;
                }else{
                    params.width = metricWidth * 1 / 2;
                    params.height = metricHeight * 2 / 3;
                }
                window.setAttributes(params);
                window.setBackgroundDrawableResource(android.R.color.transparent);// 去掉dialog的默认背景
            }
        }
        AgreementDialog dialog;
        public AgreementDialog create() {
            DisplayMetrics metric = new DisplayMetrics();
            ((Activity)context).getWindowManager().getDefaultDisplay().getMetrics(metric);

            float density  = metric.density;		// 屏幕密度（像素比例：0.75/1.0/1.5/2.0/2.625/4.0）
            Logger.i("屏幕密度：" + density);

            dialog  = new AgreementDialog(context, android.R.style.Theme_Translucent_NoTitleBar_Fullscreen);
            int layoutPadding = (int)(10 * density);
            LinearLayout parentLayout = new LinearLayout(context);
            parentLayout.setOrientation(LinearLayout.VERTICAL);
            parentLayout.setPadding((int)(15 * density), layoutPadding, (int)(15 * density), layoutPadding);
            parentLayout.setBackgroundColor(Color.WHITE);
            parentLayout.setGravity(Gravity.CENTER_HORIZONTAL);
            parentLayout.setBackground(createRectangleDrawable(Color.parseColor("#ffffff"),
                    Color.parseColor("#dfe0e5"), (int)(2 * density), (int)(8  * density)));

            LinearLayout.LayoutParams lp0 = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            TextView mTitleTv = new TextView(context);
            mTitleTv.setText(title);
            mTitleTv.setTextSize(TypedValue.COMPLEX_UNIT_PX, getPXValue(50, density));
            mTitleTv.setMaxLines(1);
            mTitleTv.setTypeface(Typeface.defaultFromStyle(Typeface.BOLD));
            mTitleTv.setTextColor(Color.BLACK);
            mTitleTv.setHeight((int)(12 * density));
            mTitleTv.setMaxLines(1);
            mTitleTv.setGravity(Gravity.CENTER);
            lp0.setMargins(0, (int)(getPXValue(22, density)), 0, (int)(getPXValue(36, density)));
            mTitleTv.setLayoutParams(lp0);
            parentLayout.addView(mTitleTv);

            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT);
            lp.weight = 1;

            ScrollView scrollView = new ScrollView(context);
            scrollView.setScrollbarFadingEnabled(false);
            scrollView.setLayoutParams(lp);

            TextView mContentTv = new TextView(context);
            mContentTv.setText(content, TextView.BufferType.SPANNABLE);
            mContentTv.setLineSpacing(1,1.2f);//add：数值，mult：倍数
            mContentTv.setTextSize(TypedValue.COMPLEX_UNIT_PX, getPXValue(38, density));
            mContentTv.setTextColor(Color.BLACK);
            mContentTv.setMovementMethod(new MovementMethod(Color.parseColor("#00000000"), Color.parseColor("#00000000")));
            scrollView.addView(mContentTv);
            parentLayout.addView(scrollView);

            LinearLayout btnLayout = new LinearLayout(context);
            btnLayout.setOrientation(LinearLayout.HORIZONTAL);
//            btnLayout.setPadding(10,20,10,10);
            LinearLayout.LayoutParams btnLayoutParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
//            btnLayoutParams.setMargins(0, 20, 0, 20);
            btnLayout.setLayoutParams(btnLayoutParams);

            LinearLayout.LayoutParams confirmBtnParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);

            Button mCancelBtn = new Button(context);
            mCancelBtn.setText("取消");
            mCancelBtn.setTypeface(Typeface.defaultFromStyle(Typeface.BOLD));
            mCancelBtn.setTextColor(Color.WHITE);
            mCancelBtn.setTextSize(TypedValue.COMPLEX_UNIT_PX, getPXValue(42, density));
            mCancelBtn.setBackground(createRectangleDrawable(Color.parseColor("#eeeeee"),
                    Color.parseColor("#eeeeee"), 1, 10));
            mCancelBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    cancelClickListener.onClick(dialog,
                            DialogInterface.BUTTON_NEGATIVE);
                }
            });
            LinearLayout.LayoutParams cancelBtnParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            cancelBtnParams.width = (int)(getPXValue(60, density));
            cancelBtnParams.height = (int)(getPXValue(120, density));
            cancelBtnParams.weight = 1;
            cancelBtnParams.setMargins(30, 20, 10, 20);
            mCancelBtn.setLayoutParams(cancelBtnParams);
            btnLayout.addView(mCancelBtn);

            Button mConfirmBtn = new Button(context);
            mConfirmBtn.setText("同意");
            mConfirmBtn.setTypeface(Typeface.defaultFromStyle(Typeface.BOLD));
            mConfirmBtn.setTextColor(Color.WHITE);
            mConfirmBtn.setTextSize(TypedValue.COMPLEX_UNIT_PX, getPXValue(42, density));
            mConfirmBtn.setBackground(createRectangleDrawable(Color.parseColor("#af0e97db"),
                    Color.parseColor("#af0e97db"), 1, 10));
            mConfirmBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    confirmClickListener.onClick(dialog, DialogInterface.BUTTON_POSITIVE);
                }
            });
            confirmBtnParams.width = (int)(getPXValue(120, density));
            confirmBtnParams.height = (int)(getPXValue(120, density));
            confirmBtnParams.weight = 2;
            confirmBtnParams.setMargins(10,20,10,20);
            mConfirmBtn.setLayoutParams(confirmBtnParams);
            btnLayout.addView(mConfirmBtn);


            parentLayout.addView(btnLayout);
            ViewUtils.fullScreenImmersive(parentLayout);
            dialog.setContentView(parentLayout);
            dialog.setCanceledOnTouchOutside(false);
            dialog.setCancelable(false);
            dialog.show();

            refresh();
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
    }
    private static float getPXValue(int size, float density){
        if (density <= 2){
            return size * 0.8f;
        }else if (density <= 3){
            return size;
        }else if (density <= 4){
            return size * 1.2f;
        }else{
            return size * 1.5f;
        }
    }

}
