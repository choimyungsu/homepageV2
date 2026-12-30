package com.j1it.site.config;

import com.j1it.site.service.VisitService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Counts one visit per session for public HTML pages (excluding static/admin/api).
 */
@Component
@RequiredArgsConstructor
public class VisitInterceptor implements HandlerInterceptor {

    private final VisitService visitService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String uri = request.getRequestURI();
        if (uri.startsWith("/admin") || uri.startsWith("/uploads") || uri.startsWith("/css")
                || uri.startsWith("/js") || uri.startsWith("/img") || uri.startsWith("/fonts")
                || uri.startsWith("/api") || uri.startsWith("/error")) {
            return true;
        }
        String method = request.getMethod();
        if (!"GET".equalsIgnoreCase(method)) return true;
        String accept = request.getHeader("Accept");
        if (accept != null && accept.contains("text/html")) {
            Object seen = request.getSession(true).getAttribute("visited");
            if (seen == null) {
                request.getSession().setAttribute("visited", Boolean.TRUE);
                visitService.hit();
            }
        }
        return true;
    }
}
