/* Site shell: tabs, global platform/theme toggles, prototype panel, screen gallery, design system docs. */
(function () {
'use strict';
const T = window.MARKY_TOKENS;
const { Marky, PRESETS, ICONS, icon, esc, ccount, words, sampleNotes, SIZES, IMPORT_ERR } = window.MarkyApp;
const $ = (s, r = document) => r.querySelector(s);
const $$ = (s, r = document) => [...r.querySelectorAll(s)];
const store = {
  get(k) { try { return localStorage.getItem(k); } catch (e) { return null; } },
  set(k, v) { try { localStorage.setItem(k, v); } catch (e) {} },
};

const qs = new URLSearchParams(location.search);
let platform = qs.get('platform') || store.get('marky-platform');
if (qs.get('theme') === 'light' || qs.get('theme') === 'dark') document.documentElement.dataset.theme = qs.get('theme');
if (platform !== 'ios' && platform !== 'android') platform = /android/i.test(navigator.userAgent) ? 'android' : 'ios';
let tab = (location.hash || '').replace('#', '') || store.get('marky-tab') || 'proto';
if (!['proto', 'screens', 'ds'].includes(tab)) tab = 'proto';
let galleryBuilt = false, dsBuilt = false, activePreset = null;

/* ------------------------------------------------------------------ prototype */
const proto = new Marky($('#protoPhone'), { platform, onChange: syncPanel,
  onTheme: t => setTheme(t === 'system' ? (matchMedia('(prefers-color-scheme: dark)').matches ? 'dark' : 'light') : t) });
let backupNotes = null;

function buildPanel() {
  const groups = {};
  PRESETS.forEach(p => (groups[p.g] = groups[p.g] || []).push(p));
  const ctl = (key, label, opts) => `<div class="pn-ctl"><span>${label}</span><div class="site-seg" data-ctl="${key}">${opts.map(([v, l]) => `<button data-v="${v}">${l}</button>`).join('')}</div></div>`;
  $('#panel').innerHTML = `
    <div class="pn-sec"><h2>Interactive prototype</h2><p>A working phone app with real editing, formatting, comments, search, split and preview, export, and delete with undo. Use the controls to simulate states the app can't reach on its own.</p></div>
    <div class="pn-sec"><h3>Simulate</h3>
      ${ctl('libState', 'Library data', [['default', 'Loaded'], ['loading', 'Loading'], ['empty', 'Empty'], ['error', 'Error']])}
      ${ctl('network', 'Network', [['online', 'Online'], ['offline', 'Offline']])}
      ${ctl('failures', 'Save & export', [['false', 'Succeed'], ['true', 'Fail']])}
      <button class="site-btn" id="resetBtn">${icon('refresh', 'sm').replace('mk-i sm', 'mk-i sm" style="display:inline;vertical-align:-3px;margin-right:6px')}Reset prototype</button>
    </div>
    <div class="pn-sec"><h3>Live state</h3><div class="live" id="live"></div></div>
    <div class="pn-sec"><h3>Jump to a state</h3>${Object.entries(groups).map(([g, ps]) => `<div class="pn-g"><span>${g}</span><div class="pn-chips">${ps.map(p => `<button data-preset="${p.id}">${p.l}</button>`).join('')}</div></div>`).join('')}</div>
    <div class="pn-sec tips"><h3>Things to try</h3><ul>
      <li>Open <b>Book outline</b>, tap into the text, and watch the keyboard and format toolbar appear. Buttons light up when the cursor is inside bold, a heading, a list and so on.</li>
      <li>Select a word and tap <b>B</b>, <b>I</b> or <b>S</b>. Tap again to remove the format. <kbd>⌘B</kbd> and <kbd>⌘I</kbd> work too.</li>
      <li>Tap <b>H</b> for the heading picker, or <b>⋯</b> for every format, including tables, code blocks, dividers and images.</li>
      <li>Select text and tap the <b>comment</b> button. The <b>Add</b> button stays disabled until you type.</li>
      <li>Put the cursor inside the code block in <b>Snippets</b>: text formatting tools become disabled.</li>
      <li>Switch to <b>Split</b> or <b>Preview</b>. Comments become numbered margin notes, and checklists can be ticked.</li>
      <li>Open <b>⋯ → Export</b>. Comments are included by default. Set Save &amp; export to “Fail” to see the error.</li>
      <li>Create a new note and go back without typing: the empty note is discarded.</li>
      <li>Search for “river”, then for something that doesn’t exist.</li>
      <li>Tap the <b>import</b> icon on the notes list and pick a <code>.md</code> file. It becomes a note at the top of the unpinned notes; any other file type shows an error.</li>
      <li>Tap a note’s <b>title</b> to rename it. Return moves you into the text.</li>
      <li>Open <b>Settings</b> from the notes list: pick a theme, and change the text size, then open a note.</li>
    </ul></div>`;
  $$('#panel [data-ctl] button').forEach(b => b.addEventListener('click', () => setCtl(b.parentElement.dataset.ctl, b.dataset.v)));
  $$('#panel [data-preset]').forEach(b => b.addEventListener('click', () => { activePreset = b.dataset.preset; proto.load(b.dataset.preset); }));
  $('#resetBtn').addEventListener('click', () => { activePreset = null; backupNotes = null; proto.load(null); });
}
function setCtl(key, v) {
  const s = proto.s;
  activePreset = null;
  if (key === 'libState') {
    s.screen = 'library'; s.search = { active: false, q: '' }; s.overlay = null; s.focus = false;
    if (v === 'empty') { if (s.notes.length) backupNotes = s.notes; s.notes = []; }
    else if (!s.notes.length && backupNotes) { s.notes = backupNotes; backupNotes = null; }
    s.libState = v;
  }
  if (key === 'network') s.network = v;
  if (key === 'failures') { s.failures = v === 'true'; if (!s.failures && s.save === 'error') s.save = 'saved'; }
  proto.render();
}
function syncPanel(app) {
  const s = app.s;
  const val = { libState: s.libState === 'default' && !s.notes.length ? 'empty' : s.libState, network: s.network, failures: String(s.failures) };
  $$('#panel [data-ctl]').forEach(g => $$('button', g).forEach(b => b.classList.toggle('on', b.dataset.v === val[g.dataset.ctl])));
  $$('#panel [data-preset]').forEach(b => b.classList.toggle('on', b.dataset.preset === activePreset));
  const n = app.note;
  const screen = s.screen === 'editor' && n ? `editor · ${s.mode}` : s.search.active ? 'search' : 'library';
  const live = $('#live');
  if (live) live.innerHTML = [
    ['Screen', screen], ['Overlay', s.overlay || 'none'], ['Keyboard', app.kbVisible() ? 'shown' : 'hidden'],
    ['Save state', s.save === 'saved' && s.network === 'offline' ? 'on device' : s.save], ['Notes', s.notes.length],
    ['Undo / redo', `${app.hist.length} / ${app.fut.length}`],
    ...(n && s.screen === 'editor' ? [['Words', words(n.body)], ['Comments', ccount(n.body)]] : []),
  ].map(([k, v]) => `<div><small>${k}</small><b>${esc(String(v))}</b></div>`).join('');
  const cap = $('#protoCap');
  if (cap) cap.textContent = `${s.platform === 'ios' ? 'iPhone, iOS' : 'Android phone, Material 3'} · ${document.documentElement.dataset.theme} theme`;
}

/* ------------------------------------------------------------------ gallery */
function buildGallery() {
  const groups = {};
  PRESETS.forEach(p => (groups[p.g] = groups[p.g] || []).push(p));
  $('#gallery').innerHTML = Object.entries(groups).map(([g, ps]) => `<section class="gal-sec"><h2>${g}<small>${ps.length} variants</small></h2><div class="gal-grid">${ps.map(p =>
    `<figure class="gal-item"><div class="gal-phone" data-gp="${p.id}"></div><figcaption><b>${p.l}</b><button class="site-link" data-open="${p.id}">Open in prototype →</button></figcaption></figure>`).join('')}</div></section>`).join('');
  $$('#gallery [data-gp]').forEach(el => new Marky(el, { platform, preset: el.dataset.gp, static: true }));
  $$('#gallery [data-open]').forEach(b => b.addEventListener('click', () => { setTab('proto'); activePreset = b.dataset.open; proto.load(b.dataset.open); window.scrollTo({ top: 0 }); }));
  galleryBuilt = true;
}

/* ------------------------------------------------------------------ design system */
const camel = s => s.replace(/-(\w)/g, (_, c) => c.toUpperCase());
const parseColor = c => {
  if (c[0] === '#') return { hex: c.toUpperCase(), a: 1 };
  const m = c.match(/rgba?\(([\d.]+),\s*([\d.]+),\s*([\d.]+)(?:,\s*([\d.]+))?\)/);
  const hex = '#' + [m[1], m[2], m[3]].map(x => (+x).toString(16).padStart(2, '0')).join('').toUpperCase();
  return { hex, a: m[4] === undefined ? 1 : +m[4] };
};
const label = c => { const p = parseColor(c); return p.a === 1 ? p.hex : `${p.hex} · ${Math.round(p.a * 100)}%`; };
const kt = c => { const p = parseColor(c); return '0x' + Math.round(p.a * 255).toString(16).padStart(2, '0').toUpperCase() + p.hex.slice(1); };
const W = { 400: 'Normal', 500: 'Medium', 600: 'SemiBold', 700: 'Bold' };
const codeBlock = (txt, copy = true) => `<div class="ds-code-wrap"><pre class="ds-code">${copy ? '<button class="copy" data-copy>Copy</button>' : ''}${esc(txt)}</pre></div>`;
const states = items => `<div class="ds-states">${items.map(([l, h, cls = '']) => `<div class="ds-state"><div class="ds-stage ${cls}">${h}</div><span>${l}</span></div>`).join('')}</div>`;

function kotlinColors() {
  const all = T.COLORS.flatMap(g => g.items);
  return `@Immutable
data class MarkyColors(
${all.map(t => `    val ${camel(t.name)}: Color,`).join('\n')}
)

val LightMarkyColors = MarkyColors(
${all.map(t => `    ${camel(t.name)} = Color(${kt(t.light)}),`).join('\n')}
)

val DarkMarkyColors = MarkyColors(
${all.map(t => `    ${camel(t.name)} = Color(${kt(t.dark)}),`).join('\n')}
)

val LocalMarkyColors = staticCompositionLocalOf { LightMarkyColors }`;
}
function kotlinType() {
  const fam = { serif: 'newsreader', sans: 'inter', mono: 'jetBrainsMono' };
  return `// composeResources/font: newsreader_regular.ttf, newsreader_italic.ttf, newsreader_semibold.ttf,
// inter_regular/medium/semibold/bold.ttf, jetbrainsmono_regular/semibold.ttf
@Composable
fun markyTypography(): MarkyTypography {
    val newsreader = FontFamily(
        Font(Res.font.newsreader_regular, FontWeight.Normal),
        Font(Res.font.newsreader_italic, FontWeight.Normal, FontStyle.Italic),
        Font(Res.font.newsreader_semibold, FontWeight.SemiBold),
    )
    val inter = FontFamily(
        Font(Res.font.inter_regular, FontWeight.Normal),
        Font(Res.font.inter_medium, FontWeight.Medium),
        Font(Res.font.inter_semibold, FontWeight.SemiBold),
        Font(Res.font.inter_bold, FontWeight.Bold),
    )
    val jetBrainsMono = FontFamily(
        Font(Res.font.jetbrainsmono_regular, FontWeight.Normal),
        Font(Res.font.jetbrainsmono_semibold, FontWeight.SemiBold),
    )
    return MarkyTypography(
${T.TYPE.map(([n, f, sz, lh, w, tr, st]) => `        ${n} = TextStyle(fontFamily = ${fam[f]}, fontWeight = FontWeight.${W[w]}, fontSize = ${sz}.sp, lineHeight = ${lh}.sp${tr ? `, letterSpacing = (${tr}).sp` : ''}${st === 'italic' ? ', fontStyle = FontStyle.Italic' : ''}),`).join('\n')}
    )
}`;
}

function comp(id, name, desc, sig, body, notes) {
  return `<section class="ds-sec" id="${id}"><h2><code>${name}</code></h2><p class="lead">${desc}</p>
    <div class="ds-plat">${icon(platform === 'ios' ? 'notebook' : 'notebook', 'xs')}Showing ${platform === 'ios' ? 'iOS' : 'Android'} styling. Switch platform at the top to compare.</div>
    ${codeBlock(sig)}<div class="ds-demo ${platform}">${body}</div>${notes ? `<ul class="ds-notes">${notes.map(n => `<li>${n}</li>`).join('')}</ul>` : ''}</section>`;
}

function buildDS() {
  const P = platform;
  const R = new Marky(null, { platform: P, static: true });           // renderer for composite parts
  const at = (preset) => { const m = new Marky(null, { platform: P, static: true, preset }); return m; };

  /* nav */
  const NAV = [
    ['Foundations', [['overview', 'Overview'], ['colors', 'Color'], ['type', 'Typography'], ['spacing', 'Spacing'], ['shape', 'Shape'], ['elevation', 'Elevation'], ['icons', 'Icons'], ['sample', 'Sample notes']]],
    ['Actions', [['c-button', 'MarkyButton'], ['c-iconbutton', 'MarkyIconButton'], ['c-fab', 'NewNoteButton'], ['c-chip', 'FilterChip']]],
    ['Inputs & selection', [['c-search', 'MarkySearchField'], ['c-field', 'MarkyTextField'], ['c-switch', 'MarkySwitch'], ['c-radio', 'RadioOption'], ['c-check', 'TaskCheckbox'], ['c-seg', 'ModeSegmentedControl'], ['c-segc', 'MarkySegmentedControl']]],
    ['Editor', [['c-title', 'NoteTitleField'], ['c-fb', 'FormatButton'], ['c-toolbar', 'FormatToolbar'], ['c-cell', 'FormatCell'], ['c-heading', 'HeadingPicker'], ['c-composer', 'CommentComposer'], ['c-source', 'MarkdownSource'], ['c-preview', 'MarkdownPreview'], ['c-note', 'CommentNote'], ['c-status', 'EditorStatusLine']]],
    ['Lists & navigation', [['c-topbar', 'MarkyTopBar'], ['c-row', 'NoteListItem'], ['c-section', 'SectionHeader']]],
    ['Feedback & overlays', [['c-sheet', 'MarkyBottomSheet'], ['c-menu', 'MarkyMenu'], ['c-dialog', 'ConfirmDialog'], ['c-snack', 'MarkySnackbar'], ['c-banner', 'OfflineBanner'], ['c-empty', 'EmptyState']]],
  ];
  $('#dsNav').innerHTML = NAV.map(([g, items]) => `<h4>${g}</h4>${items.map(([id, l]) => `<a href="#${id}">${g === 'Foundations' ? l : `<code>${l}</code>`}</a>`).join('')}`).join('');

  const sec = (id, title, lead, body) => `<section class="ds-sec" id="${id}"><h2>${title}</h2>${lead ? `<p class="lead">${lead}</p>` : ''}${body}</section>`;
  let h = '';

  /* overview */
  h += `<section class="ds-hero" id="overview"><h1>Quiet Paper</h1>
    <p>The Marky design system for phones: a calm, paper-like writing surface (direction A) with the Studio editor's quick formatting tools (direction B). Every token and component below is used, unchanged, by the prototype and the screen gallery.</p>
    <p style="font-size:14px;color:var(--ink-muted)">Targets: iOS (iPhone) and Android phones. Tablets and web are out of scope. Built for Compose Multiplatform, so each component lists its composable signature.</p>
    <div class="principles">
      <div><b>Content first</b><span>Serif text on warm paper. The interface fades back while you write.</span></div>
      <div><b>Markdown, gently</b><span>Syntax stays visible but faded, and every format is one tap away.</span></div>
      <div><b>Native on each OS</b><span>One system with platform idioms: iOS segmented controls and sheets, Material 3 FABs and dialogs.</span></div>
      <div><b>Every state designed</b><span>Enabled, pressed, focused, selected, disabled, loading, empty, error and offline.</span></div>
    </div></section>`;

  /* colors */
  h += `<div class="ds-part">Foundations</div>`;
  const ex = (m) => { const g = n => T.COLORS.flatMap(x => x.items).find(t => t.name === n)[m];
    return `<div style="background:${g('paper')};color:${g('ink')}"><h5>${m === 'light' ? 'Light' : 'Dark'}</h5><p style="color:${g('ink-muted')}">Paper, ink and accent tokens in ${m} mode.</p>
      <span class="pill" style="background:${g('accent')};color:${g('on-accent')}">Accent</span><span class="pill" style="background:${g('accent-container')};color:${g('on-accent-container')}">Container</span><span class="pill" style="background:${g('comment-bg')};color:${g('comment-fg')}">Comment</span><span class="pill" style="background:${g('surface-2')};color:${g('ink-2')}">Surface 2</span></div>`; };
  h += sec('colors', 'Color', 'Semantic tokens with a light and a dark value. Dark mode is a first-class theme: it follows the system setting by default, and the toggle at the top previews it. Components only ever reference tokens.',
    `<div class="pair">${ex('light')}${ex('dark')}</div>` +
    T.COLORS.map(g => `<h3>${g.group}</h3><div class="ds-matrix-wrap"><table class="sw-table"><thead><tr><th>Token</th><th>Light</th><th>Dark</th><th>Usage</th></tr></thead><tbody>${g.items.map(t =>
      `<tr><td class="tok">--${t.name}</td><td><span class="chip-sw"><i><b style="background:${t.light}"></b></i>${label(t.light)}</span></td><td><span class="chip-sw"><i><b style="background:${t.dark}"></b></i>${label(t.dark)}</span></td><td class="use">${esc(t.use)}</td></tr>`).join('')}</tbody></table></div>`).join('') +
    `<h3>Compose</h3>${codeBlock(kotlinColors())}`);

  /* type */
  h += sec('type', 'Typography', 'Three families: Newsreader for content, Inter for the interface, JetBrains Mono for code and syntax marks. All are open-source (OFL) and bundled with the app so they look the same on both platforms.',
    `<div class="fam">${T.FONTS.map(f => `<div><div class="aa" style="font-family:${f.css}">Aa</div><b>${f.family}</b><small>${f.role}</small>${f.weights.map(([w, n, st]) => `<div class="w" style="font-family:${f.css};font-weight:${w};font-style:${st || 'normal'}"><span>${n}</span><span>${w}${st ? ' italic' : ''}</span></div>`).join('')}</div>`).join('')}</div>
    <h3>Type scale</h3>${T.TYPE.map(([n, f, sz, lh, w, tr, st, tf, use, smp]) =>
      `<div class="type-row"><div class="nm">${n}<small>${use}</small></div><div class="smp" style="font-family:var(--font-${f});font-size:${sz}px;line-height:${lh}px;font-weight:${w};letter-spacing:${tr}px;font-style:${st};text-transform:${tf}">${esc(smp)}</div><div class="spec">${T.FONTS.find(x => x.key === f).family} ${sz}/${lh} · ${W[w]}${tr ? ` · ${tr}px` : ''}${st === 'italic' ? ' · Italic' : ''}${tf === 'uppercase' ? ' · Caps' : ''}</div></div>`).join('')}
    <ul class="ds-notes"><li>Sizes are in <code>sp</code> and scale with the system text size. Layouts must reflow at 200%.</li><li>The editor source uses <code>bodyLarge</code> for every character, so the highlight layer lines up exactly with the text field. Bold is drawn with a faux-bold shadow there.</li></ul>
    <h3>Compose</h3>${codeBlock(kotlinType())}`);

  /* spacing / shape / elevation */
  h += sec('spacing', 'Spacing', 'A 4-point scale. Screen gutters are 16dp (lists) and 20 to 24dp (reading surfaces).',
    T.SPACE.map(([n, v]) => `<div class="sp-row"><code>space.${n}</code><i style="width:${v * 4}px"></i><span>${v}dp</span></div>`).join(''));
  h += sec('shape', 'Shape', 'Corner radii. iOS uses rounded rectangles; Android buttons and sheets follow Material 3 (pill buttons, 28dp sheets).',
    `<div class="rad-grid">${T.RADII.map(([n, v, u]) => `<div><i style="border-radius:${Math.min(v, 36)}px"></i><code>radius.${n} · ${v === 999 ? 'full' : v + 'dp'}</code><small>${u}</small></div>`).join('')}</div>`);
  h += sec('elevation', 'Elevation', 'Shadows are tinted warm in light mode and deepened in dark mode (via <code>--shadow</code>).',
    `<div class="elev-grid">${T.ELEV.map(([n, v, u]) => `<div style="box-shadow:${v}"><code>${n}</code><small>${u}</small></div>`).join('')}</div>`);

  /* icons */
  h += sec('icons', 'Icons', `${Object.keys(ICONS).length} custom line icons on a 24dp grid with a 1.8 stroke and round caps. Sizes are 14, 18, 22 and 24dp. Colour always comes from the content token of the surface underneath.`,
    `<div class="ic-grid">${Object.keys(ICONS).map(k => `<div>${icon(k)}<span>${k}</span></div>`).join('')}</div>
     <h3>Sizes</h3><div class="ic-states">${[['xs', '14'], ['sm', '18'], ['', '22'], ['lg', '24']].map(([c, s]) => `<div><div class="box">${icon('comment', c).replace('class="mk-i lg"', 'class="mk-i" style="width:24px;height:24px"')}</div>${s}dp</div>`).join('')}</div>
     <h3>States</h3><div class="ic-states">
       <div><div class="box" style="color:var(--ink)">${icon('edit')}</div>Default · ink</div>
       <div><div class="box" style="color:var(--accent)">${icon('edit')}</div>Tint · accent</div>
       <div><div class="box" style="color:var(--ink-muted)">${icon('edit')}</div>Inactive · muted</div>
       <div><div class="box" style="color:var(--disabled-fg)">${icon('edit')}</div>Disabled · 38%</div>
       <div><div class="box" style="background:var(--accent-container);color:var(--on-accent-container)">${icon('edit')}</div>On container</div>
       <div><div class="box" style="color:var(--danger)">${icon('trash')}</div>Destructive</div></div>`);

  /* sample notes */
  h += sec('sample', 'Sample notes', 'Added once, on first launch, so a new user sees Markdown in action. They use only in-scope syntax: headings, bold, italic, inline code, quotes, bullet, numbered and task lists, code blocks, links and comments. “Welcome to Marky” is pinned. The user can edit or delete them like any note.',
    sampleNotes().map(n => `<h3>${esc(n.title)}${n.pinned ? ' · pinned' : ''}</h3>${codeBlock(n.body, false)}`).join(''));

  /* ---------------- components ---------------- */
  h += `<div class="ds-part">Components</div>`;
  const bv = [['Filled', 'filled', 'Export'], ['Tonal', 'tonal', 'Try again'], ['Outlined', 'outlined', 'Cancel'], ['Text', 'text', 'Cancel'], ['Destructive', 'danger', 'Delete']];
  const bs = [['Enabled', ''], ['Hover / pressed', 'is-pressed'], ['Focused', 'is-focused'], ['Disabled', 'dis'], ['Loading', 'busy']];
  const btn = (v, st, l) => st === 'dis' ? `<button class="mk-btn ${v}" disabled>${l}</button>` : st === 'busy' ? `<button class="mk-btn ${v} busy"><span class="mk-spin"></span>${l}</button>` : `<button class="mk-btn ${v} ${st}">${l}</button>`;
  h += comp('c-button', 'MarkyButton', 'The main action button. Use one filled button per surface for the primary action, tonal or outlined for secondary actions, text buttons inside dialogs, and the destructive style for irreversible actions.',
`@Composable
fun MarkyButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: ButtonVariant = ButtonVariant.Filled, // Filled, Tonal, Outlined, Text, Destructive
    enabled: Boolean = true,
    loading: Boolean = false,
    leadingIcon: ImageVector? = null,
)`,
    `<div class="ds-matrix-wrap"><table class="ds-matrix"><thead><tr><th></th>${bs.map(s => `<th>${s[0]}</th>`).join('')}</tr></thead><tbody>${bv.map(([n, v, l]) => `<tr><td>${n}</td>${bs.map(s => `<td>${btn(v, s[1], l)}</td>`).join('')}</tr>`).join('')}</tbody></table></div>
     <h3>With icon</h3>${states([['Leading icon', `<button class="mk-btn filled">${icon('download')}Export</button>`], ['Tonal + icon', `<button class="mk-btn tonal">${icon('refresh')}Try again</button>`], ['Full width (sheet actions)', `<div style="display:flex;gap:10px;width:300px"><button class="mk-btn ${P === 'ios' ? 'tonal' : 'outlined'}" style="flex:1">Cancel</button><button class="mk-btn filled" style="flex:1">Export</button></div>`]])}`,
    ['Height: 44dp on iOS and 40dp on Android, with a 48dp minimum touch target. Radius: <code>radius.md</code> on iOS, full pill on Android.', 'Pressed state is a <code>currentColor</code> layer at 14% opacity (6% on hover). Focus is a 2dp accent ring offset by 2dp.', 'Disabled: <code>disabled-bg</code> container with <code>disabled-fg</code> content. Loading keeps the colour, shows a spinner and blocks input.']);

  h += comp('c-iconbutton', 'MarkyIconButton', 'Icon-only actions in top bars: back, undo, redo, export and more. On iOS the icon is accent-tinted; on Android it uses ink.',
`@Composable
fun MarkyIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    selected: Boolean = false,
)`,
    states([['Enabled', `<button class="mk-ib">${icon('undo')}</button>`], ['Pressed', `<button class="mk-ib is-pressed">${icon('undo')}</button>`], ['Focused', `<button class="mk-ib is-focused">${icon('undo')}</button>`],
      ['Selected', `<button class="mk-ib on">${icon('eye')}</button>`], ['Disabled (nothing to redo)', `<button class="mk-ib" disabled>${icon('redo')}</button>`]]),
    ['Undo is disabled when the history is empty, and redo is disabled until something has been undone.', 'Every icon button needs a <code>contentDescription</code>.']);

  h += comp('c-fab', 'NewNoteButton', 'The entry point for creating a note. Android uses a Material 3 extended FAB. iOS uses a compose icon in the bottom toolbar, which is disabled while notes are loading or have failed to load.',
`@Composable
fun NewNoteButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    expanded: Boolean = true, // Android: collapses to icon-only while scrolling
    enabled: Boolean = true,  // iOS toolbar button only
)`,
    P === 'android'
      ? states([['Extended', `<button class="mk-fab">${icon('edit')}<span>New note</span></button>`], ['Pressed', `<button class="mk-fab is-pressed">${icon('edit')}<span>New note</span></button>`], ['Collapsed', `<button class="mk-fab small">${icon('edit')}</button>`], ['Focused', `<button class="mk-fab is-focused">${icon('edit')}<span>New note</span></button>`]])
      : states([['Enabled', `<div class="mk-ios-bottom" style="width:300px;height:56px">5 notes<button class="mk-ib">${icon('compose')}</button></div>`, 'w340'], ['Disabled (loading)', `<div class="mk-ios-bottom" style="width:300px;height:56px">Loading…<button class="mk-ib" disabled>${icon('compose')}</button></div>`, 'w340']]),
    ['The FAB is hidden (not disabled) while loading or in an error state. Material guidance says not to disable FABs.']);

  h += comp('c-chip', 'FilterChip', 'Filters the notes list by All, Pinned or Comments, and shows a count for each.',
`@Composable
fun FilterChip(
    label: String,
    count: Int?,
    selected: Boolean,
    onClick: () -> Unit,
    enabled: Boolean = true,
)`,
    states([['Unselected', `<button class="mk-chip">Pinned<span class="count">1</span></button>`], ['Selected', `<button class="mk-chip on">${P === 'android' ? icon('checkmark', 'xs') : ''}All<span class="count">5</span></button>`],
      ['Pressed', `<button class="mk-chip is-pressed">Comments<span class="count">2</span></button>`], ['Focused', `<button class="mk-chip is-focused">Pinned<span class="count">1</span></button>`], ['Disabled (loading)', `<button class="mk-chip" disabled>Pinned</button>`]]),
    ['On Android, the selected chip shows a leading checkmark, per Material 3.']);

  h += comp('c-search', 'MarkySearchField', 'Opens search from the notes list. It searches titles, body text and comments. iOS uses a filled field with a Cancel button; Android uses a Material 3 search bar with an avatar.',
`@Composable
fun MarkySearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    active: Boolean,
    onActiveChange: (Boolean) -> Unit,
    enabled: Boolean = true,
    placeholder: String = "Search notes",
)`,
    states([
      ['Idle', P === 'ios' ? `<button class="mk-search">${icon('search', 'sm')}<span class="lbl">Search</span></button>` : `<button class="mk-search">${icon('search')}<span class="lbl">Search notes</span><span class="mk-avatar">${icon('user', 'sm')}</span></button>`, 'w340 pad'],
      ['Active, empty', `<label class="mk-search active">${P === 'ios' ? icon('search', 'sm') : `<span class="mk-ib">${icon('arrowBack')}</span>`}<input placeholder="Search" tabindex="-1"></label>`, 'w340 pad'],
      ['Active with query', `<label class="mk-search active">${P === 'ios' ? icon('search', 'sm') : `<span class="mk-ib">${icon('arrowBack')}</span>`}<input value="river" tabindex="-1"><span class="clr">${icon('xCircle', 'sm')}</span></label>`, 'w340 pad'],
      ['Disabled (empty library)', P === 'ios' ? `<button class="mk-search" disabled>${icon('search', 'sm')}<span class="lbl">Search</span></button>` : `<button class="mk-search" disabled>${icon('search')}<span class="lbl">Search notes</span><span class="mk-avatar">${icon('user', 'sm')}</span></button>`, 'w340 pad']]),
    ['Results highlight the match in the title and snippet using <code>comment-bg</code>.', 'Pressing Enter saves the query to Recent (up to 5).']);

  h += comp('c-field', 'MarkyTextField', 'Single-line text input, used for comments. Outlined on both platforms, with a 4dp radius on Android.',
`@Composable
fun MarkyTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    enabled: Boolean = true,
    isError: Boolean = false,
    supportingText: String? = null,
    maxLength: Int = 280,
)`,
    states([['Enabled', `<input class="mk-field" placeholder="Write a comment…" tabindex="-1" style="width:260px">`], ['Focused', `<input class="mk-field is-focused" placeholder="Write a comment…" tabindex="-1" style="width:260px">`],
      ['Filled', `<input class="mk-field" value="Foreshadow the dam upstream" tabindex="-1" style="width:260px">`], ['Disabled', `<input class="mk-field" placeholder="Write a comment…" disabled style="width:260px">`],
      ['Error', `<div style="width:260px"><input class="mk-field err" value="${'x'.repeat(30)}" tabindex="-1" style="width:100%"><div class="mk-help err">280 characters max</div></div>`]]));

  h += comp('c-switch', 'MarkySwitch', 'An on/off setting. Used for “Include comments” in Export, which is on by default.',
`@Composable
fun MarkySwitch(checked: Boolean, onCheckedChange: (Boolean) -> Unit, enabled: Boolean = true)`,
    states([['On', '<span class="mk-switch on"></span>'], ['Off', '<span class="mk-switch"></span>'], ['Disabled on', '<span class="mk-switch on dis"></span>'], ['Disabled off', '<span class="mk-switch dis"></span>'], ['Focused', '<span class="mk-switch on is-focused"></span>']]),
    ['The switch is disabled when the note has no comments, and the helper text explains why.']);

  h += comp('c-radio', 'RadioOption', 'A list option with an icon, a title and a description, used to pick the export format.',
`@Composable
fun RadioOption(
    title: String,
    description: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    enabled: Boolean = true,
)`,
    states([['Selected', `<button class="mk-opt" style="width:300px"><span class="ico">${icon('file', 'sm')}</span><span class="tx"><b>Markdown</b><small>Plain .md file</small></span><span class="mk-radio on"></span></button>`],
      ['Unselected', `<button class="mk-opt" style="width:300px"><span class="ico">${icon('download', 'sm')}</span><span class="tx"><b>PDF</b><small>Styled like Preview</small></span><span class="mk-radio"></span></button>`],
      ['Pressed', `<button class="mk-opt is-pressed" style="width:300px"><span class="ico">${icon('globe', 'sm')}</span><span class="tx"><b>HTML</b><small>Web page</small></span><span class="mk-radio"></span></button>`],
      ['Disabled (exporting)', `<button class="mk-opt" disabled style="width:300px"><span class="ico">${icon('file', 'sm')}</span><span class="tx"><b>Markdown</b><small>Plain .md file</small></span><span class="mk-radio on dis"></span></button>`]]));

  h += comp('c-check', 'TaskCheckbox', 'A checklist item in Preview and Split. Tapping it toggles <code>[ ]</code> and <code>[x]</code> in the source.',
`@Composable
fun TaskCheckbox(checked: Boolean, onCheckedChange: (Boolean) -> Unit, enabled: Boolean = true)`,
    states([['Unchecked', '<span class="mk-check"></span>'], ['Checked', `<span class="mk-check on">${icon('checkmark', 'xs')}</span>`], ['Disabled', '<button class="mk-check" disabled></button>'], ['Disabled checked', `<button class="mk-check on" disabled>${icon('checkmark', 'xs')}</button>`],
      ['In a list', `<div class="mk-pv" style="padding:0;width:240px"><ul style="margin:0"><li class="task done"><span class="mk-check on">${icon('checkmark', 'xs')}</span><span>Introduce the ferryman</span></li><li class="task"><span class="mk-check"></span><span>Flashback to the flood</span></li></ul></div>`]]));

  const segH = (on, dis) => `<div class="mk-seg" style="width:300px;margin:0">${[['edit', 'Edit'], ['split', 'Split'], ['preview', 'Preview']].map(([k, l]) => `<button class="${on === k ? 'on' : ''}" ${dis && k !== 'edit' ? 'disabled' : ''}>${P === 'android' && on === k ? icon('checkmark', 'xs') : ''}${l}</button>`).join('')}</div>`;
  h += comp('c-seg', 'ModeSegmentedControl', 'Switches the editor between Edit (highlighted source), Split (source on top, live preview below) and Preview (read-only rendering).',
`enum class EditorMode { Edit, Split, Preview }

@Composable
fun ModeSegmentedControl(
    mode: EditorMode,
    onModeChange: (EditorMode) -> Unit,
    previewEnabled: Boolean, // false while the note is empty
)`,
    states([['Edit selected', segH('edit')], ['Split selected', segH('split')], ['Preview selected', segH('preview')], ['Split & Preview disabled (empty note)', segH('edit', true)]]),
    ['iOS: <code>UISegmentedControl</code> look on <code>surface-2</code>. Android: Material 3 segmented button with a checkmark.']);

  const segG = (sel) => `<div class="mk-seg" style="width:300px;margin:0">${[['small', 'Small'], ['default', 'Default'], ['large', 'Large']].map(([k, l]) => `<button class="${sel === k ? 'on' : ''}">${P === 'android' && sel === k ? icon('checkmark', 'xs') : ''}${l}</button>`).join('')}</div>`;
  h += comp('c-segc', 'MarkySegmentedControl', 'The generic single-choice segmented control behind <code>ModeSegmentedControl</code>. Used for Settings › Text size. Same iOS and Android looks as the mode switch.',
`@Composable
fun MarkySegmentedControl(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    isEnabled: (Int) -> Boolean = { true },
)`,
    states([['Text size: Default', segG('default')], ['Text size: Large', segG('large')]]));

  /* editor parts */
  const tt = (txt, cls = '', st = '') => `<div class="ds-stage w340 pad" style="background:var(--paper)"><div class="mk-title ${cls}" style="height:auto;${st}">${txt}</div></div>`;
  h += comp('c-title', 'NoteTitleField', 'The note’s title, edited in place between the top bar and the Edit/Preview switch, in both modes. No border or underline: it reads like the page heading. Empty titles show <b>Untitled</b>. Return moves the cursor into the text. While the title has focus the keyboard shows without the format toolbar, since Markdown doesn’t apply to titles.',
`@Composable
fun NoteTitleField(
    title: String,
    onTitleChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    onNext: () -> Unit = {},   // Return / Next: focus the body
) // BasicTextField, headlineMedium, placeholder "Untitled", ImeAction.Next, max 200 chars`,
    states([['Filled', tt('Book outline'), 'flush'], ['Focused (caret)', tt('Book outline<span class="mk-caret"></span>'), 'flush'], ['Empty: Untitled placeholder', tt('Untitled', '', 'color:var(--ink-muted)'), 'flush'],
      ['Long title wraps', tt('Meeting notes: beta launch sync with design and engineering'), 'flush']]),
    ['Imported notes start with the file name (without <code>.md</code>) as their title. Export names the file after the title.', 'Titles are searched, and title matches rank above text matches.']);


  const fbs = [['Default', '<button class="mk-fb">B</button>'], ['Active (cursor in bold)', '<button class="mk-fb on">B</button>'], ['Pressed', '<button class="mk-fb is-pressed">B</button>'], ['Focused', '<button class="mk-fb is-focused">B</button>'], ['Disabled (in code block)', '<button class="mk-fb" disabled>B</button>'],
    ['Heading: paragraph', '<button class="mk-fb hd">H<sub>¶</sub></button>'], ['Heading: H2 active', '<button class="mk-fb hd on">H<sub>2</sub></button>'], ['Icon button', `<button class="mk-fb">${icon('comment')}</button>`], ['Icon active', `<button class="mk-fb on">${icon('list')}</button>`], ['Icon disabled', `<button class="mk-fb" disabled>${icon('link')}</button>`]];
  h += comp('c-fb', 'FormatButton', 'One button in the format toolbar. It acts as a toggle: <b>Active</b> means the cursor or selection is already inside that format, and tapping again removes it.',
`@Composable
fun FormatButton(
    format: MarkdownFormat,   // Bold, Italic, Strike, Comment, Link, Code, Bullets, Checklist, Numbered, Quote
    active: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
)`,
    states(fbs.map(([l, b]) => [l, `<div class="mk-tb" style="width:auto;box-shadow:none;border:0;background:transparent;height:auto">${b}</div>`])),
    ['Touch target: 36×38dp inside a 48dp toolbar. Use <code>Modifier.toggleable</code> so screen readers announce the state.']);

  const tbN = at('ed-typing'), tbC = at('ed-code');
  h += comp('c-toolbar', 'FormatToolbar', 'A floating toolbar that sits above the keyboard whenever the editor has focus. The middle section scrolls sideways; ⋯ is pinned on the right and opens the full Format sheet.',
`@Composable
fun FormatToolbar(
    state: FormatState,       // derived from the selection: heading level, bold, inCodeBlock, ...
    onFormat: (MarkdownFormat) -> Unit,
    onHeadingClick: () -> Unit,
    onMoreClick: () -> Unit,
    modifier: Modifier = Modifier.imePadding(),
)`,
    states([['Cursor inside **bold**', tbN.toolbar(), 'w340 pad'], ['Cursor in a code block: text tools disabled', tbC.toolbar(), 'w340 pad']]),
    ['Order: Heading · Bold · Italic · Strike | Comment · Link · Code | Bullets · Checklist · Numbered · Quote | ⋯', 'Keyboard shortcuts with a hardware keyboard: <code>⌘/Ctrl+B</code>, <code>⌘/Ctrl+I</code>, <code>⌘/Ctrl+Z</code>.']);

  const cellD = (g, l, cls = '', dis = false) => `<div class="mk-grid" style="width:76px;grid-template-columns:1fr"><button class="mk-cell ${cls}" ${dis ? 'disabled' : ''}><span class="g">${g}</span>${l}</button></div>`;
  h += comp('c-cell', 'FormatCell', 'One cell in the Format sheet (⋯ in the toolbar): a glyph or icon over a label, in a four-column grid grouped as <b>Text</b> and <b>Blocks</b>. Active cells use <code>accent-container</code>; inside a code block every cell except Code and Code block is disabled (Code block shows as active, and tapping it removes the block).',
`@Composable
fun FormatCell(
    label: String,
    active: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    glyph: @Composable () -> Unit,
)

@Composable
fun FormatSheet(
    state: FormatState,
    onFormat: (MarkdownFormat) -> Unit,  // includes CodeBlock
    onHeading: (level: Int) -> Unit,     // 1–3; tapping the active level returns to paragraph
    onDismiss: () -> Unit,
)`,
    states([['Default', cellD('B', 'Bold')], ['Active', cellD('<span class="serif">H2</span>', 'Heading 2', 'on')], ['Pressed', cellD(icon('quote', 'sm'), 'Quote', 'is-pressed')],
      ['Disabled (in code block)', cellD(icon('link', 'sm'), 'Link', '', true)], ['Grid', at('ov-format').formatSheet().replace('class="mk-sheet"', 'class="mk-sheet" style="position:static;animation:none;box-shadow:none"'), 'w340']]),
    ['Text: H1 · H2 · H3 · Bold / Italic · Code · Link · Comment. Blocks: Bullets · Numbered · Checklist · Quote / Code block.', 'Out of scope and not in the sheet: strikethrough, tables, dividers, images.']);

  h += comp('c-heading', 'HeadingPicker', 'A popover anchored to the H button. Each option is shown in its real size, with its markdown mark and a check on the current level.',
`@Composable
fun HeadingPicker(current: Int /* 0 = paragraph */, onSelect: (Int) -> Unit, onDismiss: () -> Unit)`,
    states([['Current level: H2', at('ov-heading').headingPop()], ['Paragraph', (() => { const m = at('ov-heading'); m.s.sel = [0, 0]; m.s.sel = [m.note.body.indexOf('The river'), m.note.body.indexOf('The river')]; return m.headingPop(); })()]]));

  h += comp('c-composer', 'CommentComposer', 'A card above the keyboard that adds a comment to the selected text. Comments are stored as <code>&lt;!-- … --&gt;</code> in the markdown and <b>included in exports by default</b>.',
`@Composable
fun CommentComposer(
    quote: String?,           // selected text, null = comment at cursor
    text: String,
    onTextChange: (String) -> Unit,
    onAdd: () -> Unit,        // enabled only when text.isNotBlank()
    onCancel: () -> Unit,
)`,
    states([['Empty: Add disabled', at('ov-comment-empty').composer()], ['Filled: Add enabled', at('ov-comment').composer()]]));

  const srcM = at('ed-idle');
  h += comp('c-source', 'MarkdownSource', 'The Edit surface: a plain text field over a highlighted copy of the text. Markdown marks are shown in the <code>syntax</code> colour, comments are highlighted, and links are tinted.',
`@Composable
fun MarkdownSource(
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    modifier: Modifier = Modifier,
) // BasicTextField + VisualTransformation(MarkdownHighlighter)`,
    `<div class="ds-stage w340" style="height:330px"><div class="mk-scroll" style="height:100%"><div class="mk-src" style="padding-top:12px"><pre class="mk-hl">${srcM.constructor === Marky ? window.MarkyApp.hl(srcM.note.body) : ''}</pre></div></div></div>`);

  h += comp('c-preview', 'MarkdownPreview', 'The rendered view, used in Split and Preview. It supports headings, emphasis, strikethrough, links, quotes, bullet, numbered and task lists, code, tables, dividers, images and comments.',
`@Composable
fun MarkdownPreview(
    markdown: String,
    onToggleTask: (line: Int) -> Unit,
    onLinkClick: (String) -> Unit,
)`,
    `<div style="display:flex;gap:16px;flex-wrap:wrap"><div class="ds-stage w340" style="height:440px"><div class="mk-scroll" style="height:100%"><div class="mk-pv" style="padding-top:12px">${window.MarkyApp.md(srcM.note.body)}</div></div></div>
     <div class="ds-stage w340" style="height:440px"><div class="mk-scroll" style="height:100%"><div class="mk-pv" style="padding-top:12px">${window.MarkyApp.md(R.s.notes[1].body + '\n\n```\n./gradlew build\n```\n\n---\n\n![River map](map.png)')}</div></div></div></div>`);

  h += comp('c-note', 'CommentNote', 'How a comment appears in Preview and exported PDF or HTML: a numbered marker in the text, with the note below the paragraph.',
`@Composable
fun CommentMarker(number: Int)

@Composable
fun CommentNote(number: Int, text: String)`,
    states([['Marker', '<span class="mk-pv" style="padding:0">nobody could say why.<sup class="pv-ref">1</sup></span>'], ['Note', `<div class="mk-pv" style="padding:0;width:280px"><div class="pv-note" style="margin:0">${icon('comment', 'sm')}<div><b>1</b>Foreshadow the dam upstream here?</div></div></div>`],
      ['Source (Edit)', '<pre class="mk-hl" style="margin:0">why. <span class="h-c"><span class="h-cs">&lt;!--</span> dam upstream? <span class="h-cs">--&gt;</span></span></pre>']]));

  h += comp('c-status', 'EditorStatusLine', 'The editor footer, shown when the keyboard is hidden. It shows the word count, comment count and save state.',
`enum class SaveState { Saved, Saving, SavedOffline, Failed }

@Composable
fun EditorStatusLine(words: Int, comments: Int, saveState: SaveState, onRetry: () -> Unit)`,
    states(['saved', 'saving', 'offline', 'error'].map(st => [{ saved: 'Saved', saving: 'Saving…', offline: 'Offline: saved on device', error: 'Failed, with Retry' }[st],
      `<div class="mk-status"><span>1,204 words</span><span class="cmc">${icon('comment', 'xs')}2 comments</span>${R.saveInd(st)}</div>`, 'w340'])));

  /* lists & nav */
  const libHtml = new Marky(null, { platform: P, static: true }).library();
  const topLib = P === 'ios' ? `<div style="padding-top:8px">${libHtml.match(/<div class="mk-large-row">[\s\S]*?<\/span><\/div>/)[0]}</div>`
    : `<div style="padding:4px 0">${libHtml.match(/<div class="mk-search mk-search-bar">[\s\S]*?<\/button><\/div>/)[0]}</div>`;
  const setM = at('set-default'); const topSet = setM.settingsView().match(/<div class="mk-etop mk-dtop">[\s\S]*?<\/h2><\/div>/)[0];
  h += comp('c-topbar', 'MarkyTopBar', 'Top bars. The notes list uses an iOS large title or an Android search bar, each with Import (.md) and Settings icon buttons. The editor bar has back, undo, redo, export and more. Settings uses a plain back + title bar.',
`@Composable
fun LibraryTopBar(
    onSearchClick: () -> Unit,
    onImportClick: () -> Unit,     // opens the platform picker for one .md file
    onSettingsClick: () -> Unit,
    searchEnabled: Boolean = true,
    importEnabled: Boolean = true, // false while loading or on a load error
)

@Composable
fun DetailTopBar(title: String, onBack: () -> Unit)   // Settings

@Composable
fun EditorTopBar(
    canUndo: Boolean,
    canRedo: Boolean,
    onBack: () -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onExport: () -> Unit,
    onMore: () -> Unit,
)`,
    states([['Library: import + settings', topLib, 'w340'], ['Settings (DetailTopBar)', topSet, 'w340'], ['Editor: undo available', at('ed-typing').etop(), 'w340'], ['Editor: nothing to undo or redo', at('ed-idle').etop(), 'w340']]));

  const rowN = R.s.notes;
  h += comp('c-row', 'NoteListItem', 'One note in the list: serif title, one-line snippet, date, word count and comment count. Swipe left for Pin and Delete.',
`@Composable
fun NoteListItem(
    note: NoteUi,             // title, snippet, updatedLabel, words, comments, pinned
    highlight: String? = null,
    onClick: () -> Unit,
    onPin: () -> Unit,
    onDelete: () -> Unit,
)`,
    states([['Default', R.row(rowN[2]), 'w340'], ['Pinned with comments', R.row(rowN[0]), 'w340'], ['Pressed', R.row(rowN[3]).replace('class="mk-row"', 'class="mk-row is-pressed"'), 'w340'],
      ['Search match', R.row(rowN[0], 'river'), 'w340'], ['Swiped: actions revealed', `<div class="mk-swipe"><div class="acts"><span class="p">${icon('pin', 'sm')}Pin</span><span class="d">${icon('trash', 'sm')}Delete</span></div>${R.row(rowN[1])}</div>`, 'w340'],
      ['Loading skeleton', R.skeleton().replace(/(<div class="mk-skel">[\s\S]*?<\/div><\/div>)[\s\S]*/, '$1</div>'), 'w340']]));

  h += comp('c-section', 'SectionHeader', 'Groups notes by Pinned, Today, Yesterday, Previous 7 days and Earlier. Also used for Recent searches, where it can carry an action.',
`@Composable
fun SectionHeader(title: String, action: (@Composable () -> Unit)? = null)`,
    states([['Plain', '<div class="mk-sec" style="width:300px">This week</div>', 'w340'], ['With action', '<div class="mk-sec" style="width:300px">Recent<button class="mk-link sm">Clear</button></div>', 'w340'], ['Action disabled', '<div class="mk-sec" style="width:300px">Recent<button class="mk-link sm" disabled>Clear</button></div>', 'w340']]));

  /* overlays */
  h += comp('c-sheet', 'MarkyBottomSheet', 'Modal sheets: <b>Format</b> (every markdown element) and <b>Export</b> (choose a format, include comments).',
`@Composable
fun MarkyBottomSheet(
    title: String,
    onDismiss: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
)`,
    `<div style="display:flex;gap:16px;flex-wrap:wrap;align-items:flex-start">${[['Format', at('ov-format').formatSheet()], ['Format: inside a code block', at('ed-code').formatSheet()], ['Export: comments included (default)', at('ov-export').exportSheet()],
      ['Export: PDF, comments off', at('ov-export-off').exportSheet()], ['Export: note without comments', at('ov-export-none').exportSheet()], ['Export: in progress', at('ov-export-busy').exportSheet()]].map(([l, x]) =>
      `<div class="ds-state"><div class="ds-stage w340" style="background:var(--scrim)">${x}</div><span>${l}</span></div>`).join('')}</div>`,
    ['Export defaults to <b>Include comments: on</b>. Markdown keeps them as <code>&lt;!-- --&gt;</code>; PDF and HTML show numbered margin notes.']);

  h += comp('c-menu', 'MarkyMenu', 'Overflow menu in the editor. On iOS the icons sit on the right with a thick group separator; on Android it is a Material 3 dropdown.',
`@Composable
fun MarkyMenu(expanded: Boolean, onDismiss: () -> Unit, items: List<MenuItem>)`,
    states([['Note actions', at('ov-more').moreMenu()], ['Item pressed', at('ov-more').moreMenu().replace('class="mk-mi" data-act="export-open"', 'class="mk-mi is-pressed" data-act="export-open"')]]));

  h += comp('c-dialog', 'ConfirmDialog', 'Confirms destructive actions. iOS uses an alert; Android uses a Material 3 dialog with an icon.',
`@Composable
fun ConfirmDialog(
    title: String,
    message: String,
    confirmLabel: String,
    destructive: Boolean,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
)`,
    states([['Delete note', at('ov-delete').deleteDialog(), 'dark-bg']]));

  const sn = (o) => { const m = new Marky(null, { platform: P, static: true }); m.s.snack = o; return m.snackbar(); };
  h += comp('c-snack', 'MarkySnackbar', 'Short, temporary feedback that dismisses itself after about 3.5 seconds, or 6.5 seconds if it has an action.',
`@Composable
fun MarkySnackbar(message: String, kind: SnackKind = SnackKind.Info, actionLabel: String? = null, onAction: () -> Unit = {})`,
    states([['Info', sn({ text: 'Empty note discarded' })], ['Success', sn({ text: 'Exported “book-outline.md” · 2 comments included', kind: 'ok' })], ['With action', sn({ text: 'Note deleted', label: 'Undo' })], ['Error with retry', sn({ text: 'Export failed. Try again.', label: 'Retry', kind: 'err' })],
      ['Import failed: unreadable', sn(IMPORT_ERR.read('trip-ideas.md'))], ['Import failed: not a .md file', sn(IMPORT_ERR.type())]]),
    ['Import errors have no action: the user picks another file with the import button. A successful import shows no snackbar; the note appears at the top of the unpinned notes.']);

  h += comp('c-banner', 'OfflineBanner', 'Shown at the top of the notes list while the device is offline. Editing keeps working, and the status line shows “Saved on device”.',
`@Composable
fun OfflineBanner(modifier: Modifier = Modifier)`,
    states([['Offline', `<div class="mk-banner" style="margin:0;width:300px">${icon('cloudOff', 'sm')}<span>You’re offline. Notes are saved on this device and sync when you reconnect.</span></div>`]]));

  h += comp('c-empty', 'EmptyState', 'A full-area message with an illustration, a title, a short explanation and at most one action.',
`@Composable
fun EmptyState(
    icon: ImageVector,
    title: String,
    message: String,
    action: (@Composable () -> Unit)? = null,
    isError: Boolean = false,
)`,
    states([['No notes', R.emptyState('notebook', 'No notes yet', 'Write your first note. You don’t need to know markdown.', `<button class="mk-btn filled">${icon('edit', 'sm')}New note</button>`), 'w340'],
      ['No search results', R.emptyState('search', 'No results for “zebra”', 'Check the spelling, or create a new note with this title.', `<button class="mk-btn tonal">${icon('edit', 'sm')}New note “zebra”</button>`), 'w340'],
      ['Load error', R.emptyState('alert', 'Couldn’t load your notes', 'Something went wrong while reading notes from storage.', `<button class="mk-btn tonal">${icon('refresh', 'sm')}Try again</button>`, true), 'w340'],
      ['Filter: nothing pinned', R.emptyState('pin', 'No pinned notes', 'Pin a note from its ⋯ menu to keep it at the top.', '', false, true), 'w340']]));

  $('#ds').innerHTML = h;
  $$('#ds [data-copy]').forEach(b => b.addEventListener('click', () => {
    const txt = b.parentElement.textContent.replace(/^Copy/, '');
    try { navigator.clipboard.writeText(txt).then(() => { b.textContent = 'Copied'; setTimeout(() => (b.textContent = 'Copy'), 1400); }); } catch (e) {}
  }));
  // demo elements are illustrations; keep them out of the tab order
  $$('#ds .ds-demo button, #ds .ds-demo input').forEach(el => el.setAttribute('tabindex', '-1'));
  dsBuilt = true;
}

/* ------------------------------------------------------------------ shell */
function setTab(t) {
  tab = t; store.set('marky-tab', t);
  if (location.hash !== '#' + t && ['proto', 'screens', 'ds'].includes(t)) history.replaceState(null, '', '#' + t);
  $$('.tabs [data-tab]').forEach(b => b.setAttribute('aria-selected', String(b.dataset.tab === t)));
  $$('.tab-panel').forEach(p => (p.hidden = p.id !== 'tab-' + t));
  if (t === 'screens' && !galleryBuilt) buildGallery();
  if (t === 'ds' && !dsBuilt) buildDS();
}
function setPlatform(p) {
  platform = p; store.set('marky-platform', p);
  $$('#platSeg button').forEach(b => b.classList.toggle('on', b.dataset.plat === p));
  proto.setPlatform(p);
  galleryBuilt = false; dsBuilt = false;
  if (tab === 'screens') buildGallery();
  if (tab === 'ds') { const y = window.scrollY; buildDS(); window.scrollTo(0, y); }
}
function setTheme(t) {
  document.documentElement.dataset.theme = t; store.set('marky-theme', t);
  $$('#themeSeg button').forEach(b => b.classList.toggle('on', b.dataset.themeSet === t));
  syncPanel(proto);
}

$$('.tabs [data-tab]').forEach(b => b.addEventListener('click', () => setTab(b.dataset.tab)));
$$('#platSeg button').forEach(b => b.addEventListener('click', () => setPlatform(b.dataset.plat)));
$$('#themeSeg button').forEach(b => b.addEventListener('click', () => setTheme(b.dataset.themeSet)));
document.addEventListener('click', e => {
  const a = e.target.closest('.ds-nav a, a[href^="#c-"], a[href="#overview"]');
  if (a && a.getAttribute('href').startsWith('#') && !['#proto', '#screens', '#ds'].includes(a.getAttribute('href'))) {
    e.preventDefault(); const el = document.getElementById(a.getAttribute('href').slice(1)); if (el) el.scrollIntoView({ behavior: 'smooth', block: 'start' });
  }
});
window.addEventListener('hashchange', () => { const h = location.hash.slice(1); if (['proto', 'screens', 'ds'].includes(h)) setTab(h); });

buildPanel();
$$('#platSeg button').forEach(b => b.classList.toggle('on', b.dataset.plat === platform));
$$('#themeSeg button').forEach(b => b.classList.toggle('on', b.dataset.themeSet === document.documentElement.dataset.theme));
setTab(tab);
syncPanel(proto);
})();
