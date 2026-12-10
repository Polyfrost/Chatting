package org.polyfrost.chatting.translate;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * A quick local guess whether a chat message is already in the target language, so that misspelled or slangy
 * English is not "translated" into nonsense. It only looks at the script (Cyrillic, CJK...) and at common words.
 * This class has no Minecraft dependencies.
 */
public final class LanguageGuess {

    public enum Verdict {
        /** Looks like it is already in the target language. */
        TARGET,
        /** Looks like another language. */
        FOREIGN,
        /** Cannot tell (typically short or misspelled Latin-script text). */
        UNSURE
    }

    private static final Map<String, Set<String>> WORDS = new HashMap<>();

    static {
        // words that are really English, leaving out ones that are also common in other languages ("no", "me", "a"...)
        words("en", "the and you are it of that for with this my your im its we they what who how why when where have will not "
                + "yes hello hey nice good bad just can was were but if get got play game join she does did be bro dude bruh nah yeah "
                + "yep nope okay idk imo tbh brb omg lmao wtf wanna gonna gotta lets thanks thank please sorry welcome lol gg ez wp ty "
                + "thx thnx pls plz hi u r ur wat wut dont cant wont didnt doesnt isnt ive ill ya yall np ok i has had been am any all "
                + "some more most very much many here there now then than them their him her his our out up down over about like love "
                + "need want see look go going come make take give know think say said tell ask help wait stop kill win lose team "
                + "noob pro hacker server party guild friend friends today tonight tomorrow yesterday morning night time day");
        words("es", "hola gracias favor pero muy bien amigo amigos tengo quiero necesito vamos buenas buenos dias noches porque "
                + "cuando donde ahora todos hermano jaja jajaja jeje estoy estas esta eres soy somos tiene hacer puedo puedes quien "
                + "nada algo vale pues como que entonces siempre nunca tambien jugar jugamos mucho poco gusta");
        words("pt", "olá ola obrigado obrigada você voce não nao tudo bom boa muito vamos tenho quero preciso porque quando onde "
                + "agora todos mano irmão kkk kkkk estou está são sou somos fazer posso pode alguém nada algo também jogar bora");
        words("fr", "bonjour salut merci pourquoi comment très tres avec pour nous vous ils elles suis êtes sommes est pas oui mais "
                + "quoi alors aussi bien ça jouer jeu copain ami bonsoir bonne nuit jamais toujours beaucoup");
        words("de", "hallo danke bitte nicht ich du ist und das der ja nein wie geht gut spielen kann auch aber wir ihr sie haben "
                + "habe hast warum wann wo jetzt alle freund hier dort schon noch nur sehr tschüss morgen heute spiel");
        words("it", "ciao grazie prego sono come stai bene che non questo per anche giocare amico ragazzi buongiorno buonasera "
                + "perché quando dove adesso tutti ho hai abbiamo siamo fare posso puoi chi niente qualcosa molto sempre mai");
        words("nl", "hoi alsjeblieft niet ik jij wat een het goed kan ook spelen hallo maar wij jullie hebben heb waarom wanneer "
                + "waar nu iedereen vriend hier daar nog alleen erg dag doei dankjewel graag");
        words("id", "halo terima kasih tidak aku kamu apa yang dan ini itu bisa main ayo kita jangan banget nggak gak ngga udah "
                + "belum lagi sama dengan untuk karena kapan dimana sekarang semua teman sini situ sudah masih hanya saja sangat");
        words("tr", "merhaba selam evet hayır nasılsın teşekkürler sen bir ne ve tamam oyun değil çok iyi yok için ama gibi neden "
                + "nerede şimdi herkes arkadaş");
        words("pl", "cześć dzięki tak nie jak się jest czy dobrze gra ja ty co ale dla bardzo proszę przepraszam dlaczego gdzie "
                + "teraz wszyscy kolega");
    }

    private static final Set<String> NON_LATIN_TARGETS = new HashSet<>(Arrays.asList(
            "zh", "hi", "ar", "bn", "ru", "ja", "ko", "th", "fa", "ur", "ne", "uk", "el", "iw"));

