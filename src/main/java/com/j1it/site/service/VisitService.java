package com.j1it.site.service;

import com.j1it.site.mapper.VisitStatMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class VisitService {

    private final VisitStatMapper mapper;

    public void hit() {
        try { mapper.increaseToday(); } catch (Exception ignored) {}
    }

    public long total() { return mapper.totalHits(); }
    public int today() { return mapper.todayHits(); }
    public long week() { return mapper.weekHits(); }
}
