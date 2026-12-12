import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

plugins {
    id("fabric-loom") version "1.6-SNAPSHOT" apply false
    id("org.jetbrains.kotlin.jvm") version "2.5.0" apply false
}

version = "26.3"
group = "com.gloam"

repositories {
    maven("https://maven.fabricmc.net/")
    mavenCentral()
}

dependencies {
    classpath("com.modrinth:minotaur:1.7-SNAPSHOT")
    classpath("net.fabricmc:fabric-loom:1.6-SNAPSHOT")
}

allprojects {
    repositories {
        maven("https://maven.fabricmc.net/")
        mavenCentral()
    }
}

subprojects {
    apply(plugin = "fabric-loom")
    apply(plugin = "org.jetbrains.kotlin.jvm")

    val minecraftVersion = "1.21.4"
    val yarnMappings = "1.21.4+build.10"
    val loaderVersion = "0.19.5"

    java {
        toolchain.languageVersion = JavaLanguageVersion.of(21)
    }

    dependencies {
        minecraft("com.mojang:minecraft:$minecraftVersion")
        mappings("net.fabricmc:yarn:$yarnMappings:v2")
        modImplementation("net.fabricmc.fabric-api:fabric-api:0.101.0+1.21.4")
        modImplementation("org.jetbrains.kotlin:kotlin-stdlib:2.5.0")
        include("net.fabricmc:fabric-loader:$loaderVersion")
    }

    processes {
        main {
            jvmArgs = listOf("-Xmx6G")
        }
    }

    tasks.withType<KotlinCompile>().configureEach {
        kotlinOptions {
            jvmTarget = "21"
            freeCompilerArgs = listOf("-Xjvm-default=all")
        }
    }

    tasks.named("jar") {
        dependsOn("processResources")
        duplicatesStrategy = DuplicatesStrategy.EXCLUDE
        manifest {
            attributes["Implementation-Version"] = version
        }
    }

    tasks.named("remapJar") {
        dependsOn("jar")
    }

    tasks.register("build") {
        dependsOn("remapJar")
    }
}
