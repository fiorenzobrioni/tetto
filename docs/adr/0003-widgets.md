# ADR 0003: The widgets, the numpad over the home screen and the launcher's shortcuts (Phase 5)

- Status: accepted
- Date: 2026-11-05

## Context

VISION.md promises the family's pair on the home screen, «At a glance» and «In words», on the
family's card; a spend added from the home screen in two touches and the amount; the launcher's
four shortcuts; and cards that are fresh without polling. PLANNING.md §7 sets the forms, the taps
and the refresh, and binds «In words» to **the family's circle**: the ring of the sisters' ring
cards, at the same size for every size of card (owner, 5 Nov 2026). The sisters' widget modules
are the family's working answer to most of it (the card, the inks, the arithmetic of what fits
measured in the launcher's face, the settings screen with the live card, the generated previews,
the refresh that keeps the process awake for exactly the redraw it asked for); what Tetto adds is
money, a ring per cap, and a numpad that opens over the home screen.

## Decisions

1. **The family's card, carried over.** The launcher's own corner
   (`system_app_widget_background_radius`), the insets (14 dp; 6 dp snug on a row; 8 dp on one
   cell), the four grounds (light, dark, the phone's, one of the six colours of `WidgetPalette.kt`),
   the opacity and the ink rule (`widgetInk`: the card is its own ground from half opacity, the
   wallpaper's hint below it), every ink resolved against the ground the card really has; the
   measuring in the launcher's face (`textEm`, `measureWidgetLines`, a 6% margin); the guarded
   load that never leaves Glance's spinner on screen; `WidgetRefresh`'s revision, so a live
   session reloads; the receivers' cleanup that never finishes a pending result twice.
   `WidgetCardColor` moved to `:core:model`, with the card's look (`WidgetLook`), as §5 names it;
   its hexes stay in the design system's `WidgetPalette.kt`.

2. **What fits is pure Kotlin** (`GlanceFit`, `:core:domain`): the widget measures, the domain
   decides, the tests pin the decisions at the reference grants (one cell 85 dp; rows 85, 189,
   293; two, three, four cells 159, 250, 340; the owner's two-by-two, 188 × 218).
   - **«In words»**: one cell, the cell's circle with the figure under it where it fits; one row,
     the row's circle, what is left over the cap and its last day, the pace at the far edge where
     those words stay whole; two rows and up, the tall circle in the top trailing corner, the
     name beside it where 56 dp are left, the hero ("€12 left", 34 sp), the cap's sentence, and
     the last words.
   - **The family's circle** is `cellCircle`, `rowCircle`, `tallCircle`, copied constant for
     constant: 69; 44, 56, 56; 52.75, 73.75, 73.75; 104, 104, 119.25; without the sentence 95
     two rows high; the owner's two-by-two 81.75 and 104. `GlanceFitTest` pins the arithmetic,
     `WidgetFitTest` the ring's side on the card as drawn, and that it does not change with the
     cap shown. The words are counted as the family's band counts them (1.32 em a line, nothing
     more): at the default text size, the circle and the band it budgets stand together exactly.
   - **«At a glance»**: one cell, one cap's figure as the hero, the word ("left", "over"), the
     icon and the bar where the height leaves them; one row, slots of 60 dp at least (two, three,
     four on two, three, four cells), each its icon and figure, its name and its bar, the last
     slot counting the rest ("+3"); two rows and up, a grid of one, two or three columns, each
     item its icon, name, figure and bar on one line, "3 more" where the caps do not all fit.
   - **Glance's eleventh child**: no container holds more than five groups (`GROUP_MAX`), a row
     of slots or of items at most nine children with its gaps; the tests count them.

3. **Over is said in words on the cards too.** "€30 over" in the over ink (Material's `error`
   of the dress, 4.5:1 or better on every solid ground, pinned by `WidgetInkTest`); on a slot,
   the word "over" in the name's place; on one cell with no room under the ring, the word inside
   it, in the icon's place. The ring and the bar are full past the cap; spending ahead of the days
   takes the *attention* ink; a thin mark, over a sliver of the card's own ground, says where
   today falls in the period. Glance cannot ask for tabular figures: the launcher's face draws
   them as it draws every card's.

4. **The ring is a bitmap**, painted at the size shown, capped at 416 px a side, one per card,
   with the cap's icon drawn in its middle from the same Material Symbols path data the app's
   badges use (`CapIconDrawing`, `:core:designsystem`): an arc with round caps, the mark for
   today at any day of the period, in any of the card's inks, is the one drawing boxes cannot
   build. The bars are boxes (track, fill, mark): no bitmap where boxes do.

5. **The last words of a tall card take the fullest form the card has the lines for** (§15,
   5 Nov 2026, Phase 5): "of €20 · until Sunday" on one line; broken at its separator ("of €20"
   over "until Sunday"); the day alone. With the name nowhere beside the circle, the name takes
   the cap's place ("Coffee · until Sunday", "Coffee" over "until Sunday", "Coffee"). The
   sentence says how much a day, never until when: the day is the last words'. A row's second
   line likewise ("Coffee · until Sunday", "until Sunday", "Coffee"), and a name beside the
   circle steps down to 14 and 13 sp before a word of it would break.

6. **Pushed, never polled** (PLANNING.md §9). A write: `WidgetUpdater` hears Room's invalidation
   of the caps' tables (after the transaction commits, whatever wrote it: the caps screen, the
   numpad over the home screen, the first run, a restore, an erase) and the settings, and redraws
   the cards while one is placed. Midnight: one `AlarmManager.set(RTC)`, inexact and non-wakeup,
   a second past the next local midnight, armed after every render while a card is placed,
   disarmed with the last card (`MidnightAlarm`). The exempt broadcasts (time set, zone,
   language, package replaced), from the manifest; a boot sends the cards their update. Every
   render runs the catch-up first (`CapsRepository.currentStates`): a card never shows a period
   that should have closed. Whatever asked stays until the cards are drawn. No service of
   Tetto's, no periodic work, no wakelock of its own; Glance's WorkManager brings its own.

7. **Touches** (§7, Taps). A cap opens `QuickAddActivity` on it; on «In words» the whole card is
   its cap. The rest of «At a glance» (its air, the count of the rest) opens the caps screen. Each
   cap's door carries its own data, so two caps' touches are two pending intents. The door is
   named in `:core:data` (`QuickAdd`), where the cards, the shortcuts and the numpad's ViewModel
   can see it; `:app`'s test holds the name to the activity.

8. **The numpad over the home screen** (`QuickAddActivity`, `:app`; `QuickAddViewModel` and the
   sheet, `:feature:caps`): a translucent activity in its own task, out of the recent apps, in
   the reader's appearance, holding the caps screen's numpad in a bottom sheet. After Add the
   sheet becomes one line, "€5.00 added to Coffee", what is left after it and Undo, for four
   seconds stretched by the reader's accessibility timeout, then slides away; a touch outside
   closes it at once, and so does leaving it (home, the screen off). **Undo puts the amount back
   on the numpad**: a spend undone at once is most often a key pressed wrong, and the reader
   fixes it in one touch more. A spend added here takes the evening reminder back from the shade.
   A cap deleted since the card was drawn is said to be gone, with the way into Tetto.

9. **The launcher's shortcuts** (`CapShortcuts`, `:app`): dynamic, the first four caps in the
   reader's order, each its name (short) and "Add a spend to Coffee" (long), its icon the cap's
   symbol on the dress's container as an adaptive bitmap, straight to the numpad. Published again
   when the caps, their order, names or icons, or the palette change (the repository's flow, for
   the life of the process), and when the app's language changes (`onConfigurationChanged`);
   never sent when the launcher already has them (its rate limit). A shortcut whose cap is gone is
   disabled, with the words that say why.

10. **The settings screen** is the family's: the real card, composed by Glance into `RemoteViews`
    and inflated as the launcher does, at the size it has and the reference sizes; the ground and
    its colour; the opacity. Then Tetto's content: «At a glance» every cap, or those ticked (the
    last one cannot be unticked: none chosen would read as all); «In words» the closest to its
    cap, or one cap, and «The sentence». Before any cap exists, the preview draws sample caps and
    says so. Every choice is saved as made and redraws that card.

