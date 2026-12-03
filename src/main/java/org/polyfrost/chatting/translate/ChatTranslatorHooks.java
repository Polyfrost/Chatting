package org.polyfrost.chatting.translate;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.network.chat.Component;
import org.polyfrost.chatting.config.ChattingConfig;
//? if = 1.8.9 {
/*import net.minecraft.text.LiteralText;
import org.polyfrost.chatting.mixin.ChatComponentAccessor;
*///?}

// Minecraft-facing glue for the translator (all supported versions).
public final class ChatTranslatorHooks {

    //? if = 1.8.9 {
    /*// the game's chat tick counter, updated every time the chat renders
    private static int gameTick = 0;

    // Called from the chat render hook so printed lines get the right fade timing.
    public static void noteTick(int ticks) {
        gameTick = ticks;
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

    // Called by the translate button on a chat message.
    public static void translateMessage(Component message) {
        if (message == null) return;
        ChatTranslator.translateAsync(message.getString(), ChatTranslator.targetLanguage(), false);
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
