# Changelog

## 2.1.5-alpha

### Added
- `AlpineReminderPermissionCard` is the shared reminder permission tile.
- `alpine-lint` rejects app-owned reminder permission banners.

## 2.1.4-alpha

### Added
- `alpine-shell-goldens` ships the Pubdash chrome PNGs. App tests depend on that jar instead of copying the files.
- `AppShellConfig.settingsExtra` appends app-specific settings under the standard sections.
- `alpine-lint` publishes `ForbiddenShellChromeDetector`.

## 2.1.3-alpha

### Changed
- The tab bar draws each tab icon from `AppShellTab.filledIcon` at 24 dp
- Apps supply a filled Material icon; the shell sets size, tint, and weight

## 1.0.10

### Changed
- The banner slot no longer draws the Werbung label row
- Vertical spacing around the banner is 8 dp above and 8 dp below, with the 1 dp top hairline and 20 dp side insets kept

## 1.0.9

TookAction task and habit components.

### Added
- `AlpineTaskRow` with a 64 dp row, 48 dp check target, and 22 dp checkbox
- `AlpineHabitTile` with a 76 dp row and a 48 dp check control
- Public `AlpineListEmptyState` for the rectangular empty list surface

## 1.0.8

### Fixed
- The drawer draws its 1 dp right edge in `hairline` above the menu rows

## 1.0.7

Drawer standard for the side menu, plus the account wording without an app count.

### Added
- Generic `AlpineDrawerItem` with Default and Active states
- Active row uses a 3 dp `#0054FF` bar and a 12 percent dark or 8 percent light fill

### Changed
- Drawer item icons use an 18 dp slot and a 13 dp gap so the title starts at the SOLL text column
- The Weitere Apps grid icon is 17 dp and the row chevron is 13.5 dp
- `AlpineDrawerHeader` is 74 dp, padding 18/12/16/16, title 17 sp, and a 48 dp close target
- The header never draws a subtitle
- More apps row is 48 dp with hairlines above and below
- Brand row is 56 dp, logo 20 dp, version 11 sp tabular figures
- Account preview text is `1 Konto für alle DolomiteByte Apps`

### Deprecated
- `AlpineDrawerFooter` `promoContent` is ignored. The Pro teaser belongs in the account header

## 2.0.0-alpha

Alpine Components 2.0.0-alpha implements the Alpine v2-alpha design system.

### Added
- DB Metrics chart motion: count-up numbers (900 ms easeOutQuart after 150 ms), line draw-in, area fade from 70 percent, and bar growth
- `AlpineCountUp` (Hero, KPI, Row) with Space Grotesk tabular figures, end-value accessibility, and reduced-motion snap
- KPI tiles enter with fade, 12 dp rise, 280 ms decelerate, and 40 ms stagger
- `AlpineDrawerHeader` matching the Pubdash side menu: brand mark, title, subtitle, and close button
- `AlpineDrawerFooter` with an optional promo slot, DolomiteByte mountain mark, brand label, and version
- Optional `AlpineDrawerFooter` More apps row with a grid icon, localized label, trailing chevron, and a 1 dp hairline above the brand line
- `AlpineDolomiteByteMark` vector mountain mark
- Flat 0 dp border tile architecture for cards, tiles, KPI, accordion, banners, charts, and document tiles
- Unified `AlpineButton` with press scale, loading width lock, success checkmark, radii 8 / 12 / 999, and fit or full width
- `AlpineTile`, `AlpineListView`, `AlpineChart`, `AlpineToast`, `AlpineModalDialog`, `AlpineDocumentTile`, `AlpineAdSlot`, `AlpineDateStrip`, `AlpineMoodScale`, `AlpineStepper`, `AlpineProgress`, `AlpineToggleRow`, and `AlpineRow`
- Dark and Light parity, 130 percent font scale coverage, and Robolectric screenshot sheets

### Changed
- `AlpineChart` fades the full area instead of clipping it, restarts draw-in only when `animateKey` changes, and clamps spline control points to each segment
- `AlpineLineChart`, `MiniBarTrend`, and `StepProgressRing` animate on first appearance
- `AlpineKpiCard`, `AlpineStatCard`, and `AlpineStatStrip` count numeric values up on first appearance
- Side menu drawers use the canvas background `#0B0C0E` in Dark and `#FFFFFF` in Light, with a shared `AlpineDrawerDefaults` width of 304 dp
- `AlpineDrawerHeader` shows the brand mark, title, and close button only
- `AlpineDrawerFooter` draws a 1 dp hairline directly above More apps when a promo slot is present
- `AlpineDrawerFooter` uses the round DolomiteByte logo, a primary `labelMedium` brand label, and a muted version on the brand row in Dark and Light
- `AlpineTileGrid`, `AlpineStatStrip`, and flat rectangular tiles always draw a 1 dp top hairline with the other edges
- Primary Cobalt accent is `#0054FF` in Dark and Light
- L3 overlays keep elevation: sheet 24 dp, dialog 16 dp, toast 12 dp
- Bottom tabs show icon and label with a 24 x 2 dp indicator
- Mood scale uses the blue range `#93C5FD` to `#0054FF`

## 1.0.1

Patch release for input alignment and control polish.

### Fixed
- Single-line inputs keep typed text, placeholders, leading icons, trailing icons, prefixes, suffixes, and clear actions vertically centered
- `AlpineSearchBar` no longer draws a duplicate header when `label` is omitted or matches the placeholder
- Search, dropdown, chip, tab, and badge labels ellipsize instead of clipping on compact widths
- Number field steppers use a 48 dp touch target
- Date and time trigger fields receive taps across the whole control
- Markdown toolbar actions wrap on narrow screens

## 1.0.0 (Alpine v1.0)

Alpine Components 1.0.0 implements the approved DolomiteByte Design System (Alpine v1.0).

### Added
- `AlpineTheme` with `AlpineColorScheme`, `AlpineAccentSlot`, typography, spacing, and radii tokens
- Five app accent presets: DolomiteByte, TheraBuddy, Fileco, Pubdash, Everscan
- Space Grotesk Bold and Manrope Medium, plus the nine Alpine text styles
- Missing Alpine Core components, including navigation chrome, cards, badges, banners, overlays, pickers, charts, calendar strips, markdown editing, and drawer chrome
- Dialog action stacking at 130% font scale
- Snackbar Success, Error, and Undo variants
- Number field plus/minus stepper
- Standalone `AlpineRadio` and `AlpineCheckbox`

### Changed
- Existing v0.14.0 components now use Alpine v1.0 surfaces, hairlines, type, and accent tokens
- Inputs use outlined 12 dp fields instead of underlines
- Primary actions use a solid accent fill instead of the previous gradient
- Cards and list rows use a uniform hairline. Left accent bars are not used
- Snackbars use `surfaceElevated` and a hairline instead of an inverse surface

### Compatibility
- Existing public v0.14.0 function names and parameters remain available
- `darkTheme` is still accepted on existing components
- `AlpineDialog` is an alias of `AlpineAlertDialog`
- `AlpineStatCard` is an alias of `AlpineKpiCard`
- `AlpineOnboardingSlider` is an alias of `AlpineOnboardingShell`

### Migration
- Wrap app content in `AlpineTheme(darkTheme, accent)` to select an app accent
- Pass `showDefaultArrow = false` on `AlpinePrimaryButton` if a trailing chevron is not wanted
- TheraBuddy domain patterns (#55 to #78) stay in the TheraBuddy app and are not part of this library
