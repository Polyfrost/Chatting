package org.polyfrost.chatting.chat

//? if = 1.8.9 {
/*import net.minecraft.client.gui.Font
import net.minecraft.client.render.TextRenderUtils
import net.minecraft.network.chat.Component
import net.minecraft.text.LiteralText
import org.polyfrost.chatting.config.ChattingConfig
import org.polyfrost.compose.backend.PolyCompose
import org.polyfrost.compose.minecraft.platform.McWindow
import org.polyfrost.compose.minecraft.render.gl.GlHost
import org.polyfrost.compose.minecraft.render.gl.GlRenderer
import org.polyfrost.compose.minecraft.render.gl.StoredGLState
import org.polyfrost.compose.render.FontManager
import org.polyfrost.compose.render.PolyFont
import org.polyfrost.compose.render.PolyRenderer
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.ceil
*///?}

object PoppinsChat {
    //? if = 1.8.9 {
    /*private const val SIZE = 8f
    private const val SHADOW_OFFSET = 0.5f
    private const val BASELINE = 6.5f
    private const val CODES = "0123456789abcdefklmnor"
    private const val LAYOUTS_KEPT = 512
    private const val STEPS_KEPT = 65536
    private const val NO_GLYPH = -1

    private val COLORS = intArrayOf(
        0x000000, 0x0000AA, 0x00AA00, 0x00AAAA, 0xAA0000, 0xAA00AA, 0xFFAA00, 0xAAAAAA,
        0x555555, 0x5555FF, 0x55FF55, 0x55FFFF, 0xFF5555, 0xFF55FF, 0xFFFF55, 0xFFFFFF,
    )

    private val OUTLINE = floatArrayOf(-1f, -1f, 0f, -1f, 1f, -1f, -1f, 0f, 1f, 0f, -1f, 1f, 0f, 1f, 1f, 1f)

    private val fonts = arrayOf(
        PolyFont("poppins", SIZE),
        PolyFont("poppins-bold", SIZE),
        PolyFont("poppins-italic", SIZE),
        PolyFont("poppins-bold-italic", SIZE),
    )

    private val steps = Array(fonts.size) { ConcurrentHashMap<Long, Float>() }
    @Volatile
    private var stepRevision = -1
    @Volatile
    private var wrapRevision = -1

    @JvmStatic
    val enabled: Boolean
        get() = ChattingConfig.chatFont == 1 && GlHost.legacyGl

    @JvmStatic
    val revision: Int
        get() = FontManager.revision

    @JvmStatic
    fun width(text: String): Int {
        val cursor = Cursor()
        scan(cursor, text)
        return ceil(cursor.x).toInt()
    }

    @JvmStatic
    fun wrapText(text: Component, maxWidth: Int, font: Font, trimSpace: Boolean, forceColor: Boolean): List<Component> {
        if (!enabled) return TextRenderUtils.wrapText(text, maxWidth, font, trimSpace, forceColor)
        checkStepRevision()
        wrapRevision = stepRevision
        val limit = maxWidth.toFloat()
        val cursor = Cursor()
        val lines = ArrayList<Component>()
        val parts = ArrayList<Component>()
        for (part in text) parts.add(part)
        var line: Component = LiteralText("")
        var x = 0f
        var i = 0
        while (i < parts.size) {
            val part = parts[i]
            val style = part.style
            var content = part.content
            var breakLine = false
            val newline = content.indexOf('\n')
            if (newline >= 0) {
                parts.add(i + 1, LiteralText(content.substring(newline + 1)).setStyle(style.deepCopy()))
                content = content.substring(0, newline)
                breakLine = true
            }
            val prefix = style.asString()
            var piece = TextRenderUtils.prepareText(prefix + content, forceColor)
            var end = advance(cursor, x, prefix, piece, 0, piece.length)
            if (end > limit) {
                advance(cursor, x, prefix, piece, 0, 0)
                var fit = scan(cursor, piece, 0, piece.length, limit)
                if (fit == 0 && x == 0f) fit = firstGlyphEnd(piece)
                var head = piece.substring(0, fit)
                if (fit < piece.length) {
                    var tail = piece.substring(fit)
                    val space = head.lastIndexOf(' ')
                    if (space >= 0 && advance(cursor, 0f, prefix, piece, 0, space) > 0f) {
                        head = piece.substring(0, space)
                        tail = piece.substring(if (trimSpace) space + 1 else space)
                    } else if (x > 0f && ' ' !in piece) {
                        head = ""
                        tail = piece
                    }
                    parts.add(i + 1, LiteralText(tail).setStyle(style.deepCopy()))
                }
                piece = head
                end = advance(cursor, x, prefix, piece, 0, piece.length)
                breakLine = true
            }
            if (end <= limit || x == 0f) {
                x = end
                line.append(LiteralText(piece).setStyle(style.deepCopy()))
            } else {
                breakLine = true
            }
            if (breakLine) {
                lines.add(line)
                x = 0f
                line = LiteralText("")
            }
            i++
        }
        lines.add(line)
        return lines
    }

    @JvmStatic
    fun componentAt(line: Component, start: Float, x: Int): Component? {
        val cursor = Cursor()
        var end = start
        for (part in line) {
            val content = part.content
            end = advance(cursor, end, part.style.asString(), content, 0, content.length)
            if (part is LiteralText && end > x) return part
        }
        return null
    }

    private fun advance(cursor: Cursor, x: Float, prefix: String, text: String, from: Int, to: Int): Float {
        cursor.reset(x)
        scan(cursor, prefix)
        scan(cursor, text, from, to)
        return cursor.x
    }

    private fun firstGlyphEnd(text: String): Int {
        var i = 0
        while (i + 1 < text.length && text[i] == '§') i += 2
        return if (i < text.length) i + Character.charCount(text.codePointAt(i)) else text.length
    }

    private fun scan(cursor: Cursor, text: String, from: Int = 0, to: Int = text.length, limit: Float = Float.POSITIVE_INFINITY): Int {
        var i = from
        while (i < to) {
            if (text[i] == '§' && i + 1 < text.length) {
                cursor.style.apply(text[i + 1])
                cursor.prev = NO_GLYPH
                i += 2
                continue
            }
            val cp = text.codePointAt(i)
            val next = cursor.x + step(cursor.style.variant, cursor.prev, cp)
            if (next > limit) break
            cursor.x = next
            cursor.prev = cp
            i += Character.charCount(cp)
        }
        return i
    }

    private fun step(variant: Int, prev: Int, cp: Int): Float {
        checkStepRevision()
        val map = steps[variant]
        val key = (prev.toLong() shl 32) or (cp.toLong() and 0xFFFFFFFFL)
        map[key]?.let { return it }
        val font = fonts[variant]
        val glyph = String(Character.toChars(cp))
        val value = if (prev == NO_GLYPH) {
            font.measureTextWidth(glyph)
        } else {
            val before = String(Character.toChars(prev))
            font.measureTextWidth(before + glyph) - font.measureTextWidth(before)
        }
        if (map.size >= STEPS_KEPT) map.clear()
        map[key] = value
        return value
    }

    private fun checkStepRevision() {
        if (FontManager.revision == stepRevision) return
        synchronized(steps) {
            val revision = FontManager.revision
            if (revision == stepRevision) return
            PolyCompose.install()
            for (map in steps) map.clear()
            stepRevision = revision
        }
    }

    private class Cursor {
        var x = 0f
        var prev = NO_GLYPH
        val style = Style()

        fun reset(x: Float) {
            this.x = x
            prev = NO_GLYPH
            style.reset()
        }
    }

    private class Style {
        var color = -1
        var bold = false
        var italic = false
        var underline = false
        var strikethrough = false

        val variant: Int get() = (if (bold) 1 else 0) + (if (italic) 2 else 0)

        fun reset() {
            color = -1
            clearFormat()
        }

        private fun clearFormat() {
            bold = false
            italic = false
            underline = false
            strikethrough = false
        }

        fun apply(code: Char) {
            val lower = code.lowercaseChar()
            val index = CODES.indexOf(lower)
            when {
                index < 16 -> {
                    color = COLORS[if (index < 0) 15 else index]
                    clearFormat()
                }
                lower == 'l' -> bold = true
                lower == 'm' -> strikethrough = true
                lower == 'n' -> underline = true
                lower == 'o' -> italic = true
                lower == 'r' -> reset()
            }
        }
    }

    private class Run(
        val text: String,
        val x: Float,
        val width: Float,
        val variant: Int,
        val color: Int,
        val underline: Boolean,
        val strikethrough: Boolean,
    )

    private class Layout(val runs: Array<Run>, val width: Float)

    private val layouts = object : LinkedHashMap<String, Layout>(64, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, Layout>): Boolean = size > LAYOUTS_KEPT
    }
    private var layoutRevision = -1

    private fun layout(text: String): Layout {
        val revision = FontManager.revision
        if (revision != layoutRevision) {
            layouts.clear()
            layoutRevision = revision
        }
        return layouts[text] ?: buildLayout(text).also { layouts[text] = it }
    }

    private fun buildLayout(text: String): Layout {
        val runs = ArrayList<Run>()
        val cursor = Cursor()
        var i = 0
        while (i < text.length) {
            var end = i
            while (end < text.length && !(text[end] == '§' && end + 1 < text.length)) end++
            if (end > i) {
                val style = cursor.style
                val x = cursor.x
                scan(cursor, text, i, end)
                runs += Run(text.substring(i, end), x, cursor.x - x, style.variant, style.color, style.underline, style.strikethrough)
            }
            if (end >= text.length) break
            cursor.style.apply(text[end + 1])
            cursor.prev = NO_GLYPH
            i = end + 2
        }
        return Layout(runs.toTypedArray(), cursor.x)
    }

    private fun drawLine(renderer: PolyRenderer, text: String, x: Float, y: Float, color: Int, shadow: Boolean, outline: Boolean) {
        var argb = color
        if (argb and 0xFC000000.toInt() == 0) argb = argb or 0xFF000000.toInt()
        val alpha = argb and 0xFF000000.toInt()
        val base = argb and 0xFFFFFF
        val baseline = y + BASELINE
        val runs = layout(text).runs
        if (outline) {
            for (o in OUTLINE.indices step 2) {
                for (run in runs) drawRun(renderer, run, x + OUTLINE[o], baseline + OUTLINE[o + 1], alpha)
            }
        }
        if (shadow) {
            for (run in runs) {
                val rgb = if (run.color < 0) base else run.color
                drawRun(renderer, run, x + SHADOW_OFFSET, baseline + SHADOW_OFFSET, alpha or ((rgb and 0xFCFCFC) shr 2))
            }
        }
        for (run in runs) {
            drawRun(renderer, run, x, baseline, alpha or (if (run.color < 0) base else run.color))
        }
    }

    private fun drawRun(renderer: PolyRenderer, run: Run, x: Float, baseline: Float, argb: Int) {
        val font = fonts[run.variant]
        val left = x + run.x
        renderer.text(run.text, left, baseline, argb, font)
        if (!run.underline && !run.strikethrough) return
        val metrics = font.metrics
        if (run.underline) {
            val y = baseline + metrics.underlinePosition
            renderer.line(left, y, left + run.width, y, argb, metrics.underlineThickness)
        }
        if (run.strikethrough) {
            val y = baseline + metrics.strikeoutPosition
            renderer.line(left, y, left + run.width, y, argb, metrics.strikeoutThickness)
        }
    }

    private class Frame {
        var count = 0
        var texts = arrayOfNulls<String>(32)
        var xs = FloatArray(32)
        var ys = FloatArray(32)
        var colors = IntArray(32)
        var shadows = BooleanArray(32)
        var originX = 0f
        var originY = 0f
        var unit = 1f
        var revision = -1

        fun add(text: String, x: Float, y: Float, color: Int, shadow: Boolean) {
            if (count == texts.size) {
                val size = count * 2
                texts = texts.copyOf(size)
                xs = xs.copyOf(size)
                ys = ys.copyOf(size)
                colors = colors.copyOf(size)
                shadows = shadows.copyOf(size)
            }
            texts[count] = text
            xs[count] = x
            ys[count] = y
            colors[count] = color
            shadows[count] = shadow
            count++
        }

        fun sameAs(other: Frame): Boolean {
            if (count != other.count || originX != other.originX || originY != other.originY || unit != other.unit || revision != other.revision) return false
            for (i in 0 until count) {
                if (xs[i] != other.xs[i] || ys[i] != other.ys[i] || colors[i] != other.colors[i] || shadows[i] != other.shadows[i]) return false
                if (texts[i] != other.texts[i]) return false
            }
            return true
        }
    }

    private var current = Frame()
    private var previous = Frame()
    private var retained: GlRenderer? = null
    private val glState = StoredGLState(true)

    @JvmStatic
    fun beginFrame(guiScale: Int, guiHeight: Int) {
        if (wrapRevision != -1 && wrapRevision != FontManager.revision) {
            wrapRevision = -1
            ChatDimensions.refresh()
        }
        val frame = previous
        previous = current
        current = frame
        frame.count = 0
        frame.unit = guiScale.toFloat()
        frame.originX = 0f
        frame.originY = (guiHeight - 48) * frame.unit
        frame.revision = FontManager.revision
    }

    @JvmStatic
    fun translate(x: Float, y: Float) {
        val frame = current
        frame.originX += x * frame.unit
        frame.originY += y * frame.unit
    }

    @JvmStatic
    fun scale(scale: Float) {
        current.unit *= scale
    }

    @JvmStatic
    fun queue(text: String, x: Float, y: Float, color: Int, shadow: Boolean): Int {
        current.add(text, x, y, color, shadow)
        return ceil(x + layout(text).width + if (shadow) 1f else 0f).toInt()
    }

    @JvmStatic
    fun flush() {
        val frame = current
        if (frame.count == 0) return
        var renderer = retained
        var dirty = !frame.sameAs(previous)
        if (renderer == null || !renderer.matches()) {
            renderer?.reset()
            renderer = GlRenderer()
            retained = renderer
            dirty = true
        }
        if (dirty) {
            renderer.reset()
            renderer.save()
            renderer.translate(frame.originX, frame.originY)
            renderer.scale(frame.unit, frame.unit)
            for (i in 0 until frame.count) {
                drawLine(renderer, frame.texts[i]!!, frame.xs[i], frame.ys[i], frame.colors[i], frame.shadows[i], false)
            }
            renderer.restore()
        }
        GlHost.flushLegacyBatches()
        glState.capture()
        try {
            renderer.draw(GlHost.boundDrawFbo(), McWindow.viewportWidth(), McWindow.viewportHeight(), false, false, true)
        } finally {
            glState.restore()
        }
    }

    @JvmStatic
    fun screenshotRenderer(scale: Float): GlRenderer {
        val renderer = GlRenderer()
        renderer.save()
        renderer.scale(scale, scale)
        return renderer
    }

    @JvmStatic
    fun screenshotLine(renderer: GlRenderer, text: String, x: Int, y: Int, shadow: Boolean, outline: Boolean) {
        drawLine(renderer, text, x.toFloat(), y.toFloat(), -1, shadow, outline)
    }

    @JvmStatic
    fun screenshotSubmit(renderer: GlRenderer, fbo: Int, width: Int, height: Int) {
        renderer.restore()
        GlHost.flushLegacyBatches()
        val state = StoredGLState(true)
        state.capture()
        try {
            renderer.draw(fbo, width, height, false, false, false)
        } finally {
            state.restore()
        }
    }
    *///?} else {
    @JvmStatic
    val enabled: Boolean
        get() = false

    @JvmStatic
    val revision: Int
        get() = -1
    //?}
}
