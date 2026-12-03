package com.oldstar.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Wiki 收藏关系实体类。
 * document_title 为收藏时的冗余标题，源文档删除后收藏夹仍可显示。
 */
@Data
@TableName("wiki_favorites")
public class WikiFavorite {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 收藏者工号（7位） */
    private String empNo;

    /** 被收藏文档 ID */
    private String documentId;

    /** 冗余文档标题 */
    private String documentTitle;

    private LocalDateTime createdAt;
}
