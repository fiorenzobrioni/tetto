package com.callbackdev.tetto.widget.config

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.callbackdev.tetto.core.designsystem.theme.TettoTheme
import com.callbackdev.tetto.core.model.AppCurrency
import com.callbackdev.tetto.core.model.WidgetCardColor
import com.callbackdev.tetto.core.model.WidgetFinish
import com.callbackdev.tetto.core.model.WidgetGround
import com.callbackdev.tetto.core.model.WidgetLook
import com.callbackdev.tetto.core.testing.assertAccessible
import com.callbackdev.tetto.core.testing.walkPage
import com.callbackdev.tetto.core.testing.writeScreenshot
import com.callbackdev.tetto.widget.WidgetKind
import com.callbackdev.tetto.widget.WidgetModel
import com.callbackdev.tetto.widget.WidgetSamples
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** One card's settings: the live preview on top, the ground, the caps, the sentence (PLANNING.md §7). */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "en-rGB-w411dp-h891dp-xhdpi")
class WidgetConfigScreenTest {
    @get:Rule val compose = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private var look by mutableStateOf(WidgetLook())
    private var done = false

    private fun show(
        kind: WidgetKind,
        model: WidgetModel = WidgetSamples.model(context, currency = AppCurrency("EUR", 2)),
    ) {
        compose.setContent {
            TettoTheme {
                WidgetConfigScreen(
                    kind = kind,
                    look = look,
                    model = model,
                    preview = model,
                    placed = null,
                    onLook = { look = it },
                    onOpacityDrag = { look = look.copy(opacityPct = it) },
                    onOpacityDone = {},
                    onDone = { done = true },
                )
            }
        }
        compose.waitForIdle()
    }

    private fun scrollTo(tag: String) {
        compose.onNodeWithTag(WidgetConfigTags.LIST).performScrollToNode(hasTestTag(tag))
    }

    @Test
    fun `the preview first, then the ground, each with its swatch`() {
        show(WidgetKind.GLANCE)
        compose.onNodeWithContentDescription("Card preview").assertExists()
        compose.onNodeWithText("Background").assertExists()
        compose.onNodeWithText("Violet").assertExists()
        compose.assertAccessible()
        compose.writeScreenshot("widget-config-glance")
    }

    @Test
    fun `a ground and a colour are chosen`() {
        show(WidgetKind.GLANCE)
        compose.onNodeWithText("Dark").performClick()
        assertThat(look.ground).isEqualTo(WidgetGround.DARK)
        compose.onNodeWithText("A colour").performClick()
        compose.onNodeWithContentDescription("Terracotta").performClick()
        assertThat(look.ground).isEqualTo(WidgetGround.COLOR)
        assertThat(look.cardColor).isEqualTo(WidgetCardColor.CLAY)
    }

    /**
     * The seventh colour (owner, 15 Nov 2026): from a 384dp phone the seven swatches stand in one
     * row; on a 360dp phone, the narrowest in use, they break into four over three, never one alone.
     */
    @Test
    @Config(qualifiers = "en-rGB-w384dp-h891dp-xhdpi")
    fun `the seven colours stand in one row from a 384dp phone`() {
        show(WidgetKind.WORDS)
        val names = listOf("Blue", "Light blue", "Green", "Sea green", "Violet", "Terracotta", "Ochre")
        val tops = names.map { compose.onNodeWithContentDescription(it).getUnclippedBoundsInRoot().top }
        assertThat(tops.toSet()).hasSize(1)
        compose.writeScreenshot("widget-config-colours-384")
    }

    @Test
    fun `a strip too narrow for seven is balanced, never one colour alone`() {
        // The strip on a 384dp and a 360dp phone: the screen less the group's margins and its own.
        assertThat(swatchesPerRow(7, 384.dp - 32.dp - 12.dp)).isEqualTo(7)
        assertThat(swatchesPerRow(7, 360.dp - 32.dp - 12.dp)).isEqualTo(4)
        assertThat(swatchesPerRow(7, 150.dp)).isEqualTo(3)
        assertThat(swatchesPerRow(7, 10.dp)).isEqualTo(1)
    }

    @Test
    fun `every finish has its tile`() {
        assertThat(WidgetFinishChoices.map { it.first }).containsExactlyElementsIn(WidgetFinish.entries).inOrder()
    }

