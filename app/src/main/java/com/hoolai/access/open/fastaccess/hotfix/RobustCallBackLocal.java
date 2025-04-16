package com.hoolai.access.open.fastaccess.hotfix;

import android.content.Context;
import android.util.Log;

import com.access.platform.library.AccessDataMgr;
import com.access.platform.library.model.DataFlag;
import com.access.platform.library.model.DataType;
import com.hoolai.access.open.fastaccess.utils.Logger;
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

    }

    @Override
    public void logNotify(String log, String where, Patch patch) {
        Log.d("RobustCallBack", "logNotify log: " + log);
        Log.d("RobustCallBack", "logNotify where: " + where);
    }

    @Override
    public void exceptionNotify(Throwable throwable, String where, Patch patch) {
        Log.e("RobustCallBack", "exceptionNotify where: " + where, throwable);
    }

    private void sendServer(Context context, String msg){
        Map<DataFlag, String> data = new HashMap<>();
        data.put(DataFlag.EXTEND_ACTION, "hotfix_exception");
        data.put(DataFlag.EXTRA,"exception:"+msg);
        Logger.d("send hotfix_exception:" + msg);
        AccessDataMgr.dataInstance().SendData(DataType.CUSTOMER_ACTION, data);
    }

}