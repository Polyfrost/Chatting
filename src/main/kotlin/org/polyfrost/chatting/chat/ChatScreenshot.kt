package org.polyfrost.chatting.chat

import com.mojang.blaze3d.pipeline.RenderTarget
import net.minecraft.client.Minecraft
import net.minecraft.client.multiplayer.PlayerInfo
import net.minecraft.network.chat.Component
import org.apache.logging.log4j.LogManager
import org.polyfrost.chatting.config.ChattingConfig
import org.polyfrost.oneconfig.api.notifications.v1.NotificationType
import org.polyfrost.oneconfig.api.notifications.v1.Notifications
import org.polyfrost.oneconfig.api.platform.v1.DesktopHelper
import org.polyfrost.oneconfig.utils.v1.ClipboardHelper
import java.awt.image.BufferedImage
import java.io.File
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.concurrent.CompletableFuture
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import javax.imageio.ImageIO
import kotlin.math.max
//? if > 1.8.9 {
import com.mojang.blaze3d.platform.NativeImage
import net.minecraft.util.FormattedCharSequence
//?} else {
/*import com.mojang.blaze3d.platform.GlStateManager
import net.minecraft.client.GuiMessage as FormattedCharSequence
import net.minecraft.client.render.platform.GLX
import net.minecraft.client.render.texture.TextureUtil
import org.lwjgl.BufferUtils
import org.lwjgl.opengl.GL11
import org.lwjgl.opengl.GL12
*///?}
//? if >=26 {
import net.minecraft.client.multiplayer.chat.GuiMessage
//?} else {
/*import net.minecraft.client.GuiMessage
import net.minecraft.client.gui.GuiGraphics
*///?}
//? if > 1.8.9 <1.21.4 {
/*import com.mojang.blaze3d.pipeline.TextureTarget
import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.vertex.VertexSorting
import org.joml.Matrix4f
*///?}

object ChatScreenshot {
    private val LOGGER = LogManager.getLogger("Chatting")

    // finishes writing when the game closes, like vanilla does for its screenshots
    private val FILES = worker("Chatting Screenshot Files").also {
        Runtime.getRuntime().addShutdownHook(
            Thread {
                it.shutdown()
                it.awaitTermination(3, TimeUnit.SECONDS)
            }
        )
    }

    // one thread, so whatever was copied last is what stays on the clipboard
    // separate from the files, as copying can wait for a render thread that is already gone when the game closes
    private val CLIPBOARD = worker("Chatting Clipboard")

    private val FORMATTING = Regex("§[0-9a-zA-Z]")
    //? if = 1.8.9
    //private val COLOR = Regex("§[0-9a-fA-Fr]")

    private fun worker(name: String): ExecutorService =
        Executors.newSingleThreadExecutor { Thread(it, name).apply { isDaemon = true } }

    @JvmStatic
    fun allowAwtClipboard() {
        // MacOS *will* crash if you did this
        if (System.getProperty("os.name", "").lowercase(Locale.ROOT).contains("mac")) return
        if ("true".equals(System.getProperty("java.awt.headless"), ignoreCase = true)) {
            System.clearProperty("java.awt.headless")
        }
    }

    internal class ScreenshotStyle(val shadow: Boolean, val background: Boolean, val border: Boolean)

    private fun currentStyle(): ScreenshotStyle {
        val shadow = ChattingConfig.textRenderType == 1 || ChattingConfig.screenshotForceShadow
        val background = ChattingConfig.screenshotBackground
        return ScreenshotStyle(shadow, background, ChattingConfig.screenshotBorder && !shadow && !background)
    }

    internal val OUTLINE = arrayOf(
        intArrayOf(-1, -1), intArrayOf(0, -1), intArrayOf(1, -1), intArrayOf(-1, 0),
        intArrayOf(1, 0), intArrayOf(-1, 1), intArrayOf(0, 1), intArrayOf(1, 1)
    )

    //? if > 1.8.9 {
    internal fun blackOut(seq: FormattedCharSequence): FormattedCharSequence =
        FormattedCharSequence { sink -> seq.accept { pos, style, cp -> sink.accept(pos, style.withColor(0), cp) } }

