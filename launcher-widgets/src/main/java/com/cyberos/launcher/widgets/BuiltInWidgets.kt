package com.cyberos.launcher.widgets

import android.content.Context
import android.graphics.BitmapFactory
import android.media.AudioManager
import android.net.Uri
import android.view.KeyEvent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.cyberos.launcher.core.device.DeviceMetricsProvider
import com.cyberos.launcher.core.model.BuiltInWidgetType
import com.cyberos.launcher.core.model.WidgetStyleConfig
import com.cyberos.launcher.core.system.SystemActionsHelper
import com.cyberos.launcher.core.ui.ColorUtils
import kotlinx.coroutines.delay
import kotlinx.serialization.json.Json
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

object WidgetStyleParser {
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
    fun parse(raw: String?): WidgetStyleConfig {
        if (raw.isNullOrBlank()) return WidgetStyleConfig()
        return runCatching { json.decodeFromString<WidgetStyleConfig>(raw) }
            .getOrDefault(WidgetStyleConfig())
    }

    fun encode(config: WidgetStyleConfig): String = json.encodeToString(WidgetStyleConfig.serializer(), config)
}

@Composable
fun CyberBuiltInWidgetCard(
    type: BuiltInWidgetType,
    style: WidgetStyleConfig,
    fontFamily: FontFamily = FontFamily.SansSerif,
    notePreview: String = "",
    countdownTitle: String = "Birthday",
    countdownDateIso: String = "2027-04-25",
    activeNotificationCount: Int = 0,
    onSearchClick: () -> Unit = {},
    onNoteClick: () -> Unit = {},
    onNotificationsClick: () -> Unit = {},
    onOpenSettings: () -> Unit = {},
    onToggleTorch: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val bgColor = ColorUtils.parseHex(style.backgroundHex, Color(0xCC0E131D))
        .copy(alpha = style.alpha.coerceIn(0.15f, 1f))
    val accent = ColorUtils.parseHex(style.accentHex, Color(0xFF2563EB))
    val textColor = ColorUtils.parseHex(style.textHex, Color.White)
    val shape = RoundedCornerShape(style.cornerRadiusDp.dp)

    Box(
        modifier = modifier
            .fillMaxSize()
            .clip(shape)
            .background(bgColor)
            .then(
                if (style.showBorder) Modifier.border(1.dp, Color.White.copy(alpha = 0.12f), shape) else Modifier
            )
            .padding(style.paddingDp.dp)
    ) {
        when (type) {
            BuiltInWidgetType.NEON_RING_CLOCK -> NeonRingClockWidgetContent(accent, textColor, fontFamily)
            BuiltInWidgetType.HEX_STEPS_GOAL -> HexStepsGoalWidgetContent(textColor, fontFamily)
            BuiltInWidgetType.RED_DAYS_BAR -> RedDaysBarWidgetContent(countdownTitle, countdownDateIso, textColor, fontFamily)
            BuiltInWidgetType.WEEK_STRIP -> WeekStripWidgetContent(textColor, fontFamily)
            BuiltInWidgetType.SQUARE_ANALOG_CLOCK -> SquareAnalogClockWidgetContent(textColor)
            BuiltInWidgetType.DOT_MATRIX_BATTERY -> DotMatrixBatteryWidgetContent(textColor, fontFamily)
            BuiltInWidgetType.NEUMORPHIC_TOGGLES -> NeumorphicTogglesWidgetContent(accent, onToggleTorch)
            BuiltInWidgetType.DIGITAL_CLOCK -> DigitalClockWidgetContent(accent, textColor, fontFamily)
            BuiltInWidgetType.STACKED_CLOCK -> StackedClockWidgetContent(accent, textColor, fontFamily)
            BuiltInWidgetType.ANALOG_CLOCK -> AnalogClockWidgetContent(accent, textColor)
            BuiltInWidgetType.FLIP_TIME_REMAINING -> FlipTimeRemainingWidgetContent(accent, textColor, fontFamily)
            BuiltInWidgetType.TODAY_LEFT -> TodayLeftWidgetContent(accent, textColor, fontFamily)
            BuiltInWidgetType.GRADIENT_BATTERY_PILL -> GradientBatteryPillWidgetContent(textColor, fontFamily)
            BuiltInWidgetType.POWER_GAUGE -> PowerGaugeWidgetContent(textColor, fontFamily)
            BuiltInWidgetType.CAMERA_LENS_CARD -> CameraLensCardWidgetContent(accent, textColor, fontFamily)
            BuiltInWidgetType.GLOW_MUSIC_CARD -> GlowMusicCardWidgetContent(accent, textColor, fontFamily)
            BuiltInWidgetType.COUNTDOWN -> CountdownWidgetContent(countdownTitle, countdownDateIso, accent, textColor, fontFamily)
            BuiltInWidgetType.STEP_COUNTER -> StepCounterWidgetContent(accent, textColor, fontFamily)
            BuiltInWidgetType.WEATHER -> WeatherWidgetContent(style, accent, textColor, fontFamily)
            BuiltInWidgetType.CALENDAR -> CalendarWidgetContent(accent, textColor, fontFamily)
            BuiltInWidgetType.BATTERY -> BatteryWidgetContent(accent, textColor, fontFamily)
            BuiltInWidgetType.MUSIC -> MusicWidgetContent(accent, textColor, fontFamily)
            BuiltInWidgetType.NOTIFICATIONS_BAR -> NotificationsBarWidgetContent(activeNotificationCount, accent, textColor, fontFamily, onNotificationsClick)
            BuiltInWidgetType.PHOTO -> PhotoWidgetContent(style, accent, textColor)
            BuiltInWidgetType.NOTES -> NotesWidgetContent(notePreview, accent, textColor, fontFamily, onNoteClick)
            BuiltInWidgetType.SEARCH -> SearchWidgetContent(accent, textColor, fontFamily, onSearchClick)
            BuiltInWidgetType.DEVICE_INFO -> DeviceInfoWidgetContent(accent, textColor, fontFamily)
            BuiltInWidgetType.RAM_STORAGE -> RamStorageWidgetContent(accent, textColor, fontFamily)
            BuiltInWidgetType.QUICK_SHORTCUTS -> QuickShortcutsWidgetContent(accent, textColor, onOpenSettings, onToggleTorch)
        }
    }
}

