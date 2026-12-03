# Iron Making Training Module (Android)

Offline training app for Blast Furnace, Sinter, Pellet and Coke Oven plants, with common safety,
animated process visuals, practical procedures, section quizzes, final tests, certificates,
a researched video library and a PSM (Process Safety Management) report builder.

Developed by **Niteen Kumar (NK)**. Package name: `com.nk.ironmakingtraining`.

## What is inside

| Feature | Where |
| --- | --- |
| 5 modules: Common Safety, Coke Oven, Sinter, Pellet, Blast Furnace | `assets/www/data_*.js` |
| Animated plant scenes, zoom-to-area highlight | `assets/www/scenes.js` |
| 18 step-by-step practical procedures with warnings | `procedures` in each data file |
| Quiz for every section and every procedure + final test per plant | `assets/www/quiz.js`, `app.js` |
| Video library (process, safety, PSM) | `assets/www/videos.js` |
| PSM report builder (OSHA 1910.119 14 elements, PHA, 5x5 risk matrix, action plan, photos, PDF) | `assets/www/psm.js` |
| Android shell (WebView, PDF printing, sharing, file picker, back button) | `app/src/main/java/.../MainActivity.java` |

## Build the APK and AAB without installing anything (GitHub, free)

1. Create a free account at github.com and make a new **private** repository.
2. Upload all files of this folder (keep the folder structure, including `.github/workflows/build.yml`).
   On the repository page: *Add file > Upload files*, drag the folder contents, *Commit*.
3. Add the signing secrets (needed for Play Store; optional for testing):
   *Settings > Secrets and variables > Actions > New repository secret* – add
   `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_PASSWORD`, `KEY_ALIAS` from `Signing_Key_Details.txt`.
4. Open the *Actions* tab > *Build APK and AAB* > *Run workflow*. Wait about 5 minutes.
5. Open the finished run and download **Iron_Making_Training_APK_AAB** (a zip with the `.apk` and `.aab`).

### Direct download link for trainees
Create a tag named `v1.0` (*Releases > Draft a new release > Choose a tag: v1.0 > Publish*).
The workflow attaches `Iron_Making_Training.apk` and `.aab` to the release page.
Share the release page link: trainees download the APK directly and install it
(Android asks to allow "Install unknown apps" once).

### Google Play
Upload `Iron_Making_Training.aab` in Play Console. Use `store/play_icon_512.png` and
`store/feature_graphic_1024x500.png` for the listing. Raise `versionCode` in `app/build.gradle` for every update.

## Build with Android Studio (alternative)
Open this folder in Android Studio, let it sync, then *Build > Generate Signed App Bundle / APK*.

## Edit the content
All training text is in plain JavaScript files under `app/src/main/assets/www/`. Change a value,
re-run the GitHub workflow, and you get a new APK. You can also open `index.html` in a browser to preview.

Typical values are for training only. Always follow your plant SOPs and limits.
