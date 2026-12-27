package org.polyfrost.chatting.chat

//? if >=1.21.6 {
import com.mojang.blaze3d.pipeline.RenderTarget
import com.mojang.blaze3d.pipeline.TextureTarget
import com.mojang.blaze3d.platform.NativeImage
import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.renderpearl.api.buffers.GpuBuffer
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.fog.FogRenderer
//? if >=26.2 {
import com.mojang.renderpearl.api.GpuFormat
import org.joml.Vector4f
//?}
//? if >=26 {
import net.minecraft.client.gui.GuiGraphicsExtractor as GuiGraphics
import net.minecraft.client.multiplayer.chat.GuiMessage
import net.minecraft.client.renderer.state.gui.GuiRenderState
//?} else {
/*import net.minecraft.client.GuiMessage
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.render.state.GuiRenderState
*///?}

internal object ChatScreenshotModern {

    fun capture(mc: Minecraft, lines: List<GuiMessage.Line>, width: Int, height: Int, scale: Int, style: ChatScreenshot.ScreenshotStyle) {
        val rt = render(mc, lines, width, height, scale, style) ?: return
        readbackAndPersist(rt)
    }

    private fun flush(mc: Minecraft, renderState: GuiRenderState, rt: RenderTarget) {
        val guiRenderer = mc.gameRenderer.guiRenderer
        val saved = guiRenderer.`chatting$getRenderState`()
        guiRenderer.`chatting$setRenderState`(renderState)
        try {
            guiRenderer.`chatting$render`(mc.gameRenderer.fogRenderer.getBuffer(FogRenderer.FogMode.NONE), rt)
        } finally {
            guiRenderer.`chatting$setRenderState`(saved)
        }
    }

    private fun render(mc: Minecraft, lines: List<GuiMessage.Line>, width: Int, height: Int, scale: Int, style: ChatScreenshot.ScreenshotStyle): RenderTarget? {
        val rt = try {
            //? if >=26.3 {
            TextureTarget("chatting_screenshot", width * scale, height * scale, GpuFormat.RGBA8_UNORM, null)
            //?} elif >=26.2 {
            /*TextureTarget("chatting_screenshot", width * scale, height * scale, false, GpuFormat.RGBA8_UNORM)
            *///?} else {
            /*TextureTarget(null, width * scale, height * scale, false)
            *///?}
        } catch (_: IllegalArgumentException) {
            ChatScreenshot.notifyError("Chat window is empty.")
            return null
        }
        val colorTexture = rt.colorTexture ?: return null
        try {
            val renderState = GuiRenderState()
            val context = GuiGraphics(mc, renderState, 0, 0)
            //~ if <26.2 'Vector4f(0f, 0f, 0f, 0f)' -> '0x00000000'
            RenderSystem.getDevice().createCommandEncoder().clearColorTexture(colorTexture, Vector4f(0f, 0f, 0f, 0f))
            context.pose().scale(mc.window.guiScaledWidth.toFloat() / width, mc.window.guiScaledHeight.toFloat() / height)
            if (style.background) context.fill(0, 0, width, height, ChatScreenshot.backgroundColor(mc))
            val m = if (style.border) 1 else 0
            var y = m
            for (line in lines) {
                val info = ChatScreenshot.headToDraw(line.content())
                if (info != null) ChatHeads.draw(context, info, m, y, 255)
                val hx = ChatScreenshot.headOffset(line.content()) + m
                if (style.border) {
                    val bl = ChatScreenshot.blackOut(line.content())
                    //~ if <26 'context.text(' -> 'context.drawString('
                    for (o in ChatScreenshot.OUTLINE) context.text(mc.font, bl, hx + o[0], y + o[1], 0xFF000000.toInt(), false)
                }
                //~ if <26 'context.text(' -> 'context.drawString('
                context.text(mc.font, line.content(), hx, y, 0xFFFFFFFF.toInt(), style.shadow)
                y += 9
            }
            flush(mc, renderState, rt)
        } catch (e: Exception) {
            rt.destroyBuffers()
            throw e
        }
        return rt
    }

    private fun readbackAndPersist(rt: RenderTarget) {
        val width = rt.width
        val height = rt.height
        val tex = rt.colorTexture ?: return
        //~ if <26.2 'blockSize()' -> 'pixelSize()'
        val px = tex.format.blockSize()
        val device = RenderSystem.getDevice()
        val buffer = device.createBuffer(null, GpuBuffer.USAGE_COPY_DST or GpuBuffer.USAGE_MAP_READ, width.toLong() * height * px)
        val encoder = device.createCommandEncoder()
        //? if >=26.4 {
        encoder.copyTextureToBuffer(tex, buffer, 0, 0)
        RenderSystem.queueFencedTask {
        //?} else
        //encoder.copyTextureToBuffer(tex, buffer, 0, {
            try {
                //~ if <26.2 'buffer.map(' -> 'encoder.mapBuffer(buffer, '
                buffer.map(true, false).use { view ->
                    val image = NativeImage(width, height, false)
                    for (y in 0 until height) {
                        for (x in 0 until width) {
                            image.setPixelABGR(x, height - y - 1, view.data().getInt((x + y * width) * px))
                        }
                    }
                    ChatScreenshot.persist(image)
                }
            } finally {
                buffer.close()
                rt.destroyBuffers()
            }
        //? if >=26.4 {
        }
        //?} else
        //}, 0)
    }
}
//?}
