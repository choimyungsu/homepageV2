package com.j1it.site.domain;

import lombok.Data;

@Data
public class CompanyHistory {
    private Long id;
    private String year;
    private String month;
    private String title;
    private String description;
    private int sortOrder;
}
