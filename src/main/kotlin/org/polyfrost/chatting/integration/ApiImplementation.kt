package org.polyfrost.chatting.integration

import org.polyfrost.chatting.api.ChattingImplementation
import org.polyfrost.chatting.chat.ChatButtons
import org.polyfrost.chatting.config.ChattingConfig

internal class ApiImplementation : ChattingImplementation {

    override fun globalButtonCount(): Int = ChatButtons.globalButtonCount()

    override fun buttonBackground(hovered: Boolean): Int =
        (if (hovered) ChattingConfig.chatButtonHoveredBackgroundColor else ChattingConfig.chatButtonBackgroundColor).argb
}
