package org.polyfrost.chatting.translate;

import java.text.Normalizer;

/**
 * Cleans text that goes into or comes out of chat. This class has no Minecraft dependencies.
 *
 * Outgoing text is reduced to plain characters: translation services like to write « » “ ” — … and non-breaking spaces,
 * and chat filters (for example "AntiSpam: your message contains forbidden symbols") reject exactly those.
 */
public final class ChatText {

    private ChatText() {
    }

    /** Text that is about to be sent to a server: letters, digits and ordinary punctuation only. */
    public static String sanitizeOutgoing(String text, TranslationLanguage language) {
        if (text == null) return "";
        String s = unescapeHtml(text);
        s = Normalizer.normalize(s, Normalizer.Form.NFKC);       // full-width forms, ligatures, "…" -> "...", nbsp -> space
        StringBuilder out = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); ) {
            int cp = s.codePointAt(i);
            i += Character.charCount(cp);
            int mapped = plainPunctuation(cp);
            if (mapped == 0) continue;                              // dropped
            if (mapped > 0) {
                out.appendCodePoint(mapped);
                continue;
            }
            out.appendCodePoint(cp);
        }
        String result = collapseSpaces(out.toString());
        if (language == TranslationLanguage.RUSSIAN) {
            // many chat filters only allow а-я, which does not include ё
            result = result.replace('ё', 'е').replace('Ё', 'Е');
        } else if (language == TranslationLanguage.RUSSIAN_LATIN) {
            // this version exists for servers that only accept Latin letters: convert any Cyrillic, then keep plain ASCII
            result = asciiOnly(Translit.toLatin(result));
        }
        return result;
    }

    /** Text that was translated and will be shown in chat: no colour codes or invisible characters. */
    public static String sanitizeIncoming(String text) {
        if (text == null) return "";
        StringBuilder out = new StringBuilder(text.length());
        for (int i = 0; i < text.length(); ) {
            int cp = text.codePointAt(i);
            i += Character.charCount(cp);
            if (cp == '§') continue;
            int type = Character.getType(cp);
            if (type == Character.FORMAT || type == Character.CONTROL) {
                if (cp == '\n' || cp == '\t' || cp == '\r') out.append(' ');
                continue;
            }
            out.appendCodePoint(cp);
        }
        return collapseSpaces(out.toString());
    }

    /**
     * -1 = keep the character, 0 = drop it, anything else = replace it by that code point.
     */
    private static int plainPunctuation(int cp) {
        switch (cp) {
            case 0x201C: case 0x201D: case 0x201E: case 0x201F: case 0x00AB: case 0x00BB: case 0x2033:
                return '"';
            case 0x2018: case 0x2019: case 0x201A: case 0x201B: case 0x2039: case 0x203A: case 0x2032:
                return '\'';
            case 0x2010: case 0x2011: case 0x2012: case 0x2013: case 0x2014: case 0x2015: case 0x2212:
                return '-';
            case 0x2022: case 0x25CF: case 0x25AA: case 0x00B7:
                return '-';
            case 0x2044:
                return '/';
            case 0x00A7:                                            // § is chat colour syntax
                return 0;
            default:
                break;
        }
        if (cp == ' ') return -1;
        if (Character.isSpaceChar(cp) || Character.isWhitespace(cp)) return ' ';
        int type = Character.getType(cp);
        if (type == Character.CONTROL || type == Character.FORMAT || type == Character.SURROGATE
                || type == Character.PRIVATE_USE || type == Character.UNASSIGNED) {
            return 0;
        }
        if (cp >= 33 && cp <= 126) return -1;                       // ASCII punctuation, letters, digits
        if (Character.isLetterOrDigit(cp)) return -1;               // any script
        if (type == Character.NON_SPACING_MARK || type == Character.COMBINING_SPACING_MARK
                || type == Character.ENCLOSING_MARK) {
            return -1;                                              // accents and vowel signs
        }
        return 0;                                                   // symbols, emoji, other punctuation
    }

    private static String asciiOnly(String s) {
        String plain = Normalizer.normalize(s, Normalizer.Form.NFD).replaceAll("\\p{M}+", "");
        StringBuilder out = new StringBuilder(plain.length());
        for (int i = 0; i < plain.length(); i++) {
            char c = plain.charAt(i);
            if (c >= 32 && c <= 126) out.append(c);
        }
        return collapseSpaces(out.toString());
    }

    private static String collapseSpaces(String s) {
        return s.replaceAll(" {2,}", " ").trim();
    }

    private static String unescapeHtml(String s) {
        if (s.indexOf('&') < 0) return s;
        String r = s.replace("&quot;", "\"").replace("&#39;", "'").replace("&apos;", "'")
                .replace("&lt;", "<").replace("&gt;", ">").replace("&nbsp;", " ").replace("&amp;", "&");
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < r.length(); i++) {
            char c = r.charAt(i);
            if (c == '&' && i + 3 < r.length() && r.charAt(i + 1) == '#') {
                int end = r.indexOf(';', i);
                if (end > i && end - i <= 8) {
                    try {
                        int code = r.charAt(i + 2) == 'x' || r.charAt(i + 2) == 'X'
                                ? Integer.parseInt(r.substring(i + 3, end), 16)
                                : Integer.parseInt(r.substring(i + 2, end));
                        out.appendCodePoint(code);
                        i = end;
                        continue;
                    } catch (IllegalArgumentException ignored) {
                        // not a number: keep the text as it is
                    }
                }
            }
            out.append(c);
        }
        return out.toString();
    }
}
