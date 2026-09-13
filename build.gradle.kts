import org.gradle.internal.extensions.core.extra

plugins {
    kotlin("jvm")
    id("com.strumenta.antlr-kotlin") version "1.0.8"
    id("convention.build-convention")
}

val antlrKotlinVersion = extra["antlrKotlinVersion"]

dependencies {
    implementation("org.splashform:elParser:0.1.0")
    implementation("com.strumenta:antlr-kotlin-runtime:${antlrKotlinVersion}")
    testImplementation(kotlin("test"))
}
