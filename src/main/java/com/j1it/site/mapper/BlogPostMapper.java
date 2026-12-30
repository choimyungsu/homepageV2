package com.j1it.site.mapper;

import com.j1it.site.domain.BlogPost;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface BlogPostMapper {

    @Select("<script>" +
            "SELECT * FROM blog_post WHERE visible = 1 " +
            "<if test='keyword != null and keyword != \"\"'> AND (title LIKE CONCAT('%', #{keyword}, '%') OR excerpt LIKE CONCAT('%', #{keyword}, '%') OR tags LIKE CONCAT('%', #{keyword}, '%')) </if>" +
            "ORDER BY created_at DESC LIMIT #{limit} OFFSET #{offset}" +
            "</script>")
    List<BlogPost> search(@Param("keyword") String keyword, @Param("limit") int limit, @Param("offset") int offset);

    @Select("<script>" +
            "SELECT COUNT(*) FROM blog_post WHERE visible = 1 " +
            "<if test='keyword != null and keyword != \"\"'> AND (title LIKE CONCAT('%', #{keyword}, '%') OR excerpt LIKE CONCAT('%', #{keyword}, '%') OR tags LIKE CONCAT('%', #{keyword}, '%')) </if>" +
            "</script>")
    int countSearch(@Param("keyword") String keyword);

    @Select("SELECT * FROM blog_post WHERE visible = 1 ORDER BY created_at DESC LIMIT #{limit}")
    List<BlogPost> findRecent(@Param("limit") int limit);

    @Select("SELECT * FROM blog_post WHERE slug = #{slug} AND visible = 1")
    BlogPost findBySlug(@Param("slug") String slug);

    @Select("SELECT * FROM blog_post WHERE id = #{id}")
    BlogPost findById(@Param("id") Long id);

    @Select("SELECT * FROM blog_post ORDER BY created_at DESC")
    List<BlogPost> findAllAdmin();

    @Select("SELECT DISTINCT tags FROM blog_post WHERE tags IS NOT NULL AND tags <> '' AND visible = 1")
    List<String> findTags();

    @Select("SELECT COUNT(*) FROM blog_post WHERE visible = 1")
    int countVisible();

    @Insert("INSERT INTO blog_post (title, slug, excerpt, content, thumbnail, tags, author, visible) " +
            "VALUES (#{title}, #{slug}, #{excerpt}, #{content}, #{thumbnail}, #{tags}, #{author}, #{visible})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(BlogPost post);

    @Update("UPDATE blog_post SET title=#{title}, slug=#{slug}, excerpt=#{excerpt}, content=#{content}, thumbnail=#{thumbnail}, tags=#{tags}, author=#{author}, visible=#{visible} WHERE id=#{id}")
    int update(BlogPost post);

    @Update("UPDATE blog_post SET view_count = view_count + 1 WHERE id = #{id}")
    int increaseView(@Param("id") Long id);

    @Delete("DELETE FROM blog_post WHERE id = #{id}")
    int delete(@Param("id") Long id);
}
