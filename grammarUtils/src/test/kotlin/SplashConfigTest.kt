import java.io.File
import kotlin.io.path.createTempDirectory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import org.splashform.grammarUtils.config.SplashConfig

/** Checks the reading of the config file of the SPLASH tools ([SplashConfig]). */
class SplashConfigTest {

    private val dir: File = createTempDirectory("splash-config").toFile()

    @Test
    fun theFileIsReadLeniently() {
        val file = File(dir, "splash-wb.cfg.json").apply { writeText("""{ "global_logging_level": warn, "reference_models": {} }""") }
        val root = SplashConfig.rootOf(file)
        assertEquals(listOf(SplashConfig.LOGGING_LEVEL, SplashConfig.REFERENCE_MODELS), root.keys.toList())
        assertEquals("warn", (root[SplashConfig.LOGGING_LEVEL] as JsonPrimitive).content)
    }

    @Test
    fun noFileIsEmptyAndANonObjectFails() {
        assertEquals(JsonObject(emptyMap()), SplashConfig.rootOf(File(dir, "none.cfg.json")))
        val file = File(dir, "array.cfg.json").apply { writeText("[]") }
        assertFailsWith<SerializationException> { SplashConfig.rootOf(file) }
    }
}
