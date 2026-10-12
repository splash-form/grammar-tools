package org.splashform.grammarUtils.compilerUtils

import kotlin.test.Test
import kotlin.test.assertEquals

/** Minimal concrete [BuildManager] to exercise the generic lifecycle. */
private class TestBuildManager : BuildManager<String>() {

    val built: MutableList<String> = mutableListOf()

    override fun buildArtefact(artefact: String) {
        built.add(artefact)
    }

    override fun doSetupBuild(args: Any) {
        artefactCount = args as Int
    }

    override fun doBuildAll() {
        buildArtefact("artefact")
    }

    override fun consoleStartProgressMessage(): String = "starting"
    override fun consoleFinishProgressMessage(): String = "finished"
    override fun consoleInterruptedMessage(): String = "interrupted"
}

class BuildManagerTest {

    @Test
    fun testBuildAllRunsThroughLifecycle() {
        val manager = TestBuildManager()
        manager.setupBuild(1)
        manager.buildAll()
        assertEquals(listOf("artefact"), manager.built)
        assertEquals(BuildManager.ExecutionState.INITIAL, manager.executionState)
    }
}
