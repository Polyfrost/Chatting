package org.polyfrost.chatting

import org.polyfrost.chatting.config.ChattingConfig
import org.polyfrost.oneconfig.api.hud.v1.HudManager

object Chatting {

    var peeking = false
        get() = ChattingConfig.chatPeek && field
        set(value) {
            field = value
            HudManager.isChatPeeking = value
        }

    @JvmField
    var noShadowPass = false
}
