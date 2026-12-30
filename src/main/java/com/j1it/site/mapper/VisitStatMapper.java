package com.j1it.site.mapper;

import org.apache.ibatis.annotations.*;

@Mapper
public interface VisitStatMapper {

    @Insert("INSERT INTO visit_stat (visit_date, hit_count) VALUES (CURRENT_DATE, 1) " +
            "ON DUPLICATE KEY UPDATE hit_count = hit_count + 1")
    int increaseToday();

    @Select("SELECT COALESCE(SUM(hit_count), 0) FROM visit_stat")
    long totalHits();

    @Select("SELECT COALESCE(hit_count, 0) FROM visit_stat WHERE visit_date = CURRENT_DATE")
    int todayHits();

    @Select("SELECT COALESCE(SUM(hit_count), 0) FROM visit_stat WHERE visit_date >= DATE_SUB(CURRENT_DATE, INTERVAL 6 DAY)")
    long weekHits();
}