@Composable
fun RealAppWidgetContainer(
    widgetController: CyberAppWidgetController,
    appWidgetId: Int,
    style: WidgetStyleConfig,
    widthDp: Int,
    heightDp: Int,
    modifier: Modifier = Modifier
) {
    val bgColor = ColorUtils.parseHex(style.backgroundHex, Color.Transparent)
        .copy(alpha = (style.alpha * 0.65f).coerceIn(0f, 1f))
    val shape = RoundedCornerShape(style.cornerRadiusDp.dp)

    Box(
        modifier = modifier
            .fillMaxSize()
            .clip(shape)
            .background(bgColor)
            .then(
                if (style.showBorder && style.alpha > 0.1f) {
                    Modifier.border(0.75.dp, Color.White.copy(alpha = 0.08f), shape)
                } else Modifier
            )
            .padding(style.paddingDp.coerceAtMost(12f).dp),
        contentAlignment = Alignment.Center
    ) {
        AndroidView(
            factory = { ctx ->
                widgetController.createHostView(ctx, appWidgetId)?.also { view ->
                    widgetController.updateWidgetSize(view, widthDp, heightDp)
                } ?: android.widget.TextView(ctx).apply {
                    text = "Widget unavailable"
                    setTextColor(android.graphics.Color.LTGRAY)
                    textSize = 12f
                }
            },
            update = { view ->
                if (view is android.appwidget.AppWidgetHostView) {
                    widgetController.updateWidgetSize(view, widthDp, heightDp)
                }
            },
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
private fun rememberNowMillis(intervalMs: Long = 1000L): Long {
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(intervalMs) {
        while (true) {
            delay(intervalMs)
            now = System.currentTimeMillis()
        }
    }
    return now
}

@Composable
private fun DigitalClockWidgetContent(accent: Color, textColor: Color, fontFamily: FontFamily) {
    val now = rememberNowMillis(1000L)
    val date = remember(now) { Date(now) }
    val timeText = SimpleDateFormat("HH:mm", Locale.getDefault()).format(date)
    val secText = SimpleDateFormat("ss", Locale.getDefault()).format(date)
    val dayText = SimpleDateFormat("EEEE", Locale.getDefault()).format(date).uppercase()
    val dateText = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(date).uppercase()

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(accent)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = "CYBER OS  •  $dayText",
                color = textColor.copy(alpha = 0.65f),
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = fontFamily,
                letterSpacing = 1.4.sp
            )
        }
        Spacer(Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = timeText,
                color = textColor,
                fontSize = 44.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = fontFamily,
                lineHeight = 46.sp
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = secText,
                color = accent,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = fontFamily,
                modifier = Modifier.padding(bottom = 6.dp)
            )
        }
        Text(
            text = dateText,
            color = textColor.copy(alpha = 0.72f),
            fontSize = 12.sp,
            fontFamily = fontFamily,
            letterSpacing = 0.8.sp
        )
    }
}

@Composable
private fun AnalogClockWidgetContent(accent: Color, textColor: Color) {
    val now = rememberNowMillis(1000L)
    val cal = remember(now) { Calendar.getInstance().apply { timeInMillis = now } }
    val hours = cal.get(Calendar.HOUR) + cal.get(Calendar.MINUTE) / 60f
    val minutes = cal.get(Calendar.MINUTE) + cal.get(Calendar.SECOND) / 60f
    val seconds = cal.get(Calendar.SECOND).toFloat()

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize().padding(4.dp)) {
            val radius = minOf(size.width, size.height) / 2f
            val center = Offset(size.width / 2f, size.height / 2f)

            drawCircle(
                color = textColor.copy(alpha = 0.14f),
                radius = radius,
                center = center,
                style = Stroke(width = 3f)
            )

            for (i in 0 until 12) {
                val angle = (i * 30.0 - 90.0) * PI / 180.0
                val inner = radius * if (i % 3 == 0) 0.78f else 0.86f
                val outer = radius * 0.94f
                drawLine(
                    color = if (i % 3 == 0) accent else textColor.copy(alpha = 0.5f),
                    start = Offset(center.x + inner * cos(angle).toFloat(), center.y + inner * sin(angle).toFloat()),
                    end = Offset(center.x + outer * cos(angle).toFloat(), center.y + outer * sin(angle).toFloat()),
                    strokeWidth = if (i % 3 == 0) 4f else 2f,
                    cap = StrokeCap.Round
                )
            }

            val hAngle = (hours * 30.0 - 90.0) * PI / 180.0
            drawLine(
                color = textColor,
                start = center,
                end = Offset(center.x + radius * 0.48f * cos(hAngle).toFloat(), center.y + radius * 0.48f * sin(hAngle).toFloat()),
                strokeWidth = 7f,
                cap = StrokeCap.Round
            )

            val mAngle = (minutes * 6.0 - 90.0) * PI / 180.0
            drawLine(
                color = textColor.copy(alpha = 0.9f),
                start = center,
                end = Offset(center.x + radius * 0.70f * cos(mAngle).toFloat(), center.y + radius * 0.70f * sin(mAngle).toFloat()),
                strokeWidth = 4.5f,
                cap = StrokeCap.Round
            )

            val sAngle = (seconds * 6.0 - 90.0) * PI / 180.0
            drawLine(
                color = accent,
                start = center,
                end = Offset(center.x + radius * 0.78f * cos(sAngle).toFloat(), center.y + radius * 0.78f * sin(sAngle).toFloat()),
                strokeWidth = 2.5f,
                cap = StrokeCap.Round
            )
            drawCircle(color = accent, radius = 6f, center = center)
        }
    }
}

