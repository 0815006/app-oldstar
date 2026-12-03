package com.oldstar.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.oldstar.bean.WikiBizException;
import com.oldstar.entity.WikiDocument;
import com.oldstar.entity.WikiFavorite;
import com.oldstar.mapper.WikiFavoriteMapper;
import com.oldstar.model.FavoriteItemVO;
import com.oldstar.service.WikiDocumentService;
import com.oldstar.service.WikiFavoriteService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Wiki 收藏 Service 实现。
 */
@Slf4j
@Service
public class WikiFavoriteServiceImpl extends ServiceImpl<WikiFavoriteMapper, WikiFavorite> implements WikiFavoriteService {

    private final WikiDocumentService wikiDocumentService;

    public WikiFavoriteServiceImpl(WikiDocumentService wikiDocumentService) {
        this.wikiDocumentService = wikiDocumentService;
    }

    @Override
    @Transactional
    public void addFavorite(String empNo, String documentId) {
        // 幂等：已收藏则忽略
        if (getBaseMapper().countByEmpAndDocument(empNo, documentId) > 0) {
            return;
        }
        // 查询文档标题（允许访问公开文档，用于收藏他人公开文档）
        WikiDocument doc = wikiDocumentService.getByIdPublic(empNo, documentId);
        WikiFavorite fav = new WikiFavorite();
        fav.setEmpNo(empNo);
        fav.setDocumentId(documentId);
        fav.setDocumentTitle(doc != null ? doc.getTitle() : "");
        save(fav);
        log.info("[{}] 收藏文档 {}", empNo, documentId);
    }

    @Override
    @Transactional
    public void removeFavorite(String empNo, String documentId) {
        remove(new LambdaQueryWrapper<WikiFavorite>()
                .eq(WikiFavorite::getEmpNo, empNo)
                .eq(WikiFavorite::getDocumentId, documentId));
        log.info("[{}] 取消收藏文档 {}", empNo, documentId);
    }

    @Override
    public List<FavoriteItemVO> getFavorites(String empNo) {
        return getBaseMapper().selectFavoritesWithValidity(empNo);
    }

    @Override
    public boolean isFavorited(String empNo, String documentId) {
        return getBaseMapper().countByEmpAndDocument(empNo, documentId) > 0;
    }
}
