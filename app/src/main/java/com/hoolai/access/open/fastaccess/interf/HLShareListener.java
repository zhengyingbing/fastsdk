package com.hoolai.access.open.fastaccess.interf;

/**
 * @author: zhengyingbing
 * @desc: 分享回调
 * @date: 2022/10/18 9:40
 */
public interface HLShareListener {

    void onShareSuccess();

    void onShareFailed(String reason);

}
