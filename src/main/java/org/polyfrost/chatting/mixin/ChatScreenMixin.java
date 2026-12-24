package org.polyfrost.chatting.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.Font;
//? if > 1.8.9
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.ChatComponent;
//? if > 1.8.9
import net.minecraft.client.gui.components.CommandSuggestions;
import net.minecraft.client.gui.components.EditBox;
//? if > 1.8.9
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;
import org.polyfrost.chatting.chat.ChatBackground;
import org.polyfrost.chatting.chat.ChatButtons;
import org.polyfrost.chatting.chat.ChatHeads;
import org.polyfrost.chatting.chat.ChatHover;
import org.polyfrost.chatting.chat.ChatScreenshot;
import org.polyfrost.chatting.chat.ChatScrolling;
import org.polyfrost.chatting.chat.ChatSearch;
import org.polyfrost.chatting.chat.ChatShortcuts;
import org.polyfrost.chatting.chat.ChatTabs;
import org.polyfrost.chatting.chat.ChatTabsRenderer;
import org.polyfrost.chatting.chat.RoundedChat;
import org.polyfrost.chatting.chat.Textures;
import org.polyfrost.chatting.config.ChattingConfig;
import org.polyfrost.chatting.hook.ChatComponentHook;
import org.polyfrost.chatting.hook.ChatLineHook;
import org.polyfrost.chatting.hud.ChatWindowHud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

//? if >=26 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.multiplayer.chat.GuiMessage;
//?} else {
/*//~ if =1.8.9 'net.minecraft.client.GuiMessage' -> 'net.minecraft.client.gui.ChatMessage'
import net.minecraft.client.GuiMessage;
import net.minecraft.client.gui.GuiGraphics;
*///?}
//? if <1.21.4
//import com.mojang.blaze3d.systems.RenderSystem;
//? if = 1.8.9 {
/*import com.mojang.blaze3d.vertex.PoseStack;
import org.polyfrost.oneconfig.api.platform.v1.Keys;
import org.polyfrost.oneconfig.api.platform.v1.Platform;
import org.spongepowered.asm.mixin.injection.ModifyArg;
*///?}
//? if >=1.21.10 {
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
//?}
//? if >=1.21.11 {
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.resources.Identifier;
//?} else {
/*//~ if =1.8.9 'ResourceLocation' -> 'Identifier'
import net.minecraft.resources.ResourceLocation;
*///?}
//? if >=1.21.6 {
import net.minecraft.client.gui.GuiPipeline;
//?}

@Mixin(ChatScreen.class)
public abstract class ChatScreenMixin extends Screen {

    //? if > 1.8.9 {
    protected ChatScreenMixin(Component title) {
        super(title);
    }
    //?}

    @Unique private boolean chatting$leftClicked;
    @Unique private boolean chatting$rightClicked;
    @Unique private boolean chatting$shortcutHeld;
    @Unique private boolean chatting$shiftHeld;
    @Unique private boolean chatting$altHeld;

    @Unique private List<String> chatting$tooltip;
    @Unique private boolean chatting$tooltipFixed;
    @Unique private int chatting$tooltipX;
    @Unique private int chatting$tooltipY;

    @Unique private static final boolean CHATTING$MAC = System.getProperty("os.name", "").toLowerCase().contains("mac");
    @Unique private static final String CHATTING$SHORTCUT_KEY = CHATTING$MAC ? "CMD" : "CTRL";

    @Unique private static final List<String> CHATTING$COPY_TOOLTIP = List.of(
            "§e§lCopy To Clipboard",
            "§b§lNORMAL CLICK§r §8- §7Full Message",
            "§b§l" + CHATTING$SHORTCUT_KEY + " CLICK§r §8- §7Single Line",
            "§b§lSHIFT CLICK§r §8- §7Screenshot Message",
            "",
            "§e§lModifiers",
            "§b§l" + (CHATTING$MAC ? "OPTION" : "ALT") + "§r §8- §7Formatting Codes"
    );

    @Unique private static final List<String> CHATTING$DELETE_TOOLTIP = List.of(
            "§e§lDelete From History",
            "§b§lNORMAL CLICK§r §8- §7Full Message",
            "§b§l" + CHATTING$SHORTCUT_KEY + " CLICK§r §8- §7Single Line"
    );

    @Unique private static final List<String> CHATTING$SEARCH_TOOLTIP = List.of("§eSearch Chat");
    @Unique private static final List<String> CHATTING$DELETE_HISTORY_TOOLTIP = List.of("§eClear Chat History");
    @Unique private static final List<String> CHATTING$SCREENSHOT_TOOLTIP = List.of("§eScreenshot Chat");

    @Unique private static final int CHATTING$SEARCH_BOX_HEIGHT = 12;
    @Unique private static final int CHATTING$SEARCH_BOX_BOTTOM_MARGIN = 26;
    @Unique private static final int CHATTING$GLOBAL_BUTTON_Y_OFFSET =
            (CHATTING$SEARCH_BOX_HEIGHT - ChatButtons.BUTTON_WIDTH + 1) / 2;
    @Unique private static final int CHATTING$GLOBAL_TOOLTIP_GAP = 8;
    @Unique private static final String CHATTING$NO_CHAT_REPORTS_ID = "nochatreports";
    @Unique private static final String CHATTING$NO_CHAT_REPORTS_PACKAGE = "com.aizistral.nochatreports.";
    @Unique private static final int CHATTING$NO_CHAT_REPORTS_BUTTON_SIZE = 20;
    @Unique private static final int CHATTING$NO_CHAT_REPORTS_BUTTON_RIGHT_MARGIN = 23;
    @Unique private static final int CHATTING$NO_CHAT_REPORTS_BUTTON_BOTTOM_MARGIN = 37;
    @Unique private static final int CHATTING$NO_CHAT_REPORTS_BUTTON_ROW_WIDTH = 100;
    @Unique private static final int CHATTING$NO_CHAT_REPORTS_BUTTON_Y_SHIFT = ChatButtons.BUTTON_WIDTH + 2;

