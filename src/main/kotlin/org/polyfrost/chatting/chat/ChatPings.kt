package org.polyfrost.chatting.chat

import net.minecraft.ChatFormatting
import net.minecraft.network.chat.Component
import org.polyfrost.chatting.config.ChattingConfig
import org.polyfrost.oneconfig.utils.v1.dsl.mc
//? if > 1.8.9 {
import net.minecraft.client.resources.sounds.SimpleSoundInstance
import net.minecraft.sounds.SoundEvents
//?} else {
/*import net.minecraft.client.sound.instance.SimpleSoundInstance
import net.minecraft.resources.Identifier
*///?}

object ChatPings {

    enum class Kind { NONE, OWN, MENTION, PRIVATE }

    private val PRIVATE_MESSAGE = Regex("^(From (\\[[^\\]]+] )?\\w{1,16}: |\\w{1,16} whispers to you: |\\[\\w{1,16} -> me] )")
    private val COMMAND_FEEDBACK = Regex("^\\[[^\\]]*: ")
    private val TRAILING_TAGS = Regex("(\\s*\\[[^\\]]*])*\\s*$")
    private val SENDER = Regex("^(?:[\\w-]+ > )?(?:\\[[^\\]]+] |[^\\w\\s]+ )*(\\w{1,16})$")

    private var mentionName = ""
    private var mention: Regex? = null

    private fun mentionRegex(name: String): Regex {
        if (name != mentionName || mention == null) {
            mention = Regex("(?<!\\w)${Regex.escape(name)}(?!\\w)", RegexOption.IGNORE_CASE)
            mentionName = name
        }
        return mention!!
    }

    fun classify(raw: String, name: String, isPlayer: (String) -> Boolean): Kind {
        val text = ChatFormatting.stripFormatting(raw) ?: raw
        if (PRIVATE_MESSAGE.containsMatchIn(text)) return Kind.PRIVATE
        if (name.isEmpty() || COMMAND_FEEDBACK.containsMatchIn(text)) return Kind.NONE
        val vanilla = text.startsWith("<")
        val split = if (vanilla) text.indexOf("> ") else text.indexOf(": ")
        if (split < 0) return Kind.NONE
        val prefix = TRAILING_TAGS.replace(text.substring(if (vanilla) 1 else 0, split), "")
        val sender = if (vanilla) prefix else senderName(prefix, name, isPlayer) ?: return Kind.NONE
        if (sender.substringAfterLast(' ').equals(name, ignoreCase = true)) return Kind.OWN
        return if (mentionRegex(name).containsMatchIn(text.substring(split + 2))) Kind.MENTION else Kind.NONE
    }

    private fun senderName(prefix: String, name: String, isPlayer: (String) -> Boolean): String? {
        val sender = SENDER.matchEntire(prefix)?.groupValues?.get(1) ?: return null
        if (sender == prefix && !sender.equals(name, ignoreCase = true) && !isPlayer(sender)) return null
        return sender
    }

    fun onMessage(message: Component, refreshing: Boolean, replacing: Boolean): Boolean {
        val config = ChattingConfig
        if (!config.modEnabled) return false
        val highlight = config.highlightOwnMessages
        val sound = !refreshing && !replacing && (config.ownMessageSound || config.mentionSound || config.privateMessageSound)
        if (!highlight && !sound) return false
        val kind = classify(message.string, username()) { mc.connection?.getPlayerInfo(it) != null }
        if (sound && when (kind) {
                Kind.OWN -> config.ownMessageSound
                Kind.MENTION -> config.mentionSound
                Kind.PRIVATE -> config.privateMessageSound
                Kind.NONE -> false
            }
        ) playPing()
        return highlight && kind == Kind.OWN
    }

    //? if > 1.8.9 {
    private fun username(): String = mc.user.name

    private fun playPing() = mc.soundManager.play(SimpleSoundInstance.forUI(SoundEvents.EXPERIENCE_ORB_PICKUP, 1f))
    //?} else {
    /*private fun username(): String = mc.session.username

    private fun playPing() = mc.soundManager.play(SimpleSoundInstance.of(Identifier("random.orb"), 1f))
    *///?}
}
