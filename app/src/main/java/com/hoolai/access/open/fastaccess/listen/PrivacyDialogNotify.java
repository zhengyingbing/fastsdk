package com.hoolai.access.open.fastaccess.listen;

/**
 * @author gaor
 * @date 2025/6/26 16:16
 * @description custom notify
 */
public interface PrivacyDialogNotify extends NotifyListener {
    void close(String jsonStr);
}
