# SafeLock — Field Ledger design guide

**Version 1 · December 2026 · UI-only restyle**

The Word version of this guide (with the phone boards and the colour specimens
laid out as figures) is `outputs/SafeLock-Design-Guide.docx`. The boards are
regenerated with `python tools/render-design-boards.py` and the document with
`node tools/build-guide.js`.

---

## 1. The idea in one page

SafeLock answers one question on a phone held one hand: **is this app locked right
now?** The previous skin answered it with a dashboard — washed hero card, circular
shield mascot, gradient buttons, two flavours of pill — which looked like every
generated app of the moment and said *glow*, not *lock*.

This restyle draws the app as a **ledger**: the sign-in register a building uses to
record, entry by entry, who is inside and who is not. Ruled columns, a margin, a
place to initial, a stamp for state. That is exactly the app's model — a list of
installed apps, each either locked or open, with a footed count.

### What it replaces

| Old surface | New surface | Why |
|---|---|---|
| Warm cream canvas `#F6F2ED`, clay accent `#B64D32` | Cool paper `#EFF0EA`, green stamp `#1F6B57` | Cream-and-terracotta is the current default look of generated design; the clay read as a warning, not a state. |
| Circular shield mascot, gradient fill, breathing scale | A keyhole window on ledger rules | The mascot carried no information; the plate now shares the list's three rules. |
| Rounded cards 10–24dp, soft shadows, lifted hero | Square-cut 3/6/8dp, 1dp hairlines, no shadows | A sheet of paper has a square edge; hierarchy comes from rules, not elevation. |
| Tracked all-caps eyebrow over every title | Section rule: green tick, quiet sans name, hairline to margin | The eyebrow is template chrome; the rule is structure. |
| Pills for navigation, filters, status, counts | Ruled tabs, one stamp, a ruled footer | Four pill dialects became two devices: a rule for a choice, a stamp for a state. |
| System sans / system serif | IBM Plex Sans + Serif, bundled | The type is identical on every device and OEM build. |

### Audience and conditions

One non-technical owner, on a mid-range phone, reading one-handed for a second at a
time — the library glance, the settings change, the lock prompt. The target is a
high-contrast, low-chrome surface that survives a cheap LCD at 40% brightness,
where every state is legible as a word as well as a colour.

---

## 2. Identity brief

| Line | Answer |
|---|---|
| Subject | An app lock for a personal Android phone — a register of which apps ask for a key. |
| Audience | One non-technical owner, mid-range phone, one-handed, seconds at a time. |
| Primary job | Show at a glance which apps are locked and whether shielding is on. |
| Voice | Register, quiet, exact — and not playful. |
| Three artefacts | A library sign-in ledger; a rubber date stamp; a keyhole escutcheon on a door plate. |
| The one memorable thing | The ruled column margin beside each entry: green while locked, ink while open, readable as a stripe from across the room. |

**Swap test** — this structure cannot carry another product: the ruled entries, the
green column margin and the footed count only make sense for a per-item state
register.

**Blur test** — blurred and squinted, you still see ruled rows, a green stripe down
the locked ones and a figure at the foot. The answer survives without a word.

---

## 3. Colour

Two chromatic colours do two jobs; nothing else is coloured. Green = protected or
primary action. Clay = paused. Vellum gold = needs your attention (kept distinct from
"paused" so the two never look alike).

| Token | Light | Dark | Job |
|---|---|---|---|
| Paper | `#EFF0EA` | `#171C18` | canvas |
| Column | `#F7F8F4` | `#1E241F` | entry card surface |
| Shade | `#E9EBE2` | `#242B25` | variant / quiet stamp |
| Rule | `#D8DBD0` | `#333B34` | hairlines |
| Rule strong | `#BCBFB2` | `#4A544B` | field underline, outline |
| Ink | `#19211D` | `#E8EAE3` | headings, body |
| Muted ink | `#5B655E` | `#B9C2B9` | secondary copy |
| Stamp green | `#1F6B57` | `#79C2A5` | locked, on, primary |
| Green wash | `#DDE9E1` | `#25392F` | stamp container |
| Clay | `#A3522E` | `#E0906A` | paused |
| Vellum gold | `#7A5B22` | `#D3A75E` | needs attention |
| Alert | `#A02B18` | `#F2A48F` | destructive |