    @Shadow protected EditBox input;
    //? if > 1.8.9 {
    @Shadow private CommandSuggestions commandSuggestions;
    //?}

    @Unique private EditBox chatting$searchBox;

    //? if > 1.8.9 {
    @Inject(method = "init", at = @At("TAIL"))
    private void chatting$initSearch(CallbackInfo ci) {
        if (!ChattingConfig.INSTANCE.getModEnabled()) return;
        int boxWidth = width / 4;
        int buttonRow = 3 * (ChatButtons.BUTTON_WIDTH + 2) + 12;
        EditBox box = new EditBox(this.font, width - boxWidth - buttonRow,
                height - CHATTING$SEARCH_BOX_BOTTOM_MARGIN, boxWidth, CHATTING$SEARCH_BOX_HEIGHT, Component.empty());
        box.setMaxLength(100);
        box.setResponder(ChatSearch.INSTANCE::setQuery);
        box.setVisible(ChatSearch.INSTANCE.getEnabled());
        addRenderableWidget(box);
        chatting$searchBox = box;
        // only sync when already active otherwise enabling suggestions pops the command list immediately for a chat opened with slash
        if (ChatSearch.INSTANCE.getEnabled()) {
            chatting$syncSearchBox();
        }
        chatting$offsetNoChatReportsButtons();
    }
    //?} else {
    /*// 1.8.9 text fields aren't screen widgets
    @Inject(method = "init", at = @At("TAIL"))
    private void chatting$initSearch(CallbackInfo ci) {
        if (!ChattingConfig.INSTANCE.getModEnabled()) return;
        int boxWidth = width / 4;
        int buttonRow = 3 * (ChatButtons.BUTTON_WIDTH + 2) + 12;
        EditBox box = new EditBox(0, this.font, width - boxWidth - buttonRow,
                height - CHATTING$SEARCH_BOX_BOTTOM_MARGIN, boxWidth, CHATTING$SEARCH_BOX_HEIGHT);
        box.setMaxLength(100);
        box.setVisible(ChatSearch.INSTANCE.getEnabled());
        chatting$searchBox = box;
        if (ChatSearch.INSTANCE.getEnabled()) {
            chatting$syncSearchBox();
        }
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void chatting$tickSearch(CallbackInfo ci) {
        if (chatting$searchBox != null && chatting$searchBox.isVisible()) chatting$searchBox.tick();
    }
    *///?}

    @Inject(method = "removed", at = @At("HEAD"))
    private void chatting$closeSearch(CallbackInfo ci) {
        ChatSearch.INSTANCE.close();
    }

    @Unique
    private void chatting$toggleSearch() {
        ChatSearch.INSTANCE.toggle();
        chatting$syncSearchBox();
    }

    // polled each frame so it runs after screen focus machinery avoiding reentrancy of hooking setFocused mid transfer
    @Unique
    private void chatting$closeSearchOnFocusLoss() {
        if (chatting$searchBox == null || !ChatSearch.INSTANCE.getEnabled()) return;
        if (chatting$searchBox.isFocused()) return;
        ChatSearch.INSTANCE.close();
        chatting$syncSearchBox();
    }

    //? if > 1.8.9 {
    @Unique
    private void chatting$syncSearchBox() {
        if (chatting$searchBox == null) return;
        boolean on = ChatSearch.INSTANCE.getEnabled();
        chatting$searchBox.setVisible(on);
        chatting$searchBox.setValue(ChatSearch.INSTANCE.getQuery());
        if (on) {
            // vanilla input uses setCanLoseFocus(false) so setFocused(false) does nothing and it keeps its caret
            input.setCanLoseFocus(true);
            input.setFocused(false);
            // disabling suggestions also blocks the async completion callback from reshowing the popup which hide() alone leaves open
            commandSuggestions.setAllowSuggestions(false);
            chatting$searchBox.setFocused(true);
            this.setFocused(chatting$searchBox);
            ChatSearch.INSTANCE.refresh();
        } else {
            chatting$searchBox.setFocused(false);
            input.setFocused(true);
            input.setCanLoseFocus(false);
            this.setFocused(input);
            commandSuggestions.setAllowSuggestions(true);
            commandSuggestions.updateCommandInfo();
        }
    }
    //?} else {
    /*@Unique
    private void chatting$syncSearchBox() {
        if (chatting$searchBox == null) return;
        boolean on = ChatSearch.INSTANCE.getEnabled();
        chatting$searchBox.setVisible(on);
        chatting$searchBox.setValue(ChatSearch.INSTANCE.getQuery());
        input.setCanLoseFocus(on);
        input.setFocused(!on);
        chatting$searchBox.setFocused(on);
        if (on) ChatSearch.INSTANCE.refresh();
    }
    *///?}

