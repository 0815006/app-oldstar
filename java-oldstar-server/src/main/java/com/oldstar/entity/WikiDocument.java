package com.oldstar.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Wiki文档实体类。
 * type: 1-文件夹, 2-文档
 * parent_id: 父级ID，"0"表示根目录
 * emp_no: 归属操作员工号（7位，READ_ONLY，不接受前端指定/回传）
 * is_public: 公开状态 0=私密, 1=公开
 */
@Data
@TableName("wiki_document")
public class WikiDocument {

    /** 雪花ID */
    @TableId(type = IdType.ASSIGN_ID)
    private String id;

    /** 文档或文件夹标题 */
    private String title;

    /** Markdown 原始内容（文件夹为 null） */
    private String content;

    /** 节点类型: 1-文件夹, 2-文档 */
    private Integer type;

    /** 父级ID，"0" = 根目录 */
    private String parentId;

    /** 同层级排序权重，数字越小越靠前 */
    private Integer sortOrder;

    /** 归属操作员工号（7位，仅由后端从 token header 注入，反序列化时忽略前端传入值） */
    @TableField("emp_no")
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String empNo;

    /** 公开状态：0=私密，1=公开 */
    @TableField("is_public")
    private Integer isPublic;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
