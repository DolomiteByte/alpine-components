# Changelog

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
