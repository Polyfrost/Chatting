package org.polyfrost.chatting.chat

import net.minecraft.client.Minecraft
import net.minecraft.util.Mth
import org.polyfrost.chatting.config.ChattingConfig
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt
//? if >=1.21.6 {
import org.joml.Matrix3x2fStack
//?} else
//import com.mojang.blaze3d.vertex.PoseStack

// rounded corners are approximated as horizontal strips under a downscaled pose so the arc rasterizes at screen resolution
object RoundedChat {

    // strip rows per chat pixel covers scale products up to 8
    private const val SUBPIXELS = 8

    fun interface FillSink {
        fun fill(x1: Int, y1: Int, x2: Int, y2: Int, color: Int)
    }

    // runs body with the pose scaled by factor so sink coordinates inside body are in 1/factor units
    fun interface PoseScaler {
        fun scaled(factor: Float, body: Runnable)
    }

    // mirrors ChatComponent's chatBottom
    @JvmStatic
    fun chatBottom(guiHeight: Int): Int {
        val scale = Minecraft.getInstance().options.chatScale().get().toFloat()
        return Mth.floor((guiHeight - 40) / scale)
    }

    //? if >=1.21.6 {
    @JvmStatic
    fun scaler(pose: Matrix3x2fStack): PoseScaler = PoseScaler { factor, body ->
        pose.pushMatrix()
        pose.scale(factor, factor)
        body.run()
        pose.popMatrix()
    }
    //?} else {
    /*@JvmStatic
    fun scaler(pose: PoseStack): PoseScaler = PoseScaler { factor, body ->
        pose.pushPose()
        pose.scale(factor, factor, 1f)
        body.run()
        pose.popPose()
    }
    *///?}

    // emitted strips are disjoint so translucent colors blend exactly once per pixel
    @JvmStatic
    fun fill(sink: FillSink, poser: PoseScaler, x1: Int, y1: Int, x2: Int, y2: Int, color: Int, roundTop: Boolean, roundBottom: Boolean) {
        val cornerRadius = if (ChattingConfig.roundedChatCorners) Math.round(ChattingConfig.chatCornerRadius) else 0
        fill(sink, poser, x1, y1, x2, y2, color, cornerRadius, roundTop, roundBottom)
    }

    @JvmStatic
    fun fill(sink: FillSink, poser: PoseScaler, x1: Int, y1: Int, x2: Int, y2: Int, color: Int, cornerRadius: Int, roundTop: Boolean, roundBottom: Boolean) {
        val w = x2 - x1
        val h = y2 - y1
        if ((!roundTop && !roundBottom) || w <= 0 || h <= 0) {
            sink.fill(x1, y1, x2, y2, color)
            return
        }
        val maxRadius = min(w / 2, if (roundTop && roundBottom) h / 2 else h)
        val radius = min(cornerRadius, maxRadius)
        if (radius <= 0) {
            sink.fill(x1, y1, x2, y2, color)
            return
        }
        poser.scaled(1f / SUBPIXELS) { emitStrips(sink, x1, y1, x2, y2, color, roundTop, roundBottom, radius) }
    }

    private fun emitStrips(sink: FillSink, x1: Int, y1: Int, x2: Int, y2: Int, color: Int, roundTop: Boolean, roundBottom: Boolean, radius: Int) {
        val sx1 = x1 * SUBPIXELS
        val sy1 = y1 * SUBPIXELS
        val sx2 = x2 * SUBPIXELS
        val sy2 = y2 * SUBPIXELS
        val r = radius * SUBPIXELS
        val topR = if (roundTop) r else 0
        val botR = if (roundBottom) r else 0
        if (sy1 + topR < sy2 - botR) sink.fill(sx1, sy1 + topR, sx2, sy2 - botR, color)
        var i = 0
        while (i < topR) {
            val inset = inset(i, r)
            var j = i + 1
            while (j < topR && inset(j, r) == inset) j++
            sink.fill(sx1 + inset, sy1 + i, sx2 - inset, sy1 + j, color)
            i = j
        }
        i = 0
        while (i < botR) {
            val inset = inset(i, r)
            var j = i + 1
            while (j < botR && inset(j, r) == inset) j++
            sink.fill(sx1 + inset, sy2 - j, sx2 - inset, sy2 - i, color)
            i = j
        }
    }

    // circle equation x inset for row i of a radius r corner sampled at row center with row 0 outermost
    private fun inset(i: Int, r: Int): Int {
        val dy = r - i - 0.5
        val dx = sqrt(r.toDouble() * r - dy * dy)
        return max(0, Math.round(r - dx).toInt())
    }
}
