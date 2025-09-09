package com.hoolai.access.open.fastaccess.interf;

import com.hoolai.access.open.fastaccess.channel.result.LoginResult;

public interface HLAccountListener {

    void onRefreshUser(LoginResult result);

    void onLoginSuccess(LoginResult result);

    void onLoginFailed(String reason);

    @Deprecated
    default void onLogout(Object... var1) {
        onLogout();
    }

    default void onLogout() {
    }

}
