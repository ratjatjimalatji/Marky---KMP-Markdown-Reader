/* Marky prototype engine: renders the iOS / Android app from a state object.
   Used by the interactive prototype, the Screens gallery (static presets) and the design system. */
(function () {
'use strict';

/* ------------------------------------------------------------------ icons */
const ICONS = {
  search: '<circle cx="11" cy="11" r="7"/><path d="m20 20-3.5-3.5"/>',
  compose: '<path d="M11 4H6a2 2 0 0 0-2 2v12a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2v-5"/><path d="M17.6 3.4a2 2 0 0 1 2.9 2.9L12 14.8l-3.6.8.8-3.6z"/>',
  edit: '<path d="M4 20h4L19 9l-4-4L4 16z"/><path d="m13.5 6.5 4 4"/>',
  back: '<path d="M15 5l-7 7 7 7"/>',
  arrowBack: '<path d="M20 12H5M11 6l-6 6 6 6"/>',
  more: '<circle cx="12" cy="5" r="1.2" fill="currentColor"/><circle cx="12" cy="12" r="1.2" fill="currentColor"/><circle cx="12" cy="19" r="1.2" fill="currentColor"/>',
  moreH: '<circle cx="5" cy="12" r="1.2" fill="currentColor"/><circle cx="12" cy="12" r="1.2" fill="currentColor"/><circle cx="19" cy="12" r="1.2" fill="currentColor"/>',
  moreCircle: '<circle cx="12" cy="12" r="9"/><circle cx="8" cy="12" r=".8" fill="currentColor"/><circle cx="12" cy="12" r=".8" fill="currentColor"/><circle cx="16" cy="12" r=".8" fill="currentColor"/>',
  share: '<path d="M12 3v12M7.5 7.5 12 3l4.5 4.5"/><path d="M8 11H6a1 1 0 0 0-1 1v8a1 1 0 0 0 1 1h12a1 1 0 0 0 1-1v-8a1 1 0 0 0-1-1h-2"/>',
  undo: '<path d="M9 14 4 9l5-5"/><path d="M4 9h11a5 5 0 0 1 0 10h-3"/>',
  redo: '<path d="m15 14 5-5-5-5"/><path d="M20 9H9a5 5 0 0 0 0 10h3"/>',
  comment: '<path d="M5 4h14a1 1 0 0 1 1 1v10a1 1 0 0 1-1 1h-9l-5 4v-4a1 1 0 0 1-1-1V5a1 1 0 0 1 1-1z"/>',
  link: '<path d="M10 14a4 4 0 0 0 5.7 0l3-3a4 4 0 0 0-5.7-5.7l-1 1"/><path d="M14 10a4 4 0 0 0-5.7 0l-3 3a4 4 0 0 0 5.7 5.7l1-1"/>',
  list: '<path d="M9 6h11M9 12h11M9 18h11"/><circle cx="4.5" cy="6" r="1" fill="currentColor"/><circle cx="4.5" cy="12" r="1" fill="currentColor"/><circle cx="4.5" cy="18" r="1" fill="currentColor"/>',
  olist: '<path d="M10 6h10M10 12h10M10 18h10"/><path d="M4 4.5h1.5V9M4 9h3M4 14h3l-3 4h3" stroke-width="1.4"/>',
  task: '<rect x="3.5" y="3.5" width="17" height="17" rx="4"/><path d="m8 12 3 3 5-6"/>',
  quote: '<path d="M5 18v-5a6 6 0 0 1 4-6M5 13h4v5H5zM14 18v-5a6 6 0 0 1 4-6M14 13h4v5h-4z"/>',
  code: '<path d="m8 7-5 5 5 5M16 7l5 5-5 5"/>',
  codeBlock: '<rect x="3" y="4" width="18" height="16" rx="3"/><path d="m10 10-2 2 2 2M14 10l2 2-2 2"/>',
  image: '<rect x="3" y="5" width="18" height="14" rx="2"/><circle cx="9" cy="10" r="1.5"/><path d="m21 16-5-5-9 8"/>',
  table: '<rect x="3" y="5" width="18" height="14" rx="2"/><path d="M3 10h18M3 15h18M10 5v14"/>',
  hr: '<path d="M3 12h18"/><path d="M8 7h8M8 17h8" opacity=".35"/>',
  pin: '<path d="M15 3 21 9l-3 1-3.5 3.5L14 18l-2 2-8-8 2-2 4.5-.5L14 6z"/><path d="M8 16l-4 4"/>',
  trash: '<path d="M4 7h16M10 11v6M14 11v6M6 7l1 13h10l1-13M9 7V4h6v3"/>',
  x: '<path d="M6 6l12 12M18 6 6 18"/>',
  xCircle: '<circle cx="12" cy="12" r="9" fill="currentColor" stroke="none" opacity=".3"/><path d="m9.2 9.2 5.6 5.6M14.8 9.2l-5.6 5.6"/>',
  clock: '<circle cx="12" cy="12" r="9"/><path d="M12 7v5l3 2"/>',
  cloud: '<path d="M7 18a4.5 4.5 0 0 1-.6-9A6 6 0 0 1 18 9.5a4.3 4.3 0 0 1-.5 8.5z"/>',
  cloudOff: '<path d="M3 3l18 18"/><path d="M8.5 6.6A6 6 0 0 1 18 9.5a4.3 4.3 0 0 1 2 7.4M17 18H7a4.5 4.5 0 0 1-1.6-8.7"/>',
  alert: '<path d="M12 3.5 2.5 20h19z"/><path d="M12 10v4.5M12 17.2v.3"/>',
  checkmark: '<path d="m5 12.5 4.5 4.5L19 7"/>',
  download: '<path d="M12 4v11M7 10l5 5 5-5M5 20h14"/>',
  file: '<path d="M14 3H6.5a1 1 0 0 0-1 1v16a1 1 0 0 0 1 1h11a1 1 0 0 0 1-1V7.5z"/><path d="M14 3v4.5h4.5M9 13h6M9 17h4"/>',
  globe: '<circle cx="12" cy="12" r="9"/><path d="M3 12h18M12 3c3 3.2 3 14.8 0 18M12 3c-3 3.2-3 14.8 0 18"/>',
  refresh: '<path d="M20 11a8 8 0 1 0-2.3 5.7"/><path d="M20 4v7h-7"/>',
  user: '<circle cx="12" cy="8" r="4"/><path d="M4 21c1-4 4-6 8-6s7 2 8 6"/>',
  notebook: '<rect x="5" y="3" width="14" height="18" rx="2"/><path d="M9 3v18M12.5 8h3M12.5 12h3"/>',
  eye: '<path d="M2 12s3.6-7 10-7 10 7 10 7-3.6 7-10 7S2 12 2 12z"/><circle cx="12" cy="12" r="3"/>',
  split: '<rect x="4" y="3" width="16" height="18" rx="2"/><path d="M4 12h16"/>',
  sun: '<circle cx="12" cy="12" r="4"/><path d="M12 2v2M12 20v2M4.9 4.9l1.4 1.4M17.7 17.7l1.4 1.4M2 12h2M20 12h2M4.9 19.1l1.4-1.4M17.7 6.3l1.4-1.4"/>',
  moon: '<path d="M20 14.5A8 8 0 0 1 9.5 4a8 8 0 1 0 10.5 10.5z"/>',
  import: '<path d="M12 4v10M8 10l4 4 4-4"/><path d="M4 15v3a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2v-3"/>',
  settings: '<path d="M4 7h9M17 7h3M4 17h3M11 17h9"/><circle cx="15" cy="7" r="2"/><circle cx="9" cy="17" r="2"/>',
  contrast: '<circle cx="12" cy="12" r="9"/><path d="M12 3a9 9 0 0 1 0 18z" fill="currentColor"/>',
};
const icon = (n, c = '') => `<svg class="mk-i ${c}" viewBox="0 0 24 24" aria-hidden="true">${ICONS[n] || ''}</svg>`;
const SB = {
  signal: '<svg viewBox="0 0 18 12" style="width:17px"><rect x="0" y="8" width="3" height="4" rx=".7"/><rect x="5" y="5.5" width="3" height="6.5" rx=".7"/><rect x="10" y="3" width="3" height="9" rx=".7"/><rect x="15" y="0" width="3" height="12" rx=".7"/></svg>',
  wifi: '<svg viewBox="0 0 16 12" style="width:15px"><path d="M8 11.5 5.6 9a3.4 3.4 0 0 1 4.8 0z"/><path d="M3.5 6.9a6.4 6.4 0 0 1 9 0l-1.4 1.4a4.4 4.4 0 0 0-6.2 0z"/><path d="M1.3 4.7a9.5 9.5 0 0 1 13.4 0l-1.4 1.4a7.5 7.5 0 0 0-10.6 0z"/></svg>',
  batt: '<svg viewBox="0 0 27 13" style="width:25px"><rect x=".5" y=".5" width="23" height="12" rx="3.5" fill="none" stroke="currentColor" opacity=".4"/><rect x="2" y="2" width="17" height="9" rx="2"/><path d="M25 4.5v4c.8-.3 1.5-1 1.5-2s-.7-1.7-1.5-2z" opacity=".4"/></svg>',
};

/* ------------------------------------------------------------------ text helpers */
const esc = s => String(s).replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;').replace(/"/g, '&quot;');
const plain = src => src
  .replace(/<!--[\s\S]*?-->/g, '')
  .replace(/```[^\n]*\n?/g, '')
  .replace(/!\[([^\]]*)\]\([^)]*\)/g, '$1')
  .replace(/\[([^\]]*)\]\([^)]*\)/g, '$1')
  .replace(/^#{1,6}\s*/gm, '')
  .replace(/^\s*([-*+]\s(\[[ xX]\]\s)?|\d+\.\s|>\s?)/gm, '')
  .replace(/^\|?\s*:?-{2,}.*$/gm, '')
  .replace(/[*_~`|]/g, '')
  .replace(/^-{3,}$/gm, '');
const words = src => { const m = plain(src).match(/[\p{L}\p{N}’']+/gu); return m ? m.length : 0; };
const ccount = src => (src.match(/<!--[\s\S]*?-->/g) || []).length;
const titleOf = src => { const l = src.split('\n').find(x => x.trim()); const t = l ? plain(l).trim() : ''; return t || 'Untitled'; };
const slugOf = src => titleOf(src).toLowerCase().replace(/[^\p{L}\p{N}]+/gu, '-').replace(/^-|-$/g, '') || 'untitled';
/* Notes have a separate, editable title (spec: in-place title; import title = file name). */
const noteTitle = n => ((n && n.title) || '').trim() || 'Untitled';
const noteSlug = n => noteTitle(n).toLowerCase().replace(/[^\p{L}\p{N}]+/gu, '-').replace(/^-|-$/g, '') || 'untitled';
const SIZES = { small: 14, default: 16, large: 18 };   // editor + preview body size (px) per Settings › Text size
const IMPORT_ERR = {
  type: () => ({ text: 'Only .md files can be imported.', kind: 'err' }),
  read: name => ({ text: `Couldn’t import “${name}”. The file couldn’t be read.`, kind: 'err' }),
};
const markQ = (text, q) => {
  if (!q) return esc(text);
  const i = text.toLowerCase().indexOf(q.toLowerCase());
  if (i < 0) return esc(text);
  return esc(text.slice(0, i)) + '<mark>' + esc(text.slice(i, i + q.length)) + '</mark>' + esc(text.slice(i + q.length));
};
const snippetOf = (src, q) => {
  const rest = plain(src).replace(/\s+/g, ' ').trim();
  if (q) {
    const all = plain(src).replace(/\s+/g, ' ');
    const k = all.toLowerCase().indexOf(q.toLowerCase());
    if (k >= 0) { const s0 = Math.max(0, k - 22); return (s0 > 0 ? '…' : '') + markQ(all.slice(s0, k + q.length + 80), q); }
  }
  return rest ? esc(rest) : '<i>No additional text</i>';
};
const DAY = 864e5;
const sod = t => { const d = new Date(t); d.setHours(0, 0, 0, 0); return d.getTime(); };
const daysAgo = t => Math.round((sod(Date.now()) - sod(t)) / DAY);
const dateLabel = t => { const d = daysAgo(t), dt = new Date(t);
  if (d <= 0) return dt.toLocaleTimeString([], { hour: 'numeric', minute: '2-digit' });
  if (d === 1) return 'Yesterday';
  if (d < 7) return dt.toLocaleDateString([], { weekday: 'long' });
  return dt.toLocaleDateString([], { month: 'short', day: 'numeric' }); };
const groupOf = t => { const d = daysAgo(t); return d <= 0 ? 'Today' : d === 1 ? 'Yesterday' : d < 7 ? 'Previous 7 days' : 'Earlier'; };

/* ------------------------------------------------------------------ markdown → highlighted source */
function hlInline2(t) {
  let s = esc(t);
  s = s.replace(/`([^`]+)`/g, '<span class="h-s">`</span><span class="h-ci">$1</span><span class="h-s">`</span>');
  s = s.replace(/(!?\[)([^\]]*)(\]\()([^)]*)(\))/g, '<span class="h-s">$1</span><span class="h-l">$2</span><span class="h-s">$3$4$5</span>');
  s = s.replace(/\*\*([^*]+)\*\*/g, '<span class="h-s">**</span><span class="h-b">$1</span><span class="h-s">**</span>');
  s = s.replace(/~~([^~]+)~~/g, '<span class="h-s">~~</span><span class="h-st">$1</span><span class="h-s">~~</span>');
  s = s.replace(/(^|[^*\w])\*([^*\s][^*]*?)\*(?!\*)/g, '$1<span class="h-s">*</span><span class="h-i">$2</span><span class="h-s">*</span>');
  return s;
}
function hlInline(t) {
  let out = '', last = 0, m; const re = /<!--([\s\S]*?)-->/g;
  while ((m = re.exec(t))) {
    out += hlInline2(t.slice(last, m.index));
    out += `<span class="h-c"><span class="h-cs">&lt;!--</span>${esc(m[1])}<span class="h-cs">--&gt;</span></span>`;
    last = re.lastIndex;
  }
  return out + hlInline2(t.slice(last));
}
function hl(src) {
  let inCode = false;
  return src.split('\n').map(line => {
    if (/^```/.test(line)) { inCode = !inCode; return `<span class="h-s">${esc(line)}</span>`; }
    if (inCode) return line ? `<span class="h-code">${esc(line)}</span>` : '';
    let m;
    if ((m = line.match(/^(#{1,6}\s)(.*)$/))) return `<span class="h-s">${m[1]}</span><span class="h-h">${hlInline(m[2])}</span>`;
    if (/^(-{3,}|\*{3,})\s*$/.test(line)) return `<span class="h-s">${esc(line)}</span>`;
    if ((m = line.match(/^(\s*)([-*+] \[[ xX]\] |[-*+] |\d+\. |> ?)(.*)$/))) return esc(m[1]) + `<span class="h-s">${esc(m[2])}</span>` + hlInline(m[3]);
    if (/^\|/.test(line)) return hlInline(line).replace(/\|/g, '<span class="h-s">|</span>');
    return hlInline(line);
  }).join('\n') + '\n ';
}

/* ------------------------------------------------------------------ markdown → preview HTML */
function mdInline(t, notes, ctr) {
  const toks = [];
  t = t.replace(/<!--([\s\S]*?)-->/g, (_, c) => { ctr.n++; notes.push({ n: ctr.n, t: c.trim() }); return `\u0000R${ctr.n}\u0000`; });
  t = t.replace(/`([^`]+)`/g, (_, c) => { toks.push(`<code>${esc(c)}</code>`); return `\u0000T${toks.length - 1}\u0000`; });
  let s = esc(t);
  s = s.replace(/!\[([^\]]*)\]\(([^)]*)\)/g, (_, a) => `<span class="pv-img">${icon('image', 'sm')}<span>${a || 'Image'}</span></span>`);
  s = s.replace(/\[([^\]]+)\]\(([^)]*)\)/g, (_, a) => `<a href="#" data-act="pvlink">${a}</a>`);
  s = s.replace(/\*\*([^*]+)\*\*/g, '<strong>$1</strong>');
  s = s.replace(/(^|[^*\w])\*([^*\s][^*]*?)\*(?!\*)/g, '$1<em>$2</em>');
  s = s.replace(/~~([^~]+)~~/g, '<del>$1</del>');
  s = s.replace(/\u0000T(\d+)\u0000/g, (_, i) => toks[i]);
  s = s.replace(/\u0000R(\d+)\u0000/g, (_, i) => `<sup class="pv-ref" title="Comment ${i}">${i}</sup>`);
  return s;
}
function md(src) {
  const L = src.split('\n'); let out = '', i = 0; const ctr = { n: 0 }; let notes = [];
  const inl = t => mdInline(t, notes, ctr);
  const flush = () => { if (notes.length) { out += notes.map(x => `<div class="pv-note">${icon('comment', 'sm')}<div><b>${x.n}</b>${esc(x.t)}</div></div>`).join(''); notes = []; } };
  const isList = l => /^\s*([-*+]|\d+\.)\s/.test(l);
  const special = l => /^(#{1,6}\s|>|```|\||\s*([-*+]|\d+\.)\s|-{3,}\s*$|\*{3,}\s*$)/.test(l);
  while (i < L.length) {
    const l = L[i]; let m;
    if (/^```/.test(l)) { const code = []; i++; while (i < L.length && !/^```/.test(L[i])) code.push(L[i++]); i++; out += `<pre>${esc(code.join('\n'))}</pre>`; continue; }
    if (!l.trim()) { i++; continue; }
    if ((m = l.match(/^(#{1,6})\s+(.*)$/)) || (m = l.match(/^(#{1,6})()$/))) { const lv = Math.min(m[1].length, 4); out += `<h${lv}>${inl(m[2]) || '&nbsp;'}</h${lv}>`; flush(); i++; continue; }
    if (/^(-{3,}|\*{3,})\s*$/.test(l)) { out += '<hr>'; i++; continue; }
    if (/^>/.test(l)) { const q = []; while (i < L.length && /^>/.test(L[i])) q.push(L[i++].replace(/^>\s?/, '')); out += `<blockquote>${inl(q.join(' '))}</blockquote>`; flush(); continue; }
    if (/^\|/.test(l)) {
      const rows = []; while (i < L.length && /^\|/.test(L[i])) rows.push(L[i++]);
      const cells = r => r.replace(/^\||\|\s*$/g, '').split('|').map(c => c.trim());
      let h = '<table>'; rows.forEach((r, k) => { if (/^\|?\s*:?-{2,}/.test(r)) return; const tg = k === 0 ? 'th' : 'td'; h += '<tr>' + cells(r).map(c => `<${tg}>${inl(c)}</${tg}>`).join('') + '</tr>'; });
      out += h + '</table>'; flush(); continue;
    }
    if (isList(l)) {
      const ordered = /^\s*\d+\./.test(l); let h = '';
      while (i < L.length && isList(L[i])) {
        const li = L[i]; const t = li.match(/^\s*(?:[-*+]|\d+\.)\s+\[([ xX])\]\s?(.*)$/);
        if (t) { const done = t[1] !== ' ';
          h += `<li class="task${done ? ' done' : ''}"><button class="mk-check${done ? ' on' : ''}" data-act="check" data-line="${i}" role="checkbox" aria-checked="${done}" aria-label="Toggle task">${done ? icon('checkmark', 'xs') : ''}</button><span>${inl(t[2])}</span></li>`; }
        else h += `<li>${inl(li.replace(/^\s*(?:[-*+]|\d+\.)\s+/, ''))}</li>`;
        i++;
      }
      out += ordered ? `<ol>${h}</ol>` : `<ul>${h}</ul>`; flush(); continue;
    }
    const p = []; while (i < L.length && L[i].trim() && !special(L[i])) p.push(L[i++]);
    if (!p.length) p.push(L[i++]);
    out += `<p>${inl(p.join(' '))}</p>`; flush();
  }
  flush();
  return out || '<p class="pv-empty">Nothing to preview yet. Switch to Edit and start writing.</p>';
}

/* ------------------------------------------------------------------ seed data */
function seed() {
  const now = Date.now(), H = 36e5;
  return [
    { id: 'n1', pinned: true, updated: now - 0.4 * H, body: [
      '# Book outline', '', '## Chapter 3', '',
      'The river changed course **twice** that summer, and nobody in the village could say why. <!-- Foreshadow the dam upstream here? -->', '',
      '> "Water remembers," said Ama.', '',
      '- [x] Introduce the ferryman',
      '- [ ] Flashback to the flood <!-- Keep this under two pages -->',
      '- [ ] End on the *broken* bridge', '',
      'See the [river map](https://example.com/map) for distances.'].join('\n') },
    { id: 'n2', updated: now - 3 * H, body: [
      '# Meeting notes', '', '**Beta launch** sync, Monday.', '', '## Decisions', '',
      '1. Ship beta on *Friday*', '2. Review onboarding copy', '3. ~~Tablet layout~~ phones only <!-- Confirmed with design -->', '',
      '| Owner | Task |', '|---|---|', '| Ama | Release notes |', '| Kofi | Demo video |'].join('\n') },
    { id: 'n3', updated: now - 1.1 * DAY, body: [
      '# Reading list', '', '- *The Overstory* by Richard Powers', '- *Piranesi* by Susanna Clarke', '- *Klara and the Sun*', '- [ ] Return library books'].join('\n') },
    { id: 'n4', updated: now - 3 * DAY, body: [
      '# Recipe: shakshuka', '', 'Warm the oil, add onions and peppers, then the spices.', '', '## Ingredients', '',
      '- 6 eggs', '- 1 can tomatoes', '- Feta, to finish', '', '> Don’t let the eggs overcook.'].join('\n') },
    { id: 'n5', updated: now - 12 * DAY, body: [
      '# Snippets', '', 'Handy commands for the build:', '', '```', './gradlew assembleDebug', './gradlew :shared:allTests', '```', '',
      'Use `--offline` when the network is slow.'].join('\n') },
  ].map(splitTitle);
}
function splitTitle(n) {
  const m = n.body.match(/^# (.*)\n\n?/);
  return m ? { ...n, title: m[1], body: n.body.slice(m[0].length) } : { title: '', ...n };
}
/* Sample notes added on first launch. Only in-scope markdown: headings, bold, italic, inline code,
   quotes, bullet / numbered / task lists, code blocks, links, comments. Mirrored in
   :feature:notes:data SampleNotes.kt. */
function sampleNotes() {
  const now = Date.now(), M = 6e4;
  return [
    { id: 's1', pinned: true, updated: now - 1 * M, title: 'Welcome to Marky', body: [
      'Marky is a quiet place to write. Notes live on this device, work offline, and save as you type.', '',
      '## The basics', '',
      '- Tap **New note** to start writing. There’s no save button.',
      '- Switch between **Edit** and **Preview** at the top of a note.',
      '- Pin a note from its ⋯ menu to keep it at the top of the list.',
      '- Search finds words in titles and text.', '',
      '## Your notes are yours', '',
      'Every note is plain Markdown. Export any note as a `.md` file, or import one from the notes list. <!-- Comments like this one are kept when you export. -->', '',
      'Read *Markdown basics* next, then try *Checklists and comments*.'].join('\n') },
    { id: 's2', updated: now - 2 * M, title: 'Markdown basics', body: [
      'Formatting is typed into the text. The toolbar above the keyboard types it for you.', '',
      '# Heading 1', '## Heading 2', '### Heading 3', '',
      'Make text **bold** with two asterisks, or *italic* with one. Wrap `inline code` in backticks.', '',
      '> Start a line with > to quote it.', '',
      '- Start a line with a dash for a bullet', '- Keep going on the next line', '',
      '1. Numbers make an ordered list', '2. Like this', '',
      '```', 'Three backticks start a code block.', 'Formatting is ignored inside it.', '```', '',
      'Links look like this: [Markdown guide](https://www.markdownguide.org).'].join('\n') },
    { id: 's3', updated: now - 3 * M, title: 'Checklists and comments', body: [
      'Tick items in **Preview**. The change is saved to the text as `[x]`.', '',
      '- [x] Open Marky',
      '- [ ] Write a note of your own',
      '- [ ] Pin the one you use most',
      '- [ ] Select some text and add a comment <!-- Comments show as numbered notes in Preview. -->'].join('\n') },
  ];
}
function fresh(platform) {
  return { platform, screen: 'library', libState: 'default', network: 'online', failures: false, notes: seed(), filter: 'all',
    search: { active: false, q: '' }, recent: ['river', 'beta launch'], noteId: null, mode: 'edit', focus: false, kb: false,
    sel: [0, 0], overlay: null, comment: { text: '', quote: '' }, export: { format: 'md', include: true, busy: false },
    save: 'saved', snack: null, deleted: null, histDemo: false, shift: false,
    titleFocus: false, settings: { theme: 'system', textSize: 'default' } };
}

/* ------------------------------------------------------------------ presets (screen variants) */
const openP = (s, id, mode = 'edit') => { s.screen = 'editor'; s.noteId = id; s.mode = mode; };
const caretP = (s, needle, off = 0, len = 0) => { const b = s.notes.find(n => n.id === s.noteId).body; const i = b.indexOf(needle); s.sel = [i + off, i + off + len]; };
const PRESETS = [
  { id: 'lib', g: 'Library', l: 'Notes list', f: s => {} },
  { id: 'lib-pinned', g: 'Library', l: 'Filter: Pinned', f: s => { s.filter = 'pinned'; } },
  { id: 'lib-comments', g: 'Library', l: 'Filter: Comments', f: s => { s.filter = 'comments'; } },
  { id: 'lib-loading', g: 'Library', l: 'Loading', f: s => { s.libState = 'loading'; } },
  { id: 'lib-empty', g: 'Library', l: 'Empty library', f: s => { s.libState = 'empty'; s.notes = []; } },
  { id: 'lib-error', g: 'Library', l: 'Couldn’t load', f: s => { s.libState = 'error'; } },
  { id: 'lib-offline', g: 'Library', l: 'Offline', f: s => { s.network = 'offline'; } },
  { id: 'lib-deleted', g: 'Library', l: 'Deleted, with Undo', f: s => { s.deleted = { note: s.notes.splice(2, 1)[0], idx: 2 }; s.snack = { text: 'Note deleted', label: 'Undo', act: 'undo-delete' }; } },
  { id: 'lib-first-launch', g: 'Library', l: 'First launch: sample notes', f: s => { s.notes = sampleNotes(); } },
  { id: 'lib-imported', g: 'Import', l: 'Imported: top of unpinned notes', f: s => { s.notes.unshift({ id: 'imp', title: 'trip-ideas', body: '- Lisbon in May\n- [ ] Book the train', updated: Date.now() }); } },
  { id: 'lib-import-error', g: 'Import', l: 'Import failed: unreadable file', f: s => { s.snack = IMPORT_ERR.read('trip-ideas.md'); } },
  { id: 'lib-import-type', g: 'Import', l: 'Import failed: not a .md file', f: s => { s.snack = IMPORT_ERR.type(); } },
  { id: 'lib-import-empty', g: 'Import', l: 'Empty library: import available', f: s => { s.libState = 'empty'; s.notes = []; } },
  { id: 'search-recent', g: 'Search', l: 'Recent searches', f: s => { s.search.active = true; } },
  { id: 'search-results', g: 'Search', l: 'Results', f: s => { s.search = { active: true, q: 'river' }; } },
  { id: 'search-none', g: 'Search', l: 'No results', f: s => { s.search = { active: true, q: 'zebra' }; } },
  { id: 'ed-idle', g: 'Editor', l: 'Edit: idle', f: s => { openP(s, 'n1'); } },
  { id: 'ed-typing', g: 'Editor', l: 'Edit: typing, Bold active', f: s => { openP(s, 'n1'); s.kb = true; caretP(s, 'twice', 3); s.histDemo = true; } },
  { id: 'ed-code', g: 'Editor', l: 'In code block: tools disabled', f: s => { openP(s, 'n5'); s.kb = true; caretP(s, 'assembleDebug', 4); } },
  { id: 'ed-split', g: 'Editor', l: 'Split view', f: s => { openP(s, 'n1', 'split'); } },
  { id: 'ed-split-typing', g: 'Editor', l: 'Split: typing', f: s => { openP(s, 'n1', 'split'); s.kb = true; caretP(s, 'Chapter 3', 9); } },
  { id: 'ed-preview', g: 'Editor', l: 'Preview', f: s => { openP(s, 'n1', 'preview'); } },
  { id: 'ed-preview-table', g: 'Editor', l: 'Preview: list and table', f: s => { openP(s, 'n2', 'preview'); } },
  { id: 'ed-new', g: 'Editor', l: 'New note: empty, title focused', f: s => { s.notes.unshift({ id: 'new', title: '', body: '', updated: Date.now() }); openP(s, 'new'); s.kb = true; s.titleFocus = true; } },
  { id: 'ed-title-edit', g: 'Editor', l: 'Title: editing (no format toolbar)', f: s => { openP(s, 'n1'); s.kb = true; s.titleFocus = true; } },
  { id: 'ed-title-long', g: 'Editor', l: 'Title: long, wraps', f: s => { openP(s, 'n2'); s.notes[1].title = 'Meeting notes: beta launch sync with design and engineering'; } },
  { id: 'ed-title-untitled', g: 'Editor', l: 'Title: empty shows Untitled', f: s => { openP(s, 'n3'); s.notes[2].title = ''; } },
  { id: 'ed-sample', g: 'Editor', l: 'Sample note: Markdown basics', f: s => { s.notes = sampleNotes(); openP(s, 's2', 'preview'); } },
  { id: 'ed-saving', g: 'Editor', l: 'Saving…', f: s => { openP(s, 'n1'); s.save = 'saving'; s.histDemo = true; } },
  { id: 'ed-offline', g: 'Editor', l: 'Offline: saved on device', f: s => { openP(s, 'n1'); s.network = 'offline'; } },
  { id: 'ed-error', g: 'Editor', l: 'Save failed', f: s => { openP(s, 'n1'); s.save = 'error'; s.failures = true; } },
  { id: 'ov-heading', g: 'Overlays', l: 'Heading picker', f: s => { openP(s, 'n1'); s.kb = true; caretP(s, 'Chapter 3', 4); s.overlay = 'heading'; } },
  { id: 'ov-comment-empty', g: 'Overlays', l: 'Comment: empty (Add disabled)', f: s => { openP(s, 'n1'); s.kb = true; caretP(s, 'that summer', 0, 11); s.overlay = 'comment'; s.comment = { text: '', quote: 'that summer' }; } },
  { id: 'ov-comment', g: 'Overlays', l: 'Comment: filled', f: s => { openP(s, 'n1'); s.kb = true; caretP(s, 'that summer', 0, 11); s.overlay = 'comment'; s.comment = { text: 'Which summer? Add the year.', quote: 'that summer' }; } },
  { id: 'ov-format', g: 'Overlays', l: 'All formats sheet', f: s => { openP(s, 'n1'); s.kb = true; caretP(s, 'twice', 2); s.overlay = 'format'; } },
  { id: 'ov-more', g: 'Overlays', l: 'More menu', f: s => { openP(s, 'n1'); s.overlay = 'more'; } },
  { id: 'ov-export', g: 'Overlays', l: 'Export: comments included', f: s => { openP(s, 'n1'); s.overlay = 'export'; } },
  { id: 'ov-export-off', g: 'Overlays', l: 'Export: PDF, comments off', f: s => { openP(s, 'n1'); s.overlay = 'export'; s.export.format = 'pdf'; s.export.include = false; } },
  { id: 'ov-export-none', g: 'Overlays', l: 'Export: no comments (switch disabled)', f: s => { openP(s, 'n3'); s.overlay = 'export'; } },
  { id: 'ov-export-busy', g: 'Overlays', l: 'Export: in progress', f: s => { openP(s, 'n1'); s.overlay = 'export'; s.export.busy = true; } },
  { id: 'ov-export-done', g: 'Overlays', l: 'Export: success', f: s => { openP(s, 'n1'); s.snack = { text: 'Exported “book-outline.md” · 2 comments included', kind: 'ok' }; } },
  { id: 'ov-export-fail', g: 'Overlays', l: 'Export: failed', f: s => { openP(s, 'n1'); s.overlay = 'export'; s.failures = true; s.snack = { text: 'Export failed. Try again.', label: 'Retry', act: 'export', kind: 'err' }; } },
  { id: 'ov-delete', g: 'Overlays', l: 'Delete confirmation', f: s => { openP(s, 'n1'); s.overlay = 'delete'; } },
  { id: 'set-default', g: 'Settings', l: 'Settings: defaults', f: s => { s.screen = 'settings'; } },
  { id: 'set-dark-large', g: 'Settings', l: 'Settings: Dark, large text', f: s => { s.screen = 'settings'; s.settings = { theme: 'dark', textSize: 'large' }; } },
  { id: 'set-small', g: 'Settings', l: 'Settings: small text', f: s => { s.screen = 'settings'; s.settings = { theme: 'light', textSize: 'small' }; } },
  { id: 'ed-large-text', g: 'Settings', l: 'Editor with large text', f: s => { openP(s, 'n1'); s.settings.textSize = 'large'; } },
];

const SHEETS = ['format', 'more', 'export', 'delete'];

/* ------------------------------------------------------------------ app */
class Marky {
  constructor(root, opts = {}) {
    this.root = root; this.static = !!opts.static; this.onChange = opts.onChange || null; this.onTheme = opts.onTheme || null;
    this.s = fresh(opts.platform || 'ios');
    this.hist = []; this.fut = []; this.lastType = 0; this.t = {}; this.sk = {}; this.lastSig = '';
    if (opts.preset) this.applyPreset(opts.preset);
    if (root) { if (!this.static) this.bind(); this.render(); }
  }

  /* ---- state helpers */
  get note() { return this.s.notes.find(n => n.id === this.s.noteId); }
  get ios() { return this.s.platform === 'ios'; }
  ta() { return this.dev && this.dev.querySelector('.mk-ta'); }
  kbVisible() { const s = this.s; return s.screen === 'editor' && (s.titleFocus || ((s.focus || s.kb) && s.mode !== 'preview')) && !SHEETS.includes(s.overlay); }
  later(k, fn, ms) { if (this.static) return; clearTimeout(this.t[k]); this.t[k] = setTimeout(fn, ms); }
  notify() { if (this.onChange) this.onChange(this); }
  applyPreset(id) {
    const p = PRESETS.find(x => x.id === id); if (!p) return;
    p.f(this.s);
    if (!this.static && this.s.kb) { this.s.kb = false; if (!this.s.titleFocus) this.s.focus = true; }
    if (!this.static) this.s.histDemo = false;
  }
  load(id) {
    Object.values(this.t).forEach(clearTimeout); this.t = {};
    const platform = this.s.platform;
    this.s = fresh(platform); this.hist = []; this.fut = []; this.sk = {};
    if (id) this.applyPreset(id);
    this.render();
    if (this.s.snack) this.snack(this.s.snack);
  }
  setPlatform(p) { this.s.platform = p; this.render(); }

  ctx() {
    const n = this.note; if (!n) return {};
    const v = n.body, [a, b] = this.s.sel;
    const ls = v.lastIndexOf('\n', a - 1) + 1; let le = v.indexOf('\n', a); if (le < 0) le = v.length;
    const line = v.slice(ls, le), col = a - ls;
    const fences = (v.slice(0, ls).match(/^```/gm) || []).length;
    const inCode = fences % 2 === 1 || /^```/.test(line);
    const hm = line.match(/^(#{1,6})\s/);
    const enc = (ln, mk) => this.enclosing(ln, col, mk);
    const i1 = v.lastIndexOf('<!--', a), i2 = i1 >= 0 ? v.indexOf('-->', i1) : -1;
    return {
      line, ls, le, col, inCode, level: hm ? hm[1].length : 0, hasSel: a !== b,
      bold: !!enc(line, '**'), strike: !!enc(line, '~~'), italic: !!enc(line.replace(/\*\*/g, '\u0001\u0001'), '*'),
      code: inCode || !!enc(line, '`'),
      list: /^\s*[-*+]\s(?!\[[ xX]\])/.test(line), task: /^\s*[-*+]\s\[[ xX]\]/.test(line), num: /^\s*\d+\.\s/.test(line), quote: /^>/.test(line),
      inComment: i1 >= 0 && i2 >= 0 && a > i1 && a <= i2 + 3,
    };
  }
  enclosing(line, col, mk) {
    const pos = []; let i = 0;
    while ((i = line.indexOf(mk, i)) !== -1) { pos.push(i); i += mk.length; }
    for (let k = 0; k + 1 < pos.length; k += 2) { const o = pos[k], c = pos[k + 1]; if (col >= o + mk.length && col <= c) return [o, c]; }
    return null;
  }

  /* ---- rendering */
  render() {
    if (!this.root) return;
    this.root.querySelectorAll('[data-sk]').forEach(e => { this.sk[e.dataset.sk] = e.scrollTop; });
    const s = this.s, P = s.platform;
    this.root.innerHTML = `<div class="mk-device ${P}${this.static ? ' static' : ''}" style="--ed-fs:${SIZES[s.settings.textSize]}px" ${this.static ? 'aria-hidden="true"' : ''}>
      ${P === 'ios' ? '<div class="mk-island"></div>' : '<div class="mk-cam"></div>'}
      ${this.statusBar()}
      <div class="mk-screen">${s.screen === 'settings' ? this.settingsView() : s.screen === 'editor' && this.note ? this.editor() : this.library()}</div>
      <div class="mk-ov">${this.overlays()}</div>
      <div class="mk-home"></div></div>`;
    this.dev = this.root.firstElementChild;
    this.dev.querySelectorAll('[data-sk]').forEach(e => { if (this.sk[e.dataset.sk]) e.scrollTop = this.sk[e.dataset.sk]; });
    this.fitTitle();
    this.after();
    this.notify();
  }
  after() {
    if (this.static) return;
    const s = this.s, d = this.dev;
    if (s.screen === 'editor') {
      const ci = d.querySelector('.mk-cc input');
      if (ci) { ci.focus({ preventScroll: true }); ci.setSelectionRange(ci.value.length, ci.value.length); return; }
      const ti = d.querySelector('.mk-title');
      if (ti && s.titleFocus) { ti.focus({ preventScroll: true }); ti.setSelectionRange(ti.value.length, ti.value.length); return; }
      const ta = this.ta();
      if (ta && s.focus && !SHEETS.includes(s.overlay)) { ta.focus({ preventScroll: true }); try { ta.setSelectionRange(s.sel[0], s.sel[1]); } catch (e) {} }
    } else if (s.search.active) {
      const si = d.querySelector('.mk-sin'); if (si) { si.focus({ preventScroll: true }); si.setSelectionRange(si.value.length, si.value.length); }
    }
  }
  /* the title is a textarea that grows with its content (wraps, no scrolling) */
  fitTitle() { const t = this.dev && this.dev.querySelector('.mk-title'); if (t) { t.style.height = 'auto'; t.style.height = t.scrollHeight + 'px'; } }
  paint(p) {
    const d = this.dev; if (!d) return;
    const set = (sel, html) => { const el = d.querySelector(sel); if (el) el.innerHTML = html; };
    const swap = (sel, html) => { const el = d.querySelector(sel); if (el) el.outerHTML = html; };
    const n = this.note;
    if (p === 'hl' && n) set('.mk-hl', hl(n.body));
    if (p === 'pv' && n) set('.mk-pv', md(n.body));
    if (p === 'top' && n) swap('.mk-etop', this.etop());
    if (p === 'seg' && n) swap('.mk-seg', this.seg());
    if (p === 'foot' && n) set('.mk-foot', this.foot());
    if (p === 'tb' && n) swap('.mk-tb', this.toolbar());
    if (p === 'ov') set('.mk-ov', this.overlays());
  }

  statusBar() {
    const off = this.s.network === 'offline';
    return `<div class="mk-sb"><span>9:41</span><span class="mk-sbi">${this.ios ? SB.signal + (off ? '' : SB.wifi) + SB.batt : (off ? '' : SB.wifi) + SB.signal + SB.batt}</span></div>`;
  }

  /* ---- library */
  library() {
    const s = this.s, ios = this.ios;
    if (s.search.active) return this.searchView();
    const busy = s.libState === 'loading', err = s.libState === 'error', none = !busy && !err && !s.notes.length;
    const noSearch = busy || none || err;
    const counts = { all: s.notes.length, pinned: s.notes.filter(n => n.pinned).length, comments: s.notes.filter(n => ccount(n.body)).length };
    const chips = (none || err) ? '' : `<div class="mk-chips" role="tablist" aria-label="Filter notes">${[['all', 'All'], ['pinned', 'Pinned'], ['comments', 'Comments']].map(([k, l]) =>
      `<button class="mk-chip${s.filter === k ? ' on' : ''}" data-act="filter" data-f="${k}" ${busy ? 'disabled' : ''} role="tab" aria-selected="${s.filter === k}">${s.filter === k && !ios ? icon('checkmark', 'xs') : ''}${l}${busy ? '' : `<span class="count">${counts[k]}</span>`}</button>`).join('')}</div>`;
    const banner = s.network === 'offline' && !none ? `<div class="mk-banner" role="status">${icon('cloudOff', 'sm')}<span>You’re offline. Notes are saved on this device and sync when you reconnect.</span></div>` : '';
    let body;
    if (busy) body = this.skeleton();
    else if (err) body = this.emptyState('alert', 'Couldn’t load your notes', 'Something went wrong while reading notes from storage.', `<button class="mk-btn tonal" data-act="retry-load">${icon('refresh', 'sm')}Try again</button>`, true);
    else if (none) body = this.emptyState('notebook', 'No notes yet', 'Write your first note. You don’t need to know markdown; the toolbar adds formatting for you.', `<button class="mk-btn filled" data-act="new">${icon('edit', 'sm')}New note</button>`);
    else body = this.list();
    const acts = `<button class="mk-ib" data-act="import" aria-label="Import a .md file" ${busy || err ? 'disabled' : ''}>${icon('import')}</button><button class="mk-ib" data-act="settings-open" aria-label="Settings">${icon('settings')}</button>`;
    const head = ios
      ? `<div class="mk-large-row"><div class="mk-large">Notes</div><span class="mk-hacts">${acts}</span></div><button class="mk-search" data-act="search-open" ${noSearch ? 'disabled' : ''}>${icon('search', 'sm')}<span class="lbl">Search</span></button>`
      : `<div class="mk-search mk-search-bar"><button class="mk-search-hit" data-act="search-open" ${noSearch ? 'disabled' : ''}>${icon('search')}<span class="lbl">Search notes</span></button>${acts}</div>`;
    const bottom = ios
      ? `<div class="mk-ios-bottom"><span>${busy ? 'Loading…' : err ? '' : `${s.notes.length} note${s.notes.length === 1 ? '' : 's'}`}</span><button class="mk-ib" data-act="new" aria-label="New note" ${busy || err ? 'disabled' : ''}>${icon('compose')}</button></div>`
      : (busy || err || none ? '' : `<button class="mk-fab" data-act="new">${icon('edit')}<span>New note</span></button>`);
    return `<div class="mk-lib"><div class="mk-scroll" data-sk="lib">${ios ? '<div style="height:6px"></div>' : ''}${head}${chips}${banner}${body}<div style="height:${ios ? 12 : 100}px"></div></div>${bottom}</div>`;
  }
  list() {
    const s = this.s; let ns = [...s.notes];
    if (s.filter === 'pinned') ns = ns.filter(n => n.pinned);
    if (s.filter === 'comments') ns = ns.filter(n => ccount(n.body));
    if (!ns.length) return s.filter === 'pinned'
      ? this.emptyState('pin', 'No pinned notes', 'Pin a note from its ⋯ menu to keep it at the top.', '', false, true)
      : this.emptyState('comment', 'No comments yet', 'Select text in a note and tap the comment button.', '', false, true);
    ns.sort((a, b) => b.updated - a.updated);
    const groups = [];
    ns.forEach(n => { const k = n.pinned && s.filter === 'all' ? 'Pinned' : groupOf(n.updated); let g = groups.find(x => x.k === k); if (!g) { g = { k, items: [] }; groups.push(g); } g.items.push(n); });
    groups.sort((a, b) => (b.k === 'Pinned') - (a.k === 'Pinned'));
    return groups.map(g => `<div class="mk-sec">${g.k}</div>` + g.items.map(n => this.row(n)).join('')).join('');
  }
  row(n, q) {
    const cc = ccount(n.body);
    return `<button class="mk-row" data-act="open" data-id="${n.id}"><h4>${markQ(noteTitle(n), q)}${n.pinned ? icon('pin', 'xs') : ''}</h4><p>${snippetOf(n.body, q)}</p>
      <div class="meta"><span>${dateLabel(n.updated)}</span><span>·</span><span>${words(n.body).toLocaleString()} words</span>${cc ? `<span class="cm">${icon('comment', 'xs')}${cc}</span>` : ''}</div></button>`;
  }
  skeleton() { return `<div aria-busy="true" aria-label="Loading notes">${[70, 55, 80, 62, 74].map(w => `<div class="mk-skel"><div class="mk-sk t" style="width:${w}%"></div><div class="mk-sk"></div><div class="mk-sk" style="width:40%"></div></div>`).join('')}</div>`; }
  emptyState(ic, title, text, btn = '', err = false, small = false) {
    return `<div class="mk-empty${err ? ' err' : ''}${small ? ' small' : ''}"><div class="art">${icon(ic)}</div><h3>${title}</h3><p>${text}</p>${btn}</div>`;
  }
  searchView() {
    const s = this.s, ios = this.ios, q = s.search.q;
    const clr = `<button class="clr" data-act="search-clear" aria-label="Clear search" ${q ? '' : 'hidden'}>${icon('xCircle', 'sm')}</button>`;
    const bar = ios
      ? `<div class="mk-searchbar"><label class="mk-search active">${icon('search', 'sm')}<input class="mk-sin" value="${esc(q)}" placeholder="Search" enterkeyhint="search" aria-label="Search notes" ${this.static ? 'tabindex="-1"' : ''}>${clr}</label><button class="mk-link" data-act="search-cancel">Cancel</button></div>`
      : `<div class="mk-searchbar"><label class="mk-search active"><button class="mk-ib" data-act="search-cancel" aria-label="Close search">${icon('arrowBack')}</button><input class="mk-sin" value="${esc(q)}" placeholder="Search notes" enterkeyhint="search" aria-label="Search notes" ${this.static ? 'tabindex="-1"' : ''}>${clr}</label></div>`;
    return `<div class="mk-lib">${ios ? '<div style="height:6px"></div>' : ''}${bar}<div class="mk-scroll mk-sres" data-sk="sr">${this.searchResults()}</div></div>`;
  }
  searchResults() {
    const s = this.s, q = s.search.q.trim();
    if (!q) {
      return `<div class="mk-sec">Recent<button class="mk-link sm" data-act="recent-clear" ${s.recent.length ? '' : 'disabled'}>Clear</button></div>` +
        (s.recent.length ? s.recent.map(r => `<button class="mk-recent" data-act="recent" data-q="${esc(r)}">${icon('clock', 'sm')}<span>${esc(r)}</span></button>`).join('')
          : '<p class="mk-hint">Your recent searches will show up here.</p>') +
        `<p class="mk-hint" style="margin-top:12px">Search looks in titles, text and comments.</p>`;
    }
    // Spec: title matches rank above text matches; newest first within each group.
    const hit = n => noteTitle(n).toLowerCase().includes(q.toLowerCase()) ? 2 : n.body.toLowerCase().includes(q.toLowerCase()) ? 1 : 0;
    const res = s.notes.filter(n => hit(n)).sort((a, b) => hit(b) - hit(a) || b.updated - a.updated);
    if (!res.length) return this.emptyState('search', `No results for “${esc(q)}”`, 'Check the spelling, or create a new note with this title.', `<button class="mk-btn tonal" data-act="search-create">${icon('edit', 'sm')}New note “${esc(q.length > 14 ? q.slice(0, 14) + '…' : q)}”</button>`);
    return `<div class="mk-count">${res.length} result${res.length > 1 ? 's' : ''}</div>` + res.map(n => this.row(n, q)).join('');
  }

  /* ---- editor */
  editor() {
    return `<div class="mk-editor">${this.etop()}${this.titleField()}${this.seg()}<div class="mk-ebody">${this.ebody()}</div><div class="mk-foot">${this.foot()}</div></div>`;
  }
  etop() {
    const canUndo = this.hist.length || this.s.histDemo, canRedo = this.fut.length;
    const u = `<button class="mk-ib" data-act="undo" aria-label="Undo" ${canUndo ? '' : 'disabled'}>${icon('undo')}</button><button class="mk-ib" data-act="redo" aria-label="Redo" ${canRedo ? '' : 'disabled'}>${icon('redo')}</button>`;
    return this.ios
      ? `<div class="mk-etop"><button class="mk-back" data-act="back" aria-label="Back to notes">${icon('back')}Notes</button><span class="sp"></span>${u}<button class="mk-ib" data-act="export-open" aria-label="Export">${icon('share')}</button><button class="mk-ib" data-act="more" aria-label="More">${icon('moreCircle')}</button></div>`
      : `<div class="mk-etop"><button class="mk-ib" data-act="back" aria-label="Back to notes">${icon('arrowBack')}</button><span class="sp"></span>${u}<button class="mk-ib" data-act="export-open" aria-label="Export">${icon('share')}</button><button class="mk-ib" data-act="more" aria-label="More">${icon('more')}</button></div>`;
  }
  titleField() {
    const n = this.note;
    return `<textarea class="mk-title" rows="1" placeholder="Untitled" maxlength="200" spellcheck="false" enterkeyhint="next" aria-label="Note title" ${this.static ? 'tabindex="-1" readonly' : ''}>${esc(n.title || '')}</textarea>`;
  }
  seg() {
    const s = this.s, empty = !plain(this.note.body).trim();
    return `<div class="mk-seg" role="tablist" aria-label="View mode">${[['edit', 'Edit'], ['split', 'Split'], ['preview', 'Preview']].map(([k, l]) =>
      `<button class="${s.mode === k ? 'on' : ''}" data-act="mode" data-m="${k}" role="tab" aria-selected="${s.mode === k}" ${empty && k !== 'edit' ? 'disabled' : ''}>${!this.ios && s.mode === k ? icon('checkmark', 'xs') : ''}${l}</button>`).join('')}</div>`;
  }
  ebody() {
    const s = this.s, n = this.note;
    const src = `<div class="mk-scroll" data-sk="src"><div class="mk-src"><pre class="mk-hl" aria-hidden="true">${hl(n.body)}</pre><textarea class="mk-ta" spellcheck="false" aria-label="Note text (markdown)" ${this.static ? 'tabindex="-1" readonly' : ''}>${esc(n.body)}</textarea></div></div>`;
    const pv = `<div class="mk-scroll" data-sk="pv"><div class="mk-pv">${md(n.body)}</div></div>`;
    if (s.mode === 'edit') return src;
    if (s.mode === 'preview') return pv;
    return `<div class="mk-split">${src}<div class="mk-divider">${icon('eye', 'xs')}Live preview</div>${pv}</div>`;
  }
  foot() { return this.kbVisible() ? (this.s.titleFocus ? '' : this.toolbar()) + this.keyboard() : this.statusLine(); }
  statusLine() {
    const n = this.note, cc = ccount(n.body);
    return `<div class="mk-status"><span>${words(n.body).toLocaleString()} words</span><span class="cmc">${icon('comment', 'xs')}${cc} comment${cc === 1 ? '' : 's'}</span>${this.saveInd()}</div>`;
  }
  saveInd(state) {
    const s = this.s, st = state || (s.save === 'saved' && s.network === 'offline' ? 'offline' : s.save);
    if (st === 'saving') return '<span class="mk-save saving" role="status"><span class="dot"></span>Saving…</span>';
    if (st === 'error') return `<span class="mk-save error" role="status">${icon('alert', 'xs')}Not saved ·<button data-act="retry-save">Retry</button></span>`;
    if (st === 'offline') return `<span class="mk-save offline" role="status">${icon('cloudOff', 'xs')}Saved on device</span>`;
    return `<span class="mk-save saved" role="status">${icon('checkmark', 'xs')}Saved</span>`;
  }
  toolbar() {
    const c = this.ctx(), dis = c.inCode, s = this.s;
    const B = (k, inner, on, disabled, label, cls = '') => `<button class="mk-fb ${cls}${on ? ' on' : ''}" data-act="fmt" data-k="${k}" ${disabled ? 'disabled' : ''} aria-label="${label}" aria-pressed="${!!on}" title="${label}">${inner}</button>`;
    return `<div class="mk-tb" data-keep role="toolbar" aria-label="Formatting"><div class="mk-tb-s">
      <button class="mk-fb hd${c.level || s.overlay === 'heading' ? ' on' : ''}" data-act="heading-open" ${dis ? 'disabled' : ''} aria-label="Heading level" aria-haspopup="menu" title="Heading">H<sub>${c.level || '¶'}</sub></button>
      ${B('bold', 'B', c.bold, dis, 'Bold')}${B('italic', 'I', c.italic, dis, 'Italic', 'ital')}${B('strike', '<s>S</s>', c.strike, dis, 'Strikethrough')}
      <span class="sep"></span>
      ${B('comment', icon('comment'), c.inComment || s.overlay === 'comment', dis, 'Comment')}${B('link', icon('link'), false, dis, 'Link')}${B('code', icon('code'), c.code, false, 'Inline code')}
      <span class="sep"></span>
      ${B('list', icon('list'), c.list, dis, 'Bulleted list')}${B('task', icon('task'), c.task, dis, 'Checklist')}${B('num', icon('olist'), c.num, dis, 'Numbered list')}${B('quote', icon('quote'), c.quote, dis, 'Quote')}
      </div><button class="mk-fb more${s.overlay === 'format' ? ' on' : ''}" data-act="format-open" aria-label="All formats" title="All formats">${icon('moreH')}</button></div>`;
  }
  keyboard() {
    const ios = this.ios, sh = this.s.shift;
    const k = ch => `<button class="mk-key" data-act="key" data-k="${ch}" tabindex="-1">${sh ? ch.toUpperCase() : ch}</button>`;
    return `<div class="mk-kb" data-keep aria-hidden="true">
      <div class="mk-kr">${[...'qwertyuiop'].map(k).join('')}</div>
      <div class="mk-kr">${[...'asdfghjkl'].map(k).join('')}</div>
      <div class="mk-kr"><button class="mk-key fn${sh ? ' on' : ''}" data-act="key" data-k="shift" tabindex="-1">⇧</button>${[...'zxcvbnm'].map(k).join('')}<button class="mk-key fn" data-act="key" data-k="bksp" tabindex="-1">⌫</button></div>
      <div class="mk-kr"><button class="mk-key fn" data-act="key" data-k="sym" tabindex="-1">${ios ? '123' : '?123'}</button>${ios ? '' : '<button class="mk-key fn" data-act="key" data-k="," tabindex="-1">,</button>'}<button class="mk-key space" data-act="key" data-k=" " tabindex="-1">${ios ? 'space' : ''}</button>${ios ? '' : '<button class="mk-key fn" data-act="key" data-k="." tabindex="-1">.</button>'}<button class="mk-key fn ret" data-act="key" data-k="ret" tabindex="-1">${ios ? 'return' : '↵'}</button></div></div>`;
  }

  /* ---- settings */
  settingsView() {
    const st = this.s.settings, ios = this.ios;
    const top = `<div class="mk-etop mk-dtop">${ios
      ? `<button class="mk-back" data-act="settings-back" aria-label="Back to notes">${icon('back')}Notes</button>`
      : `<button class="mk-ib" data-act="settings-back" aria-label="Back to notes">${icon('arrowBack')}</button>`}<h2 class="mk-dtitle">Settings</h2></div>`;
    const themes = [['system', 'System', 'Match your device setting', 'contrast'], ['light', 'Light', 'Always use the light theme', 'sun'], ['dark', 'Dark', 'Always use the dark theme', 'moon']];
    const opts = themes.map(([k, l, d, ic]) => `<button class="mk-opt" data-act="set-theme" data-v="${k}" role="radio" aria-checked="${st.theme === k}"><span class="ico">${icon(ic, 'sm')}</span><span class="tx"><b>${l}</b><small>${d}</small></span><span class="mk-radio${st.theme === k ? ' on' : ''}"></span></button>`).join('');
    const sizes = [['small', 'Small'], ['default', 'Default'], ['large', 'Large']];
    const seg = `<div class="mk-seg" role="radiogroup" aria-label="Text size">${sizes.map(([k, l]) =>
      `<button class="${st.textSize === k ? 'on' : ''}" data-act="set-size" data-v="${k}" role="radio" aria-checked="${st.textSize === k}">${!ios && st.textSize === k ? icon('checkmark', 'xs') : ''}${l}</button>`).join('')}</div>`;
    return `<div class="mk-lib">${top}<div class="mk-scroll" data-sk="set">
      <div class="mk-sec">Appearance</div><div class="mk-group" role="radiogroup" aria-label="Theme">${opts}</div>
      <div class="mk-sec">Editor</div><div class="mk-group">
        <div class="mk-setrow"><span class="tx"><b>Text size</b><small>Used when writing and in Preview</small></span></div>${seg}
        <div class="mk-sizeprev" aria-hidden="true"><span class="cap">Preview</span><p class="serif" style="font-size:${SIZES[st.textSize]}px">The river changed course <b>twice</b> that summer, and nobody could say why.</p></div>
      </div></div></div>`;
  }

  /* ---- overlays */
  overlays() {
    const s = this.s; let h = '';
    if (s.screen === 'editor' && this.note) {
      const scrim = '<div class="mk-scrim" data-act="close"></div>';
      if (s.overlay === 'heading') h += this.headingPop();
      if (s.overlay === 'comment') h += this.composer();
      if (s.overlay === 'format') h += scrim + this.formatSheet();
      if (s.overlay === 'more') h += '<div class="mk-scrim clear" data-act="close"></div>' + this.moreMenu();
      if (s.overlay === 'export') h += scrim + this.exportSheet();
      if (s.overlay === 'delete') h += scrim + this.deleteDialog();
    }
    if (s.snack) h += this.snackbar();
    return h;
  }
  headingPop() {
    const lv = this.ctx().level;
    return `<div class="mk-pop" data-keep role="menu" aria-label="Heading level">${[[1, 'Heading 1', '#', 20], [2, 'Heading 2', '##', 17.5], [3, 'Heading 3', '###', 15.5], [0, 'Paragraph', '¶', 14.5]].map(([l, t, m, fs]) =>
      `<button class="mk-mi${lv === l ? ' on' : ''}" data-act="h" data-l="${l}" role="menuitemradio" aria-checked="${lv === l}"><span class="mk-mark">${m}</span><span style="font-family:var(--font-serif);font-size:${fs}px;font-weight:${l ? 600 : 400}">${t}</span>${lv === l ? `<span class="chk">${icon('checkmark', 'sm')}</span>` : ''}</button>`).join('')}</div>`;
  }
  composer() {
    const c = this.s.comment;
    return `<div class="mk-cc" role="dialog" aria-label="Add comment"><div class="lbl">${icon('comment', 'xs')}Comment ${c.quote ? 'on selection' : 'at cursor'}</div>
      ${c.quote ? `<div class="q">“${esc(c.quote)}”</div>` : ''}
      <input class="mk-field${this.static ? ' is-focused' : ''}" placeholder="Write a comment…" value="${esc(c.text)}" maxlength="280" aria-label="Comment" ${this.static ? 'tabindex="-1"' : ''}>
      <div class="row"><span>Included when you export</span><span class="btns"><button class="mk-btn text" data-act="comment-cancel">Cancel</button><button class="mk-btn filled" data-act="comment-add" ${c.text.trim() ? '' : 'disabled'}>Add</button></span></div></div>`;
  }
  formatSheet() {
    const c = this.ctx(), d = c.inCode;
    const cell = (k, g, l, on, dis) => `<button class="mk-cell${on ? ' on' : ''}" data-act="fmt" data-k="${k}" ${dis ? 'disabled' : ''} aria-pressed="${!!on}"><span class="g">${g}</span>${l}</button>`;
    return `<div class="mk-sheet" data-keep role="dialog" aria-label="Format"><div class="mk-grab"></div>
      <div class="mk-sheet-h"><h3>Format</h3>${this.ios ? '<button class="mk-link" data-act="close">Done</button>' : ''}</div>
      <div class="mk-cap">Text</div><div class="mk-grid">
        ${cell('h1', '<span class="serif">H1</span>', 'Heading 1', c.level === 1, d)}${cell('h2', '<span class="serif">H2</span>', 'Heading 2', c.level === 2, d)}${cell('h3', '<span class="serif">H3</span>', 'Heading 3', c.level === 3, d)}${cell('bold', 'B', 'Bold', c.bold, d)}
        ${cell('italic', '<i class="serif" style="font-weight:400">I</i>', 'Italic', c.italic, d)}${cell('code', icon('code', 'sm'), 'Code', c.code, false)}${cell('link', icon('link', 'sm'), 'Link', false, d)}${cell('comment', icon('comment', 'sm'), 'Comment', c.inComment, d)}
      </div><div class="mk-cap">Blocks</div><div class="mk-grid">
        ${cell('list', icon('list', 'sm'), 'Bullets', c.list, d)}${cell('num', icon('olist', 'sm'), 'Numbered', c.num, d)}${cell('task', icon('task', 'sm'), 'Checklist', c.task, d)}${cell('quote', icon('quote', 'sm'), 'Quote', c.quote, d)}
        ${cell('codeblock', icon('codeBlock', 'sm'), 'Code block', c.inCode, false)}
      </div></div>`;
  }
  moreMenu() {
    const n = this.note;
    return `<div class="mk-menu" role="menu">
      <button class="mk-mi" data-act="pin" role="menuitem">${icon('pin', 'sm')}<span>${n.pinned ? 'Unpin' : 'Pin to top'}</span></button>
      <button class="mk-mi" data-act="export-open" role="menuitem">${icon('share', 'sm')}<span>Export…</span></button>
      <button class="mk-mi" data-act="copy" role="menuitem">${icon('file', 'sm')}<span>Copy Markdown</span></button>
      <div class="mk-msep"></div>
      <button class="mk-mi danger" data-act="delete-open" role="menuitem">${icon('trash', 'sm')}<span>Delete note</span></button></div>`;
  }
  exportSheet() {
    const e = this.s.export, n = this.note, cc = ccount(n.body), ext = e.format;
    const opts = [['md', 'Markdown', 'file', 'Plain .md file. Opens anywhere.'], ['pdf', 'PDF', 'download', 'Styled like Preview, ready to print.'], ['html', 'HTML', 'globe', 'A web page with Marky styles.']];
    const pl = cc === 1 ? '' : 's';
    const desc = !cc ? 'This note has no comments.' : !e.include ? `${cc} comment${pl} will be left out of the file.`
      : e.format === 'md' ? `${cc} comment${pl} kept as <code>&lt;!-- --&gt;</code> blocks.` : `${cc} comment${pl} shown as numbered margin notes.`;
    const on = e.include && cc > 0, swDis = !cc || e.busy;
    return `<div class="mk-sheet" role="dialog" aria-label="Export note"><div class="mk-grab"></div><div class="mk-sheet-h"><h3>Export note</h3></div>
      <div role="radiogroup" aria-label="Format">${opts.map(([k, l, ic, d]) => `<button class="mk-opt" data-act="exp-format" data-f="${k}" ${e.busy ? 'disabled' : ''} role="radio" aria-checked="${e.format === k}"><span class="ico">${icon(ic, 'sm')}</span><span class="tx"><b>${l}</b><small>${d}</small></span><span class="mk-radio${e.format === k ? ' on' : ''}${e.busy ? ' dis' : ''}"></span></button>`).join('')}</div>
      <div class="mk-toggle-row"><span class="tx"><b>Include comments</b><small>${desc}</small></span><button class="mk-switch${on ? ' on' : ''}${swDis ? ' dis' : ''}" data-act="exp-include" role="switch" aria-checked="${on}" aria-label="Include comments" ${swDis ? 'disabled' : ''}></button></div>
      <div class="mk-fname">${icon('file', 'xs')}${noteSlug(n)}.${ext}</div>
      <div class="mk-sheet-actions"><button class="mk-btn ${this.ios ? 'tonal' : 'outlined'}" data-act="close" ${e.busy ? 'disabled' : ''}>Cancel</button><button class="mk-btn filled${e.busy ? ' busy' : ''}" data-act="export" aria-busy="${e.busy}">${e.busy ? '<span class="mk-spin"></span>Exporting…' : icon('download') + 'Export'}</button></div></div>`;
  }
  deleteDialog() {
    const t = esc(noteTitle(this.note));
    return this.ios
      ? `<div class="mk-dialog" role="alertdialog" aria-label="Delete note"><div class="bd"><h3>Delete “${t}”?</h3><p>The note will be removed from this device. You can undo right after.</p></div><div class="acts"><button data-act="close">Cancel</button><button class="danger" data-act="delete">Delete</button></div></div>`
      : `<div class="mk-dialog" role="alertdialog" aria-label="Delete note"><div class="ic">${icon('trash')}</div><h3>Delete note?</h3><p>“${t}” will be removed from this device. You can undo right after.</p><div class="acts"><button class="mk-btn text" data-act="close">Cancel</button><button class="mk-btn text danger" data-act="delete">Delete</button></div></div>`;
  }
  snackbar() {
    const k = this.s.snack, at = this.s.screen === 'editor' && this.note ? (this.kbVisible() ? 'kb' : 'ed') : 'lib';
    return `<div class="mk-snack ${k.kind || ''} at-${at}" role="status">${k.kind === 'ok' ? icon('checkmark', 'sm') : k.kind === 'err' ? icon('alert', 'sm') : ''}<span>${esc(k.text)}</span>${k.label ? `<button data-act="snack-act">${k.label}</button>` : ''}</div>`;
  }

  /* ---- events */
  bind() {
    const r = this.root;
    r.addEventListener('mousedown', e => { if (e.target.closest('[data-keep]')) e.preventDefault(); });
    r.addEventListener('click', e => {
      const b = e.target.closest('[data-act]');
      if (e.target.closest('a')) e.preventDefault();
      if (!b) {
        if (e.target.matches('.mk-src, [data-sk="src"]')) { const ta = this.ta(); if (ta) { ta.focus(); const L = ta.value.length; ta.setSelectionRange(L, L); } }
        return;
      }
      if (b.disabled) return;
      this.act(b.dataset.act, b.dataset, e);
    });
    r.addEventListener('input', e => {
      const t = e.target;
      if (t.classList.contains('mk-ta')) this.onType(t);
      else if (t.classList.contains('mk-title')) this.onTitle(t);
      else if (t.classList.contains('mk-sin')) {
        this.s.search.q = t.value;
        const res = this.dev.querySelector('.mk-sres'); if (res) res.innerHTML = this.searchResults();
        const clr = this.dev.querySelector('.clr'); if (clr) clr.hidden = !t.value;
      } else if (t.matches('.mk-cc input')) {
        this.s.comment.text = t.value;
        const add = this.dev.querySelector('[data-act="comment-add"]'); if (add) add.disabled = !t.value.trim();
      }
    });
    r.addEventListener('keydown', e => {
      const t = e.target;
      if (t.classList.contains('mk-sin') && e.key === 'Enter') { this.addRecent(); t.blur(); }
      if (t.classList.contains('mk-title') && e.key === 'Enter') { e.preventDefault(); this.titleToBody(); }
      if (t.matches('.mk-cc input') && e.key === 'Enter') { e.preventDefault(); this.act('comment-add', {}); }
      if (e.key === 'Escape' && this.s.overlay) { e.preventDefault(); this.s.overlay = null; this.render(); }
      if (t.classList.contains('mk-ta') && (e.metaKey || e.ctrlKey)) {
        const k = e.key.toLowerCase();
        if (k === 'b') { e.preventDefault(); this.fmt('bold'); }
        if (k === 'i') { e.preventDefault(); this.fmt('italic'); }
        if (k === 'z') { e.preventDefault(); e.shiftKey ? this.redo() : this.undo(); }
      }
    });
    document.addEventListener('selectionchange', () => {
      const a = document.activeElement;
      if (a && a.classList && a.classList.contains('mk-ta') && r.contains(a)) this.onSel(a);
    });
    r.addEventListener('focusin', e => {
      if (e.target.classList.contains('mk-title') && !this.s.titleFocus) { this.s.titleFocus = true; this.s.focus = false; this.paint('foot'); this.paint('ov'); return; }
      if (e.target.classList.contains('mk-ta') && !this.s.focus) {
        this.s.focus = true; this.s.sel = [e.target.selectionStart, e.target.selectionEnd];
        this.paint('foot'); this.paint('ov');
      }
    });
    r.addEventListener('focusout', e => {
      if (e.target.classList.contains('mk-title')) {
        setTimeout(() => { if (document.activeElement !== e.target && this.s.titleFocus) { this.s.titleFocus = false; this.paint('foot'); this.notify(); } }, 140);
        return;
      }
      if (!e.target.classList.contains('mk-ta')) return;
      setTimeout(() => {
        const a = document.activeElement;
        if (a && a.classList && a.classList.contains('mk-ta') && r.contains(a)) return;
        if (this.s.overlay === 'comment' || this.s.overlay === 'heading') return;
        if (this.s.focus && this.s.screen === 'editor') { this.s.focus = false; this.paint('foot'); this.paint('ov'); }
      }, 140);
    });
  }
  onSel(ta) {
    this.s.sel = [ta.selectionStart, ta.selectionEnd];
    if (!this.kbVisible()) return;
    const c = this.ctx();
    const sig = [c.level, c.bold, c.italic, c.strike, c.code, c.inCode, c.list, c.task, c.num, c.quote, c.inComment].join();
    if (sig !== this.lastSig) { this.lastSig = sig; this.paint('tb'); }
  }
  onType(ta) {
    const n = this.note, t = Date.now();
    if (t - this.lastType > 800) this.pushHist(n.body, this.s.sel);
    this.lastType = t;
    n.body = ta.value; n.updated = t; this.fut = [];
    this.s.sel = [ta.selectionStart, ta.selectionEnd];
    ['hl', 'pv', 'top', 'seg'].forEach(p => this.paint(p));
    this.lastSig = ''; this.onSel(ta);
    this.saveSoon(); this.notify();
  }
  onTitle(t) {
    const n = this.note; n.title = t.value.replace(/\n/g, ' '); n.updated = Date.now();
    this.fitTitle(); this.saveSoon(); this.notify();
  }
  titleToBody() {
    const s = this.s; s.titleFocus = false; s.focus = true; s.sel = [0, 0];
    if (s.mode === 'preview') s.mode = 'edit';
    this.render();
  }
  pushHist(v, sel) { this.hist.push({ v, sel: [...sel] }); if (this.hist.length > 200) this.hist.shift(); }
  edit(nv, a, b, focus = true) {
    const n = this.note; this.pushHist(n.body, this.s.sel); this.fut = []; this.lastType = 0;
    n.body = nv; n.updated = Date.now(); this.s.sel = [a, b];
    this.sync(focus); this.saveSoon();
  }
  sync(focus) {
    const ta = this.ta();
    if (ta) {
      ta.value = this.note.body;
      if (focus && !this.static && !SHEETS.includes(this.s.overlay) && this.s.overlay !== 'comment') ta.focus({ preventScroll: true });
      try { ta.setSelectionRange(this.s.sel[0], this.s.sel[1]); } catch (e) {}
    }
    this.lastSig = '';
    ['hl', 'pv', 'top', 'seg', 'foot', 'ov'].forEach(p => this.paint(p));
    this.notify();
  }
  undo() { const n = this.note; if (!n || !this.hist.length) return; this.fut.push({ v: n.body, sel: [...this.s.sel] }); const h = this.hist.pop(); n.body = h.v; this.s.sel = h.sel; this.lastType = 0; this.sync(this.s.focus); this.saveSoon(); }
  redo() { const n = this.note; if (!n || !this.fut.length) return; this.hist.push({ v: n.body, sel: [...this.s.sel] }); const h = this.fut.pop(); n.body = h.v; this.s.sel = h.sel; this.lastType = 0; this.sync(this.s.focus); this.saveSoon(); }
  saveSoon() {
    if (this.static) return;
    this.s.save = 'saving'; this.paint('foot');
    this.later('save', () => { this.s.save = this.s.failures ? 'error' : 'saved'; this.paint('foot'); this.notify(); }, 850);
  }
  snack(o) {
    this.s.snack = o; this.paint('ov');
    this.later('snack', () => { this.s.snack = null; this.paint('ov'); }, o.label ? 6500 : 3400);
  }
  addRecent() { const q = this.s.search.q.trim(); if (q) this.s.recent = [q, ...this.s.recent.filter(x => x !== q)].slice(0, 5); }

  /* ---- formatting */
  fmt(kind) {
    const n = this.note; if (!n) return;
    const v = n.body; let [a, b] = this.s.sel; const c = this.ctx();
    const wrap = mk => {
      const search = mk === '*' ? c.line.replace(/\*\*/g, '\u0001\u0001') : c.line;
      const enc = this.enclosing(search, a - c.ls, mk);
      if (enc && b <= c.le) {
        const [o, cl] = enc, L = c.line;
        const nl = L.slice(0, o) + L.slice(o + mk.length, cl) + L.slice(cl + mk.length);
        return this.edit(v.slice(0, c.ls) + nl + v.slice(c.le), a - mk.length, Math.max(a - mk.length, b - mk.length));
      }
      if (a === b) {
        let s0 = a, e0 = a; while (s0 > 0 && /[\p{L}\p{N}_']/u.test(v[s0 - 1])) s0--; while (e0 < v.length && /[\p{L}\p{N}_']/u.test(v[e0])) e0++;
        if (s0 < e0) { a = s0; b = e0; }
        else return this.edit(v.slice(0, a) + mk + mk + v.slice(a), a + mk.length, a + mk.length);
      }
      this.edit(v.slice(0, a) + mk + v.slice(a, b) + mk + v.slice(b), a + mk.length, b + mk.length);
    };
    switch (kind) {
      case 'bold': return wrap('**');
      case 'italic': return wrap('*');
      case 'strike': return wrap('~~');
      case 'code': return c.inCode ? null : wrap('`');
      case 'h1': return this.setHeading(1);
      case 'h2': return this.setHeading(2);
      case 'h3': return this.setHeading(3);
      case 'list': case 'task': case 'num': case 'quote': return this.linePrefix(kind);
      case 'comment': return this.openComment();
      case 'link': {
        const sel = v.slice(a, b);
        if (sel) return this.edit(v.slice(0, a) + `[${sel}](https://)` + v.slice(b), a + sel.length + 3, a + sel.length + 11);
        return this.edit(v.slice(0, a) + '[link text](https://)' + v.slice(b), a + 1, a + 10);
      }
      case 'codeblock': return this.insertBlock('```\ncode\n```', 'code');
      case 'table': return this.insertBlock('| Column | Column |\n|---|---|\n| Cell | Cell |', 'Column');
      case 'hr': return this.insertBlock('---', '');
      case 'image': return this.insertBlock('![Alt text](image.png)', 'Alt text');
    }
  }
  setHeading(l) {
    const n = this.note, v = n.body, c = this.ctx(), [a, b] = this.s.sel;
    const nl = (l ? '#'.repeat(l) + ' ' : '') + c.line.replace(/^#{1,6}\s*/, '');
    const d = nl.length - c.line.length;
    this.edit(v.slice(0, c.ls) + nl + v.slice(c.le), Math.max(c.ls, a + d), Math.max(c.ls, b + d));
  }
  linePrefix(kind) {
    const v = this.note.body, [a, b] = this.s.sel;
    const start = v.lastIndexOf('\n', a - 1) + 1; let end = v.indexOf('\n', b); if (end < 0) end = v.length;
    const lines = v.slice(start, end).split('\n');
    const RX = { list: /^\s*[-*+] (?!\[[ xX]\])/, task: /^\s*[-*+] \[[ xX]\] ?/, num: /^\s*\d+\. /, quote: /^> ?/ };
    const strip = l => l.replace(/^(\s*)([-*+] \[[ xX]\] ?|[-*+] |\d+\. )/, '$1').replace(/^> ?/, '');
    const allHave = lines.every(l => RX[kind].test(l));
    const out = lines.map((l, i) => {
      const base = strip(l); if (allHave) return base;
      const p = { list: '- ', task: '- [ ] ', num: `${i + 1}. `, quote: '> ' }[kind];
      const ind = (base.match(/^\s*/) || [''])[0];
      return kind === 'quote' ? p + base : ind + p + base.slice(ind.length);
    });
    const block = out.join('\n'), d1 = out[0].length - lines[0].length;
    this.edit(v.slice(0, start) + block + v.slice(end), Math.max(start, a + d1), Math.max(start, b + block.length - (end - start)));
  }
  insertBlock(text, pick) {
    const v = this.note.body, c = this.ctx(); let nv, base;
    if (!c.line.trim()) { nv = v.slice(0, c.ls) + text + v.slice(c.le); base = c.ls; }
    else { nv = v.slice(0, c.le) + '\n\n' + text + v.slice(c.le); base = c.le + 2; }
    const k = pick ? text.indexOf(pick) : text.length;
    this.edit(nv, base + k, base + k + (pick ? pick.length : 0));
  }
  openComment() {
    const [a, b] = this.s.sel, q = this.note.body.slice(a, b).replace(/\s+/g, ' ').trim();
    this.s.overlay = 'comment'; this.s.comment = { text: '', quote: q.length > 90 ? q.slice(0, 90) + '…' : q };
    this.paint('ov'); this.paint('tb');
    const ci = this.dev && this.dev.querySelector('.mk-cc input'); if (ci && !this.static) ci.focus({ preventScroll: true });
  }
  addComment() {
    const t = this.s.comment.text.trim(); if (!t) return;
    const v = this.note.body, b = this.s.sel[1], ins = ` <!-- ${t.replace(/--/g, '—')} -->`;
    this.s.overlay = null; this.s.comment = { text: '', quote: '' }; this.s.focus = true;
    this.edit(v.slice(0, b) + ins + v.slice(b), b + ins.length, b + ins.length);
    this.snack({ text: 'Comment added. It’s included when you export.', kind: 'ok' });
  }
  toggleTask(line) {
    const L = this.note.body.split('\n');
    L[line] = L[line].replace(/\[([ xX])\]/, (m, x) => (x === ' ' ? '[x]' : '[ ]'));
    this.edit(L.join('\n'), this.s.sel[0], this.s.sel[1], false);
  }
  typeKey(k) {
    const n = this.note, ta = this.ta(); if (!n || !ta) return;
    if (k === 'shift') { this.s.shift = !this.s.shift; this.paint('foot'); return; }
    if (k === 'sym') return;
    if (this.s.titleFocus) {
      const ti = this.dev.querySelector('.mk-title'); if (!ti) return;
      if (k === 'ret') return this.titleToBody();
      let [x, y] = [ti.selectionStart, ti.selectionEnd], v2 = ti.value, p2;
      if (k === 'bksp') { if (x === y && x > 0) x--; v2 = v2.slice(0, x) + v2.slice(y); p2 = x; }
      else { let ch = k; if (this.s.shift) { ch = ch.toUpperCase(); this.s.shift = false; this.paint('foot'); } v2 = v2.slice(0, x) + ch + v2.slice(y); p2 = x + ch.length; }
      ti.value = v2; ti.setSelectionRange(p2, p2); return this.onTitle(ti);
    }
    const v = n.body; let [a, b] = this.s.sel, nv, pos;
    if (k === 'bksp') { if (a === b && a > 0) a--; nv = v.slice(0, a) + v.slice(b); pos = a; }
    else { let ch = k === 'ret' ? '\n' : k; if (this.s.shift) { ch = ch.toUpperCase(); this.s.shift = false; this.paint('foot'); } nv = v.slice(0, a) + ch + v.slice(b); pos = a + ch.length; }
    ta.value = nv; ta.setSelectionRange(pos, pos);
    this.onType(ta);
  }

  /* ---- actions */
  act(a, d, e) {
    const s = this.s, n = this.note;
    switch (a) {
      case 'open': {
        if (s.search.active && s.search.q) this.addRecent();
        s.search = { active: false, q: '' }; s.screen = 'editor'; s.noteId = d.id; s.mode = 'edit'; s.focus = false; s.titleFocus = false; s.overlay = null;
        s.save = 'saved'; s.sel = [0, 0]; this.hist = []; this.fut = []; delete this.sk.src; delete this.sk.pv; this.render(); break;
      }
      case 'new': this.newNote(); break;
      case 'back': {
        s.overlay = null; s.focus = false; s.titleFocus = false; s.screen = 'library';
        if (n && !plain(n.body).trim() && !(n.title || '').trim()) { s.notes = s.notes.filter(x => x !== n); this.render(); this.snack({ text: 'Empty note discarded' }); }
        else this.render();
        break;
      }
      case 'filter': s.filter = d.f; this.render(); break;
      case 'search-open': s.search = { active: true, q: '' }; this.render(); break;
      case 'search-cancel': s.search = { active: false, q: '' }; this.render(); break;
      case 'search-clear': s.search.q = ''; this.render(); break;
      case 'recent': s.search.q = d.q; this.render(); break;
      case 'recent-clear': s.recent = []; this.render(); break;
      case 'search-create': { const q = s.search.q.trim(); this.addRecent(); s.search = { active: false, q: '' }; this.newNote(q); break; }
      case 'import': this.pickImport(); break;
      case 'settings-open': s.screen = 'settings'; s.search = { active: false, q: '' }; this.render(); break;
      case 'settings-back': s.screen = 'library'; this.render(); break;
      case 'set-theme': s.settings.theme = d.v; this.render(); if (this.onTheme && !this.static) this.onTheme(d.v); break;
      case 'set-size': s.settings.textSize = d.v; this.render(); break;
      case 'retry-load': s.libState = 'loading'; this.render(); this.later('load', () => { s.libState = 'default'; this.render(); }, 1300); break;
      case 'mode': s.mode = d.m; if (d.m === 'preview') s.focus = false; s.overlay = null; this.render(); break;
      case 'undo': this.undo(); break;
      case 'redo': this.redo(); break;
      case 'fmt': if (s.overlay === 'format') s.overlay = null; this.fmt(d.k); break;
      case 'heading-open': s.overlay = s.overlay === 'heading' ? null : 'heading'; this.paint('ov'); this.paint('tb'); break;
      case 'h': s.overlay = null; this.setHeading(+d.l); break;
      case 'format-open': s.overlay = s.overlay === 'format' ? null : 'format'; this.paint('foot'); this.paint('ov'); break;
      case 'more': s.overlay = 'more'; this.paint('foot'); this.paint('ov'); break;
      case 'close': s.overlay = null; s.export.busy = false; this.render(); break;
      case 'pin': n.pinned = !n.pinned; s.overlay = null; this.render(); this.snack({ text: n.pinned ? 'Pinned to top' : 'Unpinned', kind: 'ok' }); break;
      case 'copy': try { navigator.clipboard.writeText(n.body); } catch (err) {} s.overlay = null; this.render(); this.snack({ text: 'Markdown copied, comments included', kind: 'ok' }); break;
      case 'export-open': s.overlay = 'export'; s.export.busy = false; this.render(); break;
      case 'exp-format': s.export.format = d.f; this.paint('ov'); break;
      case 'exp-include': s.export.include = !s.export.include; this.paint('ov'); break;
      case 'export': this.doExport(); break;
      case 'delete-open': s.overlay = 'delete'; this.render(); break;
      case 'delete': {
        const idx = s.notes.indexOf(n); s.notes.splice(idx, 1); s.deleted = { note: n, idx };
        s.overlay = null; s.focus = false; s.screen = 'library'; this.render();
        this.snack({ text: 'Note deleted', label: 'Undo', act: 'undo-delete' }); break;
      }
      case 'undo-delete': if (s.deleted) { s.notes.splice(s.deleted.idx, 0, s.deleted.note); s.deleted = null; s.snack = null; this.render(); this.snack({ text: 'Note restored', kind: 'ok' }); } break;
      case 'snack-act': { const x = s.snack && s.snack.act; s.snack = null; this.paint('ov'); if (x) this.act(x, {}); break; }
      case 'check': this.toggleTask(+d.line); break;
      case 'pvlink': this.snack({ text: 'Links open in your browser' }); break;
      case 'retry-save': this.saveSoon(); break;
      case 'key': this.typeKey(d.k); break;
      case 'comment-cancel': s.overlay = null; s.comment = { text: '', quote: '' }; s.focus = true; this.render(); break;
      case 'comment-add': this.addComment(); break;
    }
  }
  /* One tap: an empty note with the title focused (or the body, when created from a search with a title). */
  newNote(title = '') {
    const s = this.s, n = { id: 'n' + Date.now(), title, body: '', updated: Date.now(), pinned: false };
    s.notes.unshift(n); if (s.libState === 'empty') s.libState = 'default';
    s.search = { active: false, q: '' }; s.screen = 'editor'; s.noteId = n.id; s.mode = 'edit'; s.overlay = null; s.save = 'saved';
    s.titleFocus = !title; s.focus = !!title; s.sel = [0, 0]; this.hist = []; this.fut = []; delete this.sk.src; this.render();
  }
  /* Import one .md file as a new note: title = file name without .md, body = file text. The user stays on
     the list; the note lands at the top of the unpinned notes. Failures show an error snackbar. */
  pickImport() {
    if (this.static) return;
    const inp = document.createElement('input'); inp.type = 'file'; inp.accept = '.md,text/markdown';
    inp.addEventListener('change', () => { const f = inp.files && inp.files[0]; if (f) this.importFile(f); });
    inp.click();
  }
  importFile(f) {
    if (!/\.md$/i.test(f.name)) return this.snack(IMPORT_ERR.type());
    const r = new FileReader();
    r.onload = () => {
      const text = String(r.result);
      if (text.includes('\u0000') || text.includes('\uFFFD')) return this.snack(IMPORT_ERR.read(f.name));
      const s = this.s;
      s.notes.unshift({ id: 'n' + Date.now(), title: f.name.replace(/\.md$/i, ''), body: text, updated: Date.now(), pinned: false });
      if (s.libState === 'empty') s.libState = 'default';
      s.filter = 'all'; this.render();
    };
    r.onerror = () => this.snack(IMPORT_ERR.read(f.name));
    r.readAsText(f);
  }
  doExport() {
    const s = this.s, n = this.note; if (!n) return;
    s.export.busy = true; if (s.overlay !== 'export') { s.overlay = 'export'; this.render(); } else this.paint('ov');
    this.later('exp', () => {
      s.export.busy = false;
      if (s.failures) { this.paint('ov'); this.snack({ text: 'Export failed. Try again.', label: 'Retry', act: 'export', kind: 'err' }); return; }
      s.overlay = null; this.render();
      const cc = ccount(n.body), inc = s.export.include && cc;
      this.snack({ text: `Exported “${noteSlug(n)}.${s.export.format}”${inc ? ` · ${cc} comment${cc > 1 ? 's' : ''} included` : ''}`, kind: 'ok' });
    }, 1200);
  }
}

window.MarkyApp = { Marky, PRESETS, ICONS, icon, md, hl, esc, ccount, words, titleOf, noteTitle, seed, sampleNotes, SIZES, IMPORT_ERR };
})();
