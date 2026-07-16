# muscleBook 💪🎵

muscleBook is an offline fitness tracker for Android with a built-in workout music player.

## Features
- **Log** — workout type, duration, calories, note; today's totals at a glance
- **Weekly goal** — set a minutes target, watch the progress bar fill (tap the card to edit)
- **Streaks** — 🔥 consecutive-day streak counter to keep you motivated
- **Templates** — save "Running 30min" once, then one-tap log it from a chip
- **History** — card list with delete, plus **CSV export** (share/save your full log)
- **Charts** — toggle 7-day / 30-day views: calories bar chart + active-minutes line chart, weekly totals, and personal records (longest workout, best day, streak)
- **Music** — plays audio files stored on your phone with play/pause/next/prev; music keeps playing while you log workouts or browse charts
- **Home screen widget** — today's workouts/minutes/calories, updates when you log
- **Dark mode** — follows your system theme

Data is stored locally on-device. The only permission requested is audio-file access, and only when you open the Music tab.

## Build the APK in the cloud (GitHub Actions)

1. Create a new repository on GitHub (public or private).
2. Push this project:
   ```bash
   git init
   git add .
   git commit -m "muscleBook"
   git branch -M main
   git remote add origin https://github.com/YOUR_USERNAME/YOUR_REPO.git
   git push -u origin main
   ```
3. Open the repo → **Actions** tab. The **Build APK** workflow runs automatically on push (or trigger it manually via *Run workflow*).
4. When it finishes (~3-5 min), open the run → **Artifacts** → download **muscleBook-debug-apk**.
5. Unzip, copy `app-debug.apk` to your phone, and install (enable "Install unknown apps" if prompted).

## Notes
- Debug APK — fine for personal use; Play Store would need a signed release build.
- Min Android 7.0 (API 24), target Android 14 (API 34).
- Music player uses on-device files (MP3 etc.), not streaming services.
- Charts powered by MPAndroidChart.
