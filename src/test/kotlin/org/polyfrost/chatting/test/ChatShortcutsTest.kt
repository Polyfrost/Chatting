package org.polyfrost.chatting.test

import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import org.polyfrost.chatting.chat.ChatShortcuts
import java.nio.file.Path
import kotlin.io.path.listDirectoryEntries
import kotlin.io.path.readText
import kotlin.io.path.writeText

class ChatShortcutsTest {

    @Test
    fun `unreadable shortcuts are backed up before they are reset`(@TempDir dir: Path) {
        val file = dir.resolve("chatshortcuts.json")
        for (broken in listOf("""{"gg": "good game",, }""", """{"gg": "good game", "wp": {}}""")) {
            file.writeText(broken)
            ChatShortcuts.load(file)
            Assertions.assertTrue(ChatShortcuts.shortcuts.isEmpty(), broken)
            Assertions.assertEquals("{}", file.readText())
            Assertions.assertTrue(dir.listDirectoryEntries().any { it.readText() == broken }, broken)
        }
        Assertions.assertEquals(3, dir.listDirectoryEntries().size)
    }

    @Test
    fun `readable shortcuts are loaded and the file is left alone`(@TempDir dir: Path) {
        val file = dir.resolve("chatshortcuts.json")
        val saved = """{"gg": "good game", "ggwp": "well played"}"""
        file.writeText(saved)
        ChatShortcuts.load(file)
        Assertions.assertEquals(listOf("ggwp" to "well played", "gg" to "good game"), ChatShortcuts.shortcuts.toList())
        Assertions.assertEquals(saved, file.readText())
        Assertions.assertEquals(listOf(file), dir.listDirectoryEntries())
    }
}
