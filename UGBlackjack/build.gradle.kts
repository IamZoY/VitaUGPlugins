import java.nio.file.Paths

plugins {
    java
}

group = "com.tonic.vitablackjack"
version = "1.0.0"

base {
    archivesName.set("UGBlackjack")
}

repositories {
    mavenLocal()
    maven {
        url = uri("https://repo.runelite.net")
        content {
            includeGroupByRegex("net\\.runelite.*")
        }
    }
    mavenCentral()
}

val apiVersion = "latest.release"
val sideloadedPluginsDir: File = Paths.get(System.getProperty("user.home"), ".runelite", "sideloaded-plugins").toFile()

java {
    sourceCompatibility = JavaVersion.VERSION_11
    targetCompatibility = JavaVersion.VERSION_11
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
}

dependencies {
    compileOnly("net.runelite:client:$apiVersion")
    compileOnly("com.tonic:base-api:$apiVersion")
    compileOnly("com.tonic:api:$apiVersion")
}

tasks.build {
    finalizedBy("deployToRuneLite")
}

tasks.register<Copy>("deployToRuneLite") {
    description = "Copy the plugin jar into RuneLite's sideloaded-plugins folder"
    dependsOn(tasks.jar)
    from(tasks.jar.get().archiveFile)
    into(sideloadedPluginsDir)
    doFirst {
        sideloadedPluginsDir.mkdirs()
    }
    doLast {
        println("Deployed ${tasks.jar.get().archiveFileName.get()} to ${sideloadedPluginsDir}")
    }
}
