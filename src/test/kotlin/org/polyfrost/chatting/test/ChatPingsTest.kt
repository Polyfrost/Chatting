package org.polyfrost.chatting.test

import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.Test
import org.polyfrost.chatting.chat.ChatPings
import org.polyfrost.chatting.chat.ChatPings.Kind

class ChatPingsTest {

    private val online = setOf("beber", "bob")

    private fun classify(message: String) = ChatPings.classify(message, "beber") { it in online }

    @Test
    fun `own messages match through ranks and colour codes`() {
        Assertions.assertEquals(Kind.OWN, classify("§b[MVP§c+§b] beber§f: hello"))
        Assertions.assertEquals(Kind.OWN, classify("§9Party §8> §b[MVP§c+§b] Beber§f: hi"))
        Assertions.assertEquals(Kind.OWN, classify("§2Guild > §a[VIP] beber §e[Staff]§f: gg"))
        Assertions.assertEquals(Kind.OWN, classify("<beber> vanilla"))
        Assertions.assertEquals(Kind.OWN, classify("beber: plain"))
        Assertions.assertEquals(Kind.OWN, classify("§6[12✫] §b[MVP§c+§b] beber§f: gg"))
        Assertions.assertEquals(Kind.OWN, classify("§bCo-op > §a[VIP] beber§f: hi"))
    }

    @Test
    fun `mentions and private messages`() {
        Assertions.assertEquals(Kind.MENTION, classify("§7[MVP+] bob§f: hey beber!"))
        Assertions.assertEquals(Kind.MENTION, classify("bob: hey beber"))
        Assertions.assertEquals(Kind.MENTION, classify("§2Guild > §7alice§f: beber gg"))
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

    @Test
    fun `player lists are not mentions`() {
        Assertions.assertEquals(Kind.NONE, classify("There are 2 of a max of 20 players online: beber, bob"))
        Assertions.assertEquals(Kind.NONE, classify("§eParty Leader: §b[MVP§c+§b] bob §a●"))
        Assertions.assertEquals(Kind.NONE, classify("§eParty Members: §a[VIP] beber§a ● §7alice§a ●"))
        Assertions.assertEquals(Kind.NONE, classify("§aONLINE: §bbeber, §7bob"))
        Assertions.assertEquals(Kind.NONE, classify("§6Winner: §bbeber"))
        Assertions.assertEquals(Kind.NONE, classify("alice: hey beber"))
    }
}
