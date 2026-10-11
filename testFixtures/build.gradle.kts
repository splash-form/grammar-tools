import org.gradle.internal.extensions.core.extra

plugins {
    kotlin("jvm")
    id("com.strumenta.antlr-kotlin") version "1.0.8"
    id("convention.build-convention")
}

val antlrKotlinVersion = extra["antlrKotlinVersion"]

dependencies {
    implementation(project(":elParser"))
    // SyntaxReader now lives in grammarUtils (moved from elParser); ReaderTestUtil references
    // it directly, and elParser's own dependency on grammarUtils is `implementation`-scoped
    // (not exposed transitively), so this needs its own declaration here.
    implementation(project(":grammarUtils"))
    implementation("com.strumenta:antlr-kotlin-runtime:${antlrKotlinVersion}")
    testImplementation(kotlin("test"))
}
