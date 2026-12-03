package org.polyfrost.chatting.translate;

// Minecraft-facing glue for the translator. Only the 1.8.9 (Ornithe) build uses it.
//? if = 1.8.9 {
/*import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.text.LiteralText;
import org.polyfrost.chatting.config.ChattingConfig;
import org.polyfrost.chatting.mixin.ChatComponentAccessor;

public final class ChatTranslatorHooks {

    // the game's chat tick counter, updated every time the chat renders
    private static int gameTick = 0;

    private ChatTranslatorHooks() {
    }

    // Called once per client tick: prints finished translations into chat.
    public static void tick() {
        ChatTranslator.drain(ChatTranslatorHooks::print);
    }

    // Called from the chat render hook so printed lines get the right fade timing.
    public static void noteTick(int ticks) {
        gameTick = ticks;
    }

    // Called for every message added to chat (before Chatting's own handling).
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
        ((ChatComponentAccessor) mc.gui.getChat())
                .chatting$addMessage((Component) (Object) new LiteralText(line), 0, gameTick, false);
    }
}
*///?}
