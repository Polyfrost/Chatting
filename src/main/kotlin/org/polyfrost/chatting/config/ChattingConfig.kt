package org.polyfrost.chatting.config

import org.polyfrost.compose.render.PolyColor
import org.polyfrost.oneconfig.api.config.v1.Config
import org.polyfrost.oneconfig.api.config.v1.annotations.*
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
        title = "Global Mod Toggle", category = "General",
        description = "Toggle all mod features on or off."
    )
    var modEnabled = true

    @Dropdown(
        title = "Text Render Type", category = "General", options = ["No Shadow", "Shadow"],
        description = "Specifies how text should be rendered in the chat. Shadow displays a drop shadow behind the text (the vanilla style); No Shadow renders the text flat."
    )
    var textRenderType = 1
        get() = if (modEnabled) field else 1

    @Color(
        title = "Chat Background Color", category = "General",
        description = "The color of the chat background. Opacity stacks with Minecraft's own chat background opacity."
    )
    var chatBackgroundColor = PolyColor.rgba(0, 0, 0, 255)

    @Switch(
        title = "Separate Unfocused Background", category = "General",
        description = "Use a different background color while chat is closed."
    )
    var separateUnfocusedBackground = false

    @Color(
        title = "Unfocused Chat Background Color", category = "General",
        description = "The color of the chat background while chat is closed. Opacity stacks with Minecraft's own chat background opacity."
    )
    var unfocusedChatBackgroundColor = PolyColor.rgba(0, 0, 0, 255)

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
        title = "Only Click Copy Chat Message when Holding Shortcut Key", category = "Buttons",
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
        title = "Auto Translate Chat", category = "Translation",
        description = "Automatically translates incoming messages in place: the original message is replaced by its translation, followed by the original language in brackets, for example Someone: Hello (RU). Messages already in your language are left alone. (Versions other than 1.8.9 show the translation below the message.)"
    )
    var autoTranslate = false
        get() = modEnabled && field

    @Switch(
        title = "Manual Translation", category = "Translation",
        description = "Translate individual messages using the button next to the copy button when hovering over a chat message. On 1.8.9 the translation replaces the message; click the button again to bring back the original."
    )
    var chatTranslate = true
        get() = modEnabled && field

    @Switch(
        title = "Match Game Language", category = "Translation",
        description = "Automatically uses your Minecraft's selected language as the translation target."
    )
    var translateMatchGame = true

    @Dropdown(
        title = "Custom Target Language", category = "Translation",
        options = [
            "English", "Chinese (Simplified)", "Chinese (Traditional)", "Spanish", "Hindi", "Arabic",
            "Portuguese", "Bengali", "Russian (ST)", "Russian (LT)", "Japanese", "German", "French", "Korean", "Turkish",
            "Italian", "Vietnamese", "Polish", "Ukrainian", "Dutch", "Indonesian", "Thai", "Persian",
            "Urdu", "Nepali", "Swedish", "Greek", "Czech", "Romanian", "Hebrew"
        ],
        description = "Choose from a wide range of supported languages independently of your game's language. Only used when Match Game Language is off."
    )
    var translateTarget = 0

    @Switch(
        title = "Translate Input Button", category = "Translation",
        description = "Shows a button in the chat screen that translates the message you typed into the language below, so you can send it in chat. Click it again to get your original text back."
    )
    var chatTranslateInput = true
        get() = modEnabled && field

    @Dropdown(
        title = "My Message Language", category = "Translation",
        options = [
            "English", "Chinese (Simplified)", "Chinese (Traditional)", "Spanish", "Hindi", "Arabic",
            "Portuguese", "Bengali", "Russian (ST)", "Russian (LT)", "Japanese", "German", "French", "Korean", "Turkish",
            "Italian", "Vietnamese", "Polish", "Ukrainian", "Dutch", "Indonesian", "Thai", "Persian",
            "Urdu", "Nepali", "Swedish", "Greek", "Czech", "Romanian", "Hebrew"
        ],
        description = "The language the Translate Input button translates your typed messages into. You can also change it from the language button at the bottom right of the chat screen."
    )
    var outgoingLanguage = 0

    @Switch(
        title = "Language Selector Button", category = "Translation",
        description = "Shows a button at the bottom right of the chat screen that lets you choose the language your typed messages are translated into, without opening this menu."
    )
    var chatLanguageSelect = true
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
        title = "Chat Head Shadow", category = "Chat Heads", options = ["Off", "Normal", "Legacy"],
        description = "Draw a drop shadow behind the chat head. Normal darkens the head texture, Legacy uses a single averaged color.",
    )
    var chatHeadShadow = 0

    @Switch(
        title = "Center Chat Heads", category = "Chat Heads",
        description = "Vertically center the chat head with the message instead of offsetting it upwards.",
    )
    var centerChatHeads = false

    @Switch(
        title = "Offset Non-Player Messages", category = "Chat Heads",
        description = "Offset all messages, even if a player has not been detected.",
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
            if (!pressed) resetPeekScroll()
        } else if (pressed) {
            Chatting.peeking = !Chatting.peeking
            if (!Chatting.peeking) resetPeekScroll()
        }
        return false
    }

    private fun resetPeekScroll() {
        //? if >=26.2 {
        Minecraft.getInstance().gui?.hud?.chat?.resetChatScroll()
        //?} else {
        /*Minecraft.getInstance().gui?.chat?.resetChatScroll()
        *///?}
    }

    init {
        addDependency("rightClickCopyCtrl", "rightClickCopy")
        addDependency("chatCornerRadius", "roundedChatCorners")
        addDependency("unfocusedChatBackgroundColor", "separateUnfocusedBackground")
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

        for (option in listOf("customChatWidth", "chatWidth", "customChatHeight", "focusedChatHeight", "unfocusedChatHeight")) {
            addCallback(option) { ChatDimensions.refresh() }
        }
        addCallback("modEnabled") {
            Chatting.peeking = false
            ChatHeadsCompat.reevaluate()
            ChatImpressiveAnimationCompat.reevaluate()
            TextTunnelsCompat.reevaluate()
            ChatDimensions.refresh()
        }
        addCallback("peekMode") { Chatting.peeking = false }
        addCallback("showChatHeads") { ChatHeadsCompat.reevaluate(); ChatDimensions.refresh() }
        addCallback("offsetNonPlayerMessages") { ChatDimensions.refresh() }
        addCallback("smoothChat") { ChatImpressiveAnimationCompat.reevaluate() }
        addCallback("chatTabs") { ChatTabs.refresh(); TextTunnelsCompat.reevaluate() }
        addCallback("hypixelOnlyChatTabs") { ChatTabs.refresh(); TextTunnelsCompat.reevaluate() }

        disableAllUnless("modEnabled")
    }
}
