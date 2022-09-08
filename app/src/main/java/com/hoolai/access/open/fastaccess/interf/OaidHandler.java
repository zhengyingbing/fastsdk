package com.hoolai.access.open.fastaccess.interf;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;

public class OaidHandler implements InvocationHandler {

    private final AccessListener mAccessListener;

    public OaidHandler(AccessListener accessListener){
        mAccessListener = accessListener;
    }
    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        if (args[0] instanceof String){
            mAccessListener.onAccessSuccess(args[0].toString());
        }
        return null;
    }

    public interface AccessListener{
        void onAccessSuccess(String str);
    }
}
