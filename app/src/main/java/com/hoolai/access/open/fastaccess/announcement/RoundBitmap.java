package com.hoolai.access.open.fastaccess.announcement;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
/**
 * @author: zyb
 * @desc: 圆角图片
 * @date:
 */
public class RoundBitmap extends Drawable {

    private final Bitmap bitmap;
    private final Paint paint;
    private final Path path;
    private final RectF rectF;
    private final float radius;

    public RoundBitmap(Bitmap bitmap, float radius) {
        this.bitmap = bitmap;
        this.paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        this.path = new Path();
        this.rectF = new RectF();
        this.radius = radius;
        paint.setAntiAlias(true);
    }
    @Override
    public void draw(@NonNull Canvas canvas) {
        rectF.set(getBounds());
        path.reset();
        path.addRoundRect(rectF, radius, radius, Path.Direction.CW);
        canvas.save();
        canvas.clipPath(path);
        if (bitmap != null) {
            canvas.drawBitmap(bitmap, null, getBounds(), paint);
        }
        canvas.restore();
    }

    @Override
    public void setAlpha(int i) {

    }

    @Override
    public void setColorFilter(@Nullable ColorFilter colorFilter) {

    }

    @Override
    public int getOpacity() {
        return PixelFormat.UNKNOWN;
    }
}
