package org.polyfrost.chatting.test

import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.Test
import org.polyfrost.chatting.chat.ChatDimensions

class ChatDimensionsTest {

    @Test
    fun `chat scale of 0 keeps a finite width`() {
        Assertions.assertEquals(320f, ChatDimensions.scaledWidth(320, 12, 0f))
    }

    @Test
    fun `padding is scaled with the chat`() {
        Assertions.assertEquals(332f, ChatDimensions.scaledWidth(320, 12, 1f))
        Assertions.assertEquals(326f, ChatDimensions.scaledWidth(320, 12, 0.5f))
    }
}