### Measured contrast (theme + contrast checkers)

| Pair | Ratio | Result |
|---|---|---|
| Ink on paper | 14.35:1 | AAA |
| Muted on paper | 5.28:1 | AA |
| Green on paper | 5.55:1 | AA |
| Clay on paper | 4.82:1 | AA |
| Gold on paper | 5.47:1 | AA |
| Column text on green wash | 9.66:1 | AAA |
| White on green (button) | 6.37:1 | AA |
| Dark: ink on night paper | 14.24:1 | AAA |
| Dark: muted on night paper | 9.44:1 | AAA |
| Dark: green on night paper | 8.29:1 | AAA |
| Dark: clay on night paper | 6.88:1 | AAA |

Dark mode is a second design, not an inversion: green-black paper, lifted surfaces,
brighter stamps, rules that never become white lines.

**Non-text floor:** a wash-coloured switch track (1.09:1) fails the 3:1 requirement
for interface parts, so the library switch uses a green track with a paper thumb when
on, and the tray carries a lock glyph as well as colour.

---

## 4. Typography

IBM Plex, two clearly different families, both bundled in `app/src/main/res/font`
(Plex Sans Light/Regular/Medium/SemiBold, Plex Serif Regular/Medium/SemiBold, SIL
OFL 1.1; the licence text lives in `docs/build-support/FONT-LICENSES.md`, since Android
only accepts `.xml`/`.ttf`/`.ttc`/`.otf` in a resource folder). Sans = interface. Serif = page titles, the app name
on the lock screen, the voice of the book.

| Role | Face | Size |
|---|---|---|
| Page title | Plex Serif Medium | 27sp / 33 |
| Footed figure | Plex Sans Light | 34sp / 38 |
| Section label | Plex Sans Medium | 12sp / 16 |
| Row title | Plex Sans Medium | 14sp / 19 |
| Body | Plex Sans Regular | 14–16sp, line 1.55–1.6 |
| Stamp | Plex Sans Medium | 11sp / 15 |

Rules: one family per job; no tracked-out capitals (labels are sentence case);
no single accented word inside a headline; body lines under 80 characters (22dp page
margin holds about 40 on a 411dp phone); the reader needs no font installed.

---

## 5. Shape, rule, motion

- **Radius:** 3dp stamp, 6dp card/field, 8dp page container. Nothing is a circle
  except a physical control that must be (the pattern dots).
- **No shadows anywhere.** Hierarchy = 1dp hairline, 2dp green column rule, and the
  shared 22dp page margin so headers line up between tabs.
- **Motion answers an action:** 180ms colour on an entry's column rule, the switch
  glyph swap, the list's crossfade on filter change, the existing shake on a wrong
  code. No entrance animations. The only ambient movement is the keyhole plate's
  3.2s breathe, drawn from the Compose animation clock.

---

## 6. Screen by screen

**App library** — section rule with the locked count in its right margin → serif
title + one-line purpose + two square actions → two footed figures with the shield
stamp → ruled search field → ruled tabs (All apps / Locked) → the entry list, each
locked row carrying a green column margin and "Locked — asks for your key". When
App Shield is paused the summary says so in clay and offers one action to turn it
back on.

**Settings** — same rule, then a serif heading that states the page's job. The master
App Shield card is the only washed card and takes the green top rule while on. Every
group is a ruled list: square icon plate, title, one line, switch or chevron.
Permissions read as stamps — "Allowed" / "Needs setup" — so state never relies on
colour alone.

**Lock screen** — square icon plate with a hairline, serif app name at 22sp, squared
multi-lock step chips. Clock styles are kept; the serif and grotesque options resolve
to the bundled families.

