package com.hoolai.access.open.fastaccess.channel.test;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.annotation.Nullable;

import com.hoolai.access.open.fastaccess.channel.FastSdk;
import com.hoolai.access.open.fastaccess.channel.result.InitResult;
import com.hoolai.access.open.fastaccess.channel.result.LoginResult;
import com.hoolai.access.open.fastaccess.utils.ResUtils;

public class TestActivity extends Activity {

    String[] strs = {"初始化", "登录", "支付", "登出"};
    private Button leftBtn, rightBtn;
    private int type;
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(ResUtils.getLayoutId("hl_test_activity"));
        findViewById(ResUtils.getViewId("test_btn1"));
        type = getIntent().getIntExtra("type", 0);
        leftBtn = findViewById(ResUtils.getViewId("test_btn1"));
        rightBtn = findViewById(ResUtils.getViewId("test_btn2"));
        if (type == 3){
            rightBtn.setVisibility(View.GONE);
        }
        leftBtn.setText(strs[type] + "成功");
        rightBtn.setText(strs[type] + "失败");
    }

    public void leftClick(View v){
        switch (type){
            case 0:
                InitResult initResult = new InitResult();
                initResult.setChannel("渠道名称");
                initResult.setChannelId(10000);
                initResult.setGameId(100);
                FastSdk.hlSystemListener.onInitSuccess(initResult);
                finish();
                break;
            case 1:
                LoginResult result = new LoginResult();
                result.setAccessToken("aihq87haf");
                result.setChannelUid("176151");
                result.setNickName("测试");
                result.setChannel("渠道");
                FastSdk.hlAccountListener.onLoginSuccess(result);
                finish();
                break;
            case 2:
                FastSdk.hlPaymentListener.onPaySuccess("支付成功");
                finish();
                break;
        }
    }

    public void rightClick(View v){
        switch (type){
            case 0:
                FastSdk.hlSystemListener.onInitFailed("初始化失败");
                finish();
                break;
            case 1:
                FastSdk.hlAccountListener.onLoginFailed("登录失败");
                finish();
                break;
            case 2:
                FastSdk.hlPaymentListener.onPayFailed("支付失败");
                finish();
                break;
        }
    }

    public static void start(Context context, int value) {
        Intent starter = new Intent(context, TestActivity.class);
        starter.putExtra("type", value);
        context.startActivity(starter);
    }
}
