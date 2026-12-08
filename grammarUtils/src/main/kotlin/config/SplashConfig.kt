package org.splashform.grammarUtils.config

import java.io.File
import java.io.IOException
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject

/**
 * The config file of all the SPLASH tools (the SPLASH WorkBench, the command-line tools):
 * `~/.config/splash/splash-wb.cfg.json` ([DEFAULT_FILE]). Its layout, by member:
 *
 * * shared settings at the top level: [LOGGING_LEVEL], [REFERENCE_MODELS] (the BMM repositories,
 *   by name) and [CURRENT_REFERENCE_MODEL], [TERMINOLOGY] and [UNITS] (the directories of the
 *   terminology and units repositories), [LIBRARIES] (the archetype libraries: [LOCATIONS], by name,
 *   and [CURRENT_LIBRARY_NAME]), [LANGUAGE], [ID_CODING];
 * * [ARCHETYPE_TOOLS]: the settings of the archetype tools (`compiler`, `export`, `kg`,
 *   `author_info`, ...);
 * * a section per kind of window of the SPLASH WorkBench: [MODELS] (`windows`,
 *   `publishing_profiles`), [LIBRARY_WINDOWS] (`windows`, `outputs`), [HOME].
 *
 * It replaces the config files of earlier versions, `bmmwb.cfg.json` ([LEGACY_BMM_FILE]) and
 * `awb.cfg.json` ([LEGACY_AWB_FILE]): while there is no [DEFAULT_FILE], their contents are read
 * instead ([rootOf]), and [migrateIfNeeded] writes it from them.
 */
object SplashConfig {

    /** The directory of the config files of the SPLASH tools: `~/.config/splash`. */
    val CONFIG_DIR: File = File(System.getProperty("user.home"), ".config${File.separator}splash")

    val DEFAULT_FILE: File = File(CONFIG_DIR, "splash-wb.cfg.json")

    /** The config file of the BMM tools of earlier versions. */
    val LEGACY_BMM_FILE: File = File(CONFIG_DIR, "bmmwb.cfg.json")

    /** The config file of the archetype tools of earlier versions. */
    val LEGACY_AWB_FILE: File = File(CONFIG_DIR, "awb.cfg.json")

    const val LOGGING_LEVEL: String = "logging-level"
    const val REFERENCE_MODELS: String = "reference_models"
    const val CURRENT_REFERENCE_MODEL: String = "current_reference_model"
    const val TERMINOLOGY: String = "terminology"
    const val UNITS: String = "units"
    const val LIBRARIES: String = "libraries"
    const val LOCATIONS: String = "locations"
    const val CURRENT_LIBRARY_NAME: String = "current_library_name"
    const val LANGUAGE: String = "language"
    const val ID_CODING: String = "display_id_coding"
    const val ARCHETYPE_TOOLS: String = "archetype_tools"
    const val MODELS: String = "models"
    const val LIBRARY_WINDOWS: String = "library_windows"
    const val HOME: String = "home"
    const val WINDOWS: String = "windows"
    const val PUBLISHING_PROFILES: String = "publishing_profiles"
    const val OUTPUTS: String = "outputs"

    /** The members of the legacy BMM config file that move into [MODELS]. */
    private val LEGACY_BMM_MODELS_MEMBERS: List<String> = listOf(WINDOWS, PUBLISHING_PROFILES)

    /** The members of the legacy archetype config file kept at the top level ([LIBRARIES] from its `repository`). */
    private val LEGACY_AWB_TOP_MEMBERS: List<String> = listOf(LOGGING_LEVEL, ID_CODING)

    /** The members of the legacy archetype config file that move into [LIBRARY_WINDOWS]. */
    private val LEGACY_AWB_WINDOWS_MEMBERS: List<String> = listOf(WINDOWS, OUTPUTS)

    private const val LEGACY_REPOSITORY: String = "repository"

    // ---- Reading ----

    /**
     * The root object of the config [file]: its contents; or, if it is the [DEFAULT_FILE] and
     * there is none yet, those of the legacy files ([migrated]). An empty object if there is
     * nothing to read. Throws if a file cannot be read or is not a JSON object.
     */
    fun rootOf(file: File): JsonObject =
        when {
            file.isFile -> parse(file)
            file.absoluteFile == DEFAULT_FILE.absoluteFile -> migrated(legacyRoot(LEGACY_BMM_FILE), legacyRoot(LEGACY_AWB_FILE))
            else -> JsonObject(emptyMap())
        }

