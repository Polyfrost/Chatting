package org.polyfrost.chatting.hook;

//? if >=1.21.6 {
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;

// GuiRendererMixin implements it, these bodies only exist for the class tweaker's injected interface
public interface GuiRendererInterface {
    default void chatting$render(GpuBufferSlice fogBuffer, RenderTarget renderTarget) {
        throw new UnsupportedOperationException();
    }

    default Object chatting$getRenderState() {
        throw new UnsupportedOperationException();
    }

    default void chatting$setRenderState(Object renderState) {
        throw new UnsupportedOperationException();
    }
}
//?}
