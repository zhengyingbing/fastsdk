package com.hoolai.access.hotfix;

import android.content.Context;

import com.hoolai.access.open.fastaccess.utils.Logger;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/**
 * @author gaor
 * @description TODO 补丁加载1
 * @date 2023/2/7 21:47
 */
public class PatchFixManager {
    public static void startLoadDex(Context context, ArrayList<File> dexFileList,
                                    File dexFile) throws RuntimeException,
            ClassNotFoundException, NoSuchFieldException, IllegalAccessException,
            NoSuchMethodException, InvocationTargetException {
        Logger.i("start load dex merge");

        ClassLoader classLoader = context.getClassLoader();
        Class<?> baseDexClassLoader = Class.forName("dalvik.system.BaseDexClassLoader");
        Field pathListField = baseDexClassLoader.getDeclaredField("pathList");
        pathListField.setAccessible(true);

        Object pathList = pathListField.get(classLoader);
        Field dexElementsField = getField(pathList, "dexElements");
        Object[] appDexElements = (Object[]) dexElementsField.get(pathList);

        ArrayList<IOException> suppressedExceptions = new ArrayList<IOException>();
        Method makeDexElements = getMethod(pathList, "makeDexElements", List.class, File.class
                , List.class, ClassLoader.class);
        Object[] newDexElements = (Object[]) makeDexElements.invoke(pathList, dexFileList, dexFile, suppressedExceptions, context.getClassLoader());

        Object[] allDexElements = new Object[0];
        if (appDexElements != null) {
            allDexElements = (Object[]) Array.newInstance(appDexElements.getClass().getComponentType(), appDexElements.length + newDexElements.length);
        }

        if (newDexElements != null) {
            System.arraycopy(newDexElements, 0, allDexElements, 0, newDexElements.length);
        }
        if (newDexElements != null && appDexElements != null) {
            System.arraycopy(appDexElements, 0, allDexElements, newDexElements.length, appDexElements.length);
        }

        dexElementsField.set(pathList, allDexElements);
        Logger.i("load dex end ok!");
    }

    public static Method getMethod(Object object, String name, Class... value) throws NoSuchMethodException {
        Class<?> aClass = object.getClass();
        while (aClass != null) {
            try {
                Method declaredField  = aClass.getDeclaredMethod(name, value);
                if (!declaredField.isAccessible()) {
                    declaredField.setAccessible(true);
                }
                return declaredField;
            } catch (NoSuchMethodException e) {
                e.printStackTrace();
                aClass = aClass.getSuperclass();
            }
        }
        throw new NoSuchMethodException("aClass NoSuchMethodException "+name);
    }

    public static Field getField(Object object, String name) throws NoSuchFieldException {
        Class<?> aClass = object.getClass();
        while (aClass != null) {
            try {
                Logger.i("ClassName:"+aClass.getName()+", FieldName:"+name);
                Field declaredField = aClass.getDeclaredField(name);
                if (!declaredField.isAccessible()) {
                    declaredField.setAccessible(true);
                }
                return declaredField;
            } catch (NoSuchFieldException e) {
                e.printStackTrace();
                aClass = aClass.getSuperclass();
            }
        }
        throw new NoSuchFieldException("The corresponding property could not be found,FieldName:"+name);
    }

}
