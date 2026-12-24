package org.polyfrost.chatting.test

import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.Test
import org.polyfrost.chatting.api.ChattingApi
import org.polyfrost.chatting.config.ChattingConfig

class ChattingApiTest {

    // tests don't run entrypoints, so this is what a mod sees whose entrypoint runs before Chatting's
    @Test
    fun `works before the entrypoint has run`() {
        Assertions.assertEquals(3, ChattingApi.globalButtonCount())
        Assertions.assertEquals(ChattingConfig.chatButtonBackgroundColor.argb, ChattingApi.buttonBackground(false))
        Assertions.assertEquals(ChattingConfig.chatButtonHoveredBackgroundColor.argb, ChattingApi.buttonBackground(true))
    }
}
