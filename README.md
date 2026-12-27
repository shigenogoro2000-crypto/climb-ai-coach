# Climb AI Coach — Android observer prototype

This package contains an Android Studio starter app and a Python draft/strategy API prototype built from the supplied `Climb Hero Database.xlsx`, the official Climb manual, and the user's 720×1600 Android screenshots.

## What is implemented

- Imported all 40 Icon records and their 30 source columns from the workbook's `Patch 5.1` sheet into `backend/app/data/heroes_patch_5_1.json`.
- Encoded the official 20-action draft structure: 3 bans per team, 3 picks per team, 2 additional bans per team, then 2 final picks per team.
- Added legal-draft validation and explainable heuristic pick/ban rankings.
- Added a `/tactics/reference` endpoint containing the eleven tactics controls seen in the screenshots. It records the values observed in one current configuration and the four option lists visible in the expanded selector screenshot.
- Added an expandable Android overlay and user-consented MediaProjection foreground service.
- Added on-device Google ML Kit text recognition and a Climb-specific parser for:
  - `BAN PHASE` / `PICK PHASE` and the `x/20` action counter;
  - `Your ban`, `Enemy ban`, `Your pick`, `Enemy pick` labels when visible;
  - the visible countdown;
  - Icon names present in the picker grid;
  - the team tactics screen and the eleven displayed setting values.
- Bundled the 40 Icon names for local text matching.
- Added a match-history CSV template and source-grounded documentation.

## Important limitations in this build

1. The submitted draft screenshot shows the first ban action and the available-Icon picker. It does not show enough post-selection states to confirm how picked/banned Icons appear elsewhere in the UI. The OCR parser therefore reports visible Icon names but does **not** call them confirmed picks/bans.
2. The exact Blue/Red side marker is not unambiguous in the submitted draft screenshot. The app will need a one-time side selection or another reference screen before side-specific recommendations.
3. The final seven tactics selectors do not have their full option lists captured yet. Their currently selected values are transcribed from the screenshot only.
4. Android-to-server transport and live recommendation rendering are not connected yet. The Python API runs independently.
5. The Android project has not yet been built or tested on the itel P70. Open it in Android Studio, sync Gradle and build before installing.
6. Opponent pick predictions are heuristic candidates, not calibrated probabilities. Match results help evaluate the strategy but draft-by-draft history is much more useful for learning opponent tendencies.

## Privacy and controls

- Screen capture starts only after the user explicitly grants Android's MediaProjection permission.
- OCR runs locally using the bundled ML Kit model. Captured frames and OCR text are not uploaded in this prototype.
- The assistant only observes and recommends. It never taps, picks, bans, or controls the game.
- Observation can be stopped from the app.

## Open the Android project

1. Open the `android` folder in Android Studio.
2. Allow Gradle sync and build the `app` configuration.
3. Connect the itel P70 with USB debugging enabled.
4. Launch Climb AI Coach and grant `Display over other apps` and screen-capture permission when prompted.
5. Switch to Climb. The overlay should report when a draft or team-tactics screen is recognized.

## Run the backend

See `backend/README.md`. API endpoints include `/health`, `/heroes`, `/draft/analyze`, `/strategy/analyze` and `/tactics/reference`.

See `docs/screens-observed.md` for what the supplied screenshots actually establish and `docs/architecture.md` for the staged data flow.
