package com.oldstar.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.oldstar.entity.WikiDocument;
import com.oldstar.model.MoveNodeDTO;
import com.oldstar.model.PersonalTreeVO;
import com.oldstar.model.SortOrderDTO;
import com.oldstar.model.WikiNodeVO;

import java.util.List;

/**
 * Wiki 文档核心业务 Service —— 完全按人隔离（emp_no 归属）。
 */
public interface WikiDocumentService extends IService<WikiDocument> {

    /** 构建本人完整目录树 */
    List<WikiNodeVO> buildWikiTree(String empNo);

    /** 获取本人文档详情 */
    WikiDocument getOwnedById(String empNo, String id);

    /** 获取文档详情（允许访问公开文档，用于公开广场/收藏夹点击） */
    WikiDocument getByIdPublic(String empNo, String id);

    /** 按标题查询本人文档（双链跳转专用） */
    WikiDocument getByTitle(String empNo, String title);

    /** 创建或更新本人文档 */
    WikiDocument saveDoc(String empNo, WikiDocument doc);

    /** 级联删除本人节点及子节点 */
    void deleteById(String empNo, String id);

    /** 移动节点（防循环引用） */
    void moveNode(String empNo, String id, MoveNodeDTO dto);

    /** 批量更新排序 */
    void batchUpdateSortOrder(String empNo, SortOrderDTO dto);

    /** 获取文件夹直接子节点（不递归） */
    List<WikiNodeVO> getChildrenById(String empNo, String folderId);

    /** 切换公开状态（仅作者） */
    WikiDocument updateVisibility(String empNo, String id, Integer isPublic);

    /** 个人主页树（个人树 + 收藏夹） */
    PersonalTreeVO getPersonalTree(String empNo);

    /** 公开树（按作者聚合） */
    List<WikiNodeVO> getPublicTreeByAuthor(String empNo);

    /** 公开平铺列表（最近更新优先） */
    List<WikiNodeVO> getPublicFlatList(String empNo);
}
