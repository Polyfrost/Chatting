package org.polyfrost.chatting.mixin;

//? if >=1.21.6 {
//? if >=26 {
import net.minecraft.client.renderer.Projection;
import net.minecraft.client.renderer.ProjectionMatrixBuffer;
import net.minecraft.client.renderer.state.WindowRenderState;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
//?} else {
/*import net.minecraft.client.gui.render.state.GuiRenderState;
import net.minecraft.client.renderer.CachedOrthoProjectionMatrixBuffer;
*///?}
//? if >=26.2
import net.minecraft.client.renderer.StagedVertexBuffer;

import com.mojang.blaze3d.ProjectionType;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.api.textures.GpuTexture;
//? if <26.2
//import com.mojang.renderpearl.api.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.render.GuiRenderer;
import net.minecraft.client.renderer.MappableRingBuffer;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.polyfrost.chatting.hook.GuiRendererInterface;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

@Mixin(GuiRenderer.class)
public class GuiRendererMixin implements GuiRendererInterface {
    @Final
    @Shadow
    private List<GuiRenderer.Draw> draws;
    @Shadow
    private int firstDrawIndexAfterBlur;
    //? if <26.2 {
    /*@Final
    @Shadow
    private List<GuiRenderer.MeshToDraw> meshesToDraw;
    *///?}
    @Mutable
    @Final
    @Shadow
    GuiRenderState renderState;

    @Override
    public Object chatting$getRenderState() {
        return this.renderState;
    }

    @Override
    public void chatting$setRenderState(Object state) {
        this.renderState = (GuiRenderState) state;
    }
    //? if >=26.2 {
    @Final
    @Shadow
    private StagedVertexBuffer vertexBuffer;
    //?} else {
    /*@Final
    @Shadow
    private Map<VertexFormat, MappableRingBuffer> vertexBuffers;
    *///?}

    //? if >=26 {
    @Final
    @Shadow
    private Projection guiProjection;
    @Final
    @Shadow
    private ProjectionMatrixBuffer guiProjectionMatrixBuffer;
    //?} else {
    /*@Final
    @Shadow
    private CachedOrthoProjectionMatrixBuffer guiProjectionMatrixBuffer;
    *///?}

    @Shadow
    private void prepare() {
    }

    @Shadow
    private void clearUnusedOversizedItemRenderers() {
    }

    //? if >=26.2 {
    @Shadow
    private void executeDrawRange(Supplier<String> supplier, RenderTarget arg, GpuBufferSlice gpuBufferSlice, int j, int k) {
    }
    //?} else {
    /*@Shadow
    private void executeDrawRange(Supplier<String> supplier, RenderTarget arg, GpuBufferSlice gpuBufferSlice, GpuBufferSlice gpuBufferSlice2, GpuBuffer gpuBuffer, VertexFormat.IndexType arg2, int j, int k) {
    }
    *///?}

