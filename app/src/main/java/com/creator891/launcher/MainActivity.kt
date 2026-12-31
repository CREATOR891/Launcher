package com.creator891.launcher

import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.ColorMatrixColorFilter
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private data class LauncherApp(
    val label: String,
    val packageName: String,
    val icon: Bitmap
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MyLauncher() }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MyLauncher() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val prefs = remember { context.getSharedPreferences("launcher_settings", 0) }

    var iconShape by remember { mutableStateOf(prefs.getString("shape", "Squircle") ?: "Squircle") }
    var iconSize by remember { mutableStateOf(prefs.getInt("icon_size", 58)) }
    var columns by remember { mutableStateOf(prefs.getInt("columns", 4)) }
    var labels by remember { mutableStateOf(prefs.getBoolean("labels", true)) }
    var iconMode by remember { mutableStateOf(prefs.getString("icon_mode", "Original") ?: "Original") }
    var accentHex by remember { mutableStateOf(prefs.getString("accent", "#55C8FF") ?: "#55C8FF") }
    var clockStyle by remember { mutableStateOf(prefs.getString("clock_style", "Two lines") ?: "Two lines") }
    var clockFont by remember { mutableStateOf(prefs.getString("clock_font", "Sans") ?: "Sans") }
    var clockColorHex by remember { mutableStateOf(prefs.getString("clock_color", "#FFFFFF") ?: "#FFFFFF") }
    var showSettings by remember { mutableStateOf(false) }
    var drawerOpen by remember { mutableStateOf(false) }
    var search by remember { mutableStateOf("") }
    var currentTime by remember { mutableStateOf(Date()) }
    val apps = remember { mutableStateListOf<LauncherApp>() }

    fun save(key: String, value: Any) {
        prefs.edit().apply {
            when (value) {
                is String -> putString(key, value)
                is Int -> putInt(key, value)
                is Boolean -> putBoolean(key, value)
            }
        }.apply()
    }

    LaunchedEffect(Unit) {
        while (true) {
            currentTime = Date()
            delay(1000)
        }
    }

    LaunchedEffect(Unit) {
        val loaded = withContext(Dispatchers.IO) {
            val pm = context.packageManager
            val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(intent, PackageManager.MATCH_ALL)
                .distinctBy { it.activityInfo.packageName }
                .filter { it.activityInfo.packageName != context.packageName }
                .mapNotNull { info ->
                    try {
                        val drawable = info.loadIcon(pm)
                        LauncherApp(
                            info.loadLabel(pm).toString(),
                            info.activityInfo.packageName,
                            drawable.toBitmapSafe()
                        )
                    } catch (_: Exception) { null }
                }.sortedBy { it.label.lowercase(Locale.getDefault()) }
        }
        apps.clear()
        apps.addAll(loaded)
    }

    val filteredApps = apps.filter { it.label.contains(search, ignoreCase = true) }

    MaterialTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF071426))
                .pointerInput(drawerOpen) {
                    detectVerticalDragGestures { _, dragAmount ->
                        if (dragAmount < -12f) drawerOpen = true
                    }
                }
                .combinedClickable(
                    onClick = { },
                    onLongClick = { showSettings = true }
                )
                .padding(horizontal = 18.dp, vertical = 24.dp)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("MY", color = Color(0xFF70D5FF), fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Text("LAUNCHER", color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp, letterSpacing = 3.sp)
                }

                Spacer(Modifier.height(28.dp))
                ClockWidget(
                    date = currentTime,
                    style = clockStyle,
                    font = clockFont,
                    color = parseColor(clockColorHex, Color.White)
                )
                Spacer(Modifier.height(26.dp))

                Text(
                    if (drawerOpen) "Все приложения" else "Приложения",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(10.dp))
                TextField(
                    value = search,
                    onValueChange = { search = it; drawerOpen = true },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Поиск приложений") },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp)
                )
                Spacer(Modifier.height(12.dp))

                LazyVerticalGrid(
                    columns = GridCells.Fixed(columns.coerceIn(3, 6)),
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(filteredApps, key = { it.packageName }) { app ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .combinedClickable(
                                    onClick = {
                                        val launch = context.packageManager.getLaunchIntentForPackage(app.packageName)
                                        if (launch != null) context.startActivity(launch)
                                    },
                                    onLongClick = { showSettings = true }
                                )
                                .padding(vertical = 5.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            val iconColorFilter = when (iconMode) {
                                "Monochrome" -> ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) })
                                "Tinted" -> ColorFilter.tint(parseColor(accentHex, Color(0xFF55C8FF)), BlendMode.Modulate)
                                else -> null
                            }
                            Box(
                                modifier = Modifier
                                    .size(iconSize.dp)
                                    .clip(iconShape(iconShape))
                                    .background(parseColor(accentHex, Color(0xFF55C8FF)).copy(alpha = 0.12f)),
                                contentAlignment = Alignment.Center
                            ) {
                                androidx.compose.foundation.Image(
                                    bitmap = app.icon.asImageBitmap(),
                                    contentDescription = app.label,
                                    modifier = Modifier.fillMaxSize().padding(4.dp),
                                    colorFilter = iconColorFilter
                                )
                            }
                            if (labels) {
                                Spacer(Modifier.height(5.dp))
                                Text(
                                    app.label,
                                    color = Color.White.copy(alpha = 0.92f),
                                    fontSize = 11.sp,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            if (showSettings) {
                SettingsDialog(
                    iconShape, { iconShape = it; save("shape", it) },
                    iconSize, { iconSize = it; save("icon_size", it) },
                    columns, { columns = it; save("columns", it) },
                    labels, { labels = it; save("labels", it) },
                    iconMode, { iconMode = it; save("icon_mode", it) },
                    accentHex, { accentHex = it; save("accent", it) },
                    clockStyle, { clockStyle = it; save("clock_style", it) },
                    clockFont, { clockFont = it; save("clock_font", it) },
                    clockColorHex, { clockColorHex = it; save("clock_color", it) },
                    onClose = { showSettings = false }
                )
            }
        }
    }
}

