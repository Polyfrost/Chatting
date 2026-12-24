package org.polyfrost.chatting.chat

import net.minecraft.ChatFormatting
import net.minecraft.network.chat.Component
import org.polyfrost.chatting.config.ChattingConfig
import org.polyfrost.oneconfig.utils.v1.dsl.mc
//? if > 1.8.9 {
import net.minecraft.network.chat.contents.TranslatableContents
//?} else {
/*import net.minecraft.text.TranslatableText
*///?}

object OwnMessages {

    private val OUTGOING_WHISPER = Regex("^(?:To (?:\\[[^\\]]+] )?\\w{1,16}: |\\[me -> )")
    private val INCOMING_WHISPER = Regex("^\\[[^:]+ -> me] ")
    private val ANGLE_SENDER = Regex("^(?:\\[[^\\]]+] *)*<([^>]+)> ")
    private val TRAILING_TAGS = Regex("(\\s*\\[[^\\]]*])*\\s*$")
    private val SENDER = Regex("^(?:[\\w-]+ > )?(?:\\[[^\\]]+] *|[^\\w\\s\\[][^\\w\\s]* )*(\\w{1,16})$")

    private val VANILLA_SENDER = mapOf(
        "chat.type.text" to 0,
        "chat.type.emote" to 0,
        "chat.type.announcement" to 0,
        "chat.type.team.text" to 1,
        "chat.type.team.sent" to 1,
    )

    fun shouldHighlight(message: Component): Boolean =
        ChattingConfig.highlightOwnMessages && isOwn(message, username())

    fun isOwn(message: Component, name: String): Boolean {
        val (key, args) = translation(message) ?: return isOwn(message.string, name)
        if (key == "commands.message.display.outgoing") return true
        val senderIndex = VANILLA_SENDER[key] ?: return isOwn(message.string, name)
        val sender = args.getOrNull(senderIndex) ?: return false
        val senderName = (sender as? Component)?.style?.insertion ?: senderName(plain(sender))
        return senderName.equals(name, ignoreCase = true)
    }

    fun isOwn(raw: String, name: String): Boolean {
        val text = plain(raw)
        if (OUTGOING_WHISPER.containsMatchIn(text)) return true
        if (INCOMING_WHISPER.containsMatchIn(text)) return false
        val prefix = ANGLE_SENDER.find(text)?.groupValues?.get(1) ?: text.substringBefore(": ", "")
        return senderName(prefix).equals(name, ignoreCase = true)
    }

    private fun senderName(prefix: String): String? =
        SENDER.matchEntire(TRAILING_TAGS.replace(prefix, "").trimStart())?.groupValues?.get(1)

    private fun plain(value: Any): String {
        val text = (value as? Component)?.string ?: value.toString()
        return ChatFormatting.stripFormatting(text) ?: text
    }

    //? if > 1.8.9 {
    private fun username(): String = mc.user.name

    private fun translation(message: Component) = (message.contents as? TranslatableContents)?.let { it.key to it.args }
    //?} else {
    /*private fun username(): String = mc.session.username

    private fun translation(message: Component) = (message as? TranslatableText)?.let { it.key to it.args }
    *///?}
}
