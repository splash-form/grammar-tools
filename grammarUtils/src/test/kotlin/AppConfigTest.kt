package org.splashform.grammarUtils.config

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class AppConfigTest {

    private fun loadTestConfig(): AppConfig {
        val text = AppConfigTest::class.java.getResourceAsStream("/app-config-test.json")
            ?.bufferedReader()?.readText()
            ?: throw IllegalStateException("Missing test resource app-config-test.json")
        return AppConfig.fromJson(text)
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
        val config = AppConfig.empty()
        assertFalse(config.hasPath("/groupA/item1"))
        config.putString("/groupA/item1", "built from scratch")
        config.putBooleanMap("/groupA/flags", mapOf("x" to true, "y" to false))
        assertEquals("built from scratch", config.getString("/groupA/item1"))
        assertEquals(mapOf("x" to true, "y" to false), config.getBooleanMap("/groupA/flags"))
    }
}
