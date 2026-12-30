package com.j1it.site.mapper;

import com.j1it.site.domain.CompanyHistory;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface CompanyHistoryMapper {

    @Select("SELECT * FROM company_history ORDER BY sort_order, id")
    List<CompanyHistory> findAll();

    @Select("SELECT * FROM company_history WHERE id = #{id}")
    CompanyHistory findById(@Param("id") Long id);

    @Insert("INSERT INTO company_history (year, month, title, description, sort_order) VALUES (#{year}, #{month}, #{title}, #{description}, #{sortOrder})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(CompanyHistory history);

    @Update("UPDATE company_history SET year=#{year}, month=#{month}, title=#{title}, description=#{description}, sort_order=#{sortOrder} WHERE id=#{id}")
    int update(CompanyHistory history);

    @Delete("DELETE FROM company_history WHERE id = #{id}")
    int delete(@Param("id") Long id);
}
