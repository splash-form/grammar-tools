import com.strumenta.antlrkotlin.gradle.AntlrKotlinTask
import org.gradle.internal.extensions.core.extra
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

plugins {
    kotlin("jvm")
    id("antlr")
    id("com.strumenta.antlr-kotlin") version "1.0.8"
    id("convention.build-convention")
    id("kotlin-publish")
}

val antlrKotlinVersion = extra["antlrKotlinVersion"]
val antlrVersion = extra["antlrVersion"]

// Resolves .g4 source files from grammar-core for use by ANTLR -lib
val coreGrammars by configurations.creating {
    isCanBeConsumed = false
    isCanBeResolved = true
    attributes {
        attribute(Category.CATEGORY_ATTRIBUTE, objects.named("antlr-grammar-source"))
    }
}

// Exposes this module's .g4 source files to downstream consumers (e.g. bmmParser)
val grammarElements by configurations.creating {
    isCanBeConsumed = true
    isCanBeResolved = false
    attributes {
        attribute(Category.CATEGORY_ATTRIBUTE, objects.named("antlr-grammar-source"))
    }
}

artifacts {
    add(grammarElements.name, file("src/main/antlr"))
}

dependencies {
    coreGrammars(project(":grammar-core"))

    // bmmUtils lives in bmm-tools and is consumed as a published binary artifact
    // (not a project() reference) so this repo can build standalone.
    implementation("org.splashform:bmmUtils:0.3.4")

    antlr("org.antlr:antlr4:$antlrVersion")
    antlr("com.strumenta:antlr-kotlin-target:$antlrKotlinVersion")

    implementation("com.strumenta:antlr-kotlin-runtime:${antlrKotlinVersion}")
    testImplementation(kotlin("test"))
}

val syncCoreGrammars by tasks.registering(Sync::class) {
    from(coreGrammars)
    into(layout.buildDirectory.dir("antlr-lib"))
}

tasks {
    generateGrammarSource {
        // The default task is set up considering a Java source set,
        // which we might not have in a Kotlin project.
        // Using it is messier than simply registering a new task
        enabled = false
    }
}

val generateKotlinGrammarSource = tasks.register<AntlrKotlinTask>("generateKotlinGrammarSource") {
    dependsOn("cleanGenerateKotlinGrammarSource")
    dependsOn(syncCoreGrammars)

    source = fileTree(layout.projectDirectory.dir("src/main/antlr")) {
        include("**/*.g4")
    }

    val pkgName = "org.splashform.elParser.generated"
    packageName = pkgName

    val antlrLibDir = layout.buildDirectory.dir("antlr-lib").get().asFile
    arguments = listOf(
        "-Dlanguage=Kotlin",
        "-visitor",
        "-package", pkgName,
        "-encoding", "UTF-8",
        "-lib", antlrLibDir.absolutePath,
    )

    val outDir = "generatedSrc/${pkgName.replace(".", "/")}"
    outputDirectory = layout.buildDirectory.dir(outDir).get().asFile
}

tasks.withType<KotlinCompile> {
    dependsOn(generateKotlinGrammarSource)
}

tasks {
    findByName("compileTestKotlin")!!.dependsOn("generateTestGrammarSource")
}

kotlin {
    sourceSets {
        main {
            kotlin.srcDir(generateKotlinGrammarSource)
        }
    }
}

//tasks.withType(Test::class).all {
//    testLogging {
//        showStandardStreams = true
//        showExceptions = true
//        exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
//        events = setOf(TestLogEvent.PASSED, TestLogEvent.FAILED, TestLogEvent.SKIPPED)
//    }
//}