package org.polyfrost.chatting.mixin;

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
import net.minecraft.network.chat.Component;
import org.polyfrost.chatting.chat.ChatButtons;
import org.polyfrost.chatting.chat.ChatHover;
import org.polyfrost.chatting.chat.ChatScreenshot;
import org.polyfrost.chatting.chat.ChatSearch;
import org.polyfrost.chatting.chat.ChatShortcuts;
import org.polyfrost.chatting.chat.ChatTabs;
import org.polyfrost.chatting.chat.ChatTabsRenderer;
import org.polyfrost.chatting.chat.Textures;
import org.polyfrost.chatting.config.ChattingConfig;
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
import org.polyfrost.chatting.translate.ChatTranslatorHooks;
import org.polyfrost.chatting.translate.TranslationLanguage;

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
/*import org.polyfrost.oneconfig.api.platform.v1.Keys;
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

    @Unique private static final List<String> CHATTING$TRANSLATE_TOOLTIP = List.of(
            "§e§lTranslate Message",
            "§7Translates this message into your language"
    );

    //? if = 1.8.9 {
    /*@Unique private static final List<String> CHATTING$SHOW_ORIGINAL_TOOLTIP = List.of(
            "§e§lShow Original",
            "§7Click to bring back the original message"
    );

    *///?}
    //? if = 1.8.9 {
    /*@Unique private static final int CHATTING$MAX_MESSAGE = 100;
    *///?} else {
    @Unique private static final int CHATTING$MAX_MESSAGE = 256;
    //?}

    @Unique private String chatting$typedText;
    @Unique private String chatting$translatedText;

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
        int boxX = chatting$leftRowWidth();
        EditBox box = new EditBox(this.font, boxX,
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
        int boxX = chatting$leftRowWidth();
        EditBox box = new EditBox(0, this.font, boxX,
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
        chatting$drawLanguagePopup(graphics, mouseX, mouseY);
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
        if (cfg.getChatTranslate()) {
            chatting$button(graphics, Textures.TRANSLATE, stripStart + slot * (ChatButtons.BUTTON_WIDTH + ChatButtons.BUTTON_GAP), top,
                    chatScale, mx, by,
                    //? if = 1.8.9 {
                    /*chatting$translateTooltip(acc, lineIndex),
                    *///?} else {
                    CHATTING$TRANSLATE_TOOLTIP,
                    //?}
                    () -> chatting$translateAction(acc, lineIndex));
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
    private void chatting$translateAction(ChatComponentAccessor acc, int lineIndex) {
        //? if = 1.8.9 {
        /*List<ChatMessage> trimmed = acc.chatting$getTrimmedMessages();
        if (lineIndex < 0 || lineIndex >= trimmed.size()) return;
        // swaps the message for its translation in the same line, and back on the next click
        ChatTranslatorHooks.toggleInPlace(((ChatLineHook) (Object) trimmed.get(lineIndex)).chatting$getParent(), acc);
        *///?} else {
        ChatTranslatorHooks.translateMessage(chatting$messageForLine(acc, lineIndex));
        //?}
    }

    //? if = 1.8.9 {
    /*@Unique
    private List<String> chatting$translateTooltip(ChatComponentAccessor acc, int lineIndex) {
        List<ChatMessage> trimmed = acc.chatting$getTrimmedMessages();
        if (lineIndex >= 0 && lineIndex < trimmed.size()
                && ChatTranslatorHooks.isTranslated(((ChatLineHook) (Object) trimmed.get(lineIndex)).chatting$getParent())) {
            return CHATTING$SHOW_ORIGINAL_TOOLTIP;
        }
        return CHATTING$TRANSLATE_TOOLTIP;
    }
    *///?}

    @Unique private boolean chatting$languageOpen;

    @Unique private static final int CHATTING$LANGUAGE_ROW_HEIGHT = 11;

    // x where the search box starts: right after the buttons on the left
    @Unique
    private int chatting$leftRowWidth() {
        return 2 + ChatButtons.globalButtonCount() * (ChatButtons.BUTTON_WIDTH + 2) + 2;
    }

    @Unique
    private int chatting$languageButtonX() {
        return width - 12;
    }

    @Unique
    private int chatting$languageButtonY() {
        return height - CHATTING$SEARCH_BOX_BOTTOM_MARGIN + CHATTING$GLOBAL_BUTTON_Y_OFFSET;
    }

    @Unique
    private TranslationLanguage chatting$outgoingLanguage() {
        TranslationLanguage[] all = TranslationLanguage.values();
        int i = ChattingConfig.INSTANCE.getOutgoingLanguage();
        return i >= 0 && i < all.length ? all[i] : all[0];
    }

    @Unique
    private List<String> chatting$translateInputTooltip() {
        return List.of(
                "§e§lTranslate My Message",
                "§7Translates what you typed into §f" + chatting$outgoingLanguage().label(),
                "§7Click again to get your original text back"
        );
    }

    @Unique
    private List<String> chatting$languageTooltip() {
        return List.of(
                "§e§lTranslate My Message To",
                "§f" + chatting$outgoingLanguage().label(),
                "§7Click to choose another language"
        );
    }

    @Unique
    private void chatting$toggleLanguagePopup() {
        chatting$languageOpen = !chatting$languageOpen;
    }

    // {x, y, width, height, column width, rows} of the language list, above the language button.
    // It uses as few columns as it needs to fit on the screen.
    @Unique
    private int[] chatting$languagePanel() {
        TranslationLanguage[] all = TranslationLanguage.values();
        int columnWidth = 0;
        for (TranslationLanguage language : all) {
            columnWidth = Math.max(columnWidth, this.font.width(language.label()));
        }
        columnWidth += 12;
        int availableHeight = chatting$languageButtonY() - 16;
        int columns = 2;
        while (columns < all.length) {
            int rows = (all.length + columns - 1) / columns;
            if (columns * columnWidth <= width - 12 && rows * CHATTING$LANGUAGE_ROW_HEIGHT <= availableHeight) break;
            columns++;
        }
        // on a tiny screen nothing fits, so keep it readable and let it run past the top
        if (columns >= all.length) columns = Math.max(1, Math.min(2, (width - 12) / columnWidth));
        int rows = (all.length + columns - 1) / columns;
        int panelWidth = columnWidth * columns;
        int panelHeight = rows * CHATTING$LANGUAGE_ROW_HEIGHT;
        int x = Math.max(6, width - 8 - panelWidth);
        int y = Math.max(6, chatting$languageButtonY() - 10 - panelHeight);
        return new int[]{x, y, panelWidth, panelHeight, columnWidth, rows};
    }

    @Unique
    private void chatting$drawLanguagePopup(Object g0, int mouseX, int mouseY) {
        if (!chatting$languageOpen) return;
        if (!ChattingConfig.INSTANCE.getChatLanguageSelect()) {
            chatting$languageOpen = false;
            return;
        }
        int[] p = chatting$languagePanel();
        chatting$tooltipBackground(g0, p[0], p[1], p[2], p[3]);
        TranslationLanguage[] all = TranslationLanguage.values();
        int selected = ChattingConfig.INSTANCE.getOutgoingLanguage();
        for (int i = 0; i < all.length; i++) {
            int cellX = p[0] + (i / p[5]) * p[4];
            int cellY = p[1] + (i % p[5]) * CHATTING$LANGUAGE_ROW_HEIGHT;
            boolean hover = mouseX >= cellX && mouseX < cellX + p[4]
                    && mouseY >= cellY && mouseY < cellY + CHATTING$LANGUAGE_ROW_HEIGHT;
            if (hover) chatting$fill(g0, cellX, cellY, cellX + p[4], cellY + CHATTING$LANGUAGE_ROW_HEIGHT, 0x60FFFFFF);
            chatting$text(g0, (i == selected ? "§a" : "§f") + all[i].label(), cellX + 4, cellY + 1);
        }
    }

    // A click while the language list is open: picks a language, or closes the list. Returns true when the click was used.
    @Unique
    private boolean chatting$languageClick(double mouseX, double mouseY) {
        if (!chatting$languageOpen) return false;
        int[] p = chatting$languagePanel();
        if (mouseX >= p[0] - 4 && mouseX <= p[0] + p[2] + 4 && mouseY >= p[1] - 4 && mouseY <= p[1] + p[3] + 4) {
            if (mouseX >= p[0] && mouseX < p[0] + p[2] && mouseY >= p[1] && mouseY < p[1] + p[3]) {
                int column = (int) ((mouseX - p[0]) / p[4]);
                int row = (int) ((mouseY - p[1]) / CHATTING$LANGUAGE_ROW_HEIGHT);
                int index = column * p[5] + row;
                if (row < p[5] && index >= 0 && index < TranslationLanguage.values().length) {
                    ChattingConfig.INSTANCE.setOutgoingLanguage(index);
                    ChattingConfig.INSTANCE.save();
                    chatting$languageOpen = false;
                }
            }
            // the click belongs to the list, so the buttons and messages below must not react to it
            chatting$leftClicked = false;
            chatting$rightClicked = false;
            return true;
        }
        int buttonX = chatting$languageButtonX();
        int buttonY = chatting$languageButtonY();
        boolean onButton = mouseX >= buttonX && mouseX <= buttonX + ChatButtons.BUTTON_WIDTH
                && mouseY >= buttonY && mouseY <= buttonY + ChatButtons.BUTTON_WIDTH;
        if (!onButton) chatting$languageOpen = false;
        return false;
    }

    @Unique
    private void chatting$fill(Object g0, int x1, int y1, int x2, int y2, int color) {
        //? if >=26 {
        ((GuiGraphicsExtractor) g0).fill(x1, y1, x2, y2, color);
        //?} else {
        /*((GuiGraphics) g0).fill(x1, y1, x2, y2, color);
        *///?}
    }

    // Translate Input button: puts the translation of the typed message into the chat box; a second click restores it
    @Unique
    private void chatting$translateInput() {
        String current = input.getValue() == null ? "" : input.getValue();
        if (chatting$translatedText != null && chatting$translatedText.equals(current)) {
            input.setValue(chatting$typedText);
            chatting$translatedText = null;
            return;
        }
        String text = current.trim();
        if (text.isEmpty()) {
            ChatTranslatorHooks.notice("Type a message first, then click translate.");
            return;
        }
        if (text.startsWith("/")) {
            ChatTranslatorHooks.notice("Commands are not translated.");
            return;
        }
        ChatTranslatorHooks.translateInput(text, CHATTING$MAX_MESSAGE, translated -> {
            String now = input.getValue() == null ? "" : input.getValue();
            if (!text.equals(now.trim())) return; // edited while translating
            chatting$typedText = now;
            chatting$translatedText = translated;
            input.setValue(translated);
        });
    }

    @Unique
    private void chatting$deleteAction(ChatComponentAccessor acc, int lineIndex) {
        if (chatting$shortcutHeld) {
            //~ if =1.8.9 'GuiMessage.Line' -> 'ChatMessage'
            List<GuiMessage.Line> visible = acc.chatting$getTrimmedMessages();
            if (lineIndex < visible.size()) visible.remove(lineIndex);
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
            acc.chatting$refreshTrimmedMessages();
            return;
        }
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

        // the buttons start at the bottom left, above the typing box
        int x = 2;
        int y = height - CHATTING$SEARCH_BOX_BOTTOM_MARGIN + CHATTING$GLOBAL_BUTTON_Y_OFFSET;
        if (cfg.getChatTranslateInput()) {
            chatting$globalButton(graphics, Textures.TRANSLATE, x, y, mouseX, mouseY, chatting$translateInputTooltip(),
                    this::chatting$translateInput);
            x += ChatButtons.BUTTON_WIDTH + 2;
        }
        if (cfg.getChatScreenshot()) {
            chatting$globalButton(graphics, Textures.SCREENSHOT, x, y, mouseX, mouseY, CHATTING$SCREENSHOT_TOOLTIP,
                    () -> ChatScreenshot.copyImage(chatting$visibleLines(chat, acc)));
            x += ChatButtons.BUTTON_WIDTH + 2;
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
            x += ChatButtons.BUTTON_WIDTH + 2;
        }
        if (cfg.getChatSearch()) {
            chatting$globalButton(graphics, Textures.SEARCH, x, y, mouseX, mouseY, CHATTING$SEARCH_TOOLTIP,
                    this::chatting$toggleSearch);
        }
        // the language selector is alone at the bottom right
        if (cfg.getChatLanguageSelect()) {
            chatting$globalButton(graphics, Textures.LANGUAGE, chatting$languageButtonX(), y, mouseX, mouseY,
                    chatting$languageTooltip(), this::chatting$toggleLanguagePopup);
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
        if (!ChatButtons.hasRightButton()) return;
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
        if (event.button() == InputConstants.MOUSE_BUTTON_LEFT && (chatting$languageClick(event.x(), event.y()) || ChatTabsRenderer.INSTANCE.click(event.x(), event.y(), event.hasShiftDown()))) {
            cir.setReturnValue(true);
        }
    }
    //?} elif > 1.8.9 {
    /*@Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void chatting$clickTabs(double mouseX, double mouseY, int button, CallbackInfoReturnable<Boolean> cir) {
        if (button == InputConstants.MOUSE_BUTTON_LEFT && (chatting$languageClick(mouseX, mouseY) || ChatTabsRenderer.INSTANCE.click(mouseX, mouseY, Screen.hasShiftDown()))) {
            cir.setReturnValue(true);
        }
    }
    *///?} else {
    /*@Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void chatting$clickTabs(int mouseX, int mouseY, int button, CallbackInfo ci) {
        if (Platform.compatibility().keys().mouseFromNative(button) == InputConstants.MOUSE_BUTTON_LEFT && (chatting$languageClick(mouseX, mouseY) || ChatTabsRenderer.INSTANCE.click(mouseX, mouseY, Screen.isShiftDown()))) {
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
