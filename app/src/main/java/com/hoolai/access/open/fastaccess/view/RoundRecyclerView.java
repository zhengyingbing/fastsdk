//package com.hoolai.access.open.fastaccess.view;
//
//import android.content.Context;
//import android.content.res.TypedArray;
//import android.graphics.Canvas;
//import android.graphics.Path;
//import android.graphics.RectF;
//import android.util.AttributeSet;
//import android.util.TypedValue;
//
//import androidx.annotation.Nullable;
//import androidx.recyclerview.widget.RecyclerView;
//
//import com.hoolai.access.open.R;
//
//public class RoundRecyclerView extends RecyclerView {
//
//    private float cornerRadius = 0f;
//    private final Path path = new Path();
//
//    public RoundRecyclerView(Context context) {
//        super(context);
//        init(null);
//    }
//
//    public RoundRecyclerView(Context context, @Nullable AttributeSet attrs) {
//        super(context, attrs);
//        init(attrs);
//    }
//
//    public RoundRecyclerView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
//        super(context, attrs, defStyleAttr);
//        init(attrs);
//    }
//    private void init(AttributeSet attrs) {
//        setWillNotDraw(false);
//
//        // 从 XML 属性读取配置
//        if (attrs != null) {
//            TypedArray typedArray = getContext().obtainStyledAttributes(
//                    attrs,
//                    R.styleable.RoundLinearLayout
//            );
//            cornerRadius = typedArray.getDimension(
//                    R.styleable.RoundLinearLayout_roundCornerRadius,
//                    0f
//            );
//            typedArray.recycle();
//        }
//
//        // 为了更好的兼容性，关闭硬件加速
//        setLayerType(LAYER_TYPE_SOFTWARE, null);
//    }
//
//    public void setCornerRadius(float radius) {
//        this.cornerRadius = radius;
//        updatePath(getWidth(), getHeight());
//        invalidate();
//    }
//
//    public void setAlpha(int alpha) {
//        if (getBackground() != null) {
//            getBackground().setAlpha(alpha);
//        }
//    }
//
//    public void setCornerRadiusDp(float radiusDp) {
//        float radiusPx = TypedValue.applyDimension(
//                TypedValue.COMPLEX_UNIT_DIP,
//                radiusDp,
//                getResources().getDisplayMetrics()
//        );
//        setCornerRadius(radiusPx);
//    }
//    @Override
//    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
//        super.onSizeChanged(w, h, oldw, oldh);
//        updatePath(w, h);
//    }
//
//    private void updatePath(int width, int height) {
//        path.reset();
//        if (cornerRadius > 0 && width > 0 && height > 0) {
//            RectF rect = new RectF(0, 0, width, height);
//            path.addRoundRect(rect, cornerRadius, cornerRadius, Path.Direction.CW);
//        } else {
//            path.addRect(0, 0, width, height, Path.Direction.CW);
//        }
//    }
//
//    @Override
//    public void draw(Canvas canvas) {
//        if (cornerRadius > 0) {
//            canvas.save();
//            canvas.clipPath(path);
//            super.draw(canvas);
//            canvas.restore();
//        } else {
//            super.draw(canvas);
//        }
//    }
//}