@Composable
private fun WeatherWidgetContent(style: WidgetStyleConfig, accent: Color, textColor: Color, fontFamily: FontFamily) {
    Row(
        modifier = Modifier.fillMaxSize(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = style.weatherCity.ifBlank { "Local" }.uppercase(),
                color = textColor.copy(alpha = 0.65f),
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = fontFamily,
                letterSpacing = 1.sp
            )
            Text(
                text = "${style.weatherTempC.ifBlank { "24" }}°",
                color = textColor,
                fontSize = 40.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = fontFamily
            )
            Text(
                text = "${style.weatherCondition.ifBlank { "Clear" }}  •  Offline card",
                color = textColor.copy(alpha = 0.65f),
                fontSize = 11.sp,
                fontFamily = fontFamily,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Box(
            modifier = Modifier
                .size(54.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(accent.copy(alpha = 0.18f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Cloud,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(30.dp)
            )
        }
    }
}

@Composable
private fun CalendarWidgetContent(accent: Color, textColor: Color, fontFamily: FontFamily) {
    val now = rememberNowMillis(60_000L)
    val cal = remember(now) { Calendar.getInstance().apply { timeInMillis = now } }
    val dayNum = cal.get(Calendar.DAY_OF_MONTH)
    val monthName = SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(Date(now)).uppercase()
    val weekday = SimpleDateFormat("EEEE", Locale.getDefault()).format(Date(now))
    val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)

    Row(
        modifier = Modifier.fillMaxSize(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(0.45f)) {
            Text(
                text = monthName.take(3),
                color = accent,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = fontFamily,
                letterSpacing = 1.2.sp
            )
            Text(
                text = dayNum.toString().padStart(2, '0'),
                color = textColor,
                fontSize = 38.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = fontFamily,
                lineHeight = 40.sp
            )
            Text(
                text = weekday,
                color = textColor.copy(alpha = 0.7f),
                fontSize = 11.sp,
                fontFamily = fontFamily,
                maxLines = 1
            )
        }
        Column(
            modifier = Modifier.weight(0.55f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            val start = (dayNum - 6).coerceAtLeast(1)
            val end = (start + 13).coerceAtMost(daysInMonth)
            val range = (start..end).toList()
            range.chunked(5).forEach { rowDays ->
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    rowDays.forEach { d ->
                        val isToday = d == dayNum
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(if (isToday) accent else Color.Transparent),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = d.toString(),
                                color = if (isToday) Color.White else textColor.copy(alpha = 0.72f),
                                fontSize = 10.sp,
                                fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
                                fontFamily = fontFamily
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BatteryWidgetContent(accent: Color, textColor: Color, fontFamily: FontFamily) {
    val context = LocalContext.current
    val now = rememberNowMillis(15_000L)
    val metrics = remember(now) { DeviceMetricsProvider(context).readMetrics() }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(modifier = Modifier.size(66.dp), contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val stroke = 8f
                drawArc(
                    color = textColor.copy(alpha = 0.14f),
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = Stroke(stroke, cap = StrokeCap.Round),
                    topLeft = Offset(stroke / 2, stroke / 2),
                    size = Size(size.width - stroke, size.height - stroke)
                )
                drawArc(
                    color = if (metrics.batteryLevel <= 20) Color(0xFFEF4444) else accent,
                    startAngle = -90f,
                    sweepAngle = (metrics.batteryLevel / 100f) * 360f,
                    useCenter = false,
                    style = Stroke(stroke, cap = StrokeCap.Round),
                    topLeft = Offset(stroke / 2, stroke / 2),
                    size = Size(size.width - stroke, size.height - stroke)
                )
            }
            Icon(
                imageVector = if (metrics.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = "${metrics.batteryLevel}%",
            color = textColor,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = fontFamily
        )
        Text(
            text = if (metrics.isCharging) "Charging • ${metrics.batteryTempC}°C" else "${metrics.batteryTempC}°C",
            color = textColor.copy(alpha = 0.65f),
            fontSize = 10.sp,
            fontFamily = fontFamily
        )
    }
}

@Composable
private fun MusicWidgetContent(accent: Color, textColor: Color, fontFamily: FontFamily) {
    val context = LocalContext.current
    val audioManager = remember { context.getSystemService(Context.AUDIO_SERVICE) as AudioManager }
    var isPlaying by remember { mutableStateOf(audioManager.isMusicActive) }

    fun sendMediaKey(keyCode: Int) {
        runCatching {
            val down = KeyEvent(KeyEvent.ACTION_DOWN, keyCode)
            val up = KeyEvent(KeyEvent.ACTION_UP, keyCode)
            audioManager.dispatchMediaKeyEvent(down)
            audioManager.dispatchMediaKeyEvent(up)
        }
    }

    Row(
        modifier = Modifier.fillMaxSize(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "MEDIA CONTROL",
                color = accent,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = fontFamily,
                letterSpacing = 1.1.sp
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = if (audioManager.isMusicActive || isPlaying) "Active Audio" else "Ready to Play",
                color = textColor,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = fontFamily,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "Controls current media app",
                color = textColor.copy(alpha = 0.6f),
                fontSize = 10.sp,
                fontFamily = fontFamily
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { sendMediaKey(KeyEvent.KEYCODE_MEDIA_PREVIOUS) }) {
                Icon(Icons.Rounded.SkipPrevious, contentDescription = "Previous", tint = textColor)
            }
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(accent)
                    .clickable {
                        sendMediaKey(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)
                        isPlaying = !isPlaying
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = "Play/Pause",
                    tint = Color.White
                )
            }
            IconButton(onClick = { sendMediaKey(KeyEvent.KEYCODE_MEDIA_NEXT) }) {
                Icon(Icons.Rounded.SkipNext, contentDescription = "Next", tint = textColor)
            }
        }
    }
}

@Composable
private fun PhotoWidgetContent(style: WidgetStyleConfig, accent: Color, textColor: Color) {
    val context = LocalContext.current
    val bitmap = remember(style.photoUri) {
        if (style.photoUri.isNotBlank()) {
            runCatching {
                val uri = Uri.parse(style.photoUri)
                context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) }
                    ?: BitmapFactory.decodeFile(style.photoUri)
            }.getOrNull()
        } else null
    }
    if (bitmap != null) {
        Image(
            bitmap = bitmap.asImageBitmap(),
            contentDescription = "Photo widget",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(16.dp))
        )
    } else {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.Rounded.Image, contentDescription = null, tint = accent, modifier = Modifier.size(30.dp))
            Spacer(Modifier.height(4.dp))
            Text("Pick photo in Widget Studio", color = textColor.copy(alpha = 0.7f), fontSize = 10.sp)
        }
    }
}

@Composable
private fun NotesWidgetContent(
    notePreview: String,
    accent: Color,
    textColor: Color,
    fontFamily: FontFamily,
    onNoteClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .clickable(onClick = onNoteClick),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.EditNote, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(
                text = "QUICK NOTE",
                color = accent,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = fontFamily,
                letterSpacing = 1.sp
            )
        }
        Text(
            text = notePreview.ifBlank { "Tap to write a note stored locally..." },
            color = if (notePreview.isBlank()) textColor.copy(alpha = 0.55f) else textColor,
            fontSize = 13.sp,
            fontFamily = fontFamily,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f).padding(top = 6.dp)
        )
    }
}

