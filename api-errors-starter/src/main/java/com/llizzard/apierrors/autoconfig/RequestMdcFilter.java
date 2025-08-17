package com.llizzard.apierrors.autoconfig;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.MDC;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import java.util.Optional;
import java.util.UUID;

public class RequestMdcFilter extends OncePerRequestFilter {
    private final String requestIdHeader;
    public RequestMdcFilter(String requestIdHeader){ this.requestIdHeader = requestIdHeader; }

    @Override protected void doFilterInternal(HttpServletRequest req, jakarta.servlet.http.HttpServletResponse res, FilterChain chain)
            throws ServletException, IOException {
        String requestId = Optional.ofNullable(req.getHeader(requestIdHeader)).orElse(UUID.randomUUID().toString());
        MDC.put("requestId", requestId);
        MDC.put("httpMethod", req.getMethod());
        MDC.put("path", req.getRequestURI());
        MDC.put("clientIp", Optional.ofNullable(req.getHeader("X-Forwarded-For"))
                .orElseGet(() -> Optional.ofNullable(req.getRemoteAddr()).orElse("unknown")));
        try { chain.doFilter(req, res); } finally { MDC.clear(); }
    }
}
