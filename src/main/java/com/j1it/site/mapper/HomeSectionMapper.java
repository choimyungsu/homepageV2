package com.j1it.site.mapper;

import com.j1it.site.domain.HomeSection;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface HomeSectionMapper {

    @Select("SELECT id, code, name, visible, sort_order, settings, updated_at FROM home_section ORDER BY sort_order, id")
    List<HomeSection> findAll();

    @Select("SELECT id, code, name, visible, sort_order, settings, updated_at FROM home_section WHERE visible = 1 ORDER BY sort_order, id")
    List<HomeSection> findVisible();

    @Select("SELECT id, code, name, visible, sort_order, settings, updated_at FROM home_section WHERE id = #{id}")
    HomeSection findById(@Param("id") Long id);

    @Update("UPDATE home_section SET visible = #{visible} WHERE id = #{id}")
    int updateVisible(@Param("id") Long id, @Param("visible") boolean visible);

    @Update("UPDATE home_section SET sort_order = #{sortOrder} WHERE id = #{id}")
    int updateSortOrder(@Param("id") Long id, @Param("sortOrder") int sortOrder);

    @Update("UPDATE home_section SET settings = #{settings} WHERE id = #{id}")
    int updateSettings(@Param("id") Long id, @Param("settings") String settings);
}
