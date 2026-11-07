package com.right3.common;

/**
 * 业务异常：用于可以预期的错误，例如「手机号已注册」「用户不存在」。
 * <p>抛出后由全局异常处理器转成统一响应体，不会向前端暴露堆栈。
 */
public class BusinessException extends RuntimeException {

    private final int code;

    /** 默认按 400 处理，自定义提示文案 */
    public BusinessException(String message) {
        this(ResultCode.BAD_REQUEST, message);
    }

    public BusinessException(ResultCode resultCode) {
        this(resultCode, resultCode.getMessage());
    }

    public BusinessException(ResultCode resultCode, String message) {
        super(message);
        this.code = resultCode.getCode();
    }

    public int getCode() {
        return code;
    }
}
