package com.oldstar.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.oldstar.entity.WikiDocument;
import com.oldstar.model.WikiNodeVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * Wiki 文档 Mapper 接口。
 */
@Mapper
public interface WikiDocumentMapper extends BaseMapper<WikiDocument> {

    /**
     * 查询公开文档树（按作者聚合），包含所有公开文档。
     * 作者名兜底：若 sys_user 无记录，显示工号。
     * 返回扁平列表，由 Service 按作者分组构建树。含 is_favorited 字段。
     */
    @Select("SELECT d.id, d.title, d.type, d.parent_id, d.updated_at AS update_time, "
            + "d.is_public, d.emp_no AS user_id, "
            + "COALESCE(u.username, d.emp_no) AS author_name, "
            + "d.sort_order, "
            + "CASE WHEN f.id IS NOT NULL THEN true ELSE false END AS is_favorited "
            + "FROM wiki_document d "
            + "LEFT JOIN sys_user u ON d.emp_no = u.empNo7 "
            + "LEFT JOIN wiki_favorites f ON f.document_id = d.id AND f.emp_no = #{currentEmpNo} "
            + "WHERE d.is_public = 1 "
            + "ORDER BY COALESCE(u.username, d.emp_no), d.parent_id, d.sort_order")
    List<WikiNodeVO> selectPublicTreeByAuthor(@Param("currentEmpNo") String currentEmpNo);

    /**
     * 查询公开文档平铺列表（最近更新优先），仅含公开文档（type=2），不含文件夹。
     */
    @Select("SELECT d.id, d.title, d.type, d.parent_id, d.updated_at AS update_time, "
            + "d.is_public, d.emp_no AS user_id, "
            + "COALESCE(u.username, d.emp_no) AS author_name, "
            + "d.sort_order, "
            + "CASE WHEN f.id IS NOT NULL THEN true ELSE false END AS is_favorited "
            + "FROM wiki_document d "
            + "LEFT JOIN sys_user u ON d.emp_no = u.empNo7 "
            + "LEFT JOIN wiki_favorites f ON f.document_id = d.id AND f.emp_no = #{currentEmpNo} "
            + "WHERE d.is_public = 1 AND d.type = 2 "
            + "ORDER BY d.updated_at DESC")
    List<WikiNodeVO> selectPublicFlatList(@Param("currentEmpNo") String currentEmpNo);
}
