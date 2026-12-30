package com.j1it.site.domain;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class BlogPost {
    private Long id;
    private String title;
    private String slug;
    private String excerpt;
    private String content;
    private String thumbnail;
    private String tags;
    private String author;
    private int viewCount;
    private boolean visible;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
