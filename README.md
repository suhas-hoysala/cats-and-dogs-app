Cats & Dogs — Web + KMP

This repository contains the original Java game (in `game-java`) and a Kotlin Multiplatform `shared` module with the game core. A Kotlin/JS `frontend` implements a React UI and a Firebase-backed multiplayer prototype using Realtime Database.

Quick start (local development)

1. Install Java 17+ and Gradle (or use the provided Gradle wrapper).
2. Build and run the frontend in development mode (hot-reload):

```bash
./gradlew :frontend:jsBrowserDevelopmentRun
```

3. Build a production bundle which generates static files in `frontend/build/distributions`:

```bash
./gradlew :frontend:jsBrowserProductionWebpack
# then serve the files, e.g.:
python3 -m http.server --directory frontend/build/distributions 8080
```

Embedding as a standard web page

- After running the production build (`browserProductionWebpack`), copy the files from `frontend/build/distributions` to any static web host (GitHub Pages, Netlify, Firebase Hosting). The `index.html` and generated JS will work as a stand-alone page.

Firebase setup

1. Create a Firebase project at https://console.firebase.google.com
2. Enable Realtime Database and Authentication (Anonymous sign-in).
3. In Realtime Database, import or apply the rules in `firebase/rules.json` (these are basic prototype rules requiring `auth != null`).
4. Replace the placeholder `firebaseConfig` in `frontend/src/main/kotlin/com/suhashoysala/game/web/firebase/FirebaseInterop.kt` with your project's config object.

Security note

- The prototype stores round secrets in the Realtime Database as plaintext for simplicity. For production use, avoid storing secrets directly; consider server-side match coordination, ephemeral tokens, or storing hashed secrets and performing comparisons server-side.

Run the JVM game library

- The original Java game sources are available in `game-java`. Build with:

```bash
./gradlew :game-java:build
```

Files of interest

- `shared/` — Kotlin Multiplatform shared game core
- `frontend/` — Kotlin/JS React app and Firebase interop
- `game-java/` — original Java sources packaged as a JVM library
- `firebase/rules.json` — sample Realtime Database rules

Next steps

- Improve UI/UX and polish visuals
- Harden security rules and avoid storing secrets in DB
- Add typed Kotlin externals for Firebase for better type-safety

*** End README
