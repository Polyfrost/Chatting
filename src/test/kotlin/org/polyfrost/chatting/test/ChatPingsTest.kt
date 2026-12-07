package org.polyfrost.chatting.test

import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.Test
import org.polyfrost.chatting.chat.ChatPings
import org.polyfrost.chatting.chat.ChatPings.Kind

class ChatPingsTest {

    private fun classify(message: String) = ChatPings.classify(message, "beber")

    @Test
    fun `own messages match through ranks and colour codes`() {
        Assertions.assertEquals(Kind.OWN, classify("§b[MVP§c+§b] beber§f: hello"))
        Assertions.assertEquals(Kind.OWN, classify("§9Party §8> §b[MVP§c+§b] Beber§f: hi"))
        Assertions.assertEquals(Kind.OWN, classify("§2Guild > §a[VIP] beber §e[Staff]§f: gg"))
        Assertions.assertEquals(Kind.OWN, classify("<beber> vanilla"))
    }

    @Test
    fun `mentions and private messages`() {
        Assertions.assertEquals(Kind.MENTION, classify("§7[MVP+] bob§f: hey beber!"))
        Assertions.assertEquals(Kind.PRIVATE, classify("§dFrom §b[MVP§c+§b] bob§7: hi"))
        Assertions.assertEquals(Kind.PRIVATE, classify("bob whispers to you: hi"))
        Assertions.assertEquals(Kind.PRIVATE, classify("From bob: hi"))
        Assertions.assertEquals(Kind.PRIVATE, classify("[bob -> me] hi"))
    }

    @Test
    fun `other messages are ignored`() {
        Assertions.assertEquals(Kind.NONE, classify("§7[MVP+] bob§f: hi beberr"))
        Assertions.assertEquals(Kind.NONE, classify("§7[MVP+] beberr§f: hi"))
        Assertions.assertEquals(Kind.NONE, classify("§b[MVP+] beber joined the lobby!"))
        Assertions.assertEquals(Kind.NONE, classify("§dTo §7bob§7: hi"))
        Assertions.assertEquals(Kind.NONE, classify("§7§o[beber: Set the time to 1000]"))
        Assertions.assertEquals(Kind.NONE, classify("Welcome beber! Rules: be nice"))
        Assertions.assertEquals(Kind.NONE, classify("From now on: no spam"))
        Assertions.assertEquals(Kind.NONE, classify("beber joined. Tip: say hi"))
    }
}