@Composable
private fun SearchWidgetContent(
    accent: Color,
    textColor: Color,
    fontFamily: FontFamily,
    onSearchClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxSize()
            .clickable(onClick = onSearchClick),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.Search, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(10.dp))
            Text(
                text = "Search apps or web...",
                color = textColor.copy(alpha = 0.72f),
                fontSize = 13.sp,
                fontFamily = fontFamily
            )
        }
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(accent.copy(alpha = 0.2f))
                .padding(horizontal = 8.dp, vertical = 3.dp)
        ) {
            Text("OS", color = accent, fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = fontFamily)
        }
    }
}

@Composable
private fun DeviceInfoWidgetContent(accent: Color, textColor: Color, fontFamily: FontFamily) {
    val context = LocalContext.current
    val now = rememberNowMillis(30_000L)
    val metrics = remember(now) { DeviceMetricsProvider(context).readMetrics() }

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.Memory, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text(
                text = "${metrics.manufacturer} ${metrics.model}",
                color = textColor,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = fontFamily,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            MetricChip("ANDROID", metrics.androidVersion, textColor, fontFamily)
            MetricChip("API", metrics.sdkInt.toString(), textColor, fontFamily)
            MetricChip("ABI", metrics.primaryAbi, textColor, fontFamily)
            MetricChip("UPTIME", DeviceMetricsProvider.formatUptime(metrics.uptimeMillis), accent, fontFamily)
        }
    }
}

@Composable
private fun MetricChip(label: String, value: String, valueColor: Color, fontFamily: FontFamily) {
    Column {
        Text(label, color = Color.White.copy(alpha = 0.45f), fontSize = 9.sp, fontFamily = fontFamily, letterSpacing = 0.6.sp)
        Text(value, color = valueColor, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, fontFamily = fontFamily)
    }
}

@Composable
private fun RamStorageWidgetContent(accent: Color, textColor: Color, fontFamily: FontFamily) {
    val context = LocalContext.current
    val now = rememberNowMillis(10_000L)
    val metrics = remember(now) { DeviceMetricsProvider(context).readMetrics() }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceEvenly
    ) {
        Text(
            text = "SYSTEM RESOURCES",
            color = accent,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = fontFamily,
            letterSpacing = 1.sp
        )
        ResourceBar(
            label = "RAM",
            detail = "${DeviceMetricsProvider.formatBytes(metrics.ramUsedBytes)} / ${DeviceMetricsProvider.formatBytes(metrics.ramTotalBytes)}",
            progress = metrics.ramPercent,
            accent = accent,
            textColor = textColor,
            fontFamily = fontFamily
        )
        ResourceBar(
            label = "STORAGE",
            detail = "${DeviceMetricsProvider.formatBytes(metrics.storageUsedBytes)} / ${DeviceMetricsProvider.formatBytes(metrics.storageTotalBytes)}",
            progress = metrics.storagePercent,
            accent = Color(0xFF38BDF8),
            textColor = textColor,
            fontFamily = fontFamily
        )
    }
}

@Composable
private fun ResourceBar(
    label: String,
    detail: String,
    progress: Float,
    accent: Color,
    textColor: Color,
    fontFamily: FontFamily
) {
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, color = textColor, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, fontFamily = fontFamily)
            Text(detail, color = textColor.copy(alpha = 0.68f), fontSize = 10.sp, fontFamily = fontFamily)
        }
        Spacer(Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(6.dp)),
            color = accent,
            trackColor = textColor.copy(alpha = 0.14f)
        )
    }
}

@Composable
private fun QuickShortcutsWidgetContent(
    accent: Color,
    textColor: Color,
    onOpenSettings: () -> Unit,
    onToggleTorch: () -> Unit
) {
    val context = LocalContext.current
    Row(
        modifier = Modifier.fillMaxSize(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        ShortcutCircle(Icons.Rounded.Wifi, "Wi-Fi", accent, textColor) {
            SystemActionsHelper.openWifiSettings(context)
        }
        ShortcutCircle(Icons.Rounded.Bluetooth, "BT", accent, textColor) {
            SystemActionsHelper.openBluetoothSettings(context)
        }
        ShortcutCircle(Icons.Rounded.FlashlightOn, "Torch", accent, textColor) {
            onToggleTorch()
        }
        ShortcutCircle(Icons.Rounded.CameraAlt, "Cam", accent, textColor) {
            SystemActionsHelper.openCamera(context)
        }
        ShortcutCircle(Icons.Rounded.Settings, "OS", accent, textColor, onOpenSettings)
    }
}

@Composable
private fun StackedClockWidgetContent(accent: Color, textColor: Color, fontFamily: FontFamily) {
    val now = rememberNowMillis(1000L)
    val date = remember(now) { Date(now) }
    val hh = SimpleDateFormat("HH", Locale.getDefault()).format(date)
    val mm = SimpleDateFormat("mm", Locale.getDefault()).format(date)
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = hh,
            color = textColor,
            fontSize = 36.sp,
            fontWeight = FontWeight.Black,
            fontFamily = fontFamily,
            lineHeight = 36.sp
        )
        Text(
            text = mm,
            color = accent,
            fontSize = 36.sp,
            fontWeight = FontWeight.Black,
            fontFamily = fontFamily,
            lineHeight = 36.sp
        )
    }
}

