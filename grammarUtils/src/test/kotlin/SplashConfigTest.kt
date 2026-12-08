import java.io.File
import kotlin.io.path.createTempDirectory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import org.splashform.grammarUtils.config.SplashConfig

/** Checks the migration of the legacy config files into the config of the SPLASH tools ([SplashConfig]). */
class SplashConfigTest {

    private val dir: File = createTempDirectory("splash-config").toFile()

    private val bmm: String = """
        { "logging-level": "warn", "reference_models": { "openehr": "/o" }, "current_reference_model": "openehr",
          "terminology": "/t", "units": "/u", "language": "pt",
          "windows": [ { "reference_model": "openehr", "width": 10, "height": 20 } ],
          "publishing_profiles": { "antora_publisher": {} } }
    """

    private val awb: String = """
        { "logging-level": "debug", "repository": { "locations": { "ckm": "/c" }, "current_library_name": "ckm" },
          "reference_models": { "old": "/x" }, "windows": [ { "library": "ckm", "width": 1, "height": 2 } ],
          "outputs": { "exports": [] }, "display_id_coding": "adl14",
          "compiler": { "validation_strict": true }, "terminology": { "url_templates": {} } }
    """

    @Test
    fun theLegacyFilesAreMigrated() {
        val bmmFile = File(dir, "bmmwb.cfg.json").apply { writeText(bmm) }
        val awbFile = File(dir, "awb.cfg.json").apply { writeText(awb) }
        val file = File(dir, "splash-wb.cfg.json")
        val message = SplashConfig.migrateIfNeeded(file, bmmFile, awbFile)
        assertTrue(message != null && message.contains("was made from"), message)
        val root = SplashConfig.parse(file)
        assertEquals(JsonPrimitive("warn"), root[SplashConfig.LOGGING_LEVEL])
        assertEquals(JsonPrimitive("/o"), root[SplashConfig.REFERENCE_MODELS]?.jsonObject?.get("openehr"))
        val terminology = root[SplashConfig.TERMINOLOGY]?.jsonObject
        assertEquals(JsonPrimitive("/t"), terminology?.get(SplashConfig.Terminology.REPOSITORY))
        assertEquals(JsonPrimitive("/u"), terminology?.get(SplashConfig.Terminology.UNITS_REPOSITORY))
        assertTrue(terminology?.containsKey(SplashConfig.Terminology.URL_TEMPLATES) == true, terminology.toString())
        assertNull(root["units"])
        assertEquals(JsonPrimitive("pt"), root[SplashConfig.LANGUAGE])
        assertEquals(JsonPrimitive("adl14"), root[SplashConfig.ID_CODING])
        assertEquals(setOf("windows", "publishing_profiles"), root[SplashConfig.MODELS]?.jsonObject?.keys)
        assertEquals(setOf("windows", SplashConfig.OUTPUTS), root[SplashConfig.LIBRARY_WINDOWS]?.jsonObject?.keys)
        assertEquals(JsonPrimitive("/c"), root[SplashConfig.LIBRARIES]?.jsonObject?.get(SplashConfig.LOCATIONS)?.jsonObject?.get("ckm"))
        // the settings of the command-line tool, not its obsolete reference models
        assertEquals(setOf("compiler"), root[SplashConfig.ARCHETYPE_TOOLS]?.jsonObject?.keys)
        // the legacy files are left as they are; nothing more to do once migrated
        assertEquals(awb, awbFile.readText())
        assertNull(SplashConfig.migrateIfNeeded(file, bmmFile, awbFile))
    }

    @Test
    fun theKeysOfEarlierVersionsAreRenamed() {
        val file = File(dir, "old.cfg.json").apply { writeText("""{ "logging-level": "debug", "reference_models": {}, "models": { "windows": [] }, "libraries": {}, "library_windows": {} }""") }
        val root = SplashConfig.rootOf(file)
        assertEquals(listOf(SplashConfig.LOGGING_LEVEL, SplashConfig.REFERENCE_MODELS, SplashConfig.MODELS, SplashConfig.LIBRARIES, SplashConfig.LIBRARY_WINDOWS), root.keys.toList())
        assertEquals("global_logging_level", SplashConfig.LOGGING_LEVEL)
        assertEquals("reference_model_settings", SplashConfig.MODELS)
        assertEquals("archetype_libraries", SplashConfig.LIBRARIES)
        assertEquals("archetype_library_settings", SplashConfig.LIBRARY_WINDOWS)
    }

    @Test
    fun theLayoutOfEarlierVersionsIsUpgraded() {
        val file = File(dir, "v1.cfg.json").apply {
            writeText("""
                { "logging-level": "warn", "terminology": "/t", "units": "/u",
                  "archetype_library_windows": { "windows": [], "outputs": { "exports": [] } },
                  "archetype_tools": { "namespaces": { "oe": "org.openehr" }, "compiler": { "x": 1 } },
                  "home": { "open": true }, "knowledge": { "open": false, "x": 3, "width": 10, "height": 20 } }
            """)
        }
        val root = SplashConfig.rootOf(file)
        assertEquals(listOf(SplashConfig.LOGGING_LEVEL, SplashConfig.TERMINOLOGY, SplashConfig.LIBRARY_WINDOWS, SplashConfig.ARCHETYPE_TOOLS,
            SplashConfig.HOME, SplashConfig.KNOWLEDGE), root.keys.toList())
        val terminology = root[SplashConfig.TERMINOLOGY]!!.jsonObject
        assertEquals(listOf("repository", "units_repository", "namespaces"), terminology.keys.toList())
        assertEquals(setOf("compiler"), root[SplashConfig.ARCHETYPE_TOOLS]!!.jsonObject.keys)
        assertEquals(setOf("windows", "generation_settings"), root[SplashConfig.LIBRARY_WINDOWS]!!.jsonObject.keys)
        val knowledgeWindows = root[SplashConfig.KNOWLEDGE]!!.jsonObject[SplashConfig.WINDOWS]!!.jsonArray
        assertEquals(JsonPrimitive(3), knowledgeWindows.single().jsonObject["x"])
        // up to date: the same again
        assertEquals(root, SplashConfig.upgraded(root))
    }

    @Test
    fun nothingToMigrateWithoutLegacyFiles() {
        val file = File(dir, "none.cfg.json")
        assertNull(SplashConfig.migrateIfNeeded(file, File(dir, "a"), File(dir, "b")))
        assertEquals(JsonObject(emptyMap()), SplashConfig.rootOf(file))
    }
}
