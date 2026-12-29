package org.polyfrost.chatting.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.ChatComponent;
import org.polyfrost.chatting.Chatting;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
//? if >=26 {
import net.minecraft.client.multiplayer.chat.GuiMessage;
//?} else {
/*import net.minecraft.client.GuiMessage;
*///?}
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;
import org.objectweb.asm.Opcodes;
import net.minecraft.util.Mth;
import org.polyfrost.chatting.chat.ChatBackground;
import org.polyfrost.chatting.chat.ChatButtons;
import org.polyfrost.chatting.chat.ChatDimensions;
import org.polyfrost.chatting.chat.ChatHeads;
import org.polyfrost.chatting.chat.ChatHover;
import org.polyfrost.chatting.chat.ChatScrolling;
import org.polyfrost.chatting.chat.ChatSearch;
import org.polyfrost.chatting.chat.ChatTabs;
import org.polyfrost.chatting.chat.OwnMessages;
import org.polyfrost.chatting.chat.RoundedChat;
import org.polyfrost.chatting.chat.SmoothChat;
import org.polyfrost.chatting.config.ChattingConfig;
import org.spongepowered.asm.mixin.Shadow;
import org.polyfrost.chatting.hook.ChatComponentHook;
import org.polyfrost.chatting.hook.ChatLineHook;
import org.polyfrost.chatting.hud.ChatPreview;
import org.polyfrost.chatting.hud.ChatWindowHud;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.Font;
//? if > 1.8.9 <=1.21.10 {
/*import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.util.FormattedCharSequence;
*///?}
//? if <26 {
/*import net.minecraft.client.gui.GuiGraphics;
*///?}
//? if >=26 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
//?}
//? if = 1.8.9 {
/*import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.platform.Window;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.render.platform.GLX;
import com.mojang.blaze3d.platform.GlStateManager;
import kotlin.ranges.IntRange;
import org.lwjgl.input.Mouse;
import org.polyfrost.chatting.chat.ChatWindowCache;
import org.spongepowered.asm.mixin.injection.Constant;
*///?}

@Mixin(ChatComponent.class)
public class ChatComponentMixin implements ChatComponentHook {
    @Shadow
    //~ if =1.8.9 'refreshTrimmedMessages' -> 'rescaleChat'
    private void refreshTrimmedMessages() {
        throw new AssertionError();
    }

    @Override
    public void chatting$refresh() {
        //~ if =1.8.9 'refreshTrimmedMessages' -> 'rescaleChat'
        refreshTrimmedMessages();
    }

    //? if = 1.8.9 {
    /*@Shadow @Final private Minecraft minecraft;
    @Shadow @Final private List<GuiMessage> allMessages;
    @Shadow private boolean hasNewMessagesSinceScroll;
    *///?}