@Composable
private fun TodayLeftWidgetContent(accent: Color, textColor: Color, fontFamily: FontFamily) {
    val now = rememberNowMillis(1000L)
    val cal = remember(now) { Calendar.getInstance().apply { timeInMillis = now } }
    val secsElapsed = cal.get(Calendar.HOUR_OF_DAY) * 3600 + cal.get(Calendar.MINUTE) * 60 + cal.get(Calendar.SECOND)
    val secsTotal = 86_400
    val secsLeft = (secsTotal - secsElapsed).coerceAtLeast(0)
    val progressLeft = secsLeft.toFloat() / secsTotal.toFloat()
    val hLeft = secsLeft / 3600
    val mLeft = (secsLeft % 3600) / 60

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("TODAY LEFT", color = textColor.copy(alpha = 0.65f), fontSize = 9.5.sp, fontWeight = FontWeight.Bold, fontFamily = fontFamily, letterSpacing = 1.sp)
        Spacer(Modifier.height(6.dp))
        Box(modifier = Modifier.size(64.dp), contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val stroke = 8f
                drawArc(
                    color = textColor.copy(alpha = 0.14f),
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = Stroke(stroke, cap = StrokeCap.Round),
                    topLeft = Offset(stroke / 2, stroke / 2),
                    size = Size(size.width - stroke, size.height - stroke)
                )
                drawArc(
                    color = accent,
                    startAngle = -90f,
                    sweepAngle = progressLeft * 360f,
                    useCenter = false,
                    style = Stroke(stroke, cap = StrokeCap.Round),
                    topLeft = Offset(stroke / 2, stroke / 2),
                    size = Size(size.width - stroke, size.height - stroke)
                )
            }
            Text("${hLeft}H", color = textColor, fontSize = 15.sp, fontWeight = FontWeight.Bold, fontFamily = fontFamily)
        }
        Spacer(Modifier.height(4.dp))
        Text("${mLeft.toString().padStart(2, '0')}m left", color = accent, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, fontFamily = fontFamily)
    }
}

@Composable
private fun CountdownWidgetContent(
    title: String,
    targetIso: String,
    accent: Color,
    textColor: Color,
    fontFamily: FontFamily
) {
    val daysLeft = remember(targetIso) {
        runCatching {
            val target = LocalDate.parse(targetIso.trim())
            val today = LocalDate.now()
            val diff = ChronoUnit.DAYS.between(today, target)
            if (diff < 0) ChronoUnit.DAYS.between(today, target.plusYears(1)) else diff
        }.getOrDefault(0L)
    }
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(accent.copy(alpha = 0.22f))
                .padding(horizontal = 8.dp, vertical = 3.dp)
        ) {
            Text(title.ifBlank { "Event" }.uppercase(), color = accent, fontSize = 9.5.sp, fontWeight = FontWeight.Bold, fontFamily = fontFamily)
        }
        Column {
            Text(
                text = daysLeft.toString().padStart(2, '0'),
                color = textColor,
                fontSize = 40.sp,
                fontWeight = FontWeight.Black,
                fontFamily = fontFamily,
                lineHeight = 40.sp
            )
            Text("DAYS LEFT • $targetIso", color = textColor.copy(alpha = 0.65f), fontSize = 9.5.sp, fontFamily = fontFamily, maxLines = 1)
        }
    }
}

@Composable
private fun StepCounterWidgetContent(accent: Color, textColor: Color, fontFamily: FontFamily) {
    val context = LocalContext.current
    var steps by remember { mutableStateOf(0) }
    val hasSensor = remember {
        val sm = context.getSystemService(Context.SENSOR_SERVICE) as? android.hardware.SensorManager
        sm?.getDefaultSensor(android.hardware.Sensor.TYPE_STEP_COUNTER) != null
    }

    androidx.compose.runtime.DisposableEffect(hasSensor) {
        if (!hasSensor) return@DisposableEffect onDispose {}
        val sm = context.getSystemService(Context.SENSOR_SERVICE) as? android.hardware.SensorManager
        val sensor = sm?.getDefaultSensor(android.hardware.Sensor.TYPE_STEP_COUNTER)
        val listener = object : android.hardware.SensorEventListener {
            override fun onSensorChanged(event: android.hardware.SensorEvent?) {
                event?.values?.firstOrNull()?.let { steps = it.toInt() }
            }
            override fun onAccuracyChanged(sensor: android.hardware.Sensor?, accuracy: Int) = Unit
        }
        runCatching {
            if (sensor != null) sm.registerListener(listener, sensor, android.hardware.SensorManager.SENSOR_DELAY_UI)
        }
        onDispose {
            runCatching { sm?.unregisterListener(listener) }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("STEPS", color = accent, fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = fontFamily, letterSpacing = 1.4.sp)
        Spacer(Modifier.height(6.dp))
        Text(
            text = steps.toString().padStart(5, '0'),
            color = textColor,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = fontFamily
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = if (hasSensor) "Hardware sensor" else "Sensor unavailable",
            color = textColor.copy(alpha = 0.6f),
            fontSize = 9.5.sp,
            fontFamily = fontFamily
        )
    }
}

@Composable
private fun NotificationsBarWidgetContent(
    count: Int,
    accent: Color,
    textColor: Color,
    fontFamily: FontFamily,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxSize()
            .clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = if (count > 0) "$count active notifications" else "No active notifications",
            color = textColor,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            fontFamily = fontFamily
        )
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(if (count > 0) Color(0xFFEF4444) else accent.copy(alpha = 0.25f))
                .padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            Text(
                text = if (count > 99) "99+" else count.toString(),
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = fontFamily
            )
        }
    }
}

@Composable
private fun NeonRingClockWidgetContent(accent: Color, textColor: Color, fontFamily: FontFamily) {
    val now = rememberNowMillis(1000L)
    val date = remember(now) { Date(now) }
    val timeText = SimpleDateFormat("HH:mm", Locale.getDefault()).format(date)
    val dateText = SimpleDateFormat("yyyy-MM-dd EEE", Locale.getDefault()).format(date)

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(124.dp)) {
            val stroke = 10f
            drawCircle(
                color = Color(0xFF0A0C12),
                radius = size.minDimension / 2f
            )
            drawArc(
                brush = androidx.compose.ui.graphics.Brush.sweepGradient(
                    listOf(Color(0xFF60A5FA), Color(0xFF34D399), Color(0xFFA78BFA), Color(0xFF38BDF8), Color(0xFF60A5FA))
                ),
                startAngle = -90f,
                sweepAngle = 310f,
                useCenter = false,
                style = Stroke(width = stroke, cap = StrokeCap.Round),
                topLeft = Offset(stroke / 2, stroke / 2),
                size = Size(size.width - stroke, size.height - stroke)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = timeText,
                color = textColor,
                fontSize = 30.sp,
                fontWeight = FontWeight.Light,
                fontFamily = fontFamily,
                letterSpacing = 1.sp
            )
            Text(
                text = dateText,
                color = Color(0xFF93C5FD),
                fontSize = 9.sp,
                fontFamily = fontFamily
            )
        }
    }
}

