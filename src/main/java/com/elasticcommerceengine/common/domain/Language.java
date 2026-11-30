package com.elasticcommerceengine.common.domain;

import java.util.Locale;

/**
 * Languages the engine supports for synonyms, search analysis and localized messages.
 */
public enum Language {
    EN, FR;

    /**
     * Parses a language code such as {@code en} or {@code fr}. A blank code selects {@link #EN}.
     */
    public static Language fromCode(String code) {
        if (code == null || code.isBlank()) {
            return EN;
        }
        return switch (code.strip().toLowerCase(Locale.ROOT)) {
            case "en" -> EN;
            case "fr" -> FR;
            default -> throw new UnsupportedLanguageException(code.strip());
        };
    }

    /**
     * Maps a locale to a supported language, falling back to {@link #EN} for anything else.
     */
    public static Language fromLocale(Locale locale) {
        return locale != null && Locale.FRENCH.getLanguage().equals(locale.getLanguage()) ? FR : EN;
    }

    public String code() {
        return name().toLowerCase(Locale.ROOT);
    }
}
