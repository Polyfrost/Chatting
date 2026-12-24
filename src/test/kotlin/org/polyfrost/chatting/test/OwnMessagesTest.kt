package org.polyfrost.chatting.test

import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.Test
import org.polyfrost.chatting.chat.OwnMessages
//? if > 1.8.9 {
import net.minecraft.network.chat.Component
//?} else {
/*import net.minecraft.text.LiteralText
import net.minecraft.text.TranslatableText
*///?}

class OwnMessagesTest {

    private fun isOwn(message: String) = OwnMessages.isOwn(message, "beber")

    @Test
    fun `own messages match through ranks and colour codes`() {
        Assertions.assertTrue(isOwn("§b[MVP§c+§b] beber§f: hello"))
        Assertions.assertTrue(isOwn("§9Party §8> §b[MVP§c+§b] Beber§f: hi"))
        Assertions.assertTrue(isOwn("§2Guild > §a[VIP] beber §e[Staff]§f: gg"))
        Assertions.assertTrue(isOwn("beber: plain"))
        Assertions.assertTrue(isOwn("[VIP]  beber: two spaces"))
        Assertions.assertTrue(isOwn(" beber : empty prefix and suffix"))
        Assertions.assertTrue(isOwn("§6[12✫] §b[MVP§c+§b] beber§f: gg"))
        Assertions.assertTrue(isOwn("§bCo-op > §a[VIP] beber§f: hi"))
    }

    @Test
    fun `angle bracket senders`() {
        Assertions.assertTrue(isOwn("<beber> hi"))
        Assertions.assertTrue(isOwn("§a[VIP] §f<beber> note: hi"))
        Assertions.assertTrue(isOwn("<§a[VIP]beber§f> hi"))
        Assertions.assertFalse(isOwn("<bob> beber: hi"))
        Assertions.assertFalse(isOwn("<bob> hi beber"))
    }

    @Test
    fun `outgoing whispers are own messages`() {
        Assertions.assertTrue(isOwn("§dTo §7bob§7: hi"))
        Assertions.assertTrue(isOwn("§dTo §b[MVP§c+§b] bob§7: hi"))
        Assertions.assertTrue(isOwn("[me -> bob] hi"))
        Assertions.assertTrue(isOwn("[me -> bob] I saw [alice -> me] hi"))
        Assertions.assertTrue(isOwn("§6[§cme §6-> §c[VIP] ~Bobby§6] §rhi"))
        Assertions.assertTrue(vanilla("commands.message.display.outgoing", player("bob"), "hi"))
        Assertions.assertFalse(isOwn("To join the party click here: beber"))
    }

    @Test
    fun `mentions and private messages are not own messages`() {
        Assertions.assertFalse(isOwn("§7[MVP+] bob§f: hey beber!"))
        Assertions.assertFalse(isOwn("bob: hey beber"))
        Assertions.assertFalse(isOwn("§2Guild > §7alice§f: beber gg"))
        Assertions.assertFalse(isOwn("§dFrom §b[MVP§c+§b] bob§7: hi"))
        Assertions.assertFalse(isOwn("From bob: hi"))
        Assertions.assertFalse(isOwn("[bob -> me] hi"))
        Assertions.assertFalse(isOwn("[bob -> me] beber: hi"))
        Assertions.assertFalse(isOwn("[[VIP] ~Bobby -> me] beber: hi"))
    }

    @Test
    fun `vanilla chat matches the sender username, not its decorations`() {
        Assertions.assertTrue(vanilla("chat.type.text", player("beber"), "vanilla"))
        Assertions.assertTrue(vanilla("chat.type.text", player("beber", "§a[VIP]beber★"), "team decorations"))
        Assertions.assertTrue(vanilla("chat.type.text", "§a[VIP] beber", "no insertion"))
        Assertions.assertFalse(vanilla("chat.type.text", "§a[beber] bob", "no insertion"))
        Assertions.assertTrue(vanilla("chat.type.emote", player("beber"), "waves"))
        Assertions.assertTrue(vanilla("chat.type.announcement", player("beber"), "hi"))
        Assertions.assertFalse(vanilla("chat.type.announcement", player("bob"), "beber: hi"))
        Assertions.assertTrue(vanilla("chat.type.team.sent", "[Red]", player("beber", "[Red] beber"), "team"))
        Assertions.assertFalse(vanilla("chat.type.text", player("bob", "[beber]bob"), "hello beber"))
        Assertions.assertFalse(vanilla("chat.type.team.text", "[Red]", player("bob", "[Admin] bob"), "hi beber"))
        Assertions.assertFalse(vanilla("chat.type.text", player("bob", "[beber]bob"), "hello"))
        Assertions.assertFalse(vanilla("commands.message.display.incoming", player("bob", "[Admin] bob"), "hi"))
    }

    private fun vanilla(key: String, vararg args: Any) = OwnMessages.isOwn(translatable(key, *args), "beber")

    //? if > 1.8.9 {
    private fun translatable(key: String, vararg args: Any) = Component.translatable(key, *args)

    private fun player(name: String, display: String = name) = Component.literal(display).withStyle { it.withInsertion(name) }
    //?} else {
    /*private fun translatable(key: String, vararg args: Any) = TranslatableText(key, *args)

    private fun player(name: String, display: String = name) = LiteralText(display).also { it.style.setInsertion(name) }
    *///?}

    @Test
    fun `other messages are ignored`() {
        Assertions.assertFalse(isOwn("§7[MVP+] bob§f: hi beberr"))
        Assertions.assertFalse(isOwn("§7[MVP+] beberr§f: hi"))
        Assertions.assertFalse(isOwn("§b[MVP+] beber joined the lobby!"))
        Assertions.assertFalse(isOwn("§7§o[beber: Set the time to 1000]"))
        Assertions.assertFalse(isOwn("Welcome beber! Rules: be nice"))
        Assertions.assertFalse(isOwn("From now on: no spam"))
        Assertions.assertFalse(isOwn("beber joined. Tip: say hi"))
    }

    @Test
    fun `player lists are ignored`() {
        Assertions.assertFalse(isOwn("There are 2 of a max of 20 players online: beber, bob"))
        Assertions.assertFalse(isOwn("§eParty Leader: §b[MVP§c+§b] bob §a●"))
        Assertions.assertFalse(isOwn("§eParty Members: §a[VIP] beber§a ● §7alice§a ●"))
        Assertions.assertFalse(isOwn("§aONLINE: §bbeber, §7bob"))
        Assertions.assertFalse(isOwn("§6Winner: §bbeber"))
        Assertions.assertFalse(isOwn("alice: hey beber"))
    }

    @Test
    fun `restyling keeps bold through color codes`() {
        Assertions.assertEquals("§b§l[MVP§c§l+§b§l] Beber§f§l: hi", OwnMessages.restyleCodes("§b[MVP§c+§b] Beber§f: hi", false, true))
        Assertions.assertEquals("§r§l[MVP§r§l+] hi", OwnMessages.restyleCodes("§B[MVP§c+] hi", true, true))
        Assertions.assertEquals("§r[MVP§r+§o] hi", OwnMessages.restyleCodes("§b[MVP§R+§o] hi", true, false))
        Assertions.assertEquals("§b hi", OwnMessages.restyleCodes("§b hi", false, false))
    }
}
