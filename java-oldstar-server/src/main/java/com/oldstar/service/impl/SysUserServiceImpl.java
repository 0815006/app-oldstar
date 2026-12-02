package com.oldstar.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.oldstar.entity.SysUser;
import com.oldstar.mapper.SysUserMapper;
import com.oldstar.service.SysUserService;
import org.springframework.stereotype.Service;

/**
 * sys_user 表 Service 实现
 */
@Service
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements SysUserService {
}
