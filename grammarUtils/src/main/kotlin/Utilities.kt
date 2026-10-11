package org.splashform.grammarUtils

import kotlinx.datetime.*
import kotlinx.serialization.Serializable
import kotlinx.coroutines.*
import java.io.File

@Serializable
class Printer(val message: String) {
    fun printMessage() = runBlocking {
        val now: Instant = Clock.System.now()
        launch {
            delay(1000L)
            println(now.toString())
        }
        println(message)
    }
}

/**
 * compare list of strings with the list of names of directories (not full path,
 * just the name) in a given directory. If the lists have to be identical except
 * for order and case
 */
fun packagesMatchDirectories(subPkgList: List<String>, pkgDir: File): Boolean {
    val packageNames =
        subPkgList.map { it.lowercase() }

    val dirNames =
        pkgDir.listFiles()
            ?.filter { it.isDirectory }
            ?.map { it.name.lowercase() }
            ?: emptyList()

    return packageNames.size == dirNames.size &&
            packageNames.toSet() == dirNames.toSet()
}

/**
 * Obtain the filename and last N path elements, as a string, from a File object. The idea
 * is to only print say 4 levels of directory plus the filename, for files with very deep
 * paths. The function will work if the path has fewer than the specified N.
 */
fun File.shortPath(levels: Int = 4): String {
    val parts = this.normalize().invariantSeparatorsPath.split("/").filter { it.isNotEmpty() }
    val taken = parts.takeLast(levels + 1)
    val prefix = if (taken.size < parts.size) "…/" else ""
    return prefix + taken.joinToString("/")
}

/**
 * Exception handling helper functions
 */
fun Throwable.toClickableReport(): String {
    val top = stackTrace.firstOrNull()
        ?: return "${this::class.qualifiedName}: ${message.orEmpty()}"

    return buildString {
        appendLine("${this@toClickableReport::class.qualifiedName}: ${message.orEmpty()}")
        appendLine("\tat ${top.className}.${top.methodName}(${top.fileName}:${top.lineNumber})")
    }
}