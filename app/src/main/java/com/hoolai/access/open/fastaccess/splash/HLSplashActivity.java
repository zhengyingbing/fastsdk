package com.hoolai.access.open.fastaccess.splash;

import android.app.Activity;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.AccelerateInterpolator;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.view.animation.AnimationSet;
import android.view.animation.DecelerateInterpolator;
import android.widget.ImageView;
import android.widget.TextView;

import com.hoolai.access.open.fastaccess.utils.Logger;
import com.hoolai.access.open.fastaccess.utils.ResUtils;

import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;

public class HLSplashActivity extends Activity {

    public static final String BACKGROUND_COLOR = "hl_backgroundColor";
    public static final String IS_GAME_APK = "hl_isGameApk";
    ImageView mImageView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        View decorView = getWindow().getDecorView();
        int uiOptions = View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN;
        decorView.setSystemUiVisibility(uiOptions);
        Intent intent = getIntent();
        boolean isGameApk = intent.getBooleanExtra(IS_GAME_APK, false);
        Configuration mConfiguration = getResources().getConfiguration();
        int ori = mConfiguration.orientation;
        boolean isLandscape = ori == Configuration.ORIENTATION_LANDSCAPE;
        setContentView(ResUtils.getLayoutId("hl_splash"));
        mImageView = findViewById(ResUtils.getViewId("hl_splash_iv"));
        TextView tv = findViewById(ResUtils.getViewId("hl_splash_tv"));
        if (isGameApk){//是否母包
            mImageView.setVisibility(View.GONE);
            new Handler().postDelayed(new Runnable() {
                @Override
                public void run() {
                    setResult(1001);
                    finish();
                }
            }, 1000);
        }else{
            tv.setVisibility(View.GONE);
            addSplash(isLandscape);
        }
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
        Arrays.sort(assetPaths);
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
            @Override
            public void onAnimationStart(Animation paramAnimation) {
            }

            @Override
            public void onAnimationRepeat(Animation paramAnimation) {
            }
            @Override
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

    private void hideStatusBar(){
        Window window = getWindow();
        window.setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
        window.getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN |
                View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
        WindowManager.LayoutParams lp = window.getAttributes();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P){
            lp.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
        }
        window.setAttributes(lp);
    }
}
