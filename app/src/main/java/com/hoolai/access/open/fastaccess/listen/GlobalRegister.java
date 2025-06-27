package com.hoolai.access.open.fastaccess.listen;

import java.util.HashMap;

/**
 * @author gaor
 * @date 2025/6/26 16:18
 * @description register
 */
public class GlobalRegister {

    private final HashMap<RegisterType, NotifyListener> registerMap = new HashMap<>();

    public volatile boolean status = false;

    private static GlobalRegister instance;

    private GlobalRegister() {
    }

    public static GlobalRegister getInstance() {
        if (instance == null) {
            synchronized (GlobalRegister.class) {
                if (instance == null) {
                    instance = new GlobalRegister();
                }
            }
        }
        return instance;
    }

    public NotifyListener getRegister(RegisterType registerType) {
        return registerMap.get(registerType);
    }

    public void register(PrivacyDialogNotify privacyDialogNotify) {
        registerMap.put(RegisterType.PrivacyDialogNotify, privacyDialogNotify);
    }

    public void unRegister(RegisterType registerType) {
        registerMap.remove(registerType);
    }

    public enum RegisterType {
        PrivacyDialogNotify,
    }
}
