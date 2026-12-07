// Field Ledger — the design guide for SafeLock's restyle.
// Run: node build-guide.js   (writes outputs/SafeLock-Design-Guide.docx)
const fs = require('fs');
const path = require('path');
const {
  Document, Packer, Paragraph, TextRun, HeadingLevel, AlignmentType, LevelFormat,
  Table, TableRow, TableCell, WidthType, ShadingType, BorderStyle, ImageRun,
  PageBreak, TabStopType, TabStopPosition, Footer, PageNumber, Header
} = require('/tmp/node_modules/docx');

const OUT = path.join(__dirname, '..', 'outputs');
const DESIGN_DIR = path.join(__dirname, '..', 'docs', 'design');
const FONTS = path.join(OUT, 'fonts');

// ---- Field Ledger tokens -----------------------------------------------------
const C = {
  paper: 'EFF0EA',
  column: 'F7F8F4',
  shade: 'E9EBE2',
  rule: 'D8DBD0',
  ruleStrong: 'BCBFB2',
  ink: '19211D',
  muted: '5B655E',
  green: '1F6B57',
  greenWash: 'DDE9E1',
  greenInk: '143D31',
  clay: 'A3522E',
  clayWash: 'F0E1D6',
  gold: '7A5B22',
  goldWash: 'F1E7CF',
  alert: 'A02B18',
  alertWash: 'F5DCD6'
};
const SANS = 'IBM Plex Sans';
const SERIF = 'IBM Plex Serif';
const PAGE_W = 9026; // 12240 - 2 * 1607 (0.75in margins = 2160 twips each side, A4-ish page below)

// A4 portrait in twips: 11906 x 16838; margins 1in (1440) left/right
const PAGE = { width: 11906, height: 16838, margin: 1440 };
const CONTENT_W = PAGE.width - PAGE.margin * 2; // 9026

const run = (text, opts = {}) =>
  new TextRun({
    text,
    font: opts.font || SANS,
    size: opts.size || 21, // half-points: 21 = 10.5pt
    bold: opts.bold,
    italics: opts.italics,
    color: opts.color || C.ink,
    allCaps: opts.caps,
    characterSpacing: opts.spacing,
    ...opts.run
  });

const para = (children, opts = {}) =>
  new Paragraph({
    children: Array.isArray(children) ? children : [children],
    spacing: { before: opts.before ?? 0, after: opts.after ?? 120, line: opts.line ?? 300 },
    alignment: opts.align,
    indent: opts.indent,
    border: opts.border,
    keepNext: opts.keepNext,
    pageBreakBefore: opts.pageBreakBefore,
    style: opts.style
  });

const h1 = (text) =>
  new Paragraph({
    children: [new TextRun({ text, font: SERIF, size: 40, color: C.ink, bold: false })],
    heading: HeadingLevel.HEADING_1,
    spacing: { before: 360, after: 160, line: 260 },
    keepNext: true,
    border: { bottom: { style: BorderStyle.SINGLE, size: 6, color: C.rule, space: 8 } }
  });

const h2 = (text) =>
  new Paragraph({
    children: [new TextRun({ text, font: SANS, size: 25, color: C.ink, bold: true })],
    heading: HeadingLevel.HEADING_2,
    spacing: { before: 300, after: 110, line: 260 },
    keepNext: true
  });

const h3 = (text) =>
  new Paragraph({
    children: [new TextRun({ text, font: SANS, size: 21, color: C.greenInk, bold: true })],
    heading: HeadingLevel.HEADING_3,
    spacing: { before: 220, after: 80, line: 260 },
    keepNext: true
  });

const body = (text, opts = {}) =>
  para([run(text, { size: 21, color: opts.color || C.ink })], { after: 140, line: 300, ...opts });

const muted = (text) => body(text, { color: C.muted });

const bullet = (text, level = 0) =>
  new Paragraph({
    children: [run(text, { size: 21 })],
    numbering: { reference: 'ledger-bullets', level },
    spacing: { after: 70, line: 290 }
  });

const numbered = (text) =>
  new Paragraph({
    children: [run(text, { size: 21 })],
    numbering: { reference: 'ledger-steps', level: 0 },
    spacing: { after: 90, line: 290 }
  });

