package org.polyfrost.chatting.hook

//? if >=26 {
import net.minecraft.client.multiplayer.chat.GuiMessage
//?} else {
/*import net.minecraft.client.GuiMessage
*///?}
import net.minecraft.client.multiplayer.PlayerInfo

// GuiMessageLineMixin implements it, these bodies only exist for the class tweaker's injected interface
interface ChatLineHook {

    fun `chatting$getPlayerInfo`(): PlayerInfo? = throw UnsupportedOperationException()

    fun `chatting$setPlayerInfo`(info: PlayerInfo?): Unit = throw UnsupportedOperationException()

    fun `chatting$isHeadHidden`(): Boolean = throw UnsupportedOperationException()

    fun `chatting$setHeadHidden`(hidden: Boolean): Unit = throw UnsupportedOperationException()

    fun `chatting$isOwn`(): Boolean = throw UnsupportedOperationException()

    fun `chatting$setOwn`(own: Boolean): Unit = throw UnsupportedOperationException()

    // pairing by reference avoids the List#indexOf pitfall that GuiMessage.Line being a record creates for duplicate messages
    fun `chatting$getParent`(): GuiMessage? = throw UnsupportedOperationException()

    fun `chatting$setParent`(parent: GuiMessage?): Unit = throw UnsupportedOperationException()
    //? if = 1.8.9 {

    /*fun `chatting$isEndOfEntry`(): Boolean = throw UnsupportedOperationException()

    fun `chatting$setEndOfEntry`(endOfEntry: Boolean): Unit = throw UnsupportedOperationException()
    *///?}
}
