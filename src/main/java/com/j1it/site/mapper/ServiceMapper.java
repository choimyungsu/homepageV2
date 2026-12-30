package com.j1it.site.mapper;

import com.j1it.site.domain.ServiceItem;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ServiceMapper {

    String BASE = "SELECT s.*, c.name AS category_name, c.slug AS category_slug " +
            "FROM service s LEFT JOIN category c ON c.id = s.category_id ";

    @Select(BASE + "WHERE s.visible = 1 ORDER BY s.sort_order, s.id LIMIT #{limit} OFFSET #{offset}")
    List<ServiceItem> findVisiblePaged(@Param("limit") int limit, @Param("offset") int offset);

    @Select(BASE + "WHERE s.visible = 1 AND s.category_id = #{categoryId} ORDER BY s.sort_order, s.id")
    List<ServiceItem> findVisibleByCategory(@Param("categoryId") Long categoryId);

    @Select(BASE + "WHERE s.visible = 1 ORDER BY s.sort_order, s.id")
    List<ServiceItem> findAllVisible();

    @Select(BASE + "WHERE s.visible = 1 AND s.category_slug = #{slug} ORDER BY s.sort_order, s.id")
    List<ServiceItem> findVisibleByCategorySlug(@Param("slug") String slug);

    @Select(BASE + "ORDER BY s.sort_order, s.id")
    List<ServiceItem> findAllAdmin();

    @Select(BASE + "WHERE s.id = #{id}")
    ServiceItem findById(@Param("id") Long id);

    @Select(BASE + "WHERE s.slug = #{slug} AND s.visible = 1")
    ServiceItem findBySlug(@Param("slug") String slug);

    @Select(BASE + "WHERE s.visible = 1 AND s.pdf_include = 1 ORDER BY s.sort_order, s.id")
    List<ServiceItem> findForPdf();

    @Select("SELECT COUNT(*) FROM service WHERE visible = 1")
    int countVisible();

    @Insert("INSERT INTO service (category_id, title, slug, summary, content, thumbnail, gallery, features, specs, " +
            "price, options_text, buy_url, buy_label, brochure_url, pdf_include, visible, sort_order) " +
            "VALUES (#{categoryId}, #{title}, #{slug}, #{summary}, #{content}, #{thumbnail}, #{gallery}, #{features}, #{specs}, " +
            "#{price}, #{optionsText}, #{buyUrl}, #{buyLabel}, #{brochureUrl}, #{pdfInclude}, #{visible}, #{sortOrder})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(ServiceItem item);

    @Update("UPDATE service SET category_id=#{categoryId}, title=#{title}, slug=#{slug}, summary=#{summary}, content=#{content}, " +
            "thumbnail=#{thumbnail}, gallery=#{gallery}, features=#{features}, specs=#{specs}, price=#{price}, options_text=#{optionsText}, " +
            "buy_url=#{buyUrl}, buy_label=#{buyLabel}, brochure_url=#{brochureUrl}, pdf_include=#{pdfInclude}, visible=#{visible}, " +
            "sort_order=#{sortOrder} WHERE id=#{id}")
    int update(ServiceItem item);

    @Update("UPDATE service SET view_count = view_count + 1 WHERE id = #{id}")
    int increaseView(@Param("id") Long id);

    @Delete("DELETE FROM service WHERE id = #{id}")
    int delete(@Param("id") Long id);
}
