package com.ram.voixclient.security;

import com.ram.voixclient.config.RateLimitProperties;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Duration;

@Component
@RequiredArgsConstructor
public class RateLimitFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(RateLimitFilter.class);
    private static final String LOGIN_RATE_LIMIT_MESSAGE =
            "Trop de tentatives de connexion ont été effectuées. Veuillez patienter avant de réessayer.";
    private static final String GENERIC_RATE_LIMIT_MESSAGE =
            "Trop de requêtes ont été effectuées. Veuillez patienter avant de réessayer.";

    private final RateLimitService rateLimitService;
    private final RateLimitKeyFactory keyFactory;
    private final RateLimitProperties properties;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        RateLimitProperties.Limit limit = limitFor(request);
        if (limit == null) {
            filterChain.doFilter(request, response);
            return;
        }

        String path = pathOf(request);
        String scope = scopeFor(path);
        String key = "/login".equals(path)
                ? keyFactory.loginKey(request)
                : keyFactory.requestKey(request, scope);

        RateLimitService.RateLimitResult result = "/login".equals(path)
                ? rateLimitService.check(key, limit.maxAttempts(), Duration.ofMinutes(limit.windowMinutes()))
                : rateLimitService.consume(key, limit.maxAttempts(), Duration.ofMinutes(limit.windowMinutes()));

        if (!result.allowed()) {
            long retryAfterSeconds = Math.max(1, result.retryAfterSeconds());
            response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
            response.setHeader(HttpHeaders.RETRY_AFTER, Long.toString(retryAfterSeconds));
            request.setAttribute("jakarta.servlet.error.status_code", HttpStatus.TOO_MANY_REQUESTS.value());
            request.setAttribute("retryAfterSeconds", retryAfterSeconds);
            request.setAttribute("rateLimitMessage", "/login".equals(path) ? LOGIN_RATE_LIMIT_MESSAGE : GENERIC_RATE_LIMIT_MESSAGE);
            log.warn("Rate limit blocked scope={}", scope);
            request.getRequestDispatcher("/error").forward(request, response);
            return;
        }

        filterChain.doFilter(request, response);
    }

    private RateLimitProperties.Limit limitFor(HttpServletRequest request) {
        if (!"POST".equalsIgnoreCase(request.getMethod())) {
            return null;
        }
        String path = pathOf(request);
        if ("/login".equals(path)) {
            return properties.login();
        }
        if ("/register".equals(path)) {
            return properties.registration();
        }
        if (path.startsWith("/admin/")) {
            return properties.admin();
        }
        if (path.startsWith("/client/")) {
            return properties.write();
        }
        return null;
    }

    private String scopeFor(String path) {
        if ("/register".equals(path)) {
            return "registration";
        }
        if (path.startsWith("/admin/")) {
            return "admin-write";
        }
        if (path.startsWith("/client/idees/vote")) {
            return "vote";
        }
        if (path.startsWith("/client/")) {
            return "client-write";
        }
        return "write";
    }

    private String pathOf(HttpServletRequest request) {
        String uri = request.getRequestURI();
        String contextPath = request.getContextPath();
        if (contextPath != null && !contextPath.isBlank() && uri.startsWith(contextPath)) {
            return uri.substring(contextPath.length());
        }
        return uri == null || uri.isBlank() ? request.getServletPath() : uri;
    }
}
