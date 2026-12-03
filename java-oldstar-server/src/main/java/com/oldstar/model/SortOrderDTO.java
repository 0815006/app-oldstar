package com.oldstar.model;

import lombok.Data;

import java.util.List;

/**
 * 批量排序 DTO。
 */
@Data
public class SortOrderDTO {

    private List<SortItem> items;

    @Data
    public static class SortItem {
        private String id;
        private Integer sortOrder;
    }
}