@Composable
private fun ClockWidget(date: Date, style: String, font: String, color: Color) {
    val time = SimpleDateFormat("HH:mm", Locale.getDefault()).format(date)
    val day = SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()).format(date)
    val family = if (font == "Mono") FontFamily.Monospace else FontFamily.SansSerif
    val weight = if (style == "Bold") FontWeight.Black else FontWeight.Light
    val clockText = if (style == "One line") "$time   $day" else time
    val capsule = style == "Capsule"
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (capsule) Modifier.clip(CircleShape).background(Color.White.copy(alpha = 0.10f)).padding(18.dp) else Modifier),
        contentAlignment = Alignment.CenterStart
    ) {
        Column(horizontalAlignment = Alignment.Start) {
            Text(
                clockText,
                color = color,
                fontSize = if (style == "One line") 26.sp else 54.sp,
                fontFamily = family,
                fontWeight = weight,
                letterSpacing = if (style == "Thin") 3.sp else 0.sp
            )
            if (style != "One line") {
                Text(day, color = color.copy(alpha = 0.65f), fontSize = 13.sp, letterSpacing = 1.sp)
            }
            if (style == "Outline") {
                Text("OUTLINE STYLE PREVIEW", color = color.copy(alpha = 0.55f), fontSize = 9.sp)
            }
            if (style == "Neon") {
                Text("NEON GLOW PREVIEW", color = color.copy(alpha = 0.75f), fontSize = 9.sp)
            }
        }
    }
}

@Composable
private fun SettingsDialog(
    shape: String, onShape: (String) -> Unit,
    size: Int, onSize: (Int) -> Unit,
    columns: Int, onColumns: (Int) -> Unit,
    labels: Boolean, onLabels: (Boolean) -> Unit,
    mode: String, onMode: (String) -> Unit,
    accent: String, onAccent: (String) -> Unit,
    clockStyle: String, onClockStyle: (String) -> Unit,
    clockFont: String, onClockFont: (String) -> Unit,
    clockColor: String, onClockColor: (String) -> Unit,
    onClose: () -> Unit
) {
    val shapes = listOf("Circle", "Square", "Rounded square", "Squircle", "Teardrop", "Leaf", "Hexagon", "Octagon", "Flower", "Diamond", "Original")
    val modes = listOf("Original", "Monochrome", "Tinted")
    val clockStyles = listOf("Two lines", "One line", "Thin", "Bold", "Outline", "Neon", "Capsule", "Pixel", "Analog")
    val colors = listOf("#55C8FF", "#8B7CFF", "#36D6A0", "#FFB45E", "#FF6F91", "#FFFFFF", "#F2D35E")
    AlertDialog(
        onDismissRequest = onClose,
        title = { Text("Настройки My Launcher") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(540.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Форма иконок", fontWeight = FontWeight.Bold)
                ChoiceList(shapes, shape, onShape)
                Text("Размер иконок: $size dp", fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(48, 54, 58, 64, 70).forEach { Button(onClick = { onSize(it) }) { Text("$it") } }
                }
                Text("Колонки: $columns", fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    (3..6).forEach { OutlinedButton(onClick = { onColumns(it) }) { Text("$it") } }
                }
                OutlinedButton(onClick = { onLabels(!labels) }, modifier = Modifier.fillMaxWidth()) {
                    Text(if (labels) "Скрыть подписи" else "Показывать подписи")
                }
                Text("Режим иконок", fontWeight = FontWeight.Bold)
                ChoiceList(modes, mode, onMode)
                Text("Цвет иконок", fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    colors.forEach { hex ->
                        Button(
                            onClick = { onAccent(hex) },
                            modifier = Modifier.size(38.dp),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)
                        ) { Text("●", color = parseColor(hex, Color.White)) }
                    }
                }
                Text("Свой цвет RGB / HEX", fontWeight = FontWeight.Bold)
                var customColor by remember(accent) { mutableStateOf(accent) }
                TextField(value = customColor, onValueChange = { customColor = it }, singleLine = true)
                OutlinedButton(onClick = { if (customColor.matches(Regex("#[0-9A-Fa-f]{6}"))) onAccent(customColor) }) {
                    Text("Применить цвет")
                }
                Spacer(Modifier.height(4.dp))
                Text("Стиль часов", fontWeight = FontWeight.Bold)
                ChoiceList(clockStyles, clockStyle, onClockStyle)
                Text("Шрифт цифр", fontWeight = FontWeight.Bold)
                ChoiceList(listOf("Sans", "Mono"), clockFont, onClockFont)
                Text("Цвет часов", fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    listOf("#FFFFFF", "#55C8FF", "#8B7CFF", "#36D6A0", "#FFB45E").forEach { hex ->
                        Button(
                            onClick = { onClockColor(hex) },
                            modifier = Modifier.size(38.dp),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)
                        ) { Text("●", color = parseColor(hex, Color.White)) }
                    }
                }
                Text("Предпросмотр часов", fontWeight = FontWeight.Bold)
                Surface(color = Color(0xFF071426), shape = RoundedCornerShape(16.dp)) {
                    ClockWidget(Date(), clockStyle, clockFont, parseColor(clockColor, Color.White))
                }
                Text("Нажми «Готово», чтобы закрыть настройки. Изменения сохраняются автоматически.", fontSize = 12.sp)
            }
        },
        confirmButton = { Button(onClick = onClose) { Text("Готово") } }
    )
}

