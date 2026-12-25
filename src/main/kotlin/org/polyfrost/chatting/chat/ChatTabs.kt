package org.polyfrost.chatting.chat

import com.google.gson.GsonBuilder
import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonPrimitive
import net.fabricmc.loader.api.FabricLoader
import net.minecraft.client.Minecraft
import net.minecraft.network.chat.Component
import org.apache.logging.log4j.LogManager
import org.polyfrost.chatting.config.ChattingConfig
import org.polyfrost.oneconfig.api.notifications.v1.NotificationType
import org.polyfrost.oneconfig.api.notifications.v1.Notifications
import java.io.IOException
import java.nio.file.Path
import kotlin.io.path.createDirectories
import kotlin.io.path.exists
import kotlin.io.path.moveTo
import kotlin.io.path.name
import kotlin.io.path.readText
import kotlin.io.path.writeText

object ChatTabs {
    private val GSON = GsonBuilder().setPrettyPrinting().create()
    private val LOGGER = LogManager.getLogger("Chatting")

    val tabs = arrayListOf<ChatTab>()
    val currentTabs = arrayListOf<ChatTab>()

    private var initialized = false

    private val tabFile = FabricLoader.getInstance().configDir.resolve("chatting").resolve("chattabs.json")

    fun initialize() {
        if (initialized) return
        initialized = true
        tabFile.parent.createDirectories()
        if (!tabFile.exists()) {
            generateNewFile(tabFile)
        } else {
            val backup = handleFile(tabFile)
            if (backup != null) {
                Notifications.send("Chatting", "Your chat tabs could not be read and were reset. The old file was saved as ${backup.name}.", NotificationType.ERROR)
            }
        }
        tabs.forEach { it.initialize() }
        currentTabs.clear()
        if (tabs.isNotEmpty()) currentTabs.add(tabs[0])
    }

    fun shouldFilter(): Boolean = ChattingConfig.chatTabs && tabs.isNotEmpty()

    fun shouldRender(message: Component): Boolean {
        if (currentTabs.isEmpty()) return true
        for (tab in currentTabs) if (tab.shouldRender(message)) return true
        return false
    }

    fun click(tab: ChatTab, shift: Boolean) {
        if (shift) {
            if (currentTabs.contains(tab)) currentTabs.remove(tab) else currentTabs.add(tab)
        } else {
            currentTabs.clear()
            currentTabs.add(tab)
        }
        refresh()
    }

    fun isSelected(tab: ChatTab): Boolean = currentTabs.contains(tab)

    fun refresh() {
        //? if >=26.2 {
        val chat = Minecraft.getInstance().gui?.hud?.chat ?: return
        //?} else {
        /*val chat = Minecraft.getInstance().gui?.chat ?: return
        *///?}
        chat.`chatting$refresh`()
    }

    fun applyPrefix(message: String): String {
        if (!ChattingConfig.chatTabs || message.startsWith("/")) return message
        val tab = currentTabs.firstOrNull { !it.prefix.isNullOrEmpty() } ?: return message
        return tab.prefix + message
    }

    // returns the backup of the player's file if it had to be reset
    internal fun handleFile(file: Path): Path? {
        try {
            val chatTabJson = GSON.fromJson(file.readText(), ChatTabsJson::class.java)
            if (chatTabJson.version < ChatTabsJson.VERSION) {
                chatTabJson.tabs.forEach {
                    val obj = it.asJsonObject
                    if (chatTabJson.version < 2) applyVersion2Changes(obj)
                    if (chatTabJson.version < 3) applyVersion3Changes(obj)
                    if (chatTabJson.version < 4) applyVersion4Changes(obj)
                    if (chatTabJson.version < 5) applyVersion5Changes(obj)
                    if (chatTabJson.version < 6) applyVersion6Changes(obj)
                    if (chatTabJson.version < 7) applyVersion7Changes(obj)
                }
                chatTabJson.version = ChatTabsJson.VERSION
                file.writeText(GSON.toJson(chatTabJson))
            }
            chatTabJson.tabs.forEach {
                val chatTab = GSON.fromJson(it.toString(), ChatTab::class.java)
                if (chatTab.enabled) tabs.add(chatTab)
            }
        } catch (e: Throwable) {
            LOGGER.error("Failed to read chat tabs, resetting them", e)
            val backup = generateSequence(1) { it + 1 }.map { file.resolveSibling("chattabs.broken-$it.json") }.first { !it.exists() }
            try {
                file.moveTo(backup)
            } catch (e: IOException) {
                LOGGER.error("Failed to back up chat tabs, using the defaults without saving them", e)
                tabs.clear()
                tabs.addAll(defaultTabs())
                return null
            }
            generateNewFile(file)
            return backup
        }
        return null
    }

