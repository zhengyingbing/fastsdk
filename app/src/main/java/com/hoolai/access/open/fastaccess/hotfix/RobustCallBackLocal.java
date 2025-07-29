package com.hoolai.access.open.fastaccess.hotfix;

import android.util.Log;

import com.hoolai.access.open.fastaccess.utils.Logger;
import com.hoolai.access.open.fastaccess.utils.SPUtils;
import com.meituan.robust.Patch;
import com.meituan.robust.RobustCallBack;

import java.util.List;

/**
 * Created by hedingxu on 17/11/26.
 */
public class RobustCallBackLocal implements RobustCallBack {

    @Override
    public void onPatchListFetched(boolean result, boolean isNet, List<Patch> patches) {
        Log.d("RobustCallBack", "onPatchListFetched result: " + result);
        Log.d("RobustCallBack", "onPatchListFetched isNet: " + isNet);
        for (Patch patch : patches) {
            Log.d("RobustCallBack", "onPatchListFetched patch: " + patch.getName());
        }
    }

    @Override
    public void onPatchFetched(boolean result, boolean isNet, Patch patch) {
        Log.d("RobustCallBack", "onPatchFetched result: " + result);
        Log.d("RobustCallBack", "onPatchFetched isNet: " + isNet);
        Log.d("RobustCallBack", "onPatchFetched patch: " + patch.getName());
    }

    @Override
    public void onPatchApplied(boolean result, Patch patch) {
        SPUtils.getInstance().setStatus(patch.getName() + "_" + patch.getMd5(), !result);
        Logger.data("RobustCallBack", "onPatchApplied patch Md5: " + patch.getMd5() + " name: " + patch.getName() + " result: " + result);
        ReportTask.getInstance().toDexEventReport(patch, result ? HotFixConstants.HOTFIX_STATUS_SUCCESS : HotFixConstants.HOTFIX_STATUS_FAIL, result ? "ok" : "fail");
    }

    @Override
    public void logNotify(String log, String where, Patch patch) {
        Logger.data("RobustCallBack", "logNotify patch Md5: " + patch.getMd5() + " name: " + patch.getName() + " log: " + log + " where: " + where);
        ReportTask.getInstance().toDexEventReport(patch, HotFixConstants.HOTFIX_STATUS_EXCEPTION, log);
    }

    @Override
    public void exceptionNotify(Throwable throwable, String where, Patch patch) {
        Logger.data("RobustCallBack", "exceptionNotify patch Md5: " + patch.getMd5() + " name: " + patch.getName() + " where: " + where + " throwable: " + Log.getStackTraceString(throwable));
        String message = throwable.getMessage();
        String msg = throwable.getStackTrace()[0].toString();
        String k = msg + "@msg=" + message;
        String v = k.replaceAll(":", "#").replaceAll(",", "@");
        ReportTask.getInstance().toDexEventReport(patch, HotFixConstants.HOTFIX_STATUS_EXCEPTION, v);
    }
}