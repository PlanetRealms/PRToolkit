plugins {
    `java-library`
    `maven-publish`
    id("io.freefair.lombok") version "8.14"
    id("io.papermc.paperweight.userdev") version "2.0.0-beta.17"
    id("com.gradleup.shadow") version "9.1.0"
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
    maven("https://maven.devs.beer/")
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(21))
}

dependencies {
    paperweight.paperDevBundle("1.21.4-R0.1-SNAPSHOT")
    api("dev.morphia.morphia:morphia-core:2.5.0")
    implementation("gg.mylittleplanet:MLPCommons:0.1-SNAPSHOT:all")
    implementation("org.jetbrains:annotations:26.0.2")
    implementation("dev.jorel:commandapi-bukkit-shade-mojang-mapped:10.1.0")
    implementation("com.github.stefvanschie.inventoryframework:IF:0.11.1")
    implementation("com.jeff-media:MorePersistentDataTypes:2.4.0")
    implementation("com.jeff-media:custom-block-data:2.2.3")
    implementation("de.rapha149.signgui:signgui:2.5.4")
    compileOnly("de.tr7zw:item-nbt-api-plugin:2.15.1")
    compileOnly("com.fastasyncworldedit:FastAsyncWorldEdit-Bukkit:2.12.3") {
        isTransitive = false
    }
    compileOnly("com.sk89q.worldguard:worldguard-bukkit:7.0.13")
    compileOnly("me.clip:placeholderapi:2.11.6")
    compileOnly("dev.lone:api-itemsadder:4.0.10")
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
        relocate("dev.morphia", "gg.mylittleplanet.morphia")
        relocate("de.rapha149.signgui", "gg.mylittleplanet.signgui")
    }

    assemble {
        dependsOn(reobfJar)
    }

    build {
        dependsOn(shadowJar)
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
