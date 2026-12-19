package com.ssmbank.common;

/**
 * 业务异常：Service 层校验失败时抛出，由全局异常处理器统一转换为友好提示
 */
public class BusinessException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final int code;

    public BusinessException(String message) {
        super(message);
        this.code = Result.CODE_FAIL;
    }

    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }

    public int getCode() {
        return code;
    }
}
