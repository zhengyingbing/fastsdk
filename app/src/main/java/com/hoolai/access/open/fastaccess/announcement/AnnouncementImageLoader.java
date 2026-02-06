package com.hoolai.access.open.fastaccess.announcement;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;

import com.hoolai.access.open.fastaccess.utils.Logger;
import com.hoolai.access.open.fastaccess.utils.ThreadPoolManager;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;

/**
 * @author: zyb
 * @desc: 图片加载器
 * @date:
 */
public class AnnouncementImageLoader {

    private final Handler handler = new Handler(Looper.getMainLooper());

    public interface OnBitmapLoadedListener {
        void onBitmapLoaded(Bitmap bitmap);

        void onFailure(Exception e);
    }

    public void loadImg(final String src, int targetWidth, final OnBitmapLoadedListener listener) {
        if (listener == null) {
            return;
        }
        if (TextUtils.isEmpty(src)) {
            listener.onFailure(new Exception("The image path is empty."));
            return;
        }
        if (src.startsWith("http")) {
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
                        byte[] data = readStream(input);
                        // 获取图片原始尺寸
                        BitmapFactory.Options options = new BitmapFactory.Options();
                        options.inJustDecodeBounds = true;
                        BitmapFactory.decodeByteArray(data, 0, data.length, options);
                        int width = options.outWidth;
                        options.inSampleSize = Math.round((float) width / targetWidth);
                        Logger.i("图片实际宽度：" + width + "， 压缩比例：" + options.inSampleSize);
                        options.inJustDecodeBounds = false;
                        bitmap = BitmapFactory.decodeByteArray(data, 0, data.length, options);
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
        } else {
            // 仅解码边界,获取宽高
            final BitmapFactory.Options options = new BitmapFactory.Options();
            options.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(src, options);
            //图片实际宽度，按图片宽度进行等比压缩
            int width = options.outWidth;
            options.inSampleSize = Math.round((float) width / targetWidth);
            // 计算压缩比例
            options.inJustDecodeBounds = false;
            Bitmap bitmap = BitmapFactory.decodeFile(src, options);
            if (bitmap != null) {
                listener.onBitmapLoaded(bitmap);
            } else {
                listener.onFailure(new Exception("Check if read-write permissions have been granted"));
            }
        }
    }

    private static byte[] readStream(InputStream input) throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        byte[] buffer = new byte[4096];
        int length;
        while ((length = input.read(buffer)) != -1) {
            output.write(buffer, 0, length);
        }
        return output.toByteArray();
    }

}