    // black at textBackgroundOpacity with full unfaded alpha
    internal fun backgroundColor(mc: Minecraft): Int = (mc.options.textBackgroundOpacity().get() * 255.0).toInt() shl 24
    //?} else {
    /*private fun blackOut(text: String): String = COLOR.replace(text, "§0")

    // black at chat opacity with full unfaded alpha
    private fun backgroundColor(mc: Minecraft): Int = ((mc.options.chatOpacity * 0.9f + 0.1f) * 127.5f).toInt() shl 24
    *///?}

    @JvmStatic
    //~ if =1.8.9 'GuiMessage.Line' -> 'GuiMessage'
    fun copyText(lines: List<GuiMessage.Line>, fullMessage: Component?, keepFormatting: Boolean) {
        if (fullMessage == null && lines.isEmpty()) {
            notifyError("Could not find chat message.")
            return
        }

        val text = if (keepFormatting) {
            if (fullMessage != null) LegacyText.toFormatted(fullMessage) else collectFormatted(lines)
        } else {
            FORMATTING.replace(fullMessage?.string ?: collect(lines), "")
        }
        // waits for earlier screenshots, which would otherwise replace the text once they are done
        CLIPBOARD.execute {
            Minecraft.getInstance().execute {
                ClipboardHelper.setString(text)
                notifySuccess("Copied to clipboard", text)
            }
        }
    }

    //~ if =1.8.9 'GuiMessage.Line' -> 'GuiMessage'
    private fun collectFormatted(lines: List<GuiMessage.Line>): String = buildString {
        for (line in lines) append(LegacyText.toFormatted(line.content()))
    }

    //? if > 1.8.9 {
    private fun collect(lines: List<GuiMessage.Line>): String = buildString {
        for (line in lines) {
            line.content().accept { _, _, codePoint ->
                appendCodePoint(codePoint)
                true
            }
        }
    }
    //?} else {
    /*private fun collect(lines: List<GuiMessage>): String = buildString {
        for (line in lines) append(line.content().string)
    }
    *///?}

    internal fun headToDraw(content: FormattedCharSequence): PlayerInfo? {
        if (!ChattingConfig.showChatHeads) return null
        return if (ChatHeads.isHidden(content)) null else ChatHeads.lookup(content)
    }

    internal fun headOffset(content: FormattedCharSequence): Int {
        if (!ChattingConfig.showChatHeads) return 0
        return if (ChatHeads.shouldOffset(ChatHeads.lookup(content))) 10 else 0
    }

    @JvmStatic
    //~ if =1.8.9 'GuiMessage.Line' -> 'GuiMessage'
    fun copyImage(lines: List<GuiMessage.Line>) {
        val mc = Minecraft.getInstance()
        if (lines.isEmpty()) {
            notifyError("Chat window is empty.")
            return
        }
        var width = 0
        for (line in lines) {
            //~ if =1.8.9 'line.content()' -> 'line'
            val offset = headOffset(line.content())
            //~ if =1.8.9 'line.content()' -> 'line.content().formattedString'
            width = max(width, offset + mc.font.width(line.content()))
        }
        if (width <= 0) {
            notifyError("Chat window is empty.")
            return
        }
        var height = lines.size * 9
        val style = currentStyle()
        // border draws 1px outside the glyph extent so pad the canvas
        val padding = (if (style.border) 2 else 0) + (if (style.shadow) 1 else 0)
        width += padding
        height += padding
        val scale = 2 // supersample mirroring the 1.8.9 2x scale

        //? if = 1.8.9 {
        /*if (!GLX.useFbo()) {
            notifyError("Screenshot failed.")
            return
        }
        *///?}
        try {
            //~ if <1.21.6 'ChatScreenshotModern.capture(' -> 'captureLegacy('
            ChatScreenshotModern.capture(mc, lines, width, height, scale, style)
        } catch (e: Exception) {
            LOGGER.error("Failed to take a chat screenshot", e)
            notifyError("Screenshot failed.")
        }
    }

