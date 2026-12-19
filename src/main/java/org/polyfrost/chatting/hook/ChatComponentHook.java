package org.polyfrost.chatting.hook;

public interface ChatComponentHook {

    // ChatComponentMixin implements it, this body only exists for the class tweaker's injected interface
    default void chatting$refresh() {
        throw new UnsupportedOperationException();
    }
}
