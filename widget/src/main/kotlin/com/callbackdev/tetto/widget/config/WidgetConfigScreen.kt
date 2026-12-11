package com.callbackdev.tetto.widget.config

import android.graphics.Paint
import android.graphics.Rect
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.add
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.core.graphics.createBitmap
import com.callbackdev.tetto.core.designsystem.components.CapBadge
import com.callbackdev.tetto.core.designsystem.components.GroupDivider
import com.callbackdev.tetto.core.designsystem.components.GroupHeader
import com.callbackdev.tetto.core.designsystem.components.SettingsGroup
import com.callbackdev.tetto.core.designsystem.components.SwitchRow
import com.callbackdev.tetto.core.designsystem.icons.TettoIcons
import com.callbackdev.tetto.core.designsystem.icons.symbol
import com.callbackdev.tetto.core.designsystem.theme.FinishedGround
import com.callbackdev.tetto.core.designsystem.theme.padding
import com.callbackdev.tetto.core.designsystem.theme.pageGutter
import com.callbackdev.tetto.core.designsystem.theme.widgetCardContainer
import com.callbackdev.tetto.core.model.CapState
import com.callbackdev.tetto.core.model.UserSettings
import com.callbackdev.tetto.core.model.WidgetCardColor
import com.callbackdev.tetto.core.model.WidgetFinish
import com.callbackdev.tetto.core.model.WidgetGround
import com.callbackdev.tetto.core.model.WidgetLook
import com.callbackdev.tetto.widget.GroundPainter
import com.callbackdev.tetto.widget.R
import com.callbackdev.tetto.widget.WidgetEdgeStroke
import com.callbackdev.tetto.widget.WidgetKind
import com.callbackdev.tetto.widget.WidgetModel
import com.callbackdev.tetto.widget.isNight
import com.callbackdev.tetto.widget.widgetCardFill
import com.callbackdev.tetto.widget.widgetDressFor
import com.callbackdev.tetto.widget.widgetFinishedGround
import kotlin.math.roundToInt

/** Tags for the tests. */
object WidgetConfigTags {
    const val LIST = "widget_config_list"
    const val SIZES = "widget_config_sizes"
    const val ALL_CAPS = "widget_config_all_caps"
    const val SENTENCE = "widget_config_sentence"
    const val OTHERS = "widget_config_others"
    const val ALL_OTHERS = "widget_config_all_others"
    const val HIDE_AMOUNTS = "widget_config_hide_amounts"
    const val CLOSEST = "widget_config_closest"
    const val DONE = "widget_config_done"

    fun cap(id: Long) = "widget_config_cap_$id"

    fun other(id: Long) = "widget_config_other_$id"
}

