# DolomiteByte Drawer Standard v1 (Verbindliche Spezifikation)

Stand: 31.12.2026 (Phase 1, Read only Audit aller 5 Android Apps, Alpine DS und Compose Codebases)  
Geltungsbereich: **TheraBuddy, Fileco, Everscan, Pubdash, TookAction** sowie **Alpine Design System (`0cwbIyu5DFlQYJRIOZKvsr`)**, **`alpine-components`** und **`account-android`**.

Grundregel (Lukas, 31.12.2026): In allen DolomiteByte Apps ist das Seitenmenü (Drawer) eine echte Instanz der Standard Drawer Komponente aus dem Alpine Design System. Nichts erfinden oder hinzufügen: Nur App Logo, App Name und Navigationspunkte dürfen sich unterscheiden. Funktionen ohne Platz im Standard gehören unter **Einstellungen**.

---

## 1. Bestandsaufnahme (Ist Zustand in Figma & Code)

Alle Werte wurden direkt aus den Figma Nodes sowie den GitHub Repositories (`DolomiteByte/alpine-components`, `account-android`, `therabuddy-android`, `fileco-android`, `everscan-android`, `pubdash-android`) ausgelesen.

### 1.1 Struktur & Maße im Vergleich

| Bereich | Alpine DS (`0cwbIyu...`) | TheraBuddy (`22:2`) | Fileco (`18:2`) | Everscan (`25:2`) | Pubdash (`72:2`) | TookAction (`50:550`) |
|---|---|---|---|---|---|---|
| Drawer Breite | 304 dp | 304 dp (Inhalt 302 + 1 px Border) | 304 dp (Inhalt 302 + 1 px Border) | 304 dp (Inhalt 302 + 1 px Border) | 304 dp (Inhalt 302 + 1 px Border) | 304 dp (Inhalt 304 + 1 px Border) |
| Frame Höhe (Figma) | Einzelkomponenten | 820 dp (6 Items) | 780 dp (5 Items) | 780 dp (5 Items) | 780 dp (5 Items) | 812 dp (6 Items) |
| AppHeader Höhe | 84 dp (`127:324`) | 74 dp | 74 dp | 74 dp | 74 dp | 74 dp |
| AppHeader Padding | 24 / 20 / 20 / 24 | 18 / 12 / 16 / 16 | 18 / 12 / 16 / 16 | 18 / 12 / 16 / 16 | 18 / 12 / 16 / 16 | 18 / 16 / 18 / 16 |
| AppHeader Logo | 36×36 dp | 36×36 dp, r=10 | 36×36 dp, r=10 | 36×36 dp, r=10 | 36×36 dp, r=10 | 36×36 dp, r=0 |
| AppHeader Titel | Space Grotesk Bold 18 | Space Grotesk Bold 17 | Space Grotesk Bold 17 | Space Grotesk Bold 17 | Space Grotesk Bold 17 | Space Grotesk Bold 17 |
| AppHeader Untertitel | „Lokal zuerst“ (12 px) | keiner | keiner | keiner | keiner | keiner |
| Close Button | 18×18 dp | 48×48 dp (Icon 18) | 48×48 dp (Icon 18) | 48×48 dp (Icon 18) | 48×48 dp (Icon 18) | 18×18 dp |
| AccountHeader SignedOut | 200 dp, Gap 10, CTA 48 r=12 | 197 dp, Gap 10, CTA 48 r=12 | 197 dp, Gap 10, CTA 48 r=12 | 197 dp, Gap 10, CTA 48 r=12 | 197 dp, Gap 10, CTA 48 r=12 | 181 dp, Gap 12, CTA 42 r=10 |
| AccountHeader Free | 142 dp, Gap 12, CTA 48 r=12 | 141 dp, Gap 12, CTA 48 r=12 | 141 dp, Gap 12, CTA 48 r=12 | 141 dp, Gap 12, CTA 48 r=12 | 141 dp, Gap 12, CTA 48 r=12 | 140 dp, Gap 12, CTA 48 r=12 |
| AccountHeader Pro | 151 dp, Strip r=10 neutral | 150 dp, Strip r=12 blau getönt | 150 dp, Strip r=12 blau getönt | 150 dp, Strip r=12 blau getönt | 150 dp, Strip r=12 blau getönt | 149 dp, Strip r=12 blau getönt |
| Avatar (SignedOut / Free / Pro) | 36×36 r=10 | 36×36 r=10 | 36×36 r=10 | 36×36 r=10 | 36×36 r=10 | 28×28 (SO) / 36×36 (Free/Pro) |
| Nav Item Höhe & Gap | 54 dp (`132:850`), pad 8/20 | 54 dp, Gap 2, pad 0/16 | 54 dp, Gap 2, pad 0/16 | 54 dp, Gap 2, pad 0/16 | 54 dp, Gap 2, pad 0/16 | 54 dp, Gap 0, absolute Kids |
| Aktiver Nav Item Stil | nicht in `132:850` | Bar 3×54 `#0054FF`, Fill 12% D / 8% L, Titel `ink` | identisch | identisch | identisch | Bar 3×54 `#0054FF`, Fill 14% D / 8% L, Titel `accentText` |
| „Sichern & Wiederherstellen“ in Pro | nur Free Variante in `132:850` | ausgeblendet | ausgeblendet | ausgeblendet | ausgeblendet | ausgeblendet |
| Weitere Apps Zeile | fehlt in `127:349` | 48 dp, pad 0/16, Trenner oben+unten | 48 dp, pad 0/16, Trenner oben+unten | 48 dp, pad 0/16, Trenner oben+unten | 48 dp, pad 0/16, Trenner oben+unten | 48 dp, pad 0/16, Trenner oben+unten |
| Footer Zeile | 56.4 dp, pad 16/20/18/24, Logo 20×21.4 | 56 dp, pad 0/16, Logo 19×20 | 56 dp, pad 0/16, Logo 19×20 | 56 dp, pad 0/16, Logo 19×20 | 56 dp, pad 0/16, Logo 19×20 | 56 dp, pad 0/16, Logo 19×20 |
| Footer Version | `v2.0.0-alpha` (12 px) | `v3.0.0-alpha` (11 px) | `v2.0.0-alpha` (11 px) | `v2.0.15-alpha · 30` (11 px) | `v2.0.0-alpha` (11 px) | `v1.0.0-alpha` (11 px) |
| Sekundärfarbe (Figma) | `#80868F` D / `#5F656E` L (DbColors) | `#9CA3AF` D / `#5A606A` L (Legacy) | `#9CA3AF` D / `#5A606A` L (Legacy) | `#9CA3AF` D / `#5A606A` L (Legacy) | `#9CA3AF` D / `#5A606A` L (Legacy) | `#9CA3AF` D / `#565C66` & `#5A606A` L |

