package com.hoolai.access.open.fastaccess.channel;

import android.app.Activity;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.view.WindowManager;

import androidx.annotation.Nullable;

import com.access.platform.library.AccessDynamicMgr;
import com.access.platform.library.AccessFetchMgr;
import com.hoolai.access.open.fastaccess.view.HLDialog;

public class ChannelDialogActivity extends Activity {

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        AbsActivityManager.getInstance().popActivity(this);
        hideStatusNavigationBar();
        View decorView = getWindow().getDecorView();
//        int uiOptions = View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
//                | View.SYSTEM_UI_FLAG_FULLSCREEN;
//        decorView.setSystemUiVisibility(uiOptions);
        HLDialog.Builder builder = new HLDialog.Builder(this);
        Intent intent = getIntent();
        String message = intent.getStringExtra("message");
        if (TextUtils.isEmpty(message)) {
            AbsActivityManager.getInstance().finishActivity(ChannelDialogActivity.this);
        }
        String title = AccessFetchMgr.fetchInstance().LocalizationDes("tip");
        if (TextUtils.isEmpty(title)){
            title = "提示";
        }
        builder.setTitle(title)
                .setMessage(message)
                .setPositiveButton(new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.dismiss();
                        AbsActivityManager.getInstance().finishActivity(ChannelDialogActivity.this);
                        AccessDynamicMgr.dynamicInstance().FinishDialog();
                    }
                }).create();
        if (!intent.getBooleanExtra("modal", true)) {
            builder.setNegativeButton(new DialogInterface.OnClickListener() {
                public void onClick(DialogInterface dialog, int which) {
                    dialog.dismiss();
                }
            }).create();
        }
    }

    //隐身导航栏
    private void hideStatusNavigationBar(){
        if(Build.VERSION.SDK_INT>=19){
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

   public static void start(Context context, Intent intent) {
       Intent starter = new Intent(context, ChannelDialogActivity.class);
       starter.putExtras(intent);
       context.startActivity(starter);
   }
}
