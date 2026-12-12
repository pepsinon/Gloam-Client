import net.fabricmc.loom.gradle.dependencies.minecraft
import net.fabricmc.loom.gradle.dependencies.mappings
import net.fabricmc.loom.gradle.dependencies.modImplementation

buildscript {
    repositories {
        maven("https://maven.fabricmc.net/")
        mavenCentral()
        gradlePluginPortal()
    }
    dependencies {
        classpath("net.fabricmc:fabric-loom:1.16-SNAPSHOT")
    }
}

plugins {
    kotlin("jvm") version "2.5.0"
}

apply(plugin = "net.fabricmc.fabric-loom")

group = "com.gloam"
version = "26.3"

base {
    archivesName.set("GloamClient")
}

repositories {
    maven("https://maven.modrinth.com/")
    mavenCentral()
}

dependencies {
    minecraft("com.mojang:minecraft:1.21.4")
    mappings("net.fabricmc:yarn:1.21.4+build.10:v2")
    modImplementation("net.fabricmc.fabric-api:fabric-api:0.101.0+1.21.4")
    modImplementation("org.jetbrains.kotlin:kotlin-stdlib:2.5.0")
}

tasks.named<Jar>("jar") {
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    manifest {
        attributes["Implementation-Version"] = version
    }
}

kotlin {
    jvmToolchain(21)
}

tasks.withType<KotlinCompile>().configureEach {
    kotlinOptions {
        jvmTarget = "21"
        freeCompilerArgs = listOf("-Xjvm-default=all")
    }
}
