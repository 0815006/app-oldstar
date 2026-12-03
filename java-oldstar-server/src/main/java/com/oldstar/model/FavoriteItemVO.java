package com.oldstar.model;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 收藏条目 VO（含源文档有效性/可访问性标记）。
 */
@Data
public class FavoriteItemVO {

    /** 收藏记录 ID */
    private Long id;

    private String documentId;

    /** 冗余标题（源文档删除后仍可显示） */
    private String documentTitle;

    private String authorId;

    private String authorName;

    private LocalDateTime updatedAt;

    /** true=源文档物理存在；false=已被作者删除 */
    private Boolean isValid;

    /** true=当前用户可访问（公开 或 归属本人） */
    private Boolean isAccessible;
}
