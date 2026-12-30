package com.j1it.site.mapper;

import com.j1it.site.domain.NavMenu;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface NavMenuMapper {

    @Select("SELECT id, code, label, url, visible, sort_order FROM nav_menu ORDER BY sort_order, id")
    List<NavMenu> findAll();

    @Select("SELECT id, code, label, url, visible, sort_order FROM nav_menu WHERE visible = 1 ORDER BY sort_order, id")
    List<NavMenu> findVisible();

    @Update("UPDATE nav_menu SET label = #{label}, url = #{url}, visible = #{visible}, sort_order = #{sortOrder} WHERE id = #{id}")
    int update(NavMenu menu);

    @Update("UPDATE nav_menu SET sort_order = #{sortOrder} WHERE id = #{id}")
    int updateSortOrder(@Param("id") Long id, @Param("sortOrder") int sortOrder);

    @Update("UPDATE nav_menu SET visible = #{visible} WHERE id = #{id}")
    int updateVisible(@Param("id") Long id, @Param("visible") boolean visible);
}
