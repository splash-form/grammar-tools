package org.splashform.elParser.testutil

import org.antlr.v4.kotlinruntime.CharStreams
import org.antlr.v4.kotlinruntime.tree.ParseTreeListener
import org.splashform.elParser.common.SyntaxReader
import java.io.IOException
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths

/**
 * Test-only helper for elParser's own reader tests. Not shared outside this module —
 * bmm-tools/testFixtures has an equivalent copy used by bmmParser's tests.
 */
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
            Files.newInputStream(path).use { stream ->
                reader.read(CharStreams.fromStream(stream, Charsets.UTF_8), artefactType, 0, listener)
                // report results
                if (reader.errors.hasErrors()) {
                    errorCount++
                    println("ERRORS: ----------------- $path ----------------")
                    println(reader.errors.errors()[0].qualifiedMessage()) // first error only
                    println()
                }
                if (reader.errors.hasWarnings()) {
                    println("WARNINGS:  ----------------- $path ----------------");
                    println(reader.errors.warnings()[0].qualifiedMessage()); // first error only
                    println();
                }
            }
        }
        return errorCount
    }
}
