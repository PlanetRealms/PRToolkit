plugins {
    `java-library`
    `maven-publish`
    id("io.freefair.lombok") version "8.14"
    id("io.papermc.paperweight.userdev") version "1.7.3"
    id("com.gradleup.shadow") version "9.0.0-rc1"
}

repositories {
    mavenLocal()
    mavenCentral()
    maven("https://jitpack.io")
    maven("https://repo.maven.apache.org/maven2/")
    maven("https://repo.papermc.io/repository/maven-public/")
    maven("https://repo.codemc.io/repository/maven-public/")
    maven("https://maven.enginehub.org/repo/")
    maven("https://hub.jeff-media.com/nexus/repository/jeff-media-public/")
    maven("https://repo.extendedclip.com/content/repositories/placeholderapi/")
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(21))
}

dependencies {
    paperweight.paperDevBundle("1.21.3-R0.1-SNAPSHOT")
    implementation("org.jetbrains:annotations:26.0.2")
    implementation("dev.jorel:commandapi-bukkit-shade:10.1.1")
    implementation("com.github.stefvanschie.inventoryframework:IF:0.11.1")
    implementation("com.jeff-media:MorePersistentDataTypes:2.4.0")
    implementation("com.jeff-media:custom-block-data:2.2.3")
    implementation("com.github.unldenis.holoeasy:holoeasy-core:5.0.0-rc.1")
    compileOnly("de.tr7zw:item-nbt-api-plugin:2.15.1")
    compileOnly("com.fastasyncworldedit:FastAsyncWorldEdit-Bukkit:2.12.3") {
        isTransitive = false
    }
    compileOnly("com.sk89q.worldguard:worldguard-bukkit:7.0.13")
    // don't update cuz 1.7.2 imports spigot API as well
    compileOnly("com.github.MilkBowl:VaultAPI:1.7.1")
    compileOnly("me.clip:placeholderapi:2.11.6")
}

group = "gg.mylittleplanet"
version = "0.3-SNAPSHOT"
description = "toolkit"
java.sourceCompatibility = JavaVersion.VERSION_21

publishing {
    publications {
        create<MavenPublication>("maven") {
            groupId = group.toString()
            artifactId = rootProject.name
            version = version
            from(components["java"])
        }
    }
}

tasks {
    shadowJar {
        relocate("com.jeff_media.morepersistentdatatypes", "gg.mylittleplanet.morepersistentdatatypes")
        relocate("dev.jorel.commandapi", "gg.mylittleplanet.commandapi")
        relocate("com.github.stefvanschie.inventoryframework", "gg.mylittleplanet.IF")
        relocate("com.jeff_media.customblockdata", "gg.mylittleplanet.customblockdata")
    }

    assemble {
        dependsOn(reobfJar)
    }
    compileJava {
        options.encoding = Charsets.UTF_8.name()

        options.release.set(21)
    }
    javadoc {
        options.encoding = Charsets.UTF_8.name()
    }
    processResources {
        filesMatching("plugin.yml") {
            expand("version" to project.version)
        }
    }
}
