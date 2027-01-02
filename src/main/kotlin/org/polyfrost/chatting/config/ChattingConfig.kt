package org.polyfrost.chatting.config

import org.polyfrost.compose.render.PolyColor
import org.polyfrost.oneconfig.api.config.v1.Config
import org.polyfrost.oneconfig.api.config.v1.Property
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
import org.polyfrost.chatting.chat.ChatButtons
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
        title = "Enabled", category = "General",
        description = "Turn all Chatting features on or off."
    )
    var modEnabled = true

    @Dropdown(
        title = "Text Shadow", category = "General", options = ["Off", "On"],
        description = "Draw a shadow behind chat text, like vanilla."
    )
    var textRenderType = 1
        get() = if (modEnabled) field else 1

    @Color(
        title = "Chat Background Color & Opacity", category = "General",
        description = "Set the opacity with the color picker's alpha slider. Minecraft's Chat Settings > Text Background Opacity also applies on top."
    )
    var chatBackgroundColor = PolyColor.rgba(0, 0, 0, 255)

    @Switch(
        title = "Separate Unfocused Background", category = "General",
        description = "Use a different background color while chat is closed."
    )
    var separateUnfocusedBackground = false

    @Color(
        title = "Closed Chat Background Color & Opacity", category = "General",
        description = "Background while chat is closed. Set the opacity with the color picker's alpha slider."
    )
    var unfocusedChatBackgroundColor = PolyColor.rgba(0, 0, 0, 255)

    @Switch(
        title = "Hover Highlight", category = "General",
        description = "Show the hover background and per-message buttons when pointing at a chat message."
    )
    var hoverHighlight = true
        get() = modEnabled && field

    @Color(
        title = "Hover Message Background Color", category = "General",
        description = "The color of the chat background when hovering over a message."
    )
    var hoveredChatBackgroundColor = PolyColor.rgba(80, 80, 80, 128)

    @Switch(
        title = "Rounded Chat Corners", category = "General",
        description = "Round the outer corners of the chat message block."
    )
    var roundedChatCorners = false
        get() = modEnabled && field

    @Slider(
        title = "Corner Radius", category = "General",
        description = "Radius of the rounded chat corners, in chat pixels.",
        min = 1f, max = 16f, step = 1f
    )
    var chatCornerRadius = 6f

    @Switch(
        title = "Message Fade", category = "General",
        description = "Fade out chat messages after a period of time."
    )
    var fade = true
        get() = !modEnabled || field

    @Slider(
        title = "Time Before Fade", category = "General",
        description = "If set to 0, you can only see messages by opening chat.",
        min = 0f, max = 20f
    )
    var fadeTime = 10f

    @Switch(
        title = "Underlined Links", category = "General",
        description = "Makes clickable links in chat blue and underlined.",
    )
    var underlinedLinks = false

    @Switch(
        title = "Highlight Own Messages", category = "Own Messages",
        description = "Highlight messages you send."
    )
    var highlightOwnMessages = false
        get() = modEnabled && field

    @Switch(
        title = "Own Message Background", category = "Own Messages",
        description = "Fill the background of your own messages with the color below."
    )
    var ownMessageBackground = true

    @Color(
        title = "Own Message Color", category = "Own Messages",
        description = "The background color of your own messages. Opacity stacks with Minecraft's own chat background opacity."
    )
    var ownMessageColor = PolyColor.rgba(40, 90, 140, 255)

    @Switch(
        title = "Color Own Message Text", category = "Own Messages",
        description = "Draw the text of your own messages in the color below, replacing their formatting colors."
    )
    var colorOwnMessageText = false

    @Color(
        title = "Own Message Text Color", category = "Own Messages",
        description = "The text color of your own messages.",
        alpha = false
    )
    var ownMessageTextColor = PolyColor.rgba(255, 170, 0, 255)

    @Switch(
        title = "Bold Own Messages", category = "Own Messages",
        description = "Make the text of your own messages bold."
    )
    var boldOwnMessages = false

    @Include
    var chatWindowMoved = false

    @Include
    var chatWindowLockMigrated = false

    @Switch(
        title = "Custom Chat Width", category = "Chat Window",
        description = "Set an exact width for the chat window instead of using the vanilla chat width option."
    )
    var customChatWidth = false
        get() = modEnabled && field

    @Slider(
        title = "Chat Width (px)", category = "Chat Window",
        description = "The width of the chat window, in GUI pixels.",
        min = 40f, max = 2160f, step = 1f
    )
    var chatWidth = 320
        get() = field.coerceIn(40, 2160)

    @Switch(
        title = "Custom Chat Height", category = "Chat Window",
        description = "Set exact heights for the chat window instead of using the vanilla chat height options."
    )
    var customChatHeight = false
        get() = modEnabled && field

    @Slider(
        title = "Focused Height (px)", category = "Chat Window",
        description = "The height of the chat window while chat is open, before the chat scale option is applied.",
        min = 20f, max = 2160f, step = 1f
    )
    var focusedChatHeight = 180
        get() = field.coerceIn(20, 2160)

    @Slider(
        title = "Unfocused Height (px)", category = "Chat Window",
        description = "The height of the chat window while chat is closed, before the chat scale option is applied.",
        min = 20f, max = 2160f, step = 1f
    )
    var unfocusedChatHeight = 90
        get() = field.coerceIn(20, 2160)

    @Color(
        title = "Input Box Background Color & Opacity", category = "Input Box",
        description = "Set the opacity with the color picker's alpha slider. The highest opacity is the same as vanilla's input box."
    )
    var inputBackgroundColor = PolyColor.rgba(0, 0, 0, 255)

    @Switch(
        title = "Rounded Input Box Corners", category = "Input Box",
        description = "Round the corners of the chat input box."
    )
    var roundedInputCorners = false
        get() = modEnabled && field

    @Slider(
        title = "Corner Radius", category = "Input Box",
        description = "Radius of the rounded input box corners, in GUI pixels.",
        min = 1f, max = 6f, step = 1f
    )
    var inputCornerRadius = 4f

    @Switch(
        title = "Chat Peek", category = "Chat Peek",
        description = "Allows you to view / scroll chat while moving around."
    )
    var chatPeek = true
        get() = modEnabled && field

    @Switch(
        title = "Chat Peek Scrolling", category = "Chat Peek",
    )
    var peekScrolling = true

    @Keybind(
        title = "Peek KeyBind", category = "Chat Peek"
    )
    var chatPeekBind = KeybindHelper.builder().action(this::runPeek).register()

    @RadioButton(
        title = "Peek Mode", category = "Chat Peek",
        options = ["Held", "Toggle"],
    )
    var peekMode = 0

    @Switch(
        title = "Smooth Chat Messages",
        category = "Animations", subcategory = "Messages",
        description = "Smoothly animate chat messages when they appear."
    )
    var smoothChat = true
        get() = modEnabled && field

    @Slider(
        title = "Message Animation Duration (ms)",
        category = "Animations", subcategory = "Messages",
        min = 0f, max = 1000f, step = 50f,
        description = "How long the chat message animation lasts, in milliseconds (0 = instant, 1000 = slowest)."
    )
    var smoothChatMs = 500f

    @Switch(
        title = "Smooth Chat Scrolling",
        category = "Animations", subcategory = "Scrolling",
        description = "Smoothly animate scrolling when scrolling through the chat."
    )
    var smoothScrolling = true
        get() = modEnabled && field

    @Slider(
        title = "Scrolling Animation Duration (ms)",
        category = "Animations", subcategory = "Scrolling",
        min = 0f, max = 1000f, step = 50f,
        description = "How long the scrolling animation lasts, in milliseconds (0 = instant, 1000 = slowest)."
    )
    var smoothScrollingMs = 150f

    @Switch(
        title = "Remove Scroll Bar",
        category = "Animations", subcategory = "Scrolling",
        description = "Removes the vanilla scroll bar from the chat."
    )
    var removeScrollBar = true
        get() = modEnabled && field

    @Color(
        title = "Button Icon Color", category = "Buttons",
        description = "The color of the chat button icons."
    )
    var chatButtonColor = PolyColor.rgba(255, 255, 255, 255)

    @Color(
        title = "Button Icon Hovered Color", category = "Buttons",
        description = "The color of the chat button icons when hovered."
    )
    var chatButtonHoveredColor = PolyColor.rgba(255, 255, 160, 255)

    @Color(
        title = "Button Background Color", category = "Buttons",
        description = "The color of the chat button background."
    )
    var chatButtonBackgroundColor = PolyColor.rgba(0, 0, 0, 128)

    @Color(
        title = "Button Hovered Background Color", category = "Buttons",
        description = "The color of the chat button background when hovered."
    )
    var chatButtonHoveredBackgroundColor = PolyColor.rgba(255, 255, 255, 128)

    @Switch(
        title = "Button Shadow", category = "Buttons",
        description = "Enable shadow for message buttons."
    )
    var buttonShadow = true

    @Switch(
        title = "Extend Chat Background", category = "Buttons",
        description = "Extends the chat background if buttons are enabled."
    )
    var extendBG = true

    @Switch(
        title = "Chat Copying Button", category = "Buttons",
        description = "Enable copying chat messages via a button."
    )
    var chatCopy = true
        get() = modEnabled && field

    @Switch(
        title = "Right Click to Copy Chat Message", category = "Buttons",
        description = "Enable right clicking on a chat message to copy it."
    )
    var rightClickCopy = false
        get() = modEnabled && field

    @Switch(
        title = "Copy Only While Holding Ctrl", category = "Buttons",
        description = "Only allow right clicking on a chat message to copy it when holding Ctrl (Cmd on macOS)."
    )
    var rightClickCopyCtrl = true

    @Switch(
        title = "Delete Chat Message Button", category = "Buttons",
        description = "Enable deleting individual chat messages via a button."
    )
    var chatDelete = true
        get() = modEnabled && field

    @Switch(
        title = "Delete Chat History Button", category = "Buttons",
        description = "Enable deleting chat history via a button."
    )
    var chatDeleteHistory = true
        get() = modEnabled && field

    @Switch(
        title = "Chat Screenshot Button", category = "Buttons",
        description = "Enable taking a screenshot of the chat via a button."
    )
    var chatScreenshot = true
        get() = modEnabled && field

    @Switch(
        title = "Chat Searching", category = "Buttons",
        description = "Enable searching through chat messages."
    )
    var chatSearch = true
        get() = modEnabled && field

    @Switch(
        title = "Show Chat Heads", category = "Chat Heads",
        description = "Show the chat heads of players in chat.",
    )
    var showChatHeads = true
        get() = modEnabled && field

    @Switch(
        title = "Show 3D Heads", category = "Chat Heads",
        description = "Show the hat layer in 3D.",
    )
    var improvedHeads = true

    @Dropdown(
        title = "Chat Head Shadow", category = "Chat Heads", options = ["Off", "Detailed", "Simple"],
        description = "Draw a shadow behind the chat head. Detailed is a darker copy of the head, Simple is one solid color.",
    )
    var chatHeadShadow = 0

    @Switch(
        title = "Center Chat Heads", category = "Chat Heads",
        description = "Vertically center the chat head with the message instead of offsetting it upwards.",
    )
    var centerChatHeads = false

    @Switch(
        title = "Line Up All Messages", category = "Chat Heads",
        description = "Leave room for a chat head on every message, even ones not sent by a player.",
    )
    var offsetNonPlayerMessages = false

    @Switch(
        title = "Hide Chat Head on Consecutive Messages", category = "Chat Heads",
        description = "Hide the chat head if the previous message was from the same player.",
    )
    var hideChatHeadOnConsecutiveMessages = true

    @Dropdown(
        title = "Screenshot Mode", category = "Screenshotting", options = ["Save To System", "Add To Clipboard", "Both"],
        description = "What to do when taking a screenshot."
    )
    var copyMode = 2

    @Switch(
        title = "Add Border", category = "Screenshotting",
        description = "Adds a 1px black border around the text when neither a shadow nor a background is included."
    )
    var screenshotBorder = true

    @Switch(
        title = "Force Shadow", category = "Screenshotting",
        description = "Adds the vanilla text shadow to screenshots even if it is disabled in General."
    )
    var screenshotForceShadow = false

    @Switch(
        title = "Include Background", category = "Screenshotting",
        description = "Includes the chat background in the screenshot."
    )
    var screenshotBackground = false

    @Switch(
        title = "Chat Tabs", category = "Tabs",
        description = "Allow filtering chat messages by a tab."
    )
    var chatTabs = true
        get() {
            if (!modEnabled || !field) return false
            return if (hypixelOnlyChatTabs) isHypixel() else true
        }

    @Checkbox(
        title = "Enable Tabs Only on Hypixel", category = "Tabs",
        description = "Only enable chat tabs on Hypixel"
    )
    var hypixelOnlyChatTabs = true

    @Switch(
        title = "Chat Shortcuts", category = "Shortcuts"
    )
    var chatShortcuts = false
        get() {
            if (!modEnabled || !field) return false
            return if (hypixelOnlyChatShortcuts) isHypixel() else true
        }

    @Checkbox(
        title = "Enable Shortcuts Only on Hypixel", category = "Shortcuts"
    )
    var hypixelOnlyChatShortcuts = true

    @Button(
        title = "Edit Chat Shortcuts", category = "Shortcuts",
        description = "Create, edit, and delete chat shortcut aliases.",
        text = "Edit"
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
        addDependency("buttonShadow", "chatTabs")
        addDependency("extendBG", "Chat Copying Button or Delete Chat Message Button") {
            if (chatCopy || chatDelete) Property.Display.SHOWN else Property.Display.DISABLED
        }
        addDependency("screenshotForceShadow", "Text Shadow") {
            if (textRenderType == 1) Property.Display.DISABLED else Property.Display.SHOWN
        }
        addDependency("screenshotBorder", "Text Shadow, Force Shadow and Include Background") {
            if (textRenderType == 1 || screenshotForceShadow || screenshotBackground) Property.Display.DISABLED else Property.Display.SHOWN
        }
        for (option in listOf("copyMode", "screenshotBorder", "screenshotForceShadow", "screenshotBackground")) {
            addDependency(option, "Chat Screenshot Button or Chat Copying Button") {
                if (chatScreenshot || (hoverHighlight && chatCopy)) Property.Display.SHOWN else Property.Display.DISABLED
            }
        }
        for (option in listOf("chatButtonColor", "chatButtonHoveredColor")) {
            addDependency(option, "Any Chat Button") {
                if (ChatButtons.hasPerLineButtons() || ChatButtons.hasGlobalButtons()) Property.Display.SHOWN else Property.Display.DISABLED
            }
        }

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