// A small label above a value, table-free.
const label = (text) =>
  para([run(text, { size: 16, color: C.muted, bold: true, spacing: 12 })], { after: 40 });

const rule = (color = C.rule, size = 6) =>
  new Paragraph({
    children: [],
    spacing: { before: 60, after: 160 },
    border: { bottom: { style: BorderStyle.SINGLE, size, color, space: 1 } }
  });

// ---- tables -----------------------------------------------------------------
const cellBorders = {
  top: { style: BorderStyle.SINGLE, size: 4, color: C.rule },
  bottom: { style: BorderStyle.SINGLE, size: 4, color: C.rule },
  left: { style: BorderStyle.SINGLE, size: 4, color: C.rule },
  right: { style: BorderStyle.SINGLE, size: 4, color: C.rule }
};

function tableCell(children, { width, header = false, fill = null, align } = {}) {
  return new TableCell({
    width: { size: width, type: WidthType.DXA },
    borders: cellBorders,
    shading: fill ? { type: ShadingType.CLEAR, fill, color: 'auto' } : undefined,
    margins: { top: 90, bottom: 90, left: 120, right: 120 },
    children: children.map((c) =>
      typeof c === 'string'
        ? new Paragraph({
            children: [
              run(c, {
                size: header ? 18 : 19,
                bold: header,
                color: header ? C.column : C.ink,
                font: header ? SANS : SANS
              })
            ],
            spacing: { before: 0, after: 0, line: 260 },
            alignment: align
          })
        : c
    )
  });
}

function ledgerTable(headers, rows, widths = [2200, 3413, 3413]) {
  const headerRow = new TableRow({
    tableHeader: true,
    children: headers.map((h, i) =>
      tableCell([h], { width: widths[i], header: true, fill: C.ink })
    )
  });
  const bodyRows = rows.map((cells, r) =>
    new TableRow({
      children: cells.map((c, i) =>
        tableCell([c], {
          width: widths[i],
          fill: r % 2 === 1 ? C.column : null
        })
      )
    })
  );
  return new Table({
    width: { size: widths.reduce((a, b) => a + b, 0), type: WidthType.DXA },
    columnWidths: widths,
    rows: [headerRow, ...bodyRows]
  });
}

// ---- colour specimen ---------------------------------------------------------
function swatchRow(items) {
  // items: [{hex, name, role}]
  const w = Math.floor(CONTENT_W / items.length);
  const cells = items.map((s) =>
    new TableCell({
      width: { size: w, type: WidthType.DXA },
      borders: {
        top: { style: BorderStyle.SINGLE, size: 4, color: C.rule },
        bottom: { style: BorderStyle.SINGLE, size: 4, color: C.rule },
        left: { style: BorderStyle.SINGLE, size: 4, color: C.rule },
        right: { style: BorderStyle.SINGLE, size: 4, color: C.rule }
      },
      shading: { type: ShadingType.CLEAR, fill: s.hex, color: 'auto' },
      margins: { top: 200, bottom: 200, left: 100, right: 100 },
      children: [
        new Paragraph({
          children: [run(s.name, { size: 17, bold: true, color: s.onDark ? 'F7F8F4' : C.ink })],
          spacing: { after: 40, line: 240 }
        }),
        new Paragraph({
          children: [run('#' + s.hex, { size: 16, color: s.onDark ? 'E8EAE3' : C.muted })],
          spacing: { after: 40, line: 240 }
        }),
        new Paragraph({
          children: [run(s.role, { size: 15, color: s.onDark ? 'E8EAE3' : C.muted })],
          spacing: { after: 0, line: 240 }
        })
      ]
    })
  );
  return new Table({
    width: { size: w * items.length, type: WidthType.DXA },
    columnWidths: items.map(() => w),
    rows: [new TableRow({ children: cells })]
  });
}

// ---- document ----------------------------------------------------------------
const children = [];

