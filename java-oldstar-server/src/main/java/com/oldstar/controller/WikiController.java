package com.oldstar.controller;

import com.oldstar.bean.ResultBean;
import com.oldstar.bean.WikiBizException;
import com.oldstar.constants.ErrorEnum;
import com.oldstar.entity.WikiDocument;
import com.oldstar.model.MoveNodeDTO;
import com.oldstar.model.PersonalTreeVO;
import com.oldstar.model.SortOrderDTO;
import com.oldstar.model.WikiNodeVO;
import com.oldstar.service.WikiDocumentService;
import com.oldstar.service.WikiFavoriteService;
import com.oldstar.util.EmpNoUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * Wiki 管理 Controller。
 *
 * 完全按人隔离：所有端点统一从 header token 解析当前操作者 7 位工号，
 * 传入 Service 作为归属过滤/校验依据，请求体中的归属字段一律被忽略。
 */
@Slf4j
@RestController
@RequestMapping("/api/wiki")
public class WikiController {

    private final WikiDocumentService wikiDocumentService;
    private final WikiFavoriteService wikiFavoriteService;

    public WikiController(WikiDocumentService wikiDocumentService, WikiFavoriteService wikiFavoriteService) {
        this.wikiDocumentService = wikiDocumentService;
        this.wikiFavoriteService = wikiFavoriteService;
    }

    /** 获取当前操作者名下的完整目录树 */
    @GetMapping("/tree")
    public ResultBean getTree(@RequestHeader(value = "token", required = false) String token) {
        String empNo = EmpNoUtil.resolveEmpNo(token);
        if (empNo == null) {
            return ResultBean.error(ErrorEnum.权限异常, "非法工号，拒绝访问");
        }
        log.info("[{}] 请求 Wiki 目录树", empNo);
        return ResultBean.success(wikiDocumentService.buildWikiTree(empNo));
    }

    /** 获取个人主页树（个人文档树 + 收藏夹列表） */
    @GetMapping("/tree/personal")
    public ResultBean getPersonalTree(@RequestHeader(value = "token", required = false) String token) {
        String empNo = EmpNoUtil.resolveEmpNo(token);
        if (empNo == null) {
            return ResultBean.error(ErrorEnum.权限异常, "非法工号，拒绝访问");
        }
        log.info("[{}] 请求个人主页树", empNo);
        return ResultBean.success(wikiDocumentService.getPersonalTree(empNo));
    }

    /** 获取公开 Wiki 树/列表，排除当前用户自己的文档。view_type: author_tree (默认) | flat_list */
    @GetMapping("/tree/public")
    public ResultBean getPublicTree(@RequestHeader(value = "token", required = false) String token,
                                    @RequestParam(name = "view_type", defaultValue = "author_tree") String viewType) {
        String empNo = EmpNoUtil.resolveEmpNo(token);
        if (empNo == null) {
            return ResultBean.error(ErrorEnum.权限异常, "非法工号，拒绝访问");
        }
        log.info("[{}] 请求公开 Wiki: viewType={}", empNo, viewType);
        List<WikiNodeVO> result;
        if ("flat_list".equals(viewType)) {
            result = wikiDocumentService.getPublicFlatList(empNo);
        } else {
            result = wikiDocumentService.getPublicTreeByAuthor(empNo);
        }
        return ResultBean.success(result);
    }

    /** 根据 ID 获取当前操作者名下文档详情 */
    @GetMapping("/{id}")
    public ResultBean getById(@RequestHeader(value = "token", required = false) String token,
                              @PathVariable String id) {
        String empNo = EmpNoUtil.resolveEmpNo(token);
        if (empNo == null) {
            return ResultBean.error(ErrorEnum.权限异常, "非法工号，拒绝访问");
        }
        log.info("[{}] 请求 Wiki 文档详情: id={}", empNo, id);
        return ResultBean.success(wikiDocumentService.getOwnedById(empNo, id));
    }

    /** 根据 ID 获取文档详情（允许访问公开文档，用于公开广场/收藏夹点击） */
    @GetMapping("/{id}/public")
    public ResultBean getByIdPublic(@RequestHeader(value = "token", required = false) String token,
                                    @PathVariable String id) {
        String empNo = EmpNoUtil.resolveEmpNo(token);
        if (empNo == null) {
            return ResultBean.error(ErrorEnum.权限异常, "非法工号，拒绝访问");
        }
        log.info("[{}] 请求公开 Wiki 文档详情: id={}", empNo, id);
        return ResultBean.success(wikiDocumentService.getByIdPublic(empNo, id));
    }

    /** 根据标题获取当前操作者名下文档（双链跳转专用） */
    @GetMapping("/by-title")
    public ResultBean getByTitle(@RequestHeader(value = "token", required = false) String token,
                                 @RequestParam String title) {
        String empNo = EmpNoUtil.resolveEmpNo(token);
        if (empNo == null) {
            return ResultBean.error(ErrorEnum.权限异常, "非法工号，拒绝访问");
        }
        log.info("[{}] 双链跳转查询: title={}", empNo, title);
        return ResultBean.success(wikiDocumentService.getByTitle(empNo, title));
    }

