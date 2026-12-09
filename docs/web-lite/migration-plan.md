# Lite → KMP web migration plan

Status: in progress on `refactor/lite`. Read `GLOSSARY.md` and `docs/adr/0001-web-dom-compose-html-over-core.md` first. Steps 0 (docs), 1 (`:core`), 2 (Share Code), 3 (Selection), 4 (settings) and 5a (M3E spike) are done, and Step 5 (`:webApp`) is in progress; iOS linking and iOS tests still need CI (macOS).

Build environment needed: JDK 21 (Corretto) plus the Android SDK (API 37) for `:shared`/`:core`, and macOS + Xcode for the iOS targets. If a machine lacks them, push a branch and let CI verify.

## Context
magic-pinecone-lite is a Flutter web app (course search, course detail, timetable, share links, settings) plus a Python pipeline that publishes static JSON to `<semester>` branches. Flutter web loads slowly and its canvas text input misbehaves with the iOS search bar. Both problems come from canvas rendering, which Compose wasm shares. Goal: rebuild Lite as a DOM-rendered Kotlin web app that reuses mpc-compose logic, then replace Flutter Lite at the same URL.

## Decisions (from grilling)
- Rendering: DOM via **Compose HTML (Kotlin/JS)**. No Compose wasm, no Flutter.
- Scope: **course selection only**: search, filters, course detail, Timetable, Selection, Share Code, settings. Nothing that needs a campus session, and no Portal shortcuts.
- Data: same raw GitHub JSON (already used by `data/dataSource/StaticRemoteCourseDataSource.kt`). Pipeline out of scope. Browser HTTP cache only, no IndexedDB.
- Share Codes: existing Lite codes/URLs must decode unchanged. The codec lives in `:core` because the **native Compose apps will also get share links later**. Record this in the glossary (Share Code entry) and the ADR so there's only ever one codec.
- CI time: **measure first**, then decide on fixes (no speculative restructuring).
- Domain: **Selection** (one auto-saved working set, web) ≠ **Plan** (explicitly saved, native `CoursePlan`).
- Sharing depth: view models are shared (search, Selection, settings); the web UI only renders state.
- Settings: same AppSettings repository interface; DataStore on native, localStorage on web.
- Home: new **`:core`** module in mpc-compose, built ready to extract (explicitApi, no deps on `:shared`, no Compose UI/Room/DataStore/Calf). **`:webApp`** sits next to androidApp/iosApp. Split core into its own repo when a real external consumer appears.
- JS/TS consumers of core: uncertain → no `@JsExport` surface now (adding it later doesn't break anything; noted in the ADR).
- Web UI kit: **M3E (`@m3e/web`, Lit Web Components)** used only through thin Kotlin `Mpc*` wrappers (≈10: search field, segmented/button group, chip, bottom sheet, nav bar, list item, button, progress, radio, dialog), version pinned. Theming: Mpc tokens → M3E `--md-sys-*` CSS variables (third token resolver after Android M3 / iOS UIKit), light/dark via `prefers-color-scheme`, M3 values derived from Lite's seed blue. Fallback for missing pieces: Material Web, or a hand-built primitive. Calf stays in `:shared` (it's Compose UI, so it can't run in Compose HTML). Astryx was ruled out: it's React-only.
- Tokens: Compose HTML cannot use Compose `material3`/`foundation`/`ui`, Calf or `material-icons-extended`. Put the raw token values in `:core` with no Compose UI types; native themes convert them to Compose types, web to CSS variables. Icons on web: Material Symbols.
- Web app shape: client-side SPA (like React), static files on Pages. `index.html` ships a static loading skeleton so first paint doesn't wait for the bundle.
- Cutover: Flutter Lite stays live until feature parity, then one switch at the same Pages URL, reading the same localStorage key.

## Steps
0. **Docs** (mpc-compose): `GLOSSARY.md` (Course, Semester, Selection, Plan, Share Code, Timetable) and `docs/adr/0001-web-dom-compose-html-over-core.md` (why not wasm/Flutter, the `:core` boundary, the split trigger, open JS-export question, M3E behind wrappers + Material look on iOS Safari, Compose HTML getting less JetBrains investment than wasm).
1. **Create `:core`** (work on a branch, never on `main`) (KMP: androidLibrary, iosArm64, iosSimulatorArm64, `js(IR) { browser() }`; `explicitApi()`). Move the packages as-is, keeping their names to avoid churn: `domain/model`, `domain/search`, `domain/schedule`, the course-related `domain/repository` interfaces, `data/dto`, `data/mapper/dto`, `data/dataSource/StaticRemoteCourseDataSource`, `CourseSearchViewModel`, `CoroutineFailure`. Deps: coroutines, serialization, datetime, ktor core/content-negotiation, lifecycle-viewmodel, kermit, metro runtime. `:shared` gets `api(projects.core)`; Room repos (`LocalCoursePlanRepository`, `DefaultCourseRepository` caching) stay in `:shared`.
   - First check every moved file for Compose UI, Room, DataStore or Calf imports, and pull those out behind interfaces. `checkDesignTokens` stays in `:shared`.
   - Done. Also moved: `CourseDataSource`, `CourseSearchUiState` (the view model's state), and the `normalizeCompatibility` actuals (plus a JS one). Things learned:
     - Metro ignores `internal` contributions from another module, so `StaticRemoteCourseDataSource`, `CourseDataSource`, the DTOs and their mappers are public (`DefaultCourseRepository` in `:shared` uses them).
     - Kotlin/JS applies `base` to the root project, so the root `check` task now comes from the `base` plugin instead of being registered.
     - The iOS framework exports `:core` so Swift keeps the same type names.
     - Test sources don't cross modules: `ScheduleTestSupport` moved with the schedule tests, and `ScheduleFormattersTest` in `:shared` builds its own course.
     - `:core:jsBrowserTest` needs a Chrome; on NixOS run it inside `nix-shell -p chromium` with `CHROME_BIN=$(which chromium)`.
2. **Share Code in core**: port `magic-pinecone-lite/app/lib/features/course_selection/data/course_share_codec.dart` and `course_share_url.dart` to Kotlin. Golden tests reuse cases from `app/test/data/course_share_url_test.dart`, plus codes generated by the current Flutter build.
   - Done: `org.mpc.domain.share.ShareCode` and `ShareLink` in `:core`. Golden codes came from running Lite's Dart codec (`nix-shell -p dart`). Differences from Lite:
     - Codes holding a number that isn't a 5-digit Serial No (Lite packs any 17-bit value) are rejected as malformed, because `CourseSerialNo` requires 5 digits. Real data never has them.
     - Links don't end in a bare `#`.
     - `ShareLink` takes the Semester and URLs as strings instead of reading a global semester constant.
3. **Selection in core (Q18: Selection = native draft)**: move `CoursePlanViewModel` + `CoursePlanDraftStore`/`CoursePlanUiState` + `CoursePlanRepository` to `:core`; no separate SelectionViewModel. Web provides a localStorage `CoursePlanRepository` that saves on every toggle (as a Share Code, under Lite's key). Diff behaviour against Lite's `course_selection_controller.dart` and its test. Rename `CoursePlanDraftStore` → `SelectionStore` later, in its own PR. Fix the hard-coded semester `"115-1"` (read `semester.txt` like Lite).
   - Done, with one correction: Lite doesn't read `semester.txt` (the sync workflow deletes it before publishing). It hard-codes `courseDataSemester = '115-2'`. Decision: one `CURRENT_SEMESTER` constant in `:core` (`domain/model/CurrentSemester.kt`), bumped by hand each Semester, used by both view models, the iOS bridge and Swift (`CurrentSemesterKt.CURRENT_SEMESTER`). Native moved from 115-1 to 115-2, so `BundledAcademicTermRepository` gained 115-2 (2027-02-15 to 2027-06-06, from NCU's 115 calendar).
   - Correction (found in Step 5): Lite does **not** save on every toggle. A toggle marks the Selection unsaved, 儲存 stores it, 還原 brings back the stored one, a shared link opens as a 預覽 that only 儲存 keeps, and 分享 is off while there are unsaved changes. Native Compose also saves explicitly (the app bar's 儲存). So the draft store now tracks `hasUnsavedChanges` and `isPreview`, and `CoursePlanViewModel` gained `previewSharedCourses` and `discardChanges`.
   - Lite stores only Serial Nos (as a Share Code), so the localStorage `CoursePlanRepository` resolves them to courses through `CourseRepository`, dropping any the catalog no longer has.
4. **Settings split**: `AppSettingsRepository` interface + `AppSettingsViewModel` → core; DataStore impl stays in `:shared`.
   - Done. The view model used to catch DataStore's `IOException`, so `:core` now has `SettingsWriteException`: repositories throw it when the store can't be written (the DataStore one wraps `IOException`; the web one will wrap localStorage quota errors).
5-UI. **Web UI decisions** (after the first spike):
   - Components copy the Compose app one-to-one (androidApp `CoursePlanningScreen`, `CourseCatalogScreen`, `CourseFilterSheet`, and `:shared` `CourseCard`, timetable, `SelectedCoursesBottomSheet`, `CourseDetailsBottomSheet`, `SettingsScreen`). Labels come from the same formatters, now in `:core` (`presentation/formatting`).
   - Layout follows Lite's responsive behaviour: sheets turn into dialogs on wide screens, and wide screens show search and timetable side by side.
   - Two tabs only, 搜尋 / 課表 (Compose's `CoursePlanningView`, a button-group switcher), hidden when both panes show. Settings is always an icon button at the top right of the app bar, opening a sheet or dialog. There's no settings tab.
   - Settings content: Compose's preferences (`SettingsScreen`: 外觀, 課表配色; no Portal section since Lite has no campus sign-in), then Lite's 隱藏週末 switch (`m3e-switch`, default on: 只顯示週一到週五 / 顯示整週, the timetable shows Monday to Friday only; needs a new `AppSettings` field in `:core`), followed by Lite's sections in Lite's order: 專案資訊 (name, version, summary, feature list), 追蹤神奇松果 & GDGoC NCU (GitHub, Instagram, Facebook), 特別感謝 (OpenTPI, Course Finder Fetcher) and the MIT license footer. Copy the text from `magic-pinecone-lite/app/lib/features/settings`.
   - Breakpoints are standard web ones (Tailwind defaults): under 768px (`md`) sheets; from 768px dialogs; from 1024px (`lg`) the split view.

   | Compose | Web (`Mpc*` wrapper over M3E) | Under 768px | From 768px |
   |---|---|---|---|
   | `SearchBarDefaults.InputField` + filter `BadgedBox` | `m3e-search-bar` with a native `<input>`, `m3e-icon-button` + `m3e-badge` | same | same |
   | `CourseFilterChipRow` (`InputChip`) | `m3e-input-chip` row | same | same |
   | `CourseFilterSuggestionList` (`ListItem`) | `m3e-list` / `m3e-list-item` | same | same |
   | `CourseCard` (custom `Surface`) | `MpcCourseCard`: `m3e-card` + `m3e-button` | same | same |
   | `SectionPicker` (`ButtonGroup`) | `m3e-button-group` of toggle `m3e-button`s | shown | hidden from 1024px |
   | `CourseFilterSheet` (`ModalBottomSheet`, `SegmentedButton`, `FilterChip`) | `m3e-segmented-button`, `m3e-filter-chip` | `m3e-bottom-sheet` | `m3e-dialog` |
   | `CourseDetailsBottomSheet` | details content | `m3e-bottom-sheet` | `m3e-dialog` |
   | `SelectedCoursesBottomSheet` | list content | `m3e-bottom-sheet` | `m3e-dialog` |
   | `SettingsScreen` (`RadioButton`s) | `m3e-radio-group` | `m3e-bottom-sheet` | `m3e-dialog` |
   | `CircularProgressIndicator` | `m3e-circular-progress-indicator` | same | same |
5a. **M3E spike** (throwaway, before the real screens): Compose HTML page containing the M3E search field, button group, chips, bottom sheet, nav bar and list, themed from tokens. Check on a real iPhone (Safari): typing, Chinese IME, the keyboard pushing the sheet up, scroll. Record bundle size (gz). Decide fallbacks per component, then write the `Mpc*` wrappers.
   - Done (branch `spike/m3e`, not merged). Bundle 591 KB gz against Flutter Lite's 875 KB. Fixes found on the iPhone, now in `:webApp`:
     - `renderComposable` appends to `#root`, so the static skeleton must be removed first or it stays under the app.
     - M3E toggle buttons flip themselves on click; re-tapping the selected tab left none selected.
     - M3E gives disabled text buttons a container, and its badge `for` anchoring lands outside the search bar.
     - Segmented buttons need equal-width segments, and sheets open at content height (`detents="fit"`), matching Compose.
     - On dynamic values, `x.asDynamic()` compiles to a JS call and throws; use the dynamic value directly.
5. **`:webApp`** (Kotlin/JS, `org.jetbrains.compose.html:html-core`, ktor-client-js, `npm("@m3e/web")` pinned): in-memory `CourseRepository`, localStorage `SelectionStore` (same key as `course_selection_storage_web.dart`) and settings, share-URL read and clean (mirror `course_share_url_cleaner_web.dart`). Screens: search using a native `<input type="search">`, local/advanced/class-time filters, course detail, Timetable, settings. Design tokens become CSS variables generated from the `:core` token values.
   - First pass done:
     - Module layout: `ui/mpc` holds the M3E imports and the `Mpc*` wrappers, the only code that names M3E elements. `data` holds `WebCourseRepository` (catalog in memory, one download per Semester), `LocalStorageCoursePlanRepository` (Lite's key and format), `LocalStorageSettingsRepository` and `BrowserShareLink`.
     - Flows: search, filters, the course card, Lite's save / 還原 / 預覽 / 分享 flow, other-Semester links refused, and settings persisted (Lite kept them in memory, so there's nothing to migrate).
     - `:core` gained `installCourseJson()` and the course card's text helpers, now shared with `:shared`.
     - A Playwright smoke test (outside the repo for now) covers those flows. Bundle 608 KB gz.
     - Share links copy over plain http too (falls back from `navigator.clipboard` to a selection copy).
     - Course detail: `:core` `courseDetailsLoadStates` (shared with `:shared`) feeds the full details sheet.
     - Filter sheet as in Compose: 篩選 and 時段 side by side in a wide dialog, tabs on phones; 老師 / 系所 / 學院 searchable checklists; the slot grid paints by tap or drag with `SlotStroke`, now in `:core`. Picker rows draw their checkbox in CSS: 846 teachers with an `m3e-checkbox` each took 850 ms to show, 140 ms without.
     - Timetable as in Compose: blocks span their periods, colours by category (with the legend) or shuffled, following `TimetableColorMode`; Lite's 衝堂 chip in the header; overlapping courses share the column side by side. `CourseTimetableBlock` and the colour assignment moved from `:shared` to `:core`, which also gained `conflictSlotCount()` and `toTimetableLanes()` (with tests) and the Material swatch values (`MaterialTimetableSwatches`), now used by Android and the web. Rows have a fixed height, so long titles clip instead of stretching the grid.
     - Lite's icons and manifest: the pinecone (by Jui-Ting Wu, credited in settings) replaces Lite's Flutter placeholder icon; manifest copied from Lite.
   - Parity pass against Lite (code comparison, December 2026), closing the gaps it found:
     - Paging, 50 per page as in Lite, replacing a 100-result cap that hid the rest of a filter-only browse. `:core` `page()` clamps the index, so a list that shrinks under the page shows its last page. A new keyword or filter starts again at page 1; a refresh or a Selection edit keeps the page; a page change scrolls to the top.
     - Lite's 檢視選項 as two chips in the filter dialog (不衝堂, 已加入課表), applied by `:core` `filterBySelection()` over the whole result rather than Lite's one page. A selected course stays under 不衝堂 unless it clashes with another selected one; a course without class times never conflicts.
     - 重新整理 in the app bar and 重試 after a failed load: `CourseSearchViewModel.refresh()` keeps the results up (`CatalogRefresh`), and the web's `refreshCatalog` revalidates past the browser cache. The summary line shows 更新於, 更新中… or 更新失敗，保留目前結果.
     - Ktor's browser engine throws `Error("Fail to fetch")`, which `rethrowIfCancellationOrFatal` used to rethrow as fatal, so offline failures escaped uncaught on the web. `isFatal()` is now per platform and false on JS.
     - Design tokens: `:core` `DesignTokens.kt` holds the seed colour, spacing and corner values and the Material role behind each Mpc colour and type role. `:shared` and Android's theme read them; the web emits `--mpc-*` CSS properties (`DesignTokensCss.kt`) that the stylesheet uses. Three web surfaces with no Mpc role (surface-container, -highest, tertiary) still read `--md-sys-color-*`.
   - Still to do: Step 6 (CI build and deploy), the real-iPhone check, and the final parity check at cutover.
6a. **CI baseline** (before adding web): use `gh run list/view --json` on `build.yml` to get per-job and per-step durations for recent PR runs (Android, iOS on macOS: Kotlin/Native + xcodebuild), plus a `--scan` or `--profile` run of the slowest Gradle step. Report the numbers and the candidate fixes to the user, who picks. Candidates: path filters with always-reporting required checks (must stay compatible with `.github/rulesets/main-required-checks.json` / `docs/ci.md`), caching `~/.konan` and the Kotlin/JS yarn/node store, the `setup-gradle` cache provider (currently `basic`), a separate Ubuntu web job.
   - Done. Baseline from 10 PR runs: iOS median 14.8 min (the Gradle simulator-test step 7–14 min, xcodebuild 2–4 min), Android median 4.2 min. About 5 min of each iOS run was Kotlin/Native downloading its toolchain into `~/.konan`. Picked: cache `~/.konan` in the iOS job, keyed on the Kotlin version. Measured on `refactor/lite`: the simulator-test step went from 16.6 min (cache miss) to 4.5 min, and the iOS job from 22 to 10 min; the cache is 462 MB (it holds Kotlin/Native's compiled platform-library caches too, not just the download). Caches are scoped to the branch that saved them and its descendants, so `main` fills its own on its first run. The other candidates wait for new numbers.
6. **CI**: mpc-compose workflow builds `:webApp:jsBrowserDistribution` (preview artifact). At cutover it deploys to magic-pinecone-lite Pages through a deploy token.
7. **Cutover**: check parity against the Lite feature list, switch Pages, delete the Flutter `app/` and its workflows from the lite repo (pipeline and data branches stay), update both READMEs.

## Verification
- `./gradlew :core:allTests :shared:check` (jsTest, iosSimulatorArm64Test, android host tests).
- Share Code golden tests pass in Kotlin. Manually open old Lite share URLs in the new build.
- `./gradlew :webApp:jsBrowserDevelopmentRun`, then a Playwright smoke test (search → add → timetable → share link → reload keeps Selection).
- Real iPhone Safari: search typing, Chinese IME, keyboard/scroll behaviour.
- Lighthouse first paint and bundle size, new vs current Flutter Lite.