@Composable
private fun GradientBatteryPillWidgetContent(textColor: Color, fontFamily: FontFamily) {
    val context = LocalContext.current
    val now = rememberNowMillis(15_000L)
    val metrics = remember(now) { DeviceMetricsProvider(context).readMetrics() }
    val frac = (metrics.batteryLevel / 100f).coerceIn(0.08f, 1f)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(22.dp))
            .background(Color(0xFF0D1016))
            .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(22.dp)),
        contentAlignment = Alignment.BottomCenter
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxSize(frac)
                .background(
                    androidx.compose.ui.graphics.Brush.verticalGradient(
                        listOf(Color(0xFF60A5FA), Color(0xFFC084FC), Color(0xFFFDE047), Color(0xFF4ADE80))
                    )
                )
        )
        Text(
            text = "${metrics.batteryLevel}%",
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = fontFamily,
            modifier = Modifier.align(Alignment.Center)
        )
    }
}

@Composable
private fun PowerGaugeWidgetContent(textColor: Color, fontFamily: FontFamily) {
    val context = LocalContext.current
    val now = rememberNowMillis(15_000L)
    val metrics = remember(now) { DeviceMetricsProvider(context).readMetrics() }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly
    ) {
        Box(modifier = Modifier.size(56.dp), contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val stroke = 9f
                drawArc(
                    brush = androidx.compose.ui.graphics.Brush.sweepGradient(
                        listOf(Color(0xFF38BDF8), Color(0xFFA855F7), Color(0xFF34D399), Color(0xFF38BDF8))
                    ),
                    startAngle = -90f,
                    sweepAngle = (metrics.batteryLevel / 100f) * 360f,
                    useCenter = false,
                    style = Stroke(stroke, cap = StrokeCap.Round),
                    topLeft = Offset(stroke / 2, stroke / 2),
                    size = Size(size.width - stroke, size.height - stroke)
                )
            }
            Icon(
                imageVector = Icons.Rounded.BatteryChargingFull,
                contentDescription = null,
                tint = Color(0xFF60A5FA),
                modifier = Modifier.size(22.dp)
            )
        }
        Text("POWER", color = textColor.copy(alpha = 0.6f), fontSize = 9.sp, fontFamily = fontFamily, letterSpacing = 1.sp)
        Text(
            text = "${metrics.batteryLevel.toString().padStart(3, '0')}%",
            color = textColor,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = fontFamily
        )
    }
}

@Composable
private fun FlipTimeRemainingWidgetContent(accent: Color, textColor: Color, fontFamily: FontFamily) {
    val now = rememberNowMillis(1000L)
    val cal = remember(now) { Calendar.getInstance().apply { timeInMillis = now } }
    val secsLeft = (86_400 - (cal.get(Calendar.HOUR_OF_DAY) * 3600 + cal.get(Calendar.MINUTE) * 60 + cal.get(Calendar.SECOND))).coerceAtLeast(0)
    val hh = (secsLeft / 3600).toString().padStart(2, '0')
    val mm = ((secsLeft % 3600) / 60).toString().padStart(2, '0')
    val ss = (secsLeft % 60).toString().padStart(2, '0')

    Row(
        modifier = Modifier.fillMaxSize(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text("TIME", color = accent, fontSize = 9.sp, fontWeight = FontWeight.Bold, fontFamily = fontFamily)
            Text("LEFT", color = textColor.copy(alpha = 0.65f), fontSize = 9.sp, fontFamily = fontFamily)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
            FlipBox(hh, "hr", textColor, fontFamily)
            Text(":", color = accent, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            FlipBox(mm, "min", textColor, fontFamily)
            Text(":", color = accent, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            FlipBox(ss, "sec", textColor, fontFamily)
        }
    }
}

@Composable
private fun FlipBox(value: String, unit: String, textColor: Color, fontFamily: FontFamily) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFF0A0D14))
                .border(0.75.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(8.dp))
                .padding(horizontal = 8.dp, vertical = 3.dp)
        ) {
            Text(value, color = textColor, fontSize = 17.sp, fontWeight = FontWeight.Bold, fontFamily = fontFamily)
        }
        Text(unit, color = textColor.copy(alpha = 0.55f), fontSize = 8.sp, fontFamily = fontFamily)
    }
}

@Composable
private fun CameraLensCardWidgetContent(accent: Color, textColor: Color, fontFamily: FontFamily) {
    val context = LocalContext.current
    Row(
        modifier = Modifier
            .fillMaxSize()
            .clickable { SystemActionsHelper.openCamera(context) },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text("CAMERA", color = textColor, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, fontFamily = fontFamily, letterSpacing = 3.sp)
            Text("Tap to capture", color = accent, fontSize = 9.5.sp, fontFamily = fontFamily)
        }
        Canvas(modifier = Modifier.size(44.dp)) {
            val r = size.minDimension / 2f
            val c = Offset(size.width / 2f, size.height / 2f)
            drawCircle(color = Color(0xFF1F2430), radius = r, center = c)
            drawCircle(
                brush = androidx.compose.ui.graphics.Brush.sweepGradient(
                    listOf(Color(0xFF38BDF8), Color(0xFFC084FC), Color(0xFF60A5FA), Color(0xFF38BDF8))
                ),
                radius = r * 0.85f, center = c, style = Stroke(4f)
            )
            drawCircle(color = Color(0xFF090C14), radius = r * 0.62f, center = c)
            drawCircle(color = Color(0xFF60A5FA).copy(alpha = 0.55f), radius = r * 0.24f, center = Offset(c.x - r * 0.16f, c.y - r * 0.16f))
        }
    }
}

