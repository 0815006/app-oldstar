package com.oldstar.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.oldstar.bean.WikiBizException;
import com.oldstar.entity.WikiDocument;
import com.oldstar.mapper.WikiDocumentMapper;
import com.oldstar.mapper.WikiFavoriteMapper;
import com.oldstar.model.*;
import com.oldstar.service.WikiDocumentService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Wiki 核心业务 Service 实现 —— 完全按人隔离（emp_no 归属）。
 *
 * 所有查询/写操作都以 empNo 作为硬性过滤与归属校验依据：
 * 用户只能看到与操作本人名下的文档树，越权访问他人文档统一表现为"不存在"。
 */
@Slf4j
@Service
public class WikiDocumentServiceImpl extends ServiceImpl<WikiDocumentMapper, WikiDocument> implements WikiDocumentService {

    private static final int TYPE_FOLDER = 1;
    private static final int TYPE_DOC = 2;

    private final WikiFavoriteMapper wikiFavoriteMapper;

    public WikiDocumentServiceImpl(WikiFavoriteMapper wikiFavoriteMapper) {
        this.wikiFavoriteMapper = wikiFavoriteMapper;
    }

    @Override
    public List<WikiNodeVO> buildWikiTree(String empNo) {
        List<WikiDocument> allDocs = list(new LambdaQueryWrapper<WikiDocument>()
                .eq(WikiDocument::getEmpNo, empNo)
                .orderByAsc(WikiDocument::getSortOrder));
        List<WikiNodeVO> result = new ArrayList<>();
        for (WikiDocument doc : allDocs) {
            if ("0".equals(doc.getParentId())) {
                result.add(convertToVO(doc, allDocs));
            }
        }
        return result;
    }

    /** 递归转换平铺记录为树形 VO（入参 allDocs 已限定归属员工号） */
    private WikiNodeVO convertToVO(WikiDocument doc, List<WikiDocument> allDocs) {
        List<WikiNodeVO> children = new ArrayList<>();
        for (WikiDocument child : allDocs) {
            if (doc.getId().equals(child.getParentId())) {
                children.add(convertToVO(child, allDocs));
            }
        }
        return new WikiNodeVO(doc.getId(), doc.getTitle(), doc.getType(), doc.getParentId(),
                doc.getUpdatedAt(), children.isEmpty() ? null : children,
                doc.getIsPublic(), doc.getEmpNo(), null, null);
    }

    @Override
    public WikiDocument getOwnedById(String empNo, String id) {
        WikiDocument doc = getOwned(empNo, id);
        if (doc == null) {
            throw new WikiBizException("文档不存在");
        }
        return doc;
    }

    @Override
    public WikiDocument getByIdPublic(String empNo, String id) {
        // 先尝试获取自己的文档
        WikiDocument doc = getOwned(empNo, id);
        if (doc != null) {
            return doc;
        }
        // 再尝试获取公开文档（不校验归属）
        doc = getOne(new LambdaQueryWrapper<WikiDocument>()
                .eq(WikiDocument::getId, id)
                .eq(WikiDocument::getIsPublic, 1));
        if (doc == null) {
            throw new WikiBizException("文档不存在");
        }
        return doc;
    }

    @Override
    public WikiDocument getByTitle(String empNo, String title) {
        WikiDocument doc = getOne(new LambdaQueryWrapper<WikiDocument>()
                .eq(WikiDocument::getEmpNo, empNo)
                .eq(WikiDocument::getTitle, title));
        if (doc == null) {
            throw new WikiBizException("未找到标题为「" + title + "」的文档");
        }
        return doc;
    }

