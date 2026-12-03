package com.oldstar.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.oldstar.entity.WikiFavorite;
import com.oldstar.model.FavoriteItemVO;

import java.util.List;

/**
 * Wiki 收藏 Service。
 */
public interface WikiFavoriteService extends IService<WikiFavorite> {

    /** 添加收藏（幂等） */
    void addFavorite(String empNo, String documentId);

    /** 取消收藏 */
    void removeFavorite(String empNo, String documentId);

    /** 收藏列表（含有效性标记） */
    List<FavoriteItemVO> getFavorites(String empNo);

    /** 是否已收藏 */
    boolean isFavorited(String empNo, String documentId);
}
