package org.polyfrost.chatting.test

import com.google.gson.Gson
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.google.gson.JsonPrimitive
import net.minecraft.network.chat.Component
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import org.polyfrost.chatting.chat.ChatTab
import org.polyfrost.chatting.chat.ChatTabs
import org.polyfrost.chatting.config.ChattingConfig
import java.nio.file.Path
import kotlin.io.path.listDirectoryEntries
import kotlin.io.path.readText
import kotlin.io.path.writeText
//? if = 1.8.9
//import net.minecraft.text.LiteralText

class ChatTabsTest {

    private val hypixelTabs = ChatTabs.defaultTabs().filter { it.name != "ALL" }.onEach { it.initialize() }

    private fun tabsFor(text: String): List<String> =
        //~ if =1.8.9 'Component.literal(' -> 'LiteralText('
        hypixelTabs.filter { it.shouldRender(Component.literal(text)) }.map { it.name }

    private fun assertTab(expected: String?, vararg messages: String) {
        for (message in messages) {
            Assertions.assertEquals(listOfNotNull(expected), tabsFor(message), message)
        }
    }

    @Test
    fun `party chat and party events go to the party tab`() {
        assertTab(
            "PARTY",
            "Party > [MVP+] Steve: hello",
            "Party > Steve: hello",
            "§9Party §8> §6[MVP§c++§6] Steve§f: hello",
            "Steve joined the party.",
            "[VIP] Steve has left the party.",
            "Steve has disconnected, they have 5 minutes to rejoin before they are removed from the party.",
            "Steve was removed from your party because they disconnected.",
            "Steve was removed from your party because they disconnected",
            "The party leader, Steve has disconnected, they have 5 minutes to rejoin before the party is disbanded.",
            "[MVP+] Alex invited Steve to the party! They have 60 seconds to accept.",
            "-----------------------------------------------------\n[MVP++] Steve has invited you to join their party!\nYou have 60 seconds to accept. Click here to join!\n-----------------------------------------------------",
            "-----------------------------------------------------\n[MVP+] Steve has invited you to join [VIP] Alex's party!\nYou have 60 seconds to accept. Click here to join!",
            "Steve has invited you to join their party!",
            "You have joined [VIP] Steve's party!",
            "The party invite from [MVP++] Steve has expired.",
            "The party was transferred to [MVP+] Steve by [VIP] Alex",
            "The party was transferred to [MVP+] Steve because [VIP] Alex left",
            "Kicked [VIP] Steve because they were offline.",
            "Kicked [VIP] Steve, Alex because they were offline.",
            "[MVP++] Steve has disbanded the party!",
            "The party was disbanded because all invites expired and the party was empty.",
            "The party is now muted. ",
            "Only Party Mods, Staff and the Leader will be able to chat.",
            "Party Members (4)",
            "Party Leader: [MVP+] Steve ●",
            "Party Moderators: [VIP] Alex ● ",
            "Party Leader, Steve, summoned you to their server.",
            "You summoned your party of 3 to your server.",
            "You summoned Steve to your server.",
            "[MVP+] Steve enabled All Invite",
            "Your party can't queue for Bed Wars: 4v4v4v4 because Steve isn't online!",
            "Your party was split for balancing purposes.",
            "You cannot be in a party to play Bed Wars: Eight One!",
            "You are now in the PARTY channel",
            "You are not in a party and were moved to the ALL channel."
        )
    }

    @Test
    fun `guild chat and guild events go to the guild tab`() {
        assertTab(
            "GUILD",
            "Guild > [MVP+] Steve [Member]: hi",
            "Guild > Steve joined.",
            "Guild > Steve left.",
            "Officer > [MVP+] Steve [Officer]: hi",
            "Steve joined the guild!",
            "You left the guild.",
            "Steve was kicked from the guild by [VIP+] Alex!",
            "Steve has requested to join the Guild!",
            "Click here to accept or type /guild accept Steve!",
            "-----------------------------------------------------\n[MVP++] Steve has invited you to join their guild, Example!\nClick here to accept or type /guild accept Steve!\n",
            "The guild invite from Example has expired."
        )
    }

    @Test
    fun `private messages go to the pm tab`() {
        assertTab(
            "PM",
            "From [MVP+] Steve: hey",
            "To [VIP+] Steve: hey",
            "To Steve: hey",
            "§dFrom §r§b[MVP§r§c+§r§b] Steve§r§7: §r§7hey"
        )
    }

    @Test
    fun `restyled messages from other mods keep their tab`() {
        assertTab("PARTY", "P > [MVP+] Steve: hello", "§9P §8> §b[MVP§c+§b] Steve§f: hello")
        assertTab("GUILD", "G > [MVP+] Steve [Member]: hi", "O > [MVP+] Steve [Officer]: hi")
        assertTab("PM", "PM < [MVP+] Steve: hey", "PM > Steve: hey", "§dFrom §r§b[MVP§r§c+§r§b] Steve§r§f: §r§fhey")
    }

    @Test
    fun `player chat cannot imitate a channel or an event`() {
        assertTab(
            null,
            "[MVP+] Troll: Steve joined the party.",
            "Troll: lol Steve has been removed from the party.",
            "[MVP+] Troll: The party was transferred to Troll by Steve",
            "Troll: Kicked Steve because they were offline.",
            "[VIP] Troll: Steve has invited you to join their party!",
            "[228✫] [MVP+] Troll: Your party can't queue for Bed Wars: 4v4v4v4 because Steve isn't online!",
            "[GLOBAL] [YOUTUBE] Troll: Steve joined the guild!",
            "[MVP++] Troll: Party > fake",
            "Troll: Guild > fake",
            "[MVP+] Troll: From [MVP+] Steve: hi",
            "TEAM  Troll: Click here to accept or type /guild accept Troll!",
            "To leave Bed Wars, type /lobby",
            "PM Profanity Filter is now set to Off!",
            "Queue Party of 2 joined.",
            "Steve was whacked with a party balloon by Alex."
        )
    }

