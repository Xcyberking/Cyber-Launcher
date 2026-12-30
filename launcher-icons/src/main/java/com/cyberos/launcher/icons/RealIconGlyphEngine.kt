package com.cyberos.launcher.icons

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Message
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.AlternateEmail
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Contacts
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Newspaper
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.Wallet
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.cyberos.launcher.core.model.BuiltInIconPackStyle

data class RealGlyphSpec(
    val key: String,
    val icon: ImageVector,
    val brandTint: Color,
    val pastelBg: Color
)

/**
 * Maps real Android package names & labels to crisp vector glyph assets so built-in
 * icon packs render cohesive custom artwork — NOT merely a colored square behind raw icons.
 */
object RealIconGlyphEngine {

    private val glyphs = mapOf(
        "phone" to RealGlyphSpec("phone", Icons.Rounded.Call, Color(0xFF22C55E), Color(0xFFDCFCE7)),
        "messages" to RealGlyphSpec("messages", Icons.AutoMirrored.Rounded.Message, Color(0xFF38BDF8), Color(0xFFE0F2FE)),
        "whatsapp" to RealGlyphSpec("whatsapp", Icons.Rounded.ChatBubble, Color(0xFF22C55E), Color(0xFFDCFCE7)),
        "telegram" to RealGlyphSpec("telegram", Icons.Rounded.Send, Color(0xFF38BDF8), Color(0xFFE0F2FE)),
        "instagram" to RealGlyphSpec("instagram", Icons.Rounded.CameraAlt, Color(0xFFEC4899), Color(0xFFFCE7F3)),
        "facebook" to RealGlyphSpec("facebook", Icons.Rounded.Public, Color(0xFF3B82F6), Color(0xFFDBEAFE)),
        "twitter" to RealGlyphSpec("twitter", Icons.Rounded.AlternateEmail, Color(0xFFE2E8F0), Color(0xFFE2E8F0)),
        "discord" to RealGlyphSpec("discord", Icons.Rounded.Forum, Color(0xFF818CF8), Color(0xFFE0E7FF)),
        "chrome" to RealGlyphSpec("chrome", Icons.Rounded.Language, Color(0xFF3B82F6), Color(0xFFDBEAFE)),
        "camera" to RealGlyphSpec("camera", Icons.Rounded.CameraAlt, Color(0xFF94A3B8), Color(0xFFF1F5F9)),
        "photos" to RealGlyphSpec("photos", Icons.Rounded.PhotoLibrary, Color(0xFFF59E0B), Color(0xFFFEF3C7)),
        "youtube" to RealGlyphSpec("youtube", Icons.Rounded.PlayArrow, Color(0xFFEF4444), Color(0xFFFEE2E2)),
        "music" to RealGlyphSpec("music", Icons.Rounded.MusicNote, Color(0xFFFB7185), Color(0xFFFFE4E6)),
        "podcast" to RealGlyphSpec("podcast", Icons.Rounded.Headphones, Color(0xFFA855F7), Color(0xFFF3E8FF)),
        "video" to RealGlyphSpec("video", Icons.Rounded.Movie, Color(0xFFF43F5E), Color(0xFFFFE4E6)),
        "radio" to RealGlyphSpec("radio", Icons.Rounded.Radio, Color(0xFFC084FC), Color(0xFFF3E8FF)),
        "clock" to RealGlyphSpec("clock", Icons.Rounded.Alarm, Color(0xFFFBBF24), Color(0xFFFEF3C7)),
        "calendar" to RealGlyphSpec("calendar", Icons.Rounded.CalendarMonth, Color(0xFFEF4444), Color(0xFFFEE2E2)),
        "calculator" to RealGlyphSpec("calculator", Icons.Rounded.Calculate, Color(0xFF34D399), Color(0xFFD1FAE5)),
        "settings" to RealGlyphSpec("settings", Icons.Rounded.Settings, Color(0xFFCBD5E1), Color(0xFFE2E8F0)),
        "maps" to RealGlyphSpec("maps", Icons.Rounded.Map, Color(0xFF10B981), Color(0xFFD1FAE5)),
        "mail" to RealGlyphSpec("mail", Icons.Rounded.Email, Color(0xFF60A5FA), Color(0xFFDBEAFE)),
        "files" to RealGlyphSpec("files", Icons.Rounded.Folder, Color(0xFF38BDF8), Color(0xFFE0F2FE)),
        "store" to RealGlyphSpec("store", Icons.Rounded.Storefront, Color(0xFF22D3EE), Color(0xFFCFFAFE)),
        "contacts" to RealGlyphSpec("contacts", Icons.Rounded.Contacts, Color(0xFF60A5FA), Color(0xFFDBEAFE)),
        "notes" to RealGlyphSpec("notes", Icons.Rounded.Description, Color(0xFFFACC15), Color(0xFFFEF9C3)),
        "weather" to RealGlyphSpec("weather", Icons.Rounded.Cloud, Color(0xFF38BDF8), Color(0xFFE0F2FE)),
        "recorder" to RealGlyphSpec("recorder", Icons.Rounded.Mic, Color(0xFFF87171), Color(0xFFFEE2E2)),
        "compass" to RealGlyphSpec("compass", Icons.Rounded.Explore, Color(0xFFFB7185), Color(0xFFFFE4E6)),
        "finance" to RealGlyphSpec("finance", Icons.Rounded.AccountBalance, Color(0xFF38BDF8), Color(0xFFE0F2FE)),
        "wallet" to RealGlyphSpec("wallet", Icons.Rounded.Wallet, Color(0xFFA78BFA), Color(0xFFEDE9FE)),
        "shopping" to RealGlyphSpec("shopping", Icons.Rounded.ShoppingBag, Color(0xFFFB923C), Color(0xFFFFEDD5)),
        "game" to RealGlyphSpec("game", Icons.Rounded.SportsEsports, Color(0xFF818CF8), Color(0xFFE0E7FF)),
        "torch" to RealGlyphSpec("torch", Icons.Rounded.FlashlightOn, Color(0xFFFDE047), Color(0xFFFEF9C3)),
        "security" to RealGlyphSpec("security", Icons.Rounded.Security, Color(0xFF34D399), Color(0xFFD1FAE5)),
        "download" to RealGlyphSpec("download", Icons.Rounded.Download, Color(0xFF4ADE80), Color(0xFFDCFCE7)),
        "news" to RealGlyphSpec("news", Icons.Rounded.Newspaper, Color(0xFF94A3B8), Color(0xFFF1F5F9)),
        "terminal" to RealGlyphSpec("terminal", Icons.Rounded.Terminal, Color(0xFF4ADE80), Color(0xFFDCFCE7)),
        "code" to RealGlyphSpec("code", Icons.Rounded.Code, Color(0xFF60A5FA), Color(0xFFDBEAFE))
    )

