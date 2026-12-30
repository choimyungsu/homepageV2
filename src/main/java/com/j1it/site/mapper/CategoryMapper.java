package com.j1it.site.mapper;

import com.j1it.site.domain.Category;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface CategoryMapper {

    @Select("SELECT c.id, c.name, c.slug, c.description, c.sort_order, c.visible, c.created_at, " +
            "(SELECT COUNT(*) FROM service s WHERE s.category_id = c.id AND s.visible = 1) AS service_count " +
            "FROM category c ORDER BY c.sort_order, c.id")
    List<Category> findAllWithCount();

    @Select("SELECT id, name, slug, description, sort_order, visible, created_at FROM category WHERE visible = 1 ORDER BY sort_order, id")
    List<Category> findVisible();

    @Select("SELECT c.id, c.name, c.slug, c.description, c.sort_order, c.visible, c.created_at, " +
            "(SELECT COUNT(*) FROM service s WHERE s.category_id = c.id AND s.visible = 1) AS service_count " +
            "FROM category c WHERE c.visible = 1 ORDER BY c.sort_order, c.id")
    List<Category> findVisibleWithCount();

    @Select("SELECT id, name, slug, description, sort_order, visible, created_at FROM category WHERE id = #{id}")
    Category findById(@Param("id") Long id);

    @Select("SELECT id, name, slug, description, sort_order, visible, created_at FROM category WHERE slug = #{slug}")
    Category findBySlug(@Param("slug") String slug);

    @Insert("INSERT INTO category (name, slug, description, sort_order, visible) VALUES (#{name}, #{slug}, #{description}, #{sortOrder}, #{visible})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Category category);

    @Update("UPDATE category SET name=#{name}, slug=#{slug}, description=#{description}, sort_order=#{sortOrder}, visible=#{visible} WHERE id=#{id}")
    int update(Category category);

    @Delete("DELETE FROM category WHERE id = #{id}")
    int delete(@Param("id") Long id);
}
