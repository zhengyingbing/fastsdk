package com.hoolai.access.open.fastaccess.utils;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

/**
 * 实名弹窗
 */
public class RealNameDialog extends Dialog {


    public RealNameDialog(Context context) {
        super(context);
    }

    public RealNameDialog(Context context, int theme) {
        super(context, theme);
    }

    public static class Builder {
        private Context context;
        private String title;
        private String content;
        //private OnClickListener confirmClickListener;
        private GeneralCallback mRealNameCallback;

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

        public Builder setOnClickListener(GeneralCallback realNameCallback){
            this.mRealNameCallback = realNameCallback;
            return this;
        }

        public void refresh(){
            if (null != dialog){
                DisplayMetrics metric = new DisplayMetrics();
                ((Activity)context).getWindowManager().getDefaultDisplay().getMetrics(metric);
                Window window = dialog.getWindow();
                WindowManager.LayoutParams params = window.getAttributes();
                if(context.getResources().getConfiguration().orientation == Configuration.ORIENTATION_PORTRAIT){
                    params.width = pxToDp(320);
                    params.height = pxToDp(320);
                }else{
                    params.width = pxToDp(320);
                    params.height = pxToDp(320);
                }
                window.setAttributes(params);
                window.setBackgroundDrawableResource(android.R.color.transparent);// 去掉dialog的默认背景
            }
        }
        RealNameDialog dialog;
        public RealNameDialog create() {
            DisplayMetrics metric = new DisplayMetrics();
            ((Activity)context).getWindowManager().getDefaultDisplay().getMetrics(metric);
            float density  = metric.density;		// 屏幕密度（像素比例：0.75/1.0/1.5/2.0）
            int layoutPadding = (int)(10 * density);

            dialog  = new RealNameDialog(context, android.R.style.Theme_NoTitleBar);
            LinearLayout parentLayout = new LinearLayout(context);
            parentLayout.setOrientation(LinearLayout.VERTICAL);
            parentLayout.setPadding(layoutPadding, layoutPadding, layoutPadding, layoutPadding);
            parentLayout.setBackgroundColor(Color.WHITE);
            parentLayout.setGravity(Gravity.CENTER_HORIZONTAL);
            parentLayout.setBackground(createRectangleDrawable(Color.parseColor("#ffffff"),
                    Color.parseColor("#BCCED7"), (int)(2 * density), (int)(5  * density)));

            LinearLayout.LayoutParams lp0 = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            TextView mTitleTv = new TextView(context);
            mTitleTv.setVisibility(TextUtils.isEmpty(title) ? View.GONE : View.VISIBLE);
            mTitleTv.setText(title);
            mTitleTv.setTextSize(TypedValue.COMPLEX_UNIT_PX, getPXValue(48, density));
            mTitleTv.setMaxLines(1);
            mTitleTv.setTypeface(Typeface.defaultFromStyle(Typeface.BOLD));
            mTitleTv.setTextColor(Color.BLACK);
            mTitleTv.setHeight(60);
            mTitleTv.setMaxLines(1);
            mTitleTv.setGravity(Gravity.CENTER);
            mTitleTv.setPadding((int)(20 * density),(int)(20 * density),(int)(20 * density),(int)(20 * density));
            lp0.setMargins(0, (int)(10 * density), 0, (int)(30 * density));
            mTitleTv.setLayoutParams(lp0);
            parentLayout.addView(mTitleTv);

            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.weight = 1;
            lp.setMargins(10,10,10,60);
            /*ScrollView scrollView = new ScrollView(context);
            scrollView.setScrollbarFadingEnabled(false);
            scrollView.setLayoutParams(lp);

            TextView mContentTv = new TextView(context);
            mContentTv.setText(content, TextView.BufferType.SPANNABLE);
            mContentTv.setLineSpacing(1,1.2f);//add：数值，mult：倍数
            mContentTv.setTextSize(TypedValue.COMPLEX_UNIT_PX, getPXValue(42, density));
            mContentTv.setTextColor(Color.BLACK);
            scrollView.addView(mContentTv);*/
            LinearLayout linearLayout = new LinearLayout(context);
            linearLayout.setOrientation(LinearLayout.VERTICAL);
            TextView textView = new TextView(context);
            textView.setText("为响应国家政策，需要进行实名认证，我们会妥善保管您的隐私信息，请放心输入");
            textView.setTextSize(16);
            EditText userName = new EditText(context);
            userName.setHint("请输入真实名字");
//            int hl_fastsdk_et1 = 0x111;
//            int hl_fastsdk_et2 = 0x113;
            //userName.setId(hl_fastsdk_et1);
            EditText idCard = new EditText(context);
            idCard.setHint("请输入身份证号码 ");
            //idCard.setId(hl_fastsdk_et2);
            linearLayout.addView(textView);
            linearLayout.addView(userName);
            linearLayout.addView(idCard);
            parentLayout.addView(linearLayout);

            LinearLayout btnLayout = new LinearLayout(context);
            btnLayout.setOrientation(LinearLayout.HORIZONTAL);
//            btnLayout.setPadding(10,20,10,10);
            LinearLayout.LayoutParams btnLayoutParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
//            btnLayoutParams.setMargins(0, 20, 0, 20);
            btnLayout.setLayoutParams(btnLayoutParams);

            LinearLayout.LayoutParams confirmBtnParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            Button mConfirmBtn = new Button(context);
            //mConfirmBtn.setVisibility(confirmClickListener == null ? View.GONE : View.VISIBLE);
            mConfirmBtn.setText("实名认证");
            mConfirmBtn.setTextColor(Color.WHITE);
            mConfirmBtn.setTextSize(16);
            mConfirmBtn.setBackground(createRectangleDrawable(Color.parseColor("#0e97db"),
                    Color.parseColor("#0e97db"), (int)(2 * density), (int)(5  * density)));
            mConfirmBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {

                    String name = userName.getText().toString().trim();
                    String card = idCard.getText().toString().trim();
                    Logger.i("userName:"+name+",idCard:"+card);
                    if (TextUtils.isEmpty(name)&&TextUtils.isEmpty(card)){
                        Toast.makeText(context,"请确认名字和身份证号码",Toast.LENGTH_SHORT).show();
                        return;
                    }
                    mRealNameCallback.onSuccess(dialog,name,card);
                    //confirmClickListener.onClick(dialog, DialogInterface.BUTTON_POSITIVE);
                }
            });
            //confirmBtnParams.width = 400;
            //confirmBtnParams.height = 240;
            confirmBtnParams.setMargins(10,40,10,20);
            mConfirmBtn.setLayoutParams(confirmBtnParams);
            btnLayout.addView(mConfirmBtn);

            parentLayout.addView(btnLayout);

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

        private int pxToDp(int px){
            return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, px,
                    context.getResources().getDisplayMetrics());
        }

        private float getPXValue(int size, float density) {
            return size + (density - 3) / 3 * size;
        }

    }
}
