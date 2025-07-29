package com.hoolai.access.open.fastaccess.utils;

import android.content.Context;
import android.content.res.AssetManager;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class FileUtils {

    /**
     * copy file
     *
     * @param context
     * @param fileName
     * @param resPath
     * @return
     */
    public static boolean copyAssetAndWrite(Context context, String fileName, String resPath) {
        try {
            AssetManager assetManager = context.getAssets();
            InputStream is = assetManager.open(fileName);

            File file = new File(resPath);
            if (!file.exists()){
                file.mkdirs();
            }
            File outFile = new File(file, fileName);
            if (outFile.exists()) {
                outFile.delete();
            }

            FileOutputStream fos = new FileOutputStream(outFile);
            byte[] buffer = new byte[1024];
            int byteCount;
            while ((byteCount = is.read(buffer)) != -1) {
                fos.write(buffer, 0, byteCount);
            }
            fos.flush();
            is.close();
            fos.close();
            return true;
        } catch (Exception e) {
            //e.printStackTrace();
            Logger.i(fileName+" is not exit! write fail! msg:"+e.getMessage());
        }
        return false;
    }

    public static String getFileMD5(File file) {
        String md5 = "";
        try {
            MessageDigest digest = MessageDigest.getInstance("MD5");
            FileInputStream fis = new FileInputStream(file);
            byte[] buffer = new byte[1024];
            int read;
            while ((read = fis.read(buffer)) != -1) {
                digest.update(buffer, 0, read);
            }
            fis.close();
            byte[] md5Bytes = digest.digest();
            StringBuilder hexString = new StringBuilder();
            for (byte b : md5Bytes) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0'); // 确保每个字节以两位十六进制表示
                hexString.append(hex);
            }
            md5 = hexString.toString();
            return md5; // 返回 MD5 字符串
        } catch (NoSuchAlgorithmException | IOException e) {
            e.printStackTrace();
            return md5;
        }
    }


}
