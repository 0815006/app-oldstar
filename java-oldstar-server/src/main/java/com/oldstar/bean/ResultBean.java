package com.oldstar.bean;

import com.oldstar.constants.ErrorEnum;

/**
 * 统一响应封装（逐字对齐目标工程 allstar_backend com.bocfintech.allstar.bean.ResultBean）
 * 成功： "code": 0, "msg": "操作成功！", "data": ... }
 */
public class ResultBean {
    private static final int SUCCESS_CODE = 0;
    private static final int ERROR_CODE = 1;
    private static final String SUCCESS_R = "操作成功！";
    private static final String ERROR_R = "操作失败！";

    private int code;
    private String msg;
    private Object data;

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public Object getData() {
        return data;
    }

    public void setData(Object data) {
        this.data = data;
    }

    public ResultBean() {}

    public static ResultBean success() {
        ResultBean r = new ResultBean();
        r.setCode(SUCCESS_CODE);
        r.setMsg(SUCCESS_R);
        return r;
    }

    public static ResultBean success(Object data) {
        ResultBean r = new ResultBean();
        r.setCode(SUCCESS_CODE);
        r.setMsg(SUCCESS_R);
        r.setData(data);
        return r;
    }

    public static ResultBean error(ErrorEnum error, String tip) {
        if (tip != null && !tip.trim().equals("")) {
            return error(error.getCode(), tip);
        } else {
            return error(error.getCode(), error.getErrMsg());
        }
    }

    public static ResultBean error(ErrorEnum error) {
        return error(error, null);
    }

    public static ResultBean error(int code, String msg) {
        ResultBean r = new ResultBean();
        r.setCode(code);
        r.setMsg(msg);
        return r;
    }
}
