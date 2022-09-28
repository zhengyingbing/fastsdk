package com.hoolai.access.open.fastaccess.view;

import android.animation.ObjectAnimator;
import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.res.Configuration;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import com.hoolai.access.open.fastaccess.utils.ResUtils;

public class HLToastView extends Toast {
    Context mContext;
    View layout;
    /**
     * Construct an empty Toast object.  You must call {@link #setView} before you
     * can call {@link #show}.
     *
     * @param context The context to use.  Usually your {@link Application}
     *                or {@link Activity} object.
     */
    public HLToastView(Context context) {
        super(context);
        mContext = context;
        // 获取LayoutInflater对象
        LayoutInflater inflater = (LayoutInflater) mContext.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        // 由layout文件创建一个View对象
        layout = inflater.inflate(ResUtils.getLayoutId("hl_toastview"), null);
        setView(layout);
    }


    public void setContent(CharSequence text){

        // 吐司上的文字
        TextView toastText = layout.findViewById(ResUtils.getViewId("hl_toastview_tv"));

        ObjectAnimator animator = ObjectAnimator.ofFloat(toastText, "translationX", 0, 10, -10,0);
        animator.setRepeatCount(5);
        animator.setDuration(100);
        animator.start();
        toastText.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
        toastText.setText(text);



        Configuration mConfiguration = mContext.getResources().getConfiguration(); //获取设置的配置信息

        if(mConfiguration.orientation == mConfiguration.ORIENTATION_LANDSCAPE){
            int resourceId = mContext.getResources().getIdentifier("status_bar_height", "dimen", "android");
            int dpValue = 0;
            if (resourceId > 0) {
                int pxValue = mContext.getResources().getDimensionPixelSize(resourceId);
                float scale = mContext.getResources().getDisplayMetrics().density;
                dpValue =  (int) (pxValue / scale + 0.5f); // 四舍五入取整
            }
            //横屏
            setGravity(Gravity.CENTER_HORIZONTAL | Gravity.TOP, dpValue * 4, 0);
        }else if (mConfiguration.orientation == mConfiguration.ORIENTATION_PORTRAIT){
            //竖屏
            setGravity(Gravity.CENTER_HORIZONTAL | Gravity.TOP, 0, 40);
        }


    }

}
