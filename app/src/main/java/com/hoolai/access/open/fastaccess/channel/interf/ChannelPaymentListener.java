package com.hoolai.access.open.fastaccess.channel.interf;

import com.hoolai.access.open.fastaccess.channel.request.GoodsInfo;

import java.util.List;

/**
 * @author: zhengyingbing
 * @desc: 渠道层的支付回调接口
 * @date: 2022/9/22 19:18
 */
public interface ChannelPaymentListener {

    void onPaySuccess();

    void onPayFailed(String reason);

    default void onQuerySuccess(List<GoodsInfo> products){};

}