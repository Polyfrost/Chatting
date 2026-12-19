package org.polyfrost.chatting.mixin;

//? if > 1.8.9 {
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
//? if <1.21.10 {
/*import net.minecraft.client.gui.screens.Screen;
*///?}
import org.polyfrost.chatting.Chatting;
import org.polyfrost.chatting.config.ChattingConfig;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(MouseHandler.class)
public class MouseHandlerMixin {
    @WrapMethod(method = "onScroll")
    private void chatting$peekScroll(long handle, double xOffset, double yOffset, Operation<Void> original) {
        if (!chatting$scrollPeek(yOffset)) original.call(handle, xOffset, yOffset);
    }

    @Unique
    private static boolean chatting$scrollPeek(double yOffset) {
        if (!Chatting.INSTANCE.getPeeking() || !ChattingConfig.INSTANCE.getPeekScrolling()) return false;
        Minecraft mc = Minecraft.getInstance();
        //? if >=26.2 {
        if (mc.gui.overlay() != null || mc.gui.screen() != null || mc.player == null) return false;
        //?} else {
        /*if (mc.getOverlay() != null || mc.screen != null || mc.player == null) return false;
        *///?}
        if (yOffset == 0.0) return false;

        int amount = (int) Math.signum(yOffset);
        //? if >=1.21.10 {
        boolean shift = mc.hasShiftDown();
        //?} else {
        /*boolean shift = Screen.hasShiftDown();
        *///?}
        if (!shift) amount *= 7;

        //? if >=26.2 {
        mc.gui.hud.getChat().scrollChat(amount);
        //?} else {
        /*mc.gui.getChat().scrollChat(amount);
        *///?}
        return true;
    }
}
//?} else {
/*import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import org.lwjgl.input.Mouse;
import org.polyfrost.chatting.Chatting;
import org.polyfrost.chatting.config.ChattingConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

// 1.8.9 reads the scroll wheel in Minecraft.tick
@Mixin(Minecraft.class)
public class MouseHandlerMixin {
    @WrapOperation(method = "tick", at = @At(value = "INVOKE", target = "Lorg/lwjgl/input/Mouse;getEventDWheel()I"))
    private int chatting$peekScroll(Operation<Integer> original) {
        int wheel = original.call();
        if (!Chatting.INSTANCE.getPeeking() || !ChattingConfig.INSTANCE.getPeekScrolling()) return wheel;
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen != null || mc.player == null) return wheel;
        if (wheel == 0) return wheel;

        int amount = wheel > 0 ? 1 : -1;
        if (!Screen.hasShiftDown()) amount *= 7;

        mc.gui.getChat().scrollChat(amount);
        return 0;
    }
}
*///?}
