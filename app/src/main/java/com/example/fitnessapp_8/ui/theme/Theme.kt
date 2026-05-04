package com.example.fitnessapp_8.ui.theme

import android.content.res.Configuration
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp

// Кольори
val Green40  = Color(0xFF006E21)
val Green80  = Color(0xFF79DC6F)
val Green90  = Color(0xFF95F982)
val Green10  = Color(0xFF002204)
val Green20  = Color(0xFF00390A)
val Green30  = Color(0xFF005314)
val GreenGrey30 = Color(0xFF2C4A2E)
val GreenGrey50 = Color(0xFF4A7A4D)
val GreenGrey80 = Color(0xFFB2CCB4)
val GreenGrey90 = Color(0xFFCEE8D0)
val Orange40 = Color(0xFFBB3A00)
val Orange80 = Color(0xFFFFB59B)
val Orange20 = Color(0xFF5C1800)
val Orange90 = Color(0xFFFFDBCF)
val Red40  = Color(0xFFBA1A1A)
val Red80  = Color(0xFFFFB4AB)
val Red20  = Color(0xFF690005)
val Red90  = Color(0xFFFFDAD6)
val Red10  = Color(0xFF410002)
val Grey10  = Color(0xFF1A1C1A)
val Grey20  = Color(0xFF2F312F)
val Grey90  = Color(0xFFE1E3DF)
val Grey95  = Color(0xFFEFF1EC)
val Grey99  = Color(0xFFF8FAF4)

val FitnessLightColorScheme = lightColorScheme(
    primary = Green40, onPrimary = Color.White,
    primaryContainer = Green90, onPrimaryContainer = Green10,
    secondary = GreenGrey50, onSecondary = Color.White,
    secondaryContainer = GreenGrey90, onSecondaryContainer = GreenGrey30,
    tertiary = Orange40, onTertiary = Color.White,
    tertiaryContainer = Orange90, onTertiaryContainer = Orange20,
    error = Red40, onError = Color.White,
    errorContainer = Red90, onErrorContainer = Red10,
    background = Grey99, onBackground = Grey10,
    surface = Grey99, onSurface = Grey10,
    surfaceVariant = GreenGrey90, onSurfaceVariant = GreenGrey30,
    outline = GreenGrey50, outlineVariant = GreenGrey80,
    inverseSurface = Grey20, inverseOnSurface = Grey95, inversePrimary = Green80,
)

val FitnessDarkColorScheme = darkColorScheme(
    primary = Green80, onPrimary = Green20,
    primaryContainer = Green30, onPrimaryContainer = Green90,
    secondary = GreenGrey80, onSecondary = GreenGrey30,
    secondaryContainer = GreenGrey50, onSecondaryContainer = GreenGrey90,
    tertiary = Orange80, onTertiary = Orange20,
    tertiaryContainer = Orange40, onTertiaryContainer = Orange90,
    error = Red80, onError = Red20,
    errorContainer = Red40, onErrorContainer = Red90,
    background = Grey10, onBackground = Grey90,
    surface = Grey10, onSurface = Grey90,
    surfaceVariant = GreenGrey30, onSurfaceVariant = GreenGrey80,
    outline = GreenGrey80, outlineVariant = GreenGrey50,
    inverseSurface = Grey90, inverseOnSurface = Grey10, inversePrimary = Green40,
)

object FitnessColors {
    fun forCategory(category: String) = when (category) {
        "Кардіо"   -> Orange40
        "Розтяжка" -> Color(0xFF1565C0)
        else       -> Green40
    }
}

val FitnessTypography = Typography(
    headlineLarge = TextStyle(fontSize = 32.sp, fontWeight = FontWeight.Bold, lineHeight = 40.sp),
    headlineMedium = TextStyle(fontSize = 28.sp, fontWeight = FontWeight.SemiBold, lineHeight = 36.sp),
    headlineSmall = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.SemiBold, lineHeight = 32.sp),
    titleLarge = TextStyle(fontSize = 22.sp, fontWeight = FontWeight.Bold, lineHeight = 28.sp),
    titleMedium = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.SemiBold, lineHeight = 24.sp, letterSpacing = 0.15.sp),
    titleSmall = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Medium, lineHeight = 20.sp, letterSpacing = 0.1.sp),
    bodyLarge = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Normal, lineHeight = 24.sp, letterSpacing = 0.5.sp),
    bodyMedium = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Normal, lineHeight = 20.sp, letterSpacing = 0.25.sp),
    bodySmall = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Normal, lineHeight = 16.sp, letterSpacing = 0.4.sp),
    labelLarge = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Medium, lineHeight = 20.sp, letterSpacing = 0.1.sp),
    labelMedium = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Medium, lineHeight = 16.sp, letterSpacing = 0.5.sp),
    labelSmall = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Medium, lineHeight = 16.sp, letterSpacing = 0.5.sp),
)

@Composable
fun AppTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (darkTheme) FitnessDarkColorScheme else FitnessLightColorScheme,
        typography = FitnessTypography,
        content = content
    )
}

@Preview(name = "Light", showBackground = true)
@Preview(name = "Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
annotation class DualThemePreview