    fun resolveGlyph(packageName: String, label: String): RealGlyphSpec? {
        val pkg = packageName.lowercase()
        val name = label.lowercase()
        val key = when {
            pkg.contains("whatsapp") || name.contains("whatsapp") -> "whatsapp"
            pkg.contains("telegram") || name.contains("telegram") -> "telegram"
            pkg.contains("instagram") || name.contains("instagram") -> "instagram"
            pkg.contains("facebook") || pkg.contains("katana") || name == "facebook" -> "facebook"
            pkg.contains("twitter") || pkg.contains("x.android") || name == "x" -> "twitter"
            pkg.contains("discord") || name.contains("discord") -> "discord"
            pkg.contains("youtube") || name.contains("youtube") -> "youtube"
            pkg.contains("spotify") || pkg.contains("music") || name.contains("music") -> "music"
            pkg.contains("podcast") -> "podcast"
            pkg.contains("netflix") || pkg.contains("vlc") || pkg.contains("video") || name.contains("movies") -> "video"
            pkg.contains("radio") || pkg.contains("fmradio") -> "radio"
            pkg.contains("dialer") || pkg.contains("telecom") || pkg.contains("phone") || name == "phone" -> "phone"
            pkg.contains("messaging") || pkg.contains("mms") || name.contains("messages") || name == "sms" -> "messages"
            pkg.contains("contacts") || name.contains("contacts") -> "contacts"
            pkg.contains("chrome") || pkg.contains("browser") || pkg.contains("firefox") || pkg.contains("opera") || pkg.contains("brave") -> "chrome"
            pkg.contains("camera") || name.contains("camera") -> "camera"
            pkg.contains("gallery") || pkg.contains("photos") || name.contains("gallery") || name.contains("photos") -> "photos"
            pkg.contains("deskclock") || pkg.contains("clock") || pkg.contains("alarm") || name.contains("clock") -> "clock"
            pkg.contains("calendar") || name.contains("calendar") -> "calendar"
            pkg.contains("calculator") || name.contains("calculator") -> "calculator"
            pkg.contains("settings") || name.contains("settings") -> "settings"
            pkg.contains("maps") || name.contains("maps") -> "maps"
            pkg.contains("gmail") || pkg.contains("mail") || pkg.contains("outlook") -> "mail"
            pkg.contains("documentsui") || pkg.contains("filemanager") || pkg.contains("files") || name.contains("files") -> "files"
            pkg.contains("vending") || pkg.contains("store") || name.contains("play store") -> "store"
            pkg.contains("notes") || pkg.contains("keep") || pkg.contains("notion") || name.contains("notes") -> "notes"
            pkg.contains("weather") || name.contains("weather") -> "weather"
            pkg.contains("recorder") || pkg.contains("soundrec") -> "recorder"
            pkg.contains("compass") || name.contains("compass") -> "compass"
            pkg.contains("wallet") || pkg.contains("pay") || pkg.contains("phonepe") || pkg.contains("paytm") -> "wallet"
            pkg.contains("bank") || pkg.contains("finance") -> "finance"
            pkg.contains("amazon") || pkg.contains("flipkart") || pkg.contains("shop") || pkg.contains("myntra") -> "shopping"
            pkg.contains("game") || pkg.contains("chess") || pkg.contains("roblox") || pkg.contains("minecraft") -> "game"
            pkg.contains("torch") || pkg.contains("flashlight") -> "torch"
            pkg.contains("security") || pkg.contains("antivirus") -> "security"
            pkg.contains("download") -> "download"
            pkg.contains("news") -> "news"
            pkg.contains("termux") || pkg.contains("terminal") -> "terminal"
            pkg.contains("github") || pkg.contains("nothing") || pkg.contains("code") -> "code"
            else -> null
        }
        return key?.let { glyphs[it] }
    }