    @Test
    fun `a finish is picked from its tile, on whichever ground, and kept`() {
        look = WidgetLook(ground = WidgetGround.DARK, opacityPct = 40)
        show(WidgetKind.GLANCE)
        scrollToText("Aurora")
        compose.onNodeWithText("Flat").assertIsSelected()
        compose.onNodeWithText("Aurora").performClick()
        assertThat(look.finish).isEqualTo(WidgetFinish.AURORA)
        compose.onNodeWithText("Aurora").assertIsSelected()
        compose.onNodeWithText("Flat").assertIsNotSelected()
        // The finish is the ground's, not the background's: another ground keeps it.
        assertThat(look.ground).isEqualTo(WidgetGround.DARK)
        assertThat(look.opacityPct).isEqualTo(40)
        compose.onNodeWithText("Glass").performClick()
        assertThat(look.finish).isEqualTo(WidgetFinish.GLASS)
        compose.assertAccessible()
        compose.writeScreenshot("widget-config-finish")
    }

    /** The four tiles side by side, from the narrowest phone in use up. */
    @Test
    @Config(qualifiers = "en-rGB-w360dp-h891dp-xhdpi")
    fun `the four finishes stand in one row on a 360dp phone`() {
        show(WidgetKind.GLANCE)
        scrollToText("Aurora")
        val tops = finishNames.map { compose.onNodeWithText(it).getUnclippedBoundsInRoot().top }
        assertThat(tops.toSet()).hasSize(1)
        compose.assertAccessible()
        compose.writeScreenshot("widget-config-finish-360")
    }

    @Test
    @Config(qualifiers = "en-rGB-w411dp-h891dp-xhdpi", fontScale = 2f)
    fun `at twice the text size the four finishes are two over two, never three and one`() {
        show(WidgetKind.GLANCE)
        scrollToText("Aurora")
        val tops = finishNames.map { compose.onNodeWithText(it).getUnclippedBoundsInRoot().top }
        assertThat(tops[0]).isEqualTo(tops[1])
        assertThat(tops[2]).isEqualTo(tops[3])
        assertThat(tops[2]).isGreaterThan(tops[0])
        compose.writeScreenshot("widget-config-finish-large-text")
    }

    @Test
    fun `the finishes keep one row while each tile keeps its width at the text size`() {
        // The group on a 411dp and a 360dp phone: the screen less the group's margins and its own.
        assertThat(finishTilesPerRow(4, 411.dp - 32.dp - 24.dp, fontScale = 1f)).isEqualTo(4)
        assertThat(finishTilesPerRow(4, 360.dp - 32.dp - 24.dp, fontScale = 1f)).isEqualTo(4)
        assertThat(finishTilesPerRow(4, 411.dp - 32.dp - 24.dp, fontScale = 1.3f)).isEqualTo(2)
        assertThat(finishTilesPerRow(4, 360.dp - 32.dp - 24.dp, fontScale = 1.15f)).isEqualTo(2)
        assertThat(finishTilesPerRow(4, 100.dp, fontScale = 1f)).isEqualTo(2)
    }

    private val finishNames = listOf("Flat", "Glow", "Glass", "Aurora")

    private fun scrollToText(text: String) {
        compose.onNodeWithTag(WidgetConfigTags.LIST).performScrollToNode(hasText(text))
    }

    @Test
    fun `the list shows every cap until the reader ticks some, starting from all`() {
        show(WidgetKind.GLANCE)
        scrollTo(WidgetConfigTags.ALL_CAPS)
        compose.onNodeWithTag(WidgetConfigTags.ALL_CAPS).performClick()
        assertThat(look.glanceCaps).containsExactly(1L, 2L, 3L, 4L, 5L)
        scrollTo(WidgetConfigTags.cap(3))
        compose.onNodeWithTag(WidgetConfigTags.cap(3)).performClick()
        assertThat(look.glanceCaps).containsExactly(1L, 2L, 4L, 5L)
        compose.writeScreenshot("widget-config-glance-chosen")
    }

    @Test
    fun `the last cap ticked cannot be unticked`() {
        look = WidgetLook(glanceCaps = setOf(2L))
        show(WidgetKind.GLANCE)
        scrollTo(WidgetConfigTags.cap(2))
        compose.onNodeWithTag(WidgetConfigTags.cap(2)).performClick()
        assertThat(look.glanceCaps).containsExactly(2L)
    }

