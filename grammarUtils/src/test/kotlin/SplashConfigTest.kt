import java.io.File
import kotlin.io.path.createTempDirectory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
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
        assertEquals(JsonPrimitive("/t"), root[SplashConfig.TERMINOLOGY])
        assertEquals(JsonPrimitive("pt"), root[SplashConfig.LANGUAGE])
        assertEquals(JsonPrimitive("adl14"), root[SplashConfig.ID_CODING])
        assertEquals(setOf("windows", "publishing_profiles"), root[SplashConfig.MODELS]?.jsonObject?.keys)
        assertEquals(setOf("windows", "outputs"), root[SplashConfig.LIBRARY_WINDOWS]?.jsonObject?.keys)
        assertEquals(JsonPrimitive("/c"), root[SplashConfig.LIBRARIES]?.jsonObject?.get(SplashConfig.LOCATIONS)?.jsonObject?.get("ckm"))
        // the settings of the command-line tool, not its obsolete reference models
        assertEquals(setOf("compiler", "terminology"), root[SplashConfig.ARCHETYPE_TOOLS]?.jsonObject?.keys)
        // the legacy files are left as they are; nothing more to do once migrated
        assertEquals(awb, awbFile.readText())
        assertNull(SplashConfig.migrateIfNeeded(file, bmmFile, awbFile))
    }

    @Test
    fun nothingToMigrateWithoutLegacyFiles() {
        val file = File(dir, "none.cfg.json")
        assertNull(SplashConfig.migrateIfNeeded(file, File(dir, "a"), File(dir, "b")))
        assertEquals(JsonObject(emptyMap()), SplashConfig.rootOf(file))
    }
}
