package org.polyfrost.chatting.chat

import net.minecraft.ChatFormatting
import net.minecraft.network.chat.Component
import org.polyfrost.chatting.config.ChattingConfig
import org.polyfrost.oneconfig.utils.v1.dsl.mc
//? if > 1.8.9 {
import net.minecraft.network.chat.FormattedText
import net.minecraft.network.chat.Style
import net.minecraft.network.chat.contents.TranslatableContents
import net.minecraft.util.StringDecomposer
import java.util.Optional
//?} else {
/*import net.minecraft.text.LiteralText
import net.minecraft.text.TranslatableText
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

    private val COLOR_CODE = Regex("§[0-9a-fr]", RegexOption.IGNORE_CASE)

    @JvmField
    var styling = false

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
        //~ if >=26.4 'component.visit(' -> 'component.visitUnbounded('
        component.visitUnbounded(FormattedText.StyledContentConsumer<Unit> { style, text ->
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
    *///?}
}
