// The settings file is the entry point of every Gradle build.
// Its primary purpose is to define the subprojects.
// It is also used for some aspects of project-wide configuration, like managing plugins, dependencies, etc.
// https://docs.gradle.org/current/userguide/settings_file_basics.html

dependencyResolutionManagement {
    // Use Maven Central as the default repository (where Gradle will download dependencies) in all subprojects.
    // mavenLocal() comes first so a locally `publishToMavenLocal`-ed bmmUtils (from bmm-tools) is picked up
    // during development, ahead of whatever is on Maven Central.
    @Suppress("UnstableApiUsage")
    repositories {
        mavenLocal()
        mavenCentral()
    }
}

plugins {
    // Use the Foojay Toolchains plugin to automatically download JDKs required by subprojects.
    id("org.gradle.toolchains.foojay-resolver-convention") version "0.8.0"
}

rootProject.name = "grammar-tools"

// Shared ANTLR grammar sources and parser framework, consumed by bmm-tools and amm-tools
// via Gradle composite builds (includeBuild / source dependencies) rather than copied.
include(":grammar-core")
include(":elParser")
