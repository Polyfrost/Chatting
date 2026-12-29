package org.polyfrost.chatting.mixin;

//? if = 1.8.9 {
/*import com.mojang.blaze3d.platform.GlStateManager;
import org.lwjgl.opengl.GL11;
import org.polyfrost.chatting.chat.ChatWindowCache;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(GlStateManager.class)
public class GlStateManagerMixin {

    @ModifyVariable(method = "blendFuncSeparate", at = @At("HEAD"), argsOnly = true, ordinal = 2)
    private static int chatting$sourceAlpha(int sourceAlpha, int sourceRgb, int destinationRgb) {
        return ChatWindowCache.capturing && destinationRgb == GL11.GL_ONE_MINUS_SRC_ALPHA ? GL11.GL_ONE : sourceAlpha;
    }

    @ModifyVariable(method = "blendFuncSeparate", at = @At("HEAD"), argsOnly = true, ordinal = 3)
    private static int chatting$destinationAlpha(int destinationAlpha, int sourceRgb, int destinationRgb) {
        return ChatWindowCache.capturing && destinationRgb == GL11.GL_ONE_MINUS_SRC_ALPHA ? GL11.GL_ONE_MINUS_SRC_ALPHA : destinationAlpha;
    }
}
*///?}
