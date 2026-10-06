package com.m57.hermescontrol.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

/** Chat font scope shared by individual/group transcripts and the live settings preview. */
@Composable
fun ChatTypography(
    fontFamilyKey: String,
    content: @Composable () -> Unit,
) {
    val family = AppFontFamily.fromKey(fontFamilyKey)
    val typography = remember(family) { createTypography(family.toFontFamily) }
    MaterialTheme(typography = typography, content = content)
}