    private fun applyVersion2Changes(json: JsonObject) {
        json.addProperty("enabled", true)
    }

    private fun applyVersion3Changes(json: JsonObject) {
        json.add("ignore_starts", JsonArray())
        json.add("ignore_contains", JsonArray())
        json.add("ignore_ends", JsonArray())
        json.add("ignore_equals", JsonArray())
        json.add("ignore_regex", JsonArray())
    }

    private fun applyVersion4Changes(json: JsonObject) {
        json.addProperty("color", ChatTab.COLOR)
        json.addProperty("hovered_color", ChatTab.HOVERED_COLOR)
        json.addProperty("selected_color", ChatTab.SELECTED_COLOR)
    }

    private fun applyVersion5Changes(json: JsonObject) {
        json.addProperty("lowercase", false)
    }

    private fun applyVersion6Changes(json: JsonObject) {
        if (json.has("starts")) {
            val starts = json["starts"].asJsonArray
            var detected = false
            starts.iterator().let {
                while (it.hasNext()) {
                    when (it.next().asString) {
                        "To ", "From " -> {
                            detected = true
                            it.remove()
                        }
                    }
                }
            }
            if (detected) {
                json.add(
                    "regex",
                    JsonArray().apply {
                        add(JsonPrimitive("^(?<type>§dTo|§dFrom) (?<prefix>.+): §r(?<message>.*)(?:§r)?\$"))
                    }
                )
                json.remove("unformatted")
                json.addProperty("unformatted", false)
            }
        }
        if (json.has("ends")) {
            val ends = json["ends"].asJsonArray
            var detected = false
            ends.iterator().let {
                while (it.hasNext()) {
                    when (it.next().asString) {
                        "§r§ehas invited you to join their party!" -> {
                            detected = true
                            it.remove()
                        }
                    }
                }
            }
            if (detected) {
                json.add(
                    "contains",
                    JsonArray().apply {
                        add(JsonPrimitive("§r§ehas invited you to join their party!"))
                    }
                )
            }
        }
    }

    private val FILTER_KEYS = listOf(
        "unformatted", "lowercase", "starts", "contains", "ends", "equals", "regex",
        "ignore_starts", "ignore_contains", "ignore_ends", "ignore_equals", "ignore_regex"
    )

    private val legacyDefaults: Map<String, List<JsonObject>> by lazy {
        val json = ChatTabs::class.java.getResourceAsStream("/assets/chatting/legacy_chattabs.json")
            ?.reader()?.use { GSON.fromJson(it, JsonObject::class.java) } ?: return@lazy emptyMap()
        json.entrySet().associate { (name, variants) -> name to variants.asJsonArray.map { it.asJsonObject } }
    }

    private fun filtersOf(json: JsonObject): Map<String, JsonElement> = FILTER_KEYS.mapNotNull { key ->
        val value = json[key]
        val unset = value == null || value.isJsonNull ||
            (value.isJsonArray && value.asJsonArray.size() == 0) ||
            (value.isJsonPrimitive && value.asJsonPrimitive.isBoolean && !value.asBoolean)
        if (unset) null else key to value
    }.toMap()

    internal fun applyVersion7Changes(json: JsonObject) {
        val filters = filtersOf(json)
        val name = legacyDefaults.entries.firstOrNull { (_, variants) -> variants.any { filtersOf(it) == filters } }?.key ?: return
        val replacement = GSON.toJsonTree(defaultTabs().first { it.name == name }).asJsonObject
        FILTER_KEYS.forEach { json.remove(it) }
        FILTER_KEYS.forEach { key -> replacement[key]?.let { json.add(key, it) } }
    }

    private fun generateNewFile(file: Path) {
        tabs.clear()
        val jsonObject = JsonObject()
        jsonObject.add("tabs", generateDefaultTabs())
        jsonObject.addProperty("version", ChatTabsJson.VERSION)
        file.writeText(GSON.toJson(jsonObject))
    }

    private fun generateDefaultTabs(): JsonArray {
        val defaults = defaultTabs()
        tabs.addAll(defaults)
        val jsonArray = JsonArray()
        defaults.forEach { jsonArray.add(GSON.toJsonTree(it)) }
        return jsonArray
    }

