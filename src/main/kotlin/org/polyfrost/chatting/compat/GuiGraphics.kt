package org.polyfrost.chatting.compat

//? if = 1.8.9 {
/*import com.mojang.blaze3d.platform.GlStateManager
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiElement
import net.minecraft.resources.ResourceLocation

class GuiGraphics {
    private val pose = PoseStack()
    private var red = 1f
    private var green = 1f
    private var blue = 1f
    private var alpha = 1f

    fun pose(): PoseStack = pose

    fun fill(x1: Int, y1: Int, x2: Int, y2: Int, color: Int) {
        GuiElement.fill(x1, y1, x2, y2, color)
    }

    fun fillGradient(x1: Int, y1: Int, x2: Int, y2: Int, colorTop: Int, colorBottom: Int) {
        Gradient.fill(x1, y1, x2, y2, colorTop, colorBottom)
    }

    fun drawString(font: Font, text: String, x: Int, y: Int, color: Int): Int = drawString(font, text, x, y, color, true)

    fun drawString(font: Font, text: String, x: Int, y: Int, color: Int, shadow: Boolean): Int =
        font.draw(text, x.toFloat(), y.toFloat(), color, shadow)

    fun setColor(red: Float, green: Float, blue: Float, alpha: Float) {
        this.red = red
        this.green = green
        this.blue = blue
        this.alpha = alpha
    }

    fun blit(texture: ResourceLocation, x: Int, y: Int, u: Float, v: Float, width: Int, height: Int, textureWidth: Int, textureHeight: Int) {
        blit(texture, x, y, width, height, u, v, width, height, textureWidth, textureHeight)
    }

    fun blit(texture: ResourceLocation, x: Int, y: Int, width: Int, height: Int, u: Float, v: Float, regionWidth: Int, regionHeight: Int, textureWidth: Int, textureHeight: Int) {
        Minecraft.getInstance().textureManager.bind(texture)
        GlStateManager.enableBlend()
        GlStateManager.color4f(red, green, blue, alpha)
        GuiElement.drawTexture(x, y, u, v, regionWidth, regionHeight, width, height, textureWidth.toFloat(), textureHeight.toFloat())
    }

    private object Gradient : GuiElement() {
        fun fill(x1: Int, y1: Int, x2: Int, y2: Int, colorTop: Int, colorBottom: Int) {
            fillGradient(x1, y1, x2, y2, colorTop, colorBottom)
        }
    }
}
*///?}
