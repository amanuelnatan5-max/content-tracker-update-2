# Project Cypher — Integrated 2027 Content Plan

## The central idea

**Project Cypher documents two real transformations over one year: English development and a no-equipment physical transformation.** The point is to show the process with real footage, attempts, setbacks, comparisons and honest reflection—not to present a perfect-life formula or turn the account into a conventional English-teaching channel.

The operating model is **one real life, three publishing routes**:

- **YouTube is the editorial hub:** one English-language documentary every Friday. The weekly story is planned first and is the main narrative of Project Cypher.
- **International TikTok is the daily English experiment:** one numbered English challenge each day, Day 001/365 through Day 365/365. The real attempt is the evidence.
- **Ethiopian TikTok is the weekly local adaptation:** one Saturday post based on the latest Friday YouTube story, spoken naturally in Amharic for Ethiopian viewers. It is adaptation, not a literal translation.
- **Fitness is the second transformation storyline:** capture only real scheduled workouts, recovery and ordinary lifestyle. Never add exercise just to create footage.

The TikToks are not separate content businesses. Use footage and experiences from the same week, then shape them for each platform and audience. Daily English challenge footage may be published during the week and reused in the Friday documentary.

## 2027 cadence

| Channel / stream | Schedule | Planned volume | Language / format |
|---|---:|---:|---|
| YouTube | Every Friday, 2027-01-01 to 2027-12-31 | 53 documentaries | English, long-form |
| International TikTok | Every day, 2027-01-01 to 2027-12-31 | 365 numbered episodes | English, short-form |
| Ethiopian TikTok | Every Saturday, 2027-01-02 to 2027-12-25 | 52 posts | Planning in English; spoken video in natural Amharic |
| Fitness archive | Around real training / recovery and selected checkpoints | As actually happens | Short source clips and monthly comparisons |

The Friday YouTube upload is the weekly master story. Plan its story first, capture the week's English and fitness experiences as source footage, and create the daily English TikTok and Saturday Amharic adaptation from that same reality. The Dec 31 YouTube finale can be adapted for the Ethiopian audience as a New Year follow-up on Jan 1, 2028.

## Monthly English missions

| Month | Mission | Development emphasis |
|---|---|---|
| January | Break the Silence | Starting point, confidence and speaking habit |
| February | Speak Without Preparing | Spontaneous speaking and faster response |
| March | Tell Better Stories | Narrative clarity and storytelling |
| April | Think in English | More direct, faster language retrieval |
| May | Find Your Voice | Pronunciation, voice and natural delivery |
| June | Explain Anything | Vocabulary and clear explanations |
| July | No More Hesitation | Sustained fluency and recovery under pressure |
| August | Become Conversational | Real-world communication and role-play |
| September | Defend Your Ideas | Opinions, reasoning and respectful argument |
| October | Speak Like Yourself | Personality, expression and natural communication |
| November | The Pressure Test | More demanding speaking situations |
| December | The Transformation | Repeat benchmarks and show honest year-end evidence |

The app must display the exact 365 prompts from `03_International_TikTok_365_Day_Calendar.csv`. The table above is only a summary; it must never replace or shorten the source calendar.

## YouTube editorial structure

The exact 53 Friday rows in `01_YouTube_2027_Content_Calendar.csv` are authoritative. The recurring editorial categories are:

1. Fluency and camera practice.
2. Pronunciation and voice.
3. AI and communication.
4. Fitness and self-regulation.
5. Monthly chapter / progress report.

The first episode is the launch and baseline documentary, **“Project Cypher 2027: Two transformations, one year.”** The monthly chapter is integrated into the final Friday episode of each month. The calendar rotates the weekly themes and already specifies each episode's title, central question, story outline, footage to capture, short-form derivatives, Ethiopian adaptation angle and production notes. Publish one long-form video per week—not three separate long-form videos.

## Daily international TikTok episode pattern

Use the exact daily challenge and hook in the CSV. A flexible episode can include:

1. Day number plus a clear question or hook.
2. The actual spontaneous attempt.
3. One honest observation or practical insight, only when it naturally fits.
4. Occasionally, a viewer question or invitation for a future challenge.

Do not force every episode into one rigid length or script. Prefer a real one-take performance when practical. Preserve normal pauses, mistakes and recoveries. Do not memorize or rehearse the challenge performance just to make it look fluent.

## Ethiopian TikTok adaptation

Use the weekly source YouTube story, but rebuild the presentation for Ethiopian viewers. The spoken language should be natural Amharic, not mechanically translated English. Keep all app planning labels, descriptions, prompts and operating instructions in English. The exact weekly post topics, hooks, audience connection ideas and footage reuse notes are in `02_Ethiopian_TikTok_2027_Content_Calendar.csv`.

## Fitness footage and archive rules

The physical transformation is a supporting storyline. Capture a few short clips during a scheduled workout, or record recovery, ordinary food/lifestyle or a real reflection when useful. Keep periodic comparison footage under reasonably consistent conditions. Do not train every day to satisfy the calendar and do not create fake progress. A rest day is valid. Save original footage and do not overwrite the source recording.

## Editorial rules

- Documentary first: actual experience, real attempts, setbacks, evidence and honest reflection.
- Not an English-teaching account and not a generic motivation account.
- Share useful general observations, small exercises or lessons when they genuinely help; do not publish the entire private learning curriculum or all proprietary sequencing and assessment materials.
- Never invent events, results, research, statistics, testimonials or viewer feedback.
- Keep the ending open until the evidence exists. Never announce an outcome before the relevant assessment.
- Protect sleep, actual English practice, training and recovery. The calendar is a guide, not a contract.
- If an upload is missed, record it honestly and continue; do not restart the 365-day project.
- The plan does not guarantee views, fluency, physique changes or monetization.

## Source-of-truth files

The app build kit includes all four source CSV calendars under `content_plan/` and copies them into `app/src/main/assets/content_plan/` for local app loading:

- `01_YouTube_2027_Content_Calendar.csv` — 53 Friday YouTube episodes and their production briefs.
- `02_Ethiopian_TikTok_2027_Content_Calendar.csv` — 52 Saturday Amharic adaptations.
- `03_International_TikTok_365_Day_Calendar.csv` — all 365 daily English challenges.
- `04_Project_Cypher_Integrated_Master_Calendar_2027.csv` — 365 daily rows joining all three channels and the fitness archive.

**The CSV files are the source of truth.** Preserve every original row, challenge prompt, title, hook, date and instruction. If a UI summary conflicts with a CSV row, the CSV wins.
