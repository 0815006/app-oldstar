package com.oldstar.model;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Wiki 树节点 VO（Java 8 兼容，非 record）。
 */
@Data
public class WikiNodeVO {

    private String id;

    private String title;

    /** 节点类型: 1-文件夹, 2-文档 */
    private Integer type;

    private String parentId;

    private LocalDateTime updateTime;

    /** 子节点（文档类型/叶子为 null） */
    private List<WikiNodeVO> children;

    /** 公开状态：0=私密，1=公开 */
    private Integer isPublic;

    /** 作者工号 */
    private String userId;

    /** 作者姓名（公开树用，兜底为工号） */
    private String authorName;

    /** 当前用户是否已收藏（公开树用） */
    private Boolean isFavorited;

    /** 同层级排序权重 */
    private Integer sortOrder;

    public WikiNodeVO() {
    }

    public WikiNodeVO(String id, String title, Integer type, String parentId,
                      LocalDateTime updateTime, List<WikiNodeVO> children,
                      Integer isPublic, String userId, String authorName, Boolean isFavorited) {
        this.id = id;
        this.title = title;
        this.type = type;
        this.parentId = parentId;
        this.updateTime = updateTime;
        this.children = children;
        this.isPublic = isPublic;
        this.userId = userId;
        this.authorName = authorName;
        this.isFavorited = isFavorited;
    }
}
