plugins {
    `java-library`
    `maven-publish`
    id("io.freefair.lombok") version "9.5.0"
    id("io.papermc.paperweight.userdev") version "2.0.0-beta.21"
    id("com.gradleup.shadow") version "9.6.0"
}

repositories {
    mavenLocal()
    mavenCentral()
    maven("https://jitpack.io")
    maven("https://repo.maven.apache.org/maven2/")
    maven("https://repo.papermc.io/repository/maven-public/")
    maven("https://repo.codemc.io/repository/maven-public/")
    maven("https://maven.enginehub.org/repo/")
    maven("https://repo.extendedclip.com/content/repositories/placeholderapi/")
    maven("https://maven.devs.beer/")
    maven("https://repo.dmulloy2.net/repository/public/")

}

val javaVersion = 25

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(javaVersion))
}

dependencies {
    // This is needed for paper to compile
    // Source: https://mvnrepository.com/artifact/net.kyori/adventure-text-serializer-ansi
    implementation("net.kyori:adventure-text-serializer-ansi:4.26.1")
    
    paperweight.paperDevBundle("1.21.11-R0.1-SNAPSHOT")
    implementation("com.planetrealms:PRProtocol-all:0.1-SNAPSHOT")
    implementation("org.jetbrains:annotations:26.1.0")
    implementation("dev.jorel:commandapi-paper-shade:11.2.0")
    implementation("com.github.stefvanschie.inventoryframework:IF:0.12.0-SNAPSHOT")
    implementation("com.jeff-media:MorePersistentDataTypes:2.4.0")
    implementation("com.jeff-media:custom-block-data:2.2.5")
    implementation("fr.skytasul:glowingentities:2.0.2")
    compileOnly("de.tr7zw:item-nbt-api-plugin:2.15.7")
    compileOnly("com.fastasyncworldedit:FastAsyncWorldEdit-Bukkit:2.15.3") {
        isTransitive = false
    }
    compileOnly("com.sk89q.worldguard:worldguard-bukkit:7.0.17")
    compileOnly("me.clip:placeholderapi:2.12.3")
    compileOnly("beer.devs:itemsadder-api:4.0.18-beta-10")
    compileOnly("net.luckperms:api:5.5")
    compileOnly("com.comphenix.protocol:ProtocolLib:5.4.0-SNAPSHOT")

    testImplementation(platform("org.junit:junit-bom:5.13.4"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

group = "com.planetrealms"
version = "0.3-SNAPSHOT"
description = "toolkit"

publishing {
    publications {
        create<MavenPublication>("shadow") {
            from(components["shadow"])
            groupId = group.toString()
            // Doing this to fix my local issue where IDE doesn't resolve it correctly in other projects
            artifactId = rootProject.name + "-all"
            version = version.toString()
        }
    }
}

tasks {
    jar {
        enabled = false
    }
    shadowJar {
        archiveClassifier.set("all")
        relocate("com.jeff_media.morepersistentdatatypes", "com.planetrealms.morepersistentdatatypes")
        relocate("dev.jorel.commandapi", "com.planetrealms.commandapi")
        relocate("com.github.stefvanschie.inventoryframework", "com.planetrealms.IF")
        relocate("com.jeff_media.customblockdata", "com.planetrealms.customblockdata")
        relocate("de.rapha149.signgui", "com.planetrealms.signgui")
        relocate("fr.skytasul.glowingentities", "com.planetrealms.glowingentities")
    }

    build {
        dependsOn(shadowJar)
    }

    test {
        useJUnitPlatform()
    }

    compileJava {
        options.encoding = Charsets.UTF_8.name()

        options.release.set(javaVersion)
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
