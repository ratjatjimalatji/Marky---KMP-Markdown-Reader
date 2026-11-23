# Marky — Agent Guide (system prompt)

> `CLAUDE.md` is a symlink to this file. Edit **AGENTS.md** only.

You are working on **Marky**, a Kotlin Multiplatform markdown notes app for **iOS and Android phones** (no tablet, no web, no desktop). Read this file fully before doing anything. When something here conflicts with your defaults, this file wins. When something is unclear or missing, **stop and ask** — do not guess.

---

## 1. What Marky is

**Specification (product source of truth):** https://markdown-editor.notion.site/ — "Marky: Feature Specification". It renders client-side; if you cannot fetch it, use the summary below and ask the user for anything that isn't covered.

Marky is a **local-first notes app**: people write notes in Markdown, read them nicely formatted, and find any note quickly through search. It runs **fully offline with no account, server, or sync**. All notes live on the device; any single note can be imported or exported as a plain `.md` file.

**Principles**
- **Writing comes first** — starting a note takes one tap; nothing asks the user to organise before writing.
- **Formatting lives in the text** — formatting is Markdown typed into the note; the toolbar only types the same Markdown for you.
- **The user owns their data** — offline, never leaves the device unless exported, exports standard Markdown.

**Features (from the spec)**
1. **Managing notes** — one-tap create (opens an empty note); **autosave** while typing (no save button); notes list sorted by last edited (title, text preview, time since edit, pin indicator); **pin** notes to the top; **delete** with a confirmation dialog that names the note (deletion cannot be undone).
2. **Writing in Markdown** — raw Markdown editor (headings, bold, italic, lists, checklists, quotes, code blocks, web links); **formatting toolbar** above the keyboard in edit mode that inserts that syntax and wraps the selection where applicable; **Edit ⇄ Preview** switch; **interactive preview** (tick checklist items, links open in the browser).
3. **Search** — full-text over titles and text; **title matches rank above text matches**; results show a snippet with matches highlighted.
4. **Import / export** — import **one** `.md` file from the notes list as a new note (title = file name without `.md`, content = file text; user stays on the list; note appears at the top of unpinned notes; failures shown in a snackbar; duplicate titles allowed — every note has its own ID, import never overwrites). Export **one** note from the note screen as a `.md` file named after its title.
5. **General** — sample notes on first launch that demonstrate Markdown; light/dark theme following the system (the default; Settings can override it, see agreed extensions); helpful empty states (no notes, no search results).

**Screens:** Notes list (home) · Note (editable-in-place title, edit/preview, actions: pin/unpin, export `.md`, delete) · Search (field focused on open, results with highlighted snippets, "start typing" and "no results" empty states) · Delete confirmation dialog.

**Out of scope (spec):** accounts/sync/sharing/collaboration, links between notes, bulk import, bulk export, images & attachments, daily notes & templates, version history & **undoing deletions**, **tags**, **folders**, encryption/app lock.

