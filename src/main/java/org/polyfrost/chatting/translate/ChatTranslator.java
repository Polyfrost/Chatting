package org.polyfrost.chatting.translate;

import net.fabricmc.loader.api.FabricLoader;
import org.polyfrost.chatting.config.ChattingConfig;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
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
        // how sure the service is about the detected language (0..1), or -1 when it did not say
        public final double confidence;
        // true when the text was already in the target language
        public final boolean same;
        // true when the text may not really be in another language (for example misspelled English)
        public final boolean unsure;

        Result(String original, String translated, String sourceLang, double confidence, boolean same, boolean unsure) {
            this.original = original;
            this.translated = translated;
            this.sourceLang = sourceLang;
            this.confidence = confidence;
            this.same = same;
            this.unsure = unsure;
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

    // chat messages are short; a long text would also make the request address too long
    private static final int MAX_LENGTH = 500;
    // busy chats send many messages at once: they wait in a queue instead of being dropped
    private static final int QUEUE_SIZE = 120;
    // below these the detected language is not trusted (misspelled English is often "detected" as something else)
    private static final double AUTO_MIN_CONFIDENCE = 0.7;
    private static final double MANUAL_MIN_CONFIDENCE = 0.5;

    private static final ThreadPoolExecutor POOL = new ThreadPoolExecutor(3, 3, 30L, TimeUnit.SECONDS,
            new ArrayBlockingQueue<>(QUEUE_SIZE), r -> {
        Thread t = new Thread(r, "Chatting-Translator");
        t.setDaemon(true);
        return t;
    });

    static {
        POOL.allowCoreThreadTimeOut(true);
    }

    private static final ConcurrentLinkedQueue<Ready> READY = new ConcurrentLinkedQueue<>();

    // requests start at least this far apart, so a busy chat does not hammer the service and get blocked
    private static final long MIN_REQUEST_GAP_MS = 100;
    private static long nextRequestAt = 0;

    // after this many failures in a row automatic translation rests for a while (offline, or blocked by the service)
    private static final int PAUSE_AFTER_FAILURES = 5;
    private static final long PAUSE_MS = 20_000;
    private static final AtomicInteger FAILURES = new AtomicInteger();
    private static volatile long pausedUntil = 0;

    private static synchronized long reserveRequestSlot() {
        long now = System.currentTimeMillis();
        long start = Math.max(now, nextRequestAt);
        nextRequestAt = start + MIN_REQUEST_GAP_MS;
        return start - now;
    }

    private static final Map<String, Result> CACHE = Collections.synchronizedMap(
            new LinkedHashMap<String, Result>(64, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, Result> eldest) {
                    return size() > 300;
                }
            });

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
     * nothing is printed when the message is already in the target language, may not be foreign, or the request fails.
     */
    public static void translateAsync(String rawMessage, TranslationLanguage target, boolean silent) {
        submit(rawMessage, target, silent, null);
    }

    /** Queue a translation the player asked for and hand the outcome to {@code callback} on the client thread. */
    public static void translate(String rawText, TranslationLanguage target, Callback callback) {
        submit(rawText, target, false, callback);
    }

    /**
     * Automatic translation of incoming chat. The callback is only called when there is a translation worth showing:
     * messages that are already in the target language, may not be foreign, or fail to translate are ignored.
     */
    public static void translateAuto(String rawText, TranslationLanguage target, Callback callback) {
        submit(rawText, target, true, callback);
    }

    private static void submit(String raw, TranslationLanguage target, boolean auto, Callback callback) {
        final String text = clean(raw);
        if (text.isEmpty()) {
            if (callback != null && !auto) READY.add(new Ready(null, "There is nothing to translate.", callback));
            return;
        }
        if (auto && (System.currentTimeMillis() < pausedUntil || !worthTranslating(text, target))) return;
        if (!auto && LanguageGuess.guess(text, target) == LanguageGuess.Verdict.TARGET) {
            // clearly in the target language already, no request needed
            Result same = new Result(text, text, target.code, 1.0, true, false);
            if (callback != null) READY.add(new Ready(same, null, callback));
            else READY.add(new Ready(null, "That message is already in " + target.display + ".", null));
            return;
        }
        // Russian text that only needs its letters changed: "Russian (LT)" is Russian written with Latin letters
        if (target == TranslationLanguage.RUSSIAN_LATIN && LanguageGuess.hasCyrillic(text)) {
            Result local = new Result(text, Translit.toLatin(text), "ru", 1.0, false, false);
            if (callback != null) READY.add(new Ready(local, null, callback));
            else READY.add(new Ready(local, null, null));
            return;
        }
        // Russian typed with Latin letters is converted back to Cyrillic first and translated as Russian
        final boolean romanized = target != TranslationLanguage.RUSSIAN && target != TranslationLanguage.RUSSIAN_LATIN
                && Translit.looksRomanizedRussian(text);
        final String sendText = romanized ? Translit.toCyrillic(text) : text;
        final String source = romanized ? "ru" : "auto";
        // text in another script (Cyrillic, Chinese...) is clearly foreign, so the service's confidence only matters for Latin text
        final boolean checkConfidence = !romanized && !LanguageGuess.hasNonLatin(text);

        Runnable task = () -> {
            // messages that waited in the queue while the service started failing are skipped as well
            if (auto && System.currentTimeMillis() < pausedUntil) return;
            try {
                String key = source + ">" + target.code + "|" + sendText;
                Result res = CACHE.get(key);
                if (res == null) {
                    res = fetchWithRetry(sendText, target.code, source);
                    if (res.translated.isEmpty()) throw new IllegalStateException("empty answer");
                    CACHE.put(key, res);
                    FAILURES.set(0);
                }
                boolean same = base(res.sourceLang).equalsIgnoreCase(base(target.code))
                        || res.translated.equalsIgnoreCase(sendText) || res.translated.equalsIgnoreCase(text);
                double minConfidence = auto ? AUTO_MIN_CONFIDENCE : MANUAL_MIN_CONFIDENCE;
                boolean unsure = checkConfidence && !same && res.confidence >= 0 && res.confidence < minConfidence;
                // the service answers in Cyrillic for "Russian (LT)": the letters are changed to Latin here
                String shown = target == TranslationLanguage.RUSSIAN_LATIN ? Translit.toLatin(res.translated) : res.translated;
                Result out = new Result(text, shown, res.sourceLang, res.confidence, same, unsure);
                if (auto && (same || unsure)) return;
                if (callback != null) {
                    READY.add(new Ready(out, null, callback));
                } else if (same) {
                    READY.add(new Ready(null, "That message is already in " + target.display + ".", null));
                } else if (unsure) {
                    READY.add(new Ready(null, "That message does not look like it is in another language.", null));
                } else {
                    READY.add(new Ready(out, null, null));
                }
            } catch (Throwable t) {
                if (FAILURES.incrementAndGet() >= PAUSE_AFTER_FAILURES) {
                    FAILURES.set(0);
                    pausedUntil = System.currentTimeMillis() + PAUSE_MS;
                }
                String msg = "Translation failed (" + t.getClass().getSimpleName() + ").";
                if (!auto) READY.add(new Ready(null, msg, callback));
            }
        };
        try {
            POOL.execute(task);
        } catch (RejectedExecutionException e) {
            // the queue is full: the newest message waits for nothing, a manual request says so
            if (!auto) READY.add(new Ready(null, "Too many translations at once, try again in a moment.", callback));
        }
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

    /**
     * Automatic translation filter: skips our own output and non-prose, and leaves text alone unless it clearly is in
     * another language. For an English target, unsure Latin-script text (short, slangy or misspelled English) is skipped.
     */
    static boolean worthTranslating(String t, TranslationLanguage target) {
        if (emitting) return false;
        if (t.startsWith("[Translated") || t.startsWith("[Translation]")) return false;
        int letters = 0;
        for (int i = 0; i < t.length(); i++) if (Character.isLetter(t.charAt(i))) letters++;
        if (letters < 2) return false;
        LanguageGuess.Verdict verdict = LanguageGuess.guess(t, target);
        if (verdict == LanguageGuess.Verdict.TARGET) return false;
        return !(verdict == LanguageGuess.Verdict.UNSURE && target == TranslationLanguage.ENGLISH);
    }

    // a failed request is tried again, because busy servers and short network hiccups are common
    static Result fetchWithRetry(String text, String targetCode, String sourceCode) throws Exception {
        Exception last = null;
        for (int attempt = 0; attempt < 3; attempt++) {
            try {
                long wait = reserveRequestSlot();
                if (wait > 0) Thread.sleep(wait);
                return fetch(text, targetCode, sourceCode);
            } catch (IOException | IllegalStateException e) {
                last = e;
                String message = String.valueOf(e.getMessage());
                if (message.contains("HTTP 400") || message.contains("HTTP 414")) break; // retrying cannot help
                try {
                    Thread.sleep(300L * (attempt + 1) + (message.contains("HTTP 429") ? 900L : 0L));
                } catch (InterruptedException interrupted) {
                    Thread.currentThread().interrupt();
                    break;
                }
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
                throw interrupted;
            }
        }
        throw last;
    }

    static Result fetch(String text, String targetCode, String sourceCode) throws Exception {
        String url = "https://translate.googleapis.com/translate_a/single?client=gtx&sl=" + sourceCode + "&tl="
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
        return new Result(original, ChatText.sanitizeIncoming(out.toString()), src, confidenceOf(top), false, false);
    }

    // the detected-language confidence sits at index 6 and again inside index 8; -1 when the service left it out
    private static double confidenceOf(List<?> top) {
        try {
            if (top.size() > 6 && top.get(6) instanceof String) return Double.parseDouble((String) top.get(6));
            if (top.size() > 8 && top.get(8) instanceof List) {
                List<?> detail = (List<?>) top.get(8);
                if (detail.size() > 2 && detail.get(2) instanceof List && !((List<?>) detail.get(2)).isEmpty()) {
                    return Double.parseDouble(String.valueOf(((List<?>) detail.get(2)).get(0)));
                }
            }
        } catch (NumberFormatException ignored) {
            // fall through: confidence unknown
        }
        return -1;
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
