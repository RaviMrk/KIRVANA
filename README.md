# KIRVANA (Android, mock build)

KIRVANA is a heart-health companion app. This repository holds the Android client (Kotlin, Jetpack Compose, Material 3)
built from the design handoff, running entirely on mock data: onboarding tour, sign-up / log-in (email, phone, Google,
Apple), OTP verification, profile steps, location / consent / notification permissions, and the Learn tab
(articles, videos, galleries, search, bookmarks, article text size).

## Build and run

Use the JDK bundled with Android Studio (JBR):

```sh
export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home"
./gradlew :app:assembleDebug            # build the debug APK
./gradlew :app:testDebugUnitTest        # JVM unit tests
./gradlew :app:lintDebug                # lint
./gradlew :app:connectedDebugAndroidTest  # instrumented/UI tests (needs a running emulator or device)
```

Install and launch from Android Studio, or `adb install -r app/build/outputs/apk/debug/app-debug.apk`.
Package: `com.example.kirvana`.

## Mock behaviour

- **OTP**: the valid code is `482735`. Three wrong tries lock the code, a code expires after 10 minutes, and Resend is available after 60 seconds.
- **Log in**: any well-formed email plus any non-empty password succeeds.
- **Google / Apple sign-in**: always succeeds; no SDKs are integrated.
- **Password reset**: always reports "sent".
- **Persistence**: the session is not persisted across launches. Only the article text size is stored (DataStore).
- **Learn content**: in-memory `MockContent`. The Mental Wellbeing category is intentionally empty.
- **Terms / Privacy links**: placeholder URLs (`kirvana.example`).
- **Home, Check and Account tabs**: placeholders.

## Before release

- Replace `ic_google_g.xml` and `ic_apple_logo.xml` with the official brand assets (currently redrawn).
- Legal, consent, ZIP and privacy-sheet copy needs product / legal sign-off.
- The sign-up failure path is silent (unreachable with the mock); wire error UI when a real backend is added.
- After process death, the OTP screen shows an empty destination with the mock repository.
- Replace the placeholder Terms / Privacy URLs (`https://kirvana.example/terms`, `https://kirvana.example/privacy`) with the real pages.