    private LanguageGuess() {
    }

    /** True for a word that is plainly English (also used to keep English words as they are when converting). */
    public static boolean isEnglishWord(String lowerCaseWord) {
        return WORDS.get("en").contains(lowerCaseWord);
    }

    /** True when the text has Cyrillic letters. */
    public static boolean hasCyrillic(String text) {
        for (int i = 0; i < text.length(); ) {
            int cp = text.codePointAt(i);
            i += Character.charCount(cp);
            if (Character.isLetter(cp) && Character.UnicodeScript.of(cp) == Character.UnicodeScript.CYRILLIC) return true;
        }
        return false;
    }

    /** True when the text has letters from a script other than Latin (Cyrillic, Chinese, Arabic...). */
    public static boolean hasNonLatin(String text) {
        for (int i = 0; i < text.length(); ) {
            int cp = text.codePointAt(i);
            i += Character.charCount(cp);
            if (Character.isLetter(cp) && Character.UnicodeScript.of(cp) != Character.UnicodeScript.LATIN) return true;
        }
        return false;
    }

    private static void words(String lang, String list) {
        WORDS.put(lang, new HashSet<>(Arrays.asList(list.split("\\s+"))));
    }

    public static Verdict guess(String text, TranslationLanguage target) {
        int latin = 0;
        int nonLatin = 0;
        int accented = 0;
        for (int i = 0; i < text.length(); ) {
            int cp = text.codePointAt(i);
            i += Character.charCount(cp);
            if (!Character.isLetter(cp)) continue;
            if (Character.UnicodeScript.of(cp) == Character.UnicodeScript.LATIN) {
                latin++;
                if (cp > 127) accented++;
            } else {
                nonLatin++;
            }
        }
        String targetBase = target.code.indexOf('-') < 0 ? target.code : target.code.substring(0, target.code.indexOf('-'));
        // "Russian (LT)" is Russian in Latin letters, so it counts as a Latin-script target
        boolean targetIsLatin = target == TranslationLanguage.RUSSIAN_LATIN || !NON_LATIN_TARGETS.contains(targetBase);
        if (target == TranslationLanguage.RUSSIAN_LATIN && nonLatin == 0 && Translit.looksRomanizedRussian(text)) {
            return Verdict.TARGET;                                              // already Russian in Latin letters
        }
        if (targetIsLatin && nonLatin > 0) return Verdict.FOREIGN;               // Cyrillic, Chinese, Arabic... into a Latin language
        if (!targetIsLatin) return nonLatin == 0 && latin > 0 ? Verdict.FOREIGN : Verdict.UNSURE;

        // Russian typed with Latin letters ("privet kak dela", "4to ty delaesh")
        if (target != TranslationLanguage.RUSSIAN && target != TranslationLanguage.RUSSIAN_LATIN
                && Translit.looksRomanizedRussian(text)) {
            return Verdict.FOREIGN;
        }

        String[] tokens = text.toLowerCase(Locale.ROOT).split("[^\\p{L}'’]+");
        int count = 0;
        for (String t : tokens) if (!t.isEmpty()) count++;
        if (count == 0) return Verdict.UNSURE;

        int own = hits(tokens, WORDS.get(targetBase));
        int bestOther = 0;
        for (Map.Entry<String, Set<String>> e : WORDS.entrySet()) {
            if (e.getKey().equals(targetBase)) continue;
            bestOther = Math.max(bestOther, hits(tokens, e.getValue()));
        }
        if (bestOther > own) return Verdict.FOREIGN;
        if (own > 0 && own * 3 >= count) return Verdict.TARGET;
        // é, ñ, ü... in text that is mostly not made of English words
        if (accented > 0 && own * 3 < count && target == TranslationLanguage.ENGLISH) return Verdict.FOREIGN;
        return Verdict.UNSURE;
    }

    private static int hits(String[] tokens, Set<String> words) {
        if (words == null) return 0;
        int n = 0;
        for (String t : tokens) if (words.contains(t)) n++;
        return n;
    }
}