**Onboarding** — same split layout and timing, section rules instead of eyebrows, the
keyhole plate instead of the mascot.

**Navigation** — the pill bar became a ruled footer: two labels, the active one grows
a 28dp green rule; the locked count is a quiet stamp, not a badge bubble.

---

## 7. Implementation

| File | Change |
|---|---|
| `ui/theme/Color.kt` | Field Ledger palette, light + night; legacy names kept as aliases. |
| `ui/theme/Type.kt` | Plex families wired to `res/font`, 13-step scale re-cut. |
| `ui/theme/Theme.kt` | Schemes, 3/4/6/8/10dp shapes, accent-override luminance fixed. |
| `ui/Ledger.kt` (new) | Section rule, entry card, rule, stamp, figure, tab, search, icon button. |
| `ui/PremiumComponents.kt` | Keyhole plate, section rule, stamp shim, ledger card alias. |
| `ui/AppListScreen.kt` | Library rebuilt + `AppLibraryLedgerPreview`. |
| `ui/SettingsScreen.kt` | 8 card shells → ruled groups; rows, permission stamps, accent picker. |
| `MainActivity.kt` | Ruled footer navigation; onboarding welcome card. |
| `ui/LockScreen.kt`, `ui/OnboardingScreens.kt`, `ui/PasswordEntryPad.kt` | Serif app name, square plates, bundled faces, sentence-case labels. |
| `res/font/*.ttf` (new) | Seven Plex faces + OFL licence. |
| `ui/AppListScreen.kt` → `AppLibraryLedgerPreview` | ViewModel-free render for screenshot/preview review. |
| `tools/render-design-boards.py`, `tools/build-guide.js` (new) | Regenerate the boards and this guide's Word version. |

**Unchanged:** no ViewModel, repository, DAO, service, preference key or test tag
changed. Every saved user choice survives.

### Checks run, and not run

- Kotlin grammar parse of all 59 sources before/after: 0 new errors (3 pre-existing
  artefacts in `Theme.kt` are unchanged).
- Theme checker: no errors, no warnings. Contrast: every pair AA or better (table
  above).
- Design boards rendered with the bundled fonts and reviewed; three layout/contrast
  defects found and fixed (clipped settings card, crop-overflowing copy, wash-coloured
  switch track).
- **Not run here:** no JDK/Android SDK, so Gradle compile, lint, unit tests and the
  Roborazzi capture could not run; no browser binary, so no HTML preview.

### Before merging

1. `./gradlew :app:testDebugUnitTest :app:lintDebug :app:assembleDebug`
2. Optionally capture `AppLibraryLedgerPreview` with Roborazzi or Android Studio's preview; this is a review artifact and is not part of the required CI job.
3. `./gradlew :app:connectedDebugAndroidTest` on a device (test tags preserved)
4. Walk the lock screen once per clock style and once with a custom accent colour.

---

## 8. The words

Copy was rewritten where the old text sold instead of described. Nothing here is a
new claim about behaviour — each line restates what the code already does.

| Where | Before | After |
|---|---|---|
| Shield paused | "Shield is paused" in a tinted pill | "App Shield is paused, so nothing is enforced. Turn it back on to keep your locks working." |
| Entry state | package name on every row | "Locked — asks for your key" on locked rows; package name on open rows |
| Summary | "apps protected" | "apps locked" / "in library" |
| Settings title | "Settings" + "Make protection feel like yours." | "How SafeLock behaves" + "Every choice on this page is saved on this device only." |
| Permissions | "Enabled" / "Configure" | "Allowed" / "Needs setup" |
| Accent dialog | "Select Accent Color" | "Accent stamp" |
| Lock screen hint | "TAP TO SCAN FINGERPRINT" | "Tap to scan your fingerprint" |

---

*Field Ledger's whole claim: a lock should look like a record of what is locked, and
a record is easier to trust than a dashboard.*
