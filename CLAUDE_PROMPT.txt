# MASTER PROMPT — BUILD PROJECT CYPHER CONTENT TRACKER

You are a senior Android engineer, product designer and careful data engineer. You have access to this repository and the attached Project Cypher content plan files. Your task is to turn the supplied Kotlin/Jetpack Compose starter into a complete, reliable, polished Android app called **Project Cypher Content Tracker**.

## First: inspect, do not guess

1. Inspect the entire repository and read `README.md`, this prompt, every file in `docs/`, and every file in `content_plan/`.
2. Inspect the existing Android source, Gradle configuration and GitHub Actions workflow before editing.
3. Treat the four CSV files in `content_plan/` as the authoritative 2027 schedule. The identical CSV assets are also placed in `app/src/main/assets/content_plan/` for runtime loading.
4. Before changing code, report a concise repository assessment and the implementation steps. Then continue with implementation; do not stop after the assessment or ask me to restate requirements.

## Product

Build a native Android mobile app for operating the integrated Project Cypher 2027 content plan. This is a private production dashboard and content calendar. It is not a generic todo app, an English-teaching app, a video editor, a social network or a social auto-publisher.

Read these specs in full and implement them:
- `docs/01_INTEGRATED_CONTENT_PLAN.md`
- `docs/02_APP_SPECIFICATION.md`
- `docs/03_ACCEPTANCE_CHECKLIST.md`

## Required implementation

### A. Real data, not mock data

Load the actual CSV data from the bundled assets. Do not replace the source calendars with sample entries or hardcoded demo topics.

Expected record counts:
- YouTube: 53
- Ethiopian TikTok: 52
- International TikTok: 365
- Integrated master: 365

Use a real CSV parser that correctly handles UTF-8 BOM, quoted commas, escaped quotes and embedded newlines. Validate the counts and expose a safe error state if an asset cannot be parsed. Preserve the exact source text, all dates, all challenge prompts, all hooks and all production instructions.

Use `04_Project_Cypher_Integrated_Master_Calendar_2027.csv` for the daily home/calendar view. Use the platform-specific CSVs for full-detail channel views. Link records by date/day number, not by list position. Do not duplicate a single calendar row as if it were another post.

### B. Full app navigation and screens

Implement the screens and behavior described in `docs/02_APP_SPECIFICATION.md`:

- Home dashboard with today's brief, current monthly mission, channel progress, today's actions and next YouTube episode.
- 2027 month calendar and daily agenda. All 365 days must be navigable.
- Three separate channel views: YouTube, International TikTok and Ethiopian TikTok.
- Searchable content library and custom idea backlog.
- Insights with factual counts and only user-entered performance metrics.
- Settings / local backup and restore.

A day selected before Jan 1, 2027 should show the upcoming launch and the first scheduled day. During 2027, resolve the correct day using the device's local date. After 2027, allow browsing the archived 2027 plan without falsely presenting an old date as today's active challenge.

### C. Production workflow and persistence

Support independent status for each actual channel content item: Planned, In progress, Recorded, Edited / ready, Published, Skipped. Keep workflow state separate from actual publication metadata. Store actual publish date, URL, metrics and notes separately. Do not mark future posts as published.

Use stable IDs based on the source records (for example `YT-2027-01-01`, `INT-001`, `ETH-2027-01-02`, `DAY-2027-01-01`). Store user progress in a durable local repository layer using Room or DataStore. Keep the bundled CSV files immutable and never write status changes into them. App updates must not erase user progress.

Add custom ideas as separate records; never alter the four source calendars. Add JSON backup export and restore. Ask for confirmation before replacing existing local data during restore. Validate incoming backup files and handle malformed data gracefully.

### D. Design quality

Use a premium, cinematic, minimal dark design: midnight / near-black background, layered charcoal surfaces, restrained violet/indigo accent and subtle cyan or mint completion cues. Clear typography, excellent contrast, consistent icons, rounded cards, useful empty states and touch-friendly controls.

Add polished but restrained animations: screen entry, progress updates, expanding details, calendar selection and button feedback. Keep performance smooth, avoid heavy blur, continuous pulsing or visual clutter. Respect reduced-motion settings where feasible. Make every screen work on a narrow Android phone with no horizontal overflow or clipped text.

### E. Build and maintenance

- Keep Kotlin + Jetpack Compose + Material 3.
- Keep the app offline-first and lightweight. Do not add ads, analytics, login, cloud sync or unnecessary permissions.
- Keep the GitHub Actions workflow capable of producing a debug APK. Add or correct Gradle wrapper / setup so the workflow really builds in a clean GitHub Actions runner; do not assume Gradle is preinstalled.
- Do not require me to install Android Studio.
- Add unit tests for CSV parsing, record counts, stable ID mapping and workflow state logic. Add UI smoke coverage if practical.
- Update the README with exact GitHub Actions build and APK installation instructions.
- Do not leave TODO placeholders for core features and do not replace working screens with static mockups.

## Data integrity rules

1. Do not shorten, reorder or rewrite source content.
2. Do not invent dates, titles, prompts, results, research, sources, metrics, links, audience feedback or personal experiences.
3. Ethiopian planning fields stay English. Only an actual future spoken-video script may be generated in natural Amharic.
4. Fitness is an archive of actual training, recovery and ordinary life; never encourage extra exercise for filming.
5. The app must not infer that a planned upload was published. A user action is required.
6. Do not expose or invent the full private English course curriculum.

## Required working process

1. Inspect all files and summarize the initial risks.
2. Implement the core data models, CSV parser and validation first.
3. Implement persistence and status/analytics model.
4. Build navigation, dashboard, calendar and channel screens.
5. Add search, custom ideas, backup and restore.
6. Add and run tests; fix discovered failures.
7. Run the Android debug build or configure the GitHub Actions workflow so it can run. Verify the workflow paths and artifact name.
8. Update README and provide a concise completion report.

## Completion report

At the end, state:
- which screens and features are actually implemented;
- the verified source record counts;
- which tests were run and their actual results;
- whether a debug APK build succeeded (do not claim success if it was not run);
- the exact GitHub Actions steps for downloading the APK;
- any remaining limitations.

Now build the actual app in this repository. Do not stop at a plan, mockup or code snippets.
