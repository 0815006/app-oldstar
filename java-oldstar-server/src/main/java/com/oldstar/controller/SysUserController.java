package com.oldstar.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.oldstar.bean.ResultBean;
import com.oldstar.constants.ErrorEnum;
import com.oldstar.entity.SysUser;
import com.oldstar.service.SysUserService;
import com.oldstar.util.EmpNoUtil;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * 用户信息接口（sys_user 表）
 *
 * 身份约定：前端在 Header 的 token 字段携带当前操作人 7 位工号，
 * 后端经 EmpNoUtil.resolveEmpNo 校验（trim + 7 位数字白名单），非法拒绝请求。
 */
@RestController
@RequestMapping("/api")
public class SysUserController {

    @Resource
    private SysUserService sysUserService;

    /**
     * 用户列表（用于左下角用户切换）
     * @param token 当前操作人 7 位工号（header token）
     * @param keyword 可选，模糊匹配工号/姓名/部门
     */
    @GetMapping("/sysUser/list")
    public ResultBean list(@RequestHeader(value = "token", required = false) String token,
                           @RequestParam(value = "keyword", required = false) String keyword) {
        String empNo = EmpNoUtil.resolveEmpNo(token);
        if (empNo == null) {
            return ResultBean.error(ErrorEnum.未登陆异常, "token header 必须为合法的7位工号");
        }
        LambdaQueryWrapper<SysUser> wrapper = Wrappers.lambdaQuery();
        if (keyword != null && !keyword.trim().isEmpty()) {
            String kw = keyword.trim();
            wrapper.and(w -> w.like(SysUser::getUserId, kw)
                    .or().like(SysUser::getUsername, kw)
                    .or().like(SysUser::getDepartment, kw));
        }
        wrapper.orderByAsc(SysUser::getUserId);
        return ResultBean.success(sysUserService.list(wrapper));
    }

    /**
     * 按工号查询单个用户
     * @param token 当前操作人 7 位工号（header token）
     * @param userId 目标用户工号
     */
    @GetMapping("/sysUser/get")
    public ResultBean get(@RequestHeader(value = "token", required = false) String token,
                          @RequestParam("userId") String userId) {
        String empNo = EmpNoUtil.resolveEmpNo(token);
        if (empNo == null) {
            return ResultBean.error(ErrorEnum.未登陆异常, "token header 必须为合法的7位工号");
        }
        return ResultBean.success(sysUserService.getById(userId));
    }
}
