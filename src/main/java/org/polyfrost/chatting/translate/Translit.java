package org.polyfrost.chatting.translate;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Russian written with Latin letters ("privet kak dela", "4to ty delaesh"): detection and conversion back to
 * Cyrillic, so it can be translated. This class has no Minecraft dependencies.
 */
public final class Translit {

    // common Russian words, spelled in Cyrillic; a message needs at least one of them to count as romanized Russian.
    // Words that are also ordinary English words ("net", "da", "to", "ty") are left out on purpose.
    private static final Set<String> MARKERS = new HashSet<>(Arrays.asList(
            "привет", "приветик", "здарова", "здорово", "здравствуй", "здравствуйте", "спасибо", "пожалуйста", "давай", "давайте",
            "нормально", "хорошо", "плохо", "что", "чо", "это", "почему", "тебя", "меня", "тебе", "мне", "тут", "там",
            "ребята", "ребят", "пацаны", "братан", "брат", "друг", "друзья", "игра", "играть", "играем", "заходи", "заходите",
            "кто", "где", "когда", "сегодня", "завтра", "вчера", "сейчас", "потом", "очень", "можно", "нужно", "хочу", "хочешь",
            "есть", "нету", "нет", "блять", "блят", "бля", "сука", "пидор", "нахуй", "нахуя", "пиздец", "ебать", "мудак", "лох",
            "иди", "идите", "стой", "помоги", "помогите", "продам", "куплю", "обмен", "кикни", "забань", "привате", "приват",
            "ку", "ща", "щас", "ладно", "понял", "понятно", "извини", "прости", "пока", "удачи", "молодец", "красава"));

    // markers that are only trusted when they come together with another marker (they look like English or other words)
    private static final Set<String> WEAK = new HashSet<>(Arrays.asList("как", "нет", "это", "есть", "там", "тут", "пока", "брат", "друг", "игра", "лох", "ку", "бля", "дела", "мне", "иди"));

    // ambiguous short words that are only converted once the message is known to be romanized Russian
    private static final Map<String, String> FORCE = new HashMap<>();

    static {
        FORCE.put("ya", "я");
        FORCE.put("ty", "ты");
        FORCE.put("ne", "не");
        FORCE.put("da", "да");
        FORCE.put("net", "нет");
        FORCE.put("nu", "ну");
        normalizeSets();
    }

    private Translit() {
    }

    /** Converts standard Russian Cyrillic text to readable Latin transliteration (e.g. "Привет" -> "Privet"). */
    public static String toLatin(String text) {
        if (text == null || text.isEmpty()) return text == null ? "" : text;
        StringBuilder out = new StringBuilder(text.length() * 2);
        for (int i = 0; i < text.length(); i++) {
            char original = text.charAt(i);
            boolean upper = Character.isUpperCase(original);
            char c = Character.toLowerCase(original);
            String latin;
            switch (c) {
                case 'а': latin = "a"; break;
                case 'б': latin = "b"; break;
                case 'в': latin = "v"; break;
                case 'г': latin = "g"; break;
                case 'д': latin = "d"; break;
                case 'е': latin = "e"; break;
                case 'ё': latin = "yo"; break;
                case 'ж': latin = "zh"; break;
                case 'з': latin = "z"; break;
                case 'и': latin = "i"; break;
                case 'й': latin = "y"; break;
                case 'к': latin = "k"; break;
                case 'л': latin = "l"; break;
                case 'м': latin = "m"; break;
                case 'н': latin = "n"; break;
                case 'о': latin = "o"; break;
                case 'п': latin = "p"; break;
                case 'р': latin = "r"; break;
                case 'с': latin = "s"; break;
                case 'т': latin = "t"; break;
                case 'у': latin = "u"; break;
                case 'ф': latin = "f"; break;
                case 'х': latin = "kh"; break;
                case 'ц': latin = "ts"; break;
                case 'ч': latin = "ch"; break;
                case 'ш': latin = "sh"; break;
                case 'щ': latin = "shch"; break;
                case 'ъ': latin = ""; break;
                case 'ы': latin = "y"; break;
                case 'ь': latin = "'"; break;
                case 'э': latin = "e"; break;
                case 'ю': latin = "yu"; break;
                case 'я': latin = "ya"; break;
                default:
                    out.append(original);
                    continue;
            }
            if (upper && !latin.isEmpty()) {
                out.append(Character.toUpperCase(latin.charAt(0)));
                if (latin.length() > 1) out.append(latin.substring(1));
            } else {
                out.append(latin);
            }
        }
        return out.toString();
    }

    private static void normalizeSets() {
        Set<String> strong = new HashSet<>();
        for (String m : MARKERS) strong.add(norm(m));
        MARKERS.clear();
        MARKERS.addAll(strong);
        Set<String> weak = new HashSet<>();
        for (String m : WEAK) weak.add(norm(m));
        WEAK.clear();
        WEAK.addAll(weak);
    }

    private static String norm(String s) {
        return s.replace("ь", "").replace("ъ", "").replace('ё', 'е');
    }

    /** True when the text contains Russian words written in Latin letters. */
    public static boolean looksRomanizedRussian(String text) {
        String[] tokens = text.toLowerCase(Locale.ROOT).split("[^\\p{L}\\p{N}']+");
        int strong = 0;
        Set<String> weakSeen = new HashSet<>();
        for (String token : tokens) {
            if (token.isEmpty() || !isLatinToken(token) || LanguageGuess.isEnglishWord(token)) continue;
            String cyrillic = norm(convertToken(token));
            if (WEAK.contains(cyrillic)) weakSeen.add(cyrillic);
            else if (MARKERS.contains(cyrillic)) strong++;
        }
        return strong >= 1 || weakSeen.size() >= 2;
    }

