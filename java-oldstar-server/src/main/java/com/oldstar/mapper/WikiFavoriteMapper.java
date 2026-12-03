package com.oldstar.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.oldstar.entity.WikiFavorite;
import com.oldstar.model.FavoriteItemVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * Wiki 收藏关系 Mapper 接口。
 */
@Mapper
public interface WikiFavoriteMapper extends BaseMapper<WikiFavorite> {

    /**
     * 查询当前用户的收藏列表，联查源文档有效性/可访问性与作者信息。
     * is_valid = true 表示源文档物理存在；is_accessible = true 表示当前用户可访问（公开或本人）。
     */
    @Select("SELECT f.id, f.document_id, f.document_title, "
            + "d.emp_no AS author_id, COALESCE(u.username, d.emp_no) AS author_name, "
            + "d.updated_at AS updated_at, "
            + "CASE WHEN d.id IS NOT NULL THEN true ELSE false END AS is_valid, "
            + "CASE WHEN d.id IS NOT NULL AND (d.is_public = 1 OR d.emp_no = #{empNo}) THEN true ELSE false END AS is_accessible "
            + "FROM wiki_favorites f "
            + "LEFT JOIN wiki_document d ON f.document_id = d.id "
            + "LEFT JOIN sys_user u ON d.emp_no = u.empNo7 "
            + "WHERE f.emp_no = #{empNo} "
            + "ORDER BY f.created_at DESC")
    List<FavoriteItemVO> selectFavoritesWithValidity(@Param("empNo") String empNo);

    /**
     * 检查是否已收藏。
     */
    @Select("SELECT COUNT(1) FROM wiki_favorites WHERE emp_no = #{empNo} AND document_id = #{documentId}")
    int countByEmpAndDocument(@Param("empNo") String empNo, @Param("documentId") String documentId);
}
