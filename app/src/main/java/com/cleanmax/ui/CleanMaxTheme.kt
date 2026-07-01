package com.cleanmax.ui

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.shape.RoundedCornerShape

private val CleanMaxLightColors = lightColorScheme(
    primary = Color(0xFF006D5B),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFA7F2DF),
    onPrimaryContainer = Color(0xFF002018),
    secondary = Color(0xFF4E5F93),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDCE4FF),
    onSecondaryContainer = Color(0xFF071A4C),
    tertiary = Color(0xFF8A4B18),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFDCC2),
    onTertiaryContainer = Color(0xFF2D1600),
    background = Color(0xFFF6F8FB),
    onBackground = Color(0xFF171C20),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF171C20),
    surfaceVariant = Color(0xFFE0E7EA),
    onSurfaceVariant = Color(0xFF424B50),
    outline = Color(0xFF748188),
    outlineVariant = Color(0xFFC3CCD1),
    error = Color(0xFFBA1A1A)
)

private val CleanMaxDarkColors = darkColorScheme(
    primary = Color(0xFF8AD5C4),
    onPrimary = Color(0xFF00382E),
    primaryContainer = Color(0xFF005143),
    onPrimaryContainer = Color(0xFFA7F2DF),
    secondary = Color(0xFFB8C4EA),
    onSecondary = Color(0xFF202F61),
    secondaryContainer = Color(0xFF374679),
    onSecondaryContainer = Color(0xFFDCE4FF),
    tertiary = Color(0xFFFFB77D),
    onTertiary = Color(0xFF4C2700),
    tertiaryContainer = Color(0xFF6C3908),
    onTertiaryContainer = Color(0xFFFFDCC2),
    background = Color(0xFF101417),
    onBackground = Color(0xFFE0E3E6),
    surface = Color(0xFF171C20),
    onSurface = Color(0xFFE0E3E6),
    surfaceVariant = Color(0xFF424B50),
    onSurfaceVariant = Color(0xFFC0C9CE),
    outline = Color(0xFF8A949A),
    outlineVariant = Color(0xFF424B50),
    error = Color(0xFFFFB4AB)
)

private val CleanMaxShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(8.dp),
    large = RoundedCornerShape(8.dp),
    extraLarge = RoundedCornerShape(8.dp)
)

private val CleanMaxTypography = Typography(
    headlineSmall = Typography().headlineSmall.copy(
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 32.sp
    ),
    titleLarge = Typography().titleLarge.copy(fontWeight = FontWeight.SemiBold),
    titleMedium = Typography().titleMedium.copy(fontWeight = FontWeight.SemiBold),
    labelLarge = Typography().labelLarge.copy(fontWeight = FontWeight.SemiBold)
)

@Composable
fun CleanMaxTheme(content: @Composable () -> Unit) {
    val darkTheme = isSystemInDarkTheme()
    val context = LocalContext.current
    val colorScheme = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    } else {
        if (darkTheme) CleanMaxDarkColors else CleanMaxLightColors
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = CleanMaxTypography,
        shapes = CleanMaxShapes,
        content = content
    )
}
