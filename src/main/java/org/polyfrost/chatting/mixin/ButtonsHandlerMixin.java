package org.polyfrost.chatting.mixin;

//? if > 1.8.9 {
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import org.polyfrost.chatting.compat.TextTunnelsCompat;
import org.spongepowered.asm.mixin.Mixin;
//? if >=26 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
//?} else {
/*import net.minecraft.client.gui.GuiGraphics;
*///?}
//? if >=1.21.11
import net.minecraft.client.input.MouseButtonEvent;

@IfModLoaded("text_tunnels")
@Mixin(targets = "org.olim.text_tunnels.ButtonsHandler", remap = false)
public class ButtonsHandlerMixin {

    //? if >=26.4 {
    @WrapMethod(method = "render", remap = false)
    private static void chatting$inline$hideButtons(GuiGraphicsExtractor graphics, Operation<Void> original) {
        if (!TextTunnelsCompat.getSuppressing()) original.call(graphics);
    }
    //?} else {
    /*@WrapMethod(method = "render", remap = false)
    //~ if <26 'GuiGraphicsExtractor' -> 'GuiGraphics'
    private static void chatting$inline$hideButtons(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta, Operation<Void> original) {
        if (!TextTunnelsCompat.getSuppressing()) original.call(graphics, mouseX, mouseY, delta);
    }
    *///?}

    //? if >=1.21.11 {
    @WrapMethod(method = "mouseClicked", remap = false)
    private static void chatting$swallowButtonClicks(MouseButtonEvent event, boolean doubleClick, Operation<Void> original) {
        if (!TextTunnelsCompat.getSuppressing()) original.call(event, doubleClick);
    }
    //?} else {
    /*@WrapMethod(method = "mouseClicked", remap = false)
    private static void chatting$swallowButtonClicks(double mouseX, double mouseY, int button, Operation<Void> original) {
        if (!TextTunnelsCompat.getSuppressing()) original.call(mouseX, mouseY, button);
    }
    *///?}
}
//?}
