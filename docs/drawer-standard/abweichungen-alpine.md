# Abweichungsliste: Alpine Design System & `alpine-components`

Figma File: `0cwbIyu5DFlQYJRIOZKvsr` (Page `02 · Core Components`)  
Code Repo: `DolomiteByte/alpine-components` (`AlpineDrawer.kt`, `AlpineNavigationDrawer.kt`)

| Element | Ist | Soll | Maß/Token | Figma Node / Code |
|---|---|---|---|---|
| AppHeader Untertitel | Text „Lokal zuerst“ sichtbar (Manrope Medium 12 px) | Vollständig entfernen (keine zweite Zeile, „Lokal“ verboten) | entfällt | `127:324` (`127:289`, `127:321`) |
| AppHeader Höhe & Padding | Höhe 84 dp, Padding 24/20/20/24 | Höhe 74 dp, Padding 18/12/16/16 | `74 dp`, `[18,12,16,16]` | `127:324` + `AlpineDrawer.kt` L65 |
| AppHeader Titelgröße | Space Grotesk Bold 18 sp | Space Grotesk Bold 17 sp, lh 22 sp | `17 sp / 22 sp` | `127:288`, `127:320` + `AlpineDrawer.kt` L74 |
| AppHeader Close Button | Figma 18×18 dp; Code `IconButton` 38×38 dp | 48×48 dp Touch Target mit zentriertem 18×18 dp Icon | `48×48 dp` Touch, `18 dp` Icon | `127:290`, `127:322` + `AlpineDrawer.kt` L82 |
| AccountHeader Pro Strip | Radius 10 dp, neutral `#121417`/`#F6F7F8`, Status grün `#2BD67B`/`#077A3E` | Radius 12 dp, `proSurface` `#0D1A33`/`#EEF4FF`, `proBorder` `#1E3A70`/`#C7DBFF`, Status `accentText` | `r=12`, `proSurface/proBorder`, `accentText` | `132:817` (`132:669`, `132:765`) |
| AccountHeader Pro Pill (Pro) | PRO Text `#5C93FF` / `#0047D9` ohne Solid Fill | Solid `accent` `#0054FF` Pill, Text `onAccent` `#FFFFFF` (wie SignedOut/Free) | `34×18 dp`, `r=999`, `accent`/`onAccent` | `132:817` (`132:669`, `132:765`) |
| DrawerItem Komponente | Nur `AlpineDrawerItem Backup` (Free), Padding 8/20, kein Active State | Generisches `AlpineDrawerItem` (States: Default, Active; optional Badge), Padding 0/16, Active Bar 3×54 `#0054FF` + 12 %/8 % Fill | `54 dp`, `pad=[0,16,0,16]`, `gap=12` | `132:850` |
| Footer Weitere Apps Zeile | Fehlt komplett in `AlpineDrawerFooter` | `WeitereAppsRow` (48 dp, pad 0/16) mit 1 dp Hairline oben und unten in die Komponente aufnehmen | `48 dp`, `hairline` top+bottom | `127:349` |
| Footer Brand/Version Maße | 56.4 dp, Padding 16/20/18/24, Logo 20×21.4, Version 12 px | 56 dp, Padding 0/16/0/16, Logo 20×20 dp, Version 11 sp `tnum` | `56 dp`, `[0,16,0,16]`, `20×20`, `11 sp` | `127:349` + `AlpineDrawer.kt` L202 |
| Footer `promoContent` Slot | Optionaler `promoContent` Parameter im Code vorhanden | Als deprecated markieren bzw. aus allen Apps entfernen (Pro Teaser gehört nur in AccountHeader) | entfällt | `AlpineDrawer.kt` L176 |
