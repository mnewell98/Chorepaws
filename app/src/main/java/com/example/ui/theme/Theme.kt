package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import com.example.data.model.CustomColorSchemeConfig
import com.example.data.model.DarkModePreference
import com.example.data.model.ThemePalette

@Immutable
data class SproutExtendedColors(
    val rewardGold: Color,
    val rewardGoldContainer: Color,
    val onRewardGoldContainer: Color,
    val streakWarm: Color,
    val gentleSuccess: Color,
    val confettiColors: List<Color>,
    val ambientGlowStart: Color,
    val ambientGlowEnd: Color
)

object CustomThemeSwatches {
    val primaryChoices: List<Pair<String, Long>> = listOf(
        "Orange" to 0xFFD96218L,
        "Ocean" to 0xFF3E6B89L,
        "Sage" to 0xFF4F775AL,
        "Plum" to 0xFF6B5B95L,
        "Berry" to 0xFF9E4B6CL,
        "Clay" to 0xFFB55D43L,
        "Teal" to 0xFF2E7D6BL,
        "Cobalt" to 0xFF3F51B5L
    )

    val accentChoices: List<Pair<String, Long>> = listOf(
        "Yellow" to 0xFFF4C430L,
        "Honey" to 0xFFE39B43L,
        "Coral" to 0xFFE07A5FL,
        "Rose" to 0xFFD97296L,
        "Sky" to 0xFF56A3C7L,
        "Mint" to 0xFF5BB381L,
        "Lilac" to 0xFF9D7FD1L,
        "Marigold" to 0xFFE5A93CL
    )

    val backdropChoices: List<Pair<String, Long>> = listOf(
        "Cream" to 0xFFF7F4EEL,
        "Blush" to 0xFFFDF3F5L,
        "Mist" to 0xFFF2F7FAL,
        "Meadow" to 0xFFF2F7F3L,
        "Lilac" to 0xFFF7F3FAL,
        "Oat" to 0xFFFCF8EBL
    )
}

val LocalSproutColors = staticCompositionLocalOf {
    SproutExtendedColors(
        rewardGold = BotanicalAmber,
        rewardGoldContainer = BotanicalAmberContainer,
        onRewardGoldContainer = BotanicalInk,
        streakWarm = BotanicalTerracotta,
        gentleSuccess = BotanicalSage,
        confettiColors = listOf(BotanicalSage, BotanicalAmber, BotanicalTerracotta, Color(0xFF9AC5A3)),
        ambientGlowStart = BotanicalSageLight,
        ambientGlowEnd = BotanicalAmberContainer
    )
}

private val SproutShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp)
)

@Composable
fun SproutStepTheme(
    palette: ThemePalette = ThemePalette.CUSTOM,
    darkModePreference: DarkModePreference = DarkModePreference.SYSTEM,
    customColors: CustomColorSchemeConfig = CustomColorSchemeConfig(),
    content: @Composable () -> Unit
) {
    val isDark = when (darkModePreference) {
        DarkModePreference.SYSTEM -> isSystemInDarkTheme()
        DarkModePreference.LIGHT -> false
        DarkModePreference.DARK -> true
    }

    val (colorScheme, extended) = schemeFor(palette, isDark, customColors)

    CompositionLocalProvider(LocalSproutColors provides extended) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = SproutShapes,
            content = content
        )
    }
}

fun previewSwatchesFor(
    palette: ThemePalette,
    customColors: CustomColorSchemeConfig = CustomColorSchemeConfig()
): List<Color> = when (palette) {
    ThemePalette.WARM_BOTANICAL -> listOf(BotanicalCream, BotanicalSage, BotanicalAmber, BotanicalTerracotta)
    ThemePalette.LAVENDER_SANCTUARY -> listOf(LavenderBg, LavenderPrimary, LavenderAccent, LavenderContainer)
    ThemePalette.SUNLIT_TERRACOTTA -> listOf(ClayBg, ClayPrimary, ClayAccent, ClayContainer)
    ThemePalette.MINT_CALM -> listOf(MintBg, MintPrimary, MintAccent, MintContainer)
    ThemePalette.CUSTOM -> listOf(
        Color(customColors.backdropArgb),
        Color(customColors.primaryArgb),
        Color(customColors.accentArgb),
        lerp(Color(customColors.primaryArgb), Color.White, 0.72f)
    )
}

