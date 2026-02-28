//package com.hoolai.access.open.fastaccess.announcement;
//
//import android.animation.ValueAnimator;
//import android.content.Context;
//import android.graphics.Canvas;
//import android.graphics.Color;
//import android.graphics.LinearGradient;
//import android.graphics.Paint;
//import android.graphics.Rect;
//import android.graphics.Shader;
//import android.view.View;
//import android.view.animation.AccelerateDecelerateInterpolator;
//
//import androidx.annotation.ColorInt;
//import androidx.annotation.NonNull;
//import androidx.recyclerview.widget.RecyclerView;
//
//import com.hoolai.access.open.fastaccess.utils.Logger;
//
//public class AnnouncementDividerDecoration extends RecyclerView.ItemDecoration {
//
//    private final Paint linePaint;
//    private final Paint shadowPaint;
//    private final int marginStart, marginEnd;
//    private final int shadowHeight, lineHeight;
//    private final int lineColor;
//    private final int lineStartColor;
//
//    private int selectedPosition = 0;
//    private float animationProgress = 0f;
//    private ValueAnimator animator;
//    private OnDividerClickListener listener;
//
//    private AnnouncementDividerDecoration(Builder builder) {
//        marginStart = builder.marginStart;
//        marginEnd = builder.marginEnd;
//        shadowHeight = builder.shadowHeight;
//        lineHeight = builder.lineHeight;
//        lineColor = builder.lineColor;
//        lineStartColor = builder.shadowStartColor;
//        linePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
//
////        linePaint.setColor(builder.lineColor);
////        linePaint.setStrokeWidth(builder.lineHeight);
//        setupAnimator();
//
//        shadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
//        LinearGradient gradient = new LinearGradient(0, 0, 0, shadowHeight, new int[]{builder.shadowStartColor, builder.shadowEndColor}, new float[]{0f, 1f}, Shader.TileMode.CLAMP);
//        shadowPaint.setShader(gradient);
//    }
//
//    public interface OnDividerClickListener {
//        void onDividerClick(int position);
//    }
//
//    private void setupAnimator() {
//        animator = ValueAnimator.ofFloat(0f, 1f);
//        animator.setDuration(300);
//        animator.setInterpolator(new AccelerateDecelerateInterpolator());
//        animator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
//            @Override
//            public void onAnimationUpdate(ValueAnimator animation) {
//                animationProgress = (float) animation.getAnimatedValue();
//            }
//        });
//    }
//
//    private void setSelectedPosition(int position, boolean animate) {
//        selectedPosition = position;
//        if (animate) {
//            animator.start();
//        } else {
//            animationProgress = 1f;
//        }
//    }
//
//    public void clearSelection(boolean animate) {
//        setSelectedPosition(selectedPosition, animate);
//    }
//
//    public void handleItemClick(RecyclerView recyclerView, int clickedPosition) {
////        Logger.i("当前位置=" + selectedPosition + ", 点击了Item = " + clickedPosition);
//        if (clickedPosition == selectedPosition) {
//            clearSelection(true);
//        } else {
//            setSelectedPosition(clickedPosition, true);
//        }
//        recyclerView.invalidateItemDecorations();
//        if (listener != null) {
//            listener.onDividerClick(selectedPosition);
//        }
//    }
//
//    public void setOnDividerClickListener(OnDividerClickListener listener) {
//        this.listener = listener;
//    }
//
//    @Override
//    public void onDraw(@NonNull Canvas c, @NonNull RecyclerView parent, @NonNull RecyclerView.State state) {
//        int childCount = parent.getChildCount();
//        for (int i = 0; i < childCount; i++) {
//            View child = parent.getChildAt(i);
//            int position = parent.getChildAdapterPosition(child);
//            if (parent.getAdapter() == null) {
//                return;
//            }
//            if (position == parent.getAdapter().getItemCount() - 1) {
//                continue;
//            }
//            int lineY = child.getBottom();
//            float endX = parent.getWidth() - marginEnd;
//            Shader shader = new LinearGradient(marginStart, lineY, endX, lineY,
//                    new int[]{lineStartColor, lineColor, lineStartColor},
//                    new float[]{0.0f, 0.5f, 1.0f}, Shader.TileMode.CLAMP);
//            linePaint.setStrokeWidth(lineY);
//            linePaint.setShader(shader);
//            c.drawRect(marginStart, lineY, endX, lineY + lineHeight, linePaint);
//        }
//    }
//
//    @Override
//    public void getItemOffsets(@NonNull Rect outRect, @NonNull View view, @NonNull RecyclerView parent, @NonNull RecyclerView.State state) {
//        super.getItemOffsets(outRect, view, parent, state);
//        int position = parent.getChildAdapterPosition(view);
//        if (parent.getAdapter() == null) {
//            return;
//        }
//        if (position != parent.getAdapter().getItemCount() - 1) {
//            outRect.bottom = lineHeight;
//        }
//    }
//
//    public static class Builder {
//        private Context context;
//        private int marginStart = 0;
//        private int marginEnd = 0;
//        private int shadowHeight = 0;
//        private int lineHeight = 6;
//
//        @ColorInt
//        private int lineColor = Color.parseColor("#af009f00");
//        @ColorInt
//        private int shadowStartColor = Color.parseColor("#00000000");
//        @ColorInt
//        private int shadowEndColor = Color.parseColor("#00000000");
//
//        public Builder(Context context) {
//            this.context = context;
//        }
//
//        public Builder setMargins(int startMargin, int endMargin) {
//            this.marginStart = startMargin;
//            this.marginEnd = endMargin;
//            return this;
//        }
//
//        public Builder setShadowHeight(int height) {
//            this.shadowHeight = height;
//            return this;
//        }
//
//        public Builder setLineColor(@ColorInt int color) {
//            this.lineColor = color;
//            return this;
//        }
//
//        public Builder setShadowColor(@ColorInt int startColor, int endColor) {
//            this.shadowStartColor = startColor;
//            this.shadowEndColor = endColor;
//            return this;
//        }
//
//        public Builder setLineHeight(int height) {
//            this.lineHeight = height;
//            return this;
//        }
//
//        public AnnouncementDividerDecoration build() {
//            return new AnnouncementDividerDecoration(this);
//        }
//    }
//
//}
