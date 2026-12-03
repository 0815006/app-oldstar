package com.oldstar.bean;

import com.oldstar.constants.ErrorEnum;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.NoHandlerFoundException;

/**
 * 全局异常处理（对齐目标工程 allstar_backend GlobalExceptionHandler 行为）
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * 参数绑定错误
     */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResultBean handleMissingParam(MissingServletRequestParameterException e) {
        return ResultBean.error(ErrorEnum.参数异常, "参数绑定失败，请求参数异常");
    }

    /**
     * GET,POST 等方法
     */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResultBean handleMethodNotSupport(HttpRequestMethodNotSupportedException e) {
        return ResultBean.error(ErrorEnum.请求方式错误, "请求方式不对，换个姿势再来！@_@ ,试试 /GET/POST/PUT...");
    }

    /**
     * 404
     */
    @ExceptionHandler(NoHandlerFoundException.class)
    public ResultBean handleNoFound(Exception e) {
        logger.error(e.getMessage(), e);
        return ResultBean.error(ErrorEnum.请求路径异常, "路径不存在，请检查路径是否正确");
    }

    /**
     * 数据库完整性冲突（字段重复、外键关联等）
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResultBean handleDataIntegrity(DataIntegrityViolationException e) {
        logger.error(e.getMessage(), e);
        return ResultBean.error(ErrorEnum.系统异常, "操作数据库出现异常：字段重复、有外键关联等");
    }

    /**
     * Wiki 业务异常：消息原样返回给前端
     */
    @ExceptionHandler(WikiBizException.class)
    public ResultBean handleWikiBiz(WikiBizException e) {
        logger.warn("Wiki 业务异常: {}", e.getMessage());
        return ResultBean.error(ErrorEnum.记录不存在, e.getMessage());
    }

    /**
     * 兜底异常
     */
    @ExceptionHandler(Exception.class)
    public ResultBean handleException(Exception e) {
        logger.error(e.getMessage(), e);
        return ResultBean.error(ErrorEnum.系统异常, "服务器错误");
    }
}