    /** 创建或更新当前操作者名下文档 */
    @PostMapping("/save")
    public ResultBean save(@RequestHeader(value = "token", required = false) String token,
                           @RequestBody WikiDocument doc) {
        String empNo = EmpNoUtil.resolveEmpNo(token);
        if (empNo == null) {
            return ResultBean.error(ErrorEnum.权限异常, "非法工号，拒绝访问");
        }
        log.info("[{}] 保存 Wiki 文档: title={}, id={}", empNo, doc.getTitle(), doc.getId());
        return ResultBean.success(wikiDocumentService.saveDoc(empNo, doc));
    }

    /** 删除当前操作者名下文档及子节点 */
    @DeleteMapping("/{id}")
    public ResultBean delete(@RequestHeader(value = "token", required = false) String token,
                             @PathVariable String id) {
        String empNo = EmpNoUtil.resolveEmpNo(token);
        if (empNo == null) {
            return ResultBean.error(ErrorEnum.权限异常, "非法工号，拒绝访问");
        }
        log.info("[{}] 删除 Wiki 节点: id={}", empNo, id);
        wikiDocumentService.deleteById(empNo, id);
        return ResultBean.success();
    }

    /** 移动当前操作者名下节点到指定父节点和排序位置 */
    @PutMapping("/{id}/move")
    public ResultBean moveNode(@RequestHeader(value = "token", required = false) String token,
                               @PathVariable String id, @RequestBody MoveNodeDTO dto) {
        String empNo = EmpNoUtil.resolveEmpNo(token);
        if (empNo == null) {
            return ResultBean.error(ErrorEnum.权限异常, "非法工号，拒绝访问");
        }
        log.info("[{}] 移动 Wiki 节点: id={} -> parentId={}, sortOrder={}",
                empNo, id, dto.getNewParentId(), dto.getNewSortOrder());
        wikiDocumentService.moveNode(empNo, id, dto);
        return ResultBean.success();
    }

    /** 批量更新当前操作者名下同级节点排序 */
    @PutMapping("/sort-batch")
    public ResultBean batchUpdateSortOrder(@RequestHeader(value = "token", required = false) String token,
                                           @RequestBody SortOrderDTO dto) {
        String empNo = EmpNoUtil.resolveEmpNo(token);
        if (empNo == null) {
            return ResultBean.error(ErrorEnum.权限异常, "非法工号，拒绝访问");
        }
        log.info("[{}] 批量更新 Wiki 排序: {} 个节点", empNo, dto.getItems() == null ? 0 : dto.getItems().size());
        wikiDocumentService.batchUpdateSortOrder(empNo, dto);
        return ResultBean.success();
    }

    /** 获取当前操作者名下指定文件夹的直接子节点（不递归） */
    @GetMapping("/{folderId}/children")
    public ResultBean getChildren(@RequestHeader(value = "token", required = false) String token,
                                  @PathVariable String folderId) {
        String empNo = EmpNoUtil.resolveEmpNo(token);
        if (empNo == null) {
            return ResultBean.error(ErrorEnum.权限异常, "非法工号，拒绝访问");
        }
        log.info("[{}] 获取文件夹子节点: folderId={}", empNo, folderId);
        return ResultBean.success(wikiDocumentService.getChildrenById(empNo, folderId));
    }

    // ========== 公开/收藏相关端点 ==========

    /** 修改文档公开状态（仅作者可操作）。Body: { "is_public": 1 } */
    @PutMapping("/{id}/visibility")
    public ResultBean updateVisibility(@RequestHeader(value = "token", required = false) String token,
                                       @PathVariable String id, @RequestBody Map<String, Integer> body) {
        String empNo = EmpNoUtil.resolveEmpNo(token);
        if (empNo == null) {
            return ResultBean.error(ErrorEnum.权限异常, "非法工号，拒绝访问");
        }
        Integer isPublic = body.get("is_public");
        if (isPublic == null || (isPublic != 0 && isPublic != 1)) {
            return ResultBean.error(ErrorEnum.参数异常, "is_public 必须为 0 或 1");
        }
        log.info("[{}] 修改文档公开状态: id={}, isPublic={}", empNo, id, isPublic);
        return ResultBean.success(wikiDocumentService.updateVisibility(empNo, id, isPublic));
    }

    /** 添加收藏 */
    @PostMapping("/{id}/favorite")
    public ResultBean addFavorite(@RequestHeader(value = "token", required = false) String token,
                                  @PathVariable String id) {
        String empNo = EmpNoUtil.resolveEmpNo(token);
        if (empNo == null) {
            return ResultBean.error(ErrorEnum.权限异常, "非法工号，拒绝访问");
        }
        log.info("[{}] 收藏文档: id={}", empNo, id);
        wikiFavoriteService.addFavorite(empNo, id);
        return ResultBean.success();
    }

    /** 取消收藏 */
    @DeleteMapping("/{id}/favorite")
    public ResultBean removeFavorite(@RequestHeader(value = "token", required = false) String token,
                                     @PathVariable String id) {
        String empNo = EmpNoUtil.resolveEmpNo(token);
        if (empNo == null) {
            return ResultBean.error(ErrorEnum.权限异常, "非法工号，拒绝访问");
        }
        log.info("[{}] 取消收藏文档: id={}", empNo, id);
        wikiFavoriteService.removeFavorite(empNo, id);
        return ResultBean.success();
    }

}
