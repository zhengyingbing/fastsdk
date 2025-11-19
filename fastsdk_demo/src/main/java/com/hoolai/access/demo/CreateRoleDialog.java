package com.hoolai.access.demo;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;

import com.hoolai.access.open.fastaccess.utils.ResUtils;
import com.hoolai.access.open.fastaccess.utils.ToastUtils;

public class CreateRoleDialog extends Dialog {

    private Activity context;
    private CreateRoleDialog.ItemClickListener clickListener;
    private EditText idEt;
    private EditText nameEt;
    private EditText levelEt;

    public CreateRoleDialog(Activity context, CreateRoleDialog.ItemClickListener clickListener) {
        super(context, ResUtils.getStyleId("HlSplashTransparent"));
        this.context = context;
        this.clickListener = clickListener;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        View contentView = inflater.inflate(R.layout.dialog_createrole, null);
        setContentView(contentView);
        setCanceledOnTouchOutside(true);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_HIDE_NAVIGATION);
        getWindow().getDecorView().setOnSystemUiVisibilityChangeListener(new View.OnSystemUiVisibilityChangeListener() {
            @Override
            public void onSystemUiVisibilityChange(int visibility) {
                int uiOptions = View.SYSTEM_UI_FLAG_LAYOUT_STABLE |
                        //布局位于状态栏下方
                        View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION |
                        //全屏
                        View.SYSTEM_UI_FLAG_FULLSCREEN |
                        //隐藏导航栏
                        View.SYSTEM_UI_FLAG_HIDE_NAVIGATION |
                        View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN;
                uiOptions |= 0x00001000;
                getWindow().getDecorView().setSystemUiVisibility(uiOptions);
            }
        });
        idEt = contentView.findViewById(R.id.activity_main_et_role_id);
        nameEt = contentView.findViewById(R.id.activity_main_et_role_name);
        levelEt = contentView.findViewById(R.id.activity_main_et_role_level);
        Button saveBtn = contentView.findViewById(R.id.activity_main_et_role_save);
        saveBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String id = idEt.getText().toString();
                String name = nameEt.getText().toString();
                String level = levelEt.getText().toString();
                if (TextUtils.isEmpty(id) || TextUtils.isEmpty(name) || TextUtils.isEmpty(level)) {
                    ToastUtils.toast("角色信息不可为空");
                    return;
                }
                clickListener.onItemClick(id, name, level);
                dismiss();
            }
        });
    }

    public interface ItemClickListener {
        void onItemClick(String id, String name, String level);
    }
}