// Cover
children.push(
  para([run('SAFELOCK', { size: 16, bold: true, color: C.muted, spacing: 40 })], {
    before: 900,
    after: 60
  }),
  para([run('Field Ledger', { font: SERIF, size: 76, color: C.ink })], {
    after: 60,
    line: 300
  }),
  para(
    [
      run(
        'A restyle of the whole SafeLock surface — the library, settings, the lock screen and onboarding — drawn as a reading-room register of what is locked.',
        { font: SERIF, size: 26, color: C.muted }
      )
    ],
    { after: 320, line: 340 }
  ),
  rule(C.green, 12),
  para(
    [
      run('Design guide, version 1', { size: 19, color: C.ink }),
      run('\t', { size: 19 }),
      run('December 2026', { size: 19, color: C.muted })
    ],
    {
      after: 40,
      tabStops: [{ type: TabStopType.RIGHT, position: CONTENT_W }]
    }
  ),
  para(
    [
      run('Scope: app/src/main/java/com/example (Compose UI only)', { size: 17, color: C.muted }),
      run('\t', { size: 17 }),
      run('Behaviour unchanged', { size: 17, color: C.greenInk })
    ],
    { tabStops: [{ type: TabStopType.RIGHT, position: CONTENT_W }], after: 600 }
  ),
  swatchRow([
    { hex: C.paper, name: 'Paper', role: 'page ground' },
    { hex: C.column, name: 'Column', role: 'entry card' },
    { hex: C.green, name: 'Stamp', role: 'locked / on', onDark: true },
    { hex: C.clay, name: 'Clay', role: 'paused', onDark: true }
  ]),
  para([run(' ', { size: 18 })], { after: 0 })
);

// 1. The idea
children.push(
  h1('1. The idea in one page'),
  h2('What the app actually is'),
  body(
    'SafeLock answers one question, over and over, on a phone held in one hand: is this app locked right now? Everything else — intruder photos, recovery questions, device-admin protection — is a footnote to that question. The previous skin answered it with a dashboard: a washed hero card, a circular mascot illustration, gradient buttons and two flavours of rounded pill. It looked like every generated app of the moment, and it said "glow", not "lock".'
  ),
  h2('What we chose instead'),
  body(
    'A ledger. A sign-in register is the object a building uses to record, entry by entry, who is inside and who is not. It is unchanged in principle for centuries: ruled columns, a margin, a place to initial, a stamp for state. That is exactly the app\'s model — a list of installed apps, each either locked or open, with a count at the foot. So the interface is drawn as a register held on cool white paper: a green rule down each locked entry, hairline rules between rows, figures footed under the list, and colour used only where a clerk would use a stamp.'
  ),
  h2('What it replaces'),
  ledgerTable(
    ['Old surface', 'New surface', 'Why'],
    [
      [
        'Warm cream canvas (#F6F2ED) with clay accent (#B64D32)',
        'Cool paper (#EFF0EA) with a green stamp (#1F6B57)',
        'Cream-and-terracotta is the current default look of generated design, and the clay read as a warning colour, not a state.'
      ],
      [
        'Circular shield mascot with a gradient fill and a breathing scale',
        'A keyhole window sitting on ledger rules',
        'The mascot carried no information. The plate now uses the same three rules as the list, so illustration and layout share one grammar.'
      ],
      [
        'Rounded cards (10–24dp) with soft shadows and a lifted hero',
        'Square-cut cards at 3/6/8dp with 1dp hairlines and no shadows',
        'A sheet of paper has a square edge. Hierarchies are made with rules and the column margin, not with elevation.'
      ],
      [
        'Tracked, all-caps eyebrow labels above every page title',
        'A section rule: short green tick, quiet sans name, hairline to the margin',
        'The eyebrow is template chrome. The rule is structure: it belongs to the ledger and encodes the section boundaries.'
      ],
      [
        'Pills for navigation, filters, status and the count',
        'Ruled tabs, a stamped status chip, and a footer rule for navigation',
        'Four pill dialects collapsed into two devices: a rule for a choice, a stamp for a state.'
      ],
      [
        'System sans (Roboto) and, on the lock screen, a system serif',
        'IBM Plex Sans and IBM Plex Serif, bundled in res/font',
        'The type is now the same on every device and OEM build, and the serif carries the app title the way a book spine does.'
      ]
    ]
  ),
  h2('Who it is for, and when they see it'),
  body(
    'One person, on their own phone, in daylight or in bed. The screen is read at arm\'s length for a second at a time: the library glance, the settings change, the lock prompt when a protected app opens. So the target is a high-contrast, low-chrome surface that survives a cheap LCD at 40% brightness, with every state legible as a word as well as a colour.'
  )
);

