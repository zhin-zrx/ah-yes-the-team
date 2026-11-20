package com.right3.common;

/**
 * 统一响应体：所有接口都返回 {@code { code, message, data }} 三段结构。
 *
 * @param code    业务状态码，取值见 {@link ResultCode}
 * @param message 提示信息，成功时固定为「操作成功」
 * @param data    业务数据，失败时为 null
 */
public record Result<T>(int code, String message, T data) {

    public static final String SUCCESS_MESSAGE = "操作成功";

    /** 成功并携带数据 */
    public static <T> Result<T> ok(T data) {
        return new Result<>(ResultCode.SUCCESS.getCode(), SUCCESS_MESSAGE, data);
    }

    /** 成功，自定义提示文案并携带数据 */
    public static <T> Result<T> ok(String message, T data) {
        return new Result<>(ResultCode.SUCCESS.getCode(), message, data);
    }

    /** 成功但不返回数据 */
    public static Result<Void> ok() {
        return ok(null);
    }

    /** 按状态码返回失败，使用枚举自带的提示文案 */
    public static <T> Result<T> fail(ResultCode resultCode) {
        return fail(resultCode.getCode(), resultCode.getMessage());
    }

    /** 按状态码返回失败，使用自定义提示文案 */
    public static <T> Result<T> fail(ResultCode resultCode, String message) {
        return fail(resultCode.getCode(), message);
    }

    public static <T> Result<T> fail(int code, String message) {
        return new Result<>(code, message, null);
    }
}