    /** The root object of [file]; throws if it cannot be read or is not a JSON object. */
    fun parse(file: File): JsonObject =
        json.parseToJsonElement(file.readText()) as? JsonObject ?: throw SerializationException("${file.path}: the root is not a JSON object")

    // ---- Migration ----

    /**
     * The config of the legacy config files' roots [bmm] (`bmmwb.cfg.json`) and [awb]
     * (`awb.cfg.json`), either null if there is none, in the layout of [SplashConfig]: the
     * members of [bmm] at the top level but its windows and publishing profiles (into [MODELS]);
     * the archetype libraries of [awb] (its `repository`) as [LIBRARIES], its logging level (if
     * [bmm] has none) and Id-coding at the top level, its windows and outputs into
     * [LIBRARY_WINDOWS], and the rest (the settings of the command-line tool, but its obsolete
     * `reference_models`) into [ARCHETYPE_TOOLS].
     */
    fun migrated(bmm: JsonObject?, awb: JsonObject?): JsonObject {
        val members = linkedMapOf<String, JsonElement>()
        bmm?.filterKeys { it -> it !in LEGACY_BMM_MODELS_MEMBERS }?.let { it -> members.putAll(it) }
        bmm?.filterKeys { it -> it in LEGACY_BMM_MODELS_MEMBERS }?.takeIf { it -> it.isNotEmpty() }?.let { it -> members[MODELS] = JsonObject(it) }
        if (awb != null) {
            awb[LEGACY_REPOSITORY]?.let { it -> members[LIBRARIES] = it }
            LEGACY_AWB_TOP_MEMBERS.forEach { key -> awb[key]?.let { it -> members.putIfAbsent(key, it) } }
            awb.filterKeys { it -> it in LEGACY_AWB_WINDOWS_MEMBERS }.takeIf { it -> it.isNotEmpty() }?.let { it -> members[LIBRARY_WINDOWS] = JsonObject(it) }
            val tools = awb.filterKeys { it -> it != LEGACY_REPOSITORY && it != REFERENCE_MODELS && it !in LEGACY_AWB_TOP_MEMBERS && it !in LEGACY_AWB_WINDOWS_MEMBERS }
            if (tools.isNotEmpty())
                members[ARCHETYPE_TOOLS] = JsonObject(tools)
        }
        return JsonObject(members)
    }

    /**
     * If there is no config [file] (the [DEFAULT_FILE] by default) but there are legacy config
     * files ([legacyBmm], [legacyAwb]), write it from them ([migrated]), leaving them as they
     * are. Returns what was done, or why it could not be (e.g. for the log); null if nothing was
     * to be done.
     */
    fun migrateIfNeeded(file: File = DEFAULT_FILE, legacyBmm: File = LEGACY_BMM_FILE, legacyAwb: File = LEGACY_AWB_FILE): String? {
        if (file.exists() || (!legacyBmm.isFile && !legacyAwb.isFile))
            return null
        return try {
            val root = migrated(legacyRoot(legacyBmm), legacyRoot(legacyAwb))
            file.absoluteFile.parentFile?.mkdirs()
            val temporary = File(file.absoluteFile.parentFile, "${file.name}.tmp")
            temporary.writeText(prettyJson.encodeToString(JsonElement.serializer(), root) + "\n")
            Files.move(temporary.toPath(), file.toPath(), StandardCopyOption.ATOMIC_MOVE)
            "The config file ${file.path} was made from ${listOf(legacyBmm, legacyAwb).filter { it -> it.isFile }.joinToString(" and ") { it -> it.path }}, which are no longer used"
        } catch (e: SerializationException) {
            "The config file ${file.path} could not be made from the earlier config files: ${e.message}"
        } catch (e: IOException) {
            "The config file ${file.path} could not be made from the earlier config files: ${e.message}"
        }
    }

    /** The root of the legacy config [file]; null if there is none. */
    private fun legacyRoot(file: File): JsonObject? = if (file.isFile) parse(file) else null

    @OptIn(ExperimentalSerializationApi::class)
    private val json: Json = Json { isLenient = true }

    @OptIn(ExperimentalSerializationApi::class)
    private val prettyJson: Json = Json {
        isLenient = true
        prettyPrint = true
        prettyPrintIndent = "  "
    }
}
