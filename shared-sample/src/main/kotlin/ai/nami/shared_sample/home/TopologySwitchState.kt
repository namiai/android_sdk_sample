package ai.nami.shared_sample.home

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.setValue

/** Holds the independent inverted topology switches used by the demo. */
internal class TopologySwitchState(
    createDefaultZone: Boolean = false,
    createDefaultRoom: Boolean = false,
) {
    var shouldCreateDefaultZone: Boolean by mutableStateOf(createDefaultZone)
        private set
    var shouldCreateDefaultRoomForNewZone: Boolean by mutableStateOf(createDefaultRoom)
        private set

    /** Updates default-zone creation without changing the room choice. */
    fun setCreateDefaultZone(enabled: Boolean): Unit {
        shouldCreateDefaultZone = enabled
    }

    /** Updates default-room creation without changing the zone choice. */
    fun setCreateDefaultRoom(enabled: Boolean): Unit {
        shouldCreateDefaultRoomForNewZone = enabled
    }

    companion object {
        val Saver = listSaver<TopologySwitchState, Boolean>(
            save = { listOf(it.shouldCreateDefaultZone, it.shouldCreateDefaultRoomForNewZone) },
            restore = { TopologySwitchState(it[0], it[1]) },
        )
    }
}
