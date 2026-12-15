package com.koledev.aircob.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.koledev.aircob.R

/**
 * Aircob's curated type families. Only the weights used by the interface are bundled.
 * Body copy remains DM Sans; system-native widgets may continue using FontFamily.Default.
 */
object AircobFonts {
    val manrope = FontFamily(
        Font(R.font.manrope_regular, FontWeight.Normal),
        Font(R.font.manrope_medium, FontWeight.Medium),
        Font(R.font.manrope_semibold, FontWeight.SemiBold),
        Font(R.font.manrope_bold, FontWeight.Bold),
        Font(R.font.manrope_extrabold, FontWeight.ExtraBold)
    )
    val dmSans = FontFamily(
        Font(R.font.dm_sans_regular, FontWeight.Normal),
        Font(R.font.dm_sans_medium, FontWeight.Medium),
        Font(R.font.dm_sans_semibold, FontWeight.SemiBold),
        Font(R.font.dm_sans_bold, FontWeight.Bold)
    )
    val playfairDisplay = FontFamily(
        Font(R.font.playfair_display_regular, FontWeight.Normal),
        Font(R.font.playfair_display_medium, FontWeight.Medium),
        Font(R.font.playfair_display_semibold, FontWeight.SemiBold),
        Font(R.font.playfair_display_bold, FontWeight.Bold)
    )
    val spaceGrotesk = FontFamily(
        Font(R.font.space_grotesk_regular, FontWeight.Normal),
        Font(R.font.space_grotesk_medium, FontWeight.Medium),
        Font(R.font.space_grotesk_semibold, FontWeight.SemiBold),
        Font(R.font.space_grotesk_bold, FontWeight.Bold)
    )
    val caveat = FontFamily(
        Font(R.font.caveat_regular, FontWeight.Normal),
        Font(R.font.caveat_medium, FontWeight.Medium),
        Font(R.font.caveat_semibold, FontWeight.SemiBold)
    )
}

/** Named typography tokens for new and refactored Aircob UI. */
object AircobTextStyles {
    val display = TextStyle(fontFamily = AircobFonts.manrope, fontWeight = FontWeight.ExtraBold, fontSize = 40.sp, lineHeight = 46.sp, letterSpacing = (-1.2).sp)
    val hero = TextStyle(fontFamily = AircobFonts.manrope, fontWeight = FontWeight.ExtraBold, fontSize = 36.sp, lineHeight = 42.sp, letterSpacing = (-0.9).sp)
    val screenTitle = TextStyle(fontFamily = AircobFonts.manrope, fontWeight = FontWeight.Bold, fontSize = 30.sp, lineHeight = 36.sp, letterSpacing = (-0.55).sp)
    val sectionTitle = TextStyle(fontFamily = AircobFonts.manrope, fontWeight = FontWeight.Bold, fontSize = 20.sp, lineHeight = 26.sp)
    val cardTitle = TextStyle(fontFamily = AircobFonts.manrope, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 21.sp)
    val body = TextStyle(fontFamily = AircobFonts.dmSans, fontWeight = FontWeight.Normal, fontSize = 15.sp, lineHeight = 22.sp)
    val bodySmall = TextStyle(fontFamily = AircobFonts.dmSans, fontWeight = FontWeight.Normal, fontSize = 13.sp, lineHeight = 19.sp)
    val metadata = TextStyle(fontFamily = AircobFonts.manrope, fontWeight = FontWeight.SemiBold, fontSize = 11.sp, lineHeight = 15.sp, letterSpacing = 0.35.sp)
    val button = TextStyle(fontFamily = AircobFonts.manrope, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, lineHeight = 20.sp)
    val statistic = TextStyle(fontFamily = AircobFonts.spaceGrotesk, fontWeight = FontWeight.Bold, fontSize = 30.sp, lineHeight = 34.sp)
    val editorial = TextStyle(fontFamily = AircobFonts.playfairDisplay, fontWeight = FontWeight.Medium, fontSize = 21.sp, lineHeight = 28.sp)
    val handwritten = TextStyle(fontFamily = AircobFonts.caveat, fontWeight = FontWeight.Medium, fontSize = 20.sp, lineHeight = 24.sp)
}

val AircobTypography = Typography(
    displayLarge = AircobTextStyles.display,
    headlineLarge = AircobTextStyles.hero,
    headlineMedium = AircobTextStyles.screenTitle,
    titleLarge = AircobTextStyles.sectionTitle,
    titleMedium = AircobTextStyles.cardTitle,
    bodyLarge = AircobTextStyles.body,
    bodyMedium = AircobTextStyles.bodySmall,
    bodySmall = TextStyle(fontFamily = AircobFonts.dmSans, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 17.sp),
    labelLarge = AircobTextStyles.button,
    labelMedium = TextStyle(fontFamily = AircobFonts.manrope, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, lineHeight = 17.sp),
    labelSmall = AircobTextStyles.metadata
)
