package org.polyfrost.chatting.chat;

//? if > 1.8.9 {
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;

import java.util.List;

//? if >=26.2 {
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import org.joml.Vector4f;
//?}

//? if >=26 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.multiplayer.chat.GuiMessage;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
//?} else {
/*import net.minecraft.client.GuiMessage;
import net.minecraft.client.gui.GuiGraphics;
*///?}

//? if >=1.21.5 {
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.commands.CommandEncoder;
import com.mojang.renderpearl.api.device.GpuDevice;
import com.mojang.renderpearl.api.textures.GpuTexture;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.util.FormattedCharSequence;
//?}

//? if >=1.21.6 {
import net.minecraft.client.gui.render.GuiRenderer;
import net.minecraft.client.renderer.fog.FogRenderer;
import org.polyfrost.chatting.hook.GuiRendererInterface;
//?}

//? if >=1.21.6 <26 {
/*import net.minecraft.client.gui.render.state.GuiRenderState;
*///?}

public final class ChatScreenshotModern {
    private ChatScreenshotModern() {
    }

    //? if >=1.21.5 {
    static void capture(Minecraft mc, List<GuiMessage.Line> lines, int width, int height, int scale, ChatScreenshot.ScreenshotStyle style) {
        RenderTarget rt = render(mc, lines, width, height, scale, style);
        if (rt == null) return;
        readbackAndPersist(rt);
    }
    //?}

    //? if >=1.21.6 {
    private static void chatting$flush(Minecraft mc, Object renderState, RenderTarget rt) {
        GuiRenderer guiRenderer = mc.gameRenderer.guiRenderer;
        GuiRendererInterface gri = (GuiRendererInterface) (Object) guiRenderer;
        Object saved = gri.chatting$getRenderState();
        gri.chatting$setRenderState(renderState);
        gri.chatting$render(mc.gameRenderer.fogRenderer.getBuffer(FogRenderer.FogMode.NONE), rt);
        gri.chatting$setRenderState(saved);
    }
    //?}

    //? if >=1.21.11 <26 {
    /*private static RenderTarget render(Minecraft mc, List<GuiMessage.Line> lines, int width, int height, int scale, ChatScreenshot.ScreenshotStyle style) {
        TextureTarget rt;
        try {
            rt = new TextureTarget(null, width * scale, height * scale, false);
        } catch (IllegalArgumentException e) {
            ChatScreenshot.notifyError("Chat window is empty.");
            return null;
        }
        GuiRenderState renderState = new GuiRenderState();
        GuiGraphics context = new GuiGraphics(mc, renderState, 0, 0);
        RenderSystem.getDevice().createCommandEncoder().clearColorTexture(rt.getColorTexture(), 0x00000000);
        context.pose().scale((float) mc.getWindow().getGuiScaledWidth() / width, (float) mc.getWindow().getGuiScaledHeight() / height);
        if (style.background()) {
            context.fill(0, 0, width, height, ChatScreenshot.backgroundColor(mc));
        }
        int m = style.border() ? 1 : 0;
        int y = m;
        for (GuiMessage.Line line : lines) {
            PlayerInfo info = ChatScreenshot.headToDraw(line.content());
            if (info != null) {
                ChatHeads.INSTANCE.draw(context, info, m, y, 255);
            }
            int hx = ChatScreenshot.headOffset(line.content()) + m;
            if (style.border()) {
                FormattedCharSequence bl = ChatScreenshot.blackOut(line.content());
                for (int[] o : ChatScreenshot.OUTLINE) {
                    context.drawString(mc.font, bl, hx + o[0], y + o[1], 0xFF000000, false);
                }
            }
            context.drawString(mc.font, line.content(), hx, y, 0xFFFFFFFF, style.shadow());
            y += 9;
        }
        chatting$flush(mc, renderState, rt);
        return rt;
    }
    *///?}