### 1.2 Code Realität in den Android Repos

- **`alpine-components` (`AlpineDrawer.kt` & `AlpineNavigationDrawer.kt`):**
  - `AlpineDrawerHeader` ignoriert `subtitle` bereits per `@Suppress("UNUSED_PARAMETER")` und zeichnet nie eine zweite Zeile. Close Button ist aktuell `38.dp` (soll `48.dp` Touch Target werden). Padding ist `20/20/16/16` (soll an einheitliche 16 dp Außenkante angeglichen werden).
  - `AlpineDrawerFooter` enthält bereits die standardisierte `AlpineDrawerMoreAppsRow` (`min = 48.dp`) mit 1 dp `AlpineDivider` oben und unten, darunter die Brand/Version Zeile (`20.dp` Logo, `DolomiteByte`, `versionLabel`). Außerdem existiert noch ein optionaler `promoContent` Slot, der im Standard entfällt.
- **`therabuddy-android` (`AppDrawerFooter.kt`):** Nutzt `AlpineNavigationDrawer` + `AlpineDrawerFooter` mit `onMoreAppsClick`. Enthält noch den veralteten `showPremiumPromo` Parameter für `PremiumDrawerCard` im Footer. Version ohne Build (`R.string.drawer_app_version`).
- **`fileco-android` (`FilecoHome.kt`):** Nutzt `AlpineNavigationDrawer` + `AlpineDrawerFooter` mit `onMoreAppsClick`, aber eigenen `FilecoDrawerAppRow` statt `AlpineDrawerHeader`. Version ohne Build (`BuildConfig.VERSION_NAME`).
- **`everscan-android` (`EverscanDrawer.kt`):** Nutzt `AlpineDrawerFooter` mit `onMoreAppsClick`, formatiert aber als einzige App die Build Nummer mit: `"v${BuildConfig.VERSION_NAME} · ${BuildConfig.VERSION_CODE}"`.
- **`pubdash-android` (`AppDrawer.kt`):** Baut eine eigene `Column` statt `AlpineNavigationDrawer`, rendert `Weitere Apps` manuell über dem Footer statt `onMoreAppsClick` in `AlpineDrawerFooter` zu nutzen, und baut eine eigene `PubdashDrawerHeaderBar`. Version ohne Build.
- **`account-android` (`AlpineAccountDrawerBlock.kt` & `strings.xml`):** Liefert den gesamten Account Block für alle Apps zentral (`account_drawer_signed_out_subtitle = "1 Konto für alle 4 Apps"`, `account_drawer_pro_apps = "· 4 Apps"`).

