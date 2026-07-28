package com.ram.voixclient.security;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;

import java.util.Locale;

@Component
public class RateLimitKeyFactory {

    public String loginKey(HttpServletRequest request) {
        String email = request.getParameter("email");
        String normalizedEmail = email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
        return "login:" + remoteAddress(request) + ":" + normalizedEmail;
    }

    public String requestKey(HttpServletRequest request, String scope) {
        return scope + ":" + remoteAddress(request);
    }

    private String remoteAddress(HttpServletRequest request) {
        String address = request.getRemoteAddr();
        return address == null || address.isBlank() ? "unknown" : address;
    }
}
