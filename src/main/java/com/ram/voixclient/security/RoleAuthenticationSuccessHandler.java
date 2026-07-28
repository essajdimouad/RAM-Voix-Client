package com.ram.voixclient.security;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class RoleAuthenticationSuccessHandler implements AuthenticationSuccessHandler {

    private final RateLimitService rateLimitService;
    private final RateLimitKeyFactory keyFactory;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {
        rateLimitService.reset(keyFactory.loginKey(request));
        String targetUrl = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch("ROLE_ADMIN"::equals)
                ? "/admin/dashboard"
                : "/client/dashboard";

        response.sendRedirect(targetUrl);
    }
}
