# Changelog

All notable changes to Tetto are documented here. The format follows
[Keep a Changelog](https://keepachangelog.com/en/1.1.0/); versions follow
[Semantic Versioning](https://semver.org/).

`release.yml` reads the section whose heading matches the tag being pushed (`## [1.0.0]` for
`v1.0.0`) and uses it as the body of the GitHub Release, so a version's entry is written
**before** its tag, and kept to what somebody arriving at that page wants to read.

## [Unreleased]

### Fixed

- **The widgets' finishes without bands.** Glass had a greyish stripe a third of the way down, and
  every finish showed faint steps in its shading. The light now runs in one smooth curve and is
  painted at the card's own pixels.
- **«At a glance» on a very narrow cell.** On a dense home-screen grid, or with a large display
  size, a card less than 72 dp wide said it could not be drawn. It now shows its ring there too.
- **Android's cloud copy is made only when it can be encrypted.** Without a screen lock there is
  nothing to encrypt it with, and now no copy goes to the cloud: the settings already said it was encrypted.
- **The privacy statement in fewer words**, with every fact it had.

## [1.0.0] - 2026-12-09

**The first release.** Tetto is a private, instant budget: a cap for each thing you spend on,
each with its own period, and the screen says what is left of each and until when. A spend is
two touches and the amount, in the app or from the home screen. What a period leaves over goes to
a reserve, and an overspend the reserve cannot cover is forgiven when the period ends. No ledger,
no account, no ads, no tracking, and no permission to use the internet at all.

Android 14 (API 34) or newer. Check the download with the `.sha256` file beside the APK, and the
signing certificate against the fingerprint in the
[README](https://github.com/fiorenzobrioni/tetto#install).

### What is in it

- **Caps, each on its own period**: a day, a week, a month from the day you choose, a year, or
  once, with dates of its own (a trip: €800 until 20 November). What a period leaves over is set
  aside as a reserve, up to one period's cap; an overspend uses the reserve first, and what it
  cannot cover is forgiven when the period ends, so a new period never starts in debt. Amounts
  are kept in whole cents, never rounded on the way.
- **What is left, first**: one sentence on top, then a tile per cap (or, with many caps, a row in
  a list) with what is left, until when, a bar with a mark for today, the pace and the reserve.
  Over is said in words, never by a colour alone. Under the caps, your month: what you added to
  them in it and in the month before.
- **Two touches and the amount**: the numpad shows what will be left before you add, offers the
  cap's usual amounts above its keys, and every change can be undone. A cap's sheet lists this
  period's spends, to correct or delete, takes a refund when money comes back, and tells the
  last periods in a line each.
- **Ready in a minute**: pick the areas you want a cap on, give each an amount and a period, in
  your currency, and the caps screen opens ready; or start from nothing.
- **Two home-screen cards that never scroll**: «At a glance», one cap in a ring with what is left
  in words and, two rows high, your other caps in a row under it; «List», your caps as many as
  the card's size allows, each with a slim bar. A touch on a cap opens the numpad over the home
  screen, and a moment after Add you are back where you were. Each card has its own settings:
  its background (violet, six other colours, light or dark), its opacity, its finish (flat,
  Glow, Glass or Aurora), which caps, and its amounts hidden for a home screen others can see.
  After the first run, Tetto offers both for your home screen, drawn with the caps you just made.
- **The launcher's shortcuts**: a long press on Tetto's icon, and your first four caps go
  straight to the numpad.
- **The evening reminder**, if you turn it on: "Anything to add today?" around the time you
  choose, only on a day with caps and no spend added.
- **Your data**: a backup of your caps, every spend and your settings, to a file you choose, and
  restored from one after it is read whole and checked and you have seen what it holds; the
  spends as CSV, for a spreadsheet; and everything erased, back to the first run.
- **The lock**, if you want it: the phone's own fingerprint, face or screen lock, at start and
  after a minute away; the recent apps then show no picture of Tetto.
- **Settings**: the currency, any your phone knows (changing it relabels your amounts and never
  converts them); the day a month starts and the first day of the week; light or dark, two
  palettes, three typefaces, wallpaper colours; the caps as tiles or as a list.
- **The guide**, first in Settings: what the caps screen answers, and how a period, the reserve
  and forgiveness work, shown with the app's own tiles and bars in your currency. On the first
  day, a tip over the caps leads there.
- **For every reader**: TalkBack reads each cap as one sentence, and the numpad's amount with
  what it would leave; text up to twice its size; an open foldable shows a centred column.
- **English and Italian**, through the system per-app language picker.

### Private and light

- No `INTERNET` permission: Tetto sends nothing. No account, no ads, no tracking, no storage
  permission: a backup or a CSV goes where you put it.
- No ledger, on purpose: no history screen, no statistics, no categories, no accounts.
- No service, no polling, nothing on a timer: a period closes the next time it is read. The cards
  are redrawn after every change, at midnight (one alarm that never wakes the phone, only while a
  card is placed), and when the clock, the time zone or the language changes.
