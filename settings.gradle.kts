import java.util.Locale

pluginManagement {
    repositories {
        gradlePluginPortal()
        maven("https://repo.papermc.io/repository/maven-public/")
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

if (!file(".git").exists()) {
    // Leaf start - project setup
    val errorText = """
        
        =====================[ ERROR ]=====================
         The Forky project directory is not a properly cloned Git repository.
         
         In order to build Forky from source you must clone
         the Forky repository using Git, not download a code
         zip from GitHub.
         
         Built Forky jars are available for download at
         https://github.com/Tezerouil/Forky/releases
         Discord: https://discord.gg/cZ92tUYyFp
         
         See https://github.com/PaperMC/Paper/blob/main/CONTRIBUTING.md
         for further information on building and modifying Paper forks.
        ===================================================
    """.trimIndent()
    // Leaf end - project setup
    error(errorText)
}

rootProject.name = "forky"

for (name in listOf("forky-api", "forky-server")) {
    val projName = name.lowercase(Locale.ENGLISH)
    include(projName)
}
