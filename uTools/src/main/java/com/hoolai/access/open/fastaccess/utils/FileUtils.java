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
            File file = new File(resPath);
            file.delete();
            file.mkdirs();
            File outFile = new File(file, fileName);
            if (outFile.exists()) {
                outFile.delete();
            }
            boolean exits = false;
            AssetManager assetManager = context.getAssets();
            String[] list = assetManager.list("");
            for (String asFile : list) {
                if (fileName.equals(asFile)){
                    exits = true;
                    break;
                }
            }
            if (!exits){
                return false;
            }
            Logger.i("copy文件"+fileName);
            InputStream is = assetManager.open(fileName);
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
        } catch (IOException e) {
            e.printStackTrace();
        }

        return false;
    }


}
