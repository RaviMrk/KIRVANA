<div align="center">

<img src="docs/screenshots/banner.png" alt="KIRVANA: heart-health companion app for Android" width="100%" />

# KIRVANA

**A heart-health companion app for Android, built with Kotlin and Jetpack Compose.**

![Kotlin](https://img.shields.io/badge/Kotlin-2.2-7F52FF?logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)
![Min SDK](https://img.shields.io/badge/minSdk-24-3DDC84?logo=android&logoColor=white)
![Target SDK](https://img.shields.io/badge/targetSdk-37-3DDC84?logo=android&logoColor=white)
![Status](https://img.shields.io/badge/status-mock%20build-orange)

</div>

---

KIRVANA helps people understand their heart risk, talk to a cardiologist by video and build a daily heart habit.
This repository holds the Android client, built from the design handoff. It runs **entirely on mock data**, so you can
try the full onboarding, sign-up, profile, permissions and Learn flows with no backend.

## Highlights

- **Onboarding**: a welcome screen and a three-step tour with Skip and Back.
- **Sign-up and log-in**: email, phone, Google and Apple, with live password rules and a 6-digit OTP (expiry, resend timer, attempt limit).
- **Guided profile**: four steps (name, age range, sex, preferred language) with a progress stepper.
- **Privacy-first permissions**: location (or a ZIP code instead), HIPAA consent with optional data sharing, and notifications, each explained before it is asked for.
- **Learn library**: articles, videos with captions and transcript, galleries, category filters, search, bookmarks and an adjustable article text size.
- **Accessibility**: semantic headings, content descriptions, large touch targets, and support for the system font scale.

## Screenshots

### Onboarding

<table>
  <tr>
    <td align="center"><img src="docs/screenshots/01_welcome.png" width="200" /><br /><sub>Welcome</sub></td>
    <td align="center"><img src="docs/screenshots/02_tour1.png" width="200" /><br /><sub>Understand your risk</sub></td>
    <td align="center"><img src="docs/screenshots/03_tour2.png" width="200" /><br /><sub>Talk to a cardiologist</sub></td>
    <td align="center"><img src="docs/screenshots/04_tour3.png" width="200" /><br /><sub>Build a daily habit</sub></td>
  </tr>
</table>

### Sign-up and verification

<table>
  <tr>
    <td align="center"><img src="docs/screenshots/05_signup.png" width="200" /><br /><sub>Choose a sign-up method</sub></td>
    <td align="center"><img src="docs/screenshots/06_email_signup.png" width="200" /><br /><sub>Live password rules</sub></td>
    <td align="center"><img src="docs/screenshots/07_otp.png" width="200" /><br /><sub>One-time code</sub></td>
    <td align="center"><img src="docs/screenshots/08_otp_done.png" width="200" /><br /><sub>Email confirmed</sub></td>
  </tr>
</table>

### Profile

<table>
  <tr>
    <td align="center"><img src="docs/screenshots/09_profile_name.png" width="200" /><br /><sub>Name</sub></td>
    <td align="center"><img src="docs/screenshots/10_profile_age.png" width="200" /><br /><sub>Age range</sub></td>
    <td align="center"><img src="docs/screenshots/11_profile_lang.png" width="200" /><br /><sub>Preferred language</sub></td>
    <td align="center"><img src="docs/screenshots/15_all_set.png" width="200" /><br /><sub>All set</sub></td>
  </tr>
</table>

### Permissions and privacy

<table>
  <tr>
    <td align="center"><img src="docs/screenshots/12_location.png" width="200" /><br /><sub>Location</sub></td>
    <td align="center"><img src="docs/screenshots/13_consent.png" width="200" /><br /><sub>HIPAA consent</sub></td>
    <td align="center"><img src="docs/screenshots/14_notifications.png" width="200" /><br /><sub>Notifications</sub></td>
  </tr>
</table>

### Learn

<table>
  <tr>
    <td align="center"><img src="docs/screenshots/16_learn.png" width="200" /><br /><sub>Library</sub></td>
    <td align="center"><img src="docs/screenshots/17_article.png" width="200" /><br /><sub>Article</sub></td>
    <td align="center"><img src="docs/screenshots/19_video.png" width="200" /><br /><sub>Video with captions</sub></td>
    <td align="center"><img src="docs/screenshots/20_search.png" width="200" /><br /><sub>Search</sub></td>
  </tr>
</table>

## Tech stack

| Area | Choice |
| --- | --- |
| Language | Kotlin 2.2 |
| UI | Jetpack Compose (BOM 2026.02), Material 3, Inter font |
| Navigation | Navigation Compose 2.9 |
| State | ViewModel + `StateFlow`, Kotlin coroutines |
| Persistence | DataStore Preferences (article text size) |
| Dependency injection | Manual `AppContainer`, no framework |
| Build | Android Gradle Plugin 9.4, Gradle version catalog |
| Testing | JUnit 4, coroutines-test, Compose UI tests |

## Project structure

```
app/src/main/java/com/example/kirvana/
├── core/          Clock and motion helpers
├── data/          Mock repositories: auth, content, session, prefs, models
├── di/            AppContainer (manual dependency wiring)
├── domain/        Validation rules (email, password, phone formatting)
├── feature/
│   ├── entry/        Welcome screen and onboarding tour
│   ├── auth/         Sign-up, log-in, OTP, password reset
│   ├── profile/      Four-step profile
│   ├── permissions/  Location, consent, notifications
│   ├── learn/        Library, article, video, gallery, search
│   └── main/         Bottom-navigation shell and placeholder tabs
├── navigation/    Routes and root nav graph
└── ui/            Theme tokens and shared components
```

## Getting started

**Requirements:** Android Studio (recent stable) with its bundled JDK, and an emulator or device running Android 7.0 (API 24) or later.

```sh
git clone https://github.com/RaviMrk/KIRVANA.git
cd KIRVANA
```

Open the project in Android Studio and run the `app` configuration, or build from the command line using the JDK bundled with Android Studio:

```sh
export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home"
./gradlew :app:assembleDebug              # build the debug APK
./gradlew :app:testDebugUnitTest          # JVM unit tests
./gradlew :app:lintDebug                  # lint
./gradlew :app:connectedDebugAndroidTest  # UI tests (needs a running emulator or device)
```

Install the APK with `adb install -r app/build/outputs/apk/debug/app-debug.apk`. The package name is `com.example.kirvana`.

## Trying the mock flows

| Flow | How it behaves |
| --- | --- |
| **OTP** | The valid code is `482735`. Three wrong tries lock the code, a code expires after 10 minutes, and Resend unlocks after 60 seconds. |
| **Log in** | Any well-formed email with any non-empty password succeeds. |
| **Google / Apple** | Always succeeds; no SDKs are integrated. |
| **Password reset** | Always reports "sent". |
| **Persistence** | The session is not kept across launches. Only the article text size is stored (DataStore). |
| **Learn content** | Served from in-memory `MockContent`. The Mental Wellbeing category is intentionally empty. |
| **Home, Check, Account tabs** | Placeholders. |
| **Terms / Privacy links** | Placeholder URLs on `kirvana.example`. |

## Roadmap before release

- [ ] Connect a real backend for auth, OTP and content.
- [ ] Replace `ic_google_g.xml` and `ic_apple_logo.xml` with the official brand assets (currently redrawn).
- [ ] Add the final welcome-screen hero image (currently a grey placeholder).
- [ ] Get product and legal sign-off on the legal, consent, ZIP and privacy-sheet copy.
- [ ] Show error UI on the sign-up failure path (unreachable with the mock).
- [ ] Restore the OTP destination after process death (empty with the mock repository).
- [ ] Replace the placeholder Terms and Privacy URLs with the real pages.
- [ ] Build the Home, Check and Account tabs.

---

<div align="center">
<sub>Built with Kotlin and Jetpack Compose.</sub>
</div>
