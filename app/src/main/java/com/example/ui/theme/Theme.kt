package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.DisplaySettings
import com.example.data.FontChoice
import com.example.data.PaletteId
import com.example.data.ThemeMode
import kotlin.math.roundToInt

@Immutable
data class RanahPalette(
    val bg: Color,
    val surf: Color,
    val surfElevated: Color,
    val ink: Color,
    val redup: Color,
    val garis: Color,
    val aksen: Color,
    val isDark: Boolean
)

val LocalRanahPalette = staticCompositionLocalOf {
    RanahPalette(
        bg = Color(0xFFEEF1F5),
        surf = Color(0xFFFFFFFF),
        surfElevated = Color(0xFFF6F8FB),
        ink = Color(0xFF182230),
        redup = Color(0xFF56637A),
        garis = Color(0xFFCBD4E1),
        aksen = Color(0xFF3D4FB8),
        isDark = false
    )
}

val LocalDisplayFont = staticCompositionLocalOf<FontFamily> {
    FontFamily.Serif
}

object RanahPalettes {
    fun swatchColor(id: PaletteId): Color = when (id) {
        PaletteId.KABUT -> Color(0xFF3D4FB8)
        PaletteId.LUMUT -> Color(0xFF2B7A4B)
        PaletteId.ANGGUR -> Color(0xFF833CA0)
        PaletteId.EMAS -> Color(0xFFB5821A)
        PaletteId.LAZUARDI -> Color(0xFF0E7C86)
        PaletteId.SENJA -> Color(0xFFC04B2D)
        PaletteId.BATU -> Color(0xFF474A52)
    }

