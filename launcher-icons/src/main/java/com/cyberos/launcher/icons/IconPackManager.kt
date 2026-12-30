package com.cyberos.launcher.icons

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Build
import android.util.Xml
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cyberos.launcher.core.model.AppInfo
import com.cyberos.launcher.core.model.BuiltInIconPackStyle
import com.cyberos.launcher.core.model.IconShape
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.xmlpull.v1.XmlPullParser
import java.io.File
import java.io.InputStream
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

data class InstalledIconPack(
    val packageName: String,
    val label: String,
    val previewIcon: Drawable? = null
)

class IconPackManager(private val context: Context) {

    private val pm: PackageManager = context.packageManager
    private val cacheLock = Any()
    private var cachedPackPkg: String? = null
    private var cachedMappings: Map<String, String> = emptyMap()
    private var cachedResources: Resources? = null

    fun discoverIconPacks(): List<InstalledIconPack> {
        val actions = listOf(
            "org.adw.launcher.THEMES",
            "com.novalauncher.THEME",
            "com.gau.go.launcherex.theme",
            "com.anddoes.launcher.THEME"
        )
        val seen = linkedMapOf<String, InstalledIconPack>()
        for (action in actions) {
            val intent = Intent(action)
            val resolved = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                pm.queryIntentActivities(intent, 0)
            }
            for (ri in resolved) {
                val pkg = ri.activityInfo.packageName
                if (pkg !in seen) {
                    val label = runCatching { ri.loadLabel(pm).toString() }.getOrDefault(pkg)
                    val icon = runCatching { ri.loadIcon(pm) }.getOrNull()
                    seen[pkg] = InstalledIconPack(pkg, label, icon)
                }
            }
        }
        return seen.values.sortedBy { it.label.lowercase() }
    }

    fun resolveIconBitmap(
        app: AppInfo,
        iconPackPackage: String,
        customIconPath: String? = null
    ): Bitmap? {
        if (!customIconPath.isNullOrBlank()) {
            val file = File(customIconPath)
            if (file.exists()) {
                runCatching { BitmapFactory.decodeFile(file.absolutePath) }.getOrNull()?.let { return it }
            }
        }

        if (iconPackPackage.isNotBlank()) {
            loadFromIconPack(iconPackPackage, app.packageName, app.activityName)?.let { return drawableToBitmap(it) }
        }

        return app.icon?.let { drawableToBitmap(it) }
    }

    suspend fun saveCustomAppIcon(componentKey: String, uri: Uri): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val dir = File(context.filesDir, "custom_icons").apply { mkdirs() }
            val safeName = componentKey.replace(Regex("[^a-zA-Z0-9._-]"), "_")
            val target = File(dir, "$safeName.png")
            val bitmap = context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream)
            } ?: error("Failed to decode selected image")
            val scaled = Bitmap.createScaledBitmap(bitmap, 256, 256, true)
            target.outputStream().use { out ->
                scaled.compress(Bitmap.CompressFormat.PNG, 95, out)
            }
            target.absolutePath
        }
    }

    fun clearCachedPack() {
        synchronized(cacheLock) {
            cachedPackPkg = null
            cachedMappings = emptyMap()
            cachedResources = null
        }
    }

    private fun loadFromIconPack(packPkg: String, appPkg: String, appCls: String): Drawable? {
        synchronized(cacheLock) {
            if (cachedPackPkg != packPkg) {
                cachedPackPkg = packPkg
                cachedResources = runCatching { pm.getResourcesForApplication(packPkg) }.getOrNull()
                cachedMappings = cachedResources?.let { parseAppFilter(it, packPkg) }.orEmpty()
            }
            val res = cachedResources ?: return null
            val key = "ComponentInfo{$appPkg/$appCls}"
            val drawableName = cachedMappings[key]
                ?: cachedMappings.entries.firstOrNull { it.key.startsWith("ComponentInfo{$appPkg/") }?.value
                ?: return null
            val resId = res.getIdentifier(drawableName, "drawable", packPkg)
            if (resId == 0) return null
            return runCatching { res.getDrawable(resId, null) }.getOrNull()
        }
    }

    private fun parseAppFilter(res: Resources, pkg: String): Map<String, String> {
        val xmlResId = res.getIdentifier("appfilter", "xml", pkg)
        if (xmlResId != 0) {
            return runCatching {
                val parser = res.getXml(xmlResId)
                parseAppFilterXml(parser)
            }.getOrDefault(emptyMap())
        }
        return runCatching {
            res.assets.open("appfilter.xml").use { stream ->
                parseAppFilterStream(stream)
            }
        }.getOrDefault(emptyMap())
    }

    companion object {
        fun parseAppFilterStream(input: InputStream): Map<String, String> {
            val parser = Xml.newPullParser()
            parser.setInput(input, "UTF-8")
            return parseAppFilterXml(parser)
        }

        fun parseAppFilterXml(parser: XmlPullParser): Map<String, String> {
            val map = mutableMapOf<String, String>()
            var event = parser.eventType
            while (event != XmlPullParser.END_DOCUMENT) {
                if (event == XmlPullParser.START_TAG && parser.name == "item") {
                    val component = parser.getAttributeValue(null, "component")
                    val drawable = parser.getAttributeValue(null, "drawable")
                    if (!component.isNullOrBlank() && !drawable.isNullOrBlank()) {
                        map[component] = drawable
                    }
                }
                event = parser.next()
            }
            return map
        }

        fun shapeFor(iconShape: IconShape): Shape {
            return when (iconShape) {
                IconShape.CIRCLE -> CircleShape
                IconShape.SQUIRCLE -> RoundedCornerShape(percent = 28)
                IconShape.ROUNDED_SQUARE -> RoundedCornerShape(percent = 20)
                IconShape.SQUARE -> RoundedCornerShape(percent = 6)
                IconShape.TEARDROP -> RoundedCornerShape(
                    topStartPercent = 50,
                    topEndPercent = 50,
                    bottomEndPercent = 50,
                    bottomStartPercent = 12
                )
                IconShape.HEXAGON -> GenericShape { size, _ ->
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val r = minOf(cx, cy)
                    for (i in 0 until 6) {
                        val angle = (PI / 3.0) * i - PI / 2.0
                        val x = cx + r * cos(angle).toFloat()
                        val y = cy + r * sin(angle).toFloat()
                        if (i == 0) moveTo(x, y) else lineTo(x, y)
                    }
                    close()
                }
            }
        }

        fun drawableToBitmap(drawable: Drawable): Bitmap {
            if (drawable is BitmapDrawable && drawable.bitmap != null) {
                return drawable.bitmap
            }
            val w = drawable.intrinsicWidth.takeIf { it > 0 } ?: 144
            val h = drawable.intrinsicHeight.takeIf { it > 0 } ?: 144
            val bitmap = Bitmap.createBitmap(w.coerceAtMost(256), h.coerceAtMost(256), Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            drawable.setBounds(0, 0, canvas.width, canvas.height)
            drawable.draw(canvas)
            return bitmap
        }
    }
}

