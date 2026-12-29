package org.polyfrost.chatting.chat

//? if = 1.8.9 {
/*import com.mojang.blaze3d.pipeline.RenderTarget
import com.mojang.blaze3d.platform.GlStateManager
import net.minecraft.client.GuiMessage
import net.minecraft.client.Minecraft
import net.minecraft.client.render.vertex.DefaultVertexFormat
import net.minecraft.client.render.vertex.Tesselator
import org.lwjgl.opengl.GL11
import org.polyfrost.chatting.hud.ChatWindowHud

object ChatWindowCache {

    private const val MARGIN = 32.0

    @JvmField
    var capturing = false

    private var target: RenderTarget? = null
    private var state = IntArray(0)
    private var lines: List<GuiMessage> = emptyList()

    private val liveLines = ArrayList<Runnable>()

    private var left = 0.0
    private var top = 0.0
    private var right = 0.0
    private var bottom = 0.0

    @JvmStatic
    fun isCurrent(state: IntArray, lines: List<GuiMessage>): Boolean =
        target != null && this.state.contentEquals(state) && this.lines == lines

    @JvmStatic
    fun isLive(line: GuiMessage, text: String): Boolean =
        capturing && (SmoothChat.isNew(line) || text.contains("§k", ignoreCase = true))

    @JvmStatic
    fun addLive(draw: Runnable) {
        liveLines.add(draw)
    }

    @JvmStatic
    fun hasLiveLines(): Boolean = liveLines.isNotEmpty()

    @JvmStatic
    fun drawLiveLines() {
        for (line in liveLines) {
            GlStateManager.enableBlend()
            line.run()
        }
        GlStateManager.disableAlphaTest()
        GlStateManager.disableBlend()
    }

    @JvmStatic
    fun capture(state: IntArray, lines: List<GuiMessage>, draw: Runnable) {
        val mc = Minecraft.getInstance()
        val window = mc.window
        val drawnLines = ArrayList(lines)
        updateBounds(window.guiScaledHeight)
        liveLines.clear()

        GlStateManager.pushMatrix()
        val target = prepareTarget(mc)
        GlStateManager.matrixMode(GL11.GL_PROJECTION)
        GlStateManager.pushMatrix()
        GlStateManager.loadIdentity()
        GlStateManager.ortho(0.0, mc.width.toDouble() / window.guiScale, mc.height.toDouble() / window.guiScale, 0.0, 1000.0, 3000.0)
        GlStateManager.matrixMode(GL11.GL_MODELVIEW)
        GlStateManager.loadIdentity()
        GlStateManager.translatef(0f, window.guiScaledHeight - 48f, -2000f)
        target.bindWrite(true)
        capturing = true
        try {
            resetBlendFunc()
            draw.run()
            this.state = state
            this.lines = drawnLines
        } finally {
            capturing = false
            resetBlendFunc()
            mc.mainRenderTarget.bindWrite(true)
            GlStateManager.matrixMode(GL11.GL_PROJECTION)
            GlStateManager.popMatrix()
            GlStateManager.matrixMode(GL11.GL_MODELVIEW)
            GlStateManager.popMatrix()
        }
    }

    private fun prepareTarget(mc: Minecraft): RenderTarget {
        val target = target ?: RenderTarget(mc.width, mc.height, false).also {
            it.setClearColor(0f, 0f, 0f, 0f)
            target = it
        }
        if (target.width != mc.width || target.height != mc.height) target.resize(mc.width, mc.height)
        target.clear()
        return target
    }

    private fun updateBounds(guiHeight: Int) {
        val chat = ChatBackground.chat()
        val chatBottom = guiHeight - 40.0
        left = -MARGIN
        top = chatBottom - chat.linesPerPage * 9 * chat.scale - MARGIN
        right = chat.width + (ChatButtons.extraBackgroundWidth() + 8) * chat.scale + MARGIN
        bottom = chatBottom + MARGIN
        if (!ChatWindowHud.isActive()) return
        val scale = ChatWindowHud.chatScale()
        left = ChatWindowHud.chatTranslateX() + (left - ChatWindowHud.anchorLeft()) * scale
        top = ChatWindowHud.chatTranslateY() + (top - ChatWindowHud.anchorTop()) * scale
        right = ChatWindowHud.chatTranslateX() + (right - ChatWindowHud.anchorLeft()) * scale
        bottom = ChatWindowHud.chatTranslateY() + (bottom - ChatWindowHud.anchorTop()) * scale
    }

    @JvmStatic
    fun draw() {
        val target = target ?: return
        val mc = Minecraft.getInstance()
        val window = mc.window
        val width = mc.width.toDouble() / window.guiScale
        val height = mc.height.toDouble() / window.guiScale
        val x1 = left.coerceIn(0.0, width)
        val y1 = top.coerceIn(0.0, height)
        val x2 = right.coerceIn(0.0, width)
        val y2 = bottom.coerceIn(0.0, height)
        val originY = window.guiScaledHeight - 48.0

        GlStateManager.disableAlphaTest()
        GlStateManager.depthMask(false)
        GlStateManager.enableTexture()
        GlStateManager.enableBlend()
        GlStateManager.blendFuncSeparate(GL11.GL_ONE, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ONE_MINUS_SRC_ALPHA)
        GlStateManager.color4f(1f, 1f, 1f, 1f)
        target.bindRead()
        val tesselator = Tesselator.getInstance()
        val buffer = tesselator.buffer
        buffer.begin(GL11.GL_QUADS, DefaultVertexFormat.POSITION_TEX)
        buffer.vertex(x1, y2 - originY, 0.0).texture(x1 / width, 1 - y2 / height).nextVertex()
        buffer.vertex(x2, y2 - originY, 0.0).texture(x2 / width, 1 - y2 / height).nextVertex()
        buffer.vertex(x2, y1 - originY, 0.0).texture(x2 / width, 1 - y1 / height).nextVertex()
        buffer.vertex(x1, y1 - originY, 0.0).texture(x1 / width, 1 - y1 / height).nextVertex()
        tesselator.end()
        target.unbindRead()
        resetBlendFunc()
        GlStateManager.depthMask(true)
        GlStateManager.disableBlend()
    }

    private fun resetBlendFunc() {
        GlStateManager.blendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ZERO)
    }
}
*///?}
