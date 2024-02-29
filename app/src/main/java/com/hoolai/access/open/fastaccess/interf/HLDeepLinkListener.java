package com.hoolai.access.open.fastaccess.interf;

/**
 * @author gaor
 * @date 2024/1/24 16:53
 * @description deeplink
 */
public interface HLDeepLinkListener {
    /**
     * deeplink 回调成功
     * @param result JSONString
     */
    default void onDeepLinkSuccess(String result){}
}
