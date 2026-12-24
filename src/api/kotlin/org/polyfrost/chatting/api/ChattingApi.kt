package org.polyfrost.chatting.api

import java.util.ServiceLoader

/**
 * Lets other mods place their own button next to Chatting's buttons on the chat screen, in the same style.
 *
 * It works from any client entrypoint on, even if Chatting's own hasn't run yet, but the saved settings may not be
 * loaded at that point. Call the functions on the render thread. They read the current settings and allocate nothing
 * after the first call, so ask again for every frame instead of keeping the result.
 */
public object ChattingApi {
    // not set by the entrypoint, because other mods' entrypoints can run first
    private val implementation: ChattingImplementation =
        ServiceLoader.load(ChattingImplementation::class.java, ChattingApi::class.java.classLoader).first()

    /**
     * How many buttons Chatting shows in the bottom right corner of the chat screen, from 0 to 3: screenshot, clear
     * history, and search. It only depends on the settings, not on whether chat is open, and is 0 with the mod disabled.
     *
     * Each button is 9 by 9 GUI pixels, and the row grows to the left without gaps for buttons that are turned off. The
     * first one starts 12 pixels from the right edge of the screen, every other one 11 pixels further left, and all of
     * them 24 pixels from the bottom edge. The next free spot is therefore at `width - 12 - globalButtonCount() * 11`
     * and `height - 24`.
     */
    @JvmStatic
    public fun globalButtonCount(): Int = implementation.globalButtonCount()

    /**
     * The ARGB color that Chatting fills the square behind a button's icon with. The user can change it, including its
     * alpha, and it can be animated. The setting still applies with the mod disabled.
     *
     * @param hovered whether the mouse is over the button, which has a color of its own
     */
    @JvmStatic
    public fun buttonBackground(hovered: Boolean): Int = implementation.buttonBackground(hovered)
}
