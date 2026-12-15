package org.splashform.grammarUtils.config

import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class AppConfigFileReaderTest {

    private fun loadTestConfig(): AppConfigFileReader {
        val text = AppConfigFileReaderTest::class.java.getResourceAsStream("/app-config-test.json")
            ?.bufferedReader()?.readText()
            ?: throw IllegalStateException("Missing test resource app-config-test.json")
        return AppConfigFileReader.fromJson(text)
    }

    @Test
    fun testGetStringRetrievesLeafValue() {
        val config = loadTestConfig()
        assertEquals("hello world", config.getString("/groupA/item1"))
    }

    @Test
    fun testHasPathDetectsPresenceAndAbsence() {
        val config = loadTestConfig()
        assertTrue(config.hasPath("/groupA/item1"))
        assertFalse(config.hasPath("/groupA/doesNotExist"))
        assertFalse(config.hasPath("/noSuchGroup/item1"))
    }

    @Test
    fun testGetStringMapRetrievesWholeGroup() {
        val config = loadTestConfig()
        val namespaces = config.getStringMap("/namespaces")
        assertEquals(mapOf("bmm" to "org.splashform.bmm", "amm" to "org.splashform.amm"), namespaces)
    }

    @Test
    fun testGetBooleanAndGetIntRetrieveLeafValues() {
        val config = loadTestConfig()
        assertTrue(config.getBoolean("/groupA/item2"))
        assertEquals(42, config.getInt("/groupA/item3"))
    }

    @Test
    fun testGetStringListAndGetIntListRetrieveArrays() {
        val config = loadTestConfig()
        assertEquals(listOf("alpha", "beta", "gamma"), config.getStringList("/groupA/tags"))
        assertEquals(listOf(1, 2, 3), config.getIntList("/groupA/counts"))
    }

    @Test
    fun testGetStringThrowsOnUnknownPath() {
        val config = loadTestConfig()
        assertFailsWith<ConfigException> { config.getString("/groupA/doesNotExist") }
    }

    @Test
    fun testGetStringOrDefaultFallsBackWhenMissing() {
        val config = loadTestConfig()
        assertEquals("fallback", config.getStringOrDefault("/groupA/doesNotExist", "fallback"))
    }

    @Test
    fun testPutStringCreatesGroupAndIsReadableAfterward() {
        val config = loadTestConfig()
        assertFalse(config.hasPath("/groupB/item1"))
        config.putString("/groupB/item1", "new value")
        assertTrue(config.hasPath("/groupB/item1"))
        assertEquals("new value", config.getString("/groupB/item1"))
    }

    @Test
    fun testPutStringOverwritesExistingValueWithoutDisturbingSiblings() {
        val config = loadTestConfig()
        config.putString("/groupA/item1", "replaced")
        assertEquals("replaced", config.getString("/groupA/item1"))
        assertEquals(42, config.getInt("/groupA/item3"))
    }

    @Test
    fun testPutStringMapAtTopLevelGroup() {
        val config = loadTestConfig()
        config.putStringMap("/extras", mapOf("a" to "1", "b" to "2"))
        assertEquals(mapOf("a" to "1", "b" to "2"), config.getStringMap("/extras"))
    }

    @Test
    fun testPutIntListAndPutBoolean() {
        val config = loadTestConfig()
        config.putIntList("/groupA/counts", listOf(9, 8, 7))
        config.putBoolean("/groupA/item2", false)
        assertEquals(listOf(9, 8, 7), config.getIntList("/groupA/counts"))
        assertFalse(config.getBoolean("/groupA/item2"))
    }

    @Test
    fun testEmptyConfigCanBeBuiltUpFromScratch() {
        val config = AppConfigFileReader.empty()
        assertFalse(config.hasPath("/groupA/item1"))
        config.putString("/groupA/item1", "built from scratch")
        config.putBooleanMap("/groupA/flags", mapOf("x" to true, "y" to false))
        assertEquals("built from scratch", config.getString("/groupA/item1"))
        assertEquals(mapOf("x" to true, "y" to false), config.getBooleanMap("/groupA/flags"))
    }

    @Test
    fun testToJsonProducesParseableTextContainingPutValues() {
        val config = AppConfigFileReader.empty()
        config.putString("/groupA/item1", "round-trip value")

        val jsonText = config.toJson()
        assertTrue(jsonText.contains("round-trip value"))

        val reparsed = AppConfigFileReader.fromJson(jsonText)
        assertEquals("round-trip value", reparsed.getString("/groupA/item1"))
    }

    @Test
    fun testForgetPathRemovesItemWithoutDisturbingSiblings() {
        val config = loadTestConfig()
        assertTrue(config.hasPath("/groupA/item1"))
        config.forgetPath("/groupA/item1")
        assertFalse(config.hasPath("/groupA/item1"))
        assertEquals(42, config.getInt("/groupA/item3"))
    }

    @Test
    fun testForgetPathRemovesWholeTopLevelGroup() {
        val config = loadTestConfig()
        assertTrue(config.hasPath("/namespaces"))
        config.forgetPath("/namespaces")
        assertFalse(config.hasPath("/namespaces"))
    }

    @Test
    fun testForgetPathIsANoOpWhenPathDoesNotExist() {
        val config = loadTestConfig()
        config.forgetPath("/groupA/doesNotExist")
        config.forgetPath("/noSuchGroup/item1")
        assertEquals("hello world", config.getString("/groupA/item1"))
    }

    @Test
    fun testToFileWritesToDiskAndFromFileReadsItBack() {
        val config = loadTestConfig()
        config.putString("/groupA/item1", "written to disk")

        val tempFile = File.createTempFile("app-config-test", ".json")
        tempFile.deleteOnExit()
        config.toFile(tempFile)

        val reloaded = AppConfigFileReader.fromFile(tempFile)
        assertEquals("written to disk", reloaded.getString("/groupA/item1"))
        assertEquals(42, reloaded.getInt("/groupA/item3"))
        assertEquals(
            mapOf("bmm" to "org.splashform.bmm", "amm" to "org.splashform.amm"),
            reloaded.getStringMap("/namespaces")
        )
    }

    @Test
    fun pathsMayHaveMoreThanTwoSegments() {
        val config = AppConfigFileReader.fromJson("""{ "archetype_tools": { "kg": { "ikm": true, "form": "flat" } }, "top": "t" }""")
        assertTrue(config.getBoolean("/archetype_tools/kg/ikm"))
        assertEquals("flat", config.getStringOrDefault("/archetype_tools/kg/form", "differential"))
        assertEquals("differential", config.getStringOrDefault("/archetype_tools/export/form", "differential"))
        assertEquals("t", config.getString("/top"))

        config.putString("/archetype_tools/export/adl2_coding/x", "y")
        assertEquals("y", config.getString("/archetype_tools/export/adl2_coding/x"))
        assertTrue(config.getBoolean("/archetype_tools/kg/ikm"))
        config.forgetPath("/archetype_tools/kg/ikm")
        assertFalse(config.hasPath("/archetype_tools/kg/ikm"))
        assertEquals("flat", config.getString("/archetype_tools/kg/form"))
        // forgetting under a group that does not exist does nothing
        config.forgetPath("/no/such/group")
        // a group that is not a Map cannot hold a value
        assertFailsWith<ConfigException> { config.putString("/top/x", "y") }
        assertFailsWith<ConfigException> { config.getString("/") }
    }
}
