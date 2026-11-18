/* Marky design tokens: single source of truth.
   Generates CSS custom properties (light + dark) and is read by the design-system page
   to render swatches, type specimens and Compose (Kotlin) snippets. */
window.MARKY_TOKENS = (function () {
  const COLORS = [
    { group: 'Surfaces', items: [
      { name: 'paper',        light: '#F7F3EC', dark: '#191613', use: 'App background, list rows, editor canvas' },
      { name: 'surface',      light: '#FFFDF8', dark: '#23201C', use: 'Sheets, menus, dialogs, format toolbar' },
      { name: 'surface-2',    light: '#EDE6DA', dark: '#2E2A25', use: 'Search field, segmented track, code, grid cells' },
      { name: 'surface-3',    light: '#E2D8C8', dark: '#3A352E', use: 'Pressed rows, skeleton shimmer, switch track' },
      { name: 'line',         light: '#E6DED1', dark: '#332E28', use: 'Dividers, row separators' },
      { name: 'line-strong',  light: '#CFC4B4', dark: '#4D463C', use: 'Outlines, chip borders, table borders' },
    ]},
    { group: 'Content', items: [
      { name: 'ink',          light: '#2B2620', dark: '#EDE6DA', use: 'Primary text and icons' },
      { name: 'ink-2',        light: '#5D544A', dark: '#CFC5B6', use: 'Secondary text, block quotes' },
      { name: 'ink-muted',    light: '#8C8274', dark: '#9C9182', use: 'Metadata, placeholders, inactive icons' },
    ]},
    { group: 'Brand', items: [
      { name: 'accent',              light: '#B4532A', dark: '#E8946A', use: 'Primary actions, links, caret, iOS tint' },
      { name: 'on-accent',           light: '#FFFFFF', dark: '#3A1708', use: 'Text and icons on accent' },
      { name: 'accent-container',    light: '#F2D9CB', dark: '#5C3020', use: 'Active format button, FAB, selected chip' },
      { name: 'on-accent-container', light: '#5A220C', dark: '#FFDBC9', use: 'Content on accent-container' },
      { name: 'accent-soft',         light: '#F7EBE3', dark: '#2F241D', use: 'Selected menu item background' },
    ]},
    { group: 'Markdown', items: [
      { name: 'syntax',        light: '#C9A48C', dark: '#8E715E', use: 'Faded markdown marks: # ** [ ] ( )' },
      { name: 'comment-bg',    light: '#FBE7B5', dark: '#4A3D17', use: 'Comment highlight and margin-note background' },
      { name: 'comment-fg',    light: '#6F5A1F', dark: '#F3DB92', use: 'Comment text' },
      { name: 'comment-mark',  light: '#B79A4C', dark: '#C9A646', use: 'Comment icon, <!-- --> marks' },
      { name: 'selection',     light: '#F3CDB8', dark: '#6A3F2A', use: 'Text selection' },
    ]},
    { group: 'Feedback', items: [
      { name: 'success',         light: '#4F7A4B', dark: '#93C48D', use: 'Saved indicator, success snackbar icon' },
      { name: 'warning',         light: '#9A6B00', dark: '#E8C06A', use: 'Offline indicator' },
      { name: 'danger',          light: '#B3261E', dark: '#F2B8B5', use: 'Delete, errors' },
      { name: 'on-danger',       light: '#FFFFFF', dark: '#601410', use: 'Content on danger' },
      { name: 'inverse-surface', light: '#2B2620', dark: '#EDE6DA', use: 'Snackbar background' },
      { name: 'inverse-on',      light: '#F7F3EC', dark: '#2B2620', use: 'Snackbar text' },
      { name: 'inverse-accent',  light: '#F2B48F', dark: '#B4532A', use: 'Snackbar action' },
    ]},
    { group: 'States & system', items: [
      { name: 'disabled-fg', light: 'rgba(43,38,32,0.38)',   dark: 'rgba(237,230,218,0.38)', use: 'Disabled text and icons' },
      { name: 'disabled-bg', light: 'rgba(43,38,32,0.10)',   dark: 'rgba(237,230,218,0.12)', use: 'Disabled containers' },
      { name: 'scrim',       light: 'rgba(40,30,20,0.36)',   dark: 'rgba(0,0,0,0.56)',       use: 'Behind sheets and dialogs' },
      { name: 'shadow',      light: 'rgba(70,50,20,0.14)',   dark: 'rgba(0,0,0,0.45)',       use: 'Elevation shadows' },
      { name: 'keyboard',    light: '#D6D0C6', dark: '#2B2825', use: 'Mock keyboard background' },
      { name: 'key',         light: '#FFFFFF', dark: '#4A453F', use: 'Keys' },
      { name: 'key-fn',      light: '#B9B2A6', dark: '#36322E', use: 'Function keys' },
    ]},
  ];

  const FONTS = [
    { key: 'serif', family: 'Newsreader', css: '"Newsreader", Georgia, serif', role: 'Content: titles, editor, preview',
      weights: [[400, 'Regular'], [400, 'Italic', 'italic'], [600, 'SemiBold'], [600, 'SemiBold Italic', 'italic']] },
    { key: 'sans', family: 'Inter', css: '"Inter", system-ui, -apple-system, sans-serif', role: 'Interface: buttons, menus, metadata',
      weights: [[400, 'Regular'], [500, 'Medium'], [600, 'SemiBold'], [700, 'Bold']] },
    { key: 'mono', family: 'JetBrains Mono', css: '"JetBrains Mono", ui-monospace, monospace', role: 'Code and markdown syntax marks',
      weights: [[400, 'Regular'], [600, 'SemiBold']] },
  ];

  // name, font, size, line, weight, tracking(px), style, transform, usage, sample
  const TYPE = [
    ['displayLarge',   'serif', 34,   40, 600, -0.3, 'normal', 'none',      'iOS large title',                       'Notes'],
    ['headlineMedium', 'serif', 28,   34, 600, -0.2, 'normal', 'none',      'Preview H1, empty-state title',         'Book outline'],
    ['titleLarge',     'serif', 21,   28, 600, 0,    'normal', 'none',      'Preview H2',                            'Chapter 3'],
    ['titleMedium',    'serif', 17.5, 24, 600, 0,    'normal', 'none',      'Preview H3, note row title',            'Book outline: Chapter 3'],
    ['bodyLarge',      'serif', 16,   26, 400, 0,    'normal', 'none',      'Editor source and preview body',        'The river changed course twice that summer.'],
    ['bodyLargeItalic','serif', 16,   26, 400, 0,    'italic', 'none',      'Quotes, emphasis, comment quote',       '“Water remembers,” said Ama.'],
    ['titleSmall',     'sans',  17,   22, 600, 0,    'normal', 'none',      'Sheet and dialog titles',               'Export note'],
    ['bodyMedium',     'sans',  14,   20, 400, 0,    'normal', 'none',      'Menus, options, dialog text',           'Pin to top'],
    ['bodySmall',      'sans',  13,   18, 400, 0,    'normal', 'none',      'Row snippets, helper text',             'Warm the oil, add onions and peppers…'],
    ['labelLarge',     'sans',  15,   20, 600, 0,    'normal', 'none',      'Buttons',                               'Export'],
    ['labelMedium',    'sans',  13,   18, 500, 0,    'normal', 'none',      'Chips, segmented control',              'Pinned'],
    ['labelSmall',     'sans',  11,   16, 600, 0.9,  'normal', 'uppercase', 'Section headers, captions',             'This week'],
    ['caption',        'sans',  11.5, 16, 400, 0,    'normal', 'none',      'Metadata, status line',                 'Today · 1,204 words'],
    ['codeMedium',     'mono',  13,   20, 400, 0,    'normal', 'none',      'Inline and block code',                 './gradlew build'],
    ['syntaxSmall',    'mono',  11,   16, 400, 0,    'normal', 'none',      'Markdown marks in menus',               '## **bold**'],
  ];

  const SPACE = [['xxs', 2], ['xs', 4], ['sm', 8], ['md', 12], ['lg', 16], ['xl', 20], ['xxl', 24], ['xxxl', 32]];
  const RADII = [['xs', 4, 'Android text field'], ['sm', 8, 'Android chip, small cells'], ['md', 12, 'iOS buttons, grid cells, banners'],
                 ['lg', 16, 'FAB, comment composer'], ['xl', 20, 'iOS sheets'], ['xxl', 28, 'Android sheets & dialogs'], ['full', 999, 'Pills, switches, Android buttons']];
  const ELEV = [['e0', 'none', 'Rows, flat surfaces'], ['e1', '0 1px 3px var(--shadow)', 'Segmented thumb, FAB rest'],
                ['e2', '0 4px 14px var(--shadow)', 'Format toolbar, snackbar'], ['e3', '0 12px 32px var(--shadow)', 'Menus, popovers, dialogs']];

  const all = COLORS.flatMap(g => g.items);
  const decl = mode => all.map(t => `--${t.name}:${t[mode]};`).join('');
  const fonts = FONTS.map(f => `--font-${f.key}:${f.css};`).join('');
  const rest = RADII.map(([n, v]) => `--r-${n}:${v}px;`).join('') + SPACE.map(([n, v]) => `--s-${n}:${v}px;`).join('') +
               ELEV.map(([n, v]) => `--${n}:${v};`).join('');
  const darkSite = '--site-bg:#110F0D;--site-card:#1B1815;color-scheme:dark;';
  const css = `:root{${fonts}${rest}${decl('light')}--site-bg:#ECE6DC;--site-card:#FAF7F1;color-scheme:light}
@media (prefers-color-scheme: dark){:root:not([data-theme="light"]){${decl('dark')}${darkSite}}}
:root[data-theme="dark"]{${decl('dark')}${darkSite}}`;

  const style = document.createElement('style');
  style.id = 'marky-tokens';
  style.textContent = css;
  document.head.appendChild(style);

  // Initial theme: saved choice, else OS preference.
  let t = null;
  try { t = localStorage.getItem('marky-theme'); } catch (e) {}
  if (t !== 'light' && t !== 'dark') t = matchMedia('(prefers-color-scheme: dark)').matches ? 'dark' : 'light';
  document.documentElement.dataset.theme = t;

  return { COLORS, FONTS, TYPE, SPACE, RADII, ELEV };
})();
