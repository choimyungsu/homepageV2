package com.j1it.site.domain;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class BoardPost {
    private Long id;
    private String boardType;
    private String title;
    private String content;
    private String author;
    private boolean pinned;
    private int viewCount;
    private boolean visible;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
