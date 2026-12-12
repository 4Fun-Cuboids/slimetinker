plugins {
    java
    id("com.gradleup.shadow")
    id("io.github.intisy.github-gradle") version "1.8.3"
}

group = "dev.sefiraat"
description = "SlimeTinker is a Slimefun addon that recreates Tinker's Construct within Slimefun."

// The shared convention (https://raw.githubusercontent.com/Slimefun5/gradle/main/slimefun-addon.gradle) is a
// Groovy script that Gradle 9.3 cannot compile when the build runs on JDK 26+ ("Unsupported class file major
// version"), and it pins a Java 8 toolchain. Its content is inlined here so the addon builds on the JDK the
// Paper 26.3 server uses, while keeping the same dependencies, packaging and plugin.yml handling.
val sfCoreVersion: String by project
val sfSpigotApi = (findProperty("sfSpigotApi") as String?) ?: "1.16.5-R0.1-SNAPSHOT"
val sfDisplayVersion = (findProperty("artifact_version") as String?)?.removePrefix("v") ?: "1.1.3.2.14-MERCARIA"
version = sfDisplayVersion

github {
    accessToken = System.getenv("GITHUB_TOKEN") ?: ""
    publish {
        tag = System.getenv("GITHUB_REF_NAME")
    }
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of((findProperty("buildJdk") as String?) ?: "27"))
    }
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    // Paper 26.3 runs on Java 25+; 21 is the lowest release recent JDKs still accept and Shadow can relocate.
    options.release.set(((findProperty("javaRelease") as String?) ?: "21").toInt())
}

repositories {
    mavenCentral()
    maven("https://hub.spigotmc.org/nexus/content/repositories/snapshots/")
    maven("https://repo.papermc.io/repository/maven-public/")
    maven("https://repo.codemc.io/repository/maven-public/")
    maven("https://jitpack.io")
    maven("https://repo.aikar.co/content/groups/aikar/")
}

dependencies {
    compileOnly("org.spigotmc:spigot-api:$sfSpigotApi")
    compileOnly("com.google.code.findbugs:jsr305:3.0.2")
    githubCompileOnly("Slimefun5:Slimefun5:$sfCoreVersion")

    githubImplementation("Slimefun5:SlimefunMetrics:v1.0.0")
    githubImplementation("Slimefun5:InfinityLib:v1.3.14.9")
    implementation("co.aikar:acf-paper:0.5.1-SNAPSHOT")
}

tasks {
    processResources {
        filesMatching("plugin.yml") {
            expand("version" to sfDisplayVersion)
        }
        inputs.property("slimefunApi", sfCoreVersion)
        // Recorded for core's addon-staleness check.
        doLast {
            val pluginYml = File(destinationDir, "plugin.yml")
            if (pluginYml.exists() && !Regex("(?m)^slimefun-api:").containsMatchIn(pluginYml.readText())) {
                pluginYml.writeText(pluginYml.readText().trimEnd() + "\nslimefun-api: $sfCoreVersion\n")
            }
        }
    }
    jar {
        enabled = false
    }
    shadowJar {
        archiveFileName.set("${project.name}-$sfDisplayVersion.jar")
        exclude("META-INF/**")
        relocate("org.bstats", "slimetinker.libs.bstats")
        relocate("dev.walshy.sfmetrics", "slimetinker.libs.sfmetrics")
        relocate("io.github.mooy1.infinitylib", "io.github.sefiraat.slimetinker.infinitylib")
        relocate("co.aikar.commands", "io.github.sefiraat.slimetinker.acf")
        relocate("co.aikar.locales", "io.github.sefiraat.slimetinker.locales")
        // Core is provided at runtime (depend: Slimefun); never bundle it.
        exclude("io/github/thebusybiscuit/slimefun5/**")
        exclude("me/mrCookieSlime/**")
    }
    build {
        dependsOn(shadowJar)
    }
    matching { it.name == "compileTestJava" || it.name == "test" }.configureEach {
        enabled = false
    }
}
