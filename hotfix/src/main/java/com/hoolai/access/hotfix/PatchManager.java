package com.hoolai.access.hotfix;

import android.content.Context;
import android.text.TextUtils;

import com.access.platform.library.AccessConfigMgr;
import com.access.platform.library.AccessDataMgr;
import com.access.platform.library.model.DataFlag;
import com.access.platform.library.model.DataType;
import com.hoolai.access.open.fastaccess.utils.Logger;
import com.hoolai.access.open.fastaccess.utils.SPUtils;
import com.hoolai.access.open.fastaccess.utils.ThreadPoolManager;
import com.hoolai.access.open.fastaccess.utils.VersionUtils;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

/**
 * @author gaor
 * @description 补丁管理
 * @date 2023/2/7 21:47
 */
public class PatchManager {

    private static final ArrayList<File> LOAD_DEX_LIST = new ArrayList<>();

    private static final boolean isVmArt = PatchCheckInternals.isVmArt();

    /**
     * load dex dispose
     */
    public static void loadDex(Context context) {
        try {
            String sdkVersion = VersionUtils.getSdkVersion(context).trim();
            String dexFilePath = SPUtils.getInstance().getStringValue(sdkVersion);
            if (TextUtils.isEmpty(dexFilePath)) {
                Logger.i("load dex empty! dexfile:"+dexFilePath);
                return;
            }

            boolean status = SPUtils.getInstance().getStatus(SPUtils.HOTFIX_DEX_EXCEPTION);
            Logger.i("last load patch dex is exception? "+status);
            if (status) {
                Logger.i("last load patch dex exception!Terminate the load also report server!");
                return;
            }

            File dexFile = new File(dexFilePath);
            if (!PatchCheckInternals.isLegalFile(dexFile)) {
                sendServe(context, "dexFile check failed!");
                return;
            }

            File dexFiles = dexFile.getParentFile();
            Logger.i("dexFilePath:" + dexFile.getAbsolutePath() + "\n dexFiles:" + dexFiles.getAbsolutePath());

            getDexList(dexFiles, dexFile.getName());

            if (LOAD_DEX_LIST.size() <= 0) {
                sendServe(context, "load dex is not exit! dex size:" + LOAD_DEX_LIST.size());
                return;
            }

            if (!isVmArt) {
                sendServe(context, "Build.VERSION.SDK_INT < 21 or VM environment is abnormal!");
                return;
            }
            PatchFixManager.startLoadDex(context, LOAD_DEX_LIST, dexFile);
        }  catch (Throwable e) {
            String message = e.getMessage();
            String msg = e.getStackTrace()[0].toString();
            String k = msg+"@msg="+ message;
            String v = k.replaceAll(":", "#").replaceAll(",","@");
            sendServe(context, v);
            e.printStackTrace();
        }
    }

    private static void sendServe(Context context, String msg) {
        Logger.e("dex load exception sendServe: \n" + msg);
        SPUtils.getInstance().setStatus(SPUtils.HOTFIX_DEX_EXCEPTION, true);

        File filesDir = activity.getApplicationContext().getFilesDir();
        File externalFilesDir = activity.getApplicationContext().getExternalFilesDir("");
        if (externalFilesDir == null) {
            externalFilesDir = filesDir;
        }
        String sandboxPath = filesDir.getAbsolutePath();
        String resPath = externalFilesDir.getAbsolutePath();

        Logger.i("JNI init...");
        ThreadPoolManager.CACHED_EXECUTOR.execute(new Runnable() {
            @Override
            public void run() {
                Logger.i("hotfix init setConfig ---"+Thread.currentThread().getName());
                AccessConfigMgr.cfgInstance().SetCfg(sandboxPath, resPath, false);
            }
        });

        Map<DataFlag, String> data = new HashMap<>();
        data.put(DataFlag.EXTEND_ACTION, "hotfix_exception");
        data.put(DataFlag.EXTRA,"exception:"+msg);
        Logger.d("send hotfix_exception:" + msg);
        AccessDataMgr.dataInstance().SendData(DataType.CUSTOMER_ACTION, data);
    }

    private static void getDexList(File dexFiles, String dexFileName) {
        File[] files = dexFiles.listFiles();
        if (files != null) {
            for (File file : files) {
                if (file.getName().equals(dexFileName) && file.length() > 0) {
                    Logger.i("add load dex file to List:" + file.getName());
                    LOAD_DEX_LIST.add(file);
                }
            }
        }
    }

    /**
     * remove dex file
     *
     * @param dexFiles    dex file private folder
     * @param dexFileName delete dex file Name
     */
    public static void removeDex(File dexFiles, String dexFileName) {
        if (LOAD_DEX_LIST.size() <= 0) {
            getDexList(dexFiles, dexFileName);
        }
        for (int i = 0; i < LOAD_DEX_LIST.size(); i++) {
            File dexFile = LOAD_DEX_LIST.get(i);
            if (dexFileName.startsWith(dexFile.getName())) {
                dexFile.delete();
            }
        }
    }
}
