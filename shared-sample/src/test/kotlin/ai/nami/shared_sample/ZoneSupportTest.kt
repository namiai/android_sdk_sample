package ai.nami.shared_sample

import com.google.common.truth.Truth.assertThat
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Test

/** Verifies the zone capability survives demo navigation and reaches the SDK. */
class ZoneSupportTest {
    /** Default and restored older navigation entries retain zone-aware onboarding. */
    @Test
    fun missingZoneCapabilityDefaultsToSupported(): Unit {
        val key = key()
        val serialized = Json.encodeToString(key)
        assertThat(serialized).doesNotContain("shouldCreateDefaultZone")
        val restored = Json.decodeFromString<NamiSdkKey>(serialized)

        assertThat(key.shouldCreateDefaultZone).isFalse()
        assertThat(restored.shouldCreateDefaultZone).isFalse()
        assertThat(restored.toSdkConfig().topologyZonesSupported).isTrue()
    }

    /** Default-zone creation is the inverse of zone support and independent of rooms. */
    @Test
    fun defaultZoneChoiceIsInvertedAfterNavigationRoundTrip(): Unit {
        for (createDefaultZone in listOf(false, true)) {
            for (createDefaultRoom in listOf(false, true)) {
                val original = key().copy(
                    shouldCreateDefaultZone = createDefaultZone,
                    shouldCreateDefaultRoomForNewZone = createDefaultRoom,
                )
                val restored = Json.decodeFromString<NamiSdkKey>(Json.encodeToString(original))

                assertThat(restored.shouldCreateDefaultZone).isEqualTo(createDefaultZone)
                assertThat(restored.toSdkConfig().topologyZonesSupported).isEqualTo(!createDefaultZone)
                assertThat(restored.toSdkConfig().topologyRoomsSupported).isEqualTo(!createDefaultRoom)
            }
        }
    }

    /** Returns an ordinary demo launch without an explicit zone capability override. */
    private fun key(): NamiSdkKey = NamiSdkKey(
        clientID = "nami_dev",
        typeEntryPoint = "StartingSetupAKit",
        shouldCreateDefaultRoomForNewZone = false,
        appearance = "Light",
        baseUrl = "https://example.com/templates",
        customRelativePath = null,
        language = "en",
        countryCode = "us",
        entityId = null,
        placeId = 42,
    )
}
