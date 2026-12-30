package com.j1it.site.domain;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Category {
    private Long id;
    private String name;
    private String slug;
    private String description;
    private int sortOrder;
    private boolean visible;
    private LocalDateTime createdAt;
    private int serviceCount;
}
