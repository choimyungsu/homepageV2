package com.j1it.site.domain;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Inquiry {
    private Long id;
    private String name;
    private String contact;
    private String email;
    private String title;
    private String content;
    private String passwordHash;
    private boolean secret;
    private boolean answered;
    private String answer;
    private LocalDateTime answeredAt;
    private LocalDateTime createdAt;
}
