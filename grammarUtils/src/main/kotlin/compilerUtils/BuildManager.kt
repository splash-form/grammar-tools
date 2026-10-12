package org.splashform.grammarUtils.compilerUtils

/**
 * Generic build manager. Descendants of this class are able to build some product, with a build
 * process that can report progress and be interrupted. Converted from the Eiffel `BUILD_MANAGER`.
 *
 * [T] is the type of artefact built by a single [buildArtefact] call. Build setup arguments are
 * not similarly generified (the task only asked for the artefact type to be a formal parameter):
 * [setupBuild] takes a plain `Any`, which [doSetupBuild] overrides must cast to whatever concrete
 * args type the subclass expects — the Kotlin analogue of Eiffel's covariant `like build_args_type`
 * redefinition.
 */
abstract class BuildManager<T> {

    enum class ExecutionState {
        INITIAL, IS_SETUP, BUILDING, INTERRUPTED, COMPLETED
    }

    // ------------ Access ------------

    var executionState: ExecutionState = ExecutionState.INITIAL
        private set

    /** Total number of artefacts to build; used to initialise progress counting. */
    var artefactCount: Int = 0
        protected set

    // ------------ Status ------------

    val isInterrupted: Boolean
        get() = executionState == ExecutionState.INTERRUPTED

    val isBuilding: Boolean
        get() = executionState == ExecutionState.BUILDING

    val isInInitialState: Boolean
        get() = executionState == ExecutionState.INITIAL

    // ------------ Notifications ------------

    private lateinit var consoleUpdateAgent: (String) -> Unit
    private lateinit var initialiseProgressAgent: (Int) -> Unit
    private lateinit var setProgressCurrentValAgent: (Int) -> Unit
    private lateinit var buildCompleteVisualUpdateAgent: () -> Unit
    private lateinit var stateChangeListener: () -> Unit

    fun setConsoleUpdateAgent(agent: (String) -> Unit) {
        consoleUpdateAgent = agent
    }

    fun setBuildCompleteVisualUpdateAgent(agent: () -> Unit) {
        buildCompleteVisualUpdateAgent = agent
    }

    /** Set agents that will be called during a build run. */
    fun setProgressAgents(initialiseAgent: (Int) -> Unit, setCurrentValAgent: (Int) -> Unit) {
        initialiseProgressAgent = initialiseAgent
        setProgressCurrentValAgent = setCurrentValAgent
    }

    fun setNewStateChangeListener(listener: () -> Unit) {
        stateChangeListener = listener
    }

    // ------------ Commands ------------

    /** Set up specific build parameters. */
    fun setupBuild(args: Any) {
        require(executionState == ExecutionState.INITIAL)
        if (validSetupArgs(args)) {
            doSetupBuild(args)
            changeStateTo(ExecutionState.IS_SETUP)
        }
    }

    /** Commence build process. */
    fun buildAll() {
        require(executionState.ordinal >= ExecutionState.IS_SETUP.ordinal)
        startProgress()
        changeStateTo(ExecutionState.BUILDING)
        doBuildAll()
        notifyBuildActivity()
        if (executionState != ExecutionState.INTERRUPTED) {
            finishProgress()
            changeStateTo(ExecutionState.COMPLETED)
            finaliseBuild()
        }
    }

    /** Resume an interrupted build process. */
    fun resumeBuild() {
        require(executionState == ExecutionState.INTERRUPTED)
        changeStateTo(ExecutionState.BUILDING)
        doBuildAll()
        notifyBuildActivity()
        if (executionState != ExecutionState.INTERRUPTED) {
            finishProgress()
            changeStateTo(ExecutionState.COMPLETED)
            finaliseBuild()
        }
    }

    /** Cancel building immediately. */
    fun interruptBuild() {
        require(executionState.ordinal > ExecutionState.IS_SETUP.ordinal)
        changeStateTo(ExecutionState.INTERRUPTED)
        callConsoleUpdateAgent(consoleInterruptedMessage())
    }

    /**
     * Called automatically after any successfully complete build run to perform any cleanup.
     * Can also be called manually if the build was interrupted and cleanup is still needed.
     */
    fun finaliseBuild() {
        require(executionState != ExecutionState.INITIAL)
        doFinaliseBuild()
        changeStateTo(ExecutionState.INITIAL)
    }

    /** Just build a single artefact, don't do anything else. */
    abstract fun buildArtefact(artefact: T)

    // ------------ Commands (subclass hooks) ------------

    protected abstract fun doSetupBuild(args: Any)

    protected open fun validSetupArgs(args: Any): Boolean = true

    protected abstract fun doBuildAll()

    protected open fun doFinaliseBuild() {}

    protected abstract fun consoleStartProgressMessage(): String

    protected abstract fun consoleFinishProgressMessage(): String

    protected abstract fun consoleInterruptedMessage(): String

    /** Generate any notifications to tell other parts of the system that building has occurred. */
    protected open fun notifyBuildActivity() {}

    // ------------ Implementation ------------

    protected fun changeStateTo(newState: ExecutionState) {
        executionState = newState
        notifyStateChangeListeners()
    }

    protected fun callConsoleUpdateAgent(message: String) {
        if (message.isNotEmpty() && ::consoleUpdateAgent.isInitialized) {
            consoleUpdateAgent(message)
        }
    }

    private fun notifyStateChangeListeners() {
        if (::stateChangeListener.isInitialized) {
            stateChangeListener()
        }
    }

    private var progressCount: Int = 0
    private var progressIncrement: Int = 0

    private fun startProgress() {
        require(artefactCount > 0)
        progressCount = 0
        if (::initialiseProgressAgent.isInitialized) {
            progressIncrement = Math.ceil(artefactCount * PROGRESS_INCREMENT_PERCENT / 100.0).toInt()
            initialiseProgressAgent(artefactCount)
        }
        callConsoleUpdateAgent(consoleStartProgressMessage())
    }

    protected fun updateProgress() {
        if (progressIncrement > 0) {
            progressCount++
            if (progressCount % progressIncrement == 0 && ::setProgressCurrentValAgent.isInitialized) {
                setProgressCurrentValAgent(progressCount)
            }
        }
    }

    private fun finishProgress() {
        if (::setProgressCurrentValAgent.isInitialized) {
            setProgressCurrentValAgent(0)
        }
        callConsoleUpdateAgent(consoleFinishProgressMessage())
        if (::buildCompleteVisualUpdateAgent.isInitialized) {
            buildCompleteVisualUpdateAgent()
        }
    }

    companion object {
        private const val PROGRESS_INCREMENT_PERCENT = 3
    }
}
