# LearnVisually AI — Release APK Signing & RV App Store Guide

## Project Summary
- **Primary App (Root `/`):** Native Android app built with **Kotlin, Jetpack Compose, Material 3, and Gradle (Kotlin DSL)**.
  - **App Name:** `LearnVisually AI`
  - **Application ID:** `com.aistudio.learnvisually.kvrpmx`
  - **Version:** `1.0` (`versionCode = 1`)
  - **SDK:** `minSdk = 24`, `targetSdk = 37`, `compileSdk = 37`
  - **Permissions:** `INTERNET`, `ACCESS_NETWORK_STATE` (minimal; PDF upload uses the system document picker)
  - **Integrations:** Firebase AI Logic, Firebase App Check (reCAPTCHA in release), Firebase Firestore (`ai-studio-android-learnvis-a2e1e36e-651b-4603-8dc4-f108d31d8702`), Firebase Auth (Google Sign-In via Credential Manager), Room, DataStore, and native Android Hindi/English Text-to-Speech.
- **Note on Capacitor:** This app is **already a full native Android app**, so Capacitor is not used on the root project (wrapping it in a WebView would remove native Google Sign-In, Room, and TTS). A separate React + Vite web copy also exists in `/web/`.

## Generate a Signed Release APK

1. **Create your private upload keystore (one time — keep it safe for all future updates):**
   ```bash
   keytool -genkeypair -v \
     -keystore my-upload-key.jks \
     -alias upload \
     -keyalg RSA -keysize 2048 -validity 10000
   ```
   > Back up `my-upload-key.jks` and its password securely. **Never commit it to Git** (already ignored by `.gitignore`).

2. **Add the release SHA-1 & SHA-256 fingerprints to Firebase Console:**
   ```bash
   keytool -list -v -keystore my-upload-key.jks -alias upload
   ```
   In **Firebase Console → Project `gen-lang-client-0954156601` → Project Settings → Your Android app (`com.aistudio.learnvisually.kvrpmx`)**, add both SHA-1 and SHA-256 fingerprints so Google Sign-In works in the signed release APK.

3. **Build the signed release APK:**
   ```bash
   export KEYSTORE_PATH="$(pwd)/my-upload-key.jks"
   export STORE_PASSWORD="your-store-password"
   export KEY_PASSWORD="your-key-password"
   ./gradlew :app:assembleRelease
   ```
   *(Or use **Settings → Export APK / AAB** inside AI Studio.)*

4. **Output file & signature check:**
   - **Signed release APK:** `app/build/outputs/apk/release/app-release.apk`
   - **Verify signature before uploading to RV App Store:**
     ```bash
     apksigner verify --print-certs app/build/outputs/apk/release/app-release.apk
     ```

5. **Pre-built test APK:**
   - A debug-signed APK for testing is already built at `.build-outputs/app-debug.apk` (do **not** upload a debug-signed APK to an app store).
