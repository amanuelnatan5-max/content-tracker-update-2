# Build and Acceptance Checklist

## Source data validation

- [ ] Read all 4 CSV source calendars before implementation.
- [ ] Parse and display exactly 53 YouTube rows.
- [ ] Parse and display exactly 52 Ethiopian TikTok rows.
- [ ] Parse and display exactly 365 International TikTok rows.
- [ ] Parse and display exactly 365 integrated master rows.
- [ ] Confirm date ranges and stable ordering from 2027-01-01 through 2027-12-31 where applicable.
- [ ] Confirm all 365 English challenge prompts appear exactly as written in the source CSV.
- [ ] Confirm 52 Ethiopian posts are shown on the planned Saturdays only.
- [ ] Confirm 53 YouTube uploads are shown on Fridays.
- [ ] Confirm no optional Ethiopian second-post idea is treated as a required post.
- [ ] Confirm fitness guidance never schedules additional workouts for filming.

## Functionality

- [ ] Home shows the correct date/day and monthly mission.
- [ ] Calendar navigation works across all 12 months.
- [ ] Selecting a date shows the matching integrated daily brief and platform details.
- [ ] Channel filters and search return the right rows.
- [ ] Workflow status can be changed independently per platform item.
- [ ] Published URL, actual publish date and available performance fields can be saved.
- [ ] Custom ideas can be created, edited and deleted.
- [ ] Notes survive app restart.
- [ ] Statuses and metrics survive app restart and app update.
- [ ] Backup export creates a valid file.
- [ ] Restore has a confirmation and restores all locally entered state.
- [ ] Blank metrics are not shown as zero.
- [ ] A missed post can be marked skipped without deleting the planned row.

## UI / quality

- [ ] Dark interface has consistent spacing, legible text and appropriate contrast.
- [ ] Animations are restrained and do not block interaction.
- [ ] No horizontal overflow or clipped content on a standard phone screen.
- [ ] Empty states, errors and confirmation states are useful.
- [ ] App starts without internet access.
- [ ] No ad, analytics, login or social posting permissions are added.

## Build

- [ ] GitHub Actions builds the debug APK from the repository.
- [ ] The workflow uploads `app-debug.apk` as a named artifact.
- [ ] No Android Studio is required for the owner to obtain the APK.
- [ ] README explains exactly where to find and how to install the APK.
- [ ] Claude reports build/test results honestly and does not claim an unrun test passed.
