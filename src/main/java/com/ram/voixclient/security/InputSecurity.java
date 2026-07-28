package com.ram.voixclient.security;

import java.text.Normalizer;
import java.util.Locale;

public final class InputSecurity {

    private InputSecurity() {
    }

    public static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = rejectUnsafeControls(value).trim();
        return trimmed.isBlank() ? null : trimmed;
    }

    public static String requireText(String value, String fieldName, int maxLength) {
        String trimmed = trimToNull(value);
        if (trimmed == null) {
            throw new IllegalArgumentException(fieldName + " est obligatoire.");
        }
        if (trimmed.length() > maxLength) {
            throw new IllegalArgumentException(fieldName + " est trop long.");
        }
        return trimmed;
    }

    public static String normalizeEmail(String email) {
        String trimmed = requireText(email, "Email", 254);
        return trimmed.toLowerCase(Locale.ROOT);
    }

    public static Long requirePositiveId(Long id, String fieldName) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException(fieldName + " est invalide.");
        }
        return id;
    }

    public static String stripAccentsLower(String value) {
        String sansAccent = Normalizer.normalize(value == null ? "" : value, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        return sansAccent.toLowerCase(Locale.ROOT);
    }

    public static String safeForLog(String value) {
        if (value == null) {
            return "";
        }
        return value.replace('\r', '_').replace('\n', '_');
    }

    private static String rejectUnsafeControls(String value) {
        if (value.indexOf('\0') >= 0) {
            throw new IllegalArgumentException("Valeur invalide.");
        }
        return value;
    }
}
