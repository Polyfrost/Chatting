package org.polyfrost.chatting.translate;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.network.chat.Component;
import org.polyfrost.chatting.config.ChattingConfig;

import java.util.function.Consumer;
//? if = 1.8.9 {
/*import net.minecraft.client.gui.ChatMessage;
import net.minecraft.text.LiteralText;
import org.polyfrost.chatting.mixin.ChatComponentAccessor;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Collections;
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
    }

    // Called for every new message added to chat (before Chatting's own handling).
    public static void onIncoming(Component component, int updateCounter, boolean displayOnly) {
        if (displayOnly || ChatTranslator.emitting) return;
        ChattingConfig cfg = ChattingConfig.INSTANCE;
        if (!cfg.getModEnabled() || !cfg.getAutoTranslate()) return;
        if (component == null) return;
        ChatTranslator.translateAsync(component.getString(), ChatTranslator.targetLanguage(), true);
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
            String fitted = ChatTranslator.fit(result.translated, maxLength);
            if (fitted.length() < result.translated.length()) {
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
