package com.j1it.site.mapper;

import com.j1it.site.domain.PdfSetting;
import org.apache.ibatis.annotations.*;

@Mapper
public interface PdfSettingMapper {

    @Select("SELECT * FROM pdf_setting WHERE id = 1")
    PdfSetting find();

    @Insert("INSERT INTO pdf_setting (id, cover_title, cover_subtitle, cover_image, primary_color, accent_color, " +
            "include_greeting, include_history, include_services, include_contact, footer_text) " +
            "VALUES (1, #{coverTitle}, #{coverSubtitle}, #{coverImage}, #{primaryColor}, #{accentColor}, " +
            "#{includeGreeting}, #{includeHistory}, #{includeServices}, #{includeContact}, #{footerText}) " +
            "ON DUPLICATE KEY UPDATE cover_title=VALUES(cover_title), cover_subtitle=VALUES(cover_subtitle), cover_image=VALUES(cover_image), " +
            "primary_color=VALUES(primary_color), accent_color=VALUES(accent_color), include_greeting=VALUES(include_greeting), " +
            "include_history=VALUES(include_history), include_services=VALUES(include_services), include_contact=VALUES(include_contact), " +
            "footer_text=VALUES(footer_text)")
    int upsert(PdfSetting setting);
}