/**
 * One card's settings (PLANNING.md §7), reached when it is placed and from the launcher's long
 * press: the card at the top, at the sizes it can be given; then what it is painted on, and which
 * caps it shows (and, on «At a glance», its sentence and the other caps), and whether it shows any amount at all (owner,
 * 6 Nov 2026: the real card above says what hiding them leaves). Every choice is saved as it is made and redraws
 * this one card; «Reset this card» puts it back as it was placed, «Done» only closes the door.
 *
 * [model] is the reader's caps as the card reads them; [sample] says the preview draws sample caps
 * instead, because there is none yet.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WidgetConfigScreen(
    kind: WidgetKind,
    look: WidgetLook,
    model: WidgetModel?,
    preview: WidgetModel?,
    placed: DpSize?,
    onLook: (WidgetLook) -> Unit,
    onOpacityDrag: (Int) -> Unit,
    onOpacityDone: () -> Unit,
    onDone: () -> Unit,
    sample: Boolean = false,
) {
    val gutter = pageGutter(sideInsets = false)
    val settings = model?.settings ?: UserSettings()
    // An ended one-off is on no card's list: «List» leaves it out, and «At a glance» names it
    // only while it was chosen before it ended (owner, 6 Nov 2026).
    val caps = model?.caps.orEmpty().filter { !it.ended || (kind == WidgetKind.WORDS && it.cap.id == look.wordsCap) }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.widget_config_title)) },
                windowInsets = TopAppBarDefaults.windowInsets.add(gutter.asInsets()),
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(gutter)
                .padding(bottom = 24.dp)
                .testTag(WidgetConfigTags.LIST),
        ) {
            PreviewSection(
                kind,
                preview?.copy(look = look),
                placed,
                sample,
                tall = kind == WidgetKind.WORDS && look.showOthers,
            )

            GroupHeader(stringResource(R.string.widget_config_background))
            SettingsGroup {
                GroundChoices(look, settings, onLook)
                GroupDivider()
                OpacityRow(look.opacityPct, onOpacityDrag, onOpacityDone)
            }

            GroupHeader(stringResource(R.string.widget_config_finish))
            SettingsGroup {
                FinishChoices(look, settings, onLook)
            }

            when (kind) {
                WidgetKind.GLANCE -> {
                    GroupHeader(stringResource(R.string.widget_config_caps))
                    SettingsGroup { GlanceCapsChoice(look, caps, onLook) }
                }

                WidgetKind.WORDS -> {
                    GroupHeader(stringResource(R.string.widget_config_cap))
                    SettingsGroup { WordsCapChoice(look, caps, onLook) }
                    SettingsGroup(Modifier.padding(top = 12.dp)) {
                        SwitchRow(
                            label = stringResource(R.string.widget_config_sentence),
                            note = stringResource(R.string.widget_config_sentence_note),
                            checked = look.showSentence,
                            onChange = { onLook(look.copy(showSentence = it)) },
                            modifier = Modifier.testTag(WidgetConfigTags.SENTENCE),
                        )
                    }
                    SettingsGroup(Modifier.padding(top = 12.dp)) { OtherCapsChoice(look, caps, onLook) }
                }
            }

            GroupHeader(stringResource(R.string.widget_config_privacy))
            SettingsGroup {
                SwitchRow(
                    label = stringResource(R.string.widget_config_hide_amounts),
                    note = stringResource(R.string.widget_config_hide_amounts_note),
                    checked = look.hideAmounts,
                    onChange = { onLook(look.copy(hideAmounts = it)) },
                    modifier = Modifier.testTag(WidgetConfigTags.HIDE_AMOUNTS),
                )
            }

            // The one control that undoes the others: outlined, in the error colour, at the foot.
            OutlinedButton(
                onClick = { onLook(WidgetLook()) },
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 24.dp),
            ) {
                Text(stringResource(R.string.widget_config_reset))
            }
            Button(
                onClick = onDone,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 12.dp)
                    .testTag(WidgetConfigTags.DONE),
            ) {
                Text(stringResource(R.string.widget_config_done))
            }
        }
    }
}

/**
 * «List»'s caps: every cap, or the ones ticked. Unticking «Every cap» starts from all of
 * them ticked, so nothing disappears from the card at once; the last one ticked cannot be unticked
 * (a card with no cap chosen would show them all, which is not what unticking says).
 */
@Composable
private fun GlanceCapsChoice(look: WidgetLook, caps: List<CapState>, onLook: (WidgetLook) -> Unit) {
    CapsChoice(
        chosen = look.glanceCaps,
        caps = caps,
        allLabel = stringResource(R.string.widget_config_all_caps),
        allNote = stringResource(R.string.widget_config_all_caps_note),
        allTag = WidgetConfigTags.ALL_CAPS,
        capTag = WidgetConfigTags::cap,
        onChosen = { onLook(look.copy(glanceCaps = it)) },
    )
}

/**
 * «The other caps» on «At a glance» (owner, 14 Nov 2026): the switch, and once on, which of them, as
 * «List» chooses its caps; the card's own cap, where the reader named one, is not among
 * them. The real card above takes a size two rows high, where the row is drawn, if it was on one
 * that has no room for it.
 */
