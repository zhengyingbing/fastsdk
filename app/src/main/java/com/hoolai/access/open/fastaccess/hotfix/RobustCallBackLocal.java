package com.hoolai.access.open.fastaccess.hotfix;

import android.content.Context;
import android.util.Log;

import com.access.platform.library.AccessDataMgr;
import com.access.platform.library.model.DataFlag;
import com.access.platform.library.model.DataType;
import com.hoolai.access.open.fastaccess.utils.Logger;
import com.hoolai.access.open.fastaccess.utils.SPUtils;
import com.meituan.robust.Patch;
import com.meituan.robust.RobustCallBack;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
        Log.d("RobustCallBack", "onPatchApplied result: " + result);
        Log.d("RobustCallBack", "onPatchApplied patch: " + patch.getName());
        ReportTask.getInstance().toDexEventReport(patch.getMd5(), result ? HotFixConstants.HOTFIX_STATUS_SUCCESS : HotFixConstants.HOTFIX_STATUS_FAIL, result ? "ok" : "fail");
    }

    @Override
    public void logNotify(String log, String where, Patch patch) {
        Log.d("RobustCallBack", "logNotify log: " + log);
        Log.d("RobustCallBack", "logNotify where: " + where);
        ReportTask.getInstance().toDexEventReport(patch.getMd5(), HotFixConstants.HOTFIX_STATUS_EXCEPTION, log);
    }

    @Override
    public void exceptionNotify(Throwable throwable, String where, Patch patch) {
        Log.e("RobustCallBack", "exceptionNotify where: " + where, throwable);
//        SPUtils.getInstance().setStatus(HotFixConstants.HOTFIX_DEX_EXCEPTION, true);
        String message = throwable.getMessage();
        String msg = throwable.getStackTrace()[0].toString();
        String k = msg + "@msg=" + message;
        String v = k.replaceAll(":", "#").replaceAll(",", "@");
        ReportTask.getInstance().toDexEventReport(patch.getMd5(), HotFixConstants.HOTFIX_STATUS_EXCEPTION, v);
    }
}