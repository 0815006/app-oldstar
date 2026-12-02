package com.oldstar.controller;

import com.oldstar.bean.ResultBean;
import com.oldstar.constants.ErrorEnum;
import com.oldstar.util.EmpNoUtil;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 健康检查接口（前后台唯一接口）
 *
 * 身份约定：前端在 Header 的 token 字段携带当前操作人 7 位工号，
 * 后端经 EmpNoUtil.resolveEmpNo 校验（trim + 7 位数字白名单），非法拒绝请求。
 */
@RestController
@RequestMapping("/api")
public class HealthController {

    @GetMapping("/health")
    public ResultBean health(@RequestHeader(value = "token", required = false) String token) {
        String empNo = EmpNoUtil.resolveEmpNo(token);
        if (empNo == null) {
            return ResultBean.error(ErrorEnum.未登陆异常, "token header 必须为合法的7位工号");
        }
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("status", "UP");
        data.put("service", "oldstar-server");
        data.put("operator", empNo);
        data.put("timestamp", System.currentTimeMillis());
        return ResultBean.success(data);
    }
}