    internal fun defaultTabs(): List<ChatTab> = listOf(
        ChatTab(
            true, "ALL", unformatted = false, lowercase = false,
            startsWith = null, contains = null, endsWith = null, equals = null, uncompiledRegex = null,
            ignoreStartsWith = null, ignoreContains = null, ignoreEndsWith = null, ignoreEquals = null, uncompiledIgnoreRegex = null,
            color = ChatTab.COLOR, hoveredColor = ChatTab.HOVERED_COLOR, selectedColor = ChatTab.SELECTED_COLOR, prefix = ""
        ),
        hypixelTab("PARTY", PARTY_PATTERNS, "/pc "),
        hypixelTab("GUILD", GUILD_PATTERNS, "/gc "),
        hypixelTab("PM", PM_PATTERNS, "/r ")
    )

    private fun hypixelTab(name: String, patterns: List<String>, prefix: String) = ChatTab(
        true, name, unformatted = true, lowercase = false,
        startsWith = null, contains = null, endsWith = null, equals = null, uncompiledRegex = patterns,
        ignoreStartsWith = null, ignoreContains = null, ignoreEndsWith = null, ignoreEquals = null, uncompiledIgnoreRegex = null,
        color = ChatTab.COLOR, hoveredColor = ChatTab.HOVERED_COLOR, selectedColor = ChatTab.SELECTED_COLOR, prefix = prefix
    )

    private const val PLAYER = """(?:\[[^\]]+\] )?\w{1,16}"""

    private val PARTY_PATTERNS = listOf(
        """(?:Party|P) > .*""",
        """$PLAYER joined the party\.""",
        """$PLAYER has left the party\.""",
        """You left the party\.""",
        """$PLAYER has been removed from the party\.""",
        """Kicked .+ because they were offline\.""",
        """You are not in a party right now\.""",
        """$PLAYER invited $PLAYER to the party! They have 60 seconds to accept\.""",
        """(?s)(?:-+\n)?$PLAYER has invited you to join (?:their|$PLAYER's) party!(?:\n.*)?""",
        """You have joined $PLAYER's party!""",
        """The party invite (?:to|from) $PLAYER has expired\.?""",
        """$PLAYER has disconnected, they have 5 minutes to rejoin before they are removed from the party\.""",
        """$PLAYER was removed from your party because they disconnected\.?""",
        """The party leader, $PLAYER,? has disconnected, they have 5 minutes to rejoin before the party is disbanded\.""",
        """$PLAYER has disbanded the party!""",
        """The party was disbanded because all invites expired and the party was empty\.?""",
        """The party was transferred to .+""",
        """$PLAYER has promoted $PLAYER to Party (?:Leader|Moderator)""",
        """$PLAYER is now a Party Moderator""",
        """$PLAYER has demoted $PLAYER to Party Member""",
        """You can't demote yourself!""",
        """Party Members \(\d+\)""",
        """Party (?:Leader|Moderators|Members): .*""",
        """$PLAYER (?:enabled|disabled) (?:Private Game|All Invite)""",
        """The party is now muted\. ?""",
        """The party is no longer muted\.""",
        """Only Party Mods, Staff and the Leader will be able to chat\.""",
        """This party is currently muted\.""",
        """There are no offline players to remove\.""",
        """You cannot invite that player(?: since they're not online)?\.""",
        """You are not allowed to invite players\.""",
        """Party Leader, $PLAYER, summoned you to their server\.""",
        """You summoned your party of \d+ to your server\.""",
        """You summoned $PLAYER to your server\.""",
        """The party leader, $PLAYER,? warped you to (?:their house|$PLAYER's house)\.""",
        """SkyBlock Party Warp \(\d+ players?\)""",
        """. $PLAYER warped to your server""",
        """Your party can't queue for .+ because .+ isn't online!""",
        """Your party was split for balancing purposes\.""",
        """You cannot be in a party to play .+!""",
        """You are now in the PARTY channel""",
        """You are not in a party and were moved to the ALL channel\."""
    )

    private val GUILD_PATTERNS = listOf(
        """(?:Guild|G|Officer|O) > .*""",
        """$PLAYER joined the guild!""",
        """$PLAYER left the guild[.!]""",
        """You left the guild\.""",
        """$PLAYER was kicked from the guild by $PLAYER!""",
        """$PLAYER has requested to join the Guild!""",
        """Click here to accept or type /guild accept \w{1,16}!""",
        """(?s)(?:-+\n)?$PLAYER has invited you to join their guild, .+!(?:\n.*)?""",
        """The guild invite from .+ has expired\."""
    )

    private val PM_PATTERNS = listOf(
        """(?:To|From) $PLAYER: .*""",
        """PM [<>] $PLAYER: .*"""
    )
}
