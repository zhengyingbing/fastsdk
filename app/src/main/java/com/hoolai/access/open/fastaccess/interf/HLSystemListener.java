package com.hoolai.access.open.fastaccess.interf;

import com.hoolai.access.open.fastaccess.channel.result.InitResult;

/**
 * @author zhengyingbing
 * @date 2022/5/10 14:28
 * @desc 初始化、退出及更新
 */
public interface HLSystemListener {

    void onInitSuccess(InitResult result);

    void onInitFailed(String reason);

    void onCustomExit();

    void onExitSuccess(String result);

    void onUpdate(String data);
}