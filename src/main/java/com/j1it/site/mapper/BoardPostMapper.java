package com.j1it.site.mapper;

import com.j1it.site.domain.BoardPost;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface BoardPostMapper {

    @Select("<script>" +
            "SELECT * FROM board_post WHERE visible = 1 " +
            "<if test='boardType != null and boardType != \"\"'> AND board_type = #{boardType} </if>" +
            "<if test='keyword != null and keyword != \"\"'> AND (title LIKE CONCAT('%', #{keyword}, '%') OR content LIKE CONCAT('%', #{keyword}, '%')) </if>" +
            "ORDER BY pinned DESC, created_at DESC LIMIT #{limit} OFFSET #{offset}" +
            "</script>")
    List<BoardPost> search(@Param("boardType") String boardType, @Param("keyword") String keyword,
                           @Param("limit") int limit, @Param("offset") int offset);

    @Select("<script>" +
            "SELECT COUNT(*) FROM board_post WHERE visible = 1 " +
            "<if test='boardType != null and boardType != \"\"'> AND board_type = #{boardType} </if>" +
            "<if test='keyword != null and keyword != \"\"'> AND (title LIKE CONCAT('%', #{keyword}, '%') OR content LIKE CONCAT('%', #{keyword}, '%')) </if>" +
            "</script>")
    int countSearch(@Param("boardType") String boardType, @Param("keyword") String keyword);

    @Select("SELECT * FROM board_post WHERE id = #{id} AND visible = 1")
    BoardPost findById(@Param("id") Long id);

    @Select("SELECT * FROM board_post WHERE id = #{id}")
    BoardPost findByIdAdmin(@Param("id") Long id);

    @Select("SELECT * FROM board_post ORDER BY created_at DESC LIMIT #{limit}")
    List<BoardPost> findRecent(@Param("limit") int limit);

    @Insert("INSERT INTO board_post (board_type, title, content, author, pinned, visible) " +
            "VALUES (#{boardType}, #{title}, #{content}, #{author}, #{pinned}, #{visible})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(BoardPost post);

    @Update("UPDATE board_post SET board_type=#{boardType}, title=#{title}, content=#{content}, author=#{author}, pinned=#{pinned}, visible=#{visible} WHERE id=#{id}")
    int update(BoardPost post);

    @Update("UPDATE board_post SET view_count = view_count + 1 WHERE id = #{id}")
    int increaseView(@Param("id") Long id);

    @Delete("DELETE FROM board_post WHERE id = #{id}")
    int delete(@Param("id") Long id);
}
