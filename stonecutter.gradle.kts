plugins {
    id("dev.kikugie.stonecutter")
    id("org.polyfrost.mod.root")
}

stonecutter active "26.4-fabric" /* [SC] DO NOT EDIT */

polyfrost {
    replacements {
        legacyNames()
        classTweakerNamed()
    }
    format { ratchetFrom = "origin/main" }
}

stonecutter parameters {
    replacements.string(eval(current.version, "= 1.8.9")) {
        replace("import com.mojang.blaze3d.platform.NativeImage", "import org.polyfrost.oneconfig.internal.legacy.NativeImage")
        replace("import com.mojang.blaze3d.platform.Window", "import org.polyfrost.oneconfig.internal.legacy.Window")
        replace("import net.minecraft.client.gui.GuiGraphics", "import org.polyfrost.chatting.compat.GuiGraphics")
        replace("import com.mojang.blaze3d.vertex.PoseStack", "import org.polyfrost.chatting.compat.PoseStack")
        replace("import com.mojang.blaze3d.systems.RenderSystem", "import org.polyfrost.chatting.compat.RenderSystem")
        replace("import net.minecraft.client.gui.components.PlayerFaceRenderer", "import org.polyfrost.chatting.compat.PlayerFaceRenderer")
    }

    replacements.string(eval(current.version, ">=26.3")) {
        replace("com.mojang.blaze3d.buffers", "com.mojang.renderpearl.api.buffers")
        replace("com.mojang.blaze3d.textures", "com.mojang.renderpearl.api.textures")
        replace("com.mojang.blaze3d.GpuFormat", "com.mojang.renderpearl.api.GpuFormat")
        replace("com.mojang.blaze3d.vertex.VertexFormat", "com.mojang.renderpearl.api.vertex.VertexFormat")
        replace("com.mojang.blaze3d.systems.GpuDevice", "com.mojang.renderpearl.api.device.GpuDevice")
        replace("com.mojang.blaze3d.systems.CommandEncoder", "com.mojang.renderpearl.api.commands.CommandEncoder")
    }

    replacements.string(eval(current.version, ">=26.4")) {
        replace("import net.minecraft.client.renderer.RenderPipelines", "import net.minecraft.client.gui.GuiPipeline")
        replace("RenderPipelines.GUI_TEXTURED", "GuiPipeline.TEXTURED")
    }
}
