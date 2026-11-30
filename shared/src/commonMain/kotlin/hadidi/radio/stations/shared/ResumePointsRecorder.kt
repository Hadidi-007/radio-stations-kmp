package hadidi.radio.stations.shared

import hadidi.radio.stations.core.domain.usecase.RecordResumePointsUseCase
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Saves where replays are left for as long as the process lives. It is tied to the application, not to a screen:
 * on Android, a replay keeps playing (and must keep being recorded) after the activity is destroyed.
 */
internal class ResumePointsRecorder(
    private val recordResumePointsUseCase: RecordResumePointsUseCase,
    dispatcher: CoroutineDispatcher,
) {

    private val scope = CoroutineScope(SupervisorJob() + dispatcher)

    private var recording: Job? = null

    /** Idempotent: a second call while recording does not start a second collector. */
    fun start() {
        if (recording?.isActive == true) return
        recording = scope.launch { recordResumePointsUseCase() }
    }
}
