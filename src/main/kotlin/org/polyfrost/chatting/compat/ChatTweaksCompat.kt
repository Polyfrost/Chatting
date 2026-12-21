package org.polyfrost.chatting.compat

import net.fabricmc.loader.api.FabricLoader
import net.minecraft.network.chat.Component
import java.lang.reflect.Method

object ChatTweaksCompat {

    private val source: Method? by lazy {
        if (!FabricLoader.getInstance().isModLoaded("chattweaks")) return@lazy null
        runCatching { Class.forName("org.polyfrost.chattweaks.util.MessageMeta").getMethod("chattweaks\$getSource") }.getOrNull()
    }

    @JvmStatic
    fun undecorated(message: Component): Component {
        val method = source ?: return message
        if (!method.declaringClass.isInstance(message)) return message
        return runCatching { method.invoke(message) as Component? }.getOrNull() ?: message
    }
}
