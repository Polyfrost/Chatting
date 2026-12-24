package org.polyfrost.chatting.api

// the mod's side of ChattingApi, found through META-INF/services
internal interface ChattingImplementation {
    fun globalButtonCount(): Int

    fun buttonBackground(hovered: Boolean): Int
}
