# Rajshahi Vibes

Discover. Explore. Enjoy Rajshahi. — Native Android (Kotlin + Jetpack Compose + Material 3) app with optional Pro & Super User Google Sign-In, Firestore, bilingual Bengali/English UI (`Hind Siliguri` & `Inter`), Day/Night mode, Universal Search, and Super Admin controls (`hmjewelbd@gmail.com`).

## Automated GitHub Actions APK Build

This repository includes `.github/workflows/android-ci.yml`:

- **On every push to any branch (or manual dispatch):** Automatically compiles the Android project, uploads **`rajshahi-vibes-debug-apk`** as a workflow artifact (30-day retention), **and creates/updates the permanent GitHub Release `rajshahi-vibes-debug-apk`** with the Debug APK attached so it never expires.
  - Download anytime from GitHub → **Releases** → **`rajshahi-vibes-debug-apk`** (or from the **Actions** tab → **Artifacts**).
- **On Pull Requests:** Compiles and verifies the Debug APK as a workflow artifact.
- **Optional Firebase Cloud Sign-In & Firestore in GitHub-built APKs:** If `app/google-services.json` is not committed to GitHub, the CI workflow automatically supplies a build-safe placeholder so the Debug APK compiles cleanly out-of-the-box. To enable live Google Sign-In & Super Admin cloud sync in GitHub-built APKs, add `GOOGLE_SERVICES_JSON` (or `GOOGLE_SERVICES_JSON_BASE64`) in GitHub Secrets.
- **For signed Release APK & AAB (Play Store):** Push a version tag (e.g., `v1.0.0`) or run the workflow manually from the **Actions** tab after adding these GitHub Repository Secrets (**Settings → Secrets and variables → Actions**):
  - `UPLOAD_KEYSTORE_BASE64` — Base64-encoded upload keystore (`.jks`) with key alias `upload`
  - `STORE_PASSWORD` — Keystore password
  - `KEY_PASSWORD` — Key password

> Never commit `.jks` signing keys or real secrets to Git.