    fun get(id: PaletteId, dark: Boolean): RanahPalette = when (id) {
        PaletteId.KABUT -> if (!dark) RanahPalette(
            bg = Color(0xFFEEF1F5), surf = Color(0xFFFFFFFF), surfElevated = Color(0xFFF6F8FB),
            ink = Color(0xFF182230), redup = Color(0xFF56637A), garis = Color(0xFFCBD4E1),
            aksen = Color(0xFF3D4FB8), isDark = false
        ) else RanahPalette(
            bg = Color(0xFF111722), surf = Color(0xFF1A2232), surfElevated = Color(0xFF222C40),
            ink = Color(0xFFE7ECF4), redup = Color(0xFF98A6BE), garis = Color(0xFF2D3950),
            aksen = Color(0xFF8E9EFF), isDark = true
        )

        PaletteId.LUMUT -> if (!dark) RanahPalette(
            bg = Color(0xFFECF1ED), surf = Color(0xFFFFFFFF), surfElevated = Color(0xFFF4F8F5),
            ink = Color(0xFF192920), redup = Color(0xFF52695A), garis = Color(0xFFC7D6CA),
            aksen = Color(0xFF2B7A4B), isDark = false
        ) else RanahPalette(
            bg = Color(0xFF101914), surf = Color(0xFF19251E), surfElevated = Color(0xFF213128),
            ink = Color(0xFFE3EEE6), redup = Color(0xFF95B09E), garis = Color(0xFF2A3B30),
            aksen = Color(0xFF6DD49A), isDark = true
        )

        PaletteId.ANGGUR -> if (!dark) RanahPalette(
            bg = Color(0xFFF2EEF5), surf = Color(0xFFFFFFFF), surfElevated = Color(0xFFF9F6FB),
            ink = Color(0xFF281D32), redup = Color(0xFF6A5878), garis = Color(0xFFD6CBE0),
            aksen = Color(0xFF833CA0), isDark = false
        ) else RanahPalette(
            bg = Color(0xFF16101F), surf = Color(0xFF22192E), surfElevated = Color(0xFF2C203B),
            ink = Color(0xFFEDE4F4), redup = Color(0xFFB3A0C4), garis = Color(0xFF39294A),
            aksen = Color(0xFFD39AEA), isDark = true
        )

        PaletteId.EMAS -> if (!dark) RanahPalette(
            bg = Color(0xFFF5F1E8), surf = Color(0xFFFFFDF8), surfElevated = Color(0xFFFAF5EA),
            ink = Color(0xFF2B2214), redup = Color(0xFF726249), garis = Color(0xFFDDD2BC),
            aksen = Color(0xFFB5821A), isDark = false
        ) else RanahPalette(
            bg = Color(0xFF17130C), surf = Color(0xFF221C12), surfElevated = Color(0xFF2C2418),
            ink = Color(0xFFF3EBDC), redup = Color(0xFFB9A88C), garis = Color(0xFF3E3322),
            aksen = Color(0xFFE8B955), isDark = true
        )

        PaletteId.LAZUARDI -> if (!dark) RanahPalette(
            bg = Color(0xFFEBF2F3), surf = Color(0xFFFFFFFF), surfElevated = Color(0xFFF3F9FA),
            ink = Color(0xFF14282B), redup = Color(0xFF4D6B70), garis = Color(0xFFC4D7DA),
            aksen = Color(0xFF0E7C86), isDark = false
        ) else RanahPalette(
            bg = Color(0xFF0E181A), surf = Color(0xFF162427), surfElevated = Color(0xFF1E3034),
            ink = Color(0xFFE2EFF1), redup = Color(0xFF8EAFB4), garis = Color(0xFF273D42),
            aksen = Color(0xFF5AD0DB), isDark = true
        )

        PaletteId.SENJA -> if (!dark) RanahPalette(
            bg = Color(0xFFF6EFEA), surf = Color(0xFFFFFBF8), surfElevated = Color(0xFFFAF3EE),
            ink = Color(0xFF2E1E19), redup = Color(0xFF755B52), garis = Color(0xFFDFCFC6),
            aksen = Color(0xFFC04B2D), isDark = false
        ) else RanahPalette(
            bg = Color(0xFF1A1210), surf = Color(0xFF261A17), surfElevated = Color(0xFF31221E),
            ink = Color(0xFFF4E8E3), redup = Color(0xFFC2A398), garis = Color(0xFF422F2A),
            aksen = Color(0xFFFF8E70), isDark = true
        )

        PaletteId.BATU -> if (!dark) RanahPalette(
            bg = Color(0xFFEFEFF0), surf = Color(0xFFFFFFFF), surfElevated = Color(0xFFF6F6F7),
            ink = Color(0xFF1D1E20), redup = Color(0xFF61646A), garis = Color(0xFFD2D4D8),
            aksen = Color(0xFF474A52), isDark = false
        ) else RanahPalette(
            bg = Color(0xFF141416), surf = Color(0xFF1F1F22), surfElevated = Color(0xFF28282C),
            ink = Color(0xFFECECEE), redup = Color(0xFFA0A3A9), garis = Color(0xFF33343A),
            aksen = Color(0xFFC4C6CE), isDark = true
        )
    }
}

val MarcellusFontFamily = FontFamily(
    Font(R.font.marcellus, FontWeight.Normal)
)

val SourceSans3FontFamily = FontFamily(
    Font(R.font.source_sans_3, FontWeight.Normal),
    Font(R.font.source_sans_3, FontWeight.SemiBold)
)

fun parseHexColor(hex: String, fallback: Color = Color(0xFF3D4FB8)): Color {
    return try {
        val clean = hex.removePrefix("#")
        Color(android.graphics.Color.parseColor("#$clean"))
    } catch (_: IllegalArgumentException) {
        fallback
    }
}

fun mixColor(foreground: Color, background: Color, t: Float): Color {
    val clamped = t.coerceIn(0f, 1f)
    val r = ((foreground.red * 255f) * clamped + (background.red * 255f) * (1f - clamped)).roundToInt().coerceIn(0, 255)
    val g = ((foreground.green * 255f) * clamped + (background.green * 255f) * (1f - clamped)).roundToInt().coerceIn(0, 255)
    val b = ((foreground.blue * 255f) * clamped + (background.blue * 255f) * (1f - clamped)).roundToInt().coerceIn(0, 255)
    return Color(r, g, b)
}

