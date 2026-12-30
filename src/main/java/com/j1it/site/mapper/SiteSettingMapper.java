package com.j1it.site.mapper;

import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface SiteSettingMapper {

    @Select("SELECT setting_key, setting_value FROM site_setting")
    List<SettingRow> findAll();

    @Select("SELECT setting_value FROM site_setting WHERE setting_key = #{key}")
    String findValue(@Param("key") String key);

    @Insert("INSERT INTO site_setting (setting_key, setting_value) VALUES (#{key}, #{value}) " +
            "ON DUPLICATE KEY UPDATE setting_value = VALUES(setting_value)")
    int upsert(@Param("key") String key, @Param("value") String value);

    @Update("UPDATE site_setting SET setting_value = #{value} WHERE setting_key = #{key}")
    int update(@Param("key") String key, @Param("value") String value);

    class SettingRow {
        private String settingKey;
        private String settingValue;

        public String getSettingKey() { return settingKey; }
        public void setSettingKey(String settingKey) { this.settingKey = settingKey; }
        public String getSettingValue() { return settingValue; }
        public void setSettingValue(String settingValue) { this.settingValue = settingValue; }
    }
}
