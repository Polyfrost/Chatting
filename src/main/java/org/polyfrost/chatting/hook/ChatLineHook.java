package org.polyfrost.chatting.hook;

//? if >=26 {
import net.minecraft.client.multiplayer.chat.GuiMessage;
//?} else {
/*import net.minecraft.client.GuiMessage;
*///?}
import net.minecraft.client.multiplayer.PlayerInfo;
import org.jetbrains.annotations.Nullable;

// GuiMessageLineMixin implements it, these bodies only exist for the class tweaker's injected interface
public interface ChatLineHook {

    @Nullable
    default PlayerInfo chatting$getPlayerInfo() {
        throw new UnsupportedOperationException();
    }

    default void chatting$setPlayerInfo(@Nullable PlayerInfo info) {
        throw new UnsupportedOperationException();
    }

    default boolean chatting$isHeadHidden() {
        throw new UnsupportedOperationException();
    }

    default void chatting$setHeadHidden(boolean hidden) {
        throw new UnsupportedOperationException();
    }

    default boolean chatting$isOwn() {
        throw new UnsupportedOperationException();
    }

    default void chatting$setOwn(boolean own) {
        throw new UnsupportedOperationException();
    }

    // pairing by reference avoids the List#indexOf pitfall that GuiMessage.Line being a record creates for duplicate messages
    @Nullable
    default GuiMessage chatting$getParent() {
        throw new UnsupportedOperationException();
    }

    default void chatting$setParent(@Nullable GuiMessage parent) {
        throw new UnsupportedOperationException();
    }
    //? if = 1.8.9 {

    /*default boolean chatting$isEndOfEntry() {
        throw new UnsupportedOperationException();
    }

    default void chatting$setEndOfEntry(boolean endOfEntry) {
        throw new UnsupportedOperationException();
    }
    *///?}
}
