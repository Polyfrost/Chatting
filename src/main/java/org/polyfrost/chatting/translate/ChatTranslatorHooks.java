package org.polyfrost.chatting.translate;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.network.chat.Component;
import org.polyfrost.chatting.config.ChattingConfig;

import java.util.function.Consumer;
//? if = 1.8.9 {
/*import net.minecraft.client.gui.ChatMessage;
import net.minecraft.network.chat.Style;
import net.minecraft.text.LiteralText;
import org.polyfrost.chatting.mixin.ChatComponentAccessor;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
*///?}

// Minecraft-facing glue for the translator (all supported versions).
public final class ChatTranslatorHooks {

    //? if = 1.8.9 {
    /*// the game's chat tick counter, updated every time the chat renders
    private static int gameTick = 0;

    // original text of messages that were translated in place, so the button can bring it back
    private static final Map<ChatMessage, Component> ORIGINALS = Collections.synchronizedMap(new WeakHashMap<>());

    private static Field textField;

    // set when an automatic translation changed a message; the chat is re-wrapped at most four times a second
    private static boolean pendingRefresh = false;
    private static long lastRefreshMs = 0;

    // Called from the chat render hook so printed lines get the right fade timing.
    public static void noteTick(int ticks) {
        gameTick = ticks;
    }

    // True when the message is currently showing its translation.
    public static boolean isTranslated(ChatMessage entry) {
        return entry != null && ORIGINALS.containsKey(entry);
    }

    // Translate button: swaps the message for its translation in the same line, and back on the next click.
    public static void toggleInPlace(ChatMessage entry, ChatComponentAccessor acc) {
        if (entry == null) return;
        Component original = ORIGINALS.get(entry);
        if (original != null) {
            if (setText(entry, original)) {
                ORIGINALS.remove(entry);
                refresh(acc);
            }
            return;
        }
        Component current = entry.getText();
        if (current == null) return;
        String formatted = current.getFormattedString();
        // keep the sender part ("[MVP+] Calvin: ") as it is and translate only what they said
        int bodyAt = ChatTranslator.bodyStart(formatted);
        String prefix = formatted.substring(0, bodyAt);
        TranslationLanguage target = ChatTranslator.targetLanguage();
        ChatTranslator.translate(formatted.substring(bodyAt), target, (result, error) -> {
            if (error != null) {
                notice(error);
                return;
            }
            if (result.same) {
                notice("That message is already in " + target.display + ".");
                return;
            }
            if (result.unsure) {
                notice("That message does not look like it is in another language.");
                return;
            }
            if (ORIGINALS.containsKey(entry) || !isStillInChat(acc, entry)) return;
            Component translated = (Component) (Object) new LiteralText(prefix + result.translated);
            if (setText(entry, translated)) {
                ORIGINALS.put(entry, current);
                refresh(acc);
            } else {
                translateMessage(current);
            }
        });
    }

    // Auto Translate Chat: the new message is replaced by its translation, followed by the original language in
    // brackets, e.g. "Someone: Hello (RU)". Nothing is shown when it is already in the target language.
    private static void autoReplace(Component component) {
        // party invites, "click to teleport" and similar would stop working as plain text: leave them as they are
        if (hasActions(component, 0)) return;
        String formatted = component.getFormattedString();
        int bodyAt = ChatTranslator.bodyStart(formatted);
        String prefix = formatted.substring(0, bodyAt);
        ChatTranslator.translateAuto(formatted.substring(bodyAt), ChatTranslator.targetLanguage(), (result, error) -> {
            if (result == null || result.same || result.unsure) return;
            Minecraft mc = Minecraft.getInstance();
            if (mc == null || mc.gui == null) return;
            ChatComponentAccessor acc = (ChatComponentAccessor) mc.gui.getChat();
            ChatMessage entry = findEntry(acc, component);
            if (entry == null || ORIGINALS.containsKey(entry)) return;
            String tag = " §7(§o" + TranslationLanguage.shortOf(result.sourceLang) + "§7)";
            Component translated = (Component) (Object) new LiteralText(prefix + result.translated + tag);
            if (setText(entry, translated)) {
                ORIGINALS.put(entry, component);
                pendingRefresh = true;
            }
        });
    }

    // True when the message, or any part of it, has a click or hover action. Found by shape instead of by name:
    // a style holds booleans, a colour, an insertion string, a parent style and then the click and hover events.
    private static boolean hasActions(Object component, int depth) {
        if (component == null || depth > 8) return false;
        try {
            for (Method m : component.getClass().getMethods()) {
                if (m.getParameterCount() != 0 || Modifier.isStatic(m.getModifiers())) continue;
                if (m.getReturnType() == Style.class) {
                    if (styleHasActions(m.invoke(component), 0)) return true;
                } else if (m.getReturnType() == List.class) {
                    for (Object part : (List<?>) m.invoke(component)) {
                        if (part instanceof Component && hasActions(part, depth + 1)) return true;
                    }
                }
            }
        } catch (Throwable ignored) {
            // cannot tell: treat as plain text
        }
        return false;
    }

    private static boolean styleHasActions(Object style, int depth) throws IllegalAccessException {
        if (style == null || depth > 4) return false;
        for (Class<?> c = style.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            for (Field f : c.getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers())) continue;
                f.setAccessible(true);
                Object value = f.get(style);
                if (value == null || value instanceof Boolean || value instanceof String || value instanceof Enum
                        || value instanceof Number) {
                    continue;
                }
                if (value instanceof Style) {
                    if (styleHasActions(value, depth + 1)) return true;
                } else {
                    return true;
                }
            }
        }
        return false;
    }

    // the chat entry that holds this exact message
    private static ChatMessage findEntry(ChatComponentAccessor acc, Component component) {
        for (ChatMessage message : acc.chatting$getAllMessages()) {
            if (message.getText() == component) return message;
        }
        return null;
    }

    // re-wraps the chat once after automatic translations of this tick
    private static void flushRefresh() {
        if (!pendingRefresh) return;
        long now = System.currentTimeMillis();
        if (now - lastRefreshMs < 250) return;
        lastRefreshMs = now;
        pendingRefresh = false;
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.gui == null) return;
        refresh((ChatComponentAccessor) mc.gui.getChat());
    }

    private static boolean isStillInChat(ChatComponentAccessor acc, ChatMessage entry) {
        for (ChatMessage message : acc.chatting$getAllMessages()) {
            if (message == entry) return true;
        }
        return false;
    }

    // the entry's text field is found by type, so it does not depend on its name
    private static boolean setText(ChatMessage entry, Component text) {
        try {
            if (textField == null) {
                for (Field f : ChatMessage.class.getDeclaredFields()) {
                    if (!Modifier.isStatic(f.getModifiers()) && Component.class.isAssignableFrom(f.getType())) {
                        f.setAccessible(true);
                        textField = f;
                        break;
                    }
                }
            }
            if (textField == null) return false;
            textField.set(entry, text);
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    // re-wrap every line from the edited history, keeping the scroll position
    private static void refresh(ChatComponentAccessor acc) {
        int scroll = acc.chatting$getScrollbarPos();
        acc.chatting$refreshTrimmedMessages();
        if (scroll > 0) ((ChatComponent) (Object) acc).scrollChat(scroll);
    }

    *///?}
    private ChatTranslatorHooks() {
    }

