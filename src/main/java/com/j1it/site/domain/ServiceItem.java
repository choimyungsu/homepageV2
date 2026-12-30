package com.j1it.site.domain;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ServiceItem {
    private Long id;
    private Long categoryId;
    private String title;
    private String slug;
    private String summary;
    private String content;
    private String thumbnail;
    private String gallery;      // JSON array
    private String features;     // JSON array [{icon,title,desc}]
    private String specs;        // JSON array [{label,value}]
    private String price;
    private String optionsText;
    private String buyUrl;
    private String buyLabel;
    private String brochureUrl;
    private boolean pdfInclude;
    private boolean visible;
    private int sortOrder;
    private int viewCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // joined
    private String categoryName;
    private String categorySlug;
}