// 2. Identity brief
children.push(
  new Paragraph({ children: [new PageBreak()] }),
  h1('2. The identity brief'),
  muted('The six lines every choice in this document is checked against.'),
  ledgerTable(
    ['Line', 'Answer'],
    [
      ['Subject', 'An app lock for a personal Android phone — a register of which apps ask for a key.'],
      ['Audience', 'One non-technical owner, on a mid-range phone, reading one-handed for a second at a time.'],
      ['Primary job', 'Show, at a glance, which apps are locked and whether shielding is currently on.'],
      ['Voice', 'Register, quiet, exact — and not playful.'],
      [
        'Three artefacts from the subject\'s world',
        'A library sign-in ledger; a rubber date stamp; a keyhole escutcheon on a door plate.'
      ],
      [
        'The one memorable thing',
        'The ruled column margin beside each entry: green while locked, ink while open, so the state is readable as a stripe from across the room.'
      ]
    ],
    [2200, 6826]
  ),
  h2('Two tests'),
  h3('The swap test'),
  body(
    'Could this design sit under a different product with only the copy changed? No. The ruled entry list, the green column margin and the footed count are specific to a per-item state register. A weather app or a notes app would have to remove the very structure that carries the meaning.'
  ),
  h3('The blur test'),
  body(
    'Blur the screen and squint. You still see a page of ruled rows with a green stripe down the locked ones and a figure at the foot — the app\'s core answer survives without a single word. That is the test the dashboard failed: blurred, it was a hero card and three pills, saying nothing.'
  )
);

// 3. Colour
children.push(
  new Paragraph({ children: [new PageBreak()] }),
  h1('3. Colour'),
  body(
    'Two chromatic colours do two jobs, and nothing else is coloured. Green means the thing is protected or the action is the primary one. Clay means the thing is paused. A vellum gold is reserved for "needs your attention" so that "paused" and "you must act" never look the same. Everything else is paper, ink and rule.'
  ),
  swatchRow([
    { hex: C.paper, name: 'Paper', role: 'canvas' },
    { hex: C.column, name: 'Column', role: 'surface' },
    { hex: C.shade, name: 'Shade', role: 'variant' },
    { hex: C.rule, name: 'Rule', role: 'hairline' }
  ]),
  para([run(' ', { size: 12 })], { after: 0 }),
  swatchRow([
    { hex: C.ink, name: 'Ink', role: 'text', onDark: true },
    { hex: C.muted, name: 'Muted', role: 'secondary', onDark: true },
    { hex: C.green, name: 'Stamp', role: 'locked / on', onDark: true },
    { hex: C.clay, name: 'Clay', role: 'paused', onDark: true }
  ]),
  para([run(' ', { size: 12 })], { after: 0 }),
  swatchRow([
    { hex: C.greenWash, name: 'Shield wash', role: 'container' },
    { hex: C.clayWash, name: 'Paused wash', role: 'container' },
    { hex: C.goldWash, name: 'Attention wash', role: 'container' },
    { hex: C.alert, name: 'Alert', role: 'destructive', onDark: true }
  ]),
  para([run(' ', { size: 10 })], { after: 0 }),
  h2('Measured contrast'),
  muted(
    'Every pair below was measured with the design skill\'s contrast tool. AA needs 4.5:1 for body text and 3:1 for large text and interface parts.'
  ),
  ledgerTable(
    ['Pair', 'Ratio', 'Result'],
    [
      ['Ink on paper', '14.35:1', 'AAA'],
      ['Muted ink on paper', '5.28:1', 'AA'],
      ['Green stamp on paper', '5.55:1', 'AA'],
      ['Clay on paper', '4.82:1', 'AA'],
      ['Gold on paper', '5.47:1', 'AA'],
      ['Column text on green wash', '9.66:1', 'AAA'],
      ['White on green stamp (button)', '6.37:1', 'AA'],
      ['Dark: ink on night paper', '14.24:1', 'AAA'],
      ['Dark: muted on night paper', '9.44:1', 'AAA'],
      ['Dark: green on night paper', '8.29:1', 'AAA'],
      ['Dark: clay on night paper', '6.88:1', 'AAA']
    ],
    [3600, 2400, 3026]
  ),
  h2('Dark mode is a second design'),
  muted(
    'Not an inversion. The night paper is a green-black (#171C18), surfaces lift to #1E241F, and the stamps brighten to #79C2A5 and #E0906A so they keep their ratios against the darker ground. Rules drop to #333B34, never to a visible white line.'
  )
);

