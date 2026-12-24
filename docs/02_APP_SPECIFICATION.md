# Project Cypher Content Tracker — App Specification

## Product objective

Build a polished, working Android app that makes the integrated 2027 plan usable every day. It is a private production dashboard and calendar—not a social network, video editor, English tutor or generic task app.

## Platform and build constraints

- Native Android application.
- Kotlin + Jetpack Compose + Material 3.
- Keep the existing application package/namespace unless there is a concrete reason to change it.
- Build a debug APK through GitHub Actions. The owner does not want to install Android Studio.
- The app must work offline after installation. No account, cloud service, analytics SDK, ads, or required network permissions.
- Persist completion and user-added data locally; app updates must not erase existing progress.
- Keep the app lightweight and responsive. Avoid unnecessary libraries, heavy visual effects and complicated setup.

## Required navigation

Use a bottom navigation bar or an equally clear mobile navigation pattern:

1. **Home** — today's briefing and progress overview.
2. **Calendar** — 2027 month view and day-by-day agenda.
3. **Channels** — YouTube, International TikTok and Ethiopian TikTok views.
4. **Library** — search all planned episodes/challenges and custom ideas.
5. **Insights** — completion and entered performance metrics.

Settings / backup can live in a top-right menu.

## Home dashboard

Show:
- Project Cypher identity and the current date.
- Current 2027 day number when the date falls in 2027; otherwise show the nearest upcoming or most recent planned day clearly.
- Current monthly English mission.
- Today's exact English challenge, original prompt and public hook.
- Today's YouTube action and the next Friday episode title/date.
- Whether an Ethiopian TikTok post is scheduled today; show the Amharic spoken-language note and the source episode when it is a publish day.
- Today's fitness footage/archive instruction.
- Separate progress cards for the three channels: completed / total and next scheduled publish.
- One-tap actions to open today's brief and update its workflow status.

Do not display fabricated streaks, views or performance. Use planned counts until the owner enters actual values.

## Calendar and daily briefing

- Render all 365 dates of 2027 from the integrated master CSV.
- Support month navigation, date selection and a compact agenda/list view.
- Use subtle visual markers for YouTube Fridays, Ethiopian TikTok Saturdays, monthly checkpoints and the daily English challenge.
- A selected day must show all matching original content in readable sections:
  - English TikTok: day label, exact challenge prompt, public hook, documentary angle, reflection, source YouTube anchor, recording/editing notes and audience prompt.
  - YouTube: episode date/title, central story question, outline, footage requests, AI/communication thread, production note and publish metadata when relevant.
  - Ethiopian TikTok: only when scheduled, show the working English title, hook, story angle, audience connection, reuse footage and intended spoken language (Amharic).
  - Fitness: exact footage/archive instruction from the integrated master row.
  - Monthly checkpoint: show exact checkpoint instruction when present.
- Add per-item notes and links without modifying the original source wording.

## Channel views

**YouTube**
- Display all 53 Friday episodes.
- Filter by month and episode type.
- Show the exact story brief, footage capture notes and status.
- Provide fields for actual publish date, published URL, views, average view duration/retention and notes.

**International TikTok**
- Display all 365 numbered episodes in order.
- Preserve exact challenge prompt, hook, reflection angle and YouTube anchor.
- Provide actual status, published URL, views, average watch time/completion and notes.
- Easy previous/next day navigation.

**Ethiopian TikTok**
- Display all 52 weekly posts.
- Clearly label spoken language as Amharic while keeping planning text English.
- Provide actual status, published URL, views, comments/shares and notes.
- Keep optional second-post ideas optional; do not turn them into required posts.

## Workflow and status rules

Keep workflow status separate from the fact that something actually went live. At minimum support:
- Planned
- In progress
- Recorded
- Edited / ready
- Published
- Skipped (with an optional reason)

Also store actual publish state/date/URL independently. A future plan must never appear published automatically. A video can be edited but not published. A missed post can be marked skipped without deleting it or restarting the plan.

For the integrated daily row, provide a daily completion state or checklist, but keep each platform's workflow independent so posting one channel does not mark another complete.

## Search and idea library

- Search exact titles, hooks, challenge prompts, story questions, descriptions and notes.
- Filter by platform, month, episode type, English mission, weekday and workflow status.
- Add, edit and delete user-created ideas in a separate custom backlog.
- Do not edit or delete any of the 4 source calendars.
- Optional “pick a planned item” may select a not-yet-published item from the current filter; never select an item already marked published.

## Insights and metrics

Show factual summaries based only on user-entered data:
- planned, recorded, edited and published counts by channel;
- scheduled versus actually published counts;
- number of daily English challenges completed;
- views / retention / watch time / comments / shares where the user enters them;
- monthly completion comparison and channel-level summaries.

Do not infer success from a single metric and do not invent missing values. Clearly distinguish blank data from zero. Keep charts simple and readable.

## Local storage and backup

- Seed read-only calendar content from the four CSV assets on first launch.
- Store user progress, statuses, notes, URLs, actual publish dates, metrics and custom ideas locally.
- Prefer a small robust local persistence layer (Room or DataStore with a repository); use stable keys.
- On app update, preserve progress. Never reinitialize user progress merely because the calendar is parsed again.
- Provide JSON backup export and restore. Provide CSV export for progress/metrics if practical.
- Include a confirmation before replacing existing progress during restore.

## Design direction

- Visual identity: premium, cinematic, minimal dark workspace.
- Background: deep near-black / midnight navy; surfaces: layered charcoal or slate.
- Accent: restrained electric violet / indigo with a small cyan or mint highlight for positive completion.
- Strong hierarchy, readable typography, rounded cards, soft elevation and consistent icons.
- Use clear status chips, progress rings/bars and date indicators.
- Add smooth but restrained Compose animations: screen/content fade-and-slide on entry, progress animation, expandable detail cards, button press feedback and calendar selection transitions.
- Avoid flashy neon everywhere, constant pulsing, expensive blur effects, excessive gradients and excessive motion.
- Add support for reduced-motion/system animation settings where feasible.
- Design for a phone first; no clipped text, tiny controls or horizontal overflow. Keep scrolling smooth on a mid-range phone.

## Content integrity rules

- All calendar data and planning instructions remain in English.
- Ethiopian TikTok spoken script, when the app later generates one, may be natural Amharic. Do not translate planning labels into Amharic.
- Never translate English daily challenge prompts or silently paraphrase source fields.
- Never generate fictional personal experiences, progress, workout sessions, audience comments or performance numbers.
- The full private English course/system must not be reconstructed from the public content plan.
- Do not add a feature that posts automatically to social platforms. The owner will publish manually.
