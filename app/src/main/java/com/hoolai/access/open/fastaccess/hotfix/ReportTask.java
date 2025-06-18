package com.hoolai.access.open.fastaccess.hotfix;

import com.access.platform.library.AccessDataMgr;
import com.access.platform.library.model.DataFlag;
import com.access.platform.library.model.DataType;
import com.hoolai.access.log.LogUtils;
import com.hoolai.access.open.fastaccess.data.ReportData;
import com.meituan.robust.Patch;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * @author gaor
 * @date 2025/3/20 11:45
 * @description exception report to server
 */
public class ReportTask {

    private static final String TAG = "ReportTask";
    private static volatile ReportTask mInstance;
    // 报送数据队列
    private final ConcurrentLinkedQueue<ReportData> mReportQueue;
    // 是否正在报送的标志
    private final AtomicBoolean mIsReporting;

    public static ReportTask getInstance() {
        if (mInstance == null) {
            synchronized (ReportTask.class) {
                if (mInstance == null) {
                    mInstance = new ReportTask();
                }
            }
        }
        return mInstance;
    }

    private ReportTask() {
        mReportQueue = new ConcurrentLinkedQueue<>();
        mIsReporting = new AtomicBoolean(false);
    }

    /**
     * 添加报送数据到队列
     *
     * @param data 报送数据
     */
    public void addReportData(ReportData data) {
        if (data == null) {
            LogUtils.e(TAG, "addReportData: data is null");
            return;
        }
        mReportQueue.offer(data);
        LogUtils.i(TAG, "add Data Queue: " + data.toString() + ", size: " + mReportQueue.size());

        if (mIsReporting.compareAndSet(false, true)) {
            processReportQueue();
        }
    }

    /**
     * 通知开始报送
     * 此方法会触发队列中的数据开始报送
     */
    public void notifyStartReport() {
        if (mIsReporting.compareAndSet(false, true)) {
            LogUtils.i(TAG, "开始报送任务");
            processReportQueue();
        } else {
            LogUtils.i(TAG, "报送任务已在进行中");
        }
    }

    /**
     * 清空报送队列
     */
    public void clearQueue() {
        mReportQueue.clear();
        LogUtils.i(TAG, "报送队列已清空");
    }

    /**
     * 关闭报送管理器
     * 应在应用退出时调用
     */
    public void shutdown() {
        clearQueue();
        LogUtils.i(TAG, "报送管理器已关闭");
    }

    /**
     * 处理报送队列
     */
    private void processReportQueue() {
        LogUtils.i(TAG, "开始处理队列，当前队列大小: " + mReportQueue.size());
        while (!mReportQueue.isEmpty()) {
            ReportData data = mReportQueue.poll();
            if (data != null) {
                try {
                    String eventName = data.getEventName();
                    String md5 = data.getMd5();
                    String msg = data.getExceptionMsg();
                    Map<DataFlag, String> dataInfo = new HashMap<>();
                    dataInfo.put(DataFlag.EXTEND_ACTION, eventName);
                    msg = msg.replaceAll(":", "#").replaceAll(",", "@");
                    dataInfo.put(DataFlag.EXTRA, "reason:" + msg + ",uniqueId:" + md5 + ",strategyId:" + data.getStrategyId());
                    AccessDataMgr.dataInstance().SendData(DataType.CUSTOMER_ACTION, dataInfo);
                } catch (Exception e) {
                    LogUtils.e(TAG, "报送数据异常: " + e.getMessage());
                }
            }
        }
        // 报送完成，重置状态
        mIsReporting.set(false);
        LogUtils.i(TAG, "报送队列处理完成");
    }

    public void toDexEventReport(Patch patch, String eventName, String exceptionMsg) {
        ReportData reportData = new ReportData();
        reportData.setMd5(patch.getMd5());
        reportData.setEventName(eventName);
        reportData.setExceptionMsg(exceptionMsg);
        reportData.setStrategyId(patch.getStrategyId());
        LogUtils.i(TAG, "toDexEventReport: " + reportData.toString());
        addReportData(reportData);
    }
}