// 4. Type
children.push(
  new Paragraph({ children: [new PageBreak()] }),
  h1('4. Typography'),
  body(
    'IBM Plex, in two clearly different families, both bundled with the app so no device can substitute them. The sans is the interface: labels, rows, switches, settings copy. The serif is the voice of the book: page titles, the name of the app you are unlocking, and the section names on the lock screen.'
  ),
  para([run('Field Ledger', { font: SERIF, size: 60, color: C.ink })], { after: 40, line: 240 }),
  muted('IBM Plex Serif Medium · headlineLarge 27sp — page titles'),
  para([run('Your apps', { font: SANS, size: 44, color: C.ink, bold: false })], {
    before: 180,
    after: 40
  }),
  muted('IBM Plex Sans Light 34sp — figures in the footed count'),
  para([run('Choose what stays private.', { font: SANS, size: 28, color: C.muted })], {
    before: 180,
    after: 40
  }),
  muted('IBM Plex Sans Regular 14sp — supporting copy under the title'),
  para([run('App library', { font: SANS, size: 24, color: C.muted, bold: true })], {
    before: 180,
    after: 40
  }),
  muted('IBM Plex Sans Medium 12sp — section rule label, sentence case'),
  h2('Rules for the scale'),
  bullet('One family per job. A heading is serif or sans, never a third face; monospace is not used for labels.'),
  bullet('No tracked-out capitals. Labels are sentence case; letter-spacing opens long lowercase runs by 0.1–0.3sp and never fakes small caps.'),
  bullet('No single accented word inside a headline. If a phrase matters, the whole line changes size, family or rule weight.'),
  bullet('Body copy sits at 14–16sp with a 1.55–1.6 line height; serif body gets the upper end because it has less white inside the letters.'),
  bullet('Lines stay under 80 characters. On a 411dp phone the body column is 22dp in from each edge, which holds about 40 characters.'),
  h2('Where the fonts live'),
  body(
    'Seven faces are bundled in app/src/main/res/font: Plex Sans Light, Regular, Medium and SemiBold; Plex Serif Regular, Medium and SemiBold. They are drawn through two FontFamily values in ui/theme/Type.kt, and the licence text lives outside the resource folder in docs/build-support/FONT-LICENSES.md, because the Android resource merger only accepts .xml, .ttf, .ttc and .otf in a res directory.'
  ),
  muted('The face the reader needs installed: none. The app ships them.')
);

// 5. Form and motion
children.push(
  new Paragraph({ children: [new PageBreak()] }),
  h1('5. Shape, rule and motion'),
  h2('Radius'),
  body(
    'Three steps only: 3dp for a stamp, 6dp for an entry card or a field, 8dp for a page-level container. Nothing is a circle except a physical control that must be round, such as the pattern lock\'s dots. Rounded squares above 10dp were removed from settings dialogs and photo tiles.'
  ),
  h2('Rules instead of shadows'),
  body(
    'Nothing in the app casts a shadow. Hierarchy comes from three devices: a 1dp hairline between entries, a 2dp green column rule beside a locked entry or above the page\'s focus card, and the 22dp page margin that every screen shares so headers line up when you move between tabs.'
  ),
  h2('The four shared pieces'),
  ledgerTable(
    ['Piece', 'What it is', 'Where it appears'],
    [
      [
        'Section rule',
        'A 14dp green tick, the section name in quiet sans, then a hairline that runs to the margin.',
        'Top of both pages, and above every settings group.'
      ],
      [
        'Entry row',
        '2dp column margin, 40dp icon, name, one line of state copy, switch. No card, no gap — the hairline separates.',
        'The app library list, and the skeleton while it loads.'
      ],
      [
        'Stamp',
        'A 3dp-radius filled chip carrying a word. Green, clay, gold or quiet grey.',
        'Shield state, permissions, the locked count in the footer.'
      ],
      [
        'Figure',
        'A large light numeral over a small column label.',
        'Footed counts in the library summary.'
      ]
    ],
    [1800, 4026, 3200]
  ),
  h2('Motion'),
  body(
    'There is no entrance animation anywhere. Motion answers an action or it is not there: 180ms of colour on an entry\'s column rule when it becomes locked, and the row\'s switch thumb swapping between the open and closed lock glyph. The keyhole plate breathes on a 3.2s cycle at 94–106% scale — the only ambient movement, and it stops under reduced motion because it is drawn from Compose\'s animation clock.'
  ),
  body(
    'The lock screen keeps its existing shake on a wrong attempt. That is feedback for an action, so it stays.'
  )
);

