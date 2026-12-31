# Abweichungsliste: TookAction

Figma File: `BJTOHWbNP5VvKZNXsPhd2t` (ComponentSet `50:550`, Varianten `50:44`, `50:128`, `50:212`, `50:300`, `50:388`, `50:469`)  
Hinweis: Noch kein Android Repo im Org Scope vorhanden; diese Abweichungen betreffen das Figma ComponentSet `50:550` als Vorlage für den Codebau.

| Element | Ist | Soll | Maß/Token | Figma Node |
|---|---|---|---|---|
| AppHeader Padding & Logo Radius | Padding 18/16/18/16, Logo `r=0` | Padding 18/12/16/16, Logo `36×36 dp` mit `r=10` | `[18,12,16,16]`, `r=10` | `50:213` (alle 6 Varianten) |
| AppHeader Close Button | 18×18 dp Frame ohne Touch Target | 48×48 dp Touch Target mit zentriertem 18×18 dp Icon | `48×48 dp` Touch | `50:228` (alle 6 Varianten) |
| SignedOut AccountHeader Höhe & Gap | Höhe 181 dp, Gap 12 dp | Höhe 198 dp, Gap 10 dp | `198 dp`, `gap=10` | `50:44`, `50:128` |
| SignedOut Avatar | 28×28 dp ohne Container Box | 36×36 dp Box, `r=10`, Fill `surface2`, Border `1 dp` `hairlineStrong` | `36×36 dp`, `r=10` | `50:44`, `50:128` |
| SignedOut Primärbutton | Höhe 42 dp, Radius 10 dp (unter 48 dp Touch Regel!) | Höhe 48 dp, Radius 12 dp | `48 dp`, `r=12` | `50:44`, `50:128` |
| PRO Pill Schriftgröße | Space Grotesk Bold 9.5 px | Space Grotesk Bold 10 sp | `10 sp` | `50:550` (SignedOut/Free) |
| MenuSection Gap & Auto Layout | `gap=0`, Items ohne Auto Layout Padding | `gap=2 dp`, Items mit Auto Layout `pad=[0,16,0,16]` (aktiv `[0,16,0,0]`) | `gap=2 dp`, Auto Layout | `50:250`–`50:281` (alle 6) |
| Aktives Nav Item (Fill & Titelfarbe) | Fill `#0054FF` @ 14 % (Dark), Titel blau `#5C93FF` / `#0047D9` | Fill `#0054FF` @ 12 % Dark / 8 % Light, Titel `ink` (`#F3F4F6` / `#0B0C0E`) | `12 %/8 %`, Titel `ink` | `50:250` (alle 6 Varianten) |
| Nav Item Untertitel „Einstellungen“ | „Erinnerungen, Darstellung und Datenschutz“ (41 Zeichen, Umbruch Risiko bei 130 %) | „Erinnerungen, Design, Datenschutz“ (33 Zeichen) | max. 34 Zeichen | `50:281` (alle 6 Varianten) |
| Sekundär & Muted Farben + UpgradeCta Light | Dark `#9CA3AF`, Light gemischt `#5A606A`/`#565C66`, UpgradeCta Light `#F4F5F7` | Strikte `DbColors` Tokens (`ink2 #A0A6AF/#565C66`, `ink3 #80868F/#5F656E`, `surface2 #EEF0F2`) | `DbColors` Tokens | `50:550` (alle 6 Varianten) |
| Konto Text „4 Apps“ | „1 Konto für alle 4 Apps“ / „DolomiteByte Pro · 4 Apps“ | Zum TookAction Launch (DB-134) auf Option A („alle DolomiteByte Apps“) oder Option B („5 Apps“) | DB-134 | `50:44`, `50:128`, `50:388`, `50:469` |
