package com.hoolai.access.open.fastaccess.splash;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.view.View;
import android.view.animation.AccelerateInterpolator;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.view.animation.AnimationSet;
import android.view.animation.DecelerateInterpolator;
import android.widget.ImageView;

import androidx.annotation.Nullable;

import com.hoolai.access.open.fastaccess.utils.Logger;
import com.hoolai.access.open.fastaccess.utils.ResUtils;

import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;

public class HLSplashActivity extends Activity {

    public static final String BACKGROUND_COLOR = "hl_backgroundColor";
    public static final String IS_LANDSCAPE = "hl_landscape";
    ImageView mImageView;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Intent intent = getIntent();
        int color = intent.getIntExtra(BACKGROUND_COLOR, -1);
        boolean landscape = intent.getBooleanExtra(IS_LANDSCAPE, true);
        setRequestedOrientation(landscape ? ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
                : ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        Logger.i("闪屏页步骤1");
        setContentView(ResUtils.getLayoutId("hl_splash"));
        mImageView = findViewById(ResUtils.getViewId("hl_splash_iv"));
        addSplash(landscape);
        Logger.i("闪屏页步骤2");
    }

    protected void addSplash(boolean landscape) {
        String assetDir = "hl_splash_images";
        if (landscape) {
            assetDir += "/landscape";
        } else {
            assetDir += "/portrait";
        }
        String[] assetPaths = new String[0];
        try {
            assetPaths = getAssets().list(assetDir);
        } catch (IOException e) {
            Logger.i("load assets splash error");
        }
        Logger.i("assetsPaths size " + assetPaths.length);
        Arrays.sort(assetPaths);
        Logger.i("闪屏页步骤3");
        play(assetDir, assetPaths);
    }

    private int i = 0;
    private void play(String assetDir, String[] assetPaths){
        if (i >= assetPaths.length){
            setResult(1001);
            finish();
            return;
        }
        String url = assetDir + "/" + assetPaths[i];
        Logger.i("地址：" + url);
        try {
            InputStream stream = getAssets().open(url);
            Bitmap bitmap = BitmapFactory.decodeStream(stream);
            mImageView.setImageBitmap(bitmap);
            i++;
        } catch (IOException e) {
            Logger.i("load asset splash failed : " + e);
        }

        Animation animation = getAnimation();
        animation.setAnimationListener(new Animation.AnimationListener() {
            public void onAnimationStart(Animation paramAnimation) {
            }

            public void onAnimationRepeat(Animation paramAnimation) {
            }

            public void onAnimationEnd(Animation paramAnimation) {
                mImageView.setVisibility(View.INVISIBLE);
                play(assetDir, assetPaths);
            }
        });
        mImageView.startAnimation(animation);
        mImageView.setVisibility(View.VISIBLE);
    }


    private Animation getAnimation() {
        Animation fadeIn = new AlphaAnimation(0.0F, 1.0F);
        fadeIn.setInterpolator(new DecelerateInterpolator());
        fadeIn.setDuration(500L);

        Animation fadeOut = new AlphaAnimation(1.0F, 0.0F);
        fadeOut.setInterpolator(new AccelerateInterpolator());
        fadeOut.setStartOffset(1500L);
        fadeOut.setDuration(500L);

        AnimationSet animation = new AnimationSet(false);
        animation.addAnimation(fadeIn);
        animation.addAnimation(fadeOut);

        return animation;
    }

}
