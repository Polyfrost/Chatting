package org.polyfrost.chatting.chat

import org.polyfrost.chatting.config.ChattingConfig

object ChatButtons {

    const val BUTTON_WIDTH = 9

    const val BUTTON_GAP = 1

    // the + 4 + 4 in ChatComponent's background fill
    private const val BACKGROUND_RIGHT_PADDING = 8

    // the pose.translate(4, 0) in ChatComponent#render which the buttons are drawn without
    private const val TEXT_LEFT_OFFSET = 4

    const val BACKGROUND_RIGHT_EDGE = TEXT_LEFT_OFFSET + BACKGROUND_RIGHT_PADDING

    private fun perLineButtonCount(): Int {
        if (!ChattingConfig.hoverHighlight) return 0
        var count = 0
        if (ChattingConfig.chatCopy) count++
        if (ChattingConfig.chatDelete) count++
        return count
    }

    // Poly+ versions from before ChattingApi call this and the config's button background getters by reflection
    @JvmStatic
    fun globalButtonCount(): Int {
        var count = 0
        if (ChattingConfig.chatScreenshot) count++
        if (ChattingConfig.chatDeleteHistory) count++
        if (ChattingConfig.chatSearch) count++
        return count
    }

    @JvmStatic
    fun hasPerLineButtons(): Boolean = perLineButtonCount() > 0

    @JvmStatic
    fun hasGlobalButtons(): Boolean = globalButtonCount() > 0

    fun perLineButtonsWidth(): Int {
        val count = perLineButtonCount()
        if (count == 0) return 0
        return count * BUTTON_WIDTH + (count - 1) * BUTTON_GAP
    }

    @JvmStatic
    fun extraBackgroundWidth(): Int = if (ChattingConfig.extendBG) perLineButtonsWidth() else 0
}
