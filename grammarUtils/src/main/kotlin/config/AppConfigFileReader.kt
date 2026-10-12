package org.splashform.grammarUtils.config

import kotlinx.serialization.encodeToString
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
 * [AppConfigFileReader] supports.
 */
class ConfigException(message: String) : RuntimeException(message)

/**
 * Two-level (`/group/item`) JSON app-config reader/writer.
 *
 * Leaf values are limited to String/Boolean/Int primitives, or an Array/Map of one of
 * those primitive types — anything else present in the source JSON is simply never
 * read through a typed accessor (though [hasPath] still sees it, and a group/item
 * structured any other way will fail with [ConfigException] if a typed accessor is
 * called on it). The `put*` mutators create the enclosing group on demand, so a config
 * can be built up from [empty] rather than only loaded from existing JSON.
 *
 * Well-known paths are expected to be declared as constants in a separate,
 * application-specific class — this class only knows about raw path strings.
 */
class AppConfigFileReader private constructor() {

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

    // ------------ Scalar mutators ------------

    fun putString(path: String, value: String) = setAt(path, JsonPrimitive(value))

    fun putBoolean(path: String, value: Boolean) = setAt(path, JsonPrimitive(value))

    fun putInt(path: String, value: Int) = setAt(path, JsonPrimitive(value))

    // ------------ Array mutators ------------

    fun putStringList(path: String, value: List<String>) =
        setAt(path, JsonArray(value.map { it -> JsonPrimitive(it) }))

    fun putIntList(path: String, value: List<Int>) =
        setAt(path, JsonArray(value.map { it -> JsonPrimitive(it) }))

    fun putBooleanList(path: String, value: List<Boolean>) =
        setAt(path, JsonArray(value.map { it -> JsonPrimitive(it) }))

    // ------------ Map mutators ------------

    fun putStringMap(path: String, value: Map<String, String>) =
        setAt(path, JsonObject(value.mapValues { it -> JsonPrimitive(it.value) }))

    fun putIntMap(path: String, value: Map<String, Int>) =
        setAt(path, JsonObject(value.mapValues { it -> JsonPrimitive(it.value) }))

    fun putBooleanMap(path: String, value: Map<String, Boolean>) =
        setAt(path, JsonObject(value.mapValues { it -> JsonPrimitive(it.value) }))

    // ------------ Removal ------------

    /**
     * Remove the value at [path], if present. A no-op if [path] (or its enclosing group)
     * doesn't already exist; removing the last item from a group leaves an empty group
     * object behind rather than removing the group itself.
     */
    fun forgetPath(path: String) {
        val segments = path.trim('/').split("/").filter { it -> it.isNotEmpty() }
        if (segments.isEmpty() || segments.size > 2) {
            throw ConfigException("Path '$path' must have one or two segments (/group/item)")
        }
        root = if (segments.size == 1) {
            JsonObject(root.toMutableMap().also { it -> it.remove(segments[0]) })
        } else {
            val groupName = segments[0]
            val itemName = segments[1]
            val group = root[groupName] as? JsonObject ?: return
            val updatedGroup = JsonObject(group.toMutableMap().also { it -> it.remove(itemName) })
            JsonObject(root.toMutableMap().also { it -> it[groupName] = updatedGroup })
        }
    }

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

    /**
     * Set the leaf value at [path], creating the enclosing group if it doesn't exist yet.
     * [root] is immutable ([JsonObject] has no in-place mutators), so each call rebuilds the
     * (small, two-level-deep) object tree from [path]'s segments up to [root] and reassigns it.
     */
    private fun setAt(path: String, value: JsonElement) {
        val segments = path.trim('/').split("/").filter { it -> it.isNotEmpty() }
        if (segments.isEmpty() || segments.size > 2) {
            throw ConfigException("Path '$path' must have one or two segments (/group/item)")
        }
        root = if (segments.size == 1) {
            JsonObject(root.toMutableMap().also { it -> it[segments[0]] = value })
        } else {
            val groupName = segments[0]
            val itemName = segments[1]
            val existingGroup = root[groupName]
            val group = when (existingGroup) {
                null -> JsonObject(emptyMap())
                is JsonObject -> existingGroup
                else -> throw ConfigException(
                    "Value at '/$groupName' is not a Map, cannot set item '$itemName' on it"
                )
            }
            val updatedGroup = JsonObject(group.toMutableMap().also { it -> it[itemName] = value })
            JsonObject(root.toMutableMap().also { it -> it[groupName] = updatedGroup })
        }
    }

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


    // ------------ Serialization ------------

    fun toJson(prettyPrint: Boolean = true): String {
        val json = if (prettyPrint) prettyJson else Json
        return json.encodeToString(root)
    }

    fun toFile(file: File, prettyPrint: Boolean = true) = file.writeText(toJson(prettyPrint))

    companion object {
        private val prettyJson = Json { prettyPrint = true }

        fun empty(): AppConfigFileReader {
            val config = AppConfigFileReader()
            config.root = JsonObject(emptyMap())
            return config
        }

        fun fromJson(text: String): AppConfigFileReader {
            val config = AppConfigFileReader()
            val parsed = Json.parseToJsonElement(text)
            config.root = parsed as? JsonObject
                ?: throw ConfigException("Config root must be a JSON object")
            return config
        }

        fun fromFile(file: File): AppConfigFileReader = fromJson(file.readText())
    }
}
