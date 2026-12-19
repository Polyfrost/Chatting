package org.polyfrost.chatting.mixin;

//? if > 1.8.9 {
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import org.polyfrost.chatting.compat.TextTunnelsCompat;
import org.spongepowered.asm.mixin.Mixin;

@IfModLoaded("text_tunnels")
@Mixin(targets = "org.olim.text_tunnels.MessageReceiveHandler", remap = false)
public class MessageReceiveHandlerMixin {

    @WrapMethod(method = "isFilterInActive", remap = false)
    private static boolean chatting$suppressForChatTabs(Operation<Boolean> original) {
        return TextTunnelsCompat.getSuppressing() || original.call();
    }
}
//?}
