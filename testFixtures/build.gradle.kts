import org.gradle.internal.extensions.core.extra

plugins {
    kotlin("jvm")
    id("com.strumenta.antlr-kotlin") version "1.0.8"
    id("convention.build-convention")
}

val antlrKotlinVersion = extra["antlrKotlinVersion"]

dependencies {
    // SyntaxReader lives in grammarUtils; ReaderTestUtil references it directly.
    implementation(project(":grammarUtils"))
    implementation("com.strumenta:antlr-kotlin-runtime:${antlrKotlinVersion}")
    testImplementation(kotlin("test"))
}
