package ai.nami.demo.coreSdk

import ai.nami.sdk.NamiSDK
import ai.nami.sdk.model.wifisensing.NamiLiveMotionData
import ai.nami.sdk.model.wifisensing.NamiWiFiSensing
import ai.nami.sdk.model.wifisensing.NamiWiFiSensingLink
import ai.nami.sdk.model.wifisensing.Status
import android.text.format.DateUtils
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Button
import androidx.compose.material.Card
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.flow.catch
import java.text.DateFormat

@Composable
fun WifiSensingScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var sensing by remember { mutableStateOf<NamiWiFiSensing?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var retryKey by remember { mutableIntStateOf(0) }

    LaunchedEffect(lifecycleOwner, retryKey) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            error = null
            val placeId = NamiSDK.placeId()
            if (placeId == null) {
                error = "Initialize NamiSDK with a session code before starting Wi-Fi sensing."
                return@repeatOnLifecycle
            }
            NamiSDK.wifiSensing(
                context = context.applicationContext,
                placeId = placeId,
            ).catch { throwable ->
                error = throwable.message ?: throwable::class.java.simpleName
            }.collect { value ->
                sensing = value
                error = null
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .background(MaterialTheme.colors.background),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = MaterialTheme.colors.onBackground,
                )
            }
            Text(
                text = "Wi-Fi sensing API",
                style = MaterialTheme.typography.h6,
                color = MaterialTheme.colors.onBackground,
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            ScreenSection("Status") {
                StatusSection(status = sensing?.status, error = error, onRetry = { retryKey++ })
            }
            ScreenSection("Live motion") {
                MotionSection(motion = sensing?.motion)
            }
            ScreenSection("Device pairs (${sensing?.links?.size ?: 0})") {
                LinksSection(links = sensing?.links.orEmpty())
            }
        }
    }
}

@Composable
private fun StatusSection(status: Status?, error: String?, onRetry: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        elevation = 0.dp,
        backgroundColor = MaterialTheme.colors.surface,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            when {
                error != null -> {
                    Text("Error", color = MaterialTheme.colors.error, fontWeight = FontWeight.Bold)
                    Text(error, color = MaterialTheme.colors.onSurface)
                    Button(onClick = onRetry) { Text("Retry") }
                }
                status == null || status == Status.Starting -> {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        Text(
                            text = "Starting",
                            modifier = Modifier.padding(start = 10.dp),
                            color = MaterialTheme.colors.onSurface,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Text("Discovering devices and waiting for reports.")
                }
                status == Status.Observing -> {
                    Text("Observing", color = Color(0xFF159447), fontWeight = FontWeight.Bold)
                    Text("Receiving current Wi-Fi sensing reports.")
                }
                status is Status.Unavailable -> {
                    Text("Unavailable", color = Color(0xFFE18318), fontWeight = FontWeight.Bold)
                    Text(status.reason.name.replace(Regex("([a-z])([A-Z])"), "$1 $2"))
                }
            }
        }
    }
}

@Composable
private fun MotionSection(motion: NamiLiveMotionData?) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        elevation = 0.dp,
        backgroundColor = MaterialTheme.colors.surface,
    ) {
        if (motion == null) {
            Text(
                text = "No motion data yet",
                modifier = Modifier.padding(16.dp),
                color = MaterialTheme.colors.onSurface.copy(alpha = 0.65f),
            )
        } else {
            Column(modifier = Modifier.padding(16.dp)) {
                MotionBarGraph(motions = motion.motions)
                Text(
                    text = "motions: ${motion.motions.joinToString(" ") { it?.toString() ?: "--" }}",
                    modifier = Modifier.padding(top = 8.dp),
                    style = MaterialTheme.typography.caption.copy(fontFamily = FontFamily.Monospace),
                    color = MaterialTheme.colors.onSurface,
                )
                DividerLine()
                Text(
                    text = "connected ${motion.connectedDevicesCount} / online ${motion.onlineDevicesCount}",
                    color = MaterialTheme.colors.onSurface,
                )
                DividerLine()
                Text(
                    text = if (motion.isMovementDetected) "Movement detected" else "No movement",
                    color = if (motion.isMovementDetected) MaterialTheme.colors.error
                    else MaterialTheme.colors.onSurface.copy(alpha = 0.6f),
                    fontWeight = if (motion.isMovementDetected) FontWeight.Bold else FontWeight.Normal,
                )
            }
        }
    }
}

