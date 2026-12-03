package com.oldstar.model;

import lombok.Data;

/**
 * 移动节点 DTO。
 */
@Data
public class MoveNodeDTO {

    /** 新父节点 ID，"0" = 根目录 */
    private String newParentId;

    /** 新排序权重 */
    private Integer newSortOrder;
}