    //? if = 1.8.9 {
    /*private fun captureLegacy(mc: Minecraft, lines: List<GuiMessage>, width: Int, height: Int, scale: Int, style: ScreenshotStyle) {
        val rt = RenderTarget(width * scale, height * scale, false)
        try {
            rt.setClearColor(0f, 0f, 0f, 0f)
            rt.clear()
            GlStateManager.matrixMode(GL11.GL_PROJECTION)
            GlStateManager.loadIdentity()
            GlStateManager.ortho(0.0, width.toDouble(), height.toDouble(), 0.0, 1000.0, 3000.0)
            GlStateManager.matrixMode(GL11.GL_MODELVIEW)
            GlStateManager.loadIdentity()
            GlStateManager.translatef(0f, 0f, -2000f)
            rt.bindWrite(true)

            val graphics = GuiGraphics()
            if (style.background) graphics.fill(0, 0, width, height, backgroundColor(mc))
            val m = if (style.border) 1 else 0
            var y = m
            for (line in lines) {
                val info = headToDraw(line)
                if (info != null) ChatHeads.draw(graphics, info, m, y, 255)
                GlStateManager.enableBlend()
                val hx = headOffset(line) + m
                val text = line.content().formattedString
                if (style.border) {
                    val bl = blackOut(text)
                    for (o in OUTLINE) mc.font.draw(bl, hx + o[0], y + o[1], 0xFF000000.toInt())
                }
                val color = if (line.`chatting$isOwn`()) OwnMessages.textColor(0xFFFFFFFF.toInt()) else 0xFFFFFFFF.toInt()
                mc.font.draw(text, hx.toFloat(), y.toFloat(), color, style.shadow)
                y += 9
            }
            persist(read(rt))
        } finally {
            rt.destroyBuffers()
            mc.gameRenderer.setupGuiState()
            mc.mainRenderTarget.bindWrite(true)
        }
    }

    private fun read(rt: RenderTarget): BufferedImage {
        val values = IntArray(rt.width * rt.height)
        val pixels = BufferUtils.createIntBuffer(values.size)
        GL11.glPixelStorei(GL11.GL_PACK_ALIGNMENT, 1)
        GlStateManager.bindTexture(rt.colorTextureId)
        GL11.glGetTexImage(GL11.GL_TEXTURE_2D, 0, GL12.GL_BGRA, GL12.GL_UNSIGNED_INT_8_8_8_8_REV, pixels)
        pixels.get(values)
        TextureUtil.flipImageVertically(values, rt.width, rt.height)
        val image = BufferedImage(rt.viewWidth, rt.viewHeight, BufferedImage.TYPE_INT_ARGB)
        val offset = rt.height - rt.viewHeight
        for (y in 0 until rt.viewHeight) {
            image.setRGB(0, y, rt.viewWidth, 1, values, (offset + y) * rt.width, rt.width)
        }
        return image
    }
    *///?} elif <1.21.4 {
    /*private fun captureLegacy(mc: Minecraft, lines: List<GuiMessage.Line>, width: Int, height: Int, scale: Int, style: ScreenshotStyle) {
        val rt = TextureTarget(width * scale, height * scale, false, false)
        rt.setClearColor(0f, 0f, 0f, 0f)
        rt.clear(false)
        rt.bindWrite(true)

        val projection = Matrix4f().setOrtho(0f, width.toFloat(), height.toFloat(), 0f, 1000f, 21000f)
        RenderSystem.setProjectionMatrix(projection, VertexSorting.ORTHOGRAPHIC_Z)
        val modelView = RenderSystem.getModelViewStack()
        modelView.pushMatrix()
        modelView.translation(0f, 0f, -11000f)
        RenderSystem.applyModelViewMatrix()

        try {
            val graphics = GuiGraphics(mc, mc.renderBuffers().bufferSource())
            if (style.background) graphics.fill(0, 0, width, height, backgroundColor(mc))
            val m = if (style.border) 1 else 0
            var y = m
            for (line in lines) {
                val info = headToDraw(line.content())
                if (info != null) ChatHeads.draw(graphics, info, m, y, 255)
                val hx = headOffset(line.content()) + m
                if (style.border) {
                    val bl = blackOut(line.content())
                    for (o in OUTLINE) graphics.drawString(mc.font, bl, hx + o[0], y + o[1], 0xFF000000.toInt(), false)
                }
                graphics.drawString(mc.font, line.content(), hx, y, 0xFFFFFFFF.toInt(), style.shadow)
                y += 9
            }
            graphics.flush()
        } catch (e: Exception) {
            rt.destroyBuffers()
            throw e
        } finally {
            modelView.popMatrix()
            RenderSystem.applyModelViewMatrix()
            rt.unbindWrite()
            mc.mainRenderTarget.bindWrite(true)
        }

        val image = NativeImage(rt.width, rt.height, false)
        RenderSystem.bindTexture(rt.colorTextureId)
        image.downloadTexture(0, false)
        flipVertically(image)
        rt.destroyBuffers()
        persist(image)
    }

    private fun flipVertically(image: NativeImage) {
        val w = image.width
        val h = image.height
        for (y in 0 until h / 2) {
            for (x in 0 until w) {
                val top = image.getPixelRGBA(x, y)
                val bottom = image.getPixelRGBA(x, h - 1 - y)
                image.setPixelRGBA(x, y, bottom)
                image.setPixelRGBA(x, h - 1 - y, top)
            }
        }
    }
    *///?}