@Composable
private fun OtherCapsChoice(look: WidgetLook, caps: List<CapState>, onLook: (WidgetLook) -> Unit) {
    SwitchRow(
        label = stringResource(R.string.widget_config_others),
        note = stringResource(R.string.widget_config_others_note),
        checked = look.showOthers,
        onChange = { onLook(look.copy(showOthers = it)) },
        modifier = Modifier.testTag(WidgetConfigTags.OTHERS),
    )
    if (look.showOthers) {
        GroupDivider()
        CapsChoice(
            chosen = look.otherCaps,
            caps = caps.filter { !it.ended && it.cap.id != look.wordsCap },
            allLabel = stringResource(R.string.widget_config_all_others),
            allNote = stringResource(R.string.widget_config_all_others_note),
            allTag = WidgetConfigTags.ALL_OTHERS,
            capTag = WidgetConfigTags::other,
            onChosen = { onLook(look.copy(otherCaps = it)) },
        )
    }
}

/**
 * Every cap, or the ones ticked ([chosen] null for every one). Unticking the switch starts from
 * all of them ticked, so nothing disappears from the card at once; the last one ticked cannot be
 * unticked (a card with no cap chosen would show them all, which is not what unticking says).
 */
@Composable
private fun CapsChoice(
    chosen: Set<Long>?,
    caps: List<CapState>,
    allLabel: String,
    allNote: String,
    allTag: String,
    capTag: (Long) -> String,
    onChosen: (Set<Long>?) -> Unit,
) {
    val alive = chosen?.filter { id -> caps.any { it.cap.id == id } }?.toSet()?.takeIf { it.isNotEmpty() }
    SwitchRow(
        label = allLabel,
        note = if (alive == null) allNote else stringResource(R.string.widget_config_chosen_caps_note),
        checked = alive == null,
        onChange = { all -> onChosen(if (all) null else caps.map { it.cap.id }.toSet()) },
        modifier = Modifier.testTag(allTag),
    )
    if (caps.isEmpty()) {
        GroupDivider()
        NoCapsNote()
    } else if (alive != null) {
        caps.forEach { state ->
            GroupDivider()
            val ticked = state.cap.id in alive
            CapRow(
                state = state,
                selected = ticked,
                role = Role.Checkbox,
                enabled = !ticked || alive.size > 1,
                tag = capTag(state.cap.id),
                onPick = { onChosen(if (ticked) alive - state.cap.id else alive + state.cap.id) },
            ) { enabled -> Checkbox(checked = ticked, onCheckedChange = null, enabled = enabled) }
        }
    }
}

