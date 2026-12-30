package com.j1it.site.domain;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Attachment {
    private Long id;
    private String targetType;
    private Long targetId;
    private String originalName;
    private String storedName;
    private String contentType;
    private long fileSize;
    private LocalDateTime createdAt;
}
