package com.hoolai.access.open.fastaccess.channel.interf;

import java.util.Map;
/**
 * @author: zhengyingbing
 * @desc: 渠道层的支付回调接口
 * @date: 2022/9/22 19:18
 */
public interface ChannelAccountListener {

    void onLoginSuccess(String channelUid, String token, Map<String, String> optInfo);

    void onLoginFailed(String reason);

    void onLogout(Object... var1);

}
