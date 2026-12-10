package org.polyfrost.chatting.translate;

import java.util.Locale;

/**
 * Languages offered in the "Translation" config category.
 * The order MUST match the options of the "Target Language" dropdown in ChattingConfig.
 */
public enum TranslationLanguage {
    ENGLISH("English", "en", "en"),
    CHINESE_SIMPLIFIED("Chinese (Simplified)", "zh-CN", "zh_cn"),
    CHINESE_TRADITIONAL("Chinese (Traditional)", "zh-TW", "zh_tw"),
    SPANISH("Spanish", "es", "es"),
    HINDI("Hindi", "hi", "hi"),
    ARABIC("Arabic", "ar", "ar"),
    PORTUGUESE("Portuguese", "pt", "pt"),
    BENGALI("Bengali", "bn", "bn"),
    RUSSIAN("Russian (ST)", "ru", "ru"),
    // Russian written with Latin letters, for servers that only accept Latin: translated as Russian, then transliterated
    RUSSIAN_LATIN("Russian (LT)", "ru", "ru_latn"),
    JAPANESE("Japanese", "ja", "ja"),
    GERMAN("German", "de", "de"),
    FRENCH("French", "fr", "fr"),
    KOREAN("Korean", "ko", "ko"),
    TURKISH("Turkish", "tr", "tr"),
    ITALIAN("Italian", "it", "it"),
    VIETNAMESE("Vietnamese", "vi", "vi"),
    POLISH("Polish", "pl", "pl"),
    UKRAINIAN("Ukrainian", "uk", "uk"),
    DUTCH("Dutch", "nl", "nl"),
    INDONESIAN("Indonesian", "id", "id"),
    THAI("Thai", "th", "th"),
    PERSIAN("Persian", "fa", "fa"),
    URDU("Urdu", "ur", "ur"),
    NEPALI("Nepali", "ne", "ne"),
    SWEDISH("Swedish", "sv", "sv"),
    GREEK("Greek", "el", "el"),
    CZECH("Czech", "cs", "cs"),
    ROMANIAN("Romanian", "ro", "ro"),
    HEBREW("Hebrew", "iw", "he");

    public final String display;
    /** Language code understood by the translation service. */
    public final String code;
    /** Prefix of Minecraft's own language code, e.g. "ru" for "ru_ru". */
    public final String mcPrefix;

    TranslationLanguage(String display, String code, String mcPrefix) {
        this.display = display;
        this.code = code;
        this.mcPrefix = mcPrefix;
    }

    /** Short form used in chat and menus, e.g. "RU", "ES", "ZH". */
    public String shortName() {
        return shortOf(code);
    }

    /** Menu label with the short form in brackets, e.g. "Spanish (ES)". */
    public String label() {
        if (this == RUSSIAN || this == RUSSIAN_LATIN) return display;   // "(ST)" standard Cyrillic, "(LT)" Latin letters
        return display.replace(" (", " ").replace(")", "") + " (" + shortName() + ")";
    }

    /** Short form for any language code, including ones reported by the translation service, e.g. "zh-CN" -> "ZH". */
    public static String shortOf(String code) {
        if (code == null || code.isEmpty()) return "??";
        String lower = code.toLowerCase(Locale.ROOT);
        if (lower.equals("zh-cn") || lower.equals("zh")) return "ZH";
        if (lower.equals("zh-tw")) return "ZH-TW";
        if (lower.equals("iw")) return "HE";
        int dash = lower.indexOf('-');
        return (dash < 0 ? lower : lower.substring(0, dash)).toUpperCase(Locale.ROOT);
    }

    /** Resolves Minecraft's language code ("en_US", "ru_RU", "zh_CN"...) to a language; English if unknown. */
    public static TranslationLanguage fromMinecraft(String mcCode) {
        if (mcCode == null) return ENGLISH;
        String c = mcCode.trim().toLowerCase(Locale.ROOT);
        for (TranslationLanguage l : values()) {
            if (l.mcPrefix.equals(c)) return l;
        }
        int us = c.indexOf('_');
        String base = us < 0 ? c : c.substring(0, us);
        for (TranslationLanguage l : values()) {
            if (l.mcPrefix.equals(base)) return l;
        }
        return ENGLISH;
    }

    /** Readable name for a detected-language code such as "ru" or "zh-CN". */
    public static String nameOf(String code) {
        if (code == null || code.isEmpty()) return "Unknown";
        String lower = code.toLowerCase(Locale.ROOT);
        for (TranslationLanguage l : values()) {
            if (l == RUSSIAN_LATIN) continue;
            if (l.code.toLowerCase(Locale.ROOT).equals(lower)) return l == RUSSIAN ? "Russian" : l.display;
        }
        String base = lower.contains("-") ? lower.substring(0, lower.indexOf('-')) : lower;
        for (TranslationLanguage l : values()) {
            if (l == RUSSIAN_LATIN) continue;
            String lb = l.code.toLowerCase(Locale.ROOT);
            if (lb.contains("-")) lb = lb.substring(0, lb.indexOf('-'));
            if (lb.equals(base)) return l == RUSSIAN ? "Russian" : l.display;
        }
        return code.toUpperCase(Locale.ROOT);
    }
}