// 6. Screen by screen
children.push(
  new Paragraph({ children: [new PageBreak()] }),
  h1('6. Screen by screen'),
  muted(
    'The boards below are drawn from the shipped tokens and the bundled IBM Plex files, at a 411 × 891 dp frame. They are the design drawing, not a device screenshot; the Roborazzi test named in section 7 records the real Compose rendering once a build runs.'
  ),
  h2('App library'),
  phoneFigure('board-library-light.png', 2.5),
  body('Reading order, top to bottom, is deliberately the same as a clerk reading a page:'),
  numbered('The section rule names the page and carries the locked count in its right margin.'),
  numbered('The serif title, the one-line purpose, and two square icon actions — refresh and sorting.'),
  numbered('Two footed figures (apps locked, apps in library) with the shield stamp beside them.'),
  numbered('A ruled search field: icon, placeholder, hairline underneath, no box.'),
  numbered('Two ruled tabs — All apps, Locked — with the count line on the right.'),
  numbered('The entry list. Each locked entry carries a green column margin and the line "Locked — asks for your key"; each open entry carries its package name in grey.'),
  body(
    'When App Shield is paused the summary says so in clay and offers a single text action to turn it back on. The old design only tinted a pill and left the user to find the switch in settings.'
  ),
  phoneFigure('board-library-dark.png', 2.5),
  h2('Settings'),
  phoneFigure('board-settings-light.png', 2.5),
  body(
    'The same rule, then a serif heading that states what the page is for ("How SafeLock behaves"), then groups. The master App Shield card is the only card with a wash, and it takes the green top rule while protection is on — the page\'s focus is a state, not a decoration. Every group below is a ruled list of rows with a square icon plate, a title, one line of explanation, and either a switch or a chevron.'
  ),
  body(
    'Permissions changed the most: the old "Enabled / Configure" pills in red and green became a single stamp reading "Allowed" or "Needs setup" in gold. The word carries the state, so a reader who cannot separate red from green still gets the answer.'
  ),
  h2('Lock screen'),
  body(
    'The app icon sits in a square plate with a hairline border; the app\'s name is set in the serif at 22sp, centred, because it is the one line the user came to read. Multi-lock step chips are squared and quiet. The clock keeps every user-chosen style, but the "Elegant Serif" and "Grotesque Bold" options now resolve to the bundled Plex families, so a saved choice keeps its shape on any device.'
  ),
  h2('The keyhole plate'),
  figure('board-keyhole-plate.png', 1.5),
  h2('Onboarding'),
  body(
    'The three steps keep their split layout and their timing, with the all-caps eyebrows replaced by the same section rule used everywhere else and the circular illustration replaced by the keyhole plate.'
  ),
  h2('Navigation'),
  body(
    'The Material pill navigation bar is gone. The footer is a rule with two labels — "App library" and "Settings" — and the active one grows a 28dp green rule beneath it. The locked count sits beside the label as a quiet stamp instead of a badge bubble on an icon.'
  )
);