    // handleChatInput routes anything still starting with slash through sendCommand so expand shortcuts before vanilla routes it
    //? if > 1.8.9 {
    @ModifyVariable(method = "handleChatInput", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    //?} else {
    /*@ModifyArg(method = "keyPressed", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/ChatScreen;sendChatMessage(Ljava/lang/String;)V"), index = 0)
    *///?}
    private String chatting$applyShortcuts(String message) {
        return ChatTabs.INSTANCE.applyPrefix(ChatShortcuts.INSTANCE.handleSentCommand(message));
    }

    @Unique
    private static void chatting$fillInput(RoundedChat.FillSink sink, RoundedChat.PoseScaler poser, int x1, int y1, int x2, int y2, int color) {
        ChattingConfig cfg = ChattingConfig.INSTANCE;
        int radius = cfg.getRoundedInputCorners() ? Math.round(cfg.getInputCornerRadius()) : 0;
        RoundedChat.fill(sink, poser, x1, y1, x2, y2, ChatBackground.tintInput(color), radius, true, true);
    }

    // the input box background is the only fill in this method
    //? if >=26 {
    @WrapOperation(method = "extractRenderState", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;fill(IIIII)V"))
    private void chatting$inputBackground(GuiGraphicsExtractor graphics, int x1, int y1, int x2, int y2, int color, Operation<Void> original) {
        chatting$fillInput((a, b, c, d, e) -> original.call(graphics, a, b, c, d, e), RoundedChat.scaler(graphics.pose()), x1, y1, x2, y2, color);
    }
    //?} elif > 1.8.9 {
    /*@WrapOperation(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;fill(IIIII)V"))
    private void chatting$inputBackground(GuiGraphics graphics, int x1, int y1, int x2, int y2, int color, Operation<Void> original) {
        chatting$fillInput((a, b, c, d, e) -> original.call(graphics, a, b, c, d, e), RoundedChat.scaler(graphics.pose()), x1, y1, x2, y2, color);
    }
    *///?} else {
    /*@WrapOperation(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/ChatScreen;fill(IIIII)V"))
    private void chatting$inputBackground(int x1, int y1, int x2, int y2, int color, Operation<Void> original) {
        chatting$fillInput((a, b, c, d, e) -> original.call(a, b, c, d, e), RoundedChat.scaler(new PoseStack()), x1, y1, x2, y2, color);
    }
    *///?}

    // draw tabs before the vanilla suggestion popup so suggestions paint on top Polyfrost/Chatting#101 Polyfrost/Chatting#135
    //? if >=26.4 {
    @Inject(method = "extractRenderState", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/CommandSuggestions;extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V"))
    private void chatting$renderTabsLayer(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        ChatTabsRenderer.INSTANCE.draw(graphics, graphics.mouseX(), graphics.mouseY());
    }
    //?} elif >=26 {
    /*@Inject(method = "extractRenderState", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/CommandSuggestions;extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;II)V"))
    private void chatting$renderTabsLayer(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        ChatTabsRenderer.INSTANCE.draw(graphics, mouseX, mouseY);
    }
    *///?} elif > 1.8.9 {
    /*@Inject(method = "render", at = @At("HEAD"))
    private void chatting$renderTabsLayer(GuiGraphics graphics, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        ChatTabsRenderer.INSTANCE.draw(graphics, mouseX, mouseY);
    }
    *///?} else {
    /*@Inject(method = "render", at = @At("HEAD"))
    private void chatting$renderTabsLayer(int mouseX, int mouseY, float delta, CallbackInfo ci) {
        ChatTabsRenderer.INSTANCE.draw(new GuiGraphics(), mouseX, mouseY);
    }
    *///?}

    //? if >=26.4 {
    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void chatting$renderTabs(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        int mouseX = graphics.mouseX();
        int mouseY = graphics.mouseY();
    //?} elif >=26 {
    /*@Inject(method = "extractRenderState", at = @At("TAIL"))
    private void chatting$renderTabs(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta, CallbackInfo ci) {
    *///?} elif > 1.8.9 {
    /*@Inject(method = "render", at = @At("TAIL"))
    private void chatting$renderTabs(GuiGraphics graphics, int mouseX, int mouseY, float delta, CallbackInfo ci) {
    *///?} else {
    /*@Inject(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/ChatComponent;getMessageAt(II)Lnet/minecraft/network/chat/Component;"))
    private void chatting$renderTabs(int mouseX, int mouseY, float delta, CallbackInfo ci) {
        GuiGraphics graphics = new GuiGraphics();
        if (chatting$searchBox != null && chatting$searchBox.isVisible()) chatting$searchBox.render();
    *///?}
        chatting$tooltip = null;
        chatting$tooltipFixed = false;
        chatting$lineButtons(graphics, mouseX, mouseY);
        chatting$globalButtons(graphics, mouseX, mouseY);
        chatting$closeSearchOnFocusLoss();
        chatting$drawTooltip(graphics, mouseX, mouseY);
        chatting$leftClicked = false;
        chatting$rightClicked = false;
    }

    @Unique
    private void chatting$lineButtons(Object g0, int mouseX, int mouseY) {
        //? if >=26 {
        GuiGraphicsExtractor graphics = (GuiGraphicsExtractor) g0;
        //?} else {
        /*GuiGraphics graphics = (GuiGraphics) g0;
        *///?}
        ChattingConfig cfg = ChattingConfig.INSTANCE;
        boolean perLine = ChatButtons.hasPerLineButtons();
        if (!perLine && !cfg.getRightClickCopy()) return;

        //? if >=26.2 {
        ChatComponent chat = minecraft.gui.hud.getChat();
        //?} else {
        /*ChatComponent chat = minecraft.gui.getChat();
        *///?}
        ChatComponentAccessor acc = (ChatComponentAccessor) chat;
        float chatScale = (float) acc.chatting$getScale();
        if (chatScale <= 0f) return;

        int mx = (int) ChatWindowHud.mapMouseX(mouseX);
        int my = (int) ChatWindowHud.mapMouseY(mouseY);

        int lineIndex = ChatHover.hoveredLine(chat, mx, my);
        if (lineIndex < 0) return;
        int messageIndex = ChatHover.entryBottom(chat, lineIndex);

        boolean rightClickCopies = chatting$rightClicked && cfg.getRightClickCopy()
                && (!cfg.getRightClickCopyCtrl() || chatting$shortcutHeld);
        if (rightClickCopies) chatting$copyLine(acc, messageIndex, lineIndex);
        if (!perLine) {
            return;
        }

        //~ if =1.8.9 'acc.chatting$getLineHeight()' -> '9'
        int lineHeight = acc.chatting$getLineHeight();
        int stripStart = ChatHover.stripStart(chat);
        int row = lineIndex - ChatHover.scrollPos();
        int top = chatting$chatBottomLocal(chatScale) - (row + 1) * lineHeight
                + (int) Math.ceil((lineHeight - 9) / 2.0);

        boolean hud = ChatWindowHud.isActive();
        float hudScale = ChatWindowHud.chatScale();
        float slide = ChatHover.slideY(chat);
        int by = (int) (my - slide);
        //? if <1.21.6 {
        /*graphics.pose().pushPose();
        if (hud) {
            graphics.pose().translate(ChatWindowHud.chatTranslateX(), ChatWindowHud.chatTranslateY(), 0f);
            if (hudScale != 1f) graphics.pose().scale(hudScale, hudScale, 1f);
            graphics.pose().translate(-ChatWindowHud.anchorLeft(), -ChatWindowHud.anchorTop(), 0f);
        }
        graphics.pose().translate(0f, slide, 0f);
        graphics.pose().scale(chatScale, chatScale, 1f);
        *///?} else {
        graphics.pose().pushMatrix();
        if (hud) {
            graphics.pose().translate(ChatWindowHud.chatTranslateX(), ChatWindowHud.chatTranslateY());
            if (hudScale != 1f) graphics.pose().scale(hudScale, hudScale);
            graphics.pose().translate(-ChatWindowHud.anchorLeft(), -ChatWindowHud.anchorTop());
        }
        graphics.pose().translate(0f, slide);
        graphics.pose().scale(chatScale, chatScale);
        //?}

        int slot = 0;
        if (cfg.getChatCopy()) {
            chatting$button(graphics, Textures.COPY, stripStart + slot * (ChatButtons.BUTTON_WIDTH + ChatButtons.BUTTON_GAP), top,
                    chatScale, mx, by, CHATTING$COPY_TOOLTIP, () -> chatting$copyAction(acc, messageIndex, lineIndex));
            slot++;
        }
        if (cfg.getChatDelete()) {
            chatting$button(graphics, Textures.DELETE, stripStart + slot * (ChatButtons.BUTTON_WIDTH + ChatButtons.BUTTON_GAP), top,
                    chatScale, mx, by, CHATTING$DELETE_TOOLTIP, () -> chatting$deleteAction(acc, lineIndex));
        }

        //? if <1.21.6 {
        /*graphics.pose().popPose();
        *///?} else {
        graphics.pose().popMatrix();
        //?}
    }

    @Unique
    //~ if =1.8.9 'GuiMessage.Line' -> 'ChatMessage'
    private List<GuiMessage.Line> chatting$entryLines(ChatComponentAccessor acc, int messageIndex) {
        //~ if =1.8.9 'GuiMessage.Line' -> 'ChatMessage'
        List<GuiMessage.Line> visible = acc.chatting$getTrimmedMessages();
        //~ if =1.8.9 'GuiMessage.Line' -> 'ChatMessage'
        ArrayList<GuiMessage.Line> parts = new ArrayList<>();
        if (messageIndex < 0 || messageIndex >= visible.size()) return parts;
        parts.add(visible.get(messageIndex));
        for (int i = messageIndex + 1; i < visible.size(); i++) {
            //~ if =1.8.9 'visible.get(i).endOfEntry()' -> '((ChatLineHook) visible.get(i)).chatting$isEndOfEntry()'
            if (visible.get(i).endOfEntry()) break;
            parts.add(0, visible.get(i));
        }
        return parts;
    }

    @Unique
    private void chatting$copyLine(ChatComponentAccessor acc, int messageIndex, int lineIndex) {
        ChatScreenshot.copyText(chatting$entryLines(acc, messageIndex), chatting$messageForLine(acc, lineIndex), false);
    }

    @Unique
    private void chatting$copyAction(ChatComponentAccessor acc, int messageIndex, int lineIndex) {
        if (chatting$shiftHeld) {
            ChatScreenshot.copyImage(chatting$entryLines(acc, messageIndex));
            return;
        }
        boolean fmt = chatting$altHeld;
        if (chatting$shortcutHeld) {
            //~ if =1.8.9 'GuiMessage.Line' -> 'ChatMessage'
            List<GuiMessage.Line> visible = acc.chatting$getTrimmedMessages();
            if (lineIndex >= visible.size()) return;
            ChatScreenshot.copyText(Collections.singletonList(visible.get(lineIndex)), null, fmt);
        } else {
            ChatScreenshot.copyText(chatting$entryLines(acc, messageIndex), chatting$messageForLine(acc, lineIndex), fmt);
        }
    }

    @Unique
    private void chatting$deleteAction(ChatComponentAccessor acc, int lineIndex) {
        if (chatting$shortcutHeld) {
            //~ if =1.8.9 'GuiMessage.Line' -> 'ChatMessage'
            List<GuiMessage.Line> visible = acc.chatting$getTrimmedMessages();
            if (lineIndex >= visible.size()) return;
            visible.remove(lineIndex);
            chatting$keepScroll(acc, lineIndex < acc.chatting$getScrollbarPos() ? 1 : 0);
            return;
        }
        chatting$deleteForLine(acc, lineIndex);
    }

    @Unique
    private Component chatting$messageForLine(ChatComponentAccessor acc, int lineIndex) {
        //~ if =1.8.9 'GuiMessage.Line' -> 'ChatMessage'
        List<GuiMessage.Line> trimmed = acc.chatting$getTrimmedMessages();
        if (lineIndex < 0 || lineIndex >= trimmed.size()) return null;
        //~ if =1.8.9 'GuiMessage' -> 'ChatMessage'
        GuiMessage parent = ((ChatLineHook) (Object) trimmed.get(lineIndex)).chatting$getParent();
        //~ if =1.8.9 'content()' -> 'getText()'
        return parent != null ? parent.content() : null;
    }

    @Unique
    private void chatting$deleteForLine(ChatComponentAccessor acc, int lineIndex) {
        //~ if =1.8.9 'GuiMessage.Line' -> 'ChatMessage'
        List<GuiMessage.Line> trimmed = acc.chatting$getTrimmedMessages();
        //~ if =1.8.9 'GuiMessage' -> 'ChatMessage'
        List<GuiMessage> all = acc.chatting$getAllMessages();
        if (lineIndex < 0 || lineIndex >= trimmed.size()) return;
        //~ if =1.8.9 'GuiMessage' -> 'ChatMessage'
        GuiMessage parent = ((ChatLineHook) (Object) trimmed.get(lineIndex)).chatting$getParent();
        for (int i = 0; i < all.size(); i++) {
            if (all.get(i) != parent) continue;
            all.remove(i);
            chatting$removeLines(acc, parent);
            return;
        }
    }

    // a full refresh would re-wrap the whole history and reset the scroll position
    @Unique
    //~ if =1.8.9 'GuiMessage' -> 'ChatMessage'
    private void chatting$removeLines(ChatComponentAccessor acc, GuiMessage parent) {
        //~ if =1.8.9 'GuiMessage.Line' -> 'ChatMessage'
        List<GuiMessage.Line> lines = acc.chatting$getTrimmedMessages();
        int scrollPos = acc.chatting$getScrollbarPos();
        int first = 0;
        int removedBelowView = 0;
        for (int i = lines.size() - 1; i >= 0; i--) {
            if (((ChatLineHook) (Object) lines.get(i)).chatting$getParent() != parent) continue;
            lines.remove(i);
            first = i;
            if (i < scrollPos) removedBelowView++;
        }
        chatting$updateConsecutiveHead(acc, first);
        chatting$keepScroll(acc, removedBelowView);
    }

    // the message after a deleted one may have hidden its head because of it
    @Unique
    private void chatting$updateConsecutiveHead(ChatComponentAccessor acc, int olderLine) {
        //~ if =1.8.9 'GuiMessage.Line' -> 'ChatMessage'
        List<GuiMessage.Line> lines = acc.chatting$getTrimmedMessages();
        if (olderLine == 0) {
            // the next message to arrive compares its head against the newest one left
            PlayerInfo newest = null;
            if (!lines.isEmpty()) {
                int top = ChatHover.entryTop((ChatComponent) acc, 0);
                newest = ((ChatLineHook) (Object) lines.get(top)).chatting$getPlayerInfo();
            }
            ((ChatComponentHook) acc).chatting$setLastHeadOwner(newest);
            return;
        }
        //~ if =1.8.9 'GuiMessage.Line' -> 'ChatMessage'
        GuiMessage.Line newer = lines.get(olderLine - 1);
        ChatLineHook newerHook = (ChatLineHook) (Object) newer;
        PlayerInfo owner = newerHook.chatting$getPlayerInfo();
        if (owner == null) return;
        PlayerInfo previousOwner = null;
        if (olderLine < lines.size()) {
            int top = ChatHover.entryTop((ChatComponent) acc, olderLine);
            previousOwner = ((ChatLineHook) (Object) lines.get(top)).chatting$getPlayerInfo();
        }
        boolean hidden = ChattingConfig.INSTANCE.getHideChatHeadOnConsecutiveMessages()
                && ChatHeads.INSTANCE.sameOwner(owner, previousOwner);
        newerHook.chatting$setHeadHidden(hidden);
        //~ if =1.8.9 'newer.content()' -> 'newer'
        ChatHeads.INSTANCE.tag(newer.content(), owner, hidden);
    }

    @Unique
    private void chatting$keepScroll(ChatComponentAccessor acc, int removedBelowView) {
        int before = acc.chatting$getScrollbarPos();
        // also clamps to the shortened list
        ((ChatComponent) acc).scrollChat(-removedBelowView);
        ChatScrolling.INSTANCE.shift(acc.chatting$getScrollbarPos() - before);
    }

    @Unique
    private void chatting$globalButtons(Object graphics, int mouseX, int mouseY) {
        ChattingConfig cfg = ChattingConfig.INSTANCE;
        //? if >=26.2 {
        ChatComponent chat = minecraft.gui.hud.getChat();
        //?} else {
        /*ChatComponent chat = minecraft.gui.getChat();
        *///?}
        ChatComponentAccessor acc = (ChatComponentAccessor) chat;

        int x = width - 12;
        int y = height - CHATTING$SEARCH_BOX_BOTTOM_MARGIN + CHATTING$GLOBAL_BUTTON_Y_OFFSET;
        if (cfg.getChatScreenshot()) {
            chatting$globalButton(graphics, Textures.SCREENSHOT, x, y, mouseX, mouseY, CHATTING$SCREENSHOT_TOOLTIP,
                    () -> ChatScreenshot.copyImage(chatting$visibleLines(chat, acc)));
            x -= ChatButtons.BUTTON_WIDTH + 2;
        }
        if (cfg.getChatDeleteHistory()) {
            chatting$globalButton(graphics, Textures.DELETE, x, y, mouseX, mouseY, CHATTING$DELETE_HISTORY_TOOLTIP,
                    //? if > 1.8.9 {
                    () -> chat.clearMessages(false));
                    //?} else {
                    /*// 1.8.9's clear also drops sent history
                    () -> {
                        acc.chatting$getTrimmedMessages().clear();
                        acc.chatting$getAllMessages().clear();
                    });
                    *///?}
            x -= ChatButtons.BUTTON_WIDTH + 2;
        }
        if (cfg.getChatSearch()) {
            chatting$globalButton(graphics, Textures.SEARCH, x, y, mouseX, mouseY, CHATTING$SEARCH_TOOLTIP,
                    this::chatting$toggleSearch);
        }
    }

    @Unique
    private void chatting$globalButton(Object graphics, Object icon, int x, int y, int mouseX, int mouseY,
                                       List<String> tooltip, Runnable action) {
        if (chatting$button(graphics, icon, x, y, 1f, mouseX, mouseY, null, action)) {
            chatting$setFixedTooltip(tooltip, x, y);
        }
    }

    //? if > 1.8.9 {
    @Unique
    private void chatting$offsetNoChatReportsButtons() {
        if (!ChatButtons.hasGlobalButtons()) return;
        if (!FabricLoader.getInstance().isModLoaded(CHATTING$NO_CHAT_REPORTS_ID)) return;

        int ncrY = height - CHATTING$NO_CHAT_REPORTS_BUTTON_BOTTOM_MARGIN;
        int ncrRight = width - CHATTING$NO_CHAT_REPORTS_BUTTON_RIGHT_MARGIN + CHATTING$NO_CHAT_REPORTS_BUTTON_SIZE;
        int ncrLeft = ncrRight - CHATTING$NO_CHAT_REPORTS_BUTTON_ROW_WIDTH;
        for (GuiEventListener child : children()) {
            if (!(child instanceof AbstractWidget widget)) continue;
            if (!chatting$isNoChatReportsButton(widget, ncrY, ncrLeft, ncrRight)) continue;
            widget.setY(widget.getY() - CHATTING$NO_CHAT_REPORTS_BUTTON_Y_SHIFT);
        }
    }

    @Unique
    private boolean chatting$isNoChatReportsButton(AbstractWidget widget, int rowY, int rowLeft, int rowRight) {
        if (widget.getY() != rowY) return false;
        if (widget.getWidth() != CHATTING$NO_CHAT_REPORTS_BUTTON_SIZE
                || widget.getHeight() != CHATTING$NO_CHAT_REPORTS_BUTTON_SIZE) return false;
        if (widget.getX() < rowLeft || widget.getRight() > rowRight) return false;

        String className = widget.getClass().getName();
        if (className.startsWith(CHATTING$NO_CHAT_REPORTS_PACKAGE)) return true;

        // NCR 26.x uses a vanilla CycleButton for the rightmost safety state button
        return widget.getX() == width - CHATTING$NO_CHAT_REPORTS_BUTTON_RIGHT_MARGIN;
    }
    //?}

    @Unique
    //~ if =1.8.9 'GuiMessage.Line' -> 'ChatMessage'
    private List<GuiMessage.Line> chatting$visibleLines(ChatComponent chat, ChatComponentAccessor acc) {
        //~ if =1.8.9 'GuiMessage.Line' -> 'ChatMessage'
        List<GuiMessage.Line> visible = acc.chatting$getTrimmedMessages();
        int scrolled = acc.chatting$getScrollbarPos();
        //~ if =1.8.9 'GuiMessage.Line' -> 'ChatMessage'
        ArrayList<GuiMessage.Line> lines = new ArrayList<>();
        for (int i = scrolled; i < visible.size() && i < chat.getLinesPerPage() + scrolled; i++) {
            lines.add(visible.get(i));
        }
        Collections.reverse(lines);
        return lines;
    }

    @Unique
    private boolean chatting$button(Object g0, Object icon, int localX, int localY, float scale,
                                    int mouseX, int mouseY, List<String> tooltip, Runnable action) {
        //? if >=26 {
        GuiGraphicsExtractor graphics = (GuiGraphicsExtractor) g0;
        //?} else {
        /*GuiGraphics graphics = (GuiGraphics) g0;
        *///?}
        ChattingConfig cfg = ChattingConfig.INSTANCE;
        int screenX = (int) (localX * scale);
        int screenY = (int) (localY * scale);
        int screenSize = (int) (ChatButtons.BUTTON_WIDTH * scale);
        boolean hover = mouseX >= screenX && mouseX <= screenX + screenSize
                && mouseY >= screenY && mouseY <= screenY + screenSize;

        int bg = (hover ? cfg.getChatButtonHoveredBackgroundColor() : cfg.getChatButtonBackgroundColor()).getArgb();
        graphics.fill(localX, localY, localX + ChatButtons.BUTTON_WIDTH, localY + ChatButtons.BUTTON_WIDTH, bg);
        int color = (hover ? cfg.getChatButtonHoveredColor() : cfg.getChatButtonColor()).getArgb();
        chatting$blit(graphics, icon, localX, localY, color);

        if (hover) {
            if (tooltip != null) chatting$tooltip = tooltip;
            if (chatting$leftClicked) action.run();
        }
        return hover;
    }

    @Unique
    private void chatting$setFixedTooltip(List<String> tooltip, int buttonX, int buttonY) {
        if (tooltip == null || tooltip.isEmpty()) return;
        int textW = chatting$tooltipWidth(tooltip);
        int textH = chatting$tooltipHeight(tooltip);
        chatting$tooltip = tooltip;
        chatting$tooltipFixed = true;
        chatting$tooltipX = buttonX + (ChatButtons.BUTTON_WIDTH - textW) / 2;
        chatting$tooltipY = buttonY - textH - CHATTING$GLOBAL_TOOLTIP_GAP;
    }

    @Unique
    private int chatting$tooltipWidth(List<String> lines) {
        int textW = 0;
        for (String s : lines) textW = Math.max(textW, this.font.width(s));
        return textW;
    }

    @Unique
    private int chatting$tooltipHeight(List<String> lines) {
        return lines.size() == 1 ? 8 : lines.size() * 10 - 2;
    }

    @Unique
    private void chatting$drawTooltip(Object g0, int mouseX, int mouseY) {
        List<String> lines = chatting$tooltip;
        boolean fixed = chatting$tooltipFixed;
        int fixedX = chatting$tooltipX;
        int fixedY = chatting$tooltipY;
        chatting$tooltip = null;
        chatting$tooltipFixed = false;
        if (lines == null || lines.isEmpty()) return;
        int textW = chatting$tooltipWidth(lines);
        int lineH = 10;
        int textH = chatting$tooltipHeight(lines);
        // x/y is the top left of the text content and the vanilla background frame extends 3 to 4px around it
        int x = fixed ? fixedX : mouseX + 12;
        int y = fixed ? fixedY : mouseY - 12;
        if (x + textW + 4 > this.width) x = Math.max(4, this.width - textW - 4);
        if (x < 4) x = 4;
        if (y + textH + 6 > this.height) y = this.height - textH - 6;
        if (y < 4) y = 4;
        chatting$tooltipBackground(g0, x, y, textW, textH);
        int ty = y;
        for (String s : lines) {
            chatting$text(g0, s, x, ty);
            ty += lineH;
        }
    }

    @Unique
    private void chatting$tooltipBackground(Object g0, int x, int y, int w, int h) {
        //? if >=26 {
        GuiGraphicsExtractor graphics = (GuiGraphicsExtractor) g0;
        //?} else {
        /*GuiGraphics graphics = (GuiGraphics) g0;
        *///?}
        int bg = 0xF0100010;
        graphics.fill(x - 3, y - 4, x + w + 3, y - 3, bg);
        graphics.fill(x - 3, y + h + 3, x + w + 3, y + h + 4, bg);
        graphics.fill(x - 3, y - 3, x + w + 3, y + h + 3, bg);
        graphics.fill(x - 4, y - 3, x - 3, y + h + 3, bg);
        graphics.fill(x + w + 3, y - 3, x + w + 4, y + h + 3, bg);
        //? if <26 {
        /*int b1 = 0x505000FF;
        int b2 = 0x5028007F;
        graphics.fillGradient(x - 3, y - 2, x - 2, y + h + 2, b1, b2);
        graphics.fillGradient(x + w + 2, y - 2, x + w + 3, y + h + 2, b1, b2);
        graphics.fill(x - 3, y - 3, x + w + 3, y - 2, b1);
        graphics.fill(x - 3, y + h + 2, x + w + 3, y + h + 3, b2);
        *///?}
    }

    @Unique
    private void chatting$text(Object g0, String s, int x, int y) {
        //? if >=26 {
        ((GuiGraphicsExtractor) g0).text(this.font, s, x, y, 0xFFFFFFFF);
        //?} else {
        /*((GuiGraphics) g0).drawString(this.font, s, x, y, 0xFFFFFFFF);
        *///?}
    }

    @Unique
    private void chatting$blit(Object g0, Object icon, int x, int y, int color) {
        //? if >=26 {
        GuiGraphicsExtractor graphics = (GuiGraphicsExtractor) g0;
        //?} else {
        /*GuiGraphics graphics = (GuiGraphics) g0;
        *///?}
        int size = ChatButtons.BUTTON_WIDTH;
        //? if <1.21.4 {
        /*RenderSystem.enableBlend();
        graphics.setColor(((color >> 16) & 0xFF) / 255f, ((color >> 8) & 0xFF) / 255f, (color & 0xFF) / 255f, (color >>> 24) / 255f);
        //~ if =1.8.9 'ResourceLocation' -> 'Identifier'
        graphics.blit((ResourceLocation) icon, x, y, 0f, 0f, size, size, size, size);
        graphics.setColor(1f, 1f, 1f, 1f);
        RenderSystem.disableBlend();
        *///?} else {
        graphics.blit(GuiPipeline.TEXTURED, (Identifier) icon, x, y, 0, 0, size, size, size, size, color);
        //?}
    }

    @Unique
    private int chatting$chatBottomLocal(float chatScale) {
        return (int) ((height - 40) / chatScale);
    }

    //? if >=26 {
    @Inject(method = "mouseClicked", at = @At("HEAD"))
    private void chatting$captureClick(MouseButtonEvent event, boolean doubleClick, CallbackInfoReturnable<Boolean> cir) {
        int button = event.button();
        chatting$shiftHeld = event.hasShiftDown();
        chatting$altHeld = event.hasAltDown();
    //?} elif >=1.21.10 {
    /*@Inject(method = "mouseClicked", at = @At("HEAD"))
    private void chatting$captureClick(MouseButtonEvent event, boolean doubleClick, CallbackInfoReturnable<Boolean> cir) {
        int button = event.button();
        chatting$shiftHeld = event.hasShiftDown();
        chatting$altHeld = event.hasAltDown();
    *///?} elif > 1.8.9 {
    /*@Inject(method = "mouseClicked", at = @At("HEAD"))
    private void chatting$captureClick(double mouseX, double mouseY, int button, CallbackInfoReturnable<Boolean> cir) {
        chatting$shiftHeld = Screen.hasShiftDown();
        chatting$altHeld = Screen.hasAltDown();
    *///?} else {
    /*@Inject(method = "mouseClicked", at = @At("HEAD"))
    private void chatting$captureClick(int mouseX, int mouseY, int button, CallbackInfo ci) {
        chatting$shiftHeld = Screen.isShiftDown();
        chatting$altHeld = Screen.isAltDown();
        if (chatting$searchBox != null && chatting$searchBox.isVisible()) chatting$searchBox.mouseClicked(mouseX, mouseY, button);
        button = Platform.compatibility().keys().mouseFromNative(button);
    *///?}
        chatting$shortcutHeld = ChatHover.ctrlHeld();
        if (button == InputConstants.MOUSE_BUTTON_LEFT) chatting$leftClicked = true;
        else if (button == InputConstants.MOUSE_BUTTON_RIGHT) chatting$rightClicked = true;
    }

    // captureClickableText builds hit regions without the chat HUD pose so map the cursor back into vanilla space
    //? if >=1.21.11 {
    @ModifyExpressionValue(method = "mouseClicked", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/input/MouseButtonEvent;x()D"))
    private double chatting$clickComponentX(double x) {
        return ChatWindowHud.mapMouseX(x);
    }

    @ModifyExpressionValue(method = "mouseClicked", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/input/MouseButtonEvent;y()D"))
    private double chatting$clickComponentY(double y) {
        return ChatWindowHud.mapMouseY(y);
    }
    //?}

    //? if >=1.21.10 {
    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void chatting$clickTabs(MouseButtonEvent event, boolean doubleClick, CallbackInfoReturnable<Boolean> cir) {
        if (event.button() == InputConstants.MOUSE_BUTTON_LEFT && ChatTabsRenderer.INSTANCE.click(event.x(), event.y(), event.hasShiftDown())) {
            cir.setReturnValue(true);
        }
    }
    //?} elif > 1.8.9 {
    /*@Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void chatting$clickTabs(double mouseX, double mouseY, int button, CallbackInfoReturnable<Boolean> cir) {
        if (button == InputConstants.MOUSE_BUTTON_LEFT && ChatTabsRenderer.INSTANCE.click(mouseX, mouseY, Screen.hasShiftDown())) {
            cir.setReturnValue(true);
        }
    }
    *///?} else {
    /*@Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void chatting$clickTabs(int mouseX, int mouseY, int button, CallbackInfo ci) {
        if (Platform.compatibility().keys().mouseFromNative(button) == InputConstants.MOUSE_BUTTON_LEFT && ChatTabsRenderer.INSTANCE.click(mouseX, mouseY, Screen.isShiftDown())) {
            ci.cancel();
        }
    }
    *///?}

    // swallow enter and up down while the search box is focused so they do not act on the hidden vanilla input
    //? if >=1.21.10 {
    @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
    private void chatting$suppressSearchKeys(KeyEvent event, CallbackInfoReturnable<Boolean> cir) {
        if (chatting$searchBox == null || !chatting$searchBox.isFocused()) return;
        int key = event.key();
        if (event.isConfirmation() || key == InputConstants.KEY_DOWN || key == InputConstants.KEY_UP) cir.setReturnValue(true);
    }
    //?} elif > 1.8.9 {
    /*@Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
    private void chatting$suppressSearchKeys(int keyCode, int scanCode, int modifiers, CallbackInfoReturnable<Boolean> cir) {
        if (chatting$searchBox == null || !chatting$searchBox.isFocused()) return;
        if (keyCode == InputConstants.KEY_RETURN || keyCode == InputConstants.KEY_NUMPADENTER
                || keyCode == InputConstants.KEY_DOWN || keyCode == InputConstants.KEY_UP) cir.setReturnValue(true);
    }
    *///?} else {
    /*// the focused search box takes every key but escape
    @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
    private void chatting$suppressSearchKeys(char chr, int keyCode, CallbackInfo ci) {
        Keys keys = Platform.compatibility().keys();
        if (chatting$searchBox != null && chatting$searchBox.isFocused() && keys.keyFromNative(keyCode) != keys.getKeyEscape()) {
            chatting$searchBox.keyPressed(chr, keyCode);
            ChatSearch.INSTANCE.setQuery(chatting$searchBox.getValue());
            ci.cancel();
        }
    }
    *///?}
}
