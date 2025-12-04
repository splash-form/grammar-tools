package org.splashform.antlr4

import org.antlr.v4.kotlinruntime.CharStreams
import org.antlr.v4.kotlinruntime.tree.ParseTreeListener
import org.splashform.elParser.common.SyntaxReader
import org.reflections.Reflections
import org.reflections.scanners.Scanners
import org.reflections.util.ConfigurationBuilder
import org.reflections.util.FilterBuilder
import java.io.IOException
import java.util.regex.Pattern
import kotlin.collections.ArrayList
import kotlin.collections.MutableList

class ReaderTestUtil {
    /**
     * Run test on pass and fail groups of artefacts under a specific resource directory
     * and having a specific file extension.
     * @param fileExt the file extension to match; don't include the '.'!
     * @param artefactType a top-level name under test/resources.
     * @param reader an instantiated artefact reader of the correct type for the artefacts.
     * @throws IOException
     */
    @kotlin.Throws(IOException::class)
    fun runTest(fileExt: String, artefactType: String, reader: SyntaxReader<*, *>, listener: ParseTreeListener, sourceModuleClass: Class<*>) {
        var reflections: Reflections

        // find the paths in callers resources area
        val classLoader = sourceModuleClass.classLoader
        reflections = Reflections(
            ConfigurationBuilder()
                .addClassLoaders(classLoader)
                .forPackage("$artefactType.pass")
                .filterInputsBy(FilterBuilder().includePackage("$artefactType.pass"))
                .setScanners(Scanners.Resources)
        )
        val passPaths = ArrayList<String>(reflections.getResources(Pattern.compile(".*\\.$fileExt")))

        //        passPaths = new ArrayList<>(reflections.getResources (Pattern.compile(".*anatomical_location_precise\\.v0\\." + fileExt)));
        val passErrorCount = executeTestGroup(passPaths, artefactType, reader, listener)
        val passGroupCount = passPaths.size

        // run failing tests;
        // TODO: many of these tests will pass pure parsing, until we implement validation passes.
        //       Most of this should be in Splash tools.
        reflections = Reflections(
            ConfigurationBuilder()
                .addClassLoaders(classLoader)
                .forPackage("$artefactType.fail")
                .filterInputsBy(FilterBuilder().includePackage("$artefactType.fail"))
                .setScanners(Scanners.Resources)
        )
        val failPaths = ArrayList<String>(reflections.getResources(Pattern.compile(".*\\.$fileExt")))
        val failErrorCount = executeTestGroup(failPaths, artefactType, reader, listener)
        val failGroupCount = failPaths.size

        if (passErrorCount > 0 || failErrorCount != failPaths.size)
            println (String.format(
                ">>>>>>> %d files failed from %d in pass group; %d files passed from %d in fail group <<<<<<<",
                passErrorCount, passGroupCount, failGroupCount - failErrorCount, failGroupCount
            ))
    }

    // --------------------------- Implementation ------------------------------
    @kotlin.Throws(IOException::class)
    private fun executeTestGroup(paths: MutableList<String>, artefactType: String, reader: SyntaxReader<*, *>, listener: ParseTreeListener): Int {
        var errorCount = 0
        for (pathName in paths) {
            javaClass.getResourceAsStream("/$pathName").use { stream ->
                reader.read(CharStreams.fromStream(stream, Charsets.UTF_8), artefactType, 0, listener)
                // report results
                if (reader.errors.hasErrors()) {
                    errorCount++
                    println("ERRORS: ----------------- $pathName ----------------")
                    println(reader.errors.errors()[0].qualifiedMessage()) // first error only
                    println()
                }
                if (reader.errors.hasWarnings()) {
                    println("WARNINGS:  ----------------- $pathName ----------------");
                    println(reader.errors.warnings()[0].qualifiedMessage()); // first error only
                    println();
                }
            }
        }
        return errorCount
    }
}