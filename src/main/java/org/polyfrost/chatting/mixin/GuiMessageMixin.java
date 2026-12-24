package org.polyfrost.chatting.mixin;

//? if >=1.21.11 {
//? if >=26 {
import net.minecraft.client.multiplayer.chat.GuiMessage;
//?} else
//import net.minecraft.client.GuiMessage;
import net.minecraft.network.chat.FormattedText;
import org.polyfrost.chatting.chat.OwnMessages;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(GuiMessage.class)
public class GuiMessageMixin {

    @ModifyArg(method = "splitLines", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/ComponentRenderUtils;wrapComponents(Lnet/minecraft/network/chat/FormattedText;ILnet/minecraft/client/gui/Font;)Ljava/util/List;"), index = 0)
    private FormattedText chatting$styleOwn(FormattedText text) {
        return OwnMessages.styling ? OwnMessages.style(text) : text;
    }
}
//?}
//? if <1.21.11 {
/*public class GuiMessageMixin {
}
*///?}
