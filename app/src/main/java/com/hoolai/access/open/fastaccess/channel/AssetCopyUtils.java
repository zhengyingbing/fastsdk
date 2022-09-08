package com.hoolai.access.open.fastaccess.channel;

import android.content.Context;
import android.text.TextUtils;

import com.hoolai.access.open.fastaccess.utils.Logger;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.InputStream;
import java.io.InputStreamReader;

public class AssetCopyUtils {

    private static String TAG = "AssetCopyer";

    /**
     * copy all the files and folders to the destination
     *
     * @param context     application context
     * @param destination the destination path
     */
    public static void copyAllAssets(Context context, String destination) {
        copyAssetsToDst(context, "", destination);
    }

    public static void copyAllAssets(Context context, String dir, String destination) {
        copyAssetsToDst(context, dir, destination);
    }

    /**
     * @param context :application context
     * @param srcPath :the path of source file
     * @param dstPath :the path of destination
     */
    private static void copyAssetsToDst(Context context, String srcPath, String dstPath) {
        try {
            String fileNames[] = context.getAssets().list(srcPath);
            if (fileNames.length > 0) {
                File file = new File(dstPath);
                file.mkdirs();
                for (String fileName : fileNames) {
                    if (!TextUtils.isEmpty(srcPath)) {
                        copyAssetsToDst(context, srcPath + "/" + fileName, dstPath + "/" + fileName);
                    } else {
                        copyAssetsToDst(context, fileName, dstPath + "/" + fileName);
                    }
                }
            } else {
                InputStream is = context.getAssets().open(srcPath);
                FileOutputStream fos = new FileOutputStream(new File(dstPath));
                byte[] buffer = new byte[1024];
                int byteCount;
                while ((byteCount = is.read(buffer)) != -1) {
                    fos.write(buffer, 0, byteCount);
                }
                fos.flush();//刷新缓冲区
                is.close();
                fos.close();
            }
        } catch (Exception e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }
    public static String getProxyInfo(String url) {
        try {
            File file = new File(url);
            String[] strs = file.list();
            if (strs!= null && strs.length > 0){
                for (int i=0; i< strs.length; i++){
                    if (TextUtils.equals(strs[i], "proxy_config.txt")){
                        File file2 = new File(url + "/proxy_config.txt");
                        BufferedReader bufferedReader = new BufferedReader(new FileReader(file2));
                        String temp = "";
                        StringBuilder sb = new StringBuilder();
                        while ((temp = bufferedReader.readLine()) != null) {
                            sb.append(temp);
                        }
                        bufferedReader.close();
                        return sb.toString();
                    }
                }
            }

            return "";
        } catch (Exception e) {
            Logger.i("未获取到代理配置文件");
            e.printStackTrace();
            return "";
        }
    }
}
