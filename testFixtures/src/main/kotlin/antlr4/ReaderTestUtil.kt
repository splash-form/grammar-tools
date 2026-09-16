package org.splashform.antlr4

import org.antlr.v4.kotlinruntime.CharStreams
import org.antlr.v4.kotlinruntime.tree.ParseTreeListener
import org.splashform.elParser.common.SyntaxReader
import java.io.IOException
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths
import kotlin.io.path.name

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
        val classLoader = sourceModuleClass.classLoader

        val passPaths = findResourceFiles(classLoader, "$artefactType/pass", fileExt)
        val passErrorCount = executeTestGroup(passPaths, artefactType, reader, listener)
        val passGroupCount = passPaths.size

        // run failing tests;
        // TODO: many of these tests will pass pure parsing, until we implement validation passes.
        //       Most of this should be in Splash tools.
        val failPaths = findResourceFiles(classLoader, "$artefactType/fail", fileExt)
        val failErrorCount = executeTestGroup(failPaths, artefactType, reader, listener)
        val failGroupCount = failPaths.size

        if (passErrorCount > 0 || failErrorCount != failPaths.size)
            println (String.format(
                ">>>>>>> %d files failed from %d in pass group; %d files passed from %d in fail group <<<<<<<",
                passErrorCount, passGroupCount, failGroupCount - failErrorCount, failGroupCount
            ))
    }

    // --------------------------- Implementation ------------------------------

    /**
     * Find all files with the given extension under a resource directory on the caller's
     * classpath, recursing into subdirectories. Test resources are always exploded on disk
     * (never packaged into a jar) when running via Gradle or the IDE, so a plain filesystem
     * walk from the resolved resource directory is all that's needed here.
     */
    private fun findResourceFiles(classLoader: ClassLoader, resourceDir: String, fileExt: String): List<Path> {
        val url = classLoader.getResource(resourceDir) ?: return emptyList()
        val root = Paths.get(url.toURI())
        return Files.walk(root).use { paths ->
            paths.filter { Files.isRegularFile(it) && it.toString().endsWith(".$fileExt") }.toList()
        }
    }

    @kotlin.Throws(IOException::class)
    private fun executeTestGroup(paths: List<Path>, artefactType: String, reader: SyntaxReader<*, *>, listener: ParseTreeListener): Int {
        var errorCount = 0
        for (path in paths) {
            // Decoding as UTF-8 turns a UTF-8 BOM (EF BB BF) into a leading U+FEFF character;
            // strip it so it doesn't get fed to the lexer as the first input character.
            val text = String(Files.readAllBytes(path), Charsets.UTF_8).removePrefix("﻿")
            reader.read(CharStreams.fromString(text, path.toString()), artefactType, 0, listener)
            // report results
            if (reader.errors.hasErrors()) {
                errorCount++
                println("ERRORS: ----------------- ${path.subpath(path.count()-5, path.count())} ----------------")
                println(reader.errors.errors()[0].qualifiedMessage()) // first error only
                println()
            }
            if (reader.errors.hasWarnings()) {
                println("WARNINGS:  ----------------- ${path.subpath(path.count()-5, path.count())} ----------------");
                println(reader.errors.warnings()[0].qualifiedMessage()); // first error only
                println();
            }
        }
        return errorCount
    }
}
