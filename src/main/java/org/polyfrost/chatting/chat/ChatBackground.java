package org.polyfrost.chatting.chat;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.ChatComponent;
import org.jetbrains.annotations.Nullable;
import org.polyfrost.chatting.Chatting;
import org.polyfrost.chatting.config.ChattingConfig;
import org.polyfrost.chatting.hook.ChatLineHook;
import org.polyfrost.chatting.hud.ChatWindowHud;
import org.polyfrost.chatting.mixin.ChatComponentAccessor;

import java.util.List;

//? if >=26 {
import net.minecraft.client.multiplayer.chat.GuiMessage;
//?} elif > 1.8.9 {
/*import net.minecraft.client.GuiMessage;
*///?} else {
/*import net.minecraft.client.gui.ChatMessage;
*///?}

public final class ChatBackground {

    private ChatBackground() {
    }

    public static ChatComponent chat() {
        //~ if <26.2 'gui.hud.getChat()' -> 'gui.getChat()'
        return Minecraft.getInstance().gui.hud.getChat();
    }

    // scales the configured alpha by the vanilla one so opacity settings and message fading still apply
    public static int tint(int color) {
        if (!ChattingConfig.INSTANCE.getModEnabled()) return color;
        boolean focused = Chatting.INSTANCE.getPeeking() || ChatWindowHud.isEditing() || chat().isChatFocused();
        return scale(color, (focused || !ChattingConfig.INSTANCE.getSeparateUnfocusedBackground()
                ? ChattingConfig.INSTANCE.getChatBackgroundColor()
                : ChattingConfig.INSTANCE.getUnfocusedChatBackgroundColor()).getArgb());
    }

    public static int tint(int color, @Nullable Object line) {
        if (line != null && ChattingConfig.INSTANCE.getHighlightOwnMessages() && ChattingConfig.INSTANCE.getOwnMessageBackground() && ((ChatLineHook) line).chatting$isOwn()) return scale(color, ChattingConfig.INSTANCE.getOwnMessageColor().getArgb());
        return tint(color);
    }

    public static int tintLine(int color, int index) {
        if (!ChattingConfig.INSTANCE.getHighlightOwnMessages()) return tint(color);
        //~ if =1.8.9 'GuiMessage.Line' -> 'ChatMessage'
        List<GuiMessage.Line> lines = ((ChatComponentAccessor) chat()).chatting$getTrimmedMessages();
        if (index < 0 || index >= lines.size()) return tint(color);
        return tint(color, lines.get(index));
    }

    public static int tintInput(int color) {
        if (!ChattingConfig.INSTANCE.getModEnabled()) return color;
        return scale(color, ChattingConfig.INSTANCE.getInputBackgroundColor().getArgb());
    }

    private static int scale(int color, int configured) {
        int alpha = (color >>> 24) * (configured >>> 24) / 255;
        return (alpha << 24) | (configured & 0xFFFFFF);
    }
}
