package com.railcare.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * 接口文档访问控制。
 * 生产环境（knife4j.enable=false）直接返回 404，避免 /doc.html 页面外壳对公网可见；
 * 演示环境（application-demo.yml）开放，供答辩对照接口。
 */
@Component
public class DocAccessFilter extends OncePerRequestFilter {

    @Value("${knife4j.enable:false}")
    private boolean docEnabled;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        if (!docEnabled && isDocPath(request.getRequestURI())) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        filterChain.doFilter(request, response);
    }

    private boolean isDocPath(String uri) {
        return "/doc.html".equals(uri)
                || uri.startsWith("/v3/api-docs")
                || uri.startsWith("/swagger-ui");
    }
}
