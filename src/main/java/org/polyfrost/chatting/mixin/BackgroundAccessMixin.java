package org.polyfrost.chatting.mixin;

//? if >=1.21.11 {
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.polyfrost.chatting.chat.ChatBackground;
import org.polyfrost.chatting.chat.ChatHover;
import org.polyfrost.chatting.chat.RoundedChat;
import org.polyfrost.chatting.config.ChattingConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
//? if <26 {
/*import net.minecraft.client.gui.GuiGraphics;
*///?} else {
import net.minecraft.client.gui.GuiGraphicsExtractor;
//?}

@Mixin(targets = "net.minecraft.client.gui.components.ChatComponent$DrawingBackgroundGraphicsAccess")
public class BackgroundAccessMixin {

    // a fresh DrawingBackgroundGraphicsAccess is constructed per render pass so no reset is needed
    @Unique private boolean chatting$sawLineFill;

    //~ if <26 'GuiGraphicsExtractor' -> 'GuiGraphics'
    @WrapOperation(method = "fill", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;fill(IIIII)V"))
    //~ if <26 'GuiGraphicsExtractor' -> 'GuiGraphics'
    private void chatting$roundedFill(GuiGraphicsExtractor graphics, int x1, int y1, int x2, int y2, int color, Operation<Void> original) {
        // line backgrounds are the only fills through this method with x1 == -4
        boolean chatting$lineFill = x1 == -4;
        boolean chatting$top = chatting$lineFill && !chatting$sawLineFill;
        int chatting$chatBottom = RoundedChat.chatBottom(graphics.guiHeight());
        boolean chatting$bottom = chatting$lineFill && y2 == chatting$chatBottom;
        if (chatting$lineFill) chatting$sawLineFill = true;
        int chatting$c = !chatting$lineFill ? color
            : ChattingConfig.INSTANCE.getHighlightOwnMessages() ? ChatBackground.tintLine(color, chatting$lineIndex(y2, chatting$chatBottom))
            : ChatBackground.tint(color);
        RoundedChat.fill((a, b, c, d, e) -> original.call(graphics, a, b, c, d, e), RoundedChat.scaler(graphics.pose()),
            x1, y1, x2, y2, chatting$c, chatting$top, chatting$bottom);
    }

    @Unique
    private static int chatting$lineIndex(int y2, int chatBottom) {
        return (chatBottom - y2) / ((ChatComponentAccessor) ChatBackground.chat()).chatting$getLineHeight() + ChatHover.scrollPos();
    }
}
//?}
//? if <1.21.11 {
/*public class BackgroundAccessMixin {
}
*///?}
