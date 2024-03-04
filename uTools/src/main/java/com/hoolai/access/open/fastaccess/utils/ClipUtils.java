package com.hoolai.access.open.fastaccess.utils;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.text.TextUtils;

/**
 * @author: zhengyingbing
 * @desc: 复制到剪切板
 * @date: 2022/12/9 16:38
 */
public class ClipUtils {

    public static void copyText(Context context, String text, String toastStr){
        ClipboardManager cmb = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
        cmb.setPrimaryClip(ClipData.newPlainText(null, text));
        if (!TextUtils.isEmpty(toastStr)){
            ToastUtils.toast(toastStr);
        }
    }

    public static void copyText(Context context, String text){
        copyText(context, text, "");
    }

}
