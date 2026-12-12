pluginManagement {
    val shadowVersion: String by settings
    plugins {
        id("com.gradleup.shadow") version shadowVersion
    }
}

rootProject.name = "SlimeTinker"