@Composable
private fun MotionBarGraph(motions: List<Long?>) {
    val barColor = Color(0xFF0789F9)
    val guideColor = MaterialTheme.colors.onSurface.copy(alpha = 0.15f)
    val values = motions.takeLast(15)
    val maximum = maxOf(50L, values.filterNotNull().maxOrNull() ?: 0L).toFloat()

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(96.dp),
    ) {
        val baseline = size.height - 2.dp.toPx()
        val thresholdY = baseline - (25f / maximum) * (size.height - 8.dp.toPx())
        drawLine(
            color = guideColor,
            start = Offset(0f, thresholdY),
            end = Offset(size.width, thresholdY),
            strokeWidth = 1.dp.toPx(),
        )
        drawLine(
            color = guideColor,
            start = Offset(0f, baseline),
            end = Offset(size.width, baseline),
            strokeWidth = 1.dp.toPx(),
        )

        if (values.isNotEmpty()) {
            val slotWidth = size.width / values.size
            val strokeWidth = slotWidth * 0.68f
            values.forEachIndexed { index, value ->
                if (value != null) {
                    val height = (value.coerceAtMost(maximum.toLong()) / maximum) *
                        (size.height - 8.dp.toPx())
                    val x = slotWidth * index + slotWidth / 2
                    drawLine(
                        color = barColor,
                        start = Offset(x, baseline),
                        end = Offset(x, baseline - height),
                        strokeWidth = strokeWidth,
                        cap = StrokeCap.Butt,
                    )
                }
            }
        }
    }
}

@Composable
private fun LinksSection(links: List<NamiWiFiSensingLink>) {
    if (links.isEmpty()) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            elevation = 0.dp,
        ) {
            Text(
                text = "No links reported yet",
                modifier = Modifier.padding(16.dp),
                color = MaterialTheme.colors.onSurface.copy(alpha = 0.65f),
            )
        }
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            links.forEach { link -> LinkCard(link) }
        }
    }
}

@Composable
private fun LinkCard(link: NamiWiFiSensingLink) {
    val measuredTime = remember(link.measuredAt) {
        DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.MEDIUM).format(link.measuredAt)
    }
    val relativeTime = DateUtils.getRelativeTimeSpanString(
        link.measuredAt.time,
        System.currentTimeMillis(),
        DateUtils.SECOND_IN_MILLIS,
    )
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        elevation = 0.dp,
        backgroundColor = MaterialTheme.colors.surface,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = "${link.device} ← ${link.peer}",
                color = MaterialTheme.colors.onSurface,
                fontWeight = FontWeight.Bold,
            )
            Text("RSSI: ${link.rssi} dBm", color = MaterialTheme.colors.onSurface)
            Text("Stats: ${link.stats}", color = MaterialTheme.colors.onSurface)
            Text(
                text = "Detection: ${if (link.detection) "movement" else "none"}",
                color = if (link.detection) MaterialTheme.colors.error else MaterialTheme.colors.onSurface,
            )
            Text(
                text = "Measured: $measuredTime · $relativeTime",
                style = MaterialTheme.typography.caption,
                color = Color(0xFF159447),
            )
        }
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.subtitle1,
        color = MaterialTheme.colors.onBackground.copy(alpha = 0.7f),
        fontWeight = FontWeight.Medium,
    )
}

@Composable
private fun ScreenSection(title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionTitle(title)
        content()
    }
}

@Composable
private fun DividerLine() {
    Spacer(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp)
            .height(1.dp)
            .background(MaterialTheme.colors.onSurface.copy(alpha = 0.1f)),
    )
}
