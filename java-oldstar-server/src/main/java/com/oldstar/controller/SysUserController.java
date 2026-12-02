package com.oldstar.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.oldstar.bean.ResultBean;
import com.oldstar.entity.SysUser;
import com.oldstar.service.SysUserService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * 用户信息接口（sys_user 表）
 */
@RestController
@RequestMapping("/api")
public class SysUserController {

    @Resource
    private SysUserService sysUserService;

    /**
     * 用户列表（用于左下角用户切换）
     * @param keyword 可选，模糊匹配工号/姓名/部门
     */
    @GetMapping("/sysUser/list")
    public ResultBean list(@RequestParam(value = "keyword", required = false) String keyword) {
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
     */
    @GetMapping("/sysUser/get")
    public ResultBean get(@RequestParam("userId") String userId) {
        return ResultBean.success(sysUserService.getById(userId));
    }
}
