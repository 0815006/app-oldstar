package com.oldstar.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 个人主页树 VO：个人文档树 + 收藏夹平铺列表。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PersonalTreeVO {

    /** 个人完整目录树 */
    private List<WikiNodeVO> tree;

    /** 收藏夹列表（含 is_valid / is_accessible） */
    private List<FavoriteItemVO> favorites;
}
