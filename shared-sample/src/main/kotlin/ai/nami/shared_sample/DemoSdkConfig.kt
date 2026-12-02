package ai.nami.shared_sample

import ai.nami.sdk_ui_extensions.config.NamiAppearance
import ai.nami.sdk_ui_extensions.config.NamiMeasureSystem
import ai.nami.sdk_ui_extensions.config.SdkConfig

/** Returns the SDK configuration represented by this saved demo launch. */
internal fun NamiSdkKey.toSdkConfig(): SdkConfig = SdkConfig(
    baseUrl = baseUrl,
    countryCode = countryCode,
    measureSystem = NamiMeasureSystem.METRIC,
    clientID = clientID.ifEmpty { "client_001" },
    language = language,
    appearance = NamiAppearance.valueOf(appearance),
    topologyZonesSupported = !shouldCreateDefaultZone,
    topologyRoomsSupported = !shouldCreateDefaultRoomForNewZone,
    applyImePadding = true,
    applyStatusBarPadding = true,
)
