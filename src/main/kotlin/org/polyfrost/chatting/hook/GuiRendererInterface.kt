package org.polyfrost.chatting.hook

//? if >=1.21.6 {
import com.mojang.blaze3d.pipeline.RenderTarget
import com.mojang.renderpearl.api.buffers.GpuBufferSlice

// GuiRendererMixin implements it, these bodies only exist for the class tweaker's injected interface
interface GuiRendererInterface {
    fun `chatting$render`(fogBuffer: GpuBufferSlice, renderTarget: RenderTarget): Unit = throw UnsupportedOperationException()

    fun `chatting$getRenderState`(): Any = throw UnsupportedOperationException()

    fun `chatting$setRenderState`(renderState: Any): Unit = throw UnsupportedOperationException()
}
//?}
