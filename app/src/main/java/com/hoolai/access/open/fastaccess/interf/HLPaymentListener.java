package com.hoolai.access.open.fastaccess.interf;

import com.hoolai.access.open.fastaccess.channel.request.GoodsInfo;

import java.util.List;

/**
 * @author: zhengyingbing
 * @desc: 支付回调接口
 * @date: 2021/10/20 17:18
 */
public interface HLPaymentListener {

    void onPaySuccess(String result);

    void onPayFailed(String reason);

    default void onQuerySuccess(List<GoodsInfo> products){};

}