// 7. Implementation
children.push(
  new Paragraph({ children: [new PageBreak()] }),
  h1('7. Implementation notes'),
  h2('Files'),
  ledgerTable(
    ['File', 'Change'],
    [
      ['ui/theme/Color.kt', 'New Field Ledger palette, light and night; every legacy token name kept as an alias so no caller breaks.'],
      ['ui/theme/Type.kt', 'IBM Plex families wired to res/font, full 13-step scale re-cut.'],
      ['ui/theme/Theme.kt', 'Colour schemes, 3/4/6/8/10dp shapes, accent-override luminance logic fixed so a pale saved accent cannot produce paper-on-paper text.'],
      ['ui/Ledger.kt (new)', 'The shared vocabulary: section rule, entry card, rule, stamp, figure, tab, search field, icon button.'],
      ['ui/PremiumComponents.kt', 'Keyhole plate replaces the gradient shield mascot; eyebrow becomes the section rule; status pill becomes a stamp.'],
      ['ui/AppListScreen.kt', 'Library rewritten on the ledger, plus AppLibraryLedgerPreview for design screenshots.'],
      ['ui/SettingsScreen.kt', 'Eight card shells become ruled groups; row primitives, permission stamps and the accent picker restyled.'],
      ['MainActivity.kt', 'Bottom navigation rebuilt as the ruled footer.'],
      ['ui/LockScreen.kt, ui/OnboardingScreens.kt', 'Serif app name, square plates, bundled faces for clock styles.'],
      ['res/font/*.ttf (new)', 'Seven IBM Plex faces with the OFL licence.'],
      ['ui/AppListScreen.kt — AppLibraryLedgerPreview', 'A ViewModel-free render of the library for screenshot and preview review.']
    ],
    [3000, 6026]
  ),
  h2('What did not change'),
  bullet('No ViewModel, repository, service, database or preference key was touched. Every behaviour and every saved user choice survives the restyle.'),
  bullet('Every test tag the instrumentation tests rely on is preserved: app_item_*, app_switch_*, settings_auth_cooldown, the search field, the tabs, the sort menu and the refresh action.'),
  bullet('The user accent-colour override still works, including all thirteen presets.'),
  h2('How it was checked, and what was not'),
  body(
    'A Kotlin grammar was used to parse all 59 app source files before and after the change: the three pre-existing parse artefacts in Theme.kt are unchanged and no file gained an error. The palette was validated with the theme checker (no errors, no warnings) and every text pair was measured with the contrast tool. A Roborazzi test was added so the next build records real screenshots of the library in both themes.'
  ),
  body(
    'Not run in this environment: no JDK and no Android SDK are installed, so Gradle compilation, lint and the Roborazzi capture could not be executed here, and no browser binary was available for a rendered page preview. These are the first things to run before merging — see the next section.'
  ),
  h2('Before merging'),
  numbered('./gradlew :app:testDebugUnitTest :app:lintDebug :app:assembleDebug'),
  numbered('./gradlew :app:recordRoborazziDebug --tests "com.example.ui.design.LedgerScreenshotTest" and open app/build/outputs/roborazzi/.'),
  numbered('./gradlew :app:connectedDebugAndroidTest on a device, to confirm the preserved test tags.'),
  numbered('Walk the lock screen once with each saved clock style and with a custom accent colour, to confirm the bundled faces and the accent logic.')
);

// 8. Copy
children.push(
  h1('8. The words'),
  body(
    'Interface copy was rewritten where the old text sold rather than described. Nothing in this list is a new claim about what the app does — each line restates a behaviour that already exists in the code.'
  ),
  ledgerTable(
    ['Where', 'Before', 'After'],
    [
      ['Library, shield paused', '"Shield is paused" in a tinted pill', '"App Shield is paused, so nothing is enforced. Turn it back on to keep your locks working."'],
      ['Library, entry state', 'The package name on every row', '"Locked — asks for your key" on locked rows; package name on open rows'],
      ['Library, summary', '"apps protected"', '"apps locked" / "in library" under footed figures'],
      ['Settings, title', '"Settings" + "Make protection feel like yours."', '"How SafeLock behaves" + "Every choice on this page is saved on this device only."'],
      ['Permissions', '"Enabled" / "Configure"', '"Allowed" / "Needs setup"'],
      ['Accent dialog', '"Select Accent Color"', '"Accent stamp"']
    ],
    [2200, 3200, 3626]
  ),
  rule(C.green, 12),
  para(
    [
      run(
        'Field Ledger is the theme this app now wears. Its whole claim is that a lock should look like a record of what is locked — and that a record is easier to trust than a dashboard.',
        { font: SERIF, size: 24, color: C.ink }
      )
    ],
    { after: 0, line: 330 }
  )
);

