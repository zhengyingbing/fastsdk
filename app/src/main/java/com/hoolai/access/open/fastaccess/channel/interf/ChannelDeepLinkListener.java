package com.hoolai.access.open.fastaccess.channel.interf;

/**
 * @author gaor
 * @date 2024/1/24 16:43
 * @description share
 */
public interface ChannelDeepLinkListener {
    /**
     * deeplink
     * @param result JSONString
     */
    default void deepLinkSuccess(String result){}
}