    @Override
    @Transactional
    public WikiDocument saveDoc(String empNo, WikiDocument doc) {
        String id = doc.getId();
        if (id == null || id.trim().isEmpty()) {
            // 新建：强制注入归属（忽略请求体可能携带的 empNo）
            doc.setId(null);
            doc.setEmpNo(empNo);
            doc.setParentId(doc.getParentId() == null ? "0" : doc.getParentId());
        } else {
            // 更新：必须先校验归属，防止越权修改他人文档
            WikiDocument existing = getOwned(empNo, id);
            if (existing == null) {
                throw new WikiBizException("文档不存在");
            }
            doc.setEmpNo(empNo);
            doc.setCreatedAt(existing.getCreatedAt());
            if (doc.getParentId() == null) {
                doc.setParentId(existing.getParentId());
            }
        }

        // 标题按人唯一性校验
        WikiDocument existByTitle = getOne(new LambdaQueryWrapper<WikiDocument>()
                .eq(WikiDocument::getEmpNo, empNo)
                .eq(WikiDocument::getTitle, doc.getTitle()));
        if (existByTitle != null && !existByTitle.getId().equals(doc.getId())) {
            throw new WikiBizException("标题「" + doc.getTitle() + "」已存在，请更换标题");
        }

        super.saveOrUpdate(doc);
        // 重新查询返回完整数据（包含自动生成的 id 和时间戳）
        return super.getById(doc.getId());
    }

    @Override
    @Transactional
    public void deleteById(String empNo, String id) {
        WikiDocument doc = getOwned(empNo, id);
        if (doc == null) {
            throw new WikiBizException("文档不存在");
        }
        List<String> idsToDelete = new ArrayList<>();
        idsToDelete.add(id);
        collectChildrenIds(empNo, id, idsToDelete);
        removeByIds(idsToDelete);
        log.info("[{}] 删除 Wiki 节点 {} 及其子节点共 {} 个", empNo, id, idsToDelete.size());
    }

    /** 递归收集指定员工号下的所有子孙节点 ID */
    private void collectChildrenIds(String empNo, String parentId, List<String> collector) {
        List<WikiDocument> children = list(new LambdaQueryWrapper<WikiDocument>()
                .eq(WikiDocument::getEmpNo, empNo)
                .eq(WikiDocument::getParentId, parentId));
        for (WikiDocument child : children) {
            collector.add(child.getId());
            collectChildrenIds(empNo, child.getId(), collector);
        }
    }

    @Override
    @Transactional
    public void moveNode(String empNo, String id, MoveNodeDTO dto) {
        String newParentId = dto.getNewParentId() == null ? "0" : dto.getNewParentId();
        Integer newSortOrder = dto.getNewSortOrder() == null ? 0 : dto.getNewSortOrder();
        WikiDocument doc = getOwned(empNo, id);
        if (doc == null) {
            throw new WikiBizException("节点不存在");
        }
        // 防止循环引用：目标父节点不能是自己的子孙节点
        if (!"0".equals(newParentId)) {
            List<String> descendantIds = new ArrayList<>();
            collectChildrenIds(empNo, id, descendantIds);
            if (descendantIds.contains(newParentId) || newParentId.equals(id)) {
                throw new WikiBizException("不能将节点移动到自身或自身的子孙节点下");
            }
            WikiDocument targetParent = getOwned(empNo, newParentId);
            if (targetParent == null || targetParent.getType() != TYPE_FOLDER) {
                throw new WikiBizException("目标父节点不存在或不是文件夹");
            }
        }
        if (!newParentId.equals(doc.getParentId())) {
            reorderSiblings(empNo, doc.getParentId());
        }
        doc.setParentId(newParentId);
        doc.setSortOrder(newSortOrder);
        updateById(doc);
        reorderSiblings(empNo, newParentId);
    }

    @Override
    @Transactional
    public void batchUpdateSortOrder(String empNo, SortOrderDTO dto) {
        if (dto == null || dto.getItems() == null) {
            return;
        }
        for (SortOrderDTO.SortItem item : dto.getItems()) {
            WikiDocument doc = getOwned(empNo, item.getId());
            if (doc != null) {
                doc.setSortOrder(item.getSortOrder());
                updateById(doc);
            }
        }
    }

    /** 重排某父节点下的所有子节点 sort_order（整数间隔法：0, 10, 20, ...） */
    private void reorderSiblings(String empNo, String parentId) {
        List<WikiDocument> siblings = list(new LambdaQueryWrapper<WikiDocument>()
                .eq(WikiDocument::getEmpNo, empNo)
                .eq(WikiDocument::getParentId, parentId)
                .orderByAsc(WikiDocument::getSortOrder));
        for (int i = 0; i < siblings.size(); i++) {
            WikiDocument sib = siblings.get(i);
            sib.setSortOrder(i * 10);
            updateById(sib);
        }
    }

