package com.hoolai.access.trace;

/**
 * @author gaor
 * @date 2023/5/16
 * @description 自定义异常
 */
public class ExCustomException extends RuntimeException {

    /**
     * 已知异常,抛出后拦截记录直接kill程序
     */
    public static int KNOWN_EXCEPTION = 0x01;
    /**
     * 未知异常,抛出后拦截记录并kill程序
     */
    public static int UNKNOWN_EXCEPTION = 0x02;
    /**
     * 未考虑到的异常,抛出后拦截记录并kill程序
     */
    public static int UNEXPECTED_EXCEPTION = 0x03;

    private final int code;

    public ExCustomException(int code, Throwable e) {
        super(e.getMessage(), e);
        this.code = code;
    }

    public int getCode() {
        return code;
    }
}