/** «At a glance»'s cap: the one closest to its cap, or one the reader names. */
@Composable
private fun WordsCapChoice(look: WidgetLook, caps: List<CapState>, onLook: (WidgetLook) -> Unit) {
    val chosen = look.wordsCap?.takeIf { id -> caps.any { it.cap.id == id } }
    Column(Modifier.selectableGroup()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .selectable(selected = chosen == null, onClick = {
                    onLook(look.copy(wordsCap = null))
                }, role = Role.RadioButton)
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .testTag(WidgetConfigTags.CLOSEST),
        ) {
            RadioButton(selected = chosen == null, onClick = null)
            Column(Modifier.weight(1f).padding(start = 12.dp)) {
                Text(stringResource(R.string.widget_config_closest), style = MaterialTheme.typography.bodyLarge)
                Text(
                    stringResource(R.string.widget_config_closest_note),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        if (caps.isEmpty()) {
            GroupDivider()
            NoCapsNote()
        }
        caps.forEach { state ->
            GroupDivider()
            CapRow(
                state = state,
                selected = chosen == state.cap.id,
                role = Role.RadioButton,
                enabled = true,
                onPick = { onLook(look.copy(wordsCap = state.cap.id)) },
            ) { RadioButton(selected = chosen == state.cap.id, onClick = null) }
        }
    }
}

@Composable
private fun NoCapsNote() {
    Text(
        text = stringResource(R.string.widget_config_no_caps),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
    )
}

/** A cap to pick: its control, its badge and its name, the whole row the touch target. */
@Composable
private fun CapRow(
    state: CapState,
    selected: Boolean,
    role: Role,
    enabled: Boolean,
    onPick: () -> Unit,
    tag: String = WidgetConfigTags.cap(state.cap.id),
    control: @Composable (Boolean) -> Unit,
) {
    val modifier = if (role == Role.Checkbox) {
        Modifier.toggleable(value = selected, enabled = enabled, role = role, onValueChange = { onPick() })
    } else {
        Modifier.selectable(selected = selected, enabled = enabled, role = role, onClick = onPick)
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .then(modifier)
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .testTag(tag),
    ) {
        control(enabled)
        CapBadge(state.cap.icon.symbol, modifier = Modifier.padding(start = 12.dp))
        Text(
            text = state.cap.name,
            style = MaterialTheme.typography.bodyLarge,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f).padding(start = 12.dp),
        )
    }
}

/** What the ground question offers, in order. Every [WidgetGround] has its row. */
internal val WidgetGroundChoices: List<Pair<WidgetGround, Int>> = listOf(
    WidgetGround.LIGHT to R.string.widget_bg_light,
    WidgetGround.DARK to R.string.widget_bg_dark,
    WidgetGround.SYSTEM to R.string.widget_bg_system,
    WidgetGround.COLOR to R.string.widget_bg_color,
)

/** The finishes, from the quietest to the liveliest. Every [WidgetFinish] has its row. */
internal val WidgetFinishChoices: List<Pair<WidgetFinish, Int>> = listOf(
    WidgetFinish.FLAT to R.string.widget_finish_flat,
    WidgetFinish.GLOW to R.string.widget_finish_glow,
    WidgetFinish.GLASS to R.string.widget_finish_glass,
    WidgetFinish.AURORA to R.string.widget_finish_aurora,
)

/** The seven, in their order. Every [WidgetCardColor] has its swatch. */
internal val WidgetCardColorChoices: List<Pair<WidgetCardColor, Int>> = listOf(
    WidgetCardColor.BLUE to R.string.widget_color_blue,
    WidgetCardColor.AZURE to R.string.widget_color_azure,
    WidgetCardColor.GREEN to R.string.widget_color_green,
    WidgetCardColor.TEAL to R.string.widget_color_teal,
    WidgetCardColor.PLUM to R.string.widget_color_plum,
    WidgetCardColor.CLAY to R.string.widget_color_clay,
    WidgetCardColor.OCHRE to R.string.widget_color_ochre,
)

/**
 * What kind of card, each row with a swatch of the ground it paints; and, once «A colour» is
 * picked, which colour, as a strip of swatches with the chosen one's name under it (a swatch is
 * never the only label).
 */
@Composable
private fun GroundChoices(look: WidgetLook, settings: UserSettings, onLook: (WidgetLook) -> Unit) {
    val context = LocalContext.current
    val dress = widgetDressFor(context, settings)
    val night = isNight(context)
    Column(Modifier.selectableGroup()) {
        WidgetGroundChoices.forEach { (ground, label) ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .selectable(selected = look.ground == ground, onClick = {
                        onLook(look.copy(ground = ground))
                    }, role = Role.RadioButton)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
            ) {
                RadioButton(selected = look.ground == ground, onClick = null)
                Text(
                    text = stringResource(label),
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.weight(1f).padding(horizontal = 12.dp),
                )
                val swatch = Modifier
                    .size(width = 44.dp, height = 30.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(10.dp))
                val full = look.copy(ground = ground, opacityPct = 100)
                if (ground == WidgetGround.SYSTEM) {
                    // The phone's choice, drawn as both of its answers on a diagonal.
                    Canvas(swatch) {
                        drawRect(dress.lightScheme.surface)
                        drawPath(
                            Path().apply {
                                moveTo(size.width, 0f)
                                lineTo(size.width, size.height)
                                lineTo(0f, size.height)
                                close()
                            },
                            dress.darkScheme.surface,
                        )
                    }
                } else {
                    Box(swatch.background(widgetCardFill(full, dress, night)))
                }
            }
        }
    }
    if (look.ground == WidgetGround.COLOR) {
        ColorSwatches(look.cardColor) { onLook(look.copy(cardColor = it)) }
    }
}

/**
 * Flat, or one of the three lights over whichever ground was picked (`docs/adr/0003-widgets.md`,
 * decision 16), as four tiles side by side, each this card's own ground so finished and large
 * enough to show it (owner, 1 Dec 2026: at a swatch's size the four "seem almost the same"), the
 * name under each. Four to a row where a tile keeps its width at the reader's text size, else two
 * over two.
 */