    @Test
    fun `at a glance, the closest or one cap, and the sentence`() {
        show(WidgetKind.WORDS)
        scrollTo(WidgetConfigTags.cap(5))
        compose.onNodeWithTag(WidgetConfigTags.cap(5)).performClick()
        assertThat(look.wordsCap).isEqualTo(5L)
        scrollTo(WidgetConfigTags.CLOSEST)
        compose.onNodeWithTag(WidgetConfigTags.CLOSEST).performClick()
        assertThat(look.wordsCap).isNull()
        scrollTo(WidgetConfigTags.SENTENCE)
        compose.onNodeWithTag(WidgetConfigTags.SENTENCE).performClick()
        assertThat(look.showSentence).isFalse()
        scrollTo(WidgetConfigTags.DONE)
        compose.onNodeWithTag(WidgetConfigTags.DONE).performClick()
        assertThat(done).isTrue()
        compose.writeScreenshot("widget-config-words")
    }

    @Test
    fun `at a glance, the other caps are every one or those ticked, never the card's own`() {
        look = WidgetLook(wordsCap = 1L)
        show(WidgetKind.WORDS)
        scrollTo(WidgetConfigTags.OTHERS)
        compose.onNodeWithTag(WidgetConfigTags.OTHERS).performClick()
        assertThat(look.showOthers).isTrue()
        scrollTo(WidgetConfigTags.ALL_OTHERS)
        compose.onNodeWithTag(WidgetConfigTags.ALL_OTHERS).performClick()
        // The card's own cap is not among the others it could tick.
        assertThat(look.otherCaps).containsExactly(2L, 3L, 4L, 5L)
        compose.onNodeWithTag(WidgetConfigTags.other(1)).assertDoesNotExist()
        scrollTo(WidgetConfigTags.other(4))
        compose.onNodeWithTag(WidgetConfigTags.other(4)).performClick()
        assertThat(look.otherCaps).containsExactly(2L, 3L, 5L)
        compose.assertAccessible()
        compose.writeScreenshot("widget-config-words-others")
    }

    @Test
    fun `turning the other caps on shows them on a card two rows high`() {
        show(WidgetKind.WORDS)
        compose.onNodeWithTag(WidgetConfigTags.LIST).performScrollToNode(hasTestTag(WidgetConfigTags.OTHERS))
        compose.onNodeWithTag(WidgetConfigTags.OTHERS).performClick()
        compose.waitForIdle()
        compose.onNodeWithTag(WidgetConfigTags.SIZES).performScrollToNode(hasText("4×2"))
        compose.onNodeWithText("4×2").assertIsSelected()
        compose.onNodeWithTag(WidgetConfigTags.LIST).performScrollToNode(hasTestTag(WidgetConfigTags.SIZES))
        compose.writeScreenshot("widget-config-words-others-preview")
    }

    @Test
    fun `either card can hide its amounts, the real card above showing what stays`() {
        show(WidgetKind.GLANCE)
        scrollTo(WidgetConfigTags.HIDE_AMOUNTS)
        compose.onNodeWithText("Hide the amounts").assertExists()
        compose.onNodeWithTag(WidgetConfigTags.HIDE_AMOUNTS).performClick()
        assertThat(look.hideAmounts).isTrue()
        compose.assertAccessible()
        compose.writeScreenshot("widget-config-hidden")
    }

    @Test
    fun `with no caps yet, it says the card will show them`() {
        show(WidgetKind.WORDS, WidgetSamples.model(context).copy(caps = emptyList()))
        scrollTo(WidgetConfigTags.CLOSEST)
        compose.onNodeWithText("No caps yet", substring = true).assertExists()
    }

    @Test
    @Config(qualifiers = "en-rGB-w411dp-h891dp-xxhdpi", fontScale = 2f)
    fun `at twice the text size, nothing is cut`() {
        show(WidgetKind.WORDS)
        compose.walkPage(hasTestTag(WidgetConfigTags.LIST), "widget-config-large-text", maxScreens = 30)
    }

    @Test
    @Config(qualifiers = "en-rGB-w841dp-h701dp-xxhdpi")
    fun `on an open foldable, a centred column`() {
        show(WidgetKind.GLANCE)
        compose.walkPage(hasTestTag(WidgetConfigTags.LIST), "widget-config-foldable")
    }

    @Test
    @Config(qualifiers = "it-rIT-w411dp-h891dp-xhdpi")
    fun `in Italian`() {
        show(WidgetKind.WORDS)
        compose.onNodeWithText("Questa scheda").assertExists()
        compose.onNodeWithText("Sfondo").assertExists()
        compose.writeScreenshot("widget-config-it")
    }
}
