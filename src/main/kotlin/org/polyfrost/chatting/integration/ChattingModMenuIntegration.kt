@file:OptIn(ExperimentalOneConfigUiApi::class)

package org.polyfrost.chatting.integration

import com.terraformersmc.modmenu.api.ConfigScreenFactory
import com.terraformersmc.modmenu.api.ModMenuApi
import net.fabricmc.loader.api.FabricLoader
import net.minecraft.client.gui.screens.Screen
import org.polyfrost.chatting.config.ChattingConfig
import org.polyfrost.oneconfig.api.ui.v1.ExperimentalOneConfigUiApi
import org.polyfrost.oneconfig.api.ui.v1.OneConfigUI
import org.polyfrost.oneconfig.api.ui.v1.page.OneConfigPages

class ChattingModMenuIntegration : ModMenuApi {
    //~ if >=26.4 '<*>? {' -> '<*> {'
    override fun getModConfigScreenFactory(): ConfigScreenFactory<*> {
        // OneConfig's own compat layer also collects this factory and would register a duplicate entry, so hand it
        // none, or where the API requires one, the default factory that opens no screen
        //~ if >=26.4 'return null' -> 'return super.getModConfigScreenFactory()'
        if (!FabricLoader.getInstance().isModLoaded("modmenu")) return super.getModConfigScreenFactory()
        return ConfigScreenFactory { OneConfigUI.createScreen(OneConfigPages.modConfig(ChattingConfig.id)) as Screen? }
    }
}
