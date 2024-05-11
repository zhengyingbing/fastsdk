package com.hoolai.access.open.fastaccess.utils;

import android.content.Context;
import android.content.res.AssetManager;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;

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


}
