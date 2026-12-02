package ai.nami.shared_sample.home

import com.google.common.truth.Truth.assertThat
import androidx.compose.runtime.saveable.SaverScope
import org.junit.Test

/** Verifies the home-screen topology controls remain independent across changes and restoration. */
class TopologySwitchStateTest {
    /** Changing default-zone creation preserves the current room choice. */
    @Test
    fun zoneChangesPreserveRoomChoices(): Unit {
        for (createDefaultRoom in listOf(false, true)) {
            val state = TopologySwitchState(createDefaultRoom = createDefaultRoom)
            state.setCreateDefaultZone(true)
            assertThat(state.shouldCreateDefaultRoomForNewZone).isEqualTo(createDefaultRoom)
            state.setCreateDefaultZone(false)
            assertThat(state.shouldCreateDefaultRoomForNewZone).isEqualTo(createDefaultRoom)
        }
    }

    /** Changing default-room creation preserves the current zone choice. */
    @Test
    fun roomChangesPreserveZoneChoices(): Unit {
        for (createDefaultZone in listOf(false, true)) {
            val state = TopologySwitchState(createDefaultZone = createDefaultZone)
            state.setCreateDefaultRoom(true)
            assertThat(state.shouldCreateDefaultZone).isEqualTo(createDefaultZone)
            state.setCreateDefaultRoom(false)
            assertThat(state.shouldCreateDefaultZone).isEqualTo(createDefaultZone)
        }
    }

    /** Saving and restoring preserves every independent topology combination. */
    @Test
    fun restoredChoicesPreserveAllCombinations(): Unit {
        for (createDefaultZone in listOf(false, true)) {
            for (createDefaultRoom in listOf(false, true)) {
                val state = TopologySwitchState(createDefaultZone, createDefaultRoom)
                val scope = object : SaverScope {
                    /** Allows the saver to retain its boolean values for the round trip. */
                    override fun canBeSaved(value: Any): Boolean = true
                }
                val saved = with(TopologySwitchState.Saver) { scope.save(state) }
                val restored = requireNotNull(TopologySwitchState.Saver.restore(requireNotNull(saved)))
                assertThat(restored.shouldCreateDefaultZone).isEqualTo(createDefaultZone)
                assertThat(restored.shouldCreateDefaultRoomForNewZone)
                    .isEqualTo(createDefaultRoom)
            }
        }
    }
}
