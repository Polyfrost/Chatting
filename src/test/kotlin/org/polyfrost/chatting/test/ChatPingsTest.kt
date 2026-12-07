package org.polyfrost.chatting.test

import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.Test
import org.polyfrost.chatting.chat.ChatPings
import org.polyfrost.chatting.chat.ChatPings.Kind
//? if > 1.8.9 {
import net.minecraft.network.chat.Component
//?} else {
/*import net.minecraft.text.LiteralText
import net.minecraft.text.TranslatableText
*///?}

class ChatPingsTest {

    private val online = setOf("beber", "bob")

    private fun classify(message: String) = ChatPings.classify(message, "beber") { it in online }

    @Test
    fun `own messages match through ranks and colour codes`() {
        Assertions.assertEquals(Kind.OWN, classify("§b[MVP§c+§b] beber§f: hello"))
        Assertions.assertEquals(Kind.OWN, classify("§9Party §8> §b[MVP§c+§b] Beber§f: hi"))
        Assertions.assertEquals(Kind.OWN, classify("§2Guild > §a[VIP] beber §e[Staff]§f: gg"))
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
        Assertions.assertEquals(Kind.PRIVATE, classify("From bob: hi"))
        Assertions.assertEquals(Kind.PRIVATE, classify("[bob -> me] hi"))
    }

    @Test
    fun `vanilla chat matches the sender username, not its decorations`() {
        Assertions.assertEquals(Kind.OWN, vanilla("chat.type.text", player("beber"), "vanilla"))
        Assertions.assertEquals(Kind.OWN, vanilla("chat.type.text", player("beber", "§a[VIP]beber★"), "team decorations"))
        Assertions.assertEquals(Kind.OWN, vanilla("chat.type.emote", player("beber"), "waves"))
        Assertions.assertEquals(Kind.OWN, vanilla("chat.type.team.sent", "[Red]", player("beber", "[Red] beber"), "team"))
        Assertions.assertEquals(Kind.MENTION, vanilla("chat.type.text", player("bob", "[beber]bob"), "hello beber"))
        Assertions.assertEquals(Kind.MENTION, vanilla("chat.type.team.text", "[Red]", player("bob", "[Admin] bob"), "hi beber"))
        Assertions.assertEquals(Kind.NONE, vanilla("chat.type.text", player("bob", "[beber]bob"), "hello"))
        Assertions.assertEquals(Kind.PRIVATE, vanilla("commands.message.display.incoming", player("bob", "[Admin] bob"), "hi"))
    }

    private fun vanilla(key: String, vararg args: Any) = ChatPings.classify(translatable(key, *args), "beber") { it in online }

    //? if > 1.8.9 {
    private fun translatable(key: String, vararg args: Any) = Component.translatable(key, *args)

    private fun player(name: String, display: String = name) = Component.literal(display).withStyle { it.withInsertion(name) }
    //?} else {
    /*private fun translatable(key: String, vararg args: Any) = TranslatableText(key, *args)

    private fun player(name: String, display: String = name) = LiteralText(display).also { it.style.setInsertion(name) }
    *///?}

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

    @Test
    fun `restyling keeps bold through color codes`() {
        Assertions.assertEquals("§b§l[MVP§c§l+§b§l] Beber§f§l: hi", ChatPings.restyleCodes("§b[MVP§c+§b] Beber§f: hi", false, true))
        Assertions.assertEquals("§r§l[MVP§r§l+] hi", ChatPings.restyleCodes("§B[MVP§c+] hi", true, true))
        Assertions.assertEquals("§r[MVP§r+§o] hi", ChatPings.restyleCodes("§b[MVP§R+§o] hi", true, false))
        Assertions.assertEquals("§b hi", ChatPings.restyleCodes("§b hi", false, false))
    }
}