@Composable
private fun GlowMusicCardWidgetContent(accent: Color, textColor: Color, fontFamily: FontFamily) {
    val context = LocalContext.current
    val audioManager = remember { context.getSystemService(Context.AUDIO_SERVICE) as AudioManager }
    var isPlaying by remember { mutableStateOf(audioManager.isMusicActive) }

    fun sendMedia(code: Int) {
        runCatching {
            audioManager.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, code))
            audioManager.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_UP, code))
        }
    }

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Music interface", color = textColor, fontSize = 13.sp, fontWeight = FontWeight.Medium, fontFamily = fontFamily)
            Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(accent))
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(CircleShape)
                .background(
                    androidx.compose.ui.graphics.Brush.horizontalGradient(
                        listOf(Color(0xFF38BDF8), Color(0xFFC084FC), Color(0xFF4ADE80))
                    )
                )
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { sendMedia(KeyEvent.KEYCODE_MEDIA_PREVIOUS) }) {
                Icon(Icons.Rounded.SkipPrevious, "Prev", tint = Color(0xFF93C5FD))
            }
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF1A2233))
                    .border(1.2.dp, Color(0xFFA78BFA), CircleShape)
                    .clickable {
                        sendMedia(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)
                        isPlaying = !isPlaying
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, "Play", tint = Color.White)
            }
            IconButton(onClick = { sendMedia(KeyEvent.KEYCODE_MEDIA_NEXT) }) {
                Icon(Icons.Rounded.SkipNext, "Next", tint = Color(0xFF93C5FD))
            }
        }
    }
}

@Composable
private fun HexStepsGoalWidgetContent(textColor: Color, fontFamily: FontFamily) {
    val context = LocalContext.current
    var steps by remember { mutableStateOf(3857) }
    androidx.compose.runtime.DisposableEffect(Unit) {
        val sm = context.getSystemService(Context.SENSOR_SERVICE) as? android.hardware.SensorManager
        val sensor = sm?.getDefaultSensor(android.hardware.Sensor.TYPE_STEP_COUNTER)
        val listener = object : android.hardware.SensorEventListener {
            override fun onSensorChanged(event: android.hardware.SensorEvent?) {
                event?.values?.firstOrNull()?.let { if (it > 0f) steps = it.toInt() }
            }
            override fun onAccuracyChanged(sensor: android.hardware.Sensor?, accuracy: Int) = Unit
        }
        runCatching { if (sensor != null) sm.registerListener(listener, sensor, android.hardware.SensorManager.SENSOR_DELAY_UI) }
        onDispose { runCatching { sm?.unregisterListener(listener) } }
    }
    val pct = (steps / 15000f).coerceIn(0.05f, 1f)
    Row(modifier = Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(30.dp).clip(CircleShape).background(Color(0xFF10B981).copy(alpha = 0.22f)), contentAlignment = Alignment.Center) {
                Text("⚡", color = Color(0xFF34D399), fontSize = 14.sp)
            }
            Spacer(Modifier.width(8.dp))
            Text(steps.toString(), color = textColor, fontSize = 20.sp, fontWeight = FontWeight.Bold, fontFamily = fontFamily)
        }
        Column(horizontalAlignment = Alignment.End, modifier = Modifier.width(120.dp)) {
            Text("Goal 15,000", color = textColor.copy(alpha = 0.6f), fontSize = 9.sp, fontFamily = fontFamily)
            Spacer(Modifier.height(4.dp))
            Box(modifier = Modifier.fillMaxWidth().height(9.dp).clip(CircleShape).background(Color(0xFF1F2937))) {
                Box(modifier = Modifier.fillMaxWidth(pct).height(9.dp).clip(CircleShape).background(Color(0xFF22C55E)))
            }
        }
    }
}

@Composable
private fun RedDaysBarWidgetContent(title: String, targetIso: String, textColor: Color, fontFamily: FontFamily) {
    val daysLeft = remember(targetIso) {
        runCatching {
            val target = LocalDate.parse(targetIso.trim())
            val today = LocalDate.now()
            val diff = ChronoUnit.DAYS.between(today, target)
            if (diff < 0) ChronoUnit.DAYS.between(today, target.plusYears(1)) else diff
        }.getOrDefault(106L)
    }
    val pct = (1f - (daysLeft.coerceIn(0L, 365L) / 365f)).coerceIn(0.05f, 1f)
    Row(modifier = Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(daysLeft.toString(), color = textColor, fontSize = 28.sp, fontWeight = FontWeight.Black, fontFamily = fontFamily)
            Spacer(Modifier.width(6.dp))
            Column {
                Text("DAYS", color = Color(0xFFEF4444), fontSize = 9.sp, fontWeight = FontWeight.Bold, fontFamily = fontFamily)
                Text("LEFT", color = Color(0xFFEF4444), fontSize = 9.sp, fontWeight = FontWeight.Bold, fontFamily = fontFamily)
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Box(modifier = Modifier.weight(1f).padding(top = 6.dp).height(6.dp).clip(CircleShape).background(Color(0xFF27272A))) {
                    Box(modifier = Modifier.fillMaxWidth(pct).height(6.dp).clip(CircleShape).background(Color(0xFFEF4444)))
                }
                Spacer(Modifier.width(8.dp))
                Text("${(pct * 100).toInt()}%", color = textColor, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = fontFamily)
            }
            Spacer(Modifier.height(4.dp))
            Text("${title.uppercase()} • $targetIso", color = textColor.copy(alpha = 0.72f), fontSize = 9.5.sp, fontFamily = fontFamily, maxLines = 1)
        }
    }
}

