package com.j1it.site.domain;

import lombok.Data;

@Data
public class NavMenu {
    private Long id;
    private String code;
    private String label;
    private String url;
    private boolean visible;
    private int sortOrder;
}
