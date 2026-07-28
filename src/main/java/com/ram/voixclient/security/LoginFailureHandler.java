package com.ram.voixclient.security;

import com.ram.voixclient.config.RateLimitProperties;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.Duration;

@Component
@RequiredArgsConstructor
public class LoginFailureHandler implements AuthenticationFailureHandler {

    private static final Logger log = LoggerFactory.getLogger(LoginFailureHandler.class);

    private final RateLimitService rateLimitService;
    private final RateLimitKeyFactory keyFactory;
    private final RateLimitProperties properties;

    @Override
    public void onAuthenticationFailure(HttpServletRequest request,
                                        HttpServletResponse response,
                                        AuthenticationException exception) throws IOException, ServletException {
        if (exception instanceof DisabledException) {
            log.warn("Login rejected for disabled account");
            request.setAttribute("accessDeniedMessage", "Votre compte est désactivé. Veuillez contacter l'administrateur.");
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        RateLimitProperties.Limit limit = properties.login();
        rateLimitService.consume(keyFactory.loginKey(request), limit.maxAttempts(), Duration.ofMinutes(limit.windowMinutes()));
        log.warn("Login failure");
        response.sendRedirect("/login?error");
    }
}
