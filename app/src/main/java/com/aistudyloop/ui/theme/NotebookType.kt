package com.aistudyloop.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.aistudyloop.R

// Optical size is not one of FontVariation's stable helpers yet.
@OptIn(ExperimentalTextApi::class)
private fun fraunces(weight: Int) = Font(
    R.font.fraunces,
    FontWeight(weight),
    variationSettings = FontVariation.Settings(FontVariation.weight(weight), FontVariation.Setting("opsz", 36f)),
)

/** Serif with full Vietnamese support, for big numbers, titles and quiz questions. */
val Fraunces = FontFamily(fraunces(600), fraunces(700))

/** Sans designed for Vietnamese diacritics, for all body text, labels and buttons. */
val BeVietnamPro = FontFamily(
    Font(R.font.be_vietnam_pro_regular, FontWeight.Normal),
    Font(R.font.be_vietnam_pro_medium, FontWeight.Medium),
    Font(R.font.be_vietnam_pro_semibold, FontWeight.SemiBold),
    Font(R.font.be_vietnam_pro_bold, FontWeight.Bold),
    Font(R.font.be_vietnam_pro_extrabold, FontWeight.ExtraBold),
)

/** Text roles of the notebook design. Sizes are in sp so they follow the system font scale. */
@Immutable
data class NotebookTypography(
    val display: TextStyle,
    val title: TextStyle,
    val question: TextStyle,
    val body: TextStyle,
    val bodyStrong: TextStyle,
    val label: TextStyle,
    val eyebrow: TextStyle,
    val button: TextStyle,
)

private const val LINING_NUMBERS = "lnum, tnum"

val DefaultNotebookTypography = NotebookTypography(
    display = TextStyle(fontFamily = Fraunces, fontWeight = FontWeight.Bold, fontSize = 48.sp, lineHeight = 54.sp, letterSpacing = (-0.01).em, fontFeatureSettings = LINING_NUMBERS),
    title = TextStyle(fontFamily = Fraunces, fontWeight = FontWeight.SemiBold, fontSize = 24.sp, lineHeight = 30.sp, fontFeatureSettings = LINING_NUMBERS),
    question = TextStyle(fontFamily = Fraunces, fontWeight = FontWeight.SemiBold, fontSize = 21.sp, lineHeight = 28.sp, fontFeatureSettings = LINING_NUMBERS),
    body = TextStyle(fontFamily = BeVietnamPro, fontWeight = FontWeight.Normal, fontSize = 15.sp, lineHeight = 23.sp),
    bodyStrong = TextStyle(fontFamily = BeVietnamPro, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, lineHeight = 23.sp),
    label = TextStyle(fontFamily = BeVietnamPro, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, lineHeight = 18.sp),
    eyebrow = TextStyle(fontFamily = BeVietnamPro, fontWeight = FontWeight.ExtraBold, fontSize = 11.sp, lineHeight = 16.sp, letterSpacing = 0.09.em),
    button = TextStyle(fontFamily = BeVietnamPro, fontWeight = FontWeight.Bold, fontSize = 16.sp, lineHeight = 22.sp),
)

val LocalNotebookTypography = staticCompositionLocalOf { DefaultNotebookTypography }
