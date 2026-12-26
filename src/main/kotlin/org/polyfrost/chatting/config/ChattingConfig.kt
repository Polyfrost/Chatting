package org.polyfrost.chatting.config

import org.polyfrost.compose.render.PolyColor
import org.polyfrost.oneconfig.api.config.v1.Config
import org.polyfrost.oneconfig.api.config.v1.annotations.Button
import org.polyfrost.oneconfig.api.config.v1.annotations.Checkbox
import org.polyfrost.oneconfig.api.config.v1.annotations.Color
import org.polyfrost.oneconfig.api.config.v1.annotations.Dropdown
import org.polyfrost.oneconfig.api.config.v1.annotations.Include
import org.polyfrost.oneconfig.api.config.v1.annotations.Keybind
import org.polyfrost.oneconfig.api.config.v1.annotations.RadioButton
import org.polyfrost.oneconfig.api.config.v1.annotations.Slider
import org.polyfrost.oneconfig.api.config.v1.annotations.Switch
import net.minecraft.client.Minecraft
import org.polyfrost.oneconfig.api.ui.v1.keybind.KeybindHelper
import org.polyfrost.chatting.Chatting
import org.polyfrost.chatting.chat.ChatDimensions
import org.polyfrost.chatting.chat.ChatTabs
import org.polyfrost.chatting.compat.ChatHeadsCompat
import org.polyfrost.chatting.compat.ChatImpressiveAnimationCompat
import org.polyfrost.chatting.compat.TextTunnelsCompat
import org.polyfrost.chatting.config.shortcut.ChatShortcutManagerScreen
import org.polyfrost.oneconfig.api.platform.v1.Platform

