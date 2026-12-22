package org.polyfrost.chatting.chat

import net.minecraft.client.Minecraft
import net.minecraft.client.gui.components.ChatComponent
import org.polyfrost.chatting.Chatting
import org.polyfrost.chatting.config.ChattingConfig
import org.polyfrost.chatting.hook.ChatLineHook
import org.polyfrost.chatting.hud.ChatWindowHud

object ChatBackground {

    @JvmStatic
    //~ if <26.2 'gui.hud.chat' -> 'gui.chat'
    fun chat(): ChatComponent = Minecraft.getInstance().gui.hud.chat

    // scales the configured alpha by the vanilla one so opacity settings and message fading still apply
    @JvmStatic
    fun tint(color: Int): Int {
        if (!ChattingConfig.modEnabled) return color
        val focused = Chatting.peeking || ChatWindowHud.isEditing() || chat().isChatFocused
        val configured = if (focused || !ChattingConfig.separateUnfocusedBackground) ChattingConfig.chatBackgroundColor
        else ChattingConfig.unfocusedChatBackgroundColor
        return scale(color, configured.argb)
    }

    @JvmStatic
    fun tint(color: Int, line: ChatLineHook?): Int {
        if (line != null && ChattingConfig.highlightOwnMessages && ChattingConfig.ownMessageBackground && line.`chatting$isOwn`()) {
            return scale(color, ChattingConfig.ownMessageColor.argb)
        }
        return tint(color)
    }

    @JvmStatic
    fun tintLine(color: Int, index: Int): Int {
        if (!ChattingConfig.highlightOwnMessages) return tint(color)
        val lines = chat().trimmedMessages
        if (index < 0 || index >= lines.size) return tint(color)
        return tint(color, lines[index])
    }

    @JvmStatic
    fun tintInput(color: Int): Int {
        if (!ChattingConfig.modEnabled) return color
        return scale(color, ChattingConfig.inputBackgroundColor.argb)
    }

    private fun scale(color: Int, configured: Int): Int {
        val alpha = (color ushr 24) * (configured ushr 24) / 255
        return (alpha shl 24) or (configured and 0xFFFFFF)
    }
}
