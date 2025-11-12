package com.hoolai.access.open.fastaccess.announcement;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Handler;
import android.os.Looper;

import com.hoolai.access.open.fastaccess.utils.Logger;
import com.hoolai.access.open.fastaccess.utils.ThreadPoolManager;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;

/**
 * @author: zyb
 * @desc: 图片加载器
 * @date:
 */
public class ImageLoader {

    private final Handler handler = new Handler(Looper.getMainLooper());
    public interface OnBitmapLoadedListener {
        void onBitmapLoaded(Bitmap bitmap);
        void onFailure(Exception e);
    }

    //加载网络图片
    public void loadOnlineImg(final String src, final OnBitmapLoadedListener listener) {
        if (src == null || src.isEmpty() || listener == null) {
            return;
        }
        ThreadPoolManager.CACHED_EXECUTOR.execute(new Runnable() {
            @Override
            public void run() {
                Bitmap bitmap = null;
                Exception exception = null;
                HttpURLConnection connection = null;
                InputStream input = null;

                try {
                    URL url = new URL(src);
                    connection = (HttpURLConnection) url.openConnection();
                    connection.setDoInput(true);
                    connection.connect();

                    input = connection.getInputStream();
                    bitmap = BitmapFactory.decodeStream(input);

                } catch (Exception e) {
                    exception = e;
                    e.printStackTrace();
                } finally {
                    try {
                        if (input != null) {
                            input.close();
                        }
                    } catch (Exception ignore) {
                    }
                    if (connection != null) {
                        connection.disconnect();
                    }
                }

                final Bitmap finalBitmap = bitmap;
                final Exception finalException = exception;
                handler.post(new Runnable() {
                    @Override
                    public void run() {
                        if (finalBitmap != null) {
                            listener.onBitmapLoaded(finalBitmap);
                        } else if (finalException != null) {
                            listener.onFailure(finalException);
                        } else {
                            listener.onFailure(new Exception("Failed to decode image or connection error."));
                        }
                    }
                });
            }
        });
    }

    //加载本地图片
    public Bitmap loadLocalImg(String path, int reqWidth, int reqHeight) {
        Logger.i("加载本地图片，参数  宽：" + reqWidth + "，高：" + reqHeight + "， 图片路径：" + path);
        // 1. 设置 inJustDecodeBounds 为 true，仅解码边界（获取宽高）
        final BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(path, options);

        // 2. 计算采样率 (inSampleSize)
        // options.outWidth 和 options.outHeight 包含了图片的原始宽高
        options.inSampleSize = calculateInSampleSize(options, reqWidth, reqHeight);

        // 3. 设置 inJustDecodeBounds 为 false，并解码真正的 Bitmap
        options.inJustDecodeBounds = false;
//        Bitmap bmp = BitmapFactory.decodeFile(path, options);
        return BitmapFactory.decodeFile(path, options);
    }

    //压缩图片
    private int calculateInSampleSize(
            BitmapFactory.Options options, int reqWidth, int reqHeight) {
        final int height = options.outHeight;
        final int width = options.outWidth;
        int inSampleSize = 1;

        if (height > reqHeight || width > reqWidth) {
            final int halfHeight = height / 2;
            final int halfWidth = width / 2;

            // 计算最大的 inSampleSize，确保图片大于等于请求的宽高
            while ((halfHeight / inSampleSize) >= reqHeight
                    && (halfWidth / inSampleSize) >= reqWidth) {
                inSampleSize *= 2;
            }
        }
        return inSampleSize;
    }
}
