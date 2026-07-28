package com.ram.voixclient.controller;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
public class AppErrorController implements ErrorController {

    private static final String DEFAULT_RATE_LIMIT_MESSAGE =
            "Vous avez effectué trop de tentatives. Pour des raisons de sécurité, votre accès est temporairement bloqué.";
    private static final String DEFAULT_FORBIDDEN_MESSAGE =
            "Vous n'avez pas accès à cette ressource.";

    @RequestMapping("/error")
    public String handleError(HttpServletRequest request, HttpServletResponse response, Model model) {
        int status = statusCode(request);
        response.setStatus(status);
        if (status == HttpStatus.TOO_MANY_REQUESTS.value()) {
            model.addAttribute("rateLimitMessage", safeMessage(request.getAttribute("rateLimitMessage")));
            Long retryAfterSeconds = safeRetryAfterSeconds(request.getAttribute("retryAfterSeconds"));
            if (retryAfterSeconds != null) {
                model.addAttribute("retryAfterSeconds", retryAfterSeconds);
            }
            return "error/429";
        }
        if (status == HttpStatus.FORBIDDEN.value()) {
            model.addAttribute("accessDeniedMessage", safeForbiddenMessage(request.getAttribute("accessDeniedMessage")));
            return "error/403";
        }
        if (status == HttpStatus.NOT_FOUND.value()) {
            return "error/404";
        }
        if (status == HttpStatus.BAD_REQUEST.value()) {
            return "error/400";
        }
        return "error/500";
    }

    private int statusCode(HttpServletRequest request) {
        Object status = request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);
        if (status instanceof Number number) {
            return number.intValue();
        }
        if (status instanceof String value) {
            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException ignored) {
                return HttpStatus.INTERNAL_SERVER_ERROR.value();
            }
        }
        return HttpStatus.INTERNAL_SERVER_ERROR.value();
    }

    private String safeMessage(Object value) {
        if (value instanceof String message && !message.isBlank()) {
            return message;
        }
        return DEFAULT_RATE_LIMIT_MESSAGE;
    }

    private String safeForbiddenMessage(Object value) {
        if (value instanceof String message && !message.isBlank()) {
            return message;
        }
        return DEFAULT_FORBIDDEN_MESSAGE;
    }

    private Long safeRetryAfterSeconds(Object value) {
        Long seconds = null;
        if (value instanceof Number number) {
            seconds = number.longValue();
        } else if (value instanceof String text) {
            try {
                seconds = Long.parseLong(text);
            } catch (NumberFormatException ignored) {
                return null;
            }
        }
        return seconds != null && seconds > 0 ? seconds : null;
    }
}
