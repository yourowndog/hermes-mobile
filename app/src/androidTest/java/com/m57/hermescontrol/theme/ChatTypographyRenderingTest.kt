package com.m57.hermescontrol.theme

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.text.TextLayoutResult
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.m57.hermescontrol.R
import com.m57.hermescontrol.ui.chat.MarkdownText
import com.m57.hermescontrol.ui.settings.components.AppearanceSection
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import kotlin.math.abs

/** Exercises real Markdown layout, reactive selection, settings preview and scope isolation. */
@RunWith(AndroidJUnit4::class)
class ChatTypographyRenderingTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun markdownChangesRealGlyphAdvancesWithoutChangingOutsideMenus() {
        val selected = mutableStateOf("sans_serif")
        compose.setContent {
            HermesControlTheme {
                Column {
                    Text("outside", style = MaterialTheme.typography.bodyMedium)
                    ChatTypography(selected.value) {
                        MarkdownText("iiiiWWWW", MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
        }
        val outsideBefore = layout("outside").layoutInput.style.fontFamily
        val sans = layout("iiiiWWWW")
        assertEquals(AppFontFamily.SANS_SERIF.toFontFamily, sans.layoutInput.style.fontFamily)
        assertTrue("Sans prose must have variable glyph widths", abs(advance(sans, 0) - advance(sans, 4)) > 1f)

        compose.runOnIdle { selected.value = "monospace" }
        val mono = layout("iiiiWWWW")
        assertEquals(AppFontFamily.MONOSPACE.toFontFamily, mono.layoutInput.style.fontFamily)
        assertTrue("Bundled monospace must render equal i/W advances", abs(advance(mono, 0) - advance(mono, 4)) < 0.5f)
        assertEquals(outsideBefore, layout("outside").layoutInput.style.fontFamily)

        compose.runOnIdle { selected.value = "serif" }
        assertEquals(AppFontFamily.SERIF.toFontFamily, layout("iiiiWWWW").layoutInput.style.fontFamily)
        assertEquals(outsideBefore, layout("outside").layoutInput.style.fontFamily)
    }

    @Test
    fun appearanceUnknownKeyFallsBackAndPreviewTracksSelectedFont() {
        val selected = mutableStateOf("unknown_legacy_font")
        compose.setContent {
            HermesControlTheme {
                Column {
                    AppearanceSection(
                        themePreference = ThemePreference.SYSTEM,
                        onThemeChange = {},
                        useDynamicColors = false,
                        onUseDynamicColorsChange = {},
                        themePreset = ThemePreset.DEFAULT,
                        onThemePresetChange = {},
                        chatFontFamily = selected.value,
                        onChatFontFamilyChange = { selected.value = it },
                    )
                }
            }
        }
        compose.onNodeWithText("System Default").assertExists()
        val sample =
            InstrumentationRegistry.getInstrumentation().targetContext.getString(
                R.string.settings_chat_font_preview_sample,
            )
        assertEquals(AppFontFamily.SYSTEM.toFontFamily, layout(sample).layoutInput.style.fontFamily)
        compose.runOnIdle { selected.value = "monospace" }
        assertEquals(AppFontFamily.MONOSPACE.toFontFamily, layout(sample).layoutInput.style.fontFamily)
    }

    private fun layout(text: String): TextLayoutResult {
        compose.waitForIdle()
        val results = mutableListOf<TextLayoutResult>()
        compose.onNodeWithText(text, useUnmergedTree = true).performSemanticsAction(
            SemanticsActions.GetTextLayoutResult,
        ) { getResults -> getResults(results) }
        return results.single()
    }

    private fun advance(
        layout: TextLayoutResult,
        offset: Int,
    ): Float = layout.getHorizontalPosition(offset + 1, true) - layout.getHorizontalPosition(offset, true)
}
