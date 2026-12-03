package com.oldstar.bean;

/**
 * Wiki 业务异常（轻量 RuntimeException，携带用户可读消息）。
 * 由 GlobalExceptionHandler 兜底捕获，统一转 ResultBean 错误响应。
 */
public class WikiBizException extends RuntimeException {

    public WikiBizException(String message) {
        super(message);
    }
}