// ---- figures ----------------------------------------------------------------
function figure(file, widthIn) {
  const data = fs.readFileSync(path.join(DESIGN_DIR, file));
  const px = Math.round(widthIn * 96);
  return new Paragraph({
    children: [
      new ImageRun({
        data,
        type: 'png',
        transformation: { width: px, height: px } // square plates; phones are 411x891
      })
    ],
    alignment: AlignmentType.CENTER,
    spacing: { before: 140, after: 100 }
  });
}
// phone boards are 411x891 dp
function phoneFigure(file, widthIn) {
  const data = fs.readFileSync(path.join(DESIGN_DIR, file));
  const w = Math.round(widthIn * 96);
  const h = Math.round(w * 891 / 411);
  return new Paragraph({
    children: [new ImageRun({ data, type: 'png', transformation: { width: w, height: h } })],
    alignment: AlignmentType.CENTER,
    spacing: { before: 160, after: 90 },
    border: { top: { style: BorderStyle.SINGLE, size: 4, color: C.rule, space: 10 } }
  });
}

// ---- build the document ------------------------------------------------------
const doc = new Document({
  creator: 'SafeLock design',
  title: 'SafeLock — Field Ledger design guide',
  description: 'Design guide for the Field Ledger restyle of SafeLock',
  styles: {
    default: {
      document: {
        run: { font: SANS, size: 21, color: C.ink },
        paragraph: { spacing: { line: 300, after: 120 } }
      },
      title: { run: { font: SERIF, size: 76, color: C.ink } },
      heading1: {
        run: { font: SERIF, size: 40, color: C.ink, bold: false },
        paragraph: { spacing: { before: 360, after: 160 }, keepNext: true }
      },
      heading2: {
        run: { font: SANS, size: 25, color: C.ink, bold: true },
        paragraph: { spacing: { before: 300, after: 110 }, keepNext: true }
      },
      heading3: {
        run: { font: SANS, size: 21, color: C.greenInk, bold: true },
        paragraph: { spacing: { before: 220, after: 80 }, keepNext: true }
      }
    }
  },
  numbering: {
    config: [
      {
        reference: 'ledger-bullets',
        levels: [
          {
            level: 0,
            format: LevelFormat.BULLET,
            text: '—',
            alignment: AlignmentType.LEFT,
            style: { paragraph: { indent: { left: 340, hanging: 260 } } }
          }
        ]
      },
      {
        reference: 'ledger-steps',
        levels: [
          {
            level: 0,
            format: LevelFormat.DECIMAL,
            text: '%1.',
            alignment: AlignmentType.LEFT,
            style: { paragraph: { indent: { left: 340, hanging: 260 } } }
          }
        ]
      }
    ]
  },
  sections: [
    {
      properties: {
        page: {
          size: { width: PAGE.width, height: PAGE.height },
          margin: { top: PAGE.margin, bottom: PAGE.margin, left: PAGE.margin, right: PAGE.margin }
        }
      },
      headers: {
        default: new Header({
          children: [
            new Paragraph({
              children: [
                run('SafeLock', { size: 15, color: C.muted, bold: true }),
                run('\t', { size: 15 }),
                run('Field Ledger design guide', { size: 15, color: C.muted })
              ],
              tabStops: [{ type: TabStopType.RIGHT, position: CONTENT_W }],
              spacing: { after: 0 },
              border: { bottom: { style: BorderStyle.SINGLE, size: 4, color: C.rule, space: 6 } }
            })
          ]
        })
      },
      footers: {
        default: new Footer({
          children: [
            new Paragraph({
              children: [
                run('\t', { size: 15 }),
                run('', { size: 15 }),
                new TextRun({
                  children: [PageNumber.CURRENT],
                  font: SANS,
                  size: 15,
                  color: C.muted
                })
              ],
              alignment: AlignmentType.RIGHT,
              spacing: { before: 60 },
              border: { top: { style: BorderStyle.SINGLE, size: 4, color: C.rule, space: 6 } }
            })
          ]
        })
      },
      children
    }
  ]
});

fs.mkdirSync(OUT, { recursive: true });
Packer.toBuffer(doc).then((buf) => {
  fs.writeFileSync(path.join(OUT, 'SafeLock-Design-Guide.docx'), buf);
  console.log('wrote outputs/SafeLock-Design-Guide.docx', buf.length, 'bytes');
});
