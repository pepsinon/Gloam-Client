import org.jetbrains.kotlin.gradle.dsl.JvmTarget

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
version = providers
    .environmentVariable("GLOAM_VERSION")
    .orElse(providers.environmentVariable("GITHUB_REF_NAME").map { it.removePrefix("v") })
    .getOrElse("26.3")

base {
    archivesName.set("GloamClient")
}

repositories {
    maven("https://maven.modrinth.com/")
    mavenCentral()
}

dependencies {
    modImplementation("net.fabricmc:fabric-loader:0.19.5")
    modImplementation("net.fabricmc.fabric-api:fabric-api:0.101.0+1.21.4")
    modImplementation("org.jetbrains.kotlin:kotlin-stdlib:2.5.0")
}

tasks.named("processResources") {
    inputs.property("version", version)
    filteringCharsets("UTF-8")
    expand("version" to version)
}

tasks.named("jar") {
    from(sourceSets.main.get().allSource) {
        include("**/module-info.class")
    }
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    manifest {
        attributes["Implementation-Version"] = version
    }
}

kotlin {
    jvmToolchain(21)
}

tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile> {
    kotlinOptions {
        jvmTarget = "21"
        freeCompilerArgs = listOf("-Xjvm-default=all")
    }
}

tasks.register("wrapper", Wrapper::class) {
    gradleVersion = "9.9.3"
    distributionType = Wrapper.DistributionType.ALL
}
