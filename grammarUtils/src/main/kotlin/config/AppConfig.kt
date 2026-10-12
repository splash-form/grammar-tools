package org.splashform.grammarUtils.config

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.intOrNull
import java.io.File

/**
 * Thrown for any config-access failure: an unknown path, a path whose leaf has the
 * wrong shape for the accessor that was called (e.g. asking for a String where the
 * config holds a Map), or a path with more than the two `/group/item` levels
 * [AppConfig] supports.
 */
class ConfigException(message: String) : RuntimeException(message)

/**
 * Read-only, two-level (`/group/item`) JSON app-config reader.
 *
 * Leaf values are limited to String/Boolean/Int primitives, or an Array/Map of one of
 * those primitive types — anything else present in the source JSON is simply never
 * read through a typed accessor (though [hasPath] still sees it, and a group/item
 * structured any other way will fail with [ConfigException] if a typed accessor is
 * called on it).
 *
 * Well-known paths are expected to be declared as constants in a separate,
 * application-specific class — this class only knows about raw path strings.
 */
class AppConfig private constructor() {

    private lateinit var root: JsonObject

    // ------------ Presence check ------------

    fun hasPath(path: String): Boolean = resolveOrNull(path) != null

    // ------------ String ------------

    fun getString(path: String): String = requireString(path, primitiveAt(path))

    fun getStringOrNull(path: String): String? =
        resolveOrNull(path)?.let { it -> requireString(path, primitiveOrThrow(path, it)) }

    fun getStringOrDefault(path: String, default: String): String =
        getStringOrNull(path) ?: default

    // ------------ Boolean ------------

    fun getBoolean(path: String): Boolean = requireBoolean(path, primitiveAt(path))

    fun getBooleanOrNull(path: String): Boolean? =
        resolveOrNull(path)?.let { it -> requireBoolean(path, primitiveOrThrow(path, it)) }

    fun getBooleanOrDefault(path: String, default: Boolean): Boolean =
        getBooleanOrNull(path) ?: default

    // ------------ Int ------------

    fun getInt(path: String): Int = requireInt(path, primitiveAt(path))

    fun getIntOrNull(path: String): Int? =
        resolveOrNull(path)?.let { it -> requireInt(path, primitiveOrThrow(path, it)) }

    fun getIntOrDefault(path: String, default: Int): Int =
        getIntOrNull(path) ?: default

    // ------------ Arrays of primitives ------------

    fun getStringList(path: String): List<String> =
        arrayAt(path).map { it -> requireString(path, primitiveOrThrow(path, it)) }

    fun getIntList(path: String): List<Int> =
        arrayAt(path).map { it -> requireInt(path, primitiveOrThrow(path, it)) }

    fun getBooleanList(path: String): List<Boolean> =
        arrayAt(path).map { it -> requireBoolean(path, primitiveOrThrow(path, it)) }

    // ------------ Maps of primitives ------------

    fun getStringMap(path: String): Map<String, String> =
        objectAt(path).mapValues { it -> requireString(path, primitiveOrThrow(path, it.value)) }

    fun getIntMap(path: String): Map<String, Int> =
        objectAt(path).mapValues { it -> requireInt(path, primitiveOrThrow(path, it.value)) }

    fun getBooleanMap(path: String): Map<String, Boolean> =
        objectAt(path).mapValues { it -> requireBoolean(path, primitiveOrThrow(path, it.value)) }

    // ------------ Path resolution ------------

    private fun resolveOrNull(path: String): JsonElement? {
        val segments = path.trim('/').split("/").filter { it -> it.isNotEmpty() }
        if (segments.isEmpty() || segments.size > 2) {
            throw ConfigException("Path '$path' must have one or two segments (/group/item)")
        }
        var current: JsonElement = root
        for (segment in segments) {
            val obj = current as? JsonObject ?: return null
            current = obj[segment] ?: return null
        }
        return current
    }

    private fun requireAt(path: String): JsonElement =
        resolveOrNull(path) ?: throw ConfigException("No config value at path '$path'")

    private fun primitiveAt(path: String): JsonPrimitive = primitiveOrThrow(path, requireAt(path))

    private fun primitiveOrThrow(path: String, element: JsonElement): JsonPrimitive =
        element as? JsonPrimitive ?: throw ConfigException("Value at '$path' is not a primitive: $element")

    private fun arrayAt(path: String): JsonArray =
        requireAt(path) as? JsonArray ?: throw ConfigException("Value at '$path' is not an Array")

    private fun objectAt(path: String): JsonObject =
        requireAt(path) as? JsonObject ?: throw ConfigException("Value at '$path' is not a Map")

    private fun requireString(path: String, primitive: JsonPrimitive): String {
        if (!primitive.isString) throw ConfigException("Value at '$path' is not a String: $primitive")
        return primitive.content
    }

    private fun requireBoolean(path: String, primitive: JsonPrimitive): Boolean {
        if (primitive.isString) throw ConfigException("Value at '$path' is not a Boolean: $primitive")
        return primitive.booleanOrNull ?: throw ConfigException("Value at '$path' is not a Boolean: $primitive")
    }

    private fun requireInt(path: String, primitive: JsonPrimitive): Int {
        if (primitive.isString) throw ConfigException("Value at '$path' is not an Integer: $primitive")
        return primitive.intOrNull ?: throw ConfigException("Value at '$path' is not an Integer: $primitive")
    }

    companion object {
        fun fromJson(text: String): AppConfig {
            val config = AppConfig()
            val parsed = Json.parseToJsonElement(text)
            config.root = parsed as? JsonObject
                ?: throw ConfigException("Config root must be a JSON object")
            return config
        }

        fun fromFile(file: File): AppConfig = fromJson(file.readText())
    }
}
