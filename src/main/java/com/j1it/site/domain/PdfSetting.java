package com.j1it.site.domain;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class PdfSetting {
    private Long id;
    private String coverTitle;
    private String coverSubtitle;
    private String coverImage;
    private String primaryColor;
    private String accentColor;
    private boolean includeGreeting;
    private boolean includeHistory;
    private boolean includeServices;
    private boolean includeContact;
    private String footerText;
    private LocalDateTime updatedAt;
}
