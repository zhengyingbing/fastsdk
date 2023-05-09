package com.hoolai.access.open.fastaccess.channel.interf;

import java.util.Map;

/**
 * @author: zhengyingbing
 * @desc: 隐私弹框回调
 * @date: 2023/5/5 14:04
 */
public interface ChannelAgreementListener {

    /**
     * 渠道隐私弹框已同意
     */
    void isAgree();

    /**
     * 渠道没有隐私弹框
     * @param map
     */
    default void noPolicy(Map<String, String> map){};
}
