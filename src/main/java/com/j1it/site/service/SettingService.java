package com.j1it.site.service;

import com.j1it.site.mapper.SiteSettingMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class SettingService {

    private final SiteSettingMapper mapper;

    /** All settings as an immutable-style map (cached per request by controller). */
    public Map<String, String> getAll() {
        Map<String, String> map = new LinkedHashMap<>();
        for (SiteSettingMapper.SettingRow row : mapper.findAll()) {
            map.put(row.getSettingKey(), row.getSettingValue() == null ? "" : row.getSettingValue());
        }
        return map;
    }

    public String get(String key, String def) {
        String v = mapper.findValue(key);
        return (v == null || v.isBlank()) ? def : v;
    }

    @Transactional
    public void saveAll(Map<String, String> values) {
        values.forEach(mapper::upsert);
    }
}