object ChattingConfig : Config(
    "chatting.json",
    "/assets/chatting/chatting_dark.svg",
    "Chatting",
    Category.VISUALS,
) {

    @Switch(
        title = "chatting.config.mod-enabled", category = "chatting.config.category.general",
        description = "chatting.config.mod-enabled.description"
    )
    var modEnabled = true

    @Dropdown(
        title = "chatting.config.text-render-type", category = "chatting.config.category.general", options = ["chatting.config.text-render-type.option.off", "chatting.config.text-render-type.option.on"],
        description = "chatting.config.text-render-type.description"
    )
    var textRenderType = 1
        get() = if (modEnabled) field else 1

    @Color(
        title = "chatting.config.chat-background-color", category = "chatting.config.category.general",
        description = "chatting.config.chat-background-color.description"
    )
    var chatBackgroundColor = PolyColor.rgba(0, 0, 0, 255)

    @Switch(
        title = "chatting.config.separate-unfocused-background", category = "chatting.config.category.general",
        description = "chatting.config.separate-unfocused-background.description"
    )
    var separateUnfocusedBackground = false

    @Color(
        title = "chatting.config.unfocused-chat-background-color", category = "chatting.config.category.general",
        description = "chatting.config.unfocused-chat-background-color.description"
    )
    var unfocusedChatBackgroundColor = PolyColor.rgba(0, 0, 0, 255)

    @Switch(
        title = "chatting.config.hover-highlight", category = "chatting.config.category.general",
        description = "chatting.config.hover-highlight.description"
    )
    var hoverHighlight = true
        get() = modEnabled && field

    @Color(
        title = "chatting.config.hovered-chat-background-color", category = "chatting.config.category.general",
        description = "chatting.config.hovered-chat-background-color.description"
    )
    var hoveredChatBackgroundColor = PolyColor.rgba(80, 80, 80, 128)

    @Switch(
        title = "chatting.config.rounded-chat-corners", category = "chatting.config.category.general",
        description = "chatting.config.rounded-chat-corners.description"
    )
    var roundedChatCorners = false
        get() = modEnabled && field

    @Slider(
        title = "chatting.config.chat-corner-radius", category = "chatting.config.category.general",
        description = "chatting.config.chat-corner-radius.description",
        min = 1f, max = 16f, step = 1f
    )
    var chatCornerRadius = 6f

    @Switch(
        title = "chatting.config.fade", category = "chatting.config.category.general",
        description = "chatting.config.fade.description"
    )
    var fade = true
        get() = !modEnabled || field

    @Slider(
        title = "chatting.config.fade-time", category = "chatting.config.category.general",
        description = "chatting.config.fade-time.description",
        min = 0f, max = 20f
    )
    var fadeTime = 10f

    @Switch(
        title = "chatting.config.underlined-links", category = "chatting.config.category.general",
        description = "chatting.config.underlined-links.description",
    )
    var underlinedLinks = false

    @Switch(
        title = "chatting.config.highlight-own-messages", category = "chatting.config.category.own-messages",
        description = "chatting.config.highlight-own-messages.description"
    )
    var highlightOwnMessages = false
        get() = modEnabled && field

    @Switch(
        title = "chatting.config.own-message-background", category = "chatting.config.category.own-messages",
        description = "chatting.config.own-message-background.description"
    )
    var ownMessageBackground = true

    @Color(
        title = "chatting.config.own-message-color", category = "chatting.config.category.own-messages",
        description = "chatting.config.own-message-color.description"
    )
    var ownMessageColor = PolyColor.rgba(40, 90, 140, 255)

    @Switch(
        title = "chatting.config.color-own-message-text", category = "chatting.config.category.own-messages",
        description = "chatting.config.color-own-message-text.description"
    )
    var colorOwnMessageText = false

    @Color(
        title = "chatting.config.own-message-text-color", category = "chatting.config.category.own-messages",
        description = "chatting.config.own-message-text-color.description",
        alpha = false
    )
    var ownMessageTextColor = PolyColor.rgba(255, 170, 0, 255)

    @Switch(
        title = "chatting.config.bold-own-messages", category = "chatting.config.category.own-messages",
        description = "chatting.config.bold-own-messages.description"
    )
    var boldOwnMessages = false

    @Include
    var chatWindowMoved = false

    @Include
    var chatWindowLockMigrated = false

    @Switch(
        title = "chatting.config.custom-chat-width", category = "chatting.config.category.chat-window",
        description = "chatting.config.custom-chat-width.description"
    )
    var customChatWidth = false
        get() = modEnabled && field

    @Slider(
        title = "chatting.config.chat-width", category = "chatting.config.category.chat-window",
        description = "chatting.config.chat-width.description",
        min = 40f, max = 2160f, step = 1f
    )
    var chatWidth = 320
        get() = field.coerceIn(40, 2160)

    @Switch(
        title = "chatting.config.custom-chat-height", category = "chatting.config.category.chat-window",
        description = "chatting.config.custom-chat-height.description"
    )
    var customChatHeight = false
        get() = modEnabled && field

    @Slider(
        title = "chatting.config.focused-chat-height", category = "chatting.config.category.chat-window",
        description = "chatting.config.focused-chat-height.description",
        min = 20f, max = 2160f, step = 1f
    )
    var focusedChatHeight = 180
        get() = field.coerceIn(20, 2160)

    @Slider(
        title = "chatting.config.unfocused-chat-height", category = "chatting.config.category.chat-window",
        description = "chatting.config.unfocused-chat-height.description",
        min = 20f, max = 2160f, step = 1f
    )
    var unfocusedChatHeight = 90
        get() = field.coerceIn(20, 2160)

    @Color(
        title = "chatting.config.input-background-color", category = "chatting.config.category.input-box",
        description = "chatting.config.input-background-color.description"
    )
    var inputBackgroundColor = PolyColor.rgba(0, 0, 0, 255)

    @Switch(
        title = "chatting.config.rounded-input-corners", category = "chatting.config.category.input-box",
        description = "chatting.config.rounded-input-corners.description"
    )
    var roundedInputCorners = false
        get() = modEnabled && field

    @Slider(
        title = "chatting.config.input-corner-radius", category = "chatting.config.category.input-box",
        description = "chatting.config.input-corner-radius.description",
        min = 1f, max = 6f, step = 1f
    )
    var inputCornerRadius = 4f

    @Switch(
        title = "chatting.config.chat-peek", category = "chatting.config.category.chat-peek",
        description = "chatting.config.chat-peek.description"
    )
    var chatPeek = true
        get() = modEnabled && field

    @Switch(
        title = "chatting.config.peek-scrolling", category = "chatting.config.category.chat-peek",
    )
    var peekScrolling = true

    @Keybind(
        title = "chatting.config.chat-peek-bind", category = "chatting.config.category.chat-peek"
    )
    var chatPeekBind = KeybindHelper.builder().action(this::runPeek).register()

    @RadioButton(
        title = "chatting.config.peek-mode", category = "chatting.config.category.chat-peek",
        options = ["chatting.config.peek-mode.option.held", "chatting.config.peek-mode.option.toggle"],
    )
    var peekMode = 0

    @Switch(
        title = "chatting.config.smooth-chat",
        category = "chatting.config.category.animations", subcategory = "chatting.config.subcategory.messages",
        description = "chatting.config.smooth-chat.description"
    )
    var smoothChat = true
        get() = modEnabled && field

    @Slider(
        title = "chatting.config.smooth-chat-ms",
        category = "chatting.config.category.animations", subcategory = "chatting.config.subcategory.messages",
        min = 0f, max = 1000f, step = 50f,
        description = "chatting.config.smooth-chat-ms.description"
    )
    var smoothChatMs = 500f

    @Switch(
        title = "chatting.config.smooth-scrolling",
        category = "chatting.config.category.animations", subcategory = "chatting.config.subcategory.scrolling",
        description = "chatting.config.smooth-scrolling.description"
    )
    var smoothScrolling = true
        get() = modEnabled && field

    @Slider(
        title = "chatting.config.smooth-scrolling-ms",
        category = "chatting.config.category.animations", subcategory = "chatting.config.subcategory.scrolling",
        min = 0f, max = 1000f, step = 50f,
        description = "chatting.config.smooth-scrolling-ms.description"
    )
    var smoothScrollingMs = 150f

    @Switch(
        title = "chatting.config.remove-scroll-bar",
        category = "chatting.config.category.animations", subcategory = "chatting.config.subcategory.scrolling",
        description = "chatting.config.remove-scroll-bar.description"
    )
    var removeScrollBar = true
        get() = modEnabled && field

    @Color(
        title = "chatting.config.chat-button-color", category = "chatting.config.category.buttons",
        description = "chatting.config.chat-button-color.description"
    )
    var chatButtonColor = PolyColor.rgba(255, 255, 255, 255)

    @Color(
        title = "chatting.config.chat-button-hovered-color", category = "chatting.config.category.buttons",
        description = "chatting.config.chat-button-hovered-color.description"
    )
    var chatButtonHoveredColor = PolyColor.rgba(255, 255, 160, 255)

    @Color(
        title = "chatting.config.chat-button-background-color", category = "chatting.config.category.buttons",
        description = "chatting.config.chat-button-background-color.description"
    )
    var chatButtonBackgroundColor = PolyColor.rgba(0, 0, 0, 128)

    @Color(
        title = "chatting.config.chat-button-hovered-background-color", category = "chatting.config.category.buttons",
        description = "chatting.config.chat-button-hovered-background-color.description"
    )
    var chatButtonHoveredBackgroundColor = PolyColor.rgba(255, 255, 255, 128)

    @Switch(
        title = "chatting.config.button-shadow", category = "chatting.config.category.buttons",
        description = "chatting.config.button-shadow.description"
    )
    var buttonShadow = true

    @Switch(
        title = "chatting.config.extend-bg", category = "chatting.config.category.buttons",
        description = "chatting.config.extend-bg.description"
    )
    var extendBG = true

    @Switch(
        title = "chatting.config.chat-copy", category = "chatting.config.category.buttons",
        description = "chatting.config.chat-copy.description"
    )
    var chatCopy = true
        get() = modEnabled && field

    @Switch(
        title = "chatting.config.right-click-copy", category = "chatting.config.category.buttons",
        description = "chatting.config.right-click-copy.description"
    )
    var rightClickCopy = false
        get() = modEnabled && field

    @Switch(
        title = "chatting.config.right-click-copy-ctrl", category = "chatting.config.category.buttons",
        description = "chatting.config.right-click-copy-ctrl.description"
    )
    var rightClickCopyCtrl = true

    @Switch(
        title = "chatting.config.chat-delete", category = "chatting.config.category.buttons",
        description = "chatting.config.chat-delete.description"
    )
    var chatDelete = true
        get() = modEnabled && field

    @Switch(
        title = "chatting.config.chat-delete-history", category = "chatting.config.category.buttons",
        description = "chatting.config.chat-delete-history.description"
    )
    var chatDeleteHistory = true
        get() = modEnabled && field

    @Switch(
        title = "chatting.config.chat-screenshot", category = "chatting.config.category.buttons",
        description = "chatting.config.chat-screenshot.description"
    )
    var chatScreenshot = true
        get() = modEnabled && field

    @Switch(
        title = "chatting.config.chat-search", category = "chatting.config.category.buttons",
        description = "chatting.config.chat-search.description"
    )
    var chatSearch = true
        get() = modEnabled && field

    @Switch(
        title = "chatting.config.show-chat-heads", category = "chatting.config.category.chat-heads",
        description = "chatting.config.show-chat-heads.description",
    )
    var showChatHeads = true
        get() = modEnabled && field

    @Switch(
        title = "chatting.config.improved-heads", category = "chatting.config.category.chat-heads",
        description = "chatting.config.improved-heads.description",
    )
    var improvedHeads = true

    @Dropdown(
        title = "chatting.config.chat-head-shadow", category = "chatting.config.category.chat-heads", options = ["chatting.config.chat-head-shadow.option.off", "chatting.config.chat-head-shadow.option.detailed", "chatting.config.chat-head-shadow.option.simple"],
        description = "chatting.config.chat-head-shadow.description",
    )
    var chatHeadShadow = 0

    @Switch(
        title = "chatting.config.center-chat-heads", category = "chatting.config.category.chat-heads",
        description = "chatting.config.center-chat-heads.description",
    )
    var centerChatHeads = false

    @Switch(
        title = "chatting.config.offset-non-player-messages", category = "chatting.config.category.chat-heads",
        description = "chatting.config.offset-non-player-messages.description",
    )
    var offsetNonPlayerMessages = false

    @Switch(
        title = "chatting.config.hide-chat-head-on-consecutive-messages", category = "chatting.config.category.chat-heads",
        description = "chatting.config.hide-chat-head-on-consecutive-messages.description",
    )
    var hideChatHeadOnConsecutiveMessages = true

    @Dropdown(
        title = "chatting.config.copy-mode", category = "chatting.config.category.screenshotting", options = ["chatting.config.copy-mode.option.save-to-system", "chatting.config.copy-mode.option.add-to-clipboard", "chatting.config.copy-mode.option.both"],
        description = "chatting.config.copy-mode.description"
    )
    var copyMode = 2

    @Switch(
        title = "chatting.config.screenshot-border", category = "chatting.config.category.screenshotting",
        description = "chatting.config.screenshot-border.description"
    )
    var screenshotBorder = true

    @Switch(
        title = "chatting.config.screenshot-force-shadow", category = "chatting.config.category.screenshotting",
        description = "chatting.config.screenshot-force-shadow.description"
    )
    var screenshotForceShadow = false

    @Switch(
        title = "chatting.config.screenshot-background", category = "chatting.config.category.screenshotting",
        description = "chatting.config.screenshot-background.description"
    )
    var screenshotBackground = false

    @Switch(
        title = "chatting.config.chat-tabs", category = "chatting.config.category.tabs",
        description = "chatting.config.chat-tabs.description"
    )
    var chatTabs = true
        get() {
            if (!modEnabled || !field) return false
            return if (hypixelOnlyChatTabs) isHypixel() else true
        }

    @Checkbox(
        title = "chatting.config.hypixel-only-chat-tabs", category = "chatting.config.category.tabs",
        description = "chatting.config.hypixel-only-chat-tabs.description"
    )
    var hypixelOnlyChatTabs = true

    @Switch(
        title = "chatting.config.chat-shortcuts", category = "chatting.config.category.shortcuts"
    )
    var chatShortcuts = false
        get() {
            if (!modEnabled || !field) return false
            return if (hypixelOnlyChatShortcuts) isHypixel() else true
        }

    @Checkbox(
        title = "chatting.config.hypixel-only-chat-shortcuts", category = "chatting.config.category.shortcuts"
    )
    var hypixelOnlyChatShortcuts = true

    @Button(
        title = "chatting.config.open-chat-shortcuts-screen", category = "chatting.config.category.shortcuts",
        description = "chatting.config.open-chat-shortcuts-screen.description",
        text = "chatting.config.open-chat-shortcuts-screen.text"
    )
    fun openChatShortcutsScreen() {
        Platform.screen().display(ChatShortcutManagerScreen())
    }

    private fun isHypixel(): Boolean {
        val server = Minecraft.getInstance().currentServer ?: return false
        return server.ip.contains("hypixel", ignoreCase = true)
    }

    private fun runPeek(pressed: Boolean): Boolean {
        if (!chatPeek) return false
        if (peekMode == 0 /* HOLD */) {
            Chatting.peeking = pressed
            if (!pressed) resetChatScroll()
        } else if (pressed) {
            Chatting.peeking = !Chatting.peeking
            if (!Chatting.peeking) resetChatScroll()
        }
        return false
    }

    private fun resetChatScroll() {
        //? if >=26.2 {
        Minecraft.getInstance().gui?.hud?.chat?.resetChatScroll()
        //?} else {
        /*Minecraft.getInstance().gui?.chat?.resetChatScroll()
        *///?}
    }

    init {
        addDependency("hoveredChatBackgroundColor", "hoverHighlight")
        addDependency("chatCopy", "hoverHighlight")
        addDependency("chatDelete", "hoverHighlight")
        addDependency("extendBG", "hoverHighlight")
        addDependency("rightClickCopyCtrl", "rightClickCopy")
        addDependency("ownMessageBackground", "highlightOwnMessages")
        addDependency("ownMessageColor", "highlightOwnMessages")
        addDependency("ownMessageColor", "ownMessageBackground")
        addDependency("colorOwnMessageText", "highlightOwnMessages")
        addDependency("ownMessageTextColor", "highlightOwnMessages")
        addDependency("ownMessageTextColor", "colorOwnMessageText")
        addDependency("boldOwnMessages", "highlightOwnMessages")
        addDependency("chatCornerRadius", "roundedChatCorners")
        addDependency("unfocusedChatBackgroundColor", "separateUnfocusedBackground")
        addDependency("inputCornerRadius", "roundedInputCorners")
        addDependency("fadeTime", "fade")
        addDependency("offsetNonPlayerMessages", "showChatHeads")
        addDependency("hideChatHeadOnConsecutiveMessages", "showChatHeads")
        addDependency("hypixelOnlyChatTabs", "chatTabs")
        addDependency("hypixelOnlyChatShortcuts", "chatShortcuts")
        hideIf("openChatShortcutsScreen", "chatShortcuts")
        addDependency("smoothScrollingMs", "smoothScrolling")
        addDependency("smoothChatMs", "smoothChat")
        addDependency("peekScrolling", "chatPeek")
        addDependency("chatPeekBind", "chatPeek")
        addDependency("peekMode", "chatPeek")
        addDependency("improvedHeads", "showChatHeads")
        addDependency("chatHeadShadow", "showChatHeads")
        addDependency("centerChatHeads", "showChatHeads")
        addDependency("chatWidth", "customChatWidth")
        addDependency("focusedChatHeight", "customChatHeight")
        addDependency("unfocusedChatHeight", "customChatHeight")

        for (option in listOf("customChatWidth", "chatWidth")) {
            addCallback(option) { ChatDimensions.refresh() }
        }
        for (option in listOf("customChatHeight", "focusedChatHeight", "unfocusedChatHeight")) {
            addCallback(option) { resetChatScroll() }
        }
        addCallback("modEnabled") {
            Chatting.peeking = false
            ChatHeadsCompat.reevaluate()
            ChatImpressiveAnimationCompat.reevaluate()
            TextTunnelsCompat.reevaluate()
            ChatDimensions.refresh()
        }
        addCallback("peekMode") { Chatting.peeking = false }
        addCallback("chatPeek") { Chatting.peeking = false }
        addCallback("highlightOwnMessages") { ChatDimensions.refresh() }
        addCallback("colorOwnMessageText") { ChatDimensions.refresh() }
        addCallback("ownMessageTextColor") { ChatDimensions.refresh() }
        addCallback("boldOwnMessages") { ChatDimensions.refresh() }
        addCallback("showChatHeads") { ChatHeadsCompat.reevaluate(); ChatDimensions.refresh() }
        addCallback("offsetNonPlayerMessages") { ChatDimensions.refresh() }
        addCallback("smoothChat") { ChatImpressiveAnimationCompat.reevaluate() }
        addCallback("chatTabs") { ChatTabs.refresh(); TextTunnelsCompat.reevaluate() }
        addCallback("hypixelOnlyChatTabs") { ChatTabs.refresh(); TextTunnelsCompat.reevaluate() }

        disableAllUnless("modEnabled")
    }
}
