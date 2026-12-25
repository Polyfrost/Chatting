package org.polyfrost.chatting.test

import net.minecraft.network.chat.Component
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.Test
import org.polyfrost.chatting.chat.ChatTab
//? if = 1.8.9
//import net.minecraft.text.LiteralText

class ChatTabTest {

    @Test
    fun `a message is matched once until the tab is reloaded`() {
        val tab = ChatTab(
            true, "GUILD", unformatted = true, lowercase = false,
            startsWith = null, contains = null, endsWith = null, equals = listOf("hi"), uncompiledRegex = null,
            ignoreStartsWith = null, ignoreContains = null, ignoreEndsWith = null, ignoreEquals = null, uncompiledIgnoreRegex = null,
            color = null, hoveredColor = null, selectedColor = null, prefix = null
        )
        tab.initialize()
        //~ if =1.8.9 'Component.literal(' -> 'LiteralText('
        val message = Component.literal("hi")
        Assertions.assertTrue(tab.shouldRender(message))

        // changing the text in place shows whether the rules ran again
        message.append(" there")
        Assertions.assertTrue(tab.shouldRender(message))
        tab.initialize()
        Assertions.assertFalse(tab.shouldRender(message))
    }
}