    //? if >=26.2 {
    @Unique
    private void chatting$draw(RenderTarget renderTarget) {
        if (this.draws.isEmpty()) return;
        WindowRenderState windowState = Minecraft.getInstance().gameRenderer.gameRenderState().windowRenderState;
        this.guiProjection.setupOrtho(1000.0F, 11000.0F, (float) windowState.width / (float) windowState.guiScale, (float) windowState.height / (float) windowState.guiScale, true);
        RenderSystem.setProjectionMatrix(this.guiProjectionMatrixBuffer.getBuffer(this.guiProjection), ProjectionType.ORTHOGRAPHIC);
        GpuBufferSlice gpubufferslice = RenderSystem.getDynamicUniforms().writeTransform(new Matrix4f().setTranslation(0.0F, 0.0F, -11000.0F));
        if (this.firstDrawIndexAfterBlur > 0) {
            this.executeDrawRange(() -> "GUI before blur", renderTarget, gpubufferslice, 0, Math.min(this.firstDrawIndexAfterBlur, this.draws.size()));
        }
        if (this.draws.size() > this.firstDrawIndexAfterBlur) {
            GpuTexture depthTexture = renderTarget.getDepthTexture();
            if (depthTexture != null) RenderSystem.getDevice().createCommandEncoder().clearDepthTexture(depthTexture, 1.0);
            this.executeDrawRange(() -> "GUI after blur", renderTarget, gpubufferslice, this.firstDrawIndexAfterBlur, this.draws.size());
        }
    }
    //?} else {
    /*@Unique
    private void chatting$draw(GpuBufferSlice gpuBufferSlice, RenderTarget renderTarget) {
        if (!this.draws.isEmpty()) {
            //? if >=26 {
            WindowRenderState windowState = Minecraft.getInstance().gameRenderer.getGameRenderState().windowRenderState;
            this.guiProjection.setupOrtho(1000.0F, 11000.0F, (float) windowState.width / (float) windowState.guiScale, (float) windowState.height / (float) windowState.guiScale, true);
            RenderSystem.setProjectionMatrix(this.guiProjectionMatrixBuffer.getBuffer(this.guiProjection), ProjectionType.ORTHOGRAPHIC);
            //?} else {
            /^RenderSystem.setProjectionMatrix(this.guiProjectionMatrixBuffer.getBuffer((float) Minecraft.getInstance().getWindow().getGuiScaledWidth(), (float) Minecraft.getInstance().getWindow().getGuiScaledHeight()), ProjectionType.ORTHOGRAPHIC);
            ^///?}

            int i = 0;
            for (GuiRenderer.Draw guirenderer$draw : this.draws) {
                if (guirenderer$draw.indexCount > i) {
                    i = guirenderer$draw.indexCount;
                }
            }

            RenderSystem.AutoStorageIndexBuffer rendersystem$autostorageindexbuffer = RenderSystem.getSequentialBuffer(VertexFormat.Mode.QUADS);
            GpuBuffer gpubuffer = rendersystem$autostorageindexbuffer.getBuffer(i);
            VertexFormat.IndexType vertexformat$indextype = rendersystem$autostorageindexbuffer.type();
            GpuBufferSlice gpubufferslice = RenderSystem.getDynamicUniforms().writeTransform(
                    new Matrix4f().setTranslation(0.0F, 0.0F, -11000.0F),
                    new Vector4f(1.0F, 1.0F, 1.0F, 1.0F),
                    new Vector3f(),
                    new Matrix4f()
            );
            if (this.firstDrawIndexAfterBlur > 0) {
                this.executeDrawRange(() -> "GUI before blur", renderTarget, gpuBufferSlice, gpubufferslice, gpubuffer, vertexformat$indextype, 0, Math.min(this.firstDrawIndexAfterBlur, this.draws.size()));
            }

            if (this.draws.size() > this.firstDrawIndexAfterBlur) {
                GpuTexture depthTexture = renderTarget.getDepthTexture();
                if (depthTexture != null) RenderSystem.getDevice().createCommandEncoder().clearDepthTexture(depthTexture, 1.0);
                this.executeDrawRange(() -> "GUI after blur", renderTarget, gpuBufferSlice, gpubufferslice, gpubuffer, vertexformat$indextype, this.firstDrawIndexAfterBlur, this.draws.size());
            }
        }
    }
    *///?}

    //? if >=26.2 {
    @Override
    public void chatting$render(GpuBufferSlice gpuBufferSlice, RenderTarget renderTarget) {
        try {
            this.prepare();
            // upload() grows the shared auto-storage index buffers for every draw it stages, so drawing needs no further resize
            this.vertexBuffer.upload();
            this.chatting$draw(renderTarget);
        } finally {
            // the game's next frame uses the same buffers
            this.vertexBuffer.endDraw();
            this.vertexBuffer.endFrame();

            this.draws.clear();
            this.renderState.reset();
            this.firstDrawIndexAfterBlur = Integer.MAX_VALUE;
            this.clearUnusedOversizedItemRenderers();
        }
    }
    //?} else {
    /*@Override
    public void chatting$render(GpuBufferSlice gpuBufferSlice, RenderTarget renderTarget) {
        try {
            this.prepare();
            this.chatting$draw(gpuBufferSlice, renderTarget);
        } finally {
            // the game's next frame uses the same buffers
            for (MappableRingBuffer mappableringbuffer : this.vertexBuffers.values()) {
                mappableringbuffer.rotate();
            }

            this.draws.clear();
            this.meshesToDraw.clear();
            this.renderState.reset();
            this.firstDrawIndexAfterBlur = Integer.MAX_VALUE;
            this.clearUnusedOversizedItemRenderers();
        }
    }
    *///?}
}
//?}
