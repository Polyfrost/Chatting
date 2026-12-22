package org.polyfrost.chatting.hook

interface ChatComponentHook {

    // ChatComponentMixin implements it, this body only exists for the class tweaker's injected interface
    fun `chatting$refresh`(): Unit = throw UnsupportedOperationException()
}
