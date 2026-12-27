package org.polyfrost.chatting.chat

import com.google.gson.Gson
import com.google.gson.JsonObject
import net.fabricmc.loader.api.FabricLoader
import org.polyfrost.chatting.config.ChattingConfig
import java.nio.file.Path
import kotlin.io.path.createDirectories
import kotlin.io.path.exists
import kotlin.io.path.readText
import kotlin.io.path.writeText

object ChatShortcuts {

    private val gson = Gson()

    private val shortcutsFile = FabricLoader.getInstance().configDir.resolve("chatting").resolve("chatshortcuts.json")

    private var initialized = false

    /** sorted longest first so a longer shortcut wins over a prefix of it */
    val shortcuts = object : ArrayList<Pair<String, String>>() {
        private val comparator = Comparator<Pair<String, String>> { o1, o2 -> o2.first.length.compareTo(o1.first.length) }

        override fun add(element: Pair<String, String>): Boolean {
            val value = super.add(element)
            sortWith(comparator)
            return value
        }
    }

    fun initialize() {
        if (initialized) return
        initialized = true
        shortcutsFile.parent.createDirectories()
        load(shortcutsFile)
    }

    internal fun load(file: Path) {
        shortcuts.clear()
        val obj = read(file) ?: return
        for (entry in obj.entrySet()) shortcuts.add(entry.key to entry.value.asString)
        if (!file.exists()) file.writeText(obj.toString())
    }

    // null if the file is unreadable and could not be backed up, so it must not be written
    private fun read(file: Path): JsonObject? {
        if (file.exists()) {
            try {
                val obj = gson.fromJson(file.readText(), JsonObject::class.java)
                // throws if a value isn't text
                for (entry in obj.entrySet()) {
                    val _ = entry.value.asString
                }
                return obj
            } catch (e: Throwable) {
                if (!BrokenFiles.moveAside(file, "chat shortcuts", e)) return null
            }
        }
        return JsonObject().apply { shortcuts.forEach { addProperty(it.first, it.second) } }
    }

    fun writeShortcut(key: String, value: String) {
        shortcuts.removeIf { it.first.equals(key, ignoreCase = true) }
        shortcuts.add(key to value)
        val obj = read(shortcutsFile) ?: return
        obj.entrySet().map { it.key }.filter { it.equals(key, ignoreCase = true) }.forEach { obj.remove(it) }
        obj.addProperty(key, value)
        shortcutsFile.writeText(obj.toString())
    }

    fun removeShortcut(key: String) {
        shortcuts.removeIf { it.first == key }
        val obj = read(shortcutsFile) ?: return
        obj.remove(key)
        shortcutsFile.writeText(obj.toString())
    }

    /** the leading slash is preserved so vanilla still routes the expansion through the command packet */
    fun handleSentCommand(message: String): String {
        if (!ChattingConfig.chatShortcuts || !message.startsWith("/")) return message
        val command = message.substring(1)
        shortcuts.forEach {
            val alias = it.first
            if (command.startsWith(alias, ignoreCase = true) && (command.length == alias.length || command[alias.length] == ' ')) {
                return "/" + it.second + command.substring(alias.length)
            }
        }
        return message
    }
}
