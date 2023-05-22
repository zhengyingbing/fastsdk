package com.hoolai.access.open.fastaccess.utils;

import android.app.Dialog;

/**
 * @author gaor
 * @className: GeneralCallback
 * @description TODO 描述
 * @date 2021/12/28 12:54
 */
public interface GeneralCallback {

    void onSuccess(Dialog dialog, String userName, String idCard);

    void onFailed(Dialog dialog, String msg);
}
