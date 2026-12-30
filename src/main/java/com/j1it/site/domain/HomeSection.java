package com.j1it.site.domain;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class HomeSection {
    private Long id;
    private String code;
    private String name;
    private boolean visible;
    private int sortOrder;
    private String settings;   // JSON string
    private LocalDateTime updatedAt;
}