---

## 2. Verbindliche Grundsatzentscheidungen

| # | Frage | Entscheidung | Begründung |
|---|---|---|---|
| **E1** | **Footer Layout** | **Vereinheitlichter 2 Zeilen Footer Block** aus allen 5 App Figma Files + `AlpineDrawerFooter` (mit `WeitereAppsRow` + `BrandVersionRow`), **ohne** `promoContent` Slot | 5/5 Apps in Figma und `AlpineDrawer.kt` nutzen exakt diese 2 Zeilen Struktur. `promoContent` (TheraBuddy Altlast) würde den Pro Teaser aus dem `AccountHeader` duplizieren und den Footer überladen. Einheitliche 16 dp Seitenränder fluchten mit Header, AccountHeader und Nav Items. |
| **E2** | **Build Nummer im Footer** | **Nein (verboten im Drawer)** | 4/5 Apps und Alpine DS zeigen keine Build Nummer. Nur Everscan hängt `· 30` an. Bei 304 dp Breite und 130 % Schriftgröße kostet die Build Nummer Platz und bringt Endnutzern im Hauptmenü keinen Mehrwert. Die Build Nummer gehört ausschließlich unter **Einstellungen > Über**. |
| **E3** | **Format der Versionsangabe** | **`v<VERSION_NAME>`** (z. B. `v2.0.0-alpha`, bei Release `v2.0.0`) | Kurz, eindeutig, konsistent über 4/5 Apps und Alpine DS. Technisch über einheitlichen String `v%1$s` aus `BuildConfig.VERSION_NAME`. Build Nummer nur in Einstellungen > Über als `Version 2.0.15-alpha (Build 30)`. |
| **E4** | **„Weitere Apps“ Trenner & Position** | **Mit 1 dp Trenner oben UND unten**, fest am unteren Rand direkt über der Brand/Version Zeile | 5/5 in Figma und identisch im Compose Standard `AlpineDrawerFooter`. Trennt den scrollbaren Navigationsbereich optisch sauber von der Cross App Aktion und diese vom nicht klickbaren Versions Footer. |
| **E5** | **Untertitel Regeln für Nav Items** | **Genau 1 Unterzeile pro Nav Item**, max. 34 Zeichen, `maxLines = 1` mit Ellipsis, **keine Fachbegriffe** (`OCR`, `Sync`, `API`, `Lokal` verboten), **keine KI Bindestriche** | Alle 5 Apps nutzen zweizeilige Nav Items (54 dp). Klare Alltagssprache verbessert Verständlichkeit (Everscan: `Namen und Dokumenttext` statt `Namen und OCR Text`). Max. 34 Zeichen verhindert Abschneiden bei 130 % Schriftgröße. `Sichern & Wiederherstellen` trägt immer `Manuell` und wird im Pro Zustand ausgeblendet. |
| **E6** | **„Lokal zuerst“ in `AlpineDrawerHeader 127:324`** | **Vollständig entfernen** (Header immer einzeilig, 74 dp hoch) | `Lokal` ist im gesamten Ökosystem verboten (Ersatz: `Auf Gerät`). Keine der 5 Apps zeigt eine zweite Header Zeile, und `AlpineDrawer.kt` ignoriert `subtitle` bereits im Code. |
| **E7** | **Konto Text („1 Konto für alle 4 Apps“)** | **Bis Launch:** `4 Apps` bleibt. **Zum TookAction Launch (DB-134):** Empfehlung **Option A (zahlfrei)**: `1 Konto für alle DolomiteByte Apps` / `DolomiteByte Pro · Alle Apps`. Alternative **Option B**: Tausch auf `5 Apps` über DB-134. | Option A passt exakt in eine Zeile (34 Zeichen) und erfordert bei künftigen Apps (z. B. DB Metrics oder App #6) kein erneutes Release aller Bestandskonten. Die finale Wahl zwischen Option A und Option B liegt bei Lukas. |

---

## 3. Verbindliche Spezifikation (Maße, Tokens, Texte, Zustände)

### 3.1 Container & Farbtokens (`DbColors.kt` / `AlpineColorScheme.kt`)

Es gelten ausschließlich die definierten Tokens aus `DbColors.kt` / `AlpineColorScheme.kt`. Legacy Hexwerte wie `#9CA3AF`, `#5A606A` oder `#F4F5F7` werden in allen Figma Files durch die offiziellen Tokens ersetzt.

| Token | Dark | Light | Verwendung im Drawer |
|---|---|---|---|
| `bg` (`canvas`) | `#0B0C0E` | `#FFFFFF` | Drawer Hintergrund, Header, AccountHeader, Footer |
| `surface1` | `#121417` | `#F6F7F8` | Komponentenvorschau / dezente Container |
| `surface2` | `#181A1E` | `#EEF0F2` | Avatar Hintergrund (SignedOut/Free), UpgradeCta / ProTeaserRow Hintergrund, Nav Counter Badge |
| `hairline` | `#24272C` | `#E6E8EB` | Alle 1 dp Trennlinien (nach Header, nach AccountHeader, über Weitere Apps, über Footer, Drawer Außenkante rechts) |
| `hairlineStrong` | `#33373D` | `#D2D6DB` | 1 dp Border von Avatar (SignedOut/Free) und UpgradeCta / ProTeaserRow |
| `ink` (`textPrimary`) | `#F3F4F6` | `#0B0C0E` | App Name, Account Titel / E-Mail, Nav Item Titel (aktiv & inaktiv), UpgradeCta Text, Pro Strip Titel |
| `ink2` (`textSecondary`) | `#A0A6AF` | `#565C66` | `Weitere Apps` Text, `DolomiteByte` Brand Label im Footer, Close Icon, inaktive Nav Icons |
| `ink3` (`textMuted`) | `#80868F` | `#5F656E` | Nav Item Untertitel, Account Untertitel (SignedOut/Free), Pro Strip „Letzte Sicherung“, Version im Footer, Chevron |
| `accent` | `#0054FF` | `#0054FF` | Primärbutton `SignInPrimaryCta`, aktiver Nav Balken (3 dp), PRO Pill Hintergrund (SignedOut/Free/Pro) |
| `onAccent` | `#FFFFFF` | `#FFFFFF` | Text auf `accent` (`Anmelden oder registrieren`, `PRO` Pill) |
| `accentText` | `#5C93FF` | `#0047D9` | Pro Avatar Monogramm, aktiver Nav Icon Tint, Pro Statuszeile `Cloud Backup aktiv` |
| `proSurface` | `#0D1A33` | `#EEF4FF` | Pro Avatar Hintergrund, ProStatusStrip Hintergrund |
| `proBorder` | `#1E3A70` | `#C7DBFF` | Pro Avatar Border (1 dp), ProStatusStrip Border (1 dp) |
| `activeRowBg` | `#0054FF` @ 12 % | `#0054FF` @ 8 % | Hintergrund des aktiven Navigationspunkts |

Typografie Regel (verbindlich aus `DbType.kt`): **Ausschließlich Space Grotesk (600/700) und Manrope (500/600/650/700)**.

### 3.2 Gesamtlayout (vertikale Stapelung, Breite 304 dp)

1. **Drawer Container:** Breite `304 dp`, `0 dp` Eckenradius (`RectangleShape`), Hintergrund `bg`, rechte Kante `1 dp` `hairline`. (In Figma: 304×812 dp Standard Vorschauhöhe bzw. auto wachsend bei 6 Items; im Android Code `fillMaxHeight()`.)
2. **`AppHeaderRow`:** Höhe `74 dp`, Padding `top=18, right=12, bottom=16, left=16 dp` (rechts 12 dp wegen 48 dp Close Touch Target, sodass das 18 dp Icon exakt 27 dp vom Rand / optisch bündig sitzt), `SPACE_BETWEEN`, `CENTER`.
   - Links (`Brand`, `H`, Gap `12 dp`, `CENTER`):
     - `AppIconSlot`: `36×36 dp`, Radius `10 dp`, weißes App Icon Tile mit finalem Familien Icon.
     - `AppName`: **Space Grotesk Bold, 17 sp, lh 22 sp, ls -0.3 px**, Farbe `ink`, `maxLines = 1`. **Keine zweite Zeile.**
   - Rechts: `CloseButton` `48×48 dp` Touch Target, zentriertes `icon/close` `18×18 dp`, Stroke `1.75 dp`, Farbe `ink2`.
3. **Hairline 1:** `304×1 dp`, Farbe `hairline`.
4. **`AlpineDrawerAccountHeader`:** Padding `16 dp` allseitig, Hintergrund `bg`. Drei exakte Zustände:
   - **Zustand A: Abgemeldet (`Plan=SignedOut`)** — Höhe `198 dp` (`gap=10 dp`):
     1. `IdentityRow` (Höhe `48 dp`, Gap `12 dp`): Avatar Box `36×36 dp`, Radius `10 dp`, Fill `surface2`, Border `1 dp` `hairlineStrong`, DolomiteByte Monogramm `18×18 dp`. Rechts vertikal (Gap `2 dp`):
        - Titel: `DolomiteByte Konto` (Manrope SemiBold 13 sp, lh 18 sp, `ink`)
        - Untertitel: `1 Konto für alle 4 Apps` (bis Launch) bzw. nach Lukas Entscheidung `1 Konto für alle DolomiteByte Apps` / `1 Konto für alle 5 Apps` (Manrope Medium 11.5 sp, lh 16 sp, `ink3`).
     2. `SignInPrimaryCta` (Höhe `48 dp`, Radius `12 dp`, Fill `accent` `#0054FF`, zentriert): `Anmelden oder registrieren` (Manrope SemiBold 13 sp, `onAccent` `#FFFFFF`).
     3. `ProTeaserRow` (Höhe `48 dp`, Radius `12 dp`, Fill `surface2`, Border `1 dp` `hairlineStrong`, Padding `horizontal=12 dp`, `SPACE_BETWEEN`):
        - Links (Gap `8 dp`): `PRO` Pill (`34×18 dp`, Radius `999 dp`, Fill `accent`, Text `PRO` Space Grotesk Bold 10 sp `onAccent`) + `DolomiteByte Pro entdecken` (Manrope SemiBold 12.5 sp, `ink`).
        - Rechts: Pfeil Icon `15×15 dp`, Farbe `accentText`.
   - **Zustand B: Angemeldet Free (`Plan=Free`)** — Höhe `140 dp` (`gap=12 dp`):
     1. `IdentityRow` (Höhe `48 dp`, Gap `12 dp`, klickbar zum Konto Hub): Avatar Box `36×36 dp`, Radius `10 dp`, Fill `surface2`, Border `1 dp` `hairlineStrong`, Initialen z. B. `LU` (Space Grotesk Bold 14 sp, `ink`). Rechts vertikal (Gap `2 dp`):
        - Zeile 1: E-Mail Adresse (Manrope SemiBold 12.5 sp, lh 17 sp, `ink`, `maxLines = 1`, Ellipsis).
        - Zeile 2: `Free · Manuell` (Manrope Medium 12 sp, lh 16 sp, `ink3`).
        - Rechts außen: Chevron `15×15 dp`, `ink3`.
     2. `UpgradeCta` (identisch zu `ProTeaserRow` aus Zustand A: Höhe `48 dp`, Radius `12 dp`, Fill `surface2`, Border `1 dp` `hairlineStrong`, `PRO` Pill + `DolomiteByte Pro entdecken` + Pfeil).
   - **Zustand C: Angemeldet Pro (`Plan=Pro`)** — Höhe `149 dp` (`gap=12 dp`):
     1. `IdentityRow` (Höhe `48 dp`, Gap `12 dp`, klickbar zum Konto Hub): Avatar Box `36×36 dp`, Radius `10 dp`, Fill `proSurface`, Border `1 dp` `proBorder`, Initialen `LU` (Space Grotesk Bold 14 sp, `accentText`). Rechts vertikal (Gap `2 dp`):
        - Zeile 1: E-Mail Adresse (Manrope SemiBold 12.5 sp, lh 17 sp, `ink`, `maxLines = 1`, Ellipsis).
        - Zeile 2: `Cloud Backup aktiv` (Manrope Medium 12 sp, lh 16 sp, `accentText`).
        - Rechts außen: Chevron `15×15 dp`, `ink3`.
     2. `ProStatusStrip` (Höhe `57 dp`, Radius `12 dp`, Fill `proSurface`, Border `1 dp` `proBorder`, Padding `10/12 dp`, vertikal Gap `4 dp`):
        - Zeile 1 (`H`, Gap `6 dp`, `CENTER`): `PRO` Pill (`34×18 dp`, Radius `999 dp`, Fill `accent`, Text `PRO` Space Grotesk Bold 10 sp `onAccent`) + `DolomiteByte Pro · 4 Apps` (bis Launch, dann Option A/B) in Manrope SemiBold 12 sp, `ink`.
        - Zeile 2: `Letzte Sicherung: Heute, 14:32` (bzw. `Noch keine Sicherung`) in Manrope Medium 11 sp, `ink3`.
5. **Hairline 2:** `304×1 dp`, Farbe `hairline`.
6. **`MenuSection` (Navigationsliste):** Padding `vertical=8 dp, horizontal=0 dp`, `gap=2 dp`.
   - Jedes `AlpineDrawerItem`: Höhe `54 dp`, Breite `304 dp`, `H`, `CENTER`, Gap `12 dp`.
   - **Inaktiv:** Padding `0/16/0/16 dp`, kein Hintergrund. Icon `18×18 dp` (`ink2`), Textspalte vertikal (Gap `2 dp`, `weight(1f)`):
     - Titel: Manrope Medium 13.5 sp, lh 18 sp, `ink`, `maxLines = 1`.
     - Untertitel: Manrope Medium 11.5 sp, lh 16 sp, `ink3`, `maxLines = 1`, Ellipsis, max. 34 Zeichen.
     - Optionales Zähler Badge rechts (z. B. Fileco `Dateien`, Pubdash `Quellen & Konten`): Höhe `18 dp`, min. Breite `22 dp`, Padding `horizontal=6 dp`, Radius `999 dp`, Fill `surface2`, Zahl in Space Grotesk Bold 11 sp `tnum`, Farbe `ink2`.
   - **Aktiv:** Hintergrund `activeRowBg` (`#0054FF` @ 12 % Dark / 8 % Light), links bündiger `ActiveLeftBar` (`3×54 dp`, Fill `accent` `#0054FF`), danach `13 dp` Abstand bis zum Icon (ergibt exakt 16 dp linke Icon Kante wie bei inaktiven Items!). Icon `18×18 dp` in `accentText`, Titel in **Manrope SemiBold 13.5 sp, Farbe `ink`**, Untertitel in Manrope Medium 11.5 sp, `ink3`.
   - **Backup Item Regel:** `Sichern & Wiederherstellen` (Untertitel `Manuell`) wird in `SignedOut` und `Free` direkt über `Einstellungen` angezeigt und in `Pro` **ausgeblendet** (da Cloud Backup im `ProStatusStrip` steckt).
7. **Flexibler Leerraum:** `Spacer(Modifier.weight(1f))`.
8. **Hairline 3:** `304×1 dp`, Farbe `hairline`.
9. **`WeitereAppsRow`:** Höhe `48 dp`, Padding `0/16/0/16 dp`, `SPACE_BETWEEN`, `CENTER`, klickbar.
   - Links (Gap `12 dp`): Grid Icon `18×18 dp` (`ink3`) + `Weitere Apps` (Manrope Medium 13 sp, lh 17 sp, `ink2`).
   - Rechts: Chevron `15×15 dp` (`ink3`).
10. **Hairline 4:** `304×1 dp`, Farbe `hairline`.
11. **`AlpineDrawerFooter` (Brand & Version Row):** Höhe `56 dp`, Padding `0/16/0/16 dp`, `SPACE_BETWEEN`, `CENTER`, nicht klickbar.
    - Links (Gap `10 dp`): DolomiteByte Logo transparent (`20×20 dp`, `dolomitebyte_logo_on_dark` / `_on_light`) + `DolomiteByte` (Manrope SemiBold 12 sp, lh 16 sp, `ink2`).
    - Rechts: `v<VERSION_NAME>` (z. B. `v2.0.0-alpha`, **ohne Build Nummer**), Manrope Medium 11 sp `tnum`, lh 15 sp, `ink3`.

---

## 4. Übersicht Abweichungen pro App (Programmierer & Figma Handoff)

Die vollständigen Tabellen pro App liegen in den separaten Dateien:
- `abweichungen-alpine.md` (Alpine DS `0cwbIyu5DFlQYJRIOZKvsr` + `alpine-components`) — **10 Abweichungen**
- `abweichungen-therabuddy.md` (TheraBuddy `6bOyeZaVB5edYJPu4UN3mV` + `therabuddy-android`) — **5 Abweichungen**
- `abweichungen-fileco.md` (Fileco `rPm0Q53PWY98sViZmyJoan` + `fileco-android`) — **5 Abweichungen**
- `abweichungen-everscan.md` (Everscan `TC6UR64G2QqPn5fE0FVJRC` + `everscan-android`) — **5 Abweichungen**
- `abweichungen-pubdash.md` (Pubdash `t50rRmfSVkSVcNQCfNKiN7` + `pubdash-android`) — **6 Abweichungen**
- `abweichungen-tookaction.md` (TookAction `BJTOHWbNP5VvKZNXsPhd2t`) — **11 Abweichungen**

Referenz Crops des aktuellen Ist Zustands (alle 5 Apps, Free Dark & Light, 2× PNG) liegen unter:  
`/workspace/dolomitebyte-brand/drawer-standard/ist/`
