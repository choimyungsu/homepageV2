package com.j1it.site.mapper;

import com.j1it.site.domain.Inquiry;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface InquiryMapper {

    @Select("<script>" +
            "SELECT id, name, contact, email, title, is_secret AS secret, answered, created_at " +
            "FROM inquiry WHERE 1=1 " +
            "<if test='keyword != null and keyword != \"\"'> AND (title LIKE CONCAT('%', #{keyword}, '%') OR name LIKE CONCAT('%', #{keyword}, '%')) </if>" +
            "<if test='answered != null'> AND answered = #{answered} </if>" +
            "ORDER BY created_at DESC LIMIT #{limit} OFFSET #{offset}" +
            "</script>")
    List<Inquiry> search(@Param("keyword") String keyword, @Param("answered") Boolean answered,
                         @Param("limit") int limit, @Param("offset") int offset);

    @Select("<script>" +
            "SELECT COUNT(*) FROM inquiry WHERE 1=1 " +
            "<if test='keyword != null and keyword != \"\"'> AND (title LIKE CONCAT('%', #{keyword}, '%') OR name LIKE CONCAT('%', #{keyword}, '%')) </if>" +
            "<if test='answered != null'> AND answered = #{answered} </if>" +
            "</script>")
    int countSearch(@Param("keyword") String keyword, @Param("answered") Boolean answered);

    @Select("SELECT id, name, contact, email, title, content, password_hash, " +
            "is_secret AS secret, answered, answer, answered_at, created_at " +
            "FROM inquiry WHERE id = #{id}")
    Inquiry findById(@Param("id") Long id);

    @Insert("INSERT INTO inquiry (name, contact, email, title, content, password_hash, is_secret, answered) " +
            "VALUES (#{name}, #{contact}, #{email}, #{title}, #{content}, #{passwordHash}, #{secret}, #{answered})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Inquiry inquiry);

    @Update("UPDATE inquiry SET answered = #{answered}, answer = #{answer}, answered_at = NOW() WHERE id = #{id}")
    int saveAnswer(@Param("id") Long id, @Param("answered") boolean answered, @Param("answer") String answer);

    @Delete("DELETE FROM inquiry WHERE id = #{id}")
    int delete(@Param("id") Long id);

    @Select("SELECT COUNT(*) FROM inquiry WHERE answered = 0")
    int countUnanswered();

    @Select("SELECT COUNT(*) FROM inquiry")
    int countAll();

    @Select("SELECT * FROM inquiry WHERE answered = 0 ORDER BY created_at DESC LIMIT #{limit}")
    List<Inquiry> findUnanswered(@Param("limit") int limit);
}
