package com.hoolai.access.open.fastaccess.splash;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;

import com.hoolai.access.open.fastaccess.listen.GlobalRegister;
import com.hoolai.access.open.fastaccess.listen.PrivacyDialogNotify;
import com.hoolai.access.open.fastaccess.utils.Logger;

/**
 * @author gaor
 * @date 2025/6/26 10:40
 * @description 启动Activity
 */
public class LauncherActivity extends Activity {

    final String TAG = "LauncherActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Logger.i("LauncherActivity onCreate");
        View decorView = getWindow().getDecorView();
        int uiOptions = View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN;
        decorView.setSystemUiVisibility(uiOptions);

        if (GlobalRegister.getInstance().status){
            this.finish();
            overridePendingTransition(0, 0);
        }

        GlobalRegister customRegister = GlobalRegister.getInstance();
        customRegister.register(new PrivacyDialogNotify() {

            @Override
            public void close(String jsonStr) {
                Logger.i("LauncherActivity close Page!");
                customRegister.unRegister(GlobalRegister.RegisterType.PrivacyDialogNotify);
                LauncherActivity.this.finish();
                overridePendingTransition(0, 0);
            }
        });
    }

    @Override
    public void onBackPressed() {
       //super.onBackPressed();
        Logger.d("LauncherActivity 禁用onBackPressed");
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        Logger.d("LauncherActivity onDestroy");
    }
}
