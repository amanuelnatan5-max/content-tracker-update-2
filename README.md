# Project Cypher Content Tracker — Claude Build Kit

This folder contains the actual integrated Project Cypher 2027 content plan, an Android starter project, and the full implementation brief for Claude.

## What is included

- `MASTER_PROMPT_FOR_CLAUDE.md` — the exact instruction to give Claude.
- `docs/01_INTEGRATED_CONTENT_PLAN.md` — concise explanation of the final plan.
- `docs/02_APP_SPECIFICATION.md` — required app screens, features and technical behavior.
- `docs/03_ACCEPTANCE_CHECKLIST.md` — data, functionality and build checks.
- `content_plan/` — the four complete final CSV calendars and original README/manifest.
- `app/src/main/assets/content_plan/` — runtime copies of the four CSVs for the Android app.
- Kotlin + Jetpack Compose Android starter and GitHub Actions workflow.

## The final plan at a glance

- 53 Friday YouTube documentaries (Jan 1–Dec 31, 2027).
- 365 daily English challenge episodes on International TikTok (Jan 1–Dec 31, 2027).
- 52 Saturday Ethiopian TikTok adaptations, planned in English and intended to be spoken in Amharic (Jan 2–Dec 25, 2027).
- One integrated 365-day master calendar joining all channels and the fitness footage/archive actions.

The CSVs are the source of truth. Do not replace them with sample content.

## Use it with Claude

### Recommended workflow when Claude has access to your GitHub repository

1. Create a **new empty GitHub repository** for this app. Since this kit already contains a README, leave GitHub's “Add a README” option **off** when creating the repository.
2. Upload the contents of this kit to the repository root. Keep the `.github/workflows/` folder and `app/src/main/assets/content_plan/` paths exactly as they are.
3. In Claude, open the GitHub-connected workspace/repository and authorize access to this repository.
4. Paste the complete contents of `MASTER_PROMPT_FOR_CLAUDE.md` into Claude. Ask Claude to work directly in the repository and implement the app—not just return a code sample.
5. Review Claude's changes, then have it run or trigger the GitHub Actions build.
6. In GitHub, open **Actions**, open the newest successful **Build Android APK** run, and download the `Project-Cypher-Content-Tracker-APK` artifact. Extract it and install `app-debug.apk` on your phone.

### If you are using Claude chat without repository editing

Upload this ZIP to Claude, paste the contents of `MASTER_PROMPT_FOR_CLAUDE.md`, and ask Claude to return a complete updated project ZIP with every source file included. Do not accept a response consisting only of snippets or screenshots.

## Important build note

The starter is a foundation, not the finished app. Claude must implement the complete specification, verify the four data counts, add tests, and make sure GitHub Actions can build the APK. Android Studio should not be necessary for the owner to download and install the APK.

## Local data / privacy

The intended app runs locally on the phone. Content completion, notes, URLs and performance metrics are private local data. There is no automatic posting to social platforms and no cloud sync in this build brief. Use the in-app backup/restore feature after Claude implements it.
