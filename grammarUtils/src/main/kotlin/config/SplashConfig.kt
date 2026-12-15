package org.splashform.grammarUtils.config

import java.io.File
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject

/**
 * The config file of all the SPLASH tools (the SPLASH WorkBench, the command-line tools):
 * `~/.config/splash/splash-wb.cfg.json` ([DEFAULT_FILE]). Its layout, by member:
 *
 * * shared settings at the top level: [LOGGING_LEVEL], [REFERENCE_MODELS] (the BMM repositories,
 *   by name) and [CURRENT_REFERENCE_MODEL], [TERMINOLOGY] (the directory of the terminology
 *   repository, the namespaces and URL templates: [Terminology]), [LIBRARIES] (the archetype libraries: [LOCATIONS], by name,
 *   and [CURRENT_LIBRARY_NAME]), [LANGUAGE], [ID_CODING], [KG_ORG_ROOT_URI], [TIRS_IKM_ROOT_IRI];
 * * [ARCHETYPE_TOOLS]: the settings of the archetype tools (`compiler`, `export`, `kg`,
 *   `author_info`, ...);
 * * a section per kind of window of the SPLASH WorkBench: [MODELS] (`windows`,
 *   `publishing_profiles`), [LIBRARY_WINDOWS] (`windows`, [OUTPUTS], [LIBRARY_SETTINGS]), [HOME], [KNOWLEDGE] (the
 *   directory of the knowledge repository, and the Knowledge Resources window: [Knowledge]).
 *
 * All the keys of the file are defined here ([Terminology], [Knowledge], [Window], [Publishing], [Outputs], [LibrarySettings], [OptFilter], [ArchetypeTools]
 * for those below the top level), and only here.

 */
object SplashConfig {

    /** The directory of the config files of the SPLASH tools: `~/.config/splash`. */
    val CONFIG_DIR: File = File(System.getProperty("user.home"), ".config${File.separator}splash")

    val DEFAULT_FILE: File = File(CONFIG_DIR, "splash-wb.cfg.json")

    const val LOGGING_LEVEL: String = "global_logging_level"
    const val REFERENCE_MODELS: String = "reference_models"
    const val CURRENT_REFERENCE_MODEL: String = "current_reference_model"
    const val TERMINOLOGY: String = "terminology"
    const val LIBRARIES: String = "archetype_libraries"
    const val LOCATIONS: String = "locations"
    const val CURRENT_LIBRARY_NAME: String = "current_library_name"
    const val LANGUAGE: String = "language"
    const val ID_CODING: String = "display_id_coding"
    /**
     * The root URI of the organisation of the knowledge graphs (the IKM ontologies of the reference
     * models and of the archetype libraries), e.g. `http://kg.uid.regionstockholm.se`; the tools'
     * default if not set.
     */
    const val KG_ORG_ROOT_URI: String = "kg_org_root_uri"
    /**
     * The root IRI of the tool and base ontologies of the knowledge graphs, IKM and TIRS (their
     * namespaces `<root>/ikm/ont/` and `<root>/tirs/ont/`), e.g. `http://bki.skane.se`; the
     * tools' default if not set.
     */
    const val TIRS_IKM_ROOT_IRI: String = "tirs_ikm_root_iri"
    const val ARCHETYPE_TOOLS: String = "archetype_tools"
    const val MODELS: String = "reference_model_settings"
    const val LIBRARY_WINDOWS: String = "archetype_library_settings"
    const val HOME: String = "home_window"
    const val WINDOWS: String = "windows"
    const val PUBLISHING_PROFILES: String = "publishing_profiles"
    const val OUTPUTS: String = "generation_settings"
    /** In [LIBRARY_WINDOWS]: the settings of each library, by its name (key of [LOCATIONS]): [LibrarySettings]. */
    const val LIBRARY_SETTINGS: String = "library_settings"
    const val KNOWLEDGE: String = "knowledge"

    // ---- Members below the top level ----

    /**
     * The members of [TERMINOLOGY]: the directory of the terminology repository, and the terminology
     * namespaces and URL templates of the archetype tools.
     */
    object Terminology {
        const val REPOSITORY: String = "repository"
        const val NAMESPACES: String = "namespaces"
        const val URL_TEMPLATES: String = "url_templates"
    }

    /**
     * The members of [KNOWLEDGE]: the directory of the knowledge repository (its units in its
     * directory `units`), and the Knowledge Resources window (its [WINDOWS], see [Window]).
     */
    object Knowledge {
        const val REPOSITORY: String = "repository"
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
        const val TERMINOLOGY: String = "terminology"
        const val KNOWLEDGE: String = "knowledge"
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

    /** The members of the settings of a library (in [LIBRARY_SETTINGS]). */
    object LibrarySettings {
        /** The languages and terminologies the operational templates are reduced to: [OptFilter]. */
        const val OPT_FILTER: String = "opt_filter"
    }

    /** The members of [LibrarySettings.OPT_FILTER]: the languages and the term binding terminologies kept. */
    object OptFilter {
        const val LANGUAGES: String = "languages"
        const val TERMINOLOGIES: String = "terminologies"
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

    // ---- Reading ----

    /**
     * The root object of the config [file]: its contents; an empty object if there is no file.
     * Throws if it cannot be read or is not a JSON object.
     */
    fun rootOf(file: File): JsonObject = if (file.isFile) parse(file) else JsonObject(emptyMap())

    /** The root object of [file]; throws if it cannot be read or is not a JSON object. */
    fun parse(file: File): JsonObject =
        json.parseToJsonElement(file.readText()) as? JsonObject ?: throw SerializationException("${file.path}: the root is not a JSON object")

    @OptIn(ExperimentalSerializationApi::class)
    private val json: Json = Json { isLenient = true }
}