@Composable
private fun WeekStripWidgetContent(textColor: Color, fontFamily: FontFamily) {
    val now = rememberNowMillis(60_000L)
    val cal = remember(now) { Calendar.getInstance().apply { timeInMillis = now } }
    val todayDay = cal.get(Calendar.DAY_OF_MONTH)
    val days = remember(todayDay) {
        val labels = listOf("MO", "TU", "WE", "TH", "FR", "SA", "SU")
        (-3..3).map { offset ->
            val c = Calendar.getInstance().apply { add(Calendar.DAY_OF_MONTH, offset) }
            val dow = (c.get(Calendar.DAY_OF_WEEK) + 5) % 7
            Triple(labels[dow], c.get(Calendar.DAY_OF_MONTH), offset == 0)
        }
    }
    Row(modifier = Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceEvenly) {
        days.forEach { (dow, num, isToday) ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(dow, color = if (isToday) Color(0xFFEF4444) else textColor.copy(alpha = 0.6f), fontSize = 9.sp, fontWeight = FontWeight.Bold, fontFamily = fontFamily)
                Spacer(Modifier.height(4.dp))
                Box(
                    modifier = Modifier.size(28.dp).clip(CircleShape).background(if (isToday) Color(0xFFEF4444) else Color.Transparent),
                    contentAlignment = Alignment.Center
                ) {
                    Text(num.toString(), color = if (isToday) Color.White else textColor, fontSize = 13.sp, fontWeight = FontWeight.Bold, fontFamily = fontFamily)
                }
            }
        }
    }
}

@Composable
private fun SquareAnalogClockWidgetContent(textColor: Color) {
    val now = rememberNowMillis(1000L)
    val cal = remember(now) { Calendar.getInstance().apply { timeInMillis = now } }
    val hours = cal.get(Calendar.HOUR) + cal.get(Calendar.MINUTE) / 60f
    val minutes = cal.get(Calendar.MINUTE) + cal.get(Calendar.SECOND) / 60f
    val seconds = cal.get(Calendar.SECOND).toFloat()

    Box(modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(20.dp)).background(Color.Black), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize().padding(10.dp)) {
            val r = minOf(size.width, size.height) / 2f
            val c = Offset(size.width / 2f, size.height / 2f)
            for (i in 0 until 60) {
                val ang = (i * 6.0 - 90.0) * PI / 180.0
                val isMajor = i % 5 == 0
                val inner = r * if (isMajor) 0.78f else 0.88f
                drawLine(
                    color = if (isMajor) Color.White else Color.White.copy(alpha = 0.4f),
                    start = Offset(c.x + inner * cos(ang).toFloat(), c.y + inner * sin(ang).toFloat()),
                    end = Offset(c.x + r * 0.96f * cos(ang).toFloat(), c.y + r * 0.96f * sin(ang).toFloat()),
                    strokeWidth = if (isMajor) 3.5f else 1.5f
                )
            }
            val hA = (hours * 30.0 - 90.0) * PI / 180.0
            drawLine(Color.White, c, Offset(c.x + r * 0.46f * cos(hA).toFloat(), c.y + r * 0.46f * sin(hA).toFloat()), 6f, StrokeCap.Round)
            val mA = (minutes * 6.0 - 90.0) * PI / 180.0
            drawLine(Color.White, c, Offset(c.x + r * 0.72f * cos(mA).toFloat(), c.y + r * 0.72f * sin(mA).toFloat()), 4f, StrokeCap.Round)
            val sA = (seconds * 6.0 - 90.0) * PI / 180.0
            drawLine(Color(0xFFEF4444), c, Offset(c.x + r * 0.82f * cos(sA).toFloat(), c.y + r * 0.82f * sin(sA).toFloat()), 2.5f, StrokeCap.Round)
            drawCircle(Color(0xFFEF4444), 5f, c)
        }
    }
}

@Composable
private fun DotMatrixBatteryWidgetContent(textColor: Color, fontFamily: FontFamily) {
    val context = LocalContext.current
    val now = rememberNowMillis(15_000L)
    val metrics = remember(now) { DeviceMetricsProvider(context).readMetrics() }

    Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.SpaceEvenly) {
        // Real LED dot-matrix battery icon drawn with Canvas
        Canvas(modifier = Modifier.size(46.dp, 62.dp)) {
            val cols = 5
            val rows = 7
            val cellW = size.width / cols
            val cellH = size.height / rows
            val filledRows = ((metrics.batteryLevel / 100f) * rows).toInt().coerceIn(1, rows)
            for (r in 0 until rows) {
                for (c in 0 until cols) {
                    val isBatteryBorder = r == 0 || r == rows - 1 || c == 0 || c == cols - 1
                    val isCap = r == 0 && (c == 0 || c == cols - 1)
                    if (!isCap) {
                        val isLit = (rows - 1 - r) < filledRows
                        drawCircle(
                            color = if (isLit || isBatteryBorder) Color.White else Color.White.copy(alpha = 0.16f),
                            radius = minOf(cellW, cellH) * 0.30f,
                            center = Offset(c * cellW + cellW / 2f, r * cellH + cellH / 2f)
                        )
                    }
                }
            }
        }
        Text("${metrics.batteryLevel}%", color = textColor, fontSize = 18.sp, fontWeight = FontWeight.Bold, fontFamily = fontFamily)
    }
}

@Composable
private fun NeumorphicTogglesWidgetContent(accent: Color, onToggleTorch: () -> Unit) {
    val context = LocalContext.current
    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceEvenly) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            NeoRoundToggle(Icons.Rounded.Wifi, accent) { SystemActionsHelper.openWifiSettings(context) }
            NeoRoundToggle(Icons.Rounded.Bluetooth, accent) { SystemActionsHelper.openBluetoothSettings(context) }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            NeoRoundToggle(Icons.Rounded.FlashlightOn, accent, onToggleTorch)
            NeoRoundToggle(Icons.Rounded.Settings, accent) { SystemActionsHelper.openSystemSettings(context) }
        }
    }
}

@Composable
private fun NeoRoundToggle(icon: androidx.compose.ui.graphics.vector.ImageVector, accent: Color, onClick: () -> Unit) {
    Box(
        modifier = Modifier.size(44.dp).clip(CircleShape)
            .background(Color(0xFF4F5E6B))
            .border(1.dp, Color.White.copy(alpha = 0.22f), CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, null, tint = Color.White, modifier = Modifier.size(20.dp))
    }
}

@Composable
private fun ShortcutCircle(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    accent: Color,
    textColor: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(38.dp)
            .clip(CircleShape)
            .background(accent.copy(alpha = 0.18f))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = label, tint = textColor, modifier = Modifier.size(19.dp))
    }
}
