package com.hoolai.access.open.fastaccess.utils;

import android.content.Context;
import android.content.res.AssetManager;
import android.text.TextUtils;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;

public class VersionUtils {

    public static String getSdkVersion(Context context) {
        AssetManager assets = context.getAssets();
        InputStream is = null;
        BufferedReader br = null;
        StringBuffer sb = new StringBuffer();
        try {
            is = assets.open("fastsdk_version.cfg");
            br = new BufferedReader(new InputStreamReader(is));
            sb.append(br.readLine().trim().replace(" ", "").replace(":", "_"));
            sb.append("_");
            sb.append(br.readLine().trim().replace(" ", "").replace(":", "_"));
            sb.append("-");
            is = assets.open("sdk_version.cfg");
            br = new BufferedReader(new InputStreamReader(is));
            sb.append(br.readLine().trim().replace(" ", "").replace(":", "_"));
            sb.append("_");
            sb.append(br.readLine().trim().replace(" ", "").replace(":", "_"));
            return sb.toString();
        } catch (IOException e) {
            return "unknown";
        } finally {
            try {
                is.close();
                br.close();

            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}