    fun mappedGlyphCount(): Int = glyphs.size

    fun iconTintForStyle(
        style: BuiltInIconPackStyle,
        glyph: RealGlyphSpec,
        accentColor: Color
    ): Color = when (style) {
        BuiltInIconPackStyle.IOS_DARK_GLASS -> glyph.brandTint
        BuiltInIconPackStyle.RAINBOW_DARK -> glyph.brandTint
        BuiltInIconPackStyle.MONOCHROME -> Color(0xFFF1F5F9)
        BuiltInIconPackStyle.PASTEL_GLASS -> glyph.brandTint
        BuiltInIconPackStyle.SAGE_MINT -> Color(0xFF6EE7B7)
        BuiltInIconPackStyle.NEON_CYBER -> Color(0xFF38BDF8)
        BuiltInIconPackStyle.PURE_AMOLED -> Color.White
        BuiltInIconPackStyle.NOTHING_DOTS -> Color.White
        BuiltInIconPackStyle.EMERALD_HEX -> glyph.brandTint
        BuiltInIconPackStyle.SLATE_NEO -> Color(0xFFE2E8F0)
        BuiltInIconPackStyle.MATTE_CARBON -> glyph.brandTint
        BuiltInIconPackStyle.SYSTEM -> accentColor
    }
}
