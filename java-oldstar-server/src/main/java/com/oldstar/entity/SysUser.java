package com.oldstar.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户信息表（复刻自 asset 工程 sys_user 表）
 * 工号/姓名/部门 对应 user_id / username / department
 */
@Data
@TableName("sys_user")
public class SysUser {
    /** 工号（登录账号，主键） */
    @TableId
    private String userId;

    @TableField("ADAccount")
    private String adAccount;

    /** 姓名 */
    private String username;

    /** 密码（MD5） */
    private String password;

    /** 姓名拼音 */
    private String pinyin;

    /** 性别 */
    private String gender;

    @TableField("empNo4")
    private String empNo4;

    @TableField("empNo7")
    private String empNo7;

    /** 部门 */
    private String department;

    /** 部门ID */
    private Integer depId;

    /** 团队ID */
    private Integer teamId;

    /** 小组ID */
    private Integer groupId;

    /** 职位 */
    private String position;

    /** 工作地 */
    private String base;

    /** 手机1 */
    private String cellphone1;

    /** 手机2 */
    private String cellphone2;

    /** IP电话 */
    @TableField("ipPhone")
    private String ipPhone;

    /** 传真 */
    private String fax;

    /** 工位地址1 */
    private String location1;

    /** 座机1 */
    private String phone1;

    /** 座位号1 */
    private String station1;

    /** 工位地址2 */
    private String location2;

    /** 座机2 */
    private String phone2;

    /** 座位号2 */
    private String station2;

    /** 上级工号 */
    private String superior;

    /** 创建人 */
    @TableField("createOperator")
    private String createOperator;

    /** 创建时间 */
    @TableField("createTime")
    private LocalDateTime createTime;

    /** 最后修改人 */
    @TableField("lastOperator")
    private String lastOperator;

    /** 最后修改时间 */
    @TableField("lastTime")
    private LocalDateTime lastTime;

    @TableField("`rank_num`")
    private String rankNum;
}
