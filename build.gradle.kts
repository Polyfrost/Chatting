plugins {
    id("org.polyfrost.mod")
    kotlin("jvm")
    kotlin("plugin.compose")
}

polyfrost {
    oneconfig()
    api()
    fabricApi = false
    mixinConstraints()
}

dependencies {
    modCompileOnly("com.terraformersmc:modmenu:${polyfrost.prop("deps.modmenu")}") { isTransitive = false }
}
