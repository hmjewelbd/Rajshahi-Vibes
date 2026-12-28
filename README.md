# Rajshahi Vibes

Discover. Explore. Enjoy Rajshahi. — Native Android (Kotlin + Jetpack Compose + Material 3) app with Firebase Auth (Google Sign-In), Firestore, bilingual Bengali/English UI (`Hind Siliguri` & `Inter`), Day/Night mode, Universal Search, and Super Admin controls (`hmjewelbd@gmail.com`).

## Automated GitHub Actions Build

This repository includes `.github/workflows/android-ci.yml`:

- **On every push to `main` / `master` or Pull Request:** Automatically compiles the Android project and uploads **`rajshahi-vibes-debug-apk`** as a downloadable artifact in the **Actions** tab.
- **For signed Release APK & AAB (Play Store):** Push a version tag (e.g., `v1.0.0`) or run the workflow manually from the **Actions** tab after adding these GitHub Repository Secrets:
  - `UPLOAD_KEYSTORE_BASE64` — Base64-encoded upload keystore (`.jks`) with key alias `upload`
  - `STORE_PASSWORD` — Keystore password
  - `KEY_PASSWORD` — Key password

> Never commit `.jks` signing keys or real secrets to Git.