@Composable
private fun FinishChoices(look: WidgetLook, settings: UserSettings, onLook: (WidgetLook) -> Unit) {
    val context = LocalContext.current
    val dress = widgetDressFor(context, settings)
    val night = isNight(context)
    val density = LocalDensity.current
    BoxWithConstraints(Modifier.padding(horizontal = FinishGroupInset, vertical = FinishGroupInset)) {
        val perRow = finishTilesPerRow(WidgetFinishChoices.size, maxWidth, density.fontScale)
        val tileWidth = (maxWidth - FinishTileGap * (perRow - 1)) / perRow
        val pictureSize = DpSize(tileWidth - FinishTileRing * 2, FinishTileHeight)
        // Rows of equal weights, so rounding can never push the last tile onto a line of its own.
        Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(FinishTileGap)) {
            WidgetFinishChoices.chunked(perRow).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(FinishTileGap)) {
                    row.forEach { (finish, label) ->
                        val chosen = look.finish == finish
                        // The finish itself, whole: a tile does not thin with the card's opacity.
                        val shown = look.copy(finish = finish, opacityPct = 100)
                        // Keyed by what is painted, not by the dress: the wallpaper's schemes are
                        // new objects at every composition, and would repaint all four each time.
                        val ground = widgetFinishedGround(shown, dress, night)
                        val fill = widgetCardFill(shown, dress, night)
                        val picture = remember(ground, fill, density.density, pictureSize) {
                            finishSwatch(ground, fill, density.density, pictureSize)
                        }
                        FinishTile(picture, stringResource(label), chosen, Modifier.weight(1f)) {
                            onLook(look.copy(finish = finish))
                        }
                    }
                }
            }
        }
    }
}

/** One finish: its picture in a ring (the chosen one's in the accent) and its name under it. */
@Composable
private fun FinishTile(picture: ImageBitmap, label: String, chosen: Boolean, modifier: Modifier, onPick: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(FinishTileCorner + FinishTileRing))
            .selectable(selected = chosen, onClick = onPick, role = Role.RadioButton)
            .padding(bottom = 4.dp),
    ) {
        Image(
            bitmap = picture,
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    width = if (chosen) 2.dp else 1.dp,
                    color = if (chosen) scheme.primary else scheme.outlineVariant,
                    shape = RoundedCornerShape(FinishTileCorner + FinishTileRing),
                )
                .padding(FinishTileRing)
                .height(FinishTileHeight)
                .clip(RoundedCornerShape(FinishTileCorner)),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (chosen) FontWeight.Medium else FontWeight.Normal,
            color = if (chosen) scheme.primary else scheme.onSurface,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 6.dp),
        )
    }
}

/**
 * A tile's picture at [size]: [ground], painted by the same painter as the card's, thread
 * included; or [fill] alone, the flat card.
 */
private fun finishSwatch(ground: FinishedGround?, fill: Color, density: Float, size: DpSize): ImageBitmap {
    val w = (size.width.value * density).roundToInt().coerceAtLeast(1)
    val h = (size.height.value * density).roundToInt().coerceAtLeast(1)
    val bitmap = createBitmap(w, h)
    val canvas = android.graphics.Canvas(bitmap)
    if (ground == null) {
        canvas.drawColor(fill.toArgb())
    } else {
        val painted = GroundPainter.paintGround(ground, w, h, 1f)
        canvas.drawBitmap(painted, null, Rect(0, 0, w, h), Paint(Paint.FILTER_BITMAP_FLAG))
        ground.edge?.let { edge ->
            val strip = GroundPainter.paintEdge(
                edge,
                w,
                FinishTileCorner.value * density,
                WidgetEdgeStroke.value * density,
                1f,
            )
            canvas.drawBitmap(strip, 0f, if (edge.top) 0f else (h - strip.height).toFloat(), null)
        }
    }
    return bitmap.asImageBitmap()
}

private val FinishTileHeight = 52.dp
private val FinishTileCorner = 12.dp

