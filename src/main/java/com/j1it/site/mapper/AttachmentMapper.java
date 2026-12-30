package com.j1it.site.mapper;

import com.j1it.site.domain.Attachment;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface AttachmentMapper {

    @Select("SELECT * FROM attachment WHERE target_type = #{targetType} AND target_id = #{targetId} ORDER BY id")
    List<Attachment> findByTarget(@Param("targetType") String targetType, @Param("targetId") Long targetId);

    @Select("SELECT * FROM attachment WHERE id = #{id}")
    Attachment findById(@Param("id") Long id);

    @Insert("INSERT INTO attachment (target_type, target_id, original_name, stored_name, content_type, file_size) " +
            "VALUES (#{targetType}, #{targetId}, #{originalName}, #{storedName}, #{contentType}, #{fileSize})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Attachment attachment);

    @Delete("DELETE FROM attachment WHERE id = #{id}")
    int delete(@Param("id") Long id);

    @Delete("DELETE FROM attachment WHERE target_type = #{targetType} AND target_id = #{targetId}")
    int deleteByTarget(@Param("targetType") String targetType, @Param("targetId") Long targetId);
}
