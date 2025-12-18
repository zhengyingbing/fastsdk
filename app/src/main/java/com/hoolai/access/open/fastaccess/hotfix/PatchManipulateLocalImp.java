package com.hoolai.access.open.fastaccess.hotfix;

import android.content.Context;
import android.os.Build;
import android.text.TextUtils;

import com.access.platform.library.model.PatchInfo;
import com.hoolai.access.open.fastaccess.utils.FileUtils;
import com.hoolai.access.open.fastaccess.utils.Logger;
import com.hoolai.access.open.fastaccess.utils.SPUtils;
import com.hoolai.robust.Patch;
import com.hoolai.robust.PatchManipulate;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

public class PatchManipulateLocalImp extends PatchManipulate {
    private List<PatchInfo> mPatchInfos;

    public PatchManipulateLocalImp(List<PatchInfo> patchInfo) {
        this.mPatchInfos = patchInfo;
    }

    /***
     * connect to the network ,get the latest patches
     * l联网获取最新的补丁
     * @param context
     *
     * @return
     */
    @Override
    public List<Patch> fetchPatchList(Context context) {
        List patches = new ArrayList<Patch>();
        for (PatchInfo mPatchInfo : mPatchInfos) {
            if (mPatchInfo != null) {
                Patch patch = new Patch();
                patch.setLocalPath(mPatchInfo.getLocalPath());
                patch.setName(mPatchInfo.getFlag());
                patch.setMd5(mPatchInfo.getOriginPatchFingerprint());
                patch.setStrategyId(mPatchInfo.getStrategyId());
                patches.add(patch);
            }
        }


        /*String patchPath = context.getExternalFilesDir("").getAbsolutePath() + File.separator + "robust" + File.separator + "patch";
        File dstDir = new File(patchPath);
        if (!dstDir.getParentFile().exists()) {
            dstDir.getParentFile().mkdirs();
        }
        Patch patch = new Patch();

//        patch.setMd5(fileMd5);
        patch.setLocalPath(patchPath);
        //请注意这里的设置
//        patch.setPatchesInfoImplClassFullName("com.hoolai.hotfix.patch.PatchesInfoImpl");

        Patch patch1 = new Patch();
        String patchPath1 = context.getExternalFilesDir("").getAbsolutePath() + File.separator + "robust" + File.separator + "patch1";
        File dstDir1 = new File(patchPath);
        if (!dstDir1.getParentFile().exists()) {
            dstDir1.getParentFile().mkdirs();
        }
//        patch.setMd5(fileMd5);
        patch1.setLocalPath(patchPath1);


        List patches = new ArrayList<Patch>();
        patches.add(patch);
        patches.add(patch1);*/
        return patches;
    }

    /**
     * @param context
     * @param patch
     * @return you can verify your patches here
     */
    @Override
    public boolean verifyPatch(Context context, Patch patch) {
        //do your verification, put the real patch to patch
        //获取patch映射类
        String classPath = findClassInJar(new File(patch.getLocalPath()), "PatchesInfoImpl");
        if (!TextUtils.isEmpty(classPath)) {
            patch.setPatchesInfoImplClassFullName(classPath);
            return true;
        }
        return false;
    }

    public String findClassInJar(File jarFile, String targetClass) {
        try (JarFile jar = new JarFile(jarFile)) {
            Enumeration<JarEntry> entries = jar.entries();
            while (entries.hasMoreElements()) {
                JarEntry entry = entries.nextElement();
                if (entry.getName().endsWith(".class") &&
                        entry.getName().contains(targetClass + ".class")) {
                    return entry.getName().replaceAll("[/\\\\]", ".").replace(".class", "");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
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
    public boolean ensurePatchExist(Patch patch) {

        if (patch != null) {
            if (!TextUtils.isEmpty(patch.getName()) && !TextUtils.isEmpty(patch.getMd5())) {
                //验证是否加载发生过异常
                if (SPUtils.getInstance().getStatus(patch.getName() + "_" + patch.getMd5())) {
                    return false;
                }
            }

            if (!TextUtils.isEmpty(patch.getLocalPath())) {
                File file = new File(patch.getLocalPath());
                if (file != null && file.exists()) {
                    if (Build.VERSION.SDK_INT >= 34) {
                        Logger.i("dexFile.setReadOnly");
                        file.setReadOnly();
                    }
                    return true;
                }
            }
        }
        return false;
    }
}
