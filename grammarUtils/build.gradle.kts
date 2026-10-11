import org.gradle.internal.extensions.core.extra

plugins {
    // Apply the shared build logic (JVM toolchain, common dependencies) from the
    // convention.build-convention plugin in buildSrc/src/main/kotlin/BuildConvention.kt.
    kotlin("jvm")
    id("convention.build-convention")
    id("kotlin-publish")

    // Apply Kotlin Serialization plugin from `gradle/libs.versions.toml`.
    // alias(libs.plugins.kotlinPluginSerialization)
}

val antlrKotlinVersion = extra["antlrKotlinVersion"]

dependencies {
    // Apply the kotlinx bundle of dependencies from the version catalog (`gradle/libs.versions.toml`).
    implementation(libs.bundles.kotlinxEcosystem)

    // Needed by the ANTLR-support classes moved here from elParser (CommonErrorListener,
    // SyntaxReader, SyntaxUtils, etc.): they reference org.antlr.v4.kotlinruntime.* and
    // com.strumenta.antlrkotlin.runtime.BitSet directly. grammarUtils has no .g4 grammars of
    // its own, so (unlike elParser/odinParser) it needs only this runtime library, not the
    // "antlr" / "com.strumenta.antlr-kotlin" generator plugins.
    implementation("com.strumenta:antlr-kotlin-runtime:${antlrKotlinVersion}")

    testImplementation(kotlin("test"))
}