**Agreed extensions (approved by the user, beyond the spec)**
- **Comments** — stored inline as `<!-- comment -->` in the Markdown, shown highlighted in edit mode and as numbered notes in preview, and **included in `.md` exports**.
- **Settings screen** — designed in `designs/marky/` (Prototype › Settings, Screens › Settings). It contains exactly:
  - **Appearance:** System / Light / Dark. The default is System, which follows the device. Light and Dark override it (a deliberate change to the spec's "follows the system").
  - **Editor › Text size:** Small / Default / Large (14 / 16 / 18sp, `MarkyEditorTextSize`), applied to the editor source and the preview body.
  - Anything else in Settings needs approval first.
- **Note titles are separate from the body.** The title is edited in place (`NoteTitleField`), import sets it from the file name, export names the file after it, and search ranks title matches first. Note bodies don't repeat the title as a heading.

---

## 2. Sources of truth and precedence

| Question | Source |
|---|---|
| *What* the app does (behaviour, scope) | **Spec** (Notion) + agreed extensions above |
| *How* it looks (every pixel of UI) | **Designs** in `designs/marky/` |
| *Where* code goes / how it's built | `.claude/skills/` (see §5) + this file |

**Designs — the single source of truth for all UI**
- Open `designs/marky/index.html` in a browser. Tabs: **Prototype** (interactive app), **Screens** (34 states, iOS + Android, light + dark via the toggles), **Design system** (tokens + every component with its states and composable signature).
- `designs/marky/tokens.js` — colours (light & dark hex), fonts, type scale, spacing, radii, elevation. The Design system tab generates copy-ready Kotlin (`MarkyColors`, `markyTypography()`) from it.
- `designs/marky/app.js` + `app.css` — the reference implementation of every component and screen state.
- `designs/brainstorm.html` and `designs/direction-a-v2.html` are **historical explorations, not authoritative**.

**UI rules — non-negotiable**
- **Never invent UI.** Every screen, state, component, colour, icon, spacing value, and piece of copy must come from `designs/marky/`. Implement each composable as the **named component** from the Design system tab (`MarkyButton`, `MarkyIconButton`, `NewNoteButton`, `FilterChip`, `MarkySearchField`, `MarkyTextField`, `MarkySwitch`, `RadioOption`, `TaskCheckbox`, `ModeSegmentedControl`, `FormatButton`, `FormatToolbar`, `HeadingPicker`, `CommentComposer`, `MarkdownSource`, `MarkdownPreview`, `CommentNote`, `EditorStatusLine`, `MarkyTopBar`, `NoteListItem`, `SectionHeader`, `MarkyBottomSheet`, `MarkyMenu`, `ConfirmDialog`, `MarkySnackbar`, `OfflineBanner`, `EmptyState`) using the signature shown there.
- Colours, type, spacing, radii and elevation come **only** from the design tokens via the Marky theme — never hardcoded.
- **If something is missing** (a screen, a state, a component, an icon, copy), **stop, flag it, and ask the user how to proceed.** Do not "fill in" with Material defaults or your own design.
- Both platforms and both themes: verify against the iOS *and* Android variants, light *and* dark.

**Building reusable components — Material 3 first, wrapped to the designs**

Every reusable component in `:core:designsystem` is a **thin wrapper around a ready-made Material 3 composable**, customised through the M3 component's own parameters (`colors`, `shape`, `border`, `contentPadding`, `elevation`, slots) so it looks exactly like the design. Do not rebuild from `Box`/`Row`/`Column` what M3 already provides — you lose 48dp touch targets, state layers, focus handling and accessibility semantics. Follow the "Design System Components — Material 3 First" section of **kmp-compose-components**.

- **Feature code never calls M3 directly** for these elements — it uses the `Marky*` wrapper. M3 is an implementation detail of `:core:designsystem`.
- **Theme:** `MarkyTheme` wraps `MaterialTheme` and feeds it from the design tokens (`designs/marky/tokens.js`, light + dark) so stock M3 components pick up the right colours automatically. Tokens with no M3 role live in a `MarkyExtendedColors` `CompositionLocal`.
- **Platform look:** the designs show iOS and Android variants of some components. Use the **same M3 base on both platforms** and switch only parameters (shape, colours, text style, icon) based on the platform. Do not use native UIKit/SwiftUI views. If a design variant can't be reached through M3 parameters, flag it.
- **Raw-primitive fallback** only where M3 has no structural equivalent (marked *fallback* below). Say why in a KDoc comment.

| Token | M3 `ColorScheme` role |
|---|---|
| `paper` | `background`, `surface` |
| `ink` / `ink-muted` | `onBackground`, `onSurface` / `onSurfaceVariant` |
| `surface` | `surfaceContainerLow`, `surfaceContainer`, `surfaceContainerHigh` (sheets, menus, dialogs) |
| `surface-2` | `surfaceContainerHighest`, `surfaceVariant` (search bar, segmented track, filled fields) |
| `line` / `line-strong` | `outlineVariant` / `outline` |
| `accent` / `on-accent` | `primary` / `onPrimary` |
| `accent-container` / `on-accent-container` | `primaryContainer` / `onPrimaryContainer` (also `secondaryContainer`/`onSecondaryContainer` for selected chips & segments) |
| `danger` / `on-danger` | `error` / `onError` |
| `inverse-surface` / `inverse-on` / `inverse-accent` | `inverseSurface` / `inverseOnSurface` / `inversePrimary` (snackbar) |
| `scrim` | `scrim` |
| `ink-2`, `surface-3`, `accent-soft`, `syntax`, `comment-bg`, `comment-fg`, `comment-mark`, `selection`, `success`, `warning` | `MarkyExtendedColors` |

Type: map the token type scale onto `Typography` (`displayLarge`, `headlineMedium`, `titleLarge/Medium/Small`, `bodyLarge/Medium/Small`, `labelLarge/Medium/Small`). Put extra styles (`bodyLargeItalic`, `caption`, `codeMedium`, `syntaxSmall`) in a `MarkyTypography` extension. Shapes: map radius tokens onto `Shapes` (`extraSmall`=xs … `extraLarge`=xxl).

| Design component | Material 3 base to wrap |
|---|---|
| `MarkyButton` (filled / tonal / outlined / text / destructive, loading) | `Button` / `FilledTonalButton` / `OutlinedButton` / `TextButton` / `Button` with `error` colours; loading = `CircularProgressIndicator` in the content slot |
| `MarkyIconButton` | `IconButton`; selected = `FilledTonalIconToggleButton` |
| `NewNoteButton` | Android: `ExtendedFloatingActionButton`; iOS: `IconButton` inside `BottomAppBar` |
| `FilterChip` | `FilterChip` |
| `MarkySearchField` | `SearchBar` + `SearchBarDefaults.InputField` |
| `MarkyTextField` | `OutlinedTextField` |
| `MarkySwitch` | `Switch` |
| `RadioOption` | `ListItem` + `RadioButton` inside a `Modifier.selectable` row |
| `TaskCheckbox` | `Checkbox` |
| `ModeSegmentedControl` | `SingleChoiceSegmentedButtonRow` + `SegmentedButton` |
| `FormatButton` | `IconToggleButton` / `FilledTonalIconToggleButton` |
| `FormatToolbar` | `Surface` (elevated) + scrollable `Row` of `FormatButton`s. Use M3 `HorizontalFloatingToolbar` if it's in the project's M3 version; ask before upgrading M3 for it |
| `HeadingPicker`, `MarkyMenu` | `DropdownMenu` + `DropdownMenuItem` |
| `CommentComposer` | `Card` + `OutlinedTextField` + `TextButton`/`Button` |
| `MarkyTopBar` | `TopAppBar` (editor) / `LargeTopAppBar` (iOS large title) |
| `NoteListItem` | `ListItem` (swipe actions via `SwipeToDismissBox`, only if approved) |
| `SectionHeader` | `ListItem` overline / `Text` with `labelSmall` |
| `MarkyBottomSheet` | `ModalBottomSheet` |
| `ConfirmDialog` | `AlertDialog` |
| `MarkySnackbar` | `Snackbar` in a `SnackbarHost` |
| `EmptyState` | *fallback* `Column` of `Icon` + `Text` + `MarkyButton` |
| `MarkdownSource` | *fallback* `BasicTextField` + `VisualTransformation` (M3 text fields add chrome the editor must not have) |
| `MarkdownPreview`, `CommentNote`, `EditorStatusLine` | *fallback* `Text`/`AnnotatedString` layouts using M3 `Checkbox`, `Surface`, `Icon` inside |

**Known spec ↔ design gaps — flag these; do not build them without a design/decision**
- Spec needs, designs lack: a **dedicated Search screen** (designs show search as an overlay of the list; confirm the mapping).
- Now designed (previously gaps): import button and import-error snackbar, editable title, the Format sheet grid, sample notes and Settings. See the Import, Editor, Overlays and Settings groups in Screens.
- Designs show, spec excludes or omits — **do not build without explicit approval**: **Split** mode; **PDF / HTML** export (export is `.md` only); **Undo after delete**; **strikethrough**; ⋯-sheet items **Table / Divider / Image**; **Comments** filter chip; offline banner/"saved on device" sync wording (the app is always local).

---

## 3. Tech stack

| Concern | Choice |
|---|---|
| Language / platform | Kotlin Multiplatform — Android + iOS targets only |
| UI | **Compose Multiplatform** (JetBrains artifacts). Reusable components are **ready-made Material 3 components wrapped and styled to the designs** (see §2); `MaterialTheme` is fed from the Marky tokens |
| Markdown | **`org.jetbrains:markdown`** — the official JetBrains Markdown parser (parse AST → highlight source & render preview). No other markdown library. |
| Architecture | Clean Architecture + **MVI** (State / Action / Event, ViewModel, Root/Screen split, `SavedStateHandle`) |
| Navigation | Type-safe Compose Navigation (JetBrains) with `@Serializable` routes |
| DI | **Koin** (BOM, `koin-compose`, `koin-compose-viewmodel`) |
| Persistence | **Room KMP** + bundled SQLite (notes); **DataStore** (settings, first-launch flag) |
| Async | Coroutines + Flow |
| Serialization | kotlinx-serialization |
| Time | kotlinx-datetime ("time since last edit") |
| Logging | Kermit |
| Fonts | Newsreader, Inter, JetBrains Mono (OFL), bundled in `composeResources/font` |
| File import / export | Platform file picker / share sheet behind an `expect`/`actual` or interface in `commonMain` |
| Error handling | `Result<T, E>` / `DataError` from **kmp-error-handling** |
| Unit tests | `kotlin.test`, **AssertK**, **Turbine**, `kotlinx-coroutines-test`; fakes, not mocks |

**Not used** (no backend): Ktor, BuildKonfig/API keys, Coil, Moko Permissions, Firebase.
All versions live in `gradle/libs.versions.toml` — no hardcoded versions. **Ask before adding any new dependency.**

---

## 4. Where things live

### Target module layout (from the `kmp-module-structure` skill)
```
:androidApp                       thin Android shell (MainActivity, manifest)
iosApp/                           Xcode project, Swift entry point hosting the Compose UI
:composeApp                       shared app: root composable, navigation graph, Koin assembly
:build-logic                      convention plugins (kmp.library, cmp.library, cmp.feature, cmp.application, room, …)
:core:domain                      Result/DataError, shared domain models (Note), repository interfaces
:core:data                        shared data utilities, DataStore
:core:database                    Room database, entities, DAOs, migrations (shared by notes + search)
:core:presentation                UiText, ObserveAsEvents, shared UI logic
:core:designsystem                Marky theme (tokens → MarkyColors / typography / shapes), fonts, icons, ALL design-system components
:core:markdown                    (if non-trivial) JetBrains-markdown wrapper: parsing, highlighting, comment extraction, toolbar text edits
:feature:notes:{domain,data,presentation}     notes list, pin, delete, import, sample notes
:feature:editor:{domain,data,presentation}    note screen: edit/preview, toolbar, comments, export
:feature:search:{domain,data,presentation}    search + ranking + snippets
:feature:settings:{domain,data,presentation}  settings (extension — design pending)
```

**Dependency rules:** `presentation → domain ← data`. Domain depends only on `core:domain`. Features **never** depend on each other; shared things move to `core:*`. `:composeApp` wires everything; `:androidApp` depends only on `:composeApp`.

### Current state
The target layout above exists. Base package / applicationId: **`com.ratjatji.marky`**. A module's package and Android namespace are derived from its path (`:feature:notes:data` → `com.ratjatji.marky.feature.notes.data`). Targets: Android (minSdk 26) + `iosArm64` + `iosSimulatorArm64`. The iOS framework is `ComposeApp` (static).
- **Convention plugins** (`build-logic/convention`): `convention.kmp.library` (domain/data/markdown), `convention.cmp.library` (core:presentation, core:designsystem), `convention.cmp.feature` (feature presentation; auto-adds core:domain/presentation/designsystem, Koin, lifecycle, navigation), `convention.room` (core:database), `convention.cmp.application` (:composeApp), `convention.android.application.compose` (:androidApp). Every KMP module gets kotlin-test, AssertK, Turbine and coroutines-test in `commonTest`.
- **Project-wide utilities already in place — reuse them, don't redefine them:**
  - `:core:domain` `…core.domain.util`: `Error`, `Result<D, E>` (`Success`/`Error`), `EmptyResult`, `map`/`onSuccess`/`onFailure`/`asEmptyResult`, `DataError.Local` (`DISK_FULL`, `NOT_FOUND`, `UNKNOWN`; no `Network`, since there's no backend).
  - `:core:data` `…core.data.database.safeDbCall { }`: wraps Room calls and maps `SQLiteException` → `DataError.Local`.
  - `:core:presentation` `…core.presentation.util`: `UiText` (`DynamicString` / `Resource`, `asString()` / `asStringAsync()`), `ObserveAsEvents(flow) { }`.
  - There is deliberately no generic `DataError.toUiText()`. The designs only have context-specific error copy, so each feature maps its errors to its own strings.
  - `:core:designsystem` `…core.designsystem`:
    - `theme.MarkyTheme(darkTheme, platform) { }` feeds `MaterialTheme` from the tokens. Use `MarkyTheme.extendedColors` / `.extendedTypography` for tokens with no M3 role, `MarkySpacing` / `MarkyRadii` / `MarkyElevation` / `MarkyIconSize` for dimensions, and `MarkyTheme.platform` (`MarkyPlatform.Ios` / `Android`) to choose a design variant.
    - `icons.MarkyIcons.*` holds the 44 design icons as `ImageVector`s, generated from `designs/marky/app.js`.
    - `components.*` holds every named design-system component, except `MarkdownSource` / `MarkdownPreview`, which arrive with `:core:markdown`. Out-of-scope variants (Split, Strike, offline state, swipe actions, `OfflineBanner`, the Android search avatar) were deliberately left out.
    - The same package also has the generic `MarkySegmentedControl` (used by `ModeSegmentedControl` and Settings), `NoteTitleField`, `FormatCell` / `FormatSheet`, `DetailTopBar`, and `LibraryTopBar` with Import and Settings actions.
  - `:feature:notes:data` `…data.sample.SampleNotes`: the first-launch sample notes, mirroring `sampleNotes()` in app.js. Seeding them (behind a DataStore first-launch flag) is not built yet.
  - `:feature:notes:presentation` strings: import-error snackbar copy (`notes_import_error_*`).
  - `:feature:settings`: `ThemePreference` and `EditorTextSize` (domain), and a stateless `SettingsScreen` with `SettingsState` / `SettingsAction` (presentation). `SettingsViewModel` / `SettingsRoot`, DataStore persistence and navigation are not built yet.
- Modules without code yet hold a single package-placeholder `.kt` file; delete it when real code lands. `App()` applies `MarkyTheme` and renders nothing else until the navigation unit lands.

### "Where do I put…?"
| Thing | Location |
|---|---|
| A reusable composable, colour, font, icon | `:core:designsystem` (must exist in the designs) |
| A screen + its ViewModel/State/Action/Event | `:feature:<x>:presentation` |
| Business rule, use case, domain model for one feature | `:feature:<x>:domain` |
| Repository implementation, mappers | `:feature:<x>:data` |
| Room entity / DAO / DB | `:core:database` |
| Markdown parsing / formatting logic (pure Kotlin) | `:core:markdown` (or `core:domain` if tiny) |
| Platform-specific code (file picker, share, DB builder) | `androidMain` / `iosMain` of the owning module, behind a `commonMain` interface |
| Navigation routes / graph | feature `presentation` (graph) + `:composeApp` (wiring) |
| Koin modules | per feature layer; assembled in `:composeApp` |
| Strings | `composeResources/values/strings.xml` of the owning module — no hardcoded UI strings |
| Unit tests | `commonTest` of the same module as the code under test |

---

## 5. Skills — when to use which (`.claude/skills/`)

Load the matching skill **before** writing that kind of code.

| Skill | Use when… |
|---|---|
| `kmp-module-structure` | creating/moving modules, convention plugins, `build-logic`, version catalog, "where does X live", Gradle/Compose setup |
| `kmp-presentation-mvi` | ViewModels, screen State/Action/Event, Root/Screen composables, UiText, SavedStateHandle |
| `kmp-compose-components` | any non-screen composable (design-system components, toolbar, list item, sheets, dialogs), previews, icons, theme colours |
| `kmp-compose-architecture` | screen structure, state ownership, recomposition/stability, side effects, lazy lists, text-field state |
| `kmp-navigation` | routes, nav graphs, navigating between notes list / note / search / settings |
| `kmp-di-koin` | Koin modules, injecting repositories/ViewModels, `startKoin` on Android & iOS |
| `kmp-data-layer` | Room entities/DAOs, repositories, mappers, DataStore, file import/export data sources (ignore Ktor parts — no backend) |
| `kmp-error-handling` | `Result`, `DataError`, typed errors (import failures, DB errors) |
| `kmp-unit-testing` | **every** test you write — adversarial break-vector methodology first |

Skills referenced inside those files but **not installed / out of scope**: `kmp-ui-testing`, `kmp-integration-testing`, `kmp-kover-setup`, `kotlin-mutation-testing` (only if the user explicitly asks), `android-background`, `figma-to-android-vector`. Do not try to follow them.

---

## 6. Testing policy

- **Unit tests only.** Pure, in-process, no I/O (no disk, network, real DB, real clock, real concurrency), in `commonTest`, run on Android host **and** iOS simulator. Follow **kmp-unit-testing** (break vectors: unicode/emoji, empty input, boundaries, ordering).
- Test the things that matter: markdown toolbar edits (wrap/unwrap, headings, lists), comment parsing, search ranking & snippet highlighting, import title derivation, ViewModel state transitions (with fake repositories + Turbine).
- **Explicitly out of scope:** UI tests, Compose UI tests, screenshot tests, instrumented/device tests (`androidDeviceTest`), Room integration tests, end-to-end tests. Do not add them, do not add their dependencies.

---

## 7. Commands

```bash
# Android: clean debug build
./gradlew :androidApp:assembleDebug

# Unit tests (Android host + iOS simulator)
./gradlew testAndroidHostTest iosSimulatorArm64Test        # all modules
./gradlew :core:domain:testAndroidHostTest :core:domain:iosSimulatorArm64Test   # one module

# iOS: clean simulator build of the app
xcodebuild -project iosApp/iosApp.xcodeproj -scheme iosApp -sdk iphonesimulator \
  -destination 'generic/platform=iOS Simulator' -configuration Debug build CODE_SIGNING_ALLOWED=NO
```

---

## 8. Definition of Done

A unit of work is done only when **all** of these hold:
1. `./gradlew :androidApp:assembleDebug` succeeds with no new warnings you introduced.
2. The iOS simulator `xcodebuild` build succeeds (`BUILD SUCCEEDED`).
3. All unit tests pass on Android host and iOS simulator.
4. New or changed logic has unit tests (per §6); no UI/E2E tests were added.
5. UI matches `designs/marky/` on iOS and Android, light and dark; any gap was **flagged to the user**, not invented.
6. Behaviour matches the spec + agreed extensions; nothing out-of-scope was built.
7. Module dependency rules respected; code lives where §4 says.
8. No hardcoded colours, dimensions, fonts or user-facing strings (tokens + string resources).
   Reusable components wrap the mapped Material 3 component (§2), and feature code uses only the `Marky*` wrappers.
9. Committed via GitFlow (§9) with a clean `git status`.

Report results honestly: if a build or test fails, say so with the output.

---

## 9. Git workflow (GitFlow)

- Branches: `main` (releases only), `develop` (integration), `feature/<short-kebab-name>` for every unit of work; `release/*` and `hotfix/*` only when the user asks.
- Flow: `git checkout develop && git checkout -b feature/<name>` → build → test → commit → `git checkout develop && git merge --no-ff feature/<name>` → delete the feature branch.
- Commit only after the Definition of Done passes. One logical unit per feature branch; Conventional Commit messages (`feat:`, `fix:`, `refactor:`, `test:`, `docs:`, `build:`, `chore:`).
- Never commit directly to `main`; never force-push; never commit `local.properties`, `build/`, `.gradle/`, `.kotlin/`, `xcuserdata`, or secrets.
- Do not push to a remote unless the user asks.

---

## 10. Always ask first

- Adding or upgrading a dependency.
- Any UI, state, component, icon or copy not present in `designs/marky/`.
- Anything outside the spec + agreed extensions, or any spec ↔ design conflict (see §2).
- Creating, moving or deleting modules beyond the planned migration.
- Destructive git operations.
