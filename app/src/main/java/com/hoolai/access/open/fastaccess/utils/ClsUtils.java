package com.hoolai.access.open.fastaccess.utils;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.text.TextUtils;
import android.util.Log;

import com.access.platform.library.AccessFetchMgr;
import com.tencentcloudapi.cls.android.CLSAdapter;
import com.tencentcloudapi.cls.android.CLSConfig;
import com.tencentcloudapi.cls.plugin.network_diagnosis.CLSNetDiagnosis;
import com.tencentcloudapi.cls.plugin.network_diagnosis.CLSNetDiagnosisPlugin;

public class ClsUtils {

    private static final String TAG = "fastsdk_cls";
    private static boolean isInit;

    public static void init(Context context){
        String accessKeyId = AccessFetchMgr.fetchInstance().LocalConfigVal("accessKeyId");
        String accessKeySecret = AccessFetchMgr.fetchInstance().LocalConfigVal("accessKeySecret");
        String pluginAppId = AccessFetchMgr.fetchInstance().LocalConfigVal("appUniqueId");
        String endpoint = AccessFetchMgr.fetchInstance().LocalConfigVal("endpoint");
        String topicId = AccessFetchMgr.fetchInstance().LocalConfigVal("topicId");
        if (TextUtils.isEmpty(accessKeyId) || TextUtils.isEmpty(accessKeySecret) ||
                TextUtils.isEmpty(pluginAppId) || TextUtils.isEmpty(endpoint) || TextUtils.isEmpty(topicId)){
            Log.i(TAG, "cls参数配置不正确");
            return;
        }

        CLSAdapter adapter = CLSAdapter.getInstance();
        // 添加网络探测插件。
        adapter.addPlugin(new CLSNetDiagnosisPlugin());
        CLSConfig config = new CLSConfig(context);
        config.endpoint = endpoint;
        config.accessKeyId = accessKeyId;
        config.accessKeySecret = accessKeySecret;
        config.pluginAppId = pluginAppId;
        config.topicId = topicId;
        config.appName = context.getPackageManager().getApplicationLabel(context.getApplicationInfo()).toString();
        try {
            PackageInfo pi = context.getPackageManager().getPackageInfo(
                    context.getPackageName(), PackageManager.GET_CONFIGURATIONS);
            config.appVersion = pi.versionCode + "";
        } catch (Exception ignore) {

        }
        // 发布时，建议关闭，即配置为config.debuggable = false。
        config.debuggable = false;
        adapter.init(config);
        isInit = true;
        Log.i(TAG, "cls init success ");
    }

    public static void ping(String domain){
        if (!isInit){
            Log.i(TAG, "请先初始化cls");
            return;
        }
        if (TextUtils.isEmpty(domain)){
            return;
        }
        if (domain.contains("@")){
            String[] str = domain.split("/")[0].split("@");
            if (str.length == 2){
                CLSNetDiagnosis.getInstance().ping(str[1],  new CLSNetDiagnosis.Output(){
                    @Override
                    public void write(String line) {
                        Log.i(TAG, "write : " + line);
                    }
                }, new CLSNetDiagnosis.Callback() {
                    @Override
                    public void onComplete(String result) {
                        // result为探测结果，JSON格式。
                        Log.i(TAG, "ping : " + result);
                    }
                });
            }else if(str.length == 3){
                try {
                    int port = Integer.parseInt(str[2]);
                    CLSNetDiagnosis.getInstance().tcpPing(str[1], port, new CLSNetDiagnosis.Output(){
                        @Override
                        public void write(String line) {
                            Log.i(TAG, "write : " + line);
                        }
                    }, new CLSNetDiagnosis.Callback() {
                        @Override
                        public void onComplete(String result) {
                            Log.i(TAG, "tcpPing : " + result);
                        }
                    });
                }catch (Exception e){
                    e.printStackTrace();
                }
            }
        }
    }
}
