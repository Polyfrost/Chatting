package org.polyfrost.chatting.chat

import net.minecraft.ChatFormatting
import net.minecraft.network.chat.Component
import org.polyfrost.chatting.config.ChattingConfig
import org.polyfrost.oneconfig.utils.v1.dsl.mc
//? if > 1.8.9 {
import net.minecraft.client.resources.sounds.SimpleSoundInstance
import net.minecraft.network.chat.contents.TranslatableContents
import net.minecraft.network.chat.FormattedText
import net.minecraft.network.chat.Style
import net.minecraft.sounds.SoundEvents
import net.minecraft.util.StringDecomposer
import java.util.Optional
//?} else {
/*import net.minecraft.client.sound.instance.SimpleSoundInstance
import net.minecraft.resources.Identifier
import net.minecraft.text.TranslatableText
import net.minecraft.text.LiteralText
*///?}

object ChatPings {

    enum class Kind { NONE, OWN, MENTION, PRIVATE }

    private val PRIVATE_MESSAGE = Regex("^(From (\\[[^\\]]+] )?\\w{1,16}: |\\[\\w{1,16} -> me] )")
    private val COMMAND_FEEDBACK = Regex("^\\[[^\\]]*: ")
    private val TRAILING_TAGS = Regex("(\\s*\\[[^\\]]*])*\\s*$")
    private val SENDER = Regex("^(?:[\\w-]+ > )?(?:\\[[^\\]]+] |[^\\w\\s]+ )*(\\w{1,16})$")

    private val VANILLA_SENDER = mapOf(
        "chat.type.text" to 0,
        "chat.type.emote" to 0,
        "chat.type.team.text" to 1,
        "chat.type.team.sent" to 1,
    )

    private val COLOR_CODE = Regex("§[0-9a-fr]", RegexOption.IGNORE_CASE)

    @JvmField
    var styling = false

    private var mentionName = ""
    private var mention: Regex? = null

    private fun mentionRegex(name: String): Regex {
        if (name != mentionName || mention == null) {
            mention = Regex("(?<!\\w)${Regex.escape(name)}(?!\\w)", RegexOption.IGNORE_CASE)
            mentionName = name
        }
        return mention!!
    }

    fun classify(message: Component, name: String, isPlayer: (String) -> Boolean): Kind {
        val (key, args) = translation(message) ?: return classify(message.string, name, isPlayer)
        if (key == "commands.message.display.incoming") return Kind.PRIVATE
        val senderIndex = VANILLA_SENDER[key] ?: return classify(message.string, name, isPlayer)
        if (name.isEmpty() || args.size <= senderIndex + 1) return Kind.NONE
        val sender = args[senderIndex]
        val senderName = (sender as? Component)?.style?.insertion ?: plain(sender)
        return kind(senderName, plain(args.last()), name)
    }

    fun classify(raw: String, name: String, isPlayer: (String) -> Boolean): Kind {
        val text = plain(raw)
        if (PRIVATE_MESSAGE.containsMatchIn(text)) return Kind.PRIVATE
        if (name.isEmpty() || COMMAND_FEEDBACK.containsMatchIn(text)) return Kind.NONE
        val split = text.indexOf(": ")
        if (split < 0) return Kind.NONE
        val sender = senderName(TRAILING_TAGS.replace(text.substring(0, split), ""), name, isPlayer) ?: return Kind.NONE
        return kind(sender, text.substring(split + 2), name)
    }

    private fun kind(sender: String, content: String, name: String) = when {
        sender.equals(name, ignoreCase = true) -> Kind.OWN
        mentionRegex(name).containsMatchIn(content) -> Kind.MENTION
        else -> Kind.NONE
    }

    private fun plain(value: Any?): String {
        val text = (value as? Component)?.string ?: value.toString()
        return ChatFormatting.stripFormatting(text) ?: text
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
        val kind = classify(message, username()) { mc.connection?.getPlayerInfo(it) != null }
        if (sound && when (kind) {
                Kind.OWN -> config.ownMessageSound
                Kind.MENTION -> config.mentionSound
                Kind.PRIVATE -> config.privateMessageSound
                Kind.NONE -> false
            }
        ) playPing()
        return highlight && kind == Kind.OWN
    }

    fun restyleCodes(text: String, color: Boolean, bold: Boolean): String {
        if (!color && !bold) return text
        return COLOR_CODE.replace(text) { (if (color) "§r" else it.value) + if (bold) "§l" else "" }
    }

    @JvmStatic
    fun textColor(color: Int): Int {
        if (!ChattingConfig.colorOwnMessageText) return color
        return (color and 0xFF000000.toInt()) or (ChattingConfig.ownMessageTextColor.argb and 0xFFFFFF)
    }

    //? if > 1.8.9 {
    @JvmStatic
    fun style(component: FormattedText): FormattedText {
        val color = ChattingConfig.colorOwnMessageText
        val bold = ChattingConfig.boldOwnMessages
        if (!color && !bold) return component
        val rgb = ChattingConfig.ownMessageTextColor.argb and 0xFFFFFF
        val out = Component.empty()
        val run = StringBuilder()
        var runStyle = Style.EMPTY
        fun flush() {
            if (run.isEmpty()) return
            var restyled = runStyle
            if (color) restyled = restyled.withColor(rgb)
            if (bold) restyled = restyled.withBold(true)
            out.append(Component.literal(run.toString()).setStyle(restyled))
            run.setLength(0)
        }
        component.visit(FormattedText.StyledContentConsumer<Unit> { style, text ->
            StringDecomposer.iterateFormatted(text, style) { _, charStyle, codePoint ->
                if (charStyle != runStyle) {
                    flush()
                    runStyle = charStyle
                }
                run.appendCodePoint(codePoint)
                true
            }
            Optional.empty()
        }, Style.EMPTY)
        flush()
        return out
    }

    private fun username(): String = mc.user.name

    private fun translation(message: Component) = (message.contents as? TranslatableContents)?.let { it.key to it.args }

    private fun playPing() = mc.soundManager.play(SimpleSoundInstance.forUI(SoundEvents.EXPERIENCE_ORB_PICKUP, 1f))
    //?} else {
    /*@JvmStatic
    fun style(component: Component): Component {
        val color = ChattingConfig.colorOwnMessageText
        val bold = ChattingConfig.boldOwnMessages && mc.options.chatColors
        if (!color && !bold) return component
        val out: Component = LiteralText("")
        for (part in component) {
            val restyled = part.style.deepCopy()
            if (color) restyled.setColor(null)
            if (bold) restyled.setBold(true)
            out.append(LiteralText(restyleCodes(part.content, color, bold)).setStyle(restyled))
        }
        return out
    }

    private fun username(): String = mc.session.username

    private fun translation(message: Component) = (message as? TranslatableText)?.let { it.key to it.args }

    private fun playPing() = mc.soundManager.play(SimpleSoundInstance.of(Identifier("random.orb"), 1f))
    *///?}
}