11. **The pin request** (§8): Settings' «Home screen» group, where the launcher takes the
    request; and the first run's last page, after a run that made caps, where the launcher takes
    it and no card is there yet: «Your caps on the home screen», the real card drawn from the
    reader's new caps, «Add the card» and «Not now» (since 15 Nov 2026, owner: both cards, «At a
    glance» first, each in a choice group with its line, its real card drawn from the reader's new
    caps and its own «Add», then «Done», as the family's first runs offer theirs). The caps are written before the page shows,
    so a process ended on it loses nothing and makes nothing twice. The feature modules reach
    `:widget` through `HomeScreenCards` (`:core:data`), bound by Hilt.

12. **The previews**: static `previewLayout`s for the picker below Android 15 (sample values, the
    default blue card, only views `RemoteViews` inflates); generated ones from Android 15
    (`providePreview`, `WidgetSamples`: five caps on a fixed Wednesday, in the reader's language
    and the phone's currency), published once per app version.

13. **Not backed up**: the looks live in their own file (`widgets`), outside the backup's
    allowlist (ADR 0004): a restore renews the cards' ids, and a look kept under an old id would
    dress nothing, or the wrong card.

**Amended 15 Nov 2026** (owner, for the whole family): the cards take the family's names. The ring
card (`WordsWidget`) is «At a glance» / «A colpo d'occhio», the name every app of the family
gives the card with a picture, and it is declared first (the launcher's list sorts by name, and
«A colpo d'occhio» / «At a glance» sorts before «Elenco» / «List»); it keeps 4×1. The caps' list
(`GlanceWidget`) is «List» / «Elenco», a name for its form as the family's other names are, at
4×2. Above, the names are the ones of the time. The code keeps its names: a card placed on a
home screen is bound to its receiver's class name. A new card wears the app's colour, the
family's violet (the nearest of the colours to the icon's indigo; the owner chose it over a new
indigo), and so does a card never configured; the colours are seven, with the family's ochre.

14. **A finish over the ground** (amendment of 1 Dec 2026, owner, for the whole family: "less
    flat, livelier, keeping a premium, clean design", the finishes tried on the phone first on the
    step counter's cards). A card's ground can be finished, per card, on any ground: **flat** (the
    default, and every card placed before), **Glow** (a light in the upper-left corner, fuller in
    colour, over a ground that deepens toward the lower right: the launcher icon's light, made a
    source), **Glass** (light from above, a one-dp thread along the top edge; along the foot,
    dark, on a light card) or **Aurora** (two hues washed in from opposite corners). Each has a
    shape of its own, so the four are told apart at a glance, on the card and in the settings.
    Reviewed the same day (owner; first on Passo, then here, measured on Tetto's own gallery):
    a finish's 0.06 in OKLab is the reach of its palette, a colour that may stand in one corner
    only, so what the whole card shows is measured on the painted bitmap, where every finish
    stands 0.03 from the flat card on average, pixel by pixel, and as far from each of the
    others, and Glow and Aurora 0.06 apart on a colour (`GroundPainterTest`).

    - **Computed, never a table.** `finishedGround` (`:core:designsystem`, `WidgetFinish.kt`;
      `WidgetFinish` is the look's, in `:core:model`) moves the card's colour in OKLCH and brings
      it back into sRGB by chroma, so one rule serves the seven colours, both dresses' surfaces
      and the wallpaper's colours. Every colour painted keeps the text's two inks at 4.6:1 or
      more and moves the card by 0.06 or more in OKLab (`WidgetFinishTest`): the inks of the
      ground at full solidity, whatever the card's opacity, so a finish is one picture, which
      the opacity only thins (computed for the inks of a see-through card, which bind nothing,
      it changed colours as the opacity crossed 50%, and no longer matched its tile). An ink the
      flat card itself carries under the bar is owed what the flat card gives it. The figure that says
      "over" is display-sized and keeps 3:1 under the same cap (white at 6.8:1 leaves the over
      ink at 3.9:1 or more on the seven colours; pinned on every colour a finish paints by
      `GroundPainterTest`). Aurora's turns stay off yellow-olive, and on
      the colours from red to green, where a turn either way could reach it, one corner turns
      (away from olive, a green's as far as a sea blue; a terracotta's toward amber, where a red
      has room before it) and the other is the card's own colour as a light, fuller and as light
      as the inks allow, so a green card stays green. An aurora deepens nothing: depth is Glow's
      shape, and with a deeper second corner the aurora on green and terracotta was Glow with a
      tint (0.05 from it, card for card, on the gallery's pictures; 0.10 now), ochre by the same rule. A white or dark card's tints take the
      dress's own hue, never grey, the foot of a white pane of glass included. The class is
      `FinishedGround`, not the family's name, because `WidgetGround` is already the look's
      choice of ground here.
    - **The mark for today**: on the ring, a bitmap, its gap is now cut through to the ground
      rather than painted in the card's colour, which on a gradient would be a patch
      (`RingPainter`); on a bar, built from boxes that cannot cut, a finished card draws the mark
      without its halo (`WidgetPalette.halo` null), as a see-through card already did.
    - **Painted** (`GroundPainter`): a `RemoteViews` takes no gradient built at run time. The
      ground is painted at the card's own pixels, each rounded up or down by chance (a grain),
      where the update's grounds fit in 3 MB together, else at a half or a third of them
      (amendment of 22 Dec 2026, below); the glass's
      thread, one pixel sharp, at full size in a strip as tall as the launcher's corner, which it
      follows. A card carries the strip's two ends and a sliver of its run, stretched between
      them, three bitmaps in a row: the whole strip weighed more than the ground under it (about
      275 KB against 110 KB on a four-by-two card, at 2.6 density and a 28 dp corner), and a
      sixth of it draws the same thread to within a level of alpha. Where a card reads right to
      left a row would set each end in the other's corner: there it carries the whole strip,
      which reads the same from both sides (`cardReadsRightToLeft`). A flat card is painted
      exactly as before, and so is a card at no opacity, which has no ground to finish.
    - **No bands** (amendment of 22 Dec 2026, owner: "I see bands"). Two causes. Glass was four
      stops joined by straight runs, the second paler in chroma than its neighbours: a greyish
      stripe a third of the way down and a corner in the slope. It is now one curve, straight in
      OKLab and eased at its ends (`smoothRun`), a touch fuller in colour and its foot at −0.12;
      the washes of Glow and Aurora fall off on a smoothstep (`falloff`). And the ground was
      painted at a quarter of the card's pixels with the platform's ordered dither, whose pattern,
      enlarged, came out as rows. It is now computed in floats and rounded once, with grain. The
      full size weighs about 1.8 MB on a four-by-two card at 2.6 density, where it was 110 KB: the
      cost accepted for it, only for a finished card and only when a card is redrawn. Android
      refuses, by crashing the app, an update whose bitmaps weigh more than a screen and a half, and
      Glance sends every size of a card in one, so `groundScale` shares 3 MB among them.
    - The settings offer it as a group of its own after the background: four tiles side by side,
      each the card's own ground so finished, the name under it (four in a row from a 360 dp
      phone at the default text size, a tile keeping 64 dp times the text size; two over two
      beyond). The ink rule (`widgetInk`) does not change: a finish never
      decides an ink.

15. **A card's settings are carried out by the process, and the card settles as they close**
    (amendment of 1 Dec 2026, owner, for the whole family and tried first on its first app:
    after a change to a card's settings "it does not always update the widget at once; often I
    wait many seconds, or the wake from standby"; then, with the fix on a Samsung S24 Ultra,
    "not instant, but better than before"). Read against the source of Glance 1.2.0. Every
    choice was already saved and repainted as it was made, and that much was right. Two things
    were not robust:

    - **The save and the repaint ran in the settings screen's own scope**, which ends with the
      screen: a choice followed at once by «Done» or back could be saved and never repainted,
      or not saved at all. They are now the process's work (`SettingsWork`,
      `TettoWidgets.applyLook`): the saves one at a time in the order asked, each followed by
      its repaint, off the main thread, and no save waiting for a repaint.
    - **Nothing repainted as the screen closed.** One request that did not get through left
      the card as it was until something else repainted it. The card is now repainted once
      more as the reader leaves (`onPause`: «Done», back, the home gesture), if the visit
      changed it.

    What this does not reach: a card is drawn by a Glance session, a WorkManager job that lives
    45 seconds, and a new one takes a second or a few to draw. A resize is Glance's own work,
    by the same road (`SizeMode.Exact`: every new size is a new composition).

## Consequences

- The merged manifest holds the services Glance and WorkManager declare (as the sisters'):
  `GlanceRemoteViewsService`, `RemoteViewsCompatService`, WorkManager's three; Tetto's own code
  starts none and holds no wakelock. Room's multi-instance service stays removed.
- What only a phone can say waits for the owner's: the cards beside the sisters' ring cards,
  the launcher's grants and its pin dialog, the numpad over the home screen, the shortcuts, and
  `dumpsys alarm` with the screen off (§11 Phase 5, acceptance).