    //? if = 1.8.9 {
    /*// 1.8.9 render has no focused parameter
    @Inject(method = "isChatFocused", at = @At("HEAD"), cancellable = true)
    private void chatting$peek(CallbackInfoReturnable<Boolean> cir) {
        if (Chatting.INSTANCE.getPeeking()) cir.setReturnValue(true);
    }
    *///?} elif <=1.21.10 {
    /*@ModifyVariable(method = "render", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private boolean chatting$peek(boolean focused) {
        return focused || Chatting.INSTANCE.getPeeking() || ChatWindowHud.isEditing();
    }
    *///?} elif <26 {
    /*@ModifyVariable(method = "render(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/gui/Font;IIIZZ)V", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private boolean chatting$peek(boolean focused) {
        return focused || Chatting.INSTANCE.getPeeking() || ChatWindowHud.isEditing();
    }
    *///?} else {
    //~ if >=26.4 'Font;IIIL' -> 'Font;IL'
    @ModifyVariable(method = "extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/gui/Font;ILnet/minecraft/client/gui/components/ChatComponent$DisplayMode;Z)V", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private ChatComponent.DisplayMode chatting$peek(ChatComponent.DisplayMode mode) {
        return (mode == ChatComponent.DisplayMode.BACKGROUND && (Chatting.INSTANCE.getPeeking() || ChatWindowHud.isEditing()))
                ? ChatComponent.DisplayMode.FOREGROUND
                : mode;
    }
    //?}

    @Inject(method = "getWidth()I", at = @At("HEAD"), cancellable = true)
    private void chatting$width(CallbackInfoReturnable<Integer> cir) {
        if (ChattingConfig.INSTANCE.getCustomChatWidth()) cir.setReturnValue(ChatDimensions.width());
    }

    @Inject(method = "getHeight()I", at = @At("HEAD"), cancellable = true)
    private void chatting$height(CallbackInfoReturnable<Integer> cir) {
        boolean focused = ((ChatComponent) (Object) this).isChatFocused();
        boolean peeking = Chatting.INSTANCE.getPeeking() && !focused;
        if (!peeking && !ChattingConfig.INSTANCE.getCustomChatHeight()) return;
        cir.setReturnValue(ChatDimensions.height(focused || peeking));
    }

    //? if >=1.21.11 <26 {
    /*@WrapMethod(method = "render(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/gui/Font;IIIZZ)V")
    private void chatting$inline$chatWindow(GuiGraphics graphics, Font font, int ticks, int mouseX, int mouseY, boolean focused, boolean changeCursor, Operation<Void> original) {
        ChatScrolling.INSTANCE.step(chatScrollbarPos);
        boolean hud = ChatWindowHud.isActive();
        float smoothDy = ChatWindowHud.isEditing() ? 0f : SmoothChat.INSTANCE.translateY(chatScrollbarPos > 0);
        boolean posed = hud || smoothDy != 0f;
        if (posed) {
            graphics.pose().pushMatrix();
            if (smoothDy != 0f) graphics.pose().translate(0.0F, smoothDy);
            if (hud) {
                float scale = ChatWindowHud.chatScale();
                graphics.pose().translate(ChatWindowHud.chatTranslateX(), ChatWindowHud.chatTranslateY());
                if (scale != 1f) graphics.pose().scale(scale, scale);
                graphics.pose().translate(-ChatWindowHud.anchorLeft(), -ChatWindowHud.anchorTop());
            }
        }
        original.call(graphics, font, ticks, mouseX, mouseY, focused, changeCursor);
        chatting$restorePreview();
        if (posed) graphics.pose().popMatrix();
    }

    @Inject(method = "render(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/gui/Font;IIIZZ)V", at = @At("HEAD"), cancellable = true)
    private void chatting$beginChat(CallbackInfo ci) {
        if (ChatWindowHud.shouldHideForVisibility(((ChatComponent) (Object) this).isChatFocused())) {
            ci.cancel();
            return;
        }
        ChatHeads.INSTANCE.hideRepeated((ChatComponent) (Object) this);
        chatting$installPreview();
    }
    *///?} elif >=26 {
    //~ if >=26.4 'Font;IIIL' -> 'Font;IL'
    @WrapMethod(method = "extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/gui/Font;ILnet/minecraft/client/gui/components/ChatComponent$DisplayMode;Z)V")
    //~ if >=26.4 'ticks, int mouseX, int mouseY, ChatComponent' -> 'ticks, ChatComponent'
    private void chatting$inline$chatWindow(GuiGraphicsExtractor graphics, Font font, int ticks, ChatComponent.DisplayMode mode, boolean changeCursor, Operation<Void> original) {
        ChatScrolling.INSTANCE.step(chatScrollbarPos);
        boolean hud = ChatWindowHud.isActive();
        float smoothDy = ChatWindowHud.isEditing() ? 0f : SmoothChat.INSTANCE.translateY(chatScrollbarPos > 0);
        boolean posed = hud || smoothDy != 0f;
        if (posed) {
            graphics.pose().pushMatrix();
            if (smoothDy != 0f) graphics.pose().translate(0.0F, smoothDy);
            if (hud) {
                float scale = ChatWindowHud.chatScale();
                graphics.pose().translate(ChatWindowHud.chatTranslateX(), ChatWindowHud.chatTranslateY());
                if (scale != 1f) graphics.pose().scale(scale, scale);
                graphics.pose().translate(-ChatWindowHud.anchorLeft(), -ChatWindowHud.anchorTop());
            }
        }
        //~ if >=26.4 'ticks, mouseX, mouseY, mode' -> 'ticks, mode'
        original.call(graphics, font, ticks, mode, changeCursor);
        chatting$restorePreview();
        if (posed) graphics.pose().popMatrix();
    }

    //~ if >=26.4 'Font;IIIL' -> 'Font;IL'
    @Inject(method = "extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/gui/Font;ILnet/minecraft/client/gui/components/ChatComponent$DisplayMode;Z)V", at = @At("HEAD"), cancellable = true)
    private void chatting$beginChat(CallbackInfo ci) {
        if (ChatWindowHud.shouldHideForVisibility(((ChatComponent) (Object) this).isChatFocused())) {
            ci.cancel();
            return;
        }
        ChatHeads.INSTANCE.hideRepeated((ChatComponent) (Object) this);
        chatting$installPreview();
    }
    //?}

    @Unique
    @Nullable
    private PlayerInfo chatting$pendingHead;
    @Unique
    private boolean chatting$headConsumed;
    @Unique
    private boolean chatting$pendingOwn;

    @Unique
    private boolean chatting$addingMessage;
    @Unique
    private int chatting$scrollPosBefore;

    //? if > 1.8.9 {
    @Unique
    @Nullable
    private GuiMessage chatting$currentMessage;

    @Inject(method = "addMessageToDisplayQueue", at = @At("HEAD"), cancellable = true)
    private void chatting$detectHead(GuiMessage guiMessage, CallbackInfo ci) {
        if ((ChatTabs.INSTANCE.shouldFilter() && !ChatTabs.INSTANCE.shouldRender(guiMessage.content()))
                || (ChatSearch.INSTANCE.shouldFilter() && !ChatSearch.INSTANCE.matches(guiMessage.content()))) {
            ci.cancel();
            return;
        }
        chatting$currentMessage = guiMessage;
        chatting$pendingOwn = OwnMessages.INSTANCE.shouldHighlight(guiMessage.content());
        chatting$headConsumed = false;
        chatting$pendingHead = ChatHeads.INSTANCE.detect(guiMessage.content());
        if (!chatting$refreshing) SmoothChat.INSTANCE.start();
        chatting$addingMessage = true;
        chatting$scrollPosBefore = chatScrollbarPos;
        OwnMessages.styling = chatting$pendingOwn;
    }

    @ModifyExpressionValue(method = "addMessageToDisplayQueue", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Mth;floor(D)I"))
    private int chatting$headWrapWidth(int width) {
        if (!ChattingConfig.INSTANCE.getShowChatHeads() || !ChatHeads.INSTANCE.shouldOffset(chatting$pendingHead)) return width;
        return width - 10;
    }

    @Inject(method = "addMessageToDisplayQueue", at = @At("RETURN"))
    private void chatting$endDisplayQueue(GuiMessage guiMessage, CallbackInfo ci) {
        OwnMessages.styling = false;
        if (!chatting$addingMessage) return;
        chatting$addingMessage = false;
        int delta = chatScrollbarPos - chatting$scrollPosBefore;
        if (delta != 0) ChatScrolling.INSTANCE.shift(delta);
    }

    @Unique
    private void chatting$applyHead(Object element) {
        if (!chatting$refreshing) SmoothChat.INSTANCE.addLine(((GuiMessage.Line) element).content());
        ((ChatLineHook) element).chatting$setParent(chatting$currentMessage);
        ((ChatLineHook) element).chatting$setOwn(chatting$pendingOwn);
        if (chatting$headConsumed) return;
        chatting$headConsumed = true;
        ((ChatLineHook) element).chatting$setPlayerInfo(chatting$pendingHead);
        ChatHeads.INSTANCE.tag(((GuiMessage.Line) element).content(), chatting$pendingHead);
    }
    //?} else {
    /*@Unique
    private int chatting$newLines;
    @Unique
    private boolean chatting$hidden;
    @Unique
    @Nullable
    private GuiMessage chatting$refreshedMessage;

    @Inject(method = "rescaleChat", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/ChatComponent;addMessage(Lnet/minecraft/network/chat/Component;IIZ)V"))
    private void chatting$trackRefreshed(CallbackInfo ci, @Local GuiMessage message) {
        chatting$refreshedMessage = message;
    }

    // 1.8.9 adds history and display lines together, so keep filtered messages in history
    @Inject(method = "addMessage(Lnet/minecraft/network/chat/Component;IIZ)V", at = @At("HEAD"), cancellable = true)
    private void chatting$detectHead(Component component, int chatLineId, int updateCounter, boolean displayOnly, CallbackInfo ci) {
        chatting$hidden = (ChatTabs.INSTANCE.shouldFilter() && !ChatTabs.INSTANCE.shouldRender(component))
            || (ChatSearch.INSTANCE.shouldFilter() && !ChatSearch.INSTANCE.matches(component));
        chatting$pendingOwn = !chatting$hidden && OwnMessages.INSTANCE.shouldHighlight(component);
        if (chatting$hidden) {
            if (displayOnly) ci.cancel();
            return;
        }
        chatting$newLines = 0;
        chatting$headConsumed = false;
        chatting$pendingHead = ChatHeads.INSTANCE.detect(component);
        if (!chatting$refreshing) SmoothChat.INSTANCE.start();
        chatting$addingMessage = true;
        chatting$scrollPosBefore = chatScrollbarPos;
    }

    @WrapOperation(method = "addMessage(Lnet/minecraft/network/chat/Component;IIZ)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/ComponentRenderUtils;wrapText(Lnet/minecraft/network/chat/Component;ILnet/minecraft/client/gui/Font;ZZ)Ljava/util/List;"))
    private List<Component> chatting$skipHiddenLines(Component text, int width, Font font, boolean keepFormatting, boolean forceColor, Operation<List<Component>> original) {
        return chatting$hidden ? List.of() : original.call(text, width, font, keepFormatting, forceColor);
    }

    // vanilla removes the old message with the same ID, which on a refresh is this one
    @WrapWithCondition(method = "addMessage(Lnet/minecraft/network/chat/Component;IIZ)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/ChatComponent;removeMessage(I)V"))
    private boolean chatting$keepRefreshed(ChatComponent chat, int id, Component component, int chatLineId, int updateCounter, boolean displayOnly) {
        return !displayOnly;
    }

    @ModifyExpressionValue(method = "addMessage(Lnet/minecraft/network/chat/Component;IIZ)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Mth;floor(F)I"))
    private int chatting$headWrapWidth(int width) {
        if (!ChattingConfig.INSTANCE.getShowChatHeads() || !ChatHeads.INSTANCE.shouldOffset(chatting$pendingHead)) return width;
        return width - 10;
    }

    @ModifyArg(method = "addMessage(Lnet/minecraft/network/chat/Component;IIZ)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/ComponentRenderUtils;wrapText(Lnet/minecraft/network/chat/Component;ILnet/minecraft/client/gui/Font;ZZ)Ljava/util/List;"), index = 0)
    private Component chatting$styleOwn(Component text) {
        return chatting$pendingOwn ? OwnMessages.style(text) : text;
    }

    @Inject(method = "addMessage(Lnet/minecraft/network/chat/Component;IIZ)V", at = @At("RETURN"))
    private void chatting$endDisplayQueue(Component component, int chatLineId, int updateCounter, boolean displayOnly, CallbackInfo ci) {
        if (!chatting$addingMessage) return;
        chatting$addingMessage = false;
        int delta = chatScrollbarPos - chatting$scrollPosBefore;
        if (delta != 0) ChatScrolling.INSTANCE.shift(delta);
        // the history entry only exists after vanilla adds it
        GuiMessage parent = displayOnly ? chatting$refreshedMessage : allMessages.get(0);
        // wrapped lines are inserted at the front, so index 0 ends the entry
        int count = Math.min(chatting$newLines, trimmedMessages.size());
        for (int i = 0; i < count; i++) {
            ChatLineHook line = trimmedMessages.get(i);
            line.chatting$setParent(parent);
            line.chatting$setEndOfEntry(i == 0);
        }
    }

    @Unique
    private void chatting$applyHead(Object element) {
        chatting$newLines++;
        if (!chatting$refreshing) SmoothChat.INSTANCE.addLine((GuiMessage) element);
        ((ChatLineHook) element).chatting$setOwn(chatting$pendingOwn);
        if (chatting$headConsumed) return;
        chatting$headConsumed = true;
        ((ChatLineHook) element).chatting$setPlayerInfo(chatting$pendingHead);
        ChatHeads.INSTANCE.tag((GuiMessage) element, chatting$pendingHead);
    }
    *///?}

    //? if > 1.8.9 <=1.21.10 {
    /*@ModifyArg(method = "addMessageToDisplayQueue", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/ComponentRenderUtils;wrapComponents(Lnet/minecraft/network/chat/FormattedText;ILnet/minecraft/client/gui/Font;)Ljava/util/List;"), index = 0)
    private FormattedText chatting$styleOwn(FormattedText text) {
        return chatting$pendingOwn ? OwnMessages.style(text) : text;
    }
    *///?}

    @Unique
    private boolean chatting$refreshing;

    @Shadow
    @Final
    //~ if =1.8.9 'GuiMessage.Line' -> 'GuiMessage'
    private List<GuiMessage.Line> trimmedMessages;

    @Unique
    private boolean chatting$previewing;

    @Unique
    //~ if =1.8.9 'GuiMessage.Line' -> 'GuiMessage'
    private final List<GuiMessage.Line> chatting$previewBackup = new ArrayList<>();

    // runs at HEAD so ChatTweaks can rewrap the real lines first, and the render wrap restores them even if another mod cancels
    @Unique
    private void chatting$installPreview() {
        if (!ChatWindowHud.isEditing()) return;
        chatting$previewing = true;
        chatting$previewBackup.clear();
        chatting$previewBackup.addAll(trimmedMessages);
        trimmedMessages.clear();
        trimmedMessages.addAll(ChatPreview.lines());
    }

    @Unique
    private void chatting$restorePreview() {
        if (!chatting$previewing) return;
        chatting$previewing = false;
        trimmedMessages.clear();
        trimmedMessages.addAll(chatting$previewBackup);
        chatting$previewBackup.clear();
    }

    @Shadow
    private int chatScrollbarPos;

    @Inject(method = "scrollChat", at = @At("HEAD"))
    private void chatting$armSmoothScroll(int amount, CallbackInfo ci) {
        if (chatting$addingMessage) return;
        ChatScrolling.INSTANCE.setShouldSmooth(true);
    }

    //~ if =1.8.9 'refreshTrimmedMessages' -> 'rescaleChat'
    @WrapMethod(method = "refreshTrimmedMessages")
    private void chatting$trackRefresh(Operation<Void> original) {
        chatting$refreshing = true;
        ChatHeads.INSTANCE.beginRefresh();
        try {
            original.call();
        } finally {
            ChatHeads.INSTANCE.endRefresh();
            chatting$refreshing = false;
            //? if = 1.8.9
            //chatting$refreshedMessage = null;
        }
    }

    //? if = 1.8.9 {
    /*// ordinal 0 is trimmedMessages, ordinal 1 is history
    @WrapOperation(method = "addMessage(Lnet/minecraft/network/chat/Component;IIZ)V", at = @At(value = "INVOKE", target = "Ljava/util/List;add(ILjava/lang/Object;)V", ordinal = 0))
    private void chatting$tagHead(List<Object> list, int index, Object element, Operation<Void> original) {
        chatting$applyHead(element);
        original.call(list, index, element);
    }
    *///?} elif <=1.21.10 {
    /*@WrapOperation(method = "addMessageToDisplayQueue", at = @At(value = "INVOKE", target = "Ljava/util/List;add(ILjava/lang/Object;)V"))
    private void chatting$tagHead(List<Object> list, int index, Object element, Operation<Void> original) {
        chatting$applyHead(element);
        original.call(list, index, element);
    }
    *///?} else {
    @WrapOperation(method = "addMessageToDisplayQueue", at = @At(value = "INVOKE", target = "Ljava/util/List;addFirst(Ljava/lang/Object;)V"))
    private void chatting$tagHead(List<Object> list, Object element, Operation<Void> original) {
        chatting$applyHead(element);
        original.call(list, element);
    }
    //?}

    //? if > 1.8.9 <=1.21.10 {
    /*@Unique
    private int chatting$visibleLines;

    @WrapMethod(method = "render")
    private void chatting$inline$chatWindow(GuiGraphics graphics, int tick, int mouseX, int mouseY, boolean focused, Operation<Void> original) {
        ChatScrolling.INSTANCE.step(chatScrollbarPos);
        boolean hud = ChatWindowHud.isActive();
        float smoothDy = ChatWindowHud.isEditing() ? 0f : SmoothChat.INSTANCE.translateY(chatScrollbarPos > 0);
        boolean posed = hud || smoothDy != 0f;
        if (posed) {
            float scale = ChatWindowHud.chatScale();
            graphics.pose().pushPose();
            if (smoothDy != 0f) graphics.pose().translate(0.0F, smoothDy, 0.0F);
            if (hud) {
                graphics.pose().translate(ChatWindowHud.chatTranslateX(), ChatWindowHud.chatTranslateY(), 0.0F);
                if (scale != 1f) graphics.pose().scale(scale, scale, 1.0F);
                graphics.pose().translate(-ChatWindowHud.anchorLeft(), -ChatWindowHud.anchorTop(), 0.0F);
            }
        }
        original.call(graphics, tick, mouseX, mouseY, focused);
        chatting$restorePreview();
        if (posed) graphics.pose().popPose();
    }

    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void chatting$beginChat(GuiGraphics graphics, int tick, int mouseX, int mouseY, boolean focused, CallbackInfo ci) {
        if (ChatWindowHud.shouldHideForVisibility(((ChatComponent) (Object) this).isChatFocused())) {
            ci.cancel();
            return;
        }
        ChatHeads.INSTANCE.hideRepeated((ChatComponent) (Object) this);
        chatting$installPreview();
        // the peek ModifyVariable may run after this, so the same OR is applied here
        chatting$visibleLines = chatting$countVisibleLines(tick,
            focused || Chatting.INSTANCE.getPeeking() || ChatWindowHud.isEditing());
    }

    @ModifyVariable(method = "render", at = @At("HEAD"), argsOnly = true, ordinal = 1)
    private int chatting$renderMouseX(int mouseX) {
        chatting$mouseX = (int) ChatWindowHud.mapMouseX(mouseX);
        return chatting$mouseX;
    }

    @ModifyVariable(method = "render", at = @At("HEAD"), argsOnly = true, ordinal = 2)
    private int chatting$renderMouseY(int mouseY) {
        chatting$mouseY = (int) ChatWindowHud.mapMouseY(mouseY);
        return chatting$mouseY;
    }

    @ModifyVariable(method = "getClickedComponentStyleAt", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private double chatting$styleX(double x) {
        return ChatWindowHud.mapMouseX(x);
    }

    @ModifyVariable(method = "getClickedComponentStyleAt", at = @At("HEAD"), argsOnly = true, ordinal = 1)
    private double chatting$styleY(double y) {
        return ChatWindowHud.mapMouseY(y);
    }

    @ModifyVariable(method = "getMessageTagAt", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private double chatting$tagX(double x) {
        return ChatWindowHud.mapMouseX(x);
    }

    @ModifyVariable(method = "getMessageTagAt", at = @At("HEAD"), argsOnly = true, ordinal = 1)
    private double chatting$tagY(double y) {
        return ChatWindowHud.mapMouseY(y);
    }

    @ModifyVariable(method = "handleChatQueueClicked", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private double chatting$queueX(double x) {
        return ChatWindowHud.mapMouseX(x);
    }

    @ModifyVariable(method = "handleChatQueueClicked", at = @At("HEAD"), argsOnly = true, ordinal = 1)
    private double chatting$queueY(double y) {
        return ChatWindowHud.mapMouseY(y);
    }
    *///?} elif = 1.8.9 {
    /*@WrapMethod(method = "render")
    private void chatting$chatWindow(int ticks, Operation<Void> original) {
        ChatScrolling.INSTANCE.step(chatScrollbarPos);
        Window window = minecraft.getWindow();
        IntRange highlighted = chatting$findHighlightedLines(window);
        chatting$firstHighlighted = highlighted.getFirst();
        chatting$lastHighlighted = highlighted.getLast();
        if (chatting$canCache(ticks)) {
            chatting$drawCached(ticks, window, original);
            return;
        }
        GlStateManager.pushMatrix();
        chatting$poseWindow();
        original.call(ticks);
        chatting$restorePreview();
        GlStateManager.popMatrix();
    }

    @Unique
    private void chatting$poseWindow() {
        // vanilla draws chat 28px above the bottom edge, lift it to modern's 40
        if (ChattingConfig.INSTANCE.getModEnabled()) GlStateManager.translatef(0.0F, -12.0F, 0.0F);
        if (ChatWindowHud.isActive()) {
            // the gui has translated chat down by scaledHeight - 48, plus our lift above
            float guiY = minecraft.getWindow().getGuiScaledHeight() - 60;
            float scale = ChatWindowHud.chatScale();
            GlStateManager.translatef(0.0F, -guiY, 0.0F);
            GlStateManager.translatef(ChatWindowHud.chatTranslateX(), ChatWindowHud.chatTranslateY(), 0.0F);
            if (scale != 1f) GlStateManager.scalef(scale, scale, 1.0F);
            GlStateManager.translatef(-ChatWindowHud.anchorLeft(), -ChatWindowHud.anchorTop(), 0.0F);
            GlStateManager.translatef(0.0F, guiY, 0.0F);
        }
    }

    @Unique
    private boolean chatting$canCache(int ticks) {
        if (!ChattingConfig.INSTANCE.getModEnabled() || !GLX.useFbo() || minecraft.options.anaglyph || ChatWindowHud.isEditing()) return false;
        boolean focused = ((ChatComponent) (Object) this).isChatFocused();
        if (ChatWindowHud.shouldHideForVisibility(focused)) return false;
        int newest = ChatScrolling.INSTANCE.pos();
        if (newest >= trimmedMessages.size()) return false;
        if (focused || !ChattingConfig.INSTANCE.getFade()) return true;
        return ticks - trimmedMessages.get(newest).getTimeOfCreation() + chatting$fadeOffset() < 200;
    }

    @Unique
    private int[] chatting$windowState(int ticks, Window window) {
        ChattingConfig config = ChattingConfig.INSTANCE;
        boolean moved = ChatWindowHud.isActive();
        return new int[]{
            ticks,
            ChatScrolling.INSTANCE.pos(),
            chatScrollbarPos,
            hasNewMessagesSinceScroll ? 1 : 0,
            ((ChatComponent) (Object) this).isChatFocused() ? 1 : 0,
            minecraft.screen instanceof ChatScreen ? 1 : 0,
            SmoothChat.INSTANCE.stillAnimating() ? 1 : 0,
            chatting$firstHighlighted,
            chatting$lastHighlighted,
            config.getChatBackgroundColor().getArgb(),
            config.getUnfocusedChatBackgroundColor().getArgb(),
            config.getHoveredChatBackgroundColor().getArgb(),
            config.getOwnMessageColor().getArgb(),
            config.getOwnMessageTextColor().getArgb(),
            minecraft.width,
            minecraft.height,
            window.getGuiScale(),
            moved ? 1 : 0,
            moved ? Float.floatToIntBits(ChatWindowHud.chatTranslateX()) : 0,
            moved ? Float.floatToIntBits(ChatWindowHud.chatTranslateY()) : 0,
            moved ? Float.floatToIntBits(ChatWindowHud.chatScale()) : 0,
        };
    }

    @Unique
    private void chatting$drawCached(int ticks, Window window, Operation<Void> original) {
        ChatComponent self = (ChatComponent) (Object) this;
        int[] state = chatting$windowState(ticks, window);
        int from = ChatScrolling.INSTANCE.pos();
        List<GuiMessage> lines = trimmedMessages.subList(from, Math.min(from + self.getLinesPerPage(), trimmedMessages.size()));
        if (!ChatWindowCache.isCurrent(state, lines)) {
            ChatWindowCache.capture(state, lines, () -> {
                chatting$poseWindow();
                original.call(ticks);
            });
        }
        GlStateManager.pushMatrix();
        float slide = SmoothChat.INSTANCE.translateY(hasNewMessagesSinceScroll);
        if (slide != 0f) GlStateManager.translatef(0.0F, ChatWindowHud.isActive() ? slide * ChatWindowHud.chatScale() : slide, 0.0F);
        ChatWindowCache.draw();
        if (ChatWindowCache.hasLiveLines()) {
            chatting$poseWindow();
            GlStateManager.translatef(2.0F, 20.0F, 0.0F);
            GlStateManager.scalef(self.getScale(), self.getScale(), 1.0F);
            ChatWindowCache.drawLiveLines();
        }
        GlStateManager.popMatrix();
    }

    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void chatting$beginChat(int ticks, CallbackInfo ci) {
        if (ChatWindowHud.shouldHideForVisibility(((ChatComponent) (Object) this).isChatFocused())) {
            ci.cancel();
            return;
        }
        ChatHeads.INSTANCE.hideRepeated((ChatComponent) (Object) this);
        chatting$installPreview();
        chatting$bounds = ChattingConfig.INSTANCE.getRoundedChatCorners() ? chatting$roundedBounds(ticks) : null;
    }

    @Inject(method = "render", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/platform/GlStateManager;pushMatrix()V", ordinal = 0, shift = At.Shift.AFTER))
    private void chatting$translateNewMessage(int ticks, CallbackInfo ci) {
        if (chatting$previewing || ChatWindowCache.capturing) return;
        GlStateManager.translatef(0f, SmoothChat.INSTANCE.translateY(hasNewMessagesSinceScroll), 0f);
    }

    @ModifyVariable(method = "getMessageAt", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private int chatting$messageX(int x) {
        if (!ChatWindowHud.isActive()) return x;
        int factor = minecraft.getWindow().getGuiScale();
        return (int) (ChatWindowHud.mapMouseX((double) x / factor) * factor);
    }

    @ModifyVariable(method = "getMessageAt", at = @At("HEAD"), argsOnly = true, ordinal = 1)
    private int chatting$messageY(int y) {
        if (!ChatWindowHud.isActive()) return y;
        Window window = minecraft.getWindow();
        int factor = window.getGuiScale();
        int height = window.getGuiScaledHeight();
        return (int) ((height - ChatWindowHud.mapMouseY(height - (double) y / factor)) * factor);
    }

    // chat is drawn 40px above the bottom edge but vanilla hit tests from 27
    @ModifyExpressionValue(method = "getMessageAt", at = @At(value = "CONSTANT", args = "intValue=27"))
    private int chatting$alignComponentHitTest(int original) {
        return ChattingConfig.INSTANCE.getModEnabled() ? 40 : original;
    }

    @ModifyVariable(method = "getMessageAt", at = @At(value = "STORE", ordinal = 0), index = 11)
    private int chatting$skipHeadInHitTest(int textX, @Local GuiMessage line) {
        int offset = chatting$headOffset(line);
        return offset == 0 ? textX : textX + offset - 1;
    }
    *///?}

    //? if > 1.8.9 <=1.21.10 {
    /*@Unique
    private int chatting$mouseX;

    @Unique
    private int chatting$mouseY;

    @Unique
    private int chatting$drawHead(GuiGraphics graphics, GuiMessage.Line line, int x, int y, int alpha) {
        if (!ChattingConfig.INSTANCE.getShowChatHeads()) return x;
        PlayerInfo info = line.chatting$getPlayerInfo();
        if (info != null && !line.chatting$isHeadHidden()) {
            ChatHeads.INSTANCE.draw(graphics, info, x, y, alpha);
        }
        return ChatHeads.INSTANCE.shouldOffset(info) ? x + 10 : x;
    }

    @Unique
    private void chatting$drawHoverBackground(GuiGraphics graphics, int x1, int y1, int x2, int y2, int color, GuiMessage.Line line, Operation<Void> original) {
        boolean focused = ((ChatComponent) (Object) this).isChatFocused();
        if (focused) {
            x2 += ChatButtons.extraBackgroundWidth();
        }
        if (focused && chatting$highlighted(line)) {
            color = ChattingConfig.INSTANCE.getHoveredChatBackgroundColor().getArgb();
        } else {
            color = ChatBackground.tint(color, line);
        }
        int chatBottom = RoundedChat.chatBottom(graphics.guiHeight());
        // render loop iterates bottom to top so the top line comes from the precomputed visible line count
        int index = (chatBottom - y2) / ((ChatComponent) (Object) this).getLineHeight();
        boolean top = index == chatting$visibleLines - 1;
        boolean bottom = y2 == chatBottom;
        RoundedChat.fill((a, b, c, d, e) -> original.call(graphics, a, b, c, d, e), RoundedChat.scaler(graphics.pose()), x1, y1, x2, y2, color, top, bottom);
    }

    @Unique
    @SuppressWarnings("ReferenceEquality") // identity rather than indexOf because indexOf collapses duplicate messages
    private boolean chatting$highlighted(GuiMessage.Line line) {
        ChatComponent self = (ChatComponent) (Object) this;
        int start = ChatHover.scrollPos();
        int end = start + ChatHover.visibleRows(self);
        for (int i = start; i < end; i++) {
            if (trimmedMessages.get(i) == line) return ChatHover.highlighted(self, chatting$mouseX, chatting$mouseY, i);
        }
        return false;
    }

    // replicates the render loop per line visibility gate to find the topmost line whose background fill will run
    @Unique
    private int chatting$countVisibleLines(int tickCount, boolean focused) {
        int perPage = ((ChatComponent) (Object) this).getLinesPerPage();
        int scroll = chatting$previewing ? 0 : ChatScrolling.INSTANCE.pos();
        double opacity = Minecraft.getInstance().options.chatOpacity().get() * 0.8999999761581421 + 0.10000000149011612;
        int top = 0;
        for (int i = 0; i + scroll < trimmedMessages.size() && i < perPage; i++) {
            GuiMessage.Line line = trimmedMessages.get(i + scroll);
            if (line == null) continue;
            int added = ChattingConfig.INSTANCE.getFade() ? line.addedTime() - chatting$fadeOffset() : Integer.MAX_VALUE;
            int age = tickCount - added;
            if (!(age < 200 || focused)) continue;
            double factor = focused ? 1.0 : chatting$timeFactor(age);
            if ((int) (255.0 * factor * opacity) > 3) top = i + 1;
        }
        return top;
    }

    // copy of the vanilla render loop getTimeFactor
    @Unique
    private static double chatting$timeFactor(int age) {
        double t = age / 200.0;
        t = 1.0 - t;
        t *= 10.0;
        t = Mth.clamp(t, 0.0, 1.0);
        return t * t;
    }

    @WrapOperation(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;fill(IIIII)V", ordinal = 0))
    private void chatting$hoverBackground(GuiGraphics graphics, int x1, int y1, int x2, int y2, int color, Operation<Void> original, @Local GuiMessage.Line line) {
        chatting$drawHoverBackground(graphics, x1, y1, x2, y2, color, line, original);
    }

    @WrapOperation(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;drawString(Lnet/minecraft/client/gui/Font;Lnet/minecraft/util/FormattedCharSequence;III)I", ordinal = 0))
    private int chatting$renderLine(GuiGraphics graphics, Font font, FormattedCharSequence text, int x, int y, int color, Operation<Integer> original, @Local GuiMessage.Line line) {
        color = SmoothChat.INSTANCE.fadeColor(line.content(), color);
        int dx = chatting$drawHead(graphics, line, x, y, color >>> 24);
        Chatting.noShadowPass = ChattingConfig.INSTANCE.getTextRenderType() == 0;
        try {
            return original.call(graphics, font, text, dx, y, color);
        } finally {
            Chatting.noShadowPass = false;
        }
    }
    *///?} elif = 1.8.9 {
    /*@Unique
    private float chatting$drawHead(GuiMessage line, float x, float y, int alpha) {
        if (!ChattingConfig.INSTANCE.getShowChatHeads()) return x;
        PlayerInfo info = line.chatting$getPlayerInfo();
        if (info != null && !line.chatting$isHeadHidden()) {
            ChatHeads.INSTANCE.draw(new GuiGraphics(), info, (int) x, (int) y, alpha);
            // heads leave blending off
            GlStateManager.enableBlend();
        }
        return x + chatting$headOffset(line);
    }

    @Unique
    private static int chatting$headOffset(GuiMessage line) {
        if (!ChattingConfig.INSTANCE.getShowChatHeads()) return 0;
        return ChatHeads.INSTANCE.shouldOffset(line.chatting$getPlayerInfo()) ? 10 : 0;
    }

    // has to wrap outside Argentum, which skips this call while it batches chat text
    @WrapOperation(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/ChatComponent;fill(IIIII)V", ordinal = 0), order = 2000)
    private void chatting$inline$hoverBackground(int left, int top, int right, int bottom, int vanillaColor, Operation<Void> original) {
        right += chatting$buttonBackgroundWidth();
        int color = ChatBackground.tintLine(vanillaColor, -bottom / 9 + ChatHover.scrollPos());
        if (minecraft.screen instanceof ChatScreen && chatting$highlighted(bottom)) {
            color = ChattingConfig.INSTANCE.getHoveredChatBackgroundColor().getArgb();
        }
        int lineIndex = -bottom / 9;
        int[] bounds = chatting$bounds;
        RoundedChat.fill(GuiElement::fill, RoundedChat.scaler(new PoseStack()), left, top, right, bottom, color, bounds != null && lineIndex == bounds[1], bounds != null && lineIndex == bounds[0]);
        // vanilla's fill still runs for other mods, but transparent so only the rounded fill shows
        original.call(left, top, right, bottom, vanillaColor & 0x00FFFFFF);
    }

    @Unique
    private int @Nullable [] chatting$bounds;

    // replicates the render loop's per line visibility gate to find the first and last lines whose background fill will run
    @Unique
    private int[] chatting$roundedBounds(int ticks) {
        ChatComponent self = (ChatComponent) (Object) this;
        int visibleLines = Math.min(self.getLinesPerPage(), Math.max(0, trimmedMessages.size() - chatScrollbarPos));
        int first = -1;
        int last = -1;
        boolean keepMessagesVisible = !ChattingConfig.INSTANCE.getFade() || self.isChatFocused() || ChatWindowHud.isEditing();
        float opacity = minecraft.options.chatOpacity * 0.9F + 0.1F;

        for (int lineIndex = 0; lineIndex < visibleLines; lineIndex++) {
            GuiMessage line = trimmedMessages.get(lineIndex + chatScrollbarPos);
            int age = ticks - line.getTimeOfCreation() + chatting$fadeOffset();
            if (age >= 200 && !keepMessagesVisible) continue;

            double fade = 1.0D - age / 200.0D;
            fade = Math.max(0.0D, Math.min(1.0D, fade * 10.0D));
            int alpha = keepMessagesVisible ? 255 : (int) (255.0D * fade * fade);
            if ((int) (alpha * opacity) <= 3) continue;
            if (first < 0) first = lineIndex;
            last = lineIndex;
        }
        return new int[]{first, last};
    }

    @Unique
    private int chatting$buttonBackgroundWidth() {
        if (!ChattingConfig.INSTANCE.getExtendBG() || !(minecraft.screen instanceof ChatScreen)) return 0;
        return ChatButtons.extraBackgroundWidth();
    }

    @Unique
    private int chatting$firstHighlighted;

    @Unique
    private int chatting$lastHighlighted;

    @Unique
    private boolean chatting$highlighted(int bottom) {
        int line = -bottom / 9 + ChatHover.scrollPos();
        return line >= chatting$firstHighlighted && line <= chatting$lastHighlighted;
    }

    @Unique
    private IntRange chatting$findHighlightedLines(Window window) {
        if (!(minecraft.screen instanceof ChatScreen)) return IntRange.Companion.getEMPTY();
        int screenX = Mouse.getX() * window.getGuiScaledWidth() / minecraft.width;
        int screenY = window.getGuiScaledHeight() - Mouse.getY() * window.getGuiScaledHeight() / minecraft.height - 1;
        // truncated to match the buttons
        int mouseX = (int) ChatWindowHud.mapMouseX(screenX);
        int mouseY = (int) ChatWindowHud.mapMouseY(screenY);
        return ChatHover.highlightedLines((ChatComponent) (Object) this, mouseX, mouseY);
    }

    @WrapOperation(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Font;drawWithShadow(Ljava/lang/String;FFI)I"))
    private int chatting$renderLine(Font font, String text, float x, float y, int color, Operation<Integer> original, @Local GuiMessage line) {
        if (ChatWindowCache.isLive(line, text)) {
            ChatWindowCache.addLive(() -> chatting$drawLine(font, text, x, y, color, original, line));
            return 0;
        }
        return chatting$drawLine(font, text, x, y, color, original, line);
    }

    @Unique
    private int chatting$drawLine(Font font, String text, float x, float y, int color, Operation<Integer> original, GuiMessage line) {
        color = SmoothChat.INSTANCE.fadeColor(line, color);
        if (line.chatting$isOwn()) color = OwnMessages.textColor(color);
        float dx = chatting$drawHead(line, x, y, color >>> 24);
        Chatting.noShadowPass = ChattingConfig.INSTANCE.getTextRenderType() == 0;
        try {
            return original.call(font, text, dx, y, color);
        } finally {
            Chatting.noShadowPass = false;
        }
    }
    *///?}

    @Unique
    private int chatting$fadeOffset() {
        if (!ChattingConfig.INSTANCE.getModEnabled()) return 0;
        return 200 - (int) (ChattingConfig.INSTANCE.getFadeTime() * 20);
    }

    //? if = 1.8.9 {
    /*@ModifyVariable(method = "render", at = @At(value = "STORE", ordinal = 0), ordinal = 6)
    private int chatting$fadeAge(int age) {
        return age + chatting$fadeOffset();
    }

    @WrapOperation(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/ChatComponent;isChatFocused()Z"))
    private boolean chatting$fadeFocused(ChatComponent chat, Operation<Boolean> original) {
        return !ChattingConfig.INSTANCE.getFade() || original.call(chat) || ChatWindowHud.isEditing();
    }
    *///?} elif <=1.21.5 {
    /*@ModifyExpressionValue(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/GuiMessage$Line;addedTime()I"))
    private int chatting$fadeAge(int addedTime) {
        if (!ChattingConfig.INSTANCE.getFade()) return Integer.MAX_VALUE;
        return addedTime - chatting$fadeOffset();
    }
    *///?}

    //? if >=1.21.11 <26 {
    /*@ModifyArg(method = "render(Lnet/minecraft/client/gui/components/ChatComponent$ChatGraphicsAccess;IIZ)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/ChatComponent$AlphaCalculator;timeBased(I)Lnet/minecraft/client/gui/components/ChatComponent$AlphaCalculator;"), index = 0)
    private int chatting$fade(int tickCount) {
        if (!ChattingConfig.INSTANCE.getFade()) return tickCount - 1_000_000_000;
        return tickCount + chatting$fadeOffset();
    }
    *///?}

    //? if >=26 {
    @ModifyArg(method = "extractRenderState(Lnet/minecraft/client/gui/components/ChatComponent$ChatGraphicsAccess;IILnet/minecraft/client/gui/components/ChatComponent$DisplayMode;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/ChatComponent$AlphaCalculator;timeBased(I)Lnet/minecraft/client/gui/components/ChatComponent$AlphaCalculator;"), index = 0)
    private int chatting$fade(int tickCount) {
        if (!ChattingConfig.INSTANCE.getFade()) return tickCount - 1_000_000_000;
        return tickCount + chatting$fadeOffset();
    }
    //?}

    //? if = 1.8.9 {
    /*@ModifyExpressionValue(method = "render", at = @At(value = "FIELD", target = "Lnet/minecraft/client/gui/components/ChatComponent;chatScrollbarPos:I", opcode = Opcodes.GETFIELD))
    private int chatting$smoothScrollPos(int original) {
        return chatting$previewing ? 0 : (ChattingConfig.INSTANCE.getSmoothScrolling() ? ChatScrolling.INSTANCE.pos() : original);
    }

    @WrapWithCondition(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/ChatComponent;fill(IIIII)V", ordinal = 1))
    private boolean chatting$scrollBar1(int x1, int y1, int x2, int y2, int color) {
        return !ChattingConfig.INSTANCE.getRemoveScrollBar();
    }

    @WrapWithCondition(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/ChatComponent;fill(IIIII)V", ordinal = 2))
    private boolean chatting$scrollBar2(int x1, int y1, int x2, int y2, int color) {
        return !ChattingConfig.INSTANCE.getRemoveScrollBar();
    }
    *///?} elif <=1.21.5 {
    /*@ModifyExpressionValue(method = "render", at = @At(value = "FIELD", target = "Lnet/minecraft/client/gui/components/ChatComponent;chatScrollbarPos:I", opcode = Opcodes.GETFIELD))
    private int chatting$smoothScrollPos(int original) {
        return chatting$previewing ? 0 : (ChattingConfig.INSTANCE.getSmoothScrolling() ? ChatScrolling.INSTANCE.pos() : original);
    }

    @WrapWithCondition(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;fill(IIIIII)V"))
    private boolean chatting$scrollBar(GuiGraphics graphics, int x1, int y1, int x2, int y2, int z, int color) {
        return !ChattingConfig.INSTANCE.getRemoveScrollBar();
    }
    *///?}

    //? if >=1.21.11 <26 {
    /*@ModifyExpressionValue(method = {"render(Lnet/minecraft/client/gui/components/ChatComponent$ChatGraphicsAccess;IIZ)V", "forEachLine"}, at = @At(value = "FIELD", target = "Lnet/minecraft/client/gui/components/ChatComponent;chatScrollbarPos:I", opcode = Opcodes.GETFIELD))
    private int chatting$smoothScrollPos(int original) {
        return chatting$previewing ? 0 : (ChattingConfig.INSTANCE.getSmoothScrolling() ? ChatScrolling.INSTANCE.pos() : original);
    }

    @WrapWithCondition(method = "render(Lnet/minecraft/client/gui/components/ChatComponent$ChatGraphicsAccess;IIZ)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/ChatComponent$ChatGraphicsAccess;fill(IIIII)V", ordinal = 1))
    private boolean chatting$scrollBar1(ChatComponent.ChatGraphicsAccess access, int x1, int y1, int x2, int y2, int color) {
        return !ChattingConfig.INSTANCE.getRemoveScrollBar();
    }

    @WrapWithCondition(method = "render(Lnet/minecraft/client/gui/components/ChatComponent$ChatGraphicsAccess;IIZ)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/ChatComponent$ChatGraphicsAccess;fill(IIIII)V", ordinal = 2))
    private boolean chatting$scrollBar2(ChatComponent.ChatGraphicsAccess access, int x1, int y1, int x2, int y2, int color) {
        return !ChattingConfig.INSTANCE.getRemoveScrollBar();
    }
    *///?}

    //? if >=26 {
    @ModifyExpressionValue(method = {"extractRenderState(Lnet/minecraft/client/gui/components/ChatComponent$ChatGraphicsAccess;IILnet/minecraft/client/gui/components/ChatComponent$DisplayMode;)V", "forEachLine"}, at = @At(value = "FIELD", target = "Lnet/minecraft/client/gui/components/ChatComponent;chatScrollbarPos:I", opcode = Opcodes.GETFIELD))
    private int chatting$smoothScrollPos(int original) {
        return chatting$previewing ? 0 : (ChattingConfig.INSTANCE.getSmoothScrolling() ? ChatScrolling.INSTANCE.pos() : original);
    }

    @WrapWithCondition(method = "extractRenderState(Lnet/minecraft/client/gui/components/ChatComponent$ChatGraphicsAccess;IILnet/minecraft/client/gui/components/ChatComponent$DisplayMode;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/ChatComponent$ChatGraphicsAccess;fill(IIIII)V", ordinal = 2))
    private boolean chatting$scrollBar1(ChatComponent.ChatGraphicsAccess access, int x1, int y1, int x2, int y2, int color) {
        return !ChattingConfig.INSTANCE.getRemoveScrollBar();
    }

    @WrapWithCondition(method = "extractRenderState(Lnet/minecraft/client/gui/components/ChatComponent$ChatGraphicsAccess;IILnet/minecraft/client/gui/components/ChatComponent$DisplayMode;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/ChatComponent$ChatGraphicsAccess;fill(IIIII)V", ordinal = 3))
    private boolean chatting$scrollBar2(ChatComponent.ChatGraphicsAccess access, int x1, int y1, int x2, int y2, int color) {
        return !ChattingConfig.INSTANCE.getRemoveScrollBar();
    }
    //?}
}