    //? if >=26 {
    private static RenderTarget render(Minecraft mc, List<GuiMessage.Line> lines, int width, int height, int scale, ChatScreenshot.ScreenshotStyle style) {
        TextureTarget rt;
        try {
            //? if >=26.3 {
            rt = new TextureTarget("chatting_screenshot", width * scale, height * scale, GpuFormat.RGBA8_UNORM, null);
            //?} elif >=26.2 {
            /*rt = new TextureTarget("chatting_screenshot", width * scale, height * scale, false, GpuFormat.RGBA8_UNORM);
            *///?} else {
            /*rt = new TextureTarget(null, width * scale, height * scale, false);
            *///?}
        } catch (IllegalArgumentException e) {
            ChatScreenshot.notifyError("Chat window is empty.");
            return null;
        }
        GuiRenderState renderState = new GuiRenderState();
        GuiGraphicsExtractor context = new GuiGraphicsExtractor(mc, renderState, 0, 0);
        //? if >=26.2 {
        RenderSystem.getDevice().createCommandEncoder().clearColorTexture(rt.getColorTexture(), new Vector4f(0.0F, 0.0F, 0.0F, 0.0F));
        //?} else {
        /*RenderSystem.getDevice().createCommandEncoder().clearColorTexture(rt.getColorTexture(), 0x00000000);
        *///?}
        context.pose().scale((float) mc.getWindow().getGuiScaledWidth() / width, (float) mc.getWindow().getGuiScaledHeight() / height);
        if (style.background()) {
            context.fill(0, 0, width, height, ChatScreenshot.backgroundColor(mc));
        }
        int m = style.border() ? 1 : 0;
        int y = m;
        for (GuiMessage.Line line : lines) {
            PlayerInfo info = ChatScreenshot.headToDraw(line.content());
            if (info != null) {
                ChatHeads.INSTANCE.draw(context, info, m, y, 255);
            }
            int hx = ChatScreenshot.headOffset(line.content()) + m;
            if (style.border()) {
                FormattedCharSequence bl = ChatScreenshot.blackOut(line.content());
                for (int[] o : ChatScreenshot.OUTLINE) {
                    context.text(mc.font, bl, hx + o[0], y + o[1], 0xFF000000, false);
                }
            }
            context.text(mc.font, line.content(), hx, y, 0xFFFFFFFF, style.shadow());
            y += 9;
        }
        chatting$flush(mc, renderState, rt);
        return rt;
    }
    //?}

    //? if >=1.21.6 {
    private static void readbackAndPersist(RenderTarget rt) {
        int i = rt.width, j = rt.height;
        GpuTexture tex = rt.getColorTexture();
        //? if >=26.2 {
        int px = tex.getFormat().blockSize();
        //?} else {
        /*int px = tex.getFormat().pixelSize();
        *///?}
        GpuDevice device = RenderSystem.getDevice();
        GpuBuffer buffer = device.createBuffer(null, GpuBuffer.USAGE_COPY_DST | GpuBuffer.USAGE_MAP_READ, i * j * px);
        CommandEncoder encoder = device.createCommandEncoder();
        //? if >=26.4-alpha {
        /*encoder.copyTextureToBuffer(tex, buffer, 0, 0);
        RenderSystem.queueFencedTask(() -> {
        *///?} else
        encoder.copyTextureToBuffer(tex, buffer, 0, () -> {
            //? if >=26.2 {
            try (GpuBufferSlice.MappedView view = buffer.map(true, false)) {
            //?} else {
            /*try (GpuBuffer.MappedView view = encoder.mapBuffer(buffer, true, false)) {
            *///?}
                NativeImage image = new NativeImage(i, j, false);
                for (int k = 0; k < j; k++) {
                    for (int l = 0; l < i; l++) {
                        image.setPixelABGR(l, j - k - 1, view.data().getInt((l + k * i) * px));
                    }
                }
                ChatScreenshot.persist(image);
            } finally {
                buffer.close();
                rt.destroyBuffers();
            }
        //? if >=26.4-alpha {
        /*});
        *///?} else
        }, 0);
    }
    //?}
}
//?}
