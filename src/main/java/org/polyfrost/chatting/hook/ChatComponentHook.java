package org.polyfrost.chatting.hook;

import net.minecraft.client.multiplayer.PlayerInfo;

public interface ChatComponentHook {

    void chatting$refresh();

    void chatting$setLastHeadOwner(PlayerInfo owner);
}
