package org.splashform.elParser.commonReader

import org.junit.jupiter.api.Test
import org.splashform.elParser.testutil.ReaderTestUtil
import org.splashform.elParser.cadlReader.Cadl2Reader
import org.splashform.elParser.elReader.ElReader
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.splashform.elParser.generated.Cadl2ParserBaseListener
import org.splashform.elParser.generated.ElParserBaseListener
import java.io.IOException

class CommonReaderTest {


    @Test
    @Throws(IOException::class)
    fun testAllCadl2() {
        val testRunner = ReaderTestUtil()
        testRunner.runTest(
            "cadl",
            "cadl2",
            Cadl2Reader(false, false),
            Cadl2ParserBaseListener(),
            this::class.java)
    }

    /**
     * Test BMM-based EL grammar
     * @throws IOException
     */
    @Test
    @Throws(IOException::class)
    fun testAllEl() {
        val testRunner = ReaderTestUtil()
        testRunner.runTest(
            "el",
            "el",
            ElReader(false, false),
            ElParserBaseListener(),
            this::class.java
        )
    }

    companion object {
        private val log: Logger? = LoggerFactory.getLogger(CommonReaderTest::class.java)
    }
}