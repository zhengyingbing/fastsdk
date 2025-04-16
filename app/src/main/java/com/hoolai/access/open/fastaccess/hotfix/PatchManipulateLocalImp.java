package com.hoolai.access.open.fastaccess.hotfix;

import android.content.Context;
import android.text.TextUtils;
import android.util.Log;

import com.hoolai.access.open.fastaccess.utils.Logger;
import com.hoolai.access.open.fastaccess.utils.SPUtils;
import com.hoolai.access.open.fastaccess.utils.VersionUtils;
import com.meituan.robust.Patch;
import com.meituan.robust.PatchManipulate;
import com.meituan.robust.RobustApkHashUtils;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;

public class PatchManipulateLocalImp extends PatchManipulate {

    private String mQueryName;
    private boolean isLocalOnly;

    public PatchManipulateLocalImp() {
    }

    public PatchManipulateLocalImp(boolean isLocalOnly, String queryName) {
        this.mQueryName = queryName;
        this.isLocalOnly = isLocalOnly;
    }

    /***
     * connect to the network ,get the latest patches
     * l联网获取最新的补丁
     * @param context
     *
     * @return
     */
    @Override
    protected List<Patch> fetchPatchList(Context context) {
        //将app自己的robustApkHash上报给服务端，服务端根据robustApkHash来区分每一次apk build来给app下发补丁
        //apkhash is the unique identifier for  apk,so you cannnot patch wrong apk.
        String robustApkHash = RobustApkHashUtils.readRobustApkHash(context);
        Log.w("robust", "robustApkHash :" + robustApkHash);
        //connect to network to get patch list on servers
        //在这里去联网获取补丁列表
//        Patch patch = new Patch();
        Patch patch = new Patch();
//        patch.setName("123");
        //we recommend LocalPath store the origin patch.jar which may be encrypted,while TempPath is the true runnable jar
        //LocalPath是存储原始的补丁文件，这个文件应该是加密过的，TempPath是加密之后的，TempPath下的补丁加载完毕就删除，保证安全性
        //这里面需要设置一些补丁的信息，主要是联网的获取的补丁信息。重要的如MD5，进行原始补丁文件的简单校验，以及补丁存储的位置，这边推荐把补丁的储存位置放置到应用的私有目录下，保证安全性
//        patch.setLocalPath(Environment.getExternalStorageDirectory().getPath()+ File.separator+"robust"+File.separator + "patch");
//        patch.setLocalPath("robust/patch");
        //setPatchesInfoImplClassFullName 设置项各个App可以独立定制，需要确保的是setPatchesInfoImplClassFullName设置的包名是和xml配置项patchPackname保持一致，而且类名必须是：PatchesInfoImpl

        String sdkVersion = VersionUtils.getSdkVersion(context).trim();
        String patchPath = SPUtils.getInstance().getStringValue(sdkVersion);

        if (TextUtils.isEmpty(patchPath)) {
            patchPath = context.getExternalFilesDir("").getAbsolutePath() + File.separator + "robust" + File.separator + "patch";
            File dstDir = new File(patchPath);
            if (!dstDir.getParentFile().exists()) {
                dstDir.getParentFile().mkdirs();
            }
        }
//        patch.setTempPath(dst);
        patch.setLocalPath(patchPath);
        //请注意这里的设置
        patch.setPatchesInfoImplClassFullName("com.hoolai.hotfix.patch.PatchesInfoImpl");
        List patches = new ArrayList<Patch>();
        patches.add(patch);
        return patches;
    }

    /**
     * @param context
     * @param patch
     * @return you can verify your patches here
     */
    @Override
    protected boolean verifyPatch(Context context, Patch patch) {
        //do your verification, put the real patch to patch
        //TODO 可以进行补丁签名或Md5校验
        //放到app的私有目录
//        patch.setTempPath(context.getCacheDir() + File.separator + "robust" + File.separator + "patch");
//        patch.setTempPath(context.getExternalFilesDir("").getAbsolutePath() + File.separator + "robust" + File.separator + "patch");
//        patch.setTempPath(context.getExternalFilesDir("").getAbsolutePath() + File.separator + "robust" + File.separator + "patch");
//        String dst = context.getExternalFilesDir("").getAbsolutePath() + File.separator +  "robust" + File.separator+"patch";
//        File dstDir = new File(dst);
//        if (!dstDir.getParentFile().exists()) {
//            dstDir.getParentFile().mkdirs();
//        }
////        patch.setTempPath(dst);
//        patch.setLocalPath(dst);

        //in the sample we just copy the file
//        try {
////            copy(patch.getLocalPath(), patch.getTempPath());
//            copyFileFromAssets(context, patch.getLocalPath(), patch.getTempPath());
//        } catch (Exception e) {
//            e.printStackTrace();
//            throw new RuntimeException("copy source patch to local patch error, no patch execute in path " + patch.getTempPath());
//        }

        // 删除本地补丁
//        patch.delete(patch.getLocalPath());

        return true;
    }

    public void copyFileFromAssets(Context context, String srcPath, String dstPath) {

        File dst = new File(dstPath);
        if (!dst.getParentFile().exists()) {
            dst.getParentFile().mkdirs();
        }

        InputStream in = null;
        FileOutputStream out = null;
        if (dst.exists()) {
            dst.delete();
        }
        try {
            in = context.getAssets().open(srcPath); // 从assets目录下复制
            out = new FileOutputStream(dst);
            int length = -1;
            byte[] buf = new byte[1024];
            while ((length = in.read(buf)) != -1) {
                out.write(buf, 0, length);
            }
            out.flush();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (in != null) {
                try {
                    in.close();
                } catch (IOException e1) {
                    e1.printStackTrace();
                }
            }
            if (out != null) {
                try {
                    out.close();
                } catch (IOException e1) {
                    e1.printStackTrace();
                }
            }
        }
    }

    public void copy(String srcPath, String dstPath) throws IOException {
        File src = new File(srcPath);
        if (!src.exists()) {
            throw new RuntimeException("source patch does not exist ");
        }
        File dst = new File(dstPath);
        if (!dst.getParentFile().exists()) {
            dst.getParentFile().mkdirs();
        }
        InputStream in = new FileInputStream(src);
        try {
            OutputStream out = new FileOutputStream(dst);
            try {
                // Transfer bytes from in to out
                byte[] buf = new byte[1024];
                int len;
                while ((len = in.read(buf)) > 0) {
                    out.write(buf, 0, len);
                }
            } finally {
                out.close();
            }
        } finally {
            in.close();
        }
    }

    /**
     * @param patch
     * @return you may download your patches here, you can check whether patch is in the phone
     */
    @Override
    protected boolean ensurePatchExist(Patch patch) {
        File file = new File(patch.getLocalPath());
        return (file != null && file.exists()) ? true : false;
    }
}