fun contrastTextFor(color: Color): Color {
    val l = 0.299f * color.red + 0.587f * color.green + 0.114f * color.blue
    return if (l > 0.58f) Color(0xFF111827) else Color(0xFFFFFFFF)
}

val HighlightMarkBg = Color(0xFFFFE08A)
val HighlightMarkInk = Color(0xFF1A1A1A)

@Composable
fun RanahKultivasiTheme(
    settings: DisplaySettings,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val useDark = when (settings.mode) {
        ThemeMode.TERANG -> false
        ThemeMode.GELAP -> true
        ThemeMode.SISTEM -> systemDark
    }
    val basePalette = RanahPalettes.get(settings.palet, useDark)
    val palette = if (settings.kontrasTinggi) {
        basePalette.copy(
            redup = mixColor(basePalette.ink, basePalette.redup, 0.45f),
            garis = mixColor(basePalette.ink, basePalette.garis, 0.35f)
        )
    } else {
        basePalette
    }
    val bodyFamily = when (settings.huruf) {
        FontChoice.STANDAR -> SourceSans3FontFamily
        FontChoice.SERIF -> FontFamily.Serif
        FontChoice.SISTEM -> FontFamily.SansSerif
    }
    val base = settings.ukuran.toFloat()
    val lineMult = (settings.jarakBaris / 100f).coerceIn(1.2f, 1.8f)

    val colorScheme = if (useDark) {
        darkColorScheme(
            primary = palette.aksen,
            onPrimary = contrastTextFor(palette.aksen),
            background = palette.bg,
            onBackground = palette.ink,
            surface = palette.surf,
            onSurface = palette.ink,
            surfaceVariant = palette.surfElevated,
            onSurfaceVariant = palette.redup,
            outline = palette.garis
        )
    } else {
        lightColorScheme(
            primary = palette.aksen,
            onPrimary = contrastTextFor(palette.aksen),
            background = palette.bg,
            onBackground = palette.ink,
            surface = palette.surf,
            onSurface = palette.ink,
            surfaceVariant = palette.surfElevated,
            onSurfaceVariant = palette.redup,
            outline = palette.garis
        )
    }

    val typography = Typography(
        displaySmall = TextStyle(
            fontFamily = MarcellusFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = (base * 1.9f).sp,
            lineHeight = (base * 1.9f * 1.15f).sp
        ),
        headlineSmall = TextStyle(
            fontFamily = MarcellusFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = (base * 1.5f).sp,
            lineHeight = (base * 1.5f * 1.2f).sp
        ),
        titleLarge = TextStyle(
            fontFamily = MarcellusFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = (base * 1.3f).sp,
            lineHeight = (base * 1.3f * 1.25f).sp
        ),
        titleMedium = TextStyle(
            fontFamily = MarcellusFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = (base * 1.08f).sp,
            lineHeight = (base * 1.08f * 1.3f).sp
        ),
        bodyLarge = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Normal,
            fontSize = base.sp,
            lineHeight = (base * lineMult).sp
        ),
        bodyMedium = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Normal,
            fontSize = (base * 0.93f).sp,
            lineHeight = (base * 0.93f * (lineMult - 0.06f).coerceAtLeast(1.15f)).sp
        ),
        bodySmall = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Normal,
            fontSize = (base * 0.82f).coerceAtLeast(12f).sp,
            lineHeight = ((base * 0.82f).coerceAtLeast(12f) * (lineMult - 0.1f).coerceAtLeast(1.15f)).sp
        ),
        labelLarge = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = (base * 0.92f).sp,
            lineHeight = (base * 0.92f * 1.2f).sp
        )
    )

    CompositionLocalProvider(
        LocalRanahPalette provides palette,
        LocalDisplayFont provides MarcellusFontFamily
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            content = content
        )
    }
}
