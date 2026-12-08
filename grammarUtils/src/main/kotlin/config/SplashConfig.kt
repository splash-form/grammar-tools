package org.splashform.grammarUtils.config

import java.io.File
import java.io.IOException
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

/**
 * The config file of all the SPLASH tools (the SPLASH WorkBench, the command-line tools):
 * `~/.config/splash/splash-wb.cfg.json` ([DEFAULT_FILE]). Its layout, by member:
 *
 * * shared settings at the top level: [LOGGING_LEVEL], [REFERENCE_MODELS] (the BMM repositories,
 *   by name) and [CURRENT_REFERENCE_MODEL], [TERMINOLOGY] (the directories of the terminology and
 *   units repositories, the namespaces and URL templates: [Terminology]), [LIBRARIES] (the archetype libraries: [LOCATIONS], by name,
 *   and [CURRENT_LIBRARY_NAME]), [LANGUAGE], [ID_CODING];
 * * [ARCHETYPE_TOOLS]: the settings of the archetype tools (`compiler`, `export`, `kg`,
 *   `author_info`, ...);
 * * a section per kind of window of the SPLASH WorkBench: [MODELS] (`windows`,
 *   `publishing_profiles`), [LIBRARY_WINDOWS] (`windows`, `outputs`), [HOME], [KNOWLEDGE].
 *
 * All the keys of the file are defined here ([Window], [Publishing], [Outputs], [ArchetypeTools]
 * for those below the top level), and only here.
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

    const val LOGGING_LEVEL: String = "global_logging_level"
    const val REFERENCE_MODELS: String = "reference_models"
    const val CURRENT_REFERENCE_MODEL: String = "current_reference_model"
    const val TERMINOLOGY: String = "terminology"
    const val LIBRARIES: String = "archetype_libraries"
    const val LOCATIONS: String = "locations"
    const val CURRENT_LIBRARY_NAME: String = "current_library_name"
    const val LANGUAGE: String = "language"
    const val ID_CODING: String = "display_id_coding"
    const val ARCHETYPE_TOOLS: String = "archetype_tools"
    const val MODELS: String = "reference_model_settings"
    const val LIBRARY_WINDOWS: String = "archetype_library_settings"
    const val HOME: String = "home_window"
    const val WINDOWS: String = "windows"
    const val PUBLISHING_PROFILES: String = "publishing_profiles"
    const val OUTPUTS: String = "generation_settings"
    const val KNOWLEDGE: String = "knowledge"

    // ---- Members below the top level ----

    /**
     * The members of [TERMINOLOGY]: the directories of the terminology and units repositories, and
     * the terminology namespaces and URL templates of the archetype tools.
     */
    object Terminology {
        const val REPOSITORY: String = "repository"
        const val UNITS_REPOSITORY: String = "units_repository"
        const val NAMESPACES: String = "namespaces"
        const val URL_TEMPLATES: String = "url_templates"
    }

    /**
     * The members of a window kept in the config: an item of [WINDOWS] (in [MODELS] and
     * [LIBRARY_WINDOWS], and the single item of those of [KNOWLEDGE]), the resource it shows
     * ([REFERENCE_MODEL] or [LIBRARY]) or whether it is [OPEN] (a single window, whose placement is
     * kept while closed), and its placement; the single window [HOME] is such an item itself,
     * with [SHOW_ON_STARTUP] instead of [OPEN].
     */
    object Window {
        const val REFERENCE_MODEL: String = "reference_model"
        const val LIBRARY: String = "library"
        const val OPEN: String = "open"
        /** Whether the Home window is shown when the application starts (the opposite of its "Don't show again"). */
        const val SHOW_ON_STARTUP: String = "show_on_startup"
        const val X: String = "x"
        const val Y: String = "y"
        const val WIDTH: String = "width"
        const val HEIGHT: String = "height"
    }

    /** The members of [PUBLISHING_PROFILES] (in [MODELS]): the kinds of publishers, then the settings of a job. */
    object Publishing {
        const val ANTORA_PUBLISHER: String = "antora_publisher"
        const val IKM_PUBLISHER: String = "ikm_publisher"
        const val SOURCE: String = "source"
        const val OUTPUT: String = "output"
        const val NAV_GEN: String = "nav-gen"
        const val BMML_GEN: String = "bmml-gen"
        const val COMPILER_REPORTING_LEVEL: String = "compiler-reporting-level"
    }

    /** The members of [OUTPUTS] (in [LIBRARY_WINDOWS]): the outputs of the tools of the Library windows. */
    object Outputs {
        const val EXPORTS: String = "exports"
        const val EXPORT_CODING: String = "export_coding"
        const val REPORTS: String = "reports"
        const val KG_SIMPLE: String = "kg_simple"
        const val KG_IKM: String = "kg_ikm"
        const val KG_FORM: String = "kg_form"
        const val IKM_LANGUAGES: String = "ikm_languages"
        const val IKM_OPT_DEFINITIONS: String = "ikm_opt_definitions"
        const val SWT_RM_ATTRIBUTES: String = "swt_rm_attributes"
    }

    /** The settings of the archetype command-line tool (`awb`) in [ARCHETYPE_TOOLS], as JSON pointers from the root. */
    object ArchetypeTools {
        private const val ROOT: String = "/$ARCHETYPE_TOOLS"

        const val COMPILER_VALIDATION_STRICT: String = "$ROOT/compiler/validation_strict"
        const val COMPILER_COMPILER_QUIET: String = "$ROOT/compiler/compiler_quiet"
        const val COMPILER_RM_FLATTENING: String = "$ROOT/compiler/rm_flattening"
        const val COMPILER_TYPE_MARKING: String = "$ROOT/compiler/type_marking"
        const val COMPILER_EXPORT_TPLS_AS_OPTS: String = "$ROOT/compiler/export_tpls_as_opts"
        const val EXPORT_ADL2_CODING: String = "$ROOT/export/adl2_coding"
        const val KG_FORM: String = "$ROOT/kg/form"
        const val KG_IKM: String = "$ROOT/kg/ikm"
        const val KG_IKM_LANGUAGES: String = "$ROOT/kg/ikm_languages"
        const val KG_IKM_OPT_DEFINITIONS: String = "$ROOT/kg/ikm_opt_definitions"
        const val FILE_SYSTEM_AOM_PROFILE_USER_DIRECTORY: String = "$ROOT/file_system/aom_profile_user_directory"
        const val FILE_SYSTEM_TERMINOLOGY_DIRECTORY: String = "$ROOT/file_system/terminology_directory"
        const val FILE_SYSTEM_EXPORT_DIRECTORY: String = "$ROOT/file_system/export_directory"
        const val FILE_SYSTEM_HTML_EXPORT_DIRECTORY: String = "$ROOT/file_system/html_export_directory"
        const val AUTHOR_NAME: String = "$ROOT/author_info/name"
        const val AUTHOR_ORG: String = "$ROOT/author_info/org"
        const val AUTHOR_COPYRIGHT: String = "$ROOT/author_info/copyright"
        const val AUTHOR_LICENCE: String = "$ROOT/author_info/licence"
        const val ARCHETYPE_VIEW_LANGUAGE: String = "$ROOT/general/archetype_view_language"
        // in TERMINOLOGY, not ARCHETYPE_TOOLS
        const val NAMESPACES: String = "/$TERMINOLOGY/${Terminology.NAMESPACES}"
        const val TERMINOLOGY_URL_TEMPLATES: String = "/$TERMINOLOGY/${Terminology.URL_TEMPLATES}"

        /** The archetype libraries, and the current one (not in [ARCHETYPE_TOOLS]: shared with the SPLASH WorkBench). */
        const val LIBRARY_LOCATIONS: String = "/$LIBRARIES/$LOCATIONS"
        const val CURRENT_LIBRARY: String = "/$LIBRARIES/$CURRENT_LIBRARY_NAME"
    }

    /** The top level keys of earlier versions of the file (and of the legacy files), by their names now. */
    private val RENAMED_KEYS: Map<String, String> = mapOf(
        "logging-level" to LOGGING_LEVEL,
        "models" to MODELS,
        "libraries" to LIBRARIES,
        "library_windows" to LIBRARY_WINDOWS,
        "archetype_library_windows" to LIBRARY_WINDOWS,
        "home" to HOME
    )

    /** The members of [LIBRARY_WINDOWS] of earlier versions, by their names now. */
    private val RENAMED_LIBRARY_MEMBERS: Map<String, String> = mapOf("outputs" to OUTPUTS)

    /** The directory of the units repository in earlier versions (top level). */
    private const val LEGACY_UNITS: String = "units"

    /** Where the terminology namespaces and URL templates of the archetype tools were in [ARCHETYPE_TOOLS]. */
    private const val LEGACY_TOOLS_NAMESPACES: String = "namespaces"
    private const val LEGACY_TOOLS_GENERAL: String = "general"
    private const val LEGACY_TOOLS_TERMINOLOGY: String = "terminology"

    /** The logging level in the legacy files. */
    private const val LEGACY_LOGGING_LEVEL: String = "logging-level"

    /** The members of the legacy BMM config file that move into [MODELS]. */
    private val LEGACY_BMM_MODELS_MEMBERS: List<String> = listOf(WINDOWS, PUBLISHING_PROFILES)

    /** The members of the legacy archetype config file kept at the top level ([LIBRARIES] from its `repository`). */
    private val LEGACY_AWB_TOP_MEMBERS: List<String> = listOf(LEGACY_LOGGING_LEVEL, ID_CODING)

    /** The members of the legacy archetype config file that move into [LIBRARY_WINDOWS]. */
    private val LEGACY_AWB_WINDOWS_MEMBERS: List<String> = listOf(WINDOWS, "outputs")

    private const val LEGACY_REPOSITORY: String = "repository"

    // ---- Reading ----

    /**
     * The root object of the config [file]: its contents, with the keys of earlier versions
     * renamed ([upgraded]); or, if it is the [DEFAULT_FILE] and there is none yet, those of the
     * legacy files ([migrated]). An empty object if there is nothing to read. Throws if a file
     * cannot be read or is not a JSON object.
     */
    fun rootOf(file: File): JsonObject =
        when {
            file.isFile -> upgraded(parse(file))
            file.absoluteFile == DEFAULT_FILE.absoluteFile -> migrated(legacyRoot(LEGACY_BMM_FILE), legacyRoot(LEGACY_AWB_FILE))
            else -> JsonObject(emptyMap())
        }

    /** The root object of [file]; throws if it cannot be read or is not a JSON object. */
    fun parse(file: File): JsonObject =
        json.parseToJsonElement(file.readText()) as? JsonObject ?: throw SerializationException("${file.path}: the root is not a JSON object")

    // ---- Migration ----

    /**
     * [root] in the layout of the present version, if of an earlier one: its top level keys
     * renamed (e.g. `logging-level` to [LOGGING_LEVEL]), in place, unless the new name is there
     * too; the outputs of [LIBRARY_WINDOWS] as [OUTPUTS]; the Knowledge Resources window as the
     * single item of [KNOWLEDGE]'s [WINDOWS]; and [TERMINOLOGY] an object (see [Terminology]) with
     * the directory of the terminology repository (once [TERMINOLOGY] itself), that of the units
     * repository (once `units`), and the namespaces and URL templates of the archetype tools (once
     * in [ARCHETYPE_TOOLS], which is dropped if left empty). [root] itself if it is up to date.
     */
    fun upgraded(root: JsonObject): JsonObject {
        val renamed = linkedMapOf<String, JsonElement>()
        root.forEach { (key, value) -> renamed.putIfAbsent(RENAMED_KEYS[key]?.takeIf { it -> it !in root } ?: key, value) }
        val members = LinkedHashMap(renamed)
        (members[LIBRARY_WINDOWS] as? JsonObject)?.let { it -> members[LIBRARY_WINDOWS] = renamedMembers(it, RENAMED_LIBRARY_MEMBERS) }
        (members[KNOWLEDGE] as? JsonObject)?.takeIf { it -> WINDOWS !in it && it.isNotEmpty() }?.let { it ->
            members[KNOWLEDGE] = JsonObject(mapOf(WINDOWS to JsonArray(listOf(it))))
        }
        upgradeTerminology(members)
        return if (members == root) root else JsonObject(members)
    }

    /** [obj] with its members [renames] renamed, in place, unless the new name is there too. */
    private fun renamedMembers(obj: JsonObject, renames: Map<String, String>): JsonObject {
        if (obj.keys.none { it -> it in renames }) return obj
        val members = linkedMapOf<String, JsonElement>()
        obj.forEach { (key, value) -> members.putIfAbsent(renames[key]?.takeIf { it -> it !in obj } ?: key, value) }
        return JsonObject(members)
    }

    /** [value] without its member [name], if an object; null if nothing is left. */
    private fun withoutMember(value: JsonElement, name: String): JsonElement? =
        when (value) {
            is JsonObject -> value.filterKeys { it -> it != name }.takeIf { it -> it.isNotEmpty() }?.let { it -> JsonObject(it) }
            else -> value
        }

    /** Make [TERMINOLOGY] of [members] an object, as in [upgraded]. */
    private fun upgradeTerminology(members: LinkedHashMap<String, JsonElement>) {
        val terminology = members[TERMINOLOGY]
        val units = members[LEGACY_UNITS]
        val tools = members[ARCHETYPE_TOOLS] as? JsonObject
        val general = tools?.get(LEGACY_TOOLS_GENERAL) as? JsonObject
        val toolsTerminology = tools?.get(LEGACY_TOOLS_TERMINOLOGY) as? JsonObject
        val namespaces = tools?.get(LEGACY_TOOLS_NAMESPACES) ?: general?.get(LEGACY_TOOLS_NAMESPACES)
        val urlTemplates = toolsTerminology?.get(Terminology.URL_TEMPLATES)
        if (terminology !is JsonPrimitive && units == null && namespaces == null && urlTemplates == null)
            return
        val result = linkedMapOf<String, JsonElement>()
        (terminology as? JsonObject)?.let { it -> result.putAll(it) }
        (terminology as? JsonPrimitive)?.let { it -> result.putIfAbsent(Terminology.REPOSITORY, it) }
        (units as? JsonPrimitive)?.let { it -> result.putIfAbsent(Terminology.UNITS_REPOSITORY, it) }
        namespaces?.let { it -> result.putIfAbsent(Terminology.NAMESPACES, it) }
        urlTemplates?.let { it -> result.putIfAbsent(Terminology.URL_TEMPLATES, it) }
        // the terminology object where the first of what it gathers was
        val position = members.keys.indexOfFirst { it -> it == TERMINOLOGY || it == LEGACY_UNITS || (it == ARCHETYPE_TOOLS && (namespaces != null || urlTemplates != null)) }
        val remainingTools = tools?.let { it ->
            linkedMapOf<String, JsonElement>().also { rest ->
                it.forEach { (key, value) ->
                    when (key) {
                        LEGACY_TOOLS_NAMESPACES -> {}
                        LEGACY_TOOLS_GENERAL -> withoutMember(value, LEGACY_TOOLS_NAMESPACES)?.let { kept -> rest[key] = kept }
                        LEGACY_TOOLS_TERMINOLOGY -> withoutMember(value, Terminology.URL_TEMPLATES)?.let { kept -> rest[key] = kept }
                        else -> rest[key] = value
                    }
                }
            }
        }
        val entries = members.entries.map { it -> it.key to it.value }
        members.clear()
        entries.forEachIndexed { index, (key, value) ->
            if (index == position)
                members[TERMINOLOGY] = JsonObject(result)
            when (key) {
                TERMINOLOGY, LEGACY_UNITS -> {}
                ARCHETYPE_TOOLS -> when (remainingTools) {
                    null -> members[key] = value
                    else -> if (remainingTools.isNotEmpty()) members[key] = JsonObject(remainingTools)
                }
                else -> members[key] = value
            }
        }
        if (TERMINOLOGY !in members)
            members[TERMINOLOGY] = JsonObject(result)
    }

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
        return upgraded(JsonObject(members))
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
