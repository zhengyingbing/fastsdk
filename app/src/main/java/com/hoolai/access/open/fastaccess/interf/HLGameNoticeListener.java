package com.hoolai.access.open.fastaccess.interf;

import com.access.platform.library.model.Announcement;
import com.hoolai.access.open.fastaccess.channel.result.InitResult;

import java.util.List;

/**
 * @author zhengyingbing
 * @date 2022/5/10 14:28
 * @desc 初始化、退出及更新
 */
public interface HLGameNoticeListener {

    void onNotifyAnnounce(List<Announcement> list);

}