fun schemeFor(
    palette: ThemePalette,
    isDark: Boolean,
    customColors: CustomColorSchemeConfig
): Pair<ColorScheme, SproutExtendedColors> = when (palette) {
    ThemePalette.WARM_BOTANICAL -> if (isDark) {
        darkColorScheme(
            primary = BotanicalDarkSage,
            onPrimary = BotanicalDarkBg,
            primaryContainer = BotanicalDarkSageContainer,
            onPrimaryContainer = BotanicalDarkInk,
            secondary = BotanicalDarkAmber,
            onSecondary = BotanicalDarkBg,
            secondaryContainer = BotanicalDarkAmberContainer,
            onSecondaryContainer = BotanicalDarkInk,
            tertiary = BotanicalTerracotta,
            background = BotanicalDarkBg,
            onBackground = BotanicalDarkInk,
            surface = BotanicalDarkSurface,
            onSurface = BotanicalDarkInk,
            surfaceVariant = BotanicalDarkSurfaceHigh,
            onSurfaceVariant = BotanicalDarkInk.copy(alpha = 0.76f),
            outline = BotanicalDarkSage.copy(alpha = 0.35f)
        ) to SproutExtendedColors(
            rewardGold = BotanicalDarkAmber,
            rewardGoldContainer = BotanicalDarkAmberContainer,
            onRewardGoldContainer = BotanicalDarkInk,
            streakWarm = BotanicalTerracotta,
            gentleSuccess = BotanicalDarkSage,
            confettiColors = listOf(BotanicalDarkSage, BotanicalDarkAmber, BotanicalTerracotta, Color(0xFFB3D8BC)),
            ambientGlowStart = BotanicalDarkSageContainer,
            ambientGlowEnd = BotanicalDarkAmberContainer
        )
    } else {
        lightColorScheme(
            primary = BotanicalSage,
            onPrimary = Color.White,
            primaryContainer = BotanicalSageLight,
            onPrimaryContainer = BotanicalInk,
            secondary = BotanicalAmber,
            onSecondary = BotanicalInk,
            secondaryContainer = BotanicalAmberContainer,
            onSecondaryContainer = BotanicalInk,
            tertiary = BotanicalTerracotta,
            background = BotanicalCream,
            onBackground = BotanicalInk,
            surface = BotanicalSurface,
            onSurface = BotanicalInk,
            surfaceVariant = BotanicalSurfaceHigh,
            onSurfaceVariant = BotanicalMutedInk,
            outline = BotanicalSage.copy(alpha = 0.3f)
        ) to SproutExtendedColors(
            rewardGold = BotanicalAmber,
            rewardGoldContainer = BotanicalAmberContainer,
            onRewardGoldContainer = BotanicalInk,
            streakWarm = BotanicalTerracotta,
            gentleSuccess = BotanicalSage,
            confettiColors = listOf(BotanicalSage, BotanicalAmber, BotanicalTerracotta, Color(0xFF8CC099)),
            ambientGlowStart = BotanicalSageLight,
            ambientGlowEnd = BotanicalAmberContainer
        )
    }

    ThemePalette.LAVENDER_SANCTUARY -> if (isDark) {
        darkColorScheme(
            primary = LavenderDarkPrimary,
            onPrimary = LavenderDarkBg,
            primaryContainer = LavenderDarkContainer,
            onPrimaryContainer = LavenderDarkInk,
            secondary = LavenderDarkAccent,
            onSecondary = LavenderDarkBg,
            secondaryContainer = Color(0xFF472838),
            onSecondaryContainer = LavenderDarkInk,
            background = LavenderDarkBg,
            onBackground = LavenderDarkInk,
            surface = LavenderDarkSurface,
            onSurface = LavenderDarkInk,
            surfaceVariant = Color(0xFF2D273A),
            onSurfaceVariant = LavenderDarkInk.copy(alpha = 0.75f),
            outline = LavenderDarkPrimary.copy(alpha = 0.35f)
        ) to SproutExtendedColors(
            rewardGold = BotanicalDarkAmber,
            rewardGoldContainer = Color(0xFF463521),
            onRewardGoldContainer = LavenderDarkInk,
            streakWarm = LavenderDarkAccent,
            gentleSuccess = LavenderDarkPrimary,
            confettiColors = listOf(LavenderDarkPrimary, LavenderDarkAccent, BotanicalDarkAmber, Color(0xFF9AC5A3)),
            ambientGlowStart = LavenderDarkContainer,
            ambientGlowEnd = Color(0xFF472838)
        )
    } else {
        lightColorScheme(
            primary = LavenderPrimary,
            onPrimary = Color.White,
            primaryContainer = LavenderContainer,
            onPrimaryContainer = LavenderInk,
            secondary = LavenderAccent,
            onSecondary = Color.White,
            secondaryContainer = LavenderAccentContainer,
            onSecondaryContainer = LavenderInk,
            background = LavenderBg,
            onBackground = LavenderInk,
            surface = LavenderSurface,
            onSurface = LavenderInk,
            surfaceVariant = Color(0xFFE4DAEC),
            onSurfaceVariant = Color(0xFF5D536D),
            outline = LavenderPrimary.copy(alpha = 0.3f)
        ) to SproutExtendedColors(
            rewardGold = BotanicalAmber,
            rewardGoldContainer = BotanicalAmberContainer,
            onRewardGoldContainer = LavenderInk,
            streakWarm = LavenderAccent,
            gentleSuccess = LavenderPrimary,
            confettiColors = listOf(LavenderPrimary, LavenderAccent, BotanicalAmber, Color(0xFF82B79E)),
            ambientGlowStart = LavenderContainer,
            ambientGlowEnd = LavenderAccentContainer
        )
    }

    ThemePalette.SUNLIT_TERRACOTTA -> if (isDark) {
        darkColorScheme(
            primary = ClayDarkPrimary,
            onPrimary = ClayDarkBg,
            primaryContainer = ClayDarkContainer,
            onPrimaryContainer = ClayDarkInk,
            secondary = ClayDarkAccent,
            onSecondary = ClayDarkBg,
            secondaryContainer = Color(0xFF483619),
            onSecondaryContainer = ClayDarkInk,
            background = ClayDarkBg,
            onBackground = ClayDarkInk,
            surface = ClayDarkSurface,
            onSurface = ClayDarkInk,
            surfaceVariant = Color(0xFF342620),
            onSurfaceVariant = ClayDarkInk.copy(alpha = 0.76f),
            outline = ClayDarkPrimary.copy(alpha = 0.35f)
        ) to SproutExtendedColors(
            rewardGold = ClayDarkAccent,
            rewardGoldContainer = Color(0xFF483619),
            onRewardGoldContainer = ClayDarkInk,
            streakWarm = ClayDarkPrimary,
            gentleSuccess = BotanicalDarkSage,
            confettiColors = listOf(ClayDarkPrimary, ClayDarkAccent, BotanicalDarkSage, Color(0xFFF5B895)),
            ambientGlowStart = ClayDarkContainer,
            ambientGlowEnd = Color(0xFF483619)
        )
    } else {
        lightColorScheme(
            primary = ClayPrimary,
            onPrimary = Color.White,
            primaryContainer = ClayContainer,
            onPrimaryContainer = ClayInk,
            secondary = ClayAccent,
            onSecondary = ClayInk,
            secondaryContainer = ClayAccentContainer,
            onSecondaryContainer = ClayInk,
            background = ClayBg,
            onBackground = ClayInk,
            surface = ClaySurface,
            onSurface = ClayInk,
            surfaceVariant = Color(0xFFECDAD0),
            onSurfaceVariant = Color(0xFF6B5248),
            outline = ClayPrimary.copy(alpha = 0.3f)
        ) to SproutExtendedColors(
            rewardGold = ClayAccent,
            rewardGoldContainer = ClayAccentContainer,
            onRewardGoldContainer = ClayInk,
            streakWarm = ClayPrimary,
            gentleSuccess = BotanicalSage,
            confettiColors = listOf(ClayPrimary, ClayAccent, BotanicalSage, Color(0xFFE7A98B)),
            ambientGlowStart = ClayContainer,
            ambientGlowEnd = ClayAccentContainer
        )
    }

    ThemePalette.MINT_CALM -> if (isDark) {
        darkColorScheme(
            primary = MintDarkPrimary,
            onPrimary = MintDarkBg,
            primaryContainer = MintDarkContainer,
            onPrimaryContainer = MintDarkInk,
            secondary = MintDarkAccent,
            onSecondary = MintDarkBg,
            secondaryContainer = Color(0xFF46371B),
            onSecondaryContainer = MintDarkInk,
            background = MintDarkBg,
            onBackground = MintDarkInk,
            surface = MintDarkSurface,
            onSurface = MintDarkInk,
            surfaceVariant = Color(0xFF21342F),
            onSurfaceVariant = MintDarkInk.copy(alpha = 0.76f),
            outline = MintDarkPrimary.copy(alpha = 0.35f)
        ) to SproutExtendedColors(
            rewardGold = MintDarkAccent,
            rewardGoldContainer = Color(0xFF46371B),
            onRewardGoldContainer = MintDarkInk,
            streakWarm = BotanicalTerracotta,
            gentleSuccess = MintDarkPrimary,
            confettiColors = listOf(MintDarkPrimary, MintDarkAccent, BotanicalTerracotta, Color(0xFFA0DFCF)),
            ambientGlowStart = MintDarkContainer,
            ambientGlowEnd = Color(0xFF46371B)
        )
    } else {
        lightColorScheme(
            primary = MintPrimary,
            onPrimary = Color.White,
            primaryContainer = MintContainer,
            onPrimaryContainer = MintInk,
            secondary = MintAccent,
            onSecondary = MintInk,
            secondaryContainer = MintAccentContainer,
            onSecondaryContainer = MintInk,
            background = MintBg,
            onBackground = MintInk,
            surface = MintSurface,
            onSurface = MintInk,
            surfaceVariant = Color(0xFFD5E8E0),
            onSurfaceVariant = Color(0xFF446159),
            outline = MintPrimary.copy(alpha = 0.3f)
        ) to SproutExtendedColors(
            rewardGold = MintAccent,
            rewardGoldContainer = MintAccentContainer,
            onRewardGoldContainer = MintInk,
            streakWarm = BotanicalTerracotta,
            gentleSuccess = MintPrimary,
            confettiColors = listOf(MintPrimary, MintAccent, BotanicalTerracotta, Color(0xFF7FD0BA)),
            ambientGlowStart = MintContainer,
            ambientGlowEnd = MintAccentContainer
        )
    }

    ThemePalette.CUSTOM -> {
        val rawPrimary = Color(customColors.primaryArgb)
        val rawAccent = Color(customColors.accentArgb)
        val rawBackdrop = Color(customColors.backdropArgb)

        if (isDark) {
            val darkPrimary = lerp(rawPrimary, Color.White, 0.38f)
            val darkAccent = lerp(rawAccent, Color.White, 0.25f)
            val darkBg = lerp(rawPrimary, Color(0xFF101315), 0.88f)
            val darkSurface = lerp(darkBg, Color.White, 0.06f)
            val darkSurfaceHigh = lerp(darkBg, Color.White, 0.12f)
            val darkInk = Color(0xFFF1F2F4)
            val darkPrimaryCont = lerp(rawPrimary, darkBg, 0.55f)
            val darkAccentCont = lerp(rawAccent, darkBg, 0.55f)

            darkColorScheme(
                primary = darkPrimary,
                onPrimary = Color(0xFF111416),
                primaryContainer = darkPrimaryCont,
                onPrimaryContainer = darkInk,
                secondary = darkAccent,
                onSecondary = Color(0xFF111416),
                secondaryContainer = darkAccentCont,
                onSecondaryContainer = darkInk,
                background = darkBg,
                onBackground = darkInk,
                surface = darkSurface,
                onSurface = darkInk,
                surfaceVariant = darkSurfaceHigh,
                onSurfaceVariant = darkInk.copy(alpha = 0.76f),
                outline = darkPrimary.copy(alpha = 0.35f)
            ) to SproutExtendedColors(
                rewardGold = darkAccent,
                rewardGoldContainer = darkAccentCont,
                onRewardGoldContainer = darkInk,
                streakWarm = darkAccent,
                gentleSuccess = darkPrimary,
                confettiColors = listOf(darkPrimary, darkAccent, Color(0xFFB3D8BC), Color(0xFFF5B895)),
                ambientGlowStart = darkPrimaryCont,
                ambientGlowEnd = darkAccentCont
            )
        } else {
            val lightInk = Color(0xFF1E2226)
            val surface = lerp(rawBackdrop, rawPrimary, 0.055f)
            val surfaceHigh = lerp(rawBackdrop, rawPrimary, 0.11f)
            val primaryContainer = lerp(rawPrimary, Color.White, 0.78f)
            val accentContainer = lerp(rawAccent, Color.White, 0.76f)
            val onPrimary = if (rawPrimary.luminance() > 0.52f) lightInk else Color.White
            val onAccent = if (rawAccent.luminance() > 0.52f) lightInk else Color.White

            lightColorScheme(
                primary = rawPrimary,
                onPrimary = onPrimary,
                primaryContainer = primaryContainer,
                onPrimaryContainer = lightInk,
                secondary = rawAccent,
                onSecondary = onAccent,
                secondaryContainer = accentContainer,
                onSecondaryContainer = lightInk,
                background = rawBackdrop,
                onBackground = lightInk,
                surface = surface,
                onSurface = lightInk,
                surfaceVariant = surfaceHigh,
                onSurfaceVariant = Color(0xFF565E66),
                outline = rawPrimary.copy(alpha = 0.32f)
            ) to SproutExtendedColors(
                rewardGold = rawAccent,
                rewardGoldContainer = accentContainer,
                onRewardGoldContainer = lightInk,
                streakWarm = rawAccent,
                gentleSuccess = rawPrimary,
                confettiColors = listOf(rawPrimary, rawAccent, lerp(rawPrimary, Color.White, 0.35f), lerp(rawAccent, Color.White, 0.25f)),
                ambientGlowStart = primaryContainer,
                ambientGlowEnd = accentContainer
            )
        }
    }
}
