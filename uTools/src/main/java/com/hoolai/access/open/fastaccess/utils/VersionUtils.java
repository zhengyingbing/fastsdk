package com.hoolai.access.open.fastaccess.utils;

import android.content.Context;
import android.content.res.AssetManager;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;

public class VersionUtils {

    public static String getSdkVersion(Context context) {
        AssetManager assets = context.getAssets();
        InputStream inputStream = null;
        BufferedReader br = null;
        InputStream inputStream2 = null;
        BufferedReader br2 = null;
        try {
            StringBuilder builder = new StringBuilder();

            inputStream = assets.open("fastsdk_version.cfg");
            br = new BufferedReader(new InputStreamReader(inputStream));
            builder.append(br.readLine()).append("_");
//            String line;
//            while ((line = br.readLine()) != null){
//                builder.append(line).append(",");
//            }
            inputStream2 = assets.open("sdk_version.cfg");
            br2 = new BufferedReader(new InputStreamReader(inputStream2));
            builder.append(br2.readLine());
//            String line2;
//            while ((line2 = br2.readLine()) != null){
//                builder.append(line2);
//            }

            String sdkVersion = builder.toString().trim().replace(":", "=").replace(" ", "");
            Logger.i("sdk version: " + sdkVersion);
            return sdkVersion;
        } catch (IOException e) {
            return "unknown";
        } finally {
            try {
                if (inputStream != null) {
                    inputStream.close();
                }
                if (inputStream2 != null) {
                    inputStream2.close();
                }
                if (br != null) {
                    br.close();
                }
                if (br2 != null) {
                    br2.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}
