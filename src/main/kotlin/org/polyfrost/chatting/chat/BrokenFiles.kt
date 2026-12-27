package org.polyfrost.chatting.chat

import org.apache.logging.log4j.LogManager
import org.polyfrost.oneconfig.api.notifications.v1.NotificationType
import org.polyfrost.oneconfig.api.notifications.v1.Notifications
import java.io.IOException
import java.nio.file.Path
import kotlin.io.path.exists
import kotlin.io.path.moveTo
import kotlin.io.path.name
import kotlin.io.path.nameWithoutExtension

internal object BrokenFiles {
    private val LOGGER = LogManager.getLogger("Chatting")

    // when this returns false the player's file is still in place, so it must not be overwritten
    fun moveAside(file: Path, content: String, cause: Throwable): Boolean {
        LOGGER.error("Failed to read {}, resetting it", file.name, cause)
        val backup = generateSequence(1) { it + 1 }
            .map { file.resolveSibling("${file.nameWithoutExtension}.broken-$it.json") }
            .first { !it.exists() }
        val moved = try {
            file.moveTo(backup)
            true
        } catch (e: IOException) {
            LOGGER.error("Failed to back up {}, leaving it alone", file.name, e)
            false
        }
        Notifications.send(
            "Chatting",
            if (moved) {
                "Your $content could not be read, so a new file was created. The old one was saved as ${backup.name}."
            } else {
                "Your $content could not be read or backed up. Any changes you make now are lost when the game closes."
            },
            NotificationType.ERROR,
            // the loading screen would use up the normal duration
            persistent = true
        )
        return moved
    }
}
