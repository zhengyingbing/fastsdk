package com.hoolai.access.open.fastaccess.view;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.widget.Button;

import com.hoolai.access.open.fastaccess.utils.ColorUtils;


public class HLButton extends Button {

    private GradientDrawable normalDrawable;
    private GradientDrawable pressedDrawable;
    private final float radius = 20f;
    private boolean isPressed;

    public HLButton(Context context) {
        this(context, null);
    }

    public HLButton(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public HLButton(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setShape(GradientDrawable.RECTANGLE);
        gradientDrawable.setCornerRadius(radius);
        setBackground(gradientDrawable);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                isPressed = true;
                break;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                isPressed = false;
                break;
            default:
        }
        return super.onTouchEvent(event);
    }

    @Override
    protected void drawableStateChanged() {
        super.drawableStateChanged();
        if (isPressed) {
            setBackground(pressedDrawable);
        } else {
            setBackground(normalDrawable);
        }
    }


    @Override
    public void setBackgroundColor(int color) {

        normalDrawable = new GradientDrawable();
        normalDrawable.setShape(GradientDrawable.RECTANGLE);
        normalDrawable.setCornerRadius(radius);
        if (color != -1) {
            normalDrawable.setColor(color);
        }

        pressedDrawable = new GradientDrawable();
        pressedDrawable.setShape(GradientDrawable.RECTANGLE);
        pressedDrawable.setCornerRadius(radius);
        if (color != -1) {
            pressedDrawable.setColor(ColorUtils.makeColorDarker(color, 0.8f));
        }
        setBackground(normalDrawable);
    }
}