@Composable
fun CyberAppIcon(
    app: AppInfo,
    size: Dp,
    iconShape: IconShape,
    iconPackManager: IconPackManager? = null,
    iconPackPackage: String = "",
    builtInStyle: BuiltInIconPackStyle = BuiltInIconPackStyle.IOS_DARK_GLASS,
    customIconPath: String? = null,
    badgeCount: Int = 0,
    accentColor: Color = Color(0xFF2563EB),
    modifier: Modifier = Modifier
) {
    val shape = remember(iconShape) { IconPackManager.shapeFor(iconShape) }
    val bitmap = remember(app.componentKey, iconPackPackage, customIconPath, app.icon) {
        if (iconPackManager != null) {
            iconPackManager.resolveIconBitmap(app, iconPackPackage, customIconPath)
        } else {
            app.icon?.let { IconPackManager.drawableToBitmap(it) }
        }
    }

    val backgroundBrush = remember(builtInStyle, accentColor) {
        when (builtInStyle) {
            BuiltInIconPackStyle.IOS_DARK_GLASS -> Brush.verticalGradient(
                listOf(Color(0xFF262A33), Color(0xFF101216), Color(0xFF07080A))
            )
            BuiltInIconPackStyle.RAINBOW_DARK -> Brush.linearGradient(
                listOf(Color(0xFF111114), Color(0xFF050507))
            )
            BuiltInIconPackStyle.MONOCHROME -> Brush.verticalGradient(
                listOf(Color(0xFF1F2229), Color(0xFF0D0F12))
            )
            BuiltInIconPackStyle.PASTEL_GLASS -> Brush.linearGradient(
                listOf(Color(0xFFE0E7FF), Color(0xFFF5F3FF))
            )
            BuiltInIconPackStyle.SAGE_MINT -> Brush.linearGradient(
                listOf(Color(0xFF1B2B22), Color(0xFF0F1914))
            )
            BuiltInIconPackStyle.NEON_CYBER -> Brush.linearGradient(
                listOf(Color(0xFF06152D), Color(0xFF020612))
            )
            BuiltInIconPackStyle.SYSTEM -> Brush.linearGradient(
                listOf(Color(0xFF141B29), Color(0xFF0A0F1A))
            )
        }
    }

    val borderBrush = remember(builtInStyle, accentColor) {
        when (builtInStyle) {
            BuiltInIconPackStyle.RAINBOW_DARK -> Brush.sweepGradient(
                listOf(
                    Color(0xFFFF4D6D),
                    Color(0xFFFFA500),
                    Color(0xFFFACC15),
                    Color(0xFF22C55E),
                    Color(0xFF38BDF8),
                    Color(0xFF6366F1),
                    Color(0xFFD946EF),
                    Color(0xFFFF4D6D)
                )
            )
            BuiltInIconPackStyle.IOS_DARK_GLASS -> Brush.verticalGradient(
                listOf(Color.White.copy(alpha = 0.28f), Color.White.copy(alpha = 0.06f))
            )
            BuiltInIconPackStyle.NEON_CYBER -> Brush.linearGradient(
                listOf(accentColor, Color(0xFF38BDF8), accentColor.copy(alpha = 0.4f))
            )
            BuiltInIconPackStyle.SAGE_MINT -> Brush.verticalGradient(
                listOf(Color(0xFF86EFAC).copy(alpha = 0.55f), Color(0xFF3F624D).copy(alpha = 0.35f))
            )
            BuiltInIconPackStyle.PASTEL_GLASS -> Brush.verticalGradient(
                listOf(Color.White.copy(alpha = 0.9f), Color(0xFF818CF8).copy(alpha = 0.4f))
            )
            BuiltInIconPackStyle.MONOCHROME -> Brush.verticalGradient(
                listOf(Color.White.copy(alpha = 0.22f), Color.White.copy(alpha = 0.04f))
            )
            BuiltInIconPackStyle.SYSTEM -> Brush.verticalGradient(
                listOf(Color.White.copy(alpha = 0.08f), Color.Transparent)
            )
        }
    }

    val colorFilter = remember(builtInStyle) {
        when (builtInStyle) {
            BuiltInIconPackStyle.MONOCHROME -> ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) })
            BuiltInIconPackStyle.IOS_DARK_GLASS -> ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0.88f) })
            else -> null
        }
    }

    val borderWidth = when (builtInStyle) {
        BuiltInIconPackStyle.RAINBOW_DARK -> 2.dp
        BuiltInIconPackStyle.NEON_CYBER -> 1.5.dp
        BuiltInIconPackStyle.IOS_DARK_GLASS, BuiltInIconPackStyle.SAGE_MINT -> 1.dp
        else -> 0.75.dp
    }

    val innerPadding = when {
        customIconPath != null || iconPackPackage.isNotBlank() -> 0.dp
        builtInStyle == BuiltInIconPackStyle.SYSTEM -> 0.dp
        builtInStyle == BuiltInIconPackStyle.IOS_DARK_GLASS ||
            builtInStyle == BuiltInIconPackStyle.RAINBOW_DARK ||
            builtInStyle == BuiltInIconPackStyle.NEON_CYBER ||
            builtInStyle == BuiltInIconPackStyle.SAGE_MINT -> (size * 0.14f)
        builtInStyle == BuiltInIconPackStyle.PASTEL_GLASS -> (size * 0.12f)
        else -> (size * 0.10f)
    }

    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(shape)
                .background(backgroundBrush)
                .border(borderWidth, borderBrush, shape),
            contentAlignment = Alignment.Center
        ) {
            if (bitmap != null) {
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = app.displayLabel,
                    contentScale = ContentScale.Crop,
                    colorFilter = colorFilter,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .clip(if (innerPadding > 0.dp) RoundedCornerShape(percent = 24) else shape)
                )
            } else {
                Text(
                    text = app.displayLabel.take(2).uppercase(),
                    color = accentColor,
                    fontWeight = FontWeight.Bold,
                    fontSize = (size.value * 0.34f).sp
                )
            }
        }

        // Live Red Notification Badge Pill (iOS / Cyber style)
        if (badgeCount > 0) {
            val badgeText = if (badgeCount > 99) "99+" else badgeCount.toString()
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 5.dp, y = (-4).dp)
                    .clip(CircleShape)
                    .background(Color(0xFFEF4444))
                    .border(1.2.dp, Color(0xFF0A0A0D), CircleShape)
                    .padding(horizontal = if (badgeText.length > 1) 5.dp else 4.dp, vertical = 1.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = badgeText,
                    color = Color.White,
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 11.sp
                )
            }
        }
    }
}
