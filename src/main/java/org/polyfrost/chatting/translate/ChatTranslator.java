package org.polyfrost.chatting.translate;

import net.fabricmc.loader.api.FabricLoader;
import org.polyfrost.chatting.config.ChattingConfig;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Translates chat text off the render thread and hands finished results back through a queue
 * that the client thread drains once per tick. This class has no Minecraft dependencies.
 *
 * Backend: Google Translate's public "gtx" endpoint (no API key). It is unofficial and may be
 * rate limited or change; replace {@link #fetch} to use another provider.
 */
public final class ChatTranslator {

    public static final class Result {
        public final String original;
        public final String translated;
        public final String sourceLang;
        // true when the text was already in the target language
        public final boolean same;

        Result(String original, String translated, String sourceLang, boolean same) {
            this.original = original;
            this.translated = translated;
            this.sourceLang = sourceLang;
            this.same = same;
        }
    }

    /** Receives the outcome on the client thread: either a result or an error message. */
    public interface Callback {
        void done(Result result, String error);
    }

    private static final class Ready {
        final Result result;
        final String error;
        final Callback callback;

        Ready(Result result, String error, Callback callback) {
            this.result = result;
            this.error = error;
            this.callback = callback;
        }
    }

    /** True while our own translation line is being added to chat, so auto-translate ignores it. */
    public static volatile boolean emitting = false;

    private static final int MAX_IN_FLIGHT = 8;
    private static final int MAX_LENGTH = 1500;

    private static final ExecutorService POOL = Executors.newFixedThreadPool(2, r -> {
        Thread t = new Thread(r, "Chatting-Translator");
        t.setDaemon(true);
        return t;
    });
    private static final ConcurrentLinkedQueue<Ready> READY = new ConcurrentLinkedQueue<>();
    private static final AtomicInteger IN_FLIGHT = new AtomicInteger();

    private static final Map<String, Result> CACHE = Collections.synchronizedMap(
            new LinkedHashMap<String, Result>(64, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, Result> eldest) {
                    return size() > 300;
                }
            });

    private static final Set<String> ENGLISH_WORDS = new HashSet<>(Arrays.asList(
            "the", "is", "and", "you", "to", "it", "of", "in", "that", "for", "on", "are", "with", "this",
            "my", "your", "i", "im", "its", "we", "they", "what", "who", "how", "why", "when", "where",
            "have", "will", "not", "yes", "gg", "lol", "ez", "wp", "ty", "thx", "pls", "plz", "hello",
            "nice", "good", "bad", "just", "can", "was", "were", "but", "so", "if", "at", "get", "got",
            "play", "game", "join", "me", "he", "she", "do", "does", "did", "be"));

    private ChatTranslator() {
    }

    // ---- target language --------------------------------------------------------------

    private static volatile String cachedLang = "en_US";
    private static volatile long cachedStamp = Long.MIN_VALUE;

    /** The language to translate into, from the config (or Minecraft's language setting). */
    public static TranslationLanguage targetLanguage() {
        ChattingConfig cfg = ChattingConfig.INSTANCE;
        if (cfg.getTranslateMatchGame()) return TranslationLanguage.fromMinecraft(gameLanguageCode());
        TranslationLanguage[] all = TranslationLanguage.values();
        int i = cfg.getTranslateTarget();
        return i >= 0 && i < all.length ? all[i] : TranslationLanguage.ENGLISH;
    }

    /** The language typed messages are translated into (the "My Message Language" setting). */
    public static TranslationLanguage outgoingLanguage() {
        TranslationLanguage[] all = TranslationLanguage.values();
        int i = ChattingConfig.INSTANCE.getOutgoingLanguage();
        return i >= 0 && i < all.length ? all[i] : TranslationLanguage.ENGLISH;
    }

    /** Reads "lang:xx_XX" from options.txt (Minecraft saves it whenever the language changes). */
    private static String gameLanguageCode() {
        try {
            Path file = FabricLoader.getInstance().getGameDir().resolve("options.txt");
            if (!Files.isRegularFile(file)) return cachedLang;
            long stamp = Files.getLastModifiedTime(file).toMillis();
            if (stamp == cachedStamp) return cachedLang;
            for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
                if (line.startsWith("lang:")) {
                    cachedLang = line.substring(5).trim();
                    break;
                }
            }
            cachedStamp = stamp;
        } catch (Throwable ignored) {
            // keep the previous value
        }
        return cachedLang;
    }

    // ---- public API -------------------------------------------------------------------

    /**
     * Queue a translation that prints its result as a chat line. With {@code silent} (auto-translate),
     * nothing is printed when the message is already in the target language or the request fails.
     */
    public static void translateAsync(String rawMessage, TranslationLanguage target, boolean silent) {
        submit(rawMessage, target, silent, null);
    }

    /** Queue a translation and hand the outcome to {@code callback} on the client thread. */
    public static void translate(String rawText, TranslationLanguage target, Callback callback) {
        submit(rawText, target, false, callback);
    }

    private static void submit(String raw, TranslationLanguage target, boolean silent, Callback callback) {
        final String text = clean(raw);
        if (text.isEmpty()) {
            if (callback != null) READY.add(new Ready(null, "There is nothing to translate.", callback));
            return;
        }
        if (silent && !worthTranslating(text, target)) return;
        if (IN_FLIGHT.get() >= MAX_IN_FLIGHT) { // don't pile up when a server spams chat
            if (callback != null) READY.add(new Ready(null, "Too many translations at once, try again in a moment.", callback));
            return;
        }

        IN_FLIGHT.incrementAndGet();
        POOL.execute(() -> {
            try {
                String key = target.code + "|" + text;
                Result res = CACHE.get(key);
                if (res == null) {
                    res = fetch(text, target.code);
                    CACHE.put(key, res);
                }
                boolean same = base(res.sourceLang).equalsIgnoreCase(base(target.code))
                        || res.translated.trim().equalsIgnoreCase(text);
                Result out = new Result(text, res.translated, res.sourceLang, same);
                if (callback != null) {
                    READY.add(new Ready(out, null, callback));
                } else if (same) {
                    if (!silent) READY.add(new Ready(null, "That message is already in " + target.display + ".", null));
                } else {
                    READY.add(new Ready(out, null, null));
                }
            } catch (Throwable t) {
                String msg = "Translation failed (" + t.getClass().getSimpleName() + ").";
                if (callback != null) READY.add(new Ready(null, msg, callback));
                else if (!silent) READY.add(new Ready(null, msg, null));
            } finally {
                IN_FLIGHT.decrementAndGet();
            }
        });
    }

    /** Call once per client tick; passes finished, color-coded chat lines to the printer. */
    public static void drain(Consumer<String> printer) {
        Ready r;
        while ((r = READY.poll()) != null) {
            emitting = true;
            try {
                if (r.callback != null) {
                    r.callback.done(r.result, r.error);
                } else if (r.result != null) {
                    printer.accept("§8[§bTranslated §7from " + TranslationLanguage.nameOf(r.result.sourceLang)
                            + "§8] §f" + r.result.translated);
                } else if (r.error != null) {
                    printer.accept("§8[§bTranslation§8] §7" + r.error);
                }
            } catch (Throwable ignored) {
                // a misbehaving callback must never break the tick loop
            } finally {
                emitting = false;
            }
        }
    }

    // ---- helpers ----------------------------------------------------------------------

    private static final Pattern SENDER = Pattern.compile("^.{1,48}?(?::|>|»|›)\\s+");

    /**
     * Index in a formatted chat line (with § codes) where the message itself starts, after a sender prefix such as
     * "[MVP+] Calvin: " or "&lt;Calvin&gt; ". Returns 0 when no sender prefix is found.
     */
    public static int bodyStart(String formatted) {
        StringBuilder plain = new StringBuilder();
        int[] map = new int[formatted.length() + 1];
        for (int i = 0; i < formatted.length(); ) {
            char c = formatted.charAt(i);
            if (c == '§' && i + 1 < formatted.length()) {
                i += 2;
                continue;
            }
            map[plain.length()] = i;
            plain.append(c);
            i++;
        }
        map[plain.length()] = formatted.length();
        Matcher m = SENDER.matcher(plain);
        if (m.find() && m.end() < plain.length()) return map[m.end()];
        return 0;
    }

    /** Cuts text to at most {@code max} characters, preferably at a word boundary. */
    public static String fit(String text, int max) {
        if (text.length() <= max) return text;
        int cut = text.lastIndexOf(' ', max);
        if (cut < max / 2) cut = max;
        return text.substring(0, cut).trim();
    }

    private static String base(String code) {
        if (code == null) return "";
        int i = code.indexOf('-');
        return i < 0 ? code : code.substring(0, i);
    }

    /** Strip § formatting codes and whitespace. */
    static String clean(String s) {
        if (s == null) return "";
        String out = s.replaceAll("§.", "").trim();
        return out.length() > MAX_LENGTH ? out.substring(0, MAX_LENGTH) : out;
    }

    /** Auto-translate filter: skip our own output, non-prose, and (for English targets) obvious English. */
    static boolean worthTranslating(String t, TranslationLanguage target) {
        if (emitting) return false;
        if (t.startsWith("[Translated") || t.startsWith("[Translation]")) return false;
        int letters = 0;
        for (int i = 0; i < t.length(); i++) if (Character.isLetter(t.charAt(i))) letters++;
        if (letters < 2) return false;
        return !(target == TranslationLanguage.ENGLISH && looksEnglish(t));
    }

    private static boolean looksEnglish(String t) {
        for (int i = 0; i < t.length(); i++) if (t.charAt(i) > 127) return false;
        String[] words = t.toLowerCase(Locale.ROOT).split("[^a-z']+");
        int total = 0;
        int hits = 0;
        for (String w : words) {
            if (w.isEmpty()) continue;
            total++;
            if (ENGLISH_WORDS.contains(w)) hits++;
        }
        return hits >= 1 && hits * 2 >= total;
    }

    static Result fetch(String text, String targetCode) throws Exception {
        String url = "https://translate.googleapis.com/translate_a/single?client=gtx&sl=auto&tl="
                + URLEncoder.encode(targetCode, "UTF-8") + "&dt=t&q=" + URLEncoder.encode(text, "UTF-8");
        HttpURLConnection conn = (HttpURLConnection) URI.create(url).toURL().openConnection();
        conn.setConnectTimeout(5000);
        conn.setReadTimeout(8000);
        conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Chatting-Translate)");
        try {
            int code = conn.getResponseCode();
            if (code != 200) throw new IllegalStateException("HTTP " + code);
            StringBuilder sb = new StringBuilder();
            try (InputStream in = conn.getInputStream();
                 BufferedReader br = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
                char[] buf = new char[4096];
                int n;
                while ((n = br.read(buf)) > 0) sb.append(buf, 0, n);
            }
            return parse(text, sb.toString());
        } finally {
            conn.disconnect();
        }
    }

    /** Response shape: [ [ ["translated","original",...], ... ], null, "detectedLang", ... ] */
    static Result parse(String original, String body) {
        Object root = new MiniJson(body).value();
        if (!(root instanceof List)) throw new IllegalStateException("bad response");
        List<?> top = (List<?>) root;
        if (top.isEmpty() || !(top.get(0) instanceof List)) throw new IllegalStateException("empty response");
        StringBuilder out = new StringBuilder();
        for (Object seg : (List<?>) top.get(0)) {
            if (seg instanceof List && !((List<?>) seg).isEmpty() && ((List<?>) seg).get(0) instanceof String) {
                out.append((String) ((List<?>) seg).get(0));
            }
        }
        String src = top.size() > 2 && top.get(2) instanceof String ? (String) top.get(2) : "auto";
        return new Result(original, out.toString(), src, false);
    }

    /** Tiny JSON reader (arrays, strings, numbers, literals); enough for the response above. */
    private static final class MiniJson {
        private final String s;
        private int i;

        MiniJson(String s) {
            this.s = s;
        }

        Object value() {
            skip();
            char c = s.charAt(i);
            if (c == '[') {
                i++;
                List<Object> list = new ArrayList<>();
                skip();
                if (s.charAt(i) == ']') {
                    i++;
                    return list;
                }
                while (true) {
                    list.add(value());
                    skip();
                    char d = s.charAt(i++);
                    if (d == ']') return list;
                    if (d != ',') throw new IllegalStateException("expected , or ]");
                }
            }
            if (c == '"') return string();
            // number / true / false / null: consume the token
            int start = i;
            while (i < s.length() && ",]} \n\r\t".indexOf(s.charAt(i)) < 0) i++;
            String tok = s.substring(start, i);
            return tok.equals("null") ? null : tok;
        }

        private String string() {
            i++; // opening quote
            StringBuilder sb = new StringBuilder();
            while (true) {
                char c = s.charAt(i++);
                if (c == '"') return sb.toString();
                if (c != '\\') {
                    sb.append(c);
                    continue;
                }
                char e = s.charAt(i++);
                switch (e) {
                    case 'n': sb.append('\n'); break;
                    case 't': sb.append('\t'); break;
                    case 'r': sb.append('\r'); break;
                    case 'b': sb.append('\b'); break;
                    case 'f': sb.append('\f'); break;
                    case 'u':
                        sb.append((char) Integer.parseInt(s.substring(i, i + 4), 16));
                        i += 4;
                        break;
                    default: sb.append(e); // \" \\ \/
                }
            }
        }

        private void skip() {
            while (i < s.length() && Character.isWhitespace(s.charAt(i))) i++;
        }
    }
}
