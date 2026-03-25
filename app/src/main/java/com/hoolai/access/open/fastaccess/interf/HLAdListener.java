package com.hoolai.access.open.fastaccess.interf;

/**
 * @author gr
 * @date: 2026/03/23 19:18
 * @desc 展示，展示失败，关闭，奖励回调
 */
public interface HLAdListener {

    void onAdShowed(String placementId, String adType);

    void onAdShowFailed(String placementId, String adType, String code, String message);

    void onAdClosed(String placementId, String adType);

    void onUserEarnedReward(String placementId, String rewardType, int rewardAmount);
}