@Composable
private fun ChoiceList(options: List<String>, selected: String, onSelect: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        options.chunked(2).forEach { rowOptions ->
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                rowOptions.forEach { option ->
                    if (option == selected) {
                        Button(onClick = { onSelect(option) }) { Text(option) }
                    } else {
                        OutlinedButton(onClick = { onSelect(option) }) { Text(option) }
                    }
                }
            }
        }
    }
}

private fun iconShape(name: String): Shape = when (name) {
    "Circle" -> CircleShape
    "Square" -> RoundedCornerShape(0.dp)
    "Rounded square" -> RoundedCornerShape(18.dp)
    "Squircle" -> RoundedCornerShape(30.dp)
    "Original" -> RoundedCornerShape(12.dp)
    "Diamond" -> GenericShape { size, _ ->
        moveTo(size.width / 2f, 0f); lineTo(size.width, size.height / 2f)
        lineTo(size.width / 2f, size.height); lineTo(0f, size.height / 2f); close()
    }
    "Hexagon" -> polygonShape(6)
    "Octagon" -> polygonShape(8)
    "Flower" -> GenericShape { size, _ ->
        val cx = size.width / 2f; val cy = size.height / 2f
        val radius = minOf(size.width, size.height) / 2f
        for (i in 0 until 32) {
            val angle = (Math.PI * 2.0 * i / 32.0) - Math.PI / 2.0
            val r = radius * if (i % 4 < 2) 1f else 0.82f
            val x = cx + kotlin.math.cos(angle).toFloat() * r
            val y = cy + kotlin.math.sin(angle).toFloat() * r
            if (i == 0) moveTo(x, y) else lineTo(x, y)
        }
        close()
    }
    "Teardrop" -> GenericShape { size, _ ->
        moveTo(size.width * 0.5f, 0f)
        cubicTo(size.width * 1.12f, size.height * 0.25f, size.width, size.height * 0.9f, size.width * 0.5f, size.height)
        cubicTo(0f, size.height * 0.9f, -size.width * 0.12f, size.height * 0.25f, size.width * 0.5f, 0f)
        close()
    }
    "Leaf" -> GenericShape { size, _ ->
        moveTo(size.width * 0.5f, 0f)
        cubicTo(size.width * 1.1f, size.height * 0.2f, size.width * 0.85f, size.height, size.width * 0.5f, size.height)
        lineTo(0f, size.height * 0.25f)
        close()
    }
    else -> RoundedCornerShape(24.dp)
}

private fun polygonShape(sides: Int): Shape = GenericShape { size, _ ->
    val cx = size.width / 2f
    val cy = size.height / 2f
    val radius = minOf(size.width, size.height) / 2f
    for (i in 0 until sides) {
        val angle = (Math.PI * 2.0 * i / sides) - Math.PI / 2.0
        val x = cx + kotlin.math.cos(angle).toFloat() * radius
        val y = cy + kotlin.math.sin(angle).toFloat() * radius
        if (i == 0) moveTo(x, y) else lineTo(x, y)
    }
    close()
}

private fun parseColor(hex: String, fallback: Color): Color =
    try { Color(android.graphics.Color.parseColor(hex)) } catch (_: Exception) { fallback }

private fun Drawable.toBitmapSafe(): Bitmap {
    val width = intrinsicWidth.coerceAtLeast(1)
    val height = intrinsicHeight.coerceAtLeast(1)
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    setBounds(0, 0, canvas.width, canvas.height)
    draw(canvas)
    return bitmap
}
