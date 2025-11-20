package com.hoolai.access.open.fastaccess.zoneserver;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.hoolai.access.open.R;
import com.hoolai.access.open.fastaccess.utils.ResUtils;
import com.hoolai.access.open.fastaccess.utils.ScreenUtils;

/**
 * @author: zhengyingbing
 * @desc: 左右带图标的TextView
 * @date: 2021/8/16 18:04
 */
public class HLServerButton extends LinearLayout {

    private View mView;
    private TextView mServerText;
    private TextView mRoleText;
    private ImageView leftImgBtn;
    private OnTextClickListener textClickListener;

    public HLServerButton(Context context) {
        super(context);
    }

    public HLServerButton(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        initView(context, attrs);
    }

    public HLServerButton(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        initView(context, attrs);
    }

    private void initView(Context context, AttributeSet attrs) {
        LayoutInflater inflater = (LayoutInflater) context
                .getSystemService(Context.LAYOUT_INFLATER_SERVICE);

        mView = inflater.inflate(ResUtils.getLayoutId("hl_server_button"), this, true);
        LinearLayout layoutView = mView.findViewById(ResUtils.getViewId("item_server_layout"));
        leftImgBtn = mView.findViewById(ResUtils.getViewId("hl_server_iv"));
        mServerText = mView.findViewById(ResUtils.getViewId("hl_server_name"));
        mRoleText = mView.findViewById(ResUtils.getViewId("hl_server_role"));

        TypedArray typedArray = context.obtainStyledAttributes(attrs, R.styleable.HLServerButton);
        String title = typedArray.getString(R.styleable.HLServerButton_serverText);
        Drawable leftDrawable = typedArray.getDrawable(R.styleable.HLServerButton_serverIconLeft);
        float serverTextSize = typedArray.getFloat(R.styleable.HLServerButton_serverTextSize, 14f);
        float roleTextSize = typedArray.getFloat(R.styleable.HLServerButton_roleTextSize, 14f);
        int serverTextColor = typedArray.getColor(R.styleable.HLServerButton_serverTextColor, Color.GRAY);
        int roleTextColor = typedArray.getColor(R.styleable.HLServerButton_roleTextColor, Color.GRAY);
        int imgSize = typedArray.getInt(R.styleable.HLServerButton_serverImgSize, 10);
        typedArray.recycle();

        if (leftDrawable != null) {
            leftImgBtn.setBackground(leftDrawable);
        }
        mRoleText.setTextSize(roleTextSize);
        mRoleText.setTextColor(roleTextColor);
        ViewGroup.LayoutParams params = leftImgBtn.getLayoutParams();
        params.width = ScreenUtils.px2dp(context, imgSize);
        params.height = ScreenUtils.px2dp(context, imgSize);
        leftImgBtn.setLayoutParams(params);

        mServerText.setText(title);
        mServerText.setTextColor(serverTextColor);
        mServerText.setTextSize(serverTextSize);
        layoutView.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                if (null != textClickListener){
                    textClickListener.onTextClick();
                }
            }
        });
    }

    public String getAccountName(){
        return mServerText.getText().toString();
    }

    public interface OnRightImgClickListener{
        void onImgClick();
    }
    public interface OnTextClickListener{
        void onTextClick();
    }

    public void setTextClickListener(OnTextClickListener textClickListener) {
        this.textClickListener = textClickListener;
    }

    public void setServerText(String str){
        mServerText.setText(str);
    }

    public void setRoleText(String str){
        mRoleText.setText(str);
    }

    public void setRoleTextColor(int color) {
        mRoleText.setTextColor(color);
    }

    public void setServerTextColor(int color) {
        mServerText.setTextColor(color);
    }
    public void setTypeface(Typeface typeface){
        mServerText.setTypeface(typeface);
    }

    public void setBackground(int color) {
        mView.setBackgroundColor(color);
    }

    public void setLeftImg(int viewId){
        if (leftImgBtn != null){
            leftImgBtn.setImageResource(viewId);
        }
    }

    public void setLeftImgSize(int size){
        if (leftImgBtn != null){
            ViewGroup.LayoutParams params = leftImgBtn.getLayoutParams();
            params.width = size;
            params.height = size;
            leftImgBtn.setLayoutParams(params);
        }
    }

    public int getViewWidth(){
        if (mView != null){
            return mView.getWidth();
        }
        return 0;
    }
    public void setColorFilter(int color) {
        leftImgBtn.setColorFilter(color, PorterDuff.Mode.SRC_IN);
    }
}