    // Called once per client tick: prints finished translations into chat.
    public static void tick() {
        ChatTranslator.drain(ChatTranslatorHooks::print);
        //? if = 1.8.9 {
        /*flushRefresh();
        *///?}
    }

    // Called for every new message added to chat (before Chatting's own handling).
    public static void onIncoming(Component component, int updateCounter, boolean displayOnly) {
        if (displayOnly || ChatTranslator.emitting) return;
        ChattingConfig cfg = ChattingConfig.INSTANCE;
        if (!cfg.getModEnabled() || !cfg.getAutoTranslate()) return;
        if (component == null) return;
        //? if = 1.8.9 {
        /*autoReplace(component);
        *///?} else {
        ChatTranslator.translateAsync(component.getString(), ChatTranslator.targetLanguage(), true);
        //?}
    }

    // Translate button on versions without in-place editing: prints the translation as a new line.
    public static void translateMessage(Component message) {
        if (message == null) return;
        ChatTranslator.translateAsync(message.getString(), ChatTranslator.targetLanguage(), false);
    }

    // Translate Input button: translates what the player typed into their "My Message Language" and hands the
    // result back (cut to the chat box limit) to put into the input box.
    public static void translateInput(String text, int maxLength, Consumer<String> onTranslated) {
        TranslationLanguage language = ChatTranslator.outgoingLanguage();
        ChatTranslator.translate(text, language, (result, error) -> {
            if (error != null) {
                notice(error);
                return;
            }
            if (result.same) {
                notice("Your message is already in " + language.display + ".");
                return;
            }
            // When Russian is selected, display it using standard Latin transliteration (e.g. Privet).
            // This changes the writing system, not the language or the server's chat rules.
            String translatedText = language == TranslationLanguage.RUSSIAN
                    ? Translit.toLatin(result.translated) : result.translated;
            // servers' chat filters reject fancy quotes, dashes, invisible characters and the like
            String safe = ChatText.sanitizeOutgoing(translatedText, language);
            if (safe.isEmpty()) {
                notice("The translation had no text that can be sent.");
                return;
            }
            String fitted = ChatTranslator.fit(safe, maxLength);
            if (fitted.length() < safe.length()) {
                notice("The translation is longer than " + maxLength + " characters and was shortened.");
            }
            onTranslated.accept(fitted);
        });
    }

    // A grey "[Translation]" line in chat, for messages to the player.
    public static void notice(String message) {
        print("§8[§bTranslation§8] §7" + message);
    }

    private static void print(String line) {
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.gui == null) return;
        //? if >=26.2 {
        ChatComponent chat = mc.gui.hud.getChat();
        //?} else {
        /*ChatComponent chat = mc.gui.getChat();
        *///?}
        //? if = 1.8.9 {
        /*((ChatComponentAccessor) chat).chatting$addMessage((Component) (Object) new LiteralText(line), 0, gameTick, false);
        *///?} elif >=26.1 {
        chat.addClientSystemMessage(Component.literal(line));
        //?} else {
        /*chat.addMessage(Component.literal(line));
        *///?}
    }
}