    /** Converts the Latin-letter words of a message to Cyrillic; English words and non-Latin text stay as they are. */
    public static String toCyrillic(String text) {
        StringBuilder out = new StringBuilder();
        StringBuilder token = new StringBuilder();
        for (int i = 0; i <= text.length(); i++) {
            char c = i < text.length() ? text.charAt(i) : ' ';
            if (Character.isLetterOrDigit(c) || c == '\'' || c == '`') {
                token.append(c);
            } else {
                if (token.length() > 0) {
                    out.append(convertWord(token.toString()));
                    token.setLength(0);
                }
                if (i < text.length()) out.append(c);
            }
        }
        return out.toString();
    }

    private static boolean isLatinToken(String token) {
        boolean letter = false;
        for (int i = 0; i < token.length(); i++) {
            char c = token.charAt(i);
            if (Character.isLetter(c)) {
                if (c > 127) return false;
                letter = true;
            }
        }
        return letter;
    }

    private static String convertWord(String word) {
        String lower = word.toLowerCase(Locale.ROOT);
        String forced = FORCE.get(lower);
        if (forced != null) return forced;
        if (!isLatinToken(lower) || LanguageGuess.isEnglishWord(lower)) return word;
        boolean hasLetter = false;
        for (int i = 0; i < lower.length(); i++) if (Character.isLetter(lower.charAt(i))) hasLetter = true;
        return hasLetter ? convertToken(lower) : word;
    }

    // one lower-case token to Cyrillic. Digits inside a word stand for letters: 4 = ч, 6 = ь, 3 = з, 0 = о, 1 = и.
    static String convertToken(String t) {
        String s = digitsToLetters(t);
        StringBuilder out = new StringBuilder();
        int n = s.length();
        for (int i = 0; i < n; ) {
            char c = s.charAt(i);
            char next = i + 1 < n ? s.charAt(i + 1) : 0;
            char next2 = i + 2 < n ? s.charAt(i + 2) : 0;
            if (c == 's' && next == 'h' && next2 == 'c' && i + 3 < n && s.charAt(i + 3) == 'h') { out.append('щ'); i += 4; continue; }
            if (c == 's' && next == 'c' && next2 == 'h') { out.append('щ'); i += 3; continue; }
            if (c == 's' && next == 'h') { out.append('ш'); i += 2; continue; }
            if (c == 'c' && next == 'h') { out.append('ч'); i += 2; continue; }
            if (c == 'z' && next == 'h') { out.append('ж'); i += 2; continue; }
            if (c == 'k' && next == 'h') { out.append('х'); i += 2; continue; }
            if (c == 't' && next == 's') { out.append('ц'); i += 2; continue; }
            if (c == 'y' && next == 'o') { out.append('ё'); i += 2; continue; }
            if (c == 'y' && next == 'u') { out.append('ю'); i += 2; continue; }
            if (c == 'j' && next == 'u') { out.append('ю'); i += 2; continue; }
            if (c == 'y' && next == 'a') { out.append('я'); i += 2; continue; }
            if (c == 'j' && next == 'a') { out.append('я'); i += 2; continue; }
            if (c == 'y' && next == 'e') { out.append('е'); i += 2; continue; }
            boolean afterVowel = out.length() > 0 && isCyrillicVowel(out.charAt(out.length() - 1));
            boolean atEnd = i == n - 1;
            if (c == 'y') { out.append(afterVowel ? 'й' : 'ы'); i++; continue; }
            if (c == 'i' && atEnd && afterVowel) { out.append('й'); i++; continue; }
            out.append(single(c));
            i++;
        }
        return out.toString();
    }

    private static String digitsToLetters(String t) {
        boolean hasLetter = false;
        for (int i = 0; i < t.length(); i++) if (Character.isLetter(t.charAt(i))) hasLetter = true;
        if (!hasLetter) return t;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < t.length(); i++) {
            char c = t.charAt(i);
            switch (c) {
                case '4': sb.append("ch"); break;
                case '6': sb.append('`'); break;
                case '3': sb.append('z'); break;
                case '0': sb.append('o'); break;
                case '1': sb.append('i'); break;
                default: sb.append(c);
            }
        }
        return sb.toString();
    }

    private static boolean isCyrillicVowel(char c) {
        return "аеёиоуыэюя".indexOf(c) >= 0;
    }

    private static char single(char c) {
        switch (c) {
            case 'a': return 'а'; case 'b': return 'б'; case 'v': return 'в'; case 'w': return 'в'; case 'g': return 'г';
            case 'd': return 'д'; case 'e': return 'е'; case 'z': return 'з'; case 'i': return 'и'; case 'j': return 'й';
            case 'k': return 'к'; case 'l': return 'л'; case 'm': return 'м'; case 'n': return 'н'; case 'o': return 'о';
            case 'p': return 'п'; case 'r': return 'р'; case 's': return 'с'; case 't': return 'т'; case 'u': return 'у';
            case 'f': return 'ф'; case 'h': return 'х'; case 'c': return 'к'; case 'x': return 'х'; case 'q': return 'к';
            case '\'': case '`': return 'ь';
            default: return c;
        }
    }
}