    @Override
    public List<WikiNodeVO> getChildrenById(String empNo, String folderId) {
        WikiDocument folder = getOwned(empNo, folderId);
        if (folder == null || folder.getType() != TYPE_FOLDER) {
            throw new WikiBizException("文件夹不存在");
        }
        List<WikiDocument> children = list(new LambdaQueryWrapper<WikiDocument>()
                .eq(WikiDocument::getEmpNo, empNo)
                .eq(WikiDocument::getParentId, folderId)
                .orderByAsc(WikiDocument::getSortOrder));
        List<WikiNodeVO> result = new ArrayList<>();
        for (WikiDocument doc : children) {
            result.add(new WikiNodeVO(doc.getId(), doc.getTitle(), doc.getType(), doc.getParentId(),
                    doc.getUpdatedAt(), null, doc.getIsPublic(), doc.getEmpNo(), null, null));
        }
        return result;
    }

    /** 按归属员工号 + ID 精确查询本人名下的节点（越权查询返回 null） */
    private WikiDocument getOwned(String empNo, String id) {
        if (id == null || id.trim().isEmpty()) {
            return null;
        }
        return getOne(new LambdaQueryWrapper<WikiDocument>()
                .eq(WikiDocument::getId, id)
                .eq(WikiDocument::getEmpNo, empNo));
    }

    // ========== 公开/收藏相关 ==========

    @Override
    @Transactional
    public WikiDocument updateVisibility(String empNo, String id, Integer isPublic) {
        WikiDocument doc = getOwned(empNo, id);
        if (doc == null) {
            throw new WikiBizException("文档不存在");
        }
        if (doc.getType() != TYPE_DOC) {
            throw new WikiBizException("仅文档可设置公开状态，文件夹不支持");
        }
        doc.setIsPublic(isPublic);
        updateById(doc);
        return super.getById(doc.getId());
    }

    @Override
    public PersonalTreeVO getPersonalTree(String empNo) {
        List<WikiNodeVO> tree = buildWikiTree(empNo);
        List<FavoriteItemVO> favorites = wikiFavoriteMapper.selectFavoritesWithValidity(empNo);
        return new PersonalTreeVO(tree, favorites);
    }

    @Override
    public List<WikiNodeVO> getPublicTreeByAuthor(String empNo) {
        List<WikiNodeVO> flatList = getBaseMapper().selectPublicTreeByAuthor(empNo);
        return buildAuthorTree(flatList);
    }

    @Override
    public List<WikiNodeVO> getPublicFlatList(String empNo) {
        return getBaseMapper().selectPublicFlatList(empNo);
    }

    /** 将扁平文档列表按作者分组构建两层树结构：作者 -> 文档/文件夹 */
    private List<WikiNodeVO> buildAuthorTree(List<WikiNodeVO> flatList) {
        Map<String, List<WikiNodeVO>> authorGroups = flatList.stream()
                .collect(Collectors.groupingBy(node ->
                        node.getAuthorName() == null ? String.valueOf(node.getUserId()) : node.getAuthorName()));

        List<WikiNodeVO> result = new ArrayList<>();
        for (Map.Entry<String, List<WikiNodeVO>> entry : authorGroups.entrySet()) {
            String authorName = entry.getKey();
            List<WikiNodeVO> docs = entry.getValue();
            String authorId = String.valueOf(docs.get(0).getUserId());

            // 该作者下的子节点（文件夹 + 文档），按 sortOrder 排序
            List<WikiNodeVO> children = new ArrayList<>();
            for (WikiNodeVO doc : docs) {
                children.add(new WikiNodeVO(doc.getId(), doc.getTitle(), doc.getType(),
                        "author_" + authorId, doc.getUpdateTime(), null,
                        doc.getIsPublic(), doc.getUserId(), doc.getAuthorName(), doc.getIsFavorited()));
            }
            children.sort(Comparator.comparingInt(node ->
                    node.getSortOrder() != null ? node.getSortOrder() : Integer.MAX_VALUE));

            WikiNodeVO authorNode = new WikiNodeVO("author_" + authorId, authorName, TYPE_FOLDER,
                    "0", docs.get(0).getUpdateTime(), children, null, authorId, authorName, null);
            result.add(authorNode);
        }
        result.sort(Comparator.comparing(WikiNodeVO::getTitle));
        return result;
    }
}
