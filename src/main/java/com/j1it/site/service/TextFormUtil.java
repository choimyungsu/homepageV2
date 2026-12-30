package com.j1it.site.service;

import java.util.List;
import java.util.Map;

/**
 * Converts stored JSON structures into the plain line-based text the admin textareas edit.
 * (Reverse direction lives in AdminController.parse* helpers.)
 */
public final class TextFormUtil {

    private TextFormUtil() {}

    public static String urlsToText(String json) {
        List<String> list = JsonUtil.parseStringList(json);
        return String.join("\n", list);
    }

    /** [{icon,title,desc}] -> "icon|title|desc" lines */
    public static String featuresToText(String json) {
        StringBuilder sb = new StringBuilder();
        List<Map<String, Object>> list = JsonUtil.parseList(json);
        for (Map<String, Object> m : list) {
            String icon = JsonUtil.str(m, "icon", "");
            icon = icon.replace("fa-solid ", "").replace("fa-regular ", "").trim();
            sb.append(icon).append('|')
              .append(JsonUtil.str(m, "title", "")).append('|')
              .append(JsonUtil.str(m, "desc", "")).append('\n');
        }
        return sb.toString().trim();
    }

    /** [{label,value}] -> "label|value" lines */
    public static String specsToText(String json) {
        StringBuilder sb = new StringBuilder();
        List<Map<String, Object>> list = JsonUtil.parseList(json);
        for (Map<String, Object> m : list) {
            sb.append(JsonUtil.str(m, "label", "")).append('|')
              .append(JsonUtil.str(m, "value", "")).append('\n');
        }
        return sb.toString().trim();
    }
}
