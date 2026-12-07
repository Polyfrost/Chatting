package org.polyfrost.chatting.chat

import net.minecraft.ChatFormatting
import net.minecraft.network.chat.Component
import org.polyfrost.chatting.config.ChattingConfig
import org.polyfrost.oneconfig.utils.v1.dsl.mc
import java.util.Collections
import java.util.WeakHashMap
//? if > 1.8.9 {
import net.minecraft.client.resources.sounds.SimpleSoundInstance
import net.minecraft.sounds.SoundEvents
//?} else {
/*import net.minecraft.client.sound.instance.SimpleSoundInstance
import net.minecraft.resources.Identifier
*///?}

object ChatPings {

    enum class Kind { NONE, OWN, MENTION, PRIVATE }

    private val PRIVATE_MESSAGE = Regex("^(From |\\S+ whispers to you: |\\[\\S+ -> me] )")

    private val ownLines: MutableSet<Any> = Collections.synchronizedSet(Collections.newSetFromMap(WeakHashMap()))

    fun classify(raw: String, name: String): Kind {
        val text = ChatFormatting.stripFormatting(raw) ?: raw
        if (PRIVATE_MESSAGE.containsMatchIn(text)) return Kind.PRIVATE
        val split = if (text.startsWith("<")) text.indexOf("> ") else text.indexOf(": ")
        if (split < 0 || name.isEmpty()) return Kind.NONE
        val word = Regex("(?<!\\w)${Regex.escape(name)}(?!\\w)", RegexOption.IGNORE_CASE)
        return when {
            word.containsMatchIn(text.substring(0, split)) -> Kind.OWN
            word.containsMatchIn(text.substring(split + 2)) -> Kind.MENTION
            else -> Kind.NONE
        }
    }

    fun onMessage(message: Component, refreshing: Boolean): Boolean {
        if (!ChattingConfig.modEnabled) return false
        val kind = classify(message.string, username())
        if (!refreshing) {
            val ping = when (kind) {
                Kind.OWN -> ChattingConfig.ownMessageSound
                Kind.MENTION -> ChattingConfig.mentionSound
                Kind.PRIVATE -> ChattingConfig.privateMessageSound
                Kind.NONE -> false
            }
            if (ping) playPing()
        }
        return kind == Kind.OWN
    }

    fun tag(line: Any, own: Boolean) {
        if (own) ownLines.add(line) else ownLines.remove(line)
    }

    fun isOwn(line: Any): Boolean = ChattingConfig.highlightOwnMessages && ownLines.contains(line)

    //? if > 1.8.9 {
    private fun username(): String = mc.user.name

    private fun playPing() = mc.soundManager.play(SimpleSoundInstance.forUI(SoundEvents.EXPERIENCE_ORB_PICKUP, 1f))
    //?} else {
    /*private fun username(): String = mc.session.username

    private fun playPing() = mc.soundManager.play(SimpleSoundInstance.of(Identifier("random.orb"), 1f))
    *///?}
}