    //~ if =1.8.9 'NativeImage' -> 'BufferedImage'
    internal fun persist(image: NativeImage) {
        val copyMode = ChattingConfig.copyMode
        val save = copyMode != 1
        val clip = copyMode != 0
        val saved = CompletableFuture.runAsync({ if (save) saveFile(image) }, FILES)
        CLIPBOARD.execute { finish(image, saved, save, clip) }
    }

    //~ if =1.8.9 'NativeImage' -> 'BufferedImage'
    private fun saveFile(image: NativeImage) {
        val dir = File("screenshots/chat")
        dir.mkdirs()
        //~ if =1.8.9 'image.writeToFile(uniqueFile(dir))' -> 'ImageIO.write(image, "png", uniqueFile(dir))'
        image.writeToFile(uniqueFile(dir))
    }

    //~ if =1.8.9 'NativeImage' -> 'BufferedImage'
    private fun finish(image: NativeImage, saved: CompletableFuture<Void>, save: Boolean, clip: Boolean) {
        try {
            saved.join()
            //~ if =1.8.9 'toBufferedImage(image)' -> 'image'
            val copied = clip && copyToClipboard(toBufferedImage(image))
            when {
                save && copied -> notifySuccess("Chatting", "Screenshot saved to clipboard and file.")
                copied -> notifySuccess("Chatting", "Screenshot saved to clipboard.")
                save && clip -> notifySuccess("Chatting", "Screenshot saved to file. The clipboard was unavailable.")
                save -> notifySuccess("Chatting", "Screenshot saved to file.")
                else -> notifyError("Could not copy the screenshot to the clipboard.")
            }
        } catch (e: Exception) {
            LOGGER.error("Failed to save a chat screenshot", e)
            notifyError("Screenshot failed.")
        //? if > 1.8.9 {
        } finally {
            image.close()
        //?}
        }
    }

    // AppKit wants its clipboard used on the main thread, which is the render thread
    private fun copyToClipboard(image: BufferedImage?): Boolean =
        if (DesktopHelper.isMac) {
            CompletableFuture.supplyAsync({ ClipboardHelper.setImage(image) }, Minecraft.getInstance()).join()
        } else {
            ClipboardHelper.setImage(image)
        }

    //? if > 1.8.9 {
    private fun toBufferedImage(image: NativeImage): BufferedImage? {
        val temp = File.createTempFile("chatting-clipboard", ".png")
        try {
            image.writeToFile(temp)
            return ImageIO.read(temp)
        } finally {
            temp.delete()
        }
    }
    //?}

    private fun uniqueFile(dir: File): File {
        val stamp = LocalDateTime.now(ZoneId.systemDefault()).format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH.mm.ss"))
        var file = File(dir, "$stamp.png")
        var i = 2
        while (file.exists()) file = File(dir, "${stamp}_${i++}.png")
        return file
    }

    private fun notifySuccess(title: String, message: String) {
        Notifications.send(title, message, NotificationType.SUCCESS)
    }

    internal fun notifyError(message: String) {
        Notifications.send("Chatting", message, NotificationType.ERROR)
    }
}
