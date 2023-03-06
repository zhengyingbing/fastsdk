package com.hoolai.access.open.fastaccess.channel.test;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;

import com.access.platform.library.AccessUserMgr;
import com.hoolai.access.open.fastaccess.channel.AbsActivityManager;
import com.hoolai.access.open.fastaccess.utils.Logger;
import com.hoolai.access.open.fastaccess.utils.ResUtils;
import com.hoolai.access.open.fastaccess.utils.SPUtils;
import com.hoolai.access.open.fastaccess.utils.ThreadPoolManager;
import com.hoolai.access.open.fastaccess.utils.ToastUtils;
import com.hoolai.access.open.fastaccess.utils.ViewUtils;
import com.hoolai.access.open.fastaccess.view.LoadingManager;

public class TestLoginActivity extends Activity {
    private EditText etUser, etPwd;
    private Button btnLogin;
    private static final String KEY_USER = "user";
    private static final String KEY_PWD = "pwd";
    private static String user;
    private static String pwd;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        hideStatusNavigationBar();
        super.onCreate(savedInstanceState);
        setContentView(ResUtils.getLayoutId("hl_test_login_activity"));
        AbsActivityManager.getInstance().popActivity(this);
        etUser = findViewById(ResUtils.getViewId("login_et_user"));
        etPwd = findViewById(ResUtils.getViewId("login_et_pwd"));
        etUser.setText(SPUtils.getInstance().getStringValue(KEY_USER));
        etPwd.setText(SPUtils.getInstance().getStringValue(KEY_PWD));
        btnLogin = findViewById(ResUtils.getViewId("login_btn"));
        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                user = etUser.getText().toString().trim();
                pwd = etPwd.getText().toString().trim();
                if (TextUtils.isEmpty(user) || TextUtils.isEmpty(pwd)) {
                    ToastUtils.toast("账号密码不符合规范");
                    Logger.i("账号密码不符合规范");
                    return;
                }
                if (!ViewUtils.isFastDoubleClick("loginByOldUser")) {
                    LoadingManager.show(TestLoginActivity.this, "loading");
                    ThreadPoolManager.CACHED_EXECUTOR.execute(new Runnable() {
                        @Override
                        public void run() {
                            AccessUserMgr.userInstance().UsernamePwdAuth(user, pwd);
                        }
                    });
                }
            }
        });
    }

    public static void start(Context context) {
        Intent starter = new Intent(context, TestLoginActivity.class);
        context.startActivity(starter);
    }

    public static void saveAccountInfo(){
        SPUtils.getInstance().setStringValue(KEY_USER, user);
        SPUtils.getInstance().setStringValue(KEY_PWD, pwd);
    }

    //隐身导航栏
    private void hideStatusNavigationBar() {
        if (Build.VERSION.SDK_INT >= 19) {
            View decorView = getWindow().getDecorView();
            this.getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                    WindowManager.LayoutParams.FLAG_FULLSCREEN);

            final int uiFlags = View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                    | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                    | View.SYSTEM_UI_FLAG_FULLSCREEN //hide statusBar
                    | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                    | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                    | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY; //hide navigationBar
            decorView.setSystemUiVisibility(uiFlags);
        }
    }
}
