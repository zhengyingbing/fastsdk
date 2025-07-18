//package com.hoolai.access.open.fastaccess.utils;
//
//import android.content.Context;
//import android.content.pm.PackageInfo;
//import android.content.pm.PackageManager;
//import android.text.TextUtils;
//
//import com.access.platform.library.AccessFetchMgr;
//import com.tencentcloudapi.cls.android.CLSAdapter;
//import com.tencentcloudapi.cls.android.CLSConfig;
//import com.tencentcloudapi.cls.plugin.network_diagnosis.CLSNetDiagnosis;
//import com.tencentcloudapi.cls.plugin.network_diagnosis.CLSNetDiagnosisPlugin;
//
//public class ClsUtils {
//
//    private static final String TAG = "cls";
//    private static boolean isInit;
//
//    public static void init(Context context) {
//        try {
//            String accessKeyId = AccessFetchMgr.fetchInstance().LocalConfigVal("accessKeyId");
//            String accessKeySecret = AccessFetchMgr.fetchInstance().LocalConfigVal("accessKeySecret");
//            String pluginAppId = AccessFetchMgr.fetchInstance().LocalConfigVal("appUniqueId");
//            String endpoint = AccessFetchMgr.fetchInstance().LocalConfigVal("endpoint");
//            String topicId = AccessFetchMgr.fetchInstance().LocalConfigVal("topicId");
//            if (TextUtils.isEmpty(accessKeyId) || TextUtils.isEmpty(accessKeySecret) ||
//                    TextUtils.isEmpty(pluginAppId) || TextUtils.isEmpty(endpoint) || TextUtils.isEmpty(topicId)) {
//                Logger.data(TAG, "cls参数配置不正确");
//                return;
//            }
//
//            CLSAdapter adapter = CLSAdapter.getInstance();
//            // 添加网络探测插件。
//            adapter.addPlugin(new CLSNetDiagnosisPlugin());
//            CLSConfig config = new CLSConfig(context);
//            config.endpoint = endpoint;
//            config.accessKeyId = accessKeyId;
//            config.accessKeySecret = accessKeySecret;
//            config.pluginAppId = pluginAppId;
//            config.topicId = topicId;
//            PackageManager manager = context.getPackageManager();
//            config.appName = manager.getApplicationLabel(context.getApplicationInfo()).toString();
//            PackageInfo pi = manager.getPackageInfo(context.getPackageName(), PackageManager.GET_CONFIGURATIONS);
//            config.appVersion = pi.versionCode + "";
//
//            // 发布时，建议关闭，即配置为config.debuggable = false。
//            config.debuggable = false;
//            adapter.init(config);
//            isInit = true;
//            Logger.data(TAG, "cls init success ");
//        } catch (Exception e) {
//            Logger.data(TAG, "cls exception! message: " + e.getMessage());
//        }
//    }
//
//    public static void ping(String domain) {
//        if (!isInit) {
//            Logger.data(TAG, "请先初始化cls");
//            return;
//        }
//        if (TextUtils.isEmpty(domain)) {
//            return;
//        }
//        if (domain.contains("@")) {
//            try {
//                String[] str = domain.split("/")[0].split("@");
//                if (str.length == 2) {
//                    CLSNetDiagnosis.getInstance().ping(str[1], new CLSNetDiagnosis.Output() {
//                        @Override
//                        public void write(String line) {
////                        Logger.data(TAG, "write : " + line);
//                        }
//                    }, new CLSNetDiagnosis.Callback() {
//                        @Override
//                        public void onComplete(String result) {
//                            // result为探测结果，JSON格式。
//                            Logger.data(TAG, "ping : " + result);
//                        }
//                    });
//                } else if (str.length == 3) {
//                    int port = Integer.parseInt(str[2]);
//                    CLSNetDiagnosis.getInstance().tcpPing(str[1], port, new CLSNetDiagnosis.Output() {
//                        @Override
//                        public void write(String line) {
////                            Logger.data(TAG, "write : " + line);
//                        }
//                    }, new CLSNetDiagnosis.Callback() {
//                        @Override
//                        public void onComplete(String result) {
//                            Logger.data(TAG, "tcpPing : " + result);
//                        }
//                    });
//
//                }
//            } catch (Exception e) {
//                e.printStackTrace();
//            }
//        }
//    }
//}
