package org.polyfrost.chatting.compat

//? if = 1.8.9 {
/*import net.minecraft.client.Options
import java.util.function.Supplier

interface OptionsCompat {
    // shared code converts modern's Double to a Float, which the compiler calls redundant on a Float
    fun chatScale(): Supplier<out Number> = Supplier { (this as Options).chatScale }

    fun chatWidth(): Supplier<Float> = Supplier { (this as Options).chatWidth }

    fun chatHeightFocused(): Supplier<Float> = Supplier { (this as Options).focusedChatHeight }

    fun chatHeightUnfocused(): Supplier<Float> = Supplier { (this as Options).unfocusedChatHeight }

    fun chatOpacity(): Supplier<Float> = Supplier { (this as Options).chatOpacity }
}
*///?}