/** The ring a tile wears: the chosen one's border, and the air between it and the picture. */
private val FinishTileRing = 3.dp
private val FinishTileGap = 8.dp

/** The air between the group's edge and its tiles, on every side. */
private val FinishGroupInset = 12.dp

/**
 * The narrowest a tile may be at the default text size before the four go two over two: room for
 * the longest name with air on both sides, and the 70 dp a 360 dp phone, the narrowest in use,
 * leaves each of four.
 */
private val FinishTileMinWidth = 64.dp

/**
 * How many of [count] finishes stand in a row [width] wide: all of them where each keeps
 * [FinishTileMinWidth] at the reader's text size ([fontScale]), else two, so that four are two
 * over two and never three and one.
 */
internal fun finishTilesPerRow(count: Int, width: Dp, fontScale: Float): Int {
    val each = (width - FinishTileGap * (count - 1)) / count
    return if (each >= FinishTileMinWidth * fontScale) count else 2
}

@Composable
private fun ColorSwatches(selected: WidgetCardColor, onPick: (WidgetCardColor) -> Unit) {
    Column(modifier = Modifier.padding(start = 10.dp, end = 2.dp, bottom = 12.dp)) {
        // Each colour is a 48dp target around its 36dp disc (the chosen one's included), side by
        // side: the gaps between the discs are the targets' own. The strip starts under the radio
        // buttons, so the first disc lines up with them and seven fit one row from a 384dp phone;
        // where they do not (a 360dp phone, a larger display size), the rows are balanced, four
        // over three, never one alone.
        BoxWithConstraints {
            FlowRow(
                maxItemsInEachRow = swatchesPerRow(WidgetCardColorChoices.size, maxWidth),
                modifier = Modifier.selectableGroup(),
            ) {
                WidgetCardColorChoices.forEach { (color, label) ->
                    val chosen = color == selected
                    val name = stringResource(label)
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(48.dp)
                            .selectable(selected = chosen, onClick = { onPick(color) }, role = Role.RadioButton)
                            .semantics { contentDescription = name },
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .border(
                                    width = if (chosen) 2.dp else 0.dp,
                                    color = if (chosen) MaterialTheme.colorScheme.primary else Color.Transparent,
                                    shape = CircleShape,
                                )
                                .padding(if (chosen) 4.dp else 0.dp)
                                .clip(CircleShape)
                                .background(widgetCardContainer(color)),
                        ) {
                            if (chosen) {
                                // Every card colour is a dark ground under white ink.
                                Icon(
                                    TettoIcons.Check,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
        Text(
            text = stringResource(WidgetCardColorChoices.first { it.first == selected }.second),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 6.dp),
        )
    }
}

/** How solid the card is: the name and the value on one line, the slider under them, in steps of 5%. */
@Composable
private fun OpacityRow(pct: Int, onChange: (Int) -> Unit, onDone: () -> Unit) {
    // The thumb stands where the caller says, not where the finger left it: the value is told to
    // the state at every composition.
    val slider = remember { SliderState(steps = 19, trackRange = 0f..100f) }
    slider.value = pct.toFloat()
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(R.string.widget_config_opacity),
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = when (pct) {
                    100 -> stringResource(R.string.widget_opacity_full)
                    0 -> stringResource(R.string.widget_opacity_transparent)
                    else -> stringResource(R.string.widget_opacity_percent, pct)
                },
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Slider(
            state = slider,
            onValueChange = { raw -> onChange((raw / 5f).roundToInt() * 5) },
            onValueChangeFinished = onDone,
        )
    }
}

/** A swatch's touch target: the 48dp a finger needs, never less to fit one more. */
private val SwatchTarget = 48.dp

/**
 * How many swatches a row of the colour strip holds: all of them where they fit, and where they
 * do not, as few rows as they need, balanced, so the strip never leaves one colour alone under
 * the rest.
 */
internal fun swatchesPerRow(count: Int, width: Dp): Int {
    val fits = (width / SwatchTarget).toInt().coerceIn(1, count.coerceAtLeast(1))
    val rows = (count + fits - 1) / fits
    return (count + rows - 1) / rows
}
