package com.hoolai.access.open.fastaccess.channel.interf;

import com.hoolai.access.open.fastaccess.channel.result.InitResult;

/**
 * @author zhengyingbing
 * @date: 2022/9/22 19:18
 * @desc 初始化、退出及更新
 */
public interface ChannelSystemListener {

    void onInitSuccess();

    void onInitFailed(String reason);

    void onCustomExit();

    void onExitSuccess(String result);

    void onUpdate(String data);
}