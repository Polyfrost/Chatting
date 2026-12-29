package org.polyfrost.chatting.chat

import com.mojang.blaze3d.platform.InputConstants
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.components.ChatComponent
import net.minecraft.client.multiplayer.PlayerInfo
import net.minecraft.util.Mth
import org.polyfrost.chatting.config.ChattingConfig
import org.polyfrost.chatting.hud.ChatWindowHud
import org.polyfrost.oneconfig.api.platform.v1.DesktopHelper
import org.polyfrost.oneconfig.api.platform.v1.Platform
import kotlin.math.ceil
import kotlin.math.min

object ChatHover {

    @JvmStatic
    fun hoveredLine(chat: ChatComponent, mouseX: Double, mouseY: Double): Int =
        if (withinStrip(chat, mouseX)) hoveredLine(chat, mouseY) else -1

    // spans the chat background and the per line button strip so hovering copy or delete keeps the entry hovered
    private fun withinStrip(chat: ChatComponent, mouseX: Double): Boolean =
        mouseX >= 0 && mouseX < (stripStart(chat) + ChatButtons.perLineButtonsWidth()).toDouble() * chat.scale

    @JvmStatic
    fun stripStart(chat: ChatComponent): Int {
        //? if > 1.8.9 {
        return Mth.ceil(chat.width / chat.scale.toFloat()) + ChatButtons.BACKGROUND_RIGHT_EDGE
        //?} else {
        /*return Mth.ceil(chat.width / chat.scale) + 5 + Math.round(2 / chat.scale)
        *///?}
    }

    @JvmStatic
    fun highlighted(chat: ChatComponent, mouseX: Double, mouseY: Double, line: Int): Boolean =
        line in highlightedLines(chat, mouseX, mouseY)

    @JvmStatic
    fun highlightedLines(chat: ChatComponent, mouseX: Double, mouseY: Double): IntRange {
        if (!ChattingConfig.hoverHighlight) return IntRange.EMPTY
        val hovered = hoveredLine(chat, mouseX, mouseY)
        if (hovered < 0) return IntRange.EMPTY
        // ctrl click on copy acts on a single line
        //~ if =1.8.9 'chat.scale.toFloat()' -> 'chat.scale'
        val scale = chat.scale.toFloat()
        val copyX = (stripStart(chat) * scale).toInt()
        val overCopy = ChattingConfig.chatCopy && mouseX >= copyX && mouseX <= copyX + (ChatButtons.BUTTON_WIDTH * scale).toInt()
        if (overCopy && ctrlHeld()) return hovered..hovered
        return entryBottom(chat, hovered)..entryTop(chat, hovered)
    }

    @JvmStatic
    fun ctrlHeld(): Boolean {
        val keys = Platform.compatibility().keys()
        return if (DesktopHelper.isMac) keyDown(keys.keyLeftSuper) || keyDown(keys.keyRightSuper)
        else keyDown(keys.keyLeftControl) || keyDown(keys.keyRightControl)
    }

    private fun hoveredLine(chat: ChatComponent, mouseY: Double): Int {
        if (!ChattingConfig.modEnabled || !chat.isChatFocused) return -1
        if (chat.scale <= 0.0) return -1
        val row = row(chat, mouseY - slideY(chat))
        if (row < 0 || row >= visibleRows(chat)) return -1
        return row + scrollPos()
    }

    @JvmStatic
    fun entryBottom(chat: ChatComponent, line: Int): Int {
        val lines = chat.trimmedMessages
        var bottom = line
        //~ if =1.8.9 'endOfEntry()' -> '`chatting$isEndOfEntry`()'
        while (bottom > 0 && !lines[bottom].endOfEntry()) bottom--
        return bottom
    }

    @JvmStatic
    fun entryTop(chat: ChatComponent, line: Int): Int {
        val lines = chat.trimmedMessages
        var top = line
        //~ if =1.8.9 'endOfEntry()' -> '`chatting$isEndOfEntry`()'
        while (top + 1 < lines.size && !lines[top + 1].endOfEntry()) top++
        return top
    }

    @JvmStatic
    fun entryOwner(chat: ChatComponent, line: Int): PlayerInfo? {
        val lines = chat.trimmedMessages
        return if (line < lines.size) lines[entryTop(chat, line)].`chatting$getPlayerInfo`() else null
    }

    // the drawn scroll position, which lags chatScrollbarPos while smooth scrolling animates
    @JvmStatic
    fun scrollPos(): Int = ChatScrolling.pos()

    @JvmStatic
    fun slideY(chat: ChatComponent): Float {
        //~ if =1.8.9 'chatScrollbarPos > 0' -> 'hasNewMessagesSinceScroll'
        val dy = SmoothChat.translateY(chat.chatScrollbarPos > 0)
        return if (ChatWindowHud.isActive()) dy / ChatWindowHud.chatScale() else dy
    }

    @JvmStatic
    fun visibleRows(chat: ChatComponent): Int = min(chat.linesPerPage, chat.trimmedMessages.size - scrollPos())

    private fun keyDown(key: Int): Boolean {
        //? if >=26.3 || =1.8.9 {
        return InputConstants.isKeyDown(key)
        //?} elif >=1.21.10 {
        /*return InputConstants.isKeyDown(Minecraft.getInstance().window, key)
        *///?} else {
        /*return InputConstants.isKeyDown(Minecraft.getInstance().window.window, key)
        *///?}
    }

    private fun row(chat: ChatComponent, mouseY: Double): Int {
        val d = Minecraft.getInstance().window.guiScaledHeight - mouseY - 40.0
        // ceil minus 1 because line backgrounds span y1 <= y < y2
        //~ if =1.8.9 'chat.lineHeight' -> '9'
        return ceil(d / (chat.scale * chat.lineHeight)).toInt() - 1
    }
}
