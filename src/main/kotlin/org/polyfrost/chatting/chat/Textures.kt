package org.polyfrost.chatting.chat

//? if >=1.21.11 {
import net.minecraft.resources.Identifier
//?} else
//import net.minecraft.resources.ResourceLocation as Identifier

object Textures {

    @JvmField
    val COPY = texture("copy.png")

    @JvmField
    val DELETE = texture("delete.png")

    @JvmField
    val SCREENSHOT = texture("screenshot.png")

    @JvmField
    val SEARCH = texture("search.png")

    //~ if =1.8.9 'Identifier.fromNamespaceAndPath(' -> 'Identifier('
    private fun texture(path: String): Identifier = Identifier.fromNamespaceAndPath("chatting", path)
}