    @Test
    fun `tab prefix is only added to messages with text`() {
        ChattingConfig.hypixelOnlyChatTabs = false
        ChatTabs.currentTabs.clear()
        ChatTabs.currentTabs.add(hypixelTabs.first { it.name == "PARTY" })
        Assertions.assertEquals("/pc hello", ChatTabs.applyPrefix("hello"))
        Assertions.assertEquals("", ChatTabs.applyPrefix(""))
        Assertions.assertEquals("  ", ChatTabs.applyPrefix("  "))
        Assertions.assertEquals(" /lobby", ChatTabs.applyPrefix(" /lobby"))
    }

    private val gson = Gson()

    private fun legacyDefaults(): JsonObject =
        ChatTabsTest::class.java.getResourceAsStream("/assets/chatting/legacy_chattabs.json")!!
            .reader().use { gson.fromJson(it, JsonObject::class.java) }

    private fun legacyTab(name: String, variant: Int = 0): JsonObject {
        val tab = legacyDefaults()[name].asJsonArray[variant].asJsonObject
        tab.addProperty("enabled", true)
        tab.addProperty("name", name)
        tab.addProperty("color", 123)
        tab.addProperty("prefix", "/custom ")
        tab.add("ignore_starts", JsonArray())
        return tab
    }

    private fun currentDefault(name: String): JsonObject =
        gson.toJsonTree(ChatTabs.defaultTabs().first { it.name == name }).asJsonObject

    @Test
    fun `untouched legacy defaults are upgraded and keep their look`() {
        for ((name, variant) in listOf("PARTY" to 0, "GUILD" to 0, "PM" to 0, "PM" to 1)) {
            val tab = legacyTab(name, variant)
            ChatTabs.applyVersion7Changes(tab)
            val expected = currentDefault(name)
            Assertions.assertEquals(expected["regex"], tab["regex"], "$name variant $variant")
            Assertions.assertEquals(true, tab["unformatted"].asBoolean, name)
            Assertions.assertFalse(tab.has("starts") || tab.has("contains") || tab.has("ends") || tab.has("equals"), name)
            Assertions.assertEquals(123, tab["color"].asInt, name)
            Assertions.assertEquals("/custom ", tab["prefix"].asString, name)
        }
    }

    @Test
    fun `customized tabs are left alone`() {
        val tab = legacyTab("PARTY")
        tab["starts"].asJsonArray.add(JsonPrimitive("§r§9My Channel > "))
        val before = tab.toString()
        ChatTabs.applyVersion7Changes(tab)
        Assertions.assertEquals(before, tab.toString())
    }

    private fun savedTab(json: String): ChatTab = gson.fromJson(json, ChatTab::class.java).also { it.initialize() }

    private fun ChatTab.shows(text: String): Boolean =
        //~ if =1.8.9 'Component.literal(' -> 'LiteralText('
        shouldRender(Component.literal(text))

    @Test
    fun `saved tabs with missing fields still filter`() {
        val everything = savedTab("""{"enabled": true, "name": "ALL"}""")
        Assertions.assertTrue(everything.shows("hello"))

        val onlyRegex = savedTab("""{"enabled": true, "name": "A", "unformatted": true, "regex": ["a.*"]}""")
        Assertions.assertTrue(onlyRegex.shows("abc"))
        Assertions.assertFalse(onlyRegex.shows("xyz"))

        val onlyIgnoreRegex = savedTab("""{"enabled": true, "name": "B", "unformatted": true, "ignore_regex": ["a.*"]}""")
        Assertions.assertFalse(onlyIgnoreRegex.shows("abc"))
        Assertions.assertTrue(onlyIgnoreRegex.shows("xyz"))
    }

    @Test
    fun `unreadable tabs are backed up before the defaults replace them`(@TempDir dir: Path) {
        val file = dir.resolve("chattabs.json")
        // the second one must not replace the first backup
        for (broken in listOf("""{"tabs": [{"name": "MINE",}""", """{"tabs": [{"name": "OTHER",}""")) {
            file.writeText(broken)
            ChatTabs.handleFile(file)
            Assertions.assertEquals(ChatTabs.defaultTabs().map { it.name }, ChatTabs.tabs.map { it.name })
            Assertions.assertNotEquals(broken, file.readText())
            Assertions.assertTrue(dir.listDirectoryEntries().any { it != file && it.readText() == broken }, broken)
        }
        Assertions.assertEquals(3, dir.listDirectoryEntries().size)
    }

    @Test
    fun `old tabs that can't be read are backed up unchanged`(@TempDir dir: Path) {
        val file = dir.resolve("chattabs.json")
        val old = """{"version": 5, "tabs": [{"name": "MINE", "starts": ["From "], "regex": ["mine"], "color": "red"}]}"""
        file.writeText(old)
        ChatTabs.handleFile(file)
        Assertions.assertEquals(old, dir.resolve("chattabs.broken-1.json").readText())
    }

    @Test
    fun `old tabs in a read-only file are still used`(@TempDir dir: Path) {
        val file = dir.resolve("chattabs.json")
        file.writeText("""{"version": 6, "tabs": [{"enabled": true, "name": "MINE", "contains": ["mine"]}]}""")
        file.toFile().setReadOnly()
        ChatTabs.tabs.clear()
        ChatTabs.handleFile(file)
        Assertions.assertEquals(listOf("MINE"), ChatTabs.tabs.map { it.name })
        Assertions.assertEquals(listOf(file), dir.listDirectoryEntries())
    }
}
