plugins {
    id("org.polyfrost.mod")
    kotlin("jvm")
    kotlin("plugin.compose")
}

polyfrost {
    oneconfig()
    fabricApi = false
    mixinConstraints()
}

dependencies {
    // the plugin routes com.terraformersmc only to TerraformersMC's maven, which lacks Ornithe's 1.8.9 port
    val modMenu = if (sc.current.project.endsWith("-ornithe")) "maven.modrinth:modmenu-ornithe" else "com.terraformersmc:modmenu"
    modCompileOnly("$modMenu:${polyfrost.prop("deps.modmenu")}") { isTransitive = false }
}
