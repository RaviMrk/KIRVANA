# KIRVANA Android (Mock Data) Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Tracks A–D are independent. Use superpowers:dispatching-parallel-agents to run them at the same time once Phase 0 is merged. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Build all 43 designed KIRVANA screens (Entry, Account, Verify, Profile, Permissions, Learn) as a native Android app in Kotlin + Jetpack Compose + Material 3. The app runs on mock data only, with no backend.

**Architecture:** A single `:app` module (package `com.example.kirvana`). It has one Navigation Compose `NavHost` using string routes, and one feature package per flow. Each package has stateless screens, a `ViewModel` exposing `StateFlow`, and its own `NavGraphBuilder` extension. All data comes from in-memory mock repositories (`MockAuthRepository`, `MockContentRepository`) and a `SessionStore`, wired through a hand-written `AppContainer`. Only the reading text size is persisted, in DataStore. Shared design tokens and components live in `ui/theme` and `ui/components`, so the four feature tracks can be built in parallel without touching each other's files.

**Tech Stack:** Kotlin 2.2, AGP 9.4 (built-in Kotlin), Compose BOM 2026.02, Material 3, Navigation Compose 2.9, Lifecycle ViewModel/Runtime Compose, DataStore Preferences, material-icons-extended, Inter font. Tests use JUnit4, kotlinx-coroutines-test, and Compose UI Test.

**Spec:** `/Users/raviparmar/Downloads/design_handoff_kirvana_android/README.md`. The design canvas is `design/KIRVANA v2 Blue.dc.html` (open it in Chrome; every frame has a `data-screen-label`). The starter tokens are in `compose/*.kt`.

## Global Constraints

- Mock data only: no network calls, no Google/Apple SDKs, no SMS or email backend. System permission dialogs (coarse location, `POST_NOTIFICATIONS`) are real.
- The mock OTP code is `482735`. Any other 6 digits count as a wrong code. Users get 3 tries, a code lives 10 minutes, and resend has a 60 s cooldown.
- Package and namespace stay `com.example.kirvana`. minSdk 24, target and compile SDK 37.
- Single light theme. No dark mode, no dynamic colour. Base frame is 360 × 800 dp. Design px = dp, and font px = sp.
- All colours, type, spacing and radii come from `ui/theme` tokens (`KColors`, `KTypography`, `KTextExtras`, `Dimens`, `KShapes`). No raw hex in feature code.
- Copy is final. Use it verbatim from the design canvas, with apostrophes, "·" and "–" exactly as in the source (the source uses straight apostrophes).
- Use one `PrimaryButton` per screen, pinned at the bottom. A disabled CTA always shows a `disabledReason` line.
- Status is never shown by colour alone. Always pair it with an icon and text.
- Minimum touch target is 48 dp. Text containers use `heightIn(min = …)`, never fixed heights. Support 200% font scale: grids drop to 1 column when `fontScale ≥ 1.5`.
- When `ANIMATOR_DURATION_SCALE == 0`, the ECG line and the skeleton pulse are static (`rememberAnimationsEnabled()`).
- TalkBack:
  - The OTP is a single semantic field.
  - Timers and OTP results use polite live regions, and the timer is announced at most every 30 s.
  - Toggles expose their state in text.
- Validation: email is checked on blur only. Password rules tick live. Never show an error before the user leaves the field.
- Insets: `KirvanaRoot`'s Scaffold uses `contentWindowInsets = WindowInsets(0)` and doesn't pass its padding to the NavHost. Each screen applies `statusBarsPadding()` itself. Screens without the bottom nav pad the navigation bar through `BottomActionBar` or `navigationBarsPadding()`. The Learn list adds 80 dp of bottom content padding to clear the bottom nav.
- Bottom navigation (Home, Check, Learn, Account) appears only after onboarding, and only on the 4 tab routes. Detail screens hide it.

## Review Focus

1. **Pasted or autofilled OTP with extra characters** (`"482 735"`, `"Your code is 482735"`, 9 digits). The field should keep the first 6 digits only. *Pinned in Task 5 (OtpField test) and Task 13 (VM `onCodeChange` filtering test).*
2. **Rotation or process death on the OTP screen.** The countdowns must not reset. Remaining time is derived from the stored `expiresAtMs` and `resendAtMs` timestamps against the `Clock`, not from a decrementing counter. *Pinned in Task 13 (SavedStateHandle restore test).*
3. **Third wrong code.** It must lock the code. Verify can't be pressed again, and the CTA becomes "Send a new code". Sending a new code resets the tries to 3. *Pinned in Task 4 (MockAuthRepository) and Task 13 (OtpViewModel).*
4. **System Back inside the 4-step profile.** Back goes to the previous step, not out of the flow, and the entered values survive. Back on step 1 leaves the screen. *Pinned in Task 15 (ProfileViewModel back test + BackHandler).*
5. **Permission edge cases.** On Android ≤ 12 there is no notification permission dialog, and "Allow notifications" just moves on. When a permission is denied or permanently denied, the app must still advance and never get stuck. *Pinned in Task 16 / Task 18 (PermissionsViewModel result tests + manual check on API 30 and 34 emulators).*

## Execution map

| Phase | Tasks | Runs | Depends on |
|---|---|---|---|
| Phase 0 — Foundation | 1 Setup · 2 Theme · 3 Validation · 4 Data layer | sequential (4 ∥ 5–6 after 2) | — |
| Phase 0 — Components | 5 Form & action · 6 Selection/nav/content | after Task 2 (+3, +4 for cards) | 2, 3, 4 |
| Phase 0 — Navigation | 7 Nav skeleton + stubs + main tabs | last in Phase 0 | 1–6 |
| **Track A — Entry** | 8 Splash/Welcome · 9 Tour | **parallel** | Phase 0 |
| **Track B — Account & Verify** | 10 Auth VM/Create/Login · 11 Email · 12 Phone · 13 OTP · 14 Forgot | **parallel** (sequential inside) | Phase 0 |
| **Track C — Profile & Permissions** | 15 Profile · 16 Location · 17 Consent · 18 Notifications/All set | **parallel** | Phase 0 |
| **Track D — Learn** | 19 List · 20 Article/Text size · 21 Video · 22 Gallery | **parallel** | Phase 0 |
| Phase 3 — Integration | 23 E2E happy paths · 24 Accessibility & motion audit · 25 Final review | sequential | A–D |

### Screen → task coverage

| Screens | Task |
|---|---|
| S-01 Splash, S-02 Welcome (+ privacy sheet) | 8 |
| S-03a/b/c Tour | 9 |
| S-04 Create account, S-05 Log in | 10 |
| S-06a/b/c Email sign-up | 11 |
| S-07a Phone, S-07b Country picker | 12 |
| S-08a–e SMS OTP, S-08f Email OTP | 13 |
| S-09a Forgot password, S-09b Check email | 14 |
| S-10a–d Profile | 15 |
| S-11 Location | 16 |
| S-12a/b Consent (+ Learn more detail) | 17 |
| S-13 Notifications, S-14 All set | 18 |
| S-15a/b/c Learn list / loading / empty | 19 |
| S-16a/b Article, S-16c Text size | 20 |
| S-17 Video | 21 |
| S-18 Gallery | 22 |
| Home / Check / Account tabs (not designed → placeholders) | 7 |

### Parallel dispatch (after Phase 0 is merged)

Send each track to its own agent in a single message, with one track per agent. Each agent gets:
- its track section of this plan
- the **Shared Contract** appendix
- this rule: *edit only `feature/<your package>/`, your own graph file and your own tests. You may add new `res/drawable/ic_*.xml` files, but don't edit existing ones.*

Once all four report back, run `./gradlew :app:testDebugUnitTest :app:assembleDebug`, fix any conflicts (normally only new drawables), and start Phase 3.

### Cross-section notes (read before executing)

Each section was written against the Shared Contract. These are the places where sections extended the contract or touch each other:

- **Task 1 owns the manifest and the window background.** Task 1 adds `ACCESS_COARSE_LOCATION` and `POST_NOTIFICATIONS`, so Tasks 16 and 18 only need to confirm they are there. Task 8 adds `screen_background` to `colors.xml` and sets `android:windowBackground` in `themes.xml`. That is the only shared resource a track edits.
- **`MainTab.kt` and `core/Motion.kt`.** Task 6 creates `MainTab.kt` if it doesn't exist yet, so `KBottomNav` compiles, and Task 7 overwrites it with the final version. `core/Motion.kt` comes from Task 1.
- **`KTextField` semantics.** The visible label is hidden from TalkBack, and the field carries `contentDescription = label`. Tests find fields with `hasContentDescription(label) and hasSetTextAction()`, not by label text.
- **`PrimaryButton` disabled semantics.** The button exposes them, and several tests rely on `assertIsNotEnabled()`.
- **`Article.heroCaption`.** Task 4 adds it, and Task 20 reads it. **`Article.pullQuote`** is stored without quote marks, and the article screen adds them.
- **Contract extensions.** These signatures were added by the sections and are binding:
  - `GoogleButton`/`AppleButton(compact = false)`
  - `RadioRow(bordered = true)`
  - `MainTab.fromRoute()`
  - `KirvanaRoot(navController = rememberNavController())`
  - `OtpViewModel(…, handle: SavedStateHandle)`
  - `OnboardingViewModel(savedStateHandle)`
  - `sealed interface PermissionResult` (with `Zip(code)`)
  - `AllSetViewModel`
  - `PasswordResetViewModel`
  - the `feature/learn` `BookmarkStore`
- **Graph files are rewritten task by task inside a track.** Track C runs 16 → 17 → 18 in order, Track D runs 19 → 20, then 21 ∥ 22. Track A runs 8 → 9. Track B runs 10 → 14 in order, and Task 14 holds the final `AuthGraph.kt`.
- **Copy written for undesigned states** needs product or legal sign-off before release:
  - consent "Learn more" legal text
  - the ZIP dialog
  - the privacy sheet
  - extra email and phone error and disabled-reason branches
  - placeholder Terms and Privacy URLs `https://kirvana.example/...`
- **Task 7's `KirvanaRootTest`** clicks through stub labels. Once Tracks A–D replace the stubs, Task 23 replaces that test with real end-to-end tests.

### File structure

```
app/src/main/java/com/example/kirvana/
├── KirvanaApp.kt · MainActivity.kt
├── di/AppContainer.kt
├── core/Clock.kt · Motion.kt
├── ui/theme/  Color · Type · Dimens · Theme · Shadow
├── ui/components/  buttons, fields, OTP, chips, tiles, alerts, top bar, bottom nav, cards, skeleton, illustration…
├── domain/validation/  PasswordRules · EmailValidator · PhoneFormatter
├── data/model · data/session · data/auth · data/content · data/prefs
├── navigation/  Routes · MainTab · NavExt · KirvanaRoot · StubScreen
└── feature/
    ├── main/        Home/Check/Account placeholders + MainGraph
    ├── entry/       Track A
    ├── auth/        Track B
    ├── profile/     Track C
    ├── permissions/ Track C
    └── learn/       Track D
```

### Navigation graph

```
splash → welcome ─┬─ tour ──────────────┐
                  └─ login ◄──┐         ▼
                     │  │     └── create_account ─┬─ Google/Apple ──────────────┐
                     │  └─ forgot_password → check_email          │             │
                     │                    ├─ email_signup → otp/EMAIL ─┐       │
                     ▼                    └─ phone (+country sheet) → otp/SMS ─┤
                   main(home)                                              ▼
            profile (4 steps) → location → consent (→ consent_detail) → notifications → all_set
                                                                                    │
                       main: home · check · learn · account  ◄──────────────────────┘
                       learn → article/{id} · video/{id} · gallery/{id}   (bottom nav hidden)
```

---


## Phase 0 — Foundation (sequential)

Phase 0 turns the Android Studio template into a buildable skeleton that every track builds on: dependencies, fonts and assets (Task 1), the design tokens (Task 2), pure validation logic (Task 3), mock data and DI (Task 4), shared components (Tasks 5–6, written in a separate section) and a navigation skeleton made of clickable stubs (Task 7).
Run order: 1 → 2 → then **Task 4 and Tasks 5–6 in parallel** (Task 3 can run alongside them too; it only needs Task 1) → Task 7 last, because it needs `KBottomNav` and `ScreenTitle`/`SecondaryButton`/`InfoLine` from Tasks 5–6.
Phase 0 is done when `./gradlew :app:assembleDebug :app:testDebugUnitTest` passes and the app can be clicked from the splash stub through to Home.

All commands below run from the project root `/Users/raviparmar/AndroidStudioProjects/KIRVANA`.

---

### Task 1: Project setup (git, dependencies, fonts, assets, Application, clock and motion helpers)

**Files:**
- Modify: `.gitignore`
- Modify: `gradle/libs.versions.toml`
- Modify: `app/build.gradle.kts`
- Modify: `app/src/main/AndroidManifest.xml`
- Create: `app/src/main/res/font/inter_regular.ttf`, `inter_medium.ttf`, `inter_semibold.ttf`, `inter_bold.ttf` (binary, downloaded)
- Create: `app/src/main/res/drawable/doctor.webp` (copied)
- Create: `app/src/main/java/com/example/kirvana/KirvanaApp.kt`
- Create: `app/src/main/java/com/example/kirvana/core/Clock.kt`
- Create: `app/src/main/java/com/example/kirvana/core/Motion.kt`
- Create: `app/src/test/java/com/example/kirvana/testutil/FakeClock.kt`
- Create: `app/src/test/java/com/example/kirvana/testutil/MainDispatcherRule.kt`
- Delete: `app/src/test/java/com/example/kirvana/ExampleUnitTest.kt`, `app/src/androidTest/java/com/example/kirvana/ExampleInstrumentedTest.kt`
- Test: `app/src/test/java/com/example/kirvana/testutil/FakeClockTest.kt`, `app/src/test/java/com/example/kirvana/core/MotionTest.kt`

**Interfaces:**
- Consumes: nothing (first task).
- Produces:
  - `interface Clock { fun now(): Long }` and `object SystemClock : Clock` in `com.example.kirvana.core`
  - `@Composable fun rememberAnimationsEnabled(): Boolean` in `com.example.kirvana.core` (false when Settings → Accessibility → Remove animations is on, i.e. `ANIMATOR_DURATION_SCALE == 0f`; updates live)
  - `internal fun isAnimatorScaleEnabled(scale: Float): Boolean`
  - `class KirvanaApp : Application()` registered via `android:name=".KirvanaApp"` (Task 4 adds `lateinit var container: AppContainer`)
  - Test helpers: `class FakeClock(var nowMs: Long = 0L) : Clock { fun advance(ms: Long) }`, `class MainDispatcherRule(val dispatcher: TestDispatcher = StandardTestDispatcher()) : TestWatcher()`
  - Gradle libraries available to all later tasks: navigation-compose, lifecycle-viewmodel-compose, lifecycle-runtime-compose, material-icons-extended, datastore-preferences, kotlinx-coroutines-test, compose ui-test.
  - Resources: `R.font.inter_regular|inter_medium|inter_semibold|inter_bold`, `R.drawable.doctor`.

**Acceptance (from spec):**
- Fonts: Inter 400/500/600/700 bundled in `res/font`.
- `assets/doctor.webp` is available as the Welcome hero (`R.drawable.doctor`).
- Motion: respect `Settings.Global.ANIMATOR_DURATION_SCALE == 0` (Remove animations), which stops the ECG and the skeleton pulse. Every animated component asks `rememberAnimationsEnabled()`.
- Location is asked as coarse (`ACCESS_COARSE_LOCATION`). Notifications are asked with `POST_NOTIFICATIONS` on Android 13+. Both permissions are declared in the manifest.
- The project is under git with conventional commits.

- [ ] **Step 1: Write the failing test**

First, snapshot the untouched template so every later diff is reviewable:

```bash
cd /Users/raviparmar/AndroidStudioProjects/KIRVANA
git init
git status --short | head -50   # check: no build/, .gradle/ or local.properties listed
```

The existing `.gitignore` already ignores `.gradle`, `/build`, `local.properties`, `/captures`, `.cxx` and IDE caches. Add the Kotlin 2.x compiler cache folder and commit the baseline:

```bash
printf '.kotlin/\n' >> .gitignore
git add -A
git commit -m "chore: import Android Studio Compose template"
```

Now write `app/src/test/java/com/example/kirvana/testutil/FakeClockTest.kt`:

```kotlin
package com.example.kirvana.testutil

import com.example.kirvana.core.Clock
import org.junit.Assert.assertEquals
import org.junit.Test

class FakeClockTest {

    @Test
    fun startsAtGivenTime() {
        val clock: Clock = FakeClock(nowMs = 1_000L)
        assertEquals(1_000L, clock.now())
    }

    @Test
    fun defaultsToZero() {
        assertEquals(0L, FakeClock().now())
    }

    @Test
    fun advanceMovesTimeForward() {
        val clock = FakeClock()
        clock.advance(60_000L)
        clock.advance(500L)
        assertEquals(60_500L, clock.now())
    }

    @Test
    fun nowMsIsWritable() {
        val clock = FakeClock()
        clock.nowMs = 42L
        assertEquals(42L, clock.now())
    }
}
```

And `app/src/test/java/com/example/kirvana/core/MotionTest.kt`:

```kotlin
package com.example.kirvana.core

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MotionTest {

    @Test
    fun zeroScaleMeansAnimationsOff() {
        assertFalse(isAnimatorScaleEnabled(0f))
    }

    @Test
    fun anyOtherScaleMeansAnimationsOn() {
        assertTrue(isAnimatorScaleEnabled(1f))
        assertTrue(isAnimatorScaleEnabled(0.5f))
        assertTrue(isAnimatorScaleEnabled(10f))
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

```bash
./gradlew :app:testDebugUnitTest --tests "com.example.kirvana.testutil.FakeClockTest" --tests "com.example.kirvana.core.MotionTest"
```

Expected: FAIL at `compileDebugUnitTestKotlin` with `Unresolved reference 'Clock'`, `Unresolved reference 'FakeClock'` and `Unresolved reference 'isAnimatorScaleEnabled'`.

- [ ] **Step 3: Implement**

**Step 3a — `gradle/libs.versions.toml`** (replace the whole file). Versions were checked against Google Maven / Maven Central on 2026-10-15. Lifecycle stays on 2.10.0 on purpose: 2.11.0 requires Compose runtime 1.11, which is newer than the Compose BOM 2026.02.01 (UI 1.10.4, Material3 1.4.0) and would mix Compose versions. `material-icons-extended` has no version because the BOM pins it (1.7.8). kotlinx-coroutines-test stays on 1.10.2, the last line built for Kotlin 2.2.

```toml
[versions]
agp = "9.4.1"
coreKtx = "1.19.1"
junit = "4.13.2"
junitVersion = "1.3.0"
espressoCore = "3.7.0"
lifecycle = "2.10.0"
activityCompose = "1.13.0"
kotlin = "2.2.10"
composeBom = "2026.02.01"
navigationCompose = "2.9.8"
datastore = "1.2.1"
coroutines = "1.10.2"

[libraries]
androidx-core-ktx = { group = "androidx.core", name = "core-ktx", version.ref = "coreKtx" }
junit = { group = "junit", name = "junit", version.ref = "junit" }
androidx-junit = { group = "androidx.test.ext", name = "junit", version.ref = "junitVersion" }
androidx-espresso-core = { group = "androidx.test.espresso", name = "espresso-core", version.ref = "espressoCore" }
androidx-lifecycle-runtime-ktx = { group = "androidx.lifecycle", name = "lifecycle-runtime-ktx", version.ref = "lifecycle" }
androidx-lifecycle-runtime-compose = { group = "androidx.lifecycle", name = "lifecycle-runtime-compose", version.ref = "lifecycle" }
androidx-lifecycle-viewmodel-compose = { group = "androidx.lifecycle", name = "lifecycle-viewmodel-compose", version.ref = "lifecycle" }
androidx-activity-compose = { group = "androidx.activity", name = "activity-compose", version.ref = "activityCompose" }
androidx-navigation-compose = { group = "androidx.navigation", name = "navigation-compose", version.ref = "navigationCompose" }
androidx-datastore-preferences = { group = "androidx.datastore", name = "datastore-preferences", version.ref = "datastore" }
kotlinx-coroutines-test = { group = "org.jetbrains.kotlinx", name = "kotlinx-coroutines-test", version.ref = "coroutines" }
androidx-compose-bom = { group = "androidx.compose", name = "compose-bom", version.ref = "composeBom" }
androidx-compose-ui = { group = "androidx.compose.ui", name = "ui" }
androidx-compose-ui-graphics = { group = "androidx.compose.ui", name = "ui-graphics" }
androidx-compose-ui-tooling = { group = "androidx.compose.ui", name = "ui-tooling" }
androidx-compose-ui-tooling-preview = { group = "androidx.compose.ui", name = "ui-tooling-preview" }
androidx-compose-ui-test-manifest = { group = "androidx.compose.ui", name = "ui-test-manifest" }
androidx-compose-ui-test-junit4 = { group = "androidx.compose.ui", name = "ui-test-junit4" }
androidx-compose-material3 = { group = "androidx.compose.material3", name = "material3" }
androidx-compose-material-icons-extended = { group = "androidx.compose.material", name = "material-icons-extended" }

[plugins]
android-application = { id = "com.android.application", version.ref = "agp" }
kotlin-compose = { id = "org.jetbrains.kotlin.plugin.compose", version.ref = "kotlin" }
```

**Step 3b — `app/build.gradle.kts`** (replace the whole file; AGP 9 has built-in Kotlin, so there is still no `kotlin-android` plugin):

```kotlin
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.example.kirvana"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.kirvana"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
    }
    testOptions {
        unitTests {
            // ViewModels may touch android.util.Log / Uri in JVM tests; return defaults instead of throwing.
            isReturnDefaultValues = true
        }
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.datastore.preferences)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)

    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.kotlinx.coroutines.test)

    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
```

**Step 3c — Inter fonts.** Download into a throwaway folder, copy the four weights with Android-legal names (lowercase + underscore), then delete the download:

```bash
mkdir -p /tmp/kirvana-inter app/src/main/res/font
curl -L -o /tmp/kirvana-inter/Inter-4.1.zip https://github.com/rsms/inter/releases/download/v4.1/Inter-4.1.zip
unzip -o -j /tmp/kirvana-inter/Inter-4.1.zip \
  "extras/ttf/Inter-Regular.ttf" "extras/ttf/Inter-Medium.ttf" \
  "extras/ttf/Inter-SemiBold.ttf" "extras/ttf/Inter-Bold.ttf" \
  -d /tmp/kirvana-inter
cp /tmp/kirvana-inter/Inter-Regular.ttf  app/src/main/res/font/inter_regular.ttf
cp /tmp/kirvana-inter/Inter-Medium.ttf   app/src/main/res/font/inter_medium.ttf
cp /tmp/kirvana-inter/Inter-SemiBold.ttf app/src/main/res/font/inter_semibold.ttf
cp /tmp/kirvana-inter/Inter-Bold.ttf     app/src/main/res/font/inter_bold.ttf
rm -rf /tmp/kirvana-inter
ls -l app/src/main/res/font   # expect 4 files, ~410–420 KB each
```

**Step 3d — Welcome hero photo:**

```bash
cp "/Users/raviparmar/Downloads/design_handoff_kirvana_android/assets/doctor.webp" app/src/main/res/drawable/doctor.webp
```

**Step 3e — `app/src/main/java/com/example/kirvana/KirvanaApp.kt`:**

```kotlin
package com.example.kirvana

import android.app.Application

/**
 * Application entry point. Task 4 adds `lateinit var container: AppContainer`
 * and creates it in onCreate().
 */
class KirvanaApp : Application()
```

**Step 3f — `app/src/main/AndroidManifest.xml`** (replace the whole file: adds the two permissions and `android:name`):

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:tools="http://schemas.android.com/tools">

    <!-- S-11: coarse, while-in-use location only -->
    <uses-permission android:name="android.permission.ACCESS_COARSE_LOCATION" />
    <!-- S-13: runtime permission on Android 13+ -->
    <uses-permission android:name="android.permission.POST_NOTIFICATIONS" />

    <application
        android:name=".KirvanaApp"
        android:allowBackup="true"
        android:dataExtractionRules="@xml/data_extraction_rules"
        android:fullBackupContent="@xml/backup_rules"
        android:icon="@mipmap/ic_launcher"
        android:label="@string/app_name"
        android:roundIcon="@mipmap/ic_launcher_round"
        android:supportsRtl="true"
        android:theme="@style/Theme.KIRVANA">
        <activity
            android:name=".MainActivity"
            android:exported="true"
            android:label="@string/app_name"
            android:theme="@style/Theme.KIRVANA"
            android:windowSoftInputMode="adjustResize">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />

                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
    </application>

</manifest>
```

**Step 3g — `app/src/main/java/com/example/kirvana/core/Clock.kt`:**

```kotlin
package com.example.kirvana.core

/** Wall-clock source. Inject it so tests can control time with FakeClock. */
interface Clock {
    /** Milliseconds since the Unix epoch. */
    fun now(): Long
}

object SystemClock : Clock {
    override fun now(): Long = System.currentTimeMillis()
}
```

**Step 3h — `app/src/main/java/com/example/kirvana/core/Motion.kt`:**

```kotlin
package com.example.kirvana.core

import android.content.Context
import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode

/** Settings → Accessibility → "Remove animations" sets the animator scale to exactly 0. */
internal fun isAnimatorScaleEnabled(scale: Float): Boolean = scale != 0f

private fun Context.readAnimationsEnabled(): Boolean {
    val scale = Settings.Global.getFloat(
        contentResolver,
        Settings.Global.ANIMATOR_DURATION_SCALE,
        1f,
    )
    return isAnimatorScaleEnabled(scale)
}

/**
 * True unless the user turned on "Remove animations". Use it to stop the ECG trace,
 * the skeleton pulse and any other decorative motion. Updates live if the setting changes.
 * Always true in Compose previews.
 */
@Composable
fun rememberAnimationsEnabled(): Boolean {
    val inspectionMode = LocalInspectionMode.current
    val context = LocalContext.current
    var enabled by remember(context, inspectionMode) {
        mutableStateOf(if (inspectionMode) true else context.readAnimationsEnabled())
    }
    DisposableEffect(context, inspectionMode) {
        if (inspectionMode) return@DisposableEffect onDispose { }
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                enabled = context.readAnimationsEnabled()
            }
        }
        context.contentResolver.registerContentObserver(
            Settings.Global.getUriFor(Settings.Global.ANIMATOR_DURATION_SCALE),
            false,
            observer,
        )
        onDispose { context.contentResolver.unregisterContentObserver(observer) }
    }
    return enabled
}
```

**Step 3i — `app/src/test/java/com/example/kirvana/testutil/FakeClock.kt`:**

```kotlin
package com.example.kirvana.testutil

import com.example.kirvana.core.Clock

/** Manually driven clock for JVM tests. Independent of coroutine virtual time. */
class FakeClock(var nowMs: Long = 0L) : Clock {
    override fun now(): Long = nowMs
    fun advance(ms: Long) {
        nowMs += ms
    }
}
```

**Step 3j — `app/src/test/java/com/example/kirvana/testutil/MainDispatcherRule.kt`:**

```kotlin
package com.example.kirvana.testutil

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.rules.TestWatcher
import org.junit.runner.Description

/**
 * Swaps Dispatchers.Main for a test dispatcher so viewModelScope works in JVM tests.
 * Use `runTest(mainDispatcherRule.dispatcher) { ... }` so the VM and the test share one scheduler.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class MainDispatcherRule(
    val dispatcher: TestDispatcher = StandardTestDispatcher(),
) : TestWatcher() {
    override fun starting(description: Description) {
        Dispatchers.setMain(dispatcher)
    }

    override fun finished(description: Description) {
        Dispatchers.resetMain()
    }
}
```

**Step 3k — remove template example tests:**

```bash
git rm app/src/test/java/com/example/kirvana/ExampleUnitTest.kt app/src/androidTest/java/com/example/kirvana/ExampleInstrumentedTest.kt
```

- [ ] **Step 4: Run tests to verify they pass**

```bash
./gradlew :app:testDebugUnitTest --tests "com.example.kirvana.testutil.FakeClockTest" --tests "com.example.kirvana.core.MotionTest"
./gradlew :app:assembleDebug
```

Expected: `BUILD SUCCESSFUL`. 6 tests pass (4 in FakeClockTest, 2 in MotionTest), and `app/build/outputs/apk/debug/app-debug.apk` exists. If Gradle reports a dependency resolution error, open the module in Android Studio, run *File → Sync Project with Gradle Files* and read the exact coordinate it names.

- [ ] **Step 5: Manual check**

Install the debug build (`./gradlew :app:installDebug`). The template "Hello Android!" screen still shows; that is expected until Task 2/7. In Android Studio, open `res/font/inter_bold.ttf` and check that the preview renders, and open `res/drawable/doctor.webp` and check that the cardiologist photo shows. Run `adb shell dumpsys package com.example.kirvana | grep -E "COARSE|POST_NOTIFICATIONS"` and check that both permissions are listed.

- [ ] **Step 6: Commit**

```bash
git add .gitignore gradle/libs.versions.toml app/build.gradle.kts app/src/main/AndroidManifest.xml \
  app/src/main/res/font app/src/main/res/drawable/doctor.webp \
  app/src/main/java/com/example/kirvana/KirvanaApp.kt app/src/main/java/com/example/kirvana/core \
  app/src/test/java/com/example/kirvana/testutil app/src/test/java/com/example/kirvana/core
git commit -m "chore(setup): add dependencies, Inter fonts, doctor asset, KirvanaApp, Clock and motion helpers"
```

---

### Task 2: Theme tokens (colours, type, dimens, shapes, shadows)

**Files:**
- Modify (replace contents): `app/src/main/java/com/example/kirvana/ui/theme/Color.kt`
- Modify (replace contents): `app/src/main/java/com/example/kirvana/ui/theme/Type.kt`
- Modify (replace contents): `app/src/main/java/com/example/kirvana/ui/theme/Theme.kt`
- Create: `app/src/main/java/com/example/kirvana/ui/theme/Dimens.kt`
- Create: `app/src/main/java/com/example/kirvana/ui/theme/Shadow.kt`
- Modify: `app/src/main/java/com/example/kirvana/MainActivity.kt` (switch to `KirvanaTheme`; Task 7 replaces it fully)
- Test: `app/src/androidTest/java/com/example/kirvana/ui/theme/KirvanaThemeTest.kt`, `app/src/test/java/com/example/kirvana/ui/theme/ShadowSpecTest.kt`

**Interfaces:**
- Consumes: `R.font.inter_regular|inter_medium|inter_semibold|inter_bold` (Task 1).
- Produces (package `com.example.kirvana.ui.theme`):
  - `object KColors { Primary, PrimaryPressed, PrimaryContainer, PrimaryContainerAlt, Accent, AccentContainer, Ink, InkDeep, OnSurfaceVariant, Outline, FieldBorder, OutlineVariant, Surface, ScreenBackground, Success, SuccessContainer, Warning, WarningContainer, Error, ErrorContainer, DisabledContainer, OnDisabled }`
  - `val Inter: FontFamily`, `val KTypography: Typography`, `object KTextExtras { WelcomeHero, Wordmark, OtpDigit, ArticleLarge, ArticleXL }`
  - `object Dimens { IconToLabel, InGroup, ScreenMargin, SectionBreak, MinTouch, PrimaryButtonHeight, SecondaryButtonHeight, FieldHeight, ChipHeight, OtpBoxHeight, TopBarHeight, BottomNavHeight, AgeTileHeight }`
  - `object KShapes { Input, Card, FeatureCard, Sheet, Pill }`
  - `@Composable fun KirvanaTheme(content: @Composable () -> Unit)`
  - `enum class KShadow { Feature, BlueFeature, BottomNav, Small }`, `fun Modifier.kShadow(kind: KShadow, shape: Shape): Modifier`
  - `internal data class KShadowSpec(val offsetY: Dp, val blur: Dp, val color: Color)`, `internal fun KShadow.spec(): KShadowSpec`

**Acceptance (from spec):**
- Colours exactly as in the README token table, including `inkDeep #16181D` (device frame, mock only). Single light theme: no dark mode, no dynamic colour.
- Type scale: Display 32/40/500 −0.03em; screen titles 28/36/500 −0.025em; Headline 24/32; Title 20/28; Card title 18/26; Body large 18/27/400; Body 16/24; Button 17/500; Label 14/20/500; Helper 14/20/400; Wordmark 18/700 +0.14em; OTP digit 28/500. All Inter.
- Spacing 8/16/24/32, min touch 48dp, radius 16/20/28/full.
- Shadows: Feature `0 12 32 rgba(30,60,140,.12)`, Blue feature `0 12 32 rgba(45,107,234,.30)`, Bottom nav `0 -4 20 rgba(30,60,140,.08)`, Small `0 2 8 rgba(27,58,107,.12)`.
- M3 sheets, dialogs and menus render white (surface containers mapped to `Surface`), not tinted lavender.

- [ ] **Step 1: Write the failing test**

`app/src/androidTest/java/com/example/kirvana/ui/theme/KirvanaThemeTest.kt`:

```kotlin
package com.example.kirvana.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class KirvanaThemeTest {

    @get:Rule
    val rule = createComposeRule()

    @Test
    fun providesBrandColoursAndType() {
        var primary = Color.Unspecified
        var background = Color.Unspecified
        var sheetColour = Color.Unspecified
        lateinit var bodyLarge: TextStyle
        lateinit var headlineLarge: TextStyle

        rule.setContent {
            KirvanaTheme {
                primary = MaterialTheme.colorScheme.primary
                background = MaterialTheme.colorScheme.background
                sheetColour = MaterialTheme.colorScheme.surfaceContainerLow
                bodyLarge = MaterialTheme.typography.bodyLarge
                headlineLarge = MaterialTheme.typography.headlineLarge
            }
        }

        rule.runOnIdle {
            assertEquals(Color(0xFF2D6BEA), primary)
            assertEquals(Color(0xFFF5F6FC), background)
            assertEquals(Color(0xFFFFFFFF), sheetColour)
            assertEquals(18.sp, bodyLarge.fontSize)
            assertEquals(27.sp, bodyLarge.lineHeight)
            assertEquals(FontWeight.Normal, bodyLarge.fontWeight)
            assertEquals(Inter, bodyLarge.fontFamily)
            assertEquals(28.sp, headlineLarge.fontSize)
            assertEquals(FontWeight.Medium, headlineLarge.fontWeight)
        }
    }

    @Test
    fun inkDeepTokenExists() {
        assertEquals(Color(0xFF16181D), KColors.InkDeep)
    }
}
```

`app/src/test/java/com/example/kirvana/ui/theme/ShadowSpecTest.kt` (JVM; `Color`/`Dp` are plain Kotlin value classes):

```kotlin
package com.example.kirvana.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Test

class ShadowSpecTest {

    @Test
    fun featureShadowMatchesSpec() {
        assertEquals(KShadowSpec(12.dp, 32.dp, Color(0xFF1E3C8C).copy(alpha = 0.12f)), KShadow.Feature.spec())
    }

    @Test
    fun blueFeatureShadowMatchesSpec() {
        assertEquals(KShadowSpec(12.dp, 32.dp, Color(0xFF2D6BEA).copy(alpha = 0.30f)), KShadow.BlueFeature.spec())
    }

    @Test
    fun bottomNavShadowCastsUpwards() {
        assertEquals(KShadowSpec((-4).dp, 20.dp, Color(0xFF1E3C8C).copy(alpha = 0.08f)), KShadow.BottomNav.spec())
    }

    @Test
    fun smallShadowMatchesSpec() {
        assertEquals(KShadowSpec(2.dp, 8.dp, Color(0xFF1B3A6B).copy(alpha = 0.12f)), KShadow.Small.spec())
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

```bash
./gradlew :app:testDebugUnitTest --tests "com.example.kirvana.ui.theme.ShadowSpecTest"
./gradlew :app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.example.kirvana.ui.theme.KirvanaThemeTest
```

Expected: both FAIL to compile: `Unresolved reference 'KShadowSpec'`, `'KShadow'`, `'KirvanaTheme'`, `'KColors'`, `'Inter'`.

- [ ] **Step 3: Implement**

**Step 3a — `ui/theme/Color.kt`** (replace the template's `Purple80…` contents entirely):

```kotlin
package com.example.kirvana.ui.theme

import androidx.compose.ui.graphics.Color

/** KIRVANA colour tokens (README "Colours"). Contrast ratios are against white. */
object KColors {
    val Primary = Color(0xFF2D6BEA)             // 4.8:1 — links, selected states, focus
    val PrimaryPressed = Color(0xFF1F55C4)
    val PrimaryContainer = Color(0xFFE3ECFD)    // illustration discs, tinted surfaces
    val PrimaryContainerAlt = Color(0xFFEEF3FE) // second stripe in image placeholders
    val Accent = Color(0xFFC8102E)              // 5.9:1 — emphasis only ("Featured")
    val AccentContainer = Color(0xFFFBE9EC)
    val Ink = Color(0xFF1C1F26)                 // 16.7:1 — text, primary button fill
    val InkDeep = Color(0xFF16181D)             // device frame (mock only)
    val OnSurfaceVariant = Color(0xFF444B59)    // 8.8:1 — secondary/helper text; nothing lighter for text
    val Outline = Color(0xFF6B7280)             // 4.8:1 — UI borders
    val FieldBorder = Color(0xFF8C93A0)         // default field / chip / secondary button border
    val OutlineVariant = Color(0xFFD5DAE3)      // dividers, inactive progress (decorative)
    val Surface = Color(0xFFFFFFFF)
    val ScreenBackground = Color(0xFFF5F6FC)
    val Success = Color(0xFF1E7B4A)
    val SuccessContainer = Color(0xFFE4F3EA)
    val Warning = Color(0xFF8A5300)
    val WarningContainer = Color(0xFFFFF2D9)
    val Error = Color(0xFFB3261E)
    val ErrorContainer = Color(0xFFFCE9E7)
    val DisabledContainer = Color(0xFFE4E7EC)
    val OnDisabled = Color(0xFF5B6270)          // 5.0:1 on DisabledContainer
}
```

**Step 3b — `ui/theme/Type.kt`** (replace contents):

```kotlin
package com.example.kirvana.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.example.kirvana.R

val Inter = FontFamily(
    Font(R.font.inter_regular, FontWeight.Normal),
    Font(R.font.inter_medium, FontWeight.Medium),
    Font(R.font.inter_semibold, FontWeight.SemiBold),
    Font(R.font.inter_bold, FontWeight.Bold),
)

private fun s(size: Int, line: Int, weight: FontWeight, letterSpacingEm: Double = 0.0) =
    TextStyle(
        fontFamily = Inter,
        fontSize = size.sp,
        lineHeight = line.sp,
        fontWeight = weight,
        letterSpacing = letterSpacingEm.em,
    )

val KTypography = Typography(
    displayLarge = s(34, 42, FontWeight.Medium, -0.03),
    displayMedium = s(32, 40, FontWeight.Medium, -0.03),   // Display
    displaySmall = s(28, 36, FontWeight.Medium, -0.025),
    headlineLarge = s(28, 36, FontWeight.Medium, -0.025),  // Screen titles
    headlineMedium = s(24, 32, FontWeight.Medium),         // Headline
    headlineSmall = s(22, 30, FontWeight.Medium),
    titleLarge = s(20, 28, FontWeight.Medium),             // Title
    titleMedium = s(18, 26, FontWeight.Medium),            // Card title
    titleSmall = s(16, 24, FontWeight.Medium),
    bodyLarge = s(18, 27, FontWeight.Normal),              // Article / tour body
    bodyMedium = s(16, 24, FontWeight.Normal),             // Body
    bodySmall = s(14, 20, FontWeight.Normal),              // Helper / caption
    labelLarge = s(17, 24, FontWeight.Medium),             // Button
    labelMedium = s(14, 20, FontWeight.Medium),            // Labels, chips, nav
    labelSmall = s(12, 16, FontWeight.Medium),
)

object KTextExtras {
    val WelcomeHero = s(34, 42, FontWeight.Medium, -0.03)
    val Wordmark = s(18, 24, FontWeight.Bold, 0.14)
    val OtpDigit = s(28, 34, FontWeight.Medium)
    val ArticleLarge = s(22, 33, FontWeight.Normal)
    val ArticleXL = s(26, 39, FontWeight.Normal)
}
```

**Step 3c — `ui/theme/Dimens.kt`:**

```kotlin
package com.example.kirvana.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

object Dimens {
    val IconToLabel = 8.dp
    val InGroup = 16.dp
    val ScreenMargin = 24.dp
    val SectionBreak = 32.dp
    val MinTouch = 48.dp
    val PrimaryButtonHeight = 60.dp
    val SecondaryButtonHeight = 56.dp
    val FieldHeight = 56.dp
    val ChipHeight = 40.dp
    val OtpBoxHeight = 60.dp
    val TopBarHeight = 64.dp
    val BottomNavHeight = 80.dp
    val AgeTileHeight = 72.dp
}

object KShapes {
    val Input = RoundedCornerShape(16.dp)
    val Card = RoundedCornerShape(20.dp)
    val FeatureCard = RoundedCornerShape(28.dp)
    val Sheet = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    val Pill = RoundedCornerShape(percent = 50)
}
```

**Step 3d — `ui/theme/Theme.kt`** (replace the template's `KIRVANATheme` and dynamic-colour code entirely):

```kotlin
package com.example.kirvana.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val KColorScheme = lightColorScheme(
    primary = KColors.Primary,
    onPrimary = KColors.Surface,
    primaryContainer = KColors.PrimaryContainer,
    onPrimaryContainer = KColors.Ink,
    inversePrimary = KColors.PrimaryContainer,
    secondary = KColors.Ink,
    onSecondary = KColors.Surface,
    secondaryContainer = KColors.PrimaryContainer,
    onSecondaryContainer = KColors.Ink,
    tertiary = KColors.Accent,
    onTertiary = KColors.Surface,
    tertiaryContainer = KColors.AccentContainer,
    onTertiaryContainer = KColors.Ink,
    background = KColors.ScreenBackground,
    onBackground = KColors.Ink,
    surface = KColors.Surface,
    onSurface = KColors.Ink,
    surfaceVariant = KColors.ScreenBackground,
    onSurfaceVariant = KColors.OnSurfaceVariant,
    surfaceTint = KColors.Surface,
    inverseSurface = KColors.Ink,
    inverseOnSurface = KColors.Surface,
    error = KColors.Error,
    onError = KColors.Surface,
    errorContainer = KColors.ErrorContainer,
    onErrorContainer = KColors.Error,
    outline = KColors.Outline,
    outlineVariant = KColors.OutlineVariant,
    scrim = KColors.Ink,
    surfaceBright = KColors.Surface,
    surfaceDim = KColors.ScreenBackground,
    surfaceContainerLowest = KColors.Surface,
    surfaceContainerLow = KColors.Surface,
    surfaceContainer = KColors.Surface,
    surfaceContainerHigh = KColors.Surface,
    surfaceContainerHighest = KColors.Surface,
)

private val KMaterialShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = KShapes.Input,
    medium = KShapes.Card,
    large = KShapes.FeatureCard,
    extraLarge = KShapes.FeatureCard,
)

/** Single light theme by design (no dark mode, no dynamic colour). */
@Composable
fun KirvanaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = KColorScheme,
        typography = KTypography,
        shapes = KMaterialShapes,
        content = content,
    )
}
```

**Step 3e — `ui/theme/Shadow.kt`** (Compose UI 1.10.4 from the BOM has `Modifier.dropShadow(shape, Shadow)`, so no `shadow(elevation)` fallback is needed). The CSS blur value maps directly to `Shadow.radius`:

```kotlin
package com.example.kirvana.ui.theme

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp

enum class KShadow { Feature, BlueFeature, BottomNav, Small }

/** CSS `box-shadow: 0 <offsetY> <blur> <color>` from the README. */
internal data class KShadowSpec(val offsetY: Dp, val blur: Dp, val color: Color)

private val ShadowNavy = Color(0xFF1E3C8C)      // rgb(30,60,140)
private val ShadowDeepNavy = Color(0xFF1B3A6B)  // rgb(27,58,107)

internal fun KShadow.spec(): KShadowSpec = when (this) {
    KShadow.Feature -> KShadowSpec(offsetY = 12.dp, blur = 32.dp, color = ShadowNavy.copy(alpha = 0.12f))
    KShadow.BlueFeature -> KShadowSpec(offsetY = 12.dp, blur = 32.dp, color = KColors.Primary.copy(alpha = 0.30f))
    KShadow.BottomNav -> KShadowSpec(offsetY = (-4).dp, blur = 20.dp, color = ShadowNavy.copy(alpha = 0.08f))
    KShadow.Small -> KShadowSpec(offsetY = 2.dp, blur = 8.dp, color = ShadowDeepNavy.copy(alpha = 0.12f))
}

/**
 * Soft drop shadow drawn behind the content in [shape]. Apply it BEFORE `background`/`clip`
 * in the modifier chain, e.g. `Modifier.kShadow(KShadow.Feature, KShapes.FeatureCard).background(KColors.Surface, KShapes.FeatureCard)`.
 */
fun Modifier.kShadow(kind: KShadow, shape: Shape): Modifier {
    val spec = kind.spec()
    return dropShadow(
        shape = shape,
        shadow = Shadow(
            radius = spec.blur,
            color = spec.color,
            offset = DpOffset(x = 0.dp, y = spec.offsetY),
        ),
    )
}
```

**Step 3f — `MainActivity.kt`** (the template imported `KIRVANATheme`, which no longer exists; this temporary version keeps the app compiling until Task 7):

```kotlin
package com.example.kirvana

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.kirvana.ui.theme.KColors
import com.example.kirvana.ui.theme.KTextExtras
import com.example.kirvana.ui.theme.KirvanaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KirvanaTheme {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(text = "KIRVANA", style = KTextExtras.Wordmark, color = KColors.Primary)
                }
            }
        }
    }
}
```

- [ ] **Step 4: Run tests to verify they pass**

```bash
./gradlew :app:testDebugUnitTest --tests "com.example.kirvana.ui.theme.ShadowSpecTest"
./gradlew :app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.example.kirvana.ui.theme.KirvanaThemeTest
./gradlew :app:assembleDebug
```

Expected: `BUILD SUCCESSFUL`; ShadowSpecTest 4/4 pass and KirvanaThemeTest 2/2 pass (an emulator on API 34+ must be running for the second command).

- [ ] **Step 5: Manual check**

Run the app. You should see a `#F5F6FC` screen with "KIRVANA" in bold blue Inter, letter-spaced like the wordmark in frame S-01 of `design/KIRVANA v2 Blue.dc.html`. Compare the glyph shapes with the design in Chrome. If the text looks like Roboto (for example, a different "R"), the font resources are wrong. Then set the emulator to font size "Largest" and check that the text scales.

- [ ] **Step 6: Commit**

```bash
git add app/src/main/java/com/example/kirvana/ui/theme app/src/main/java/com/example/kirvana/MainActivity.kt \
  app/src/test/java/com/example/kirvana/ui/theme app/src/androidTest/java/com/example/kirvana/ui/theme
git commit -m "feat(theme): add KIRVANA colour, type, dimens, shape and shadow tokens"
```

---

### Task 3: Domain validation (password rules, email, phone)

**Files:**
- Create: `app/src/main/java/com/example/kirvana/domain/validation/PasswordRules.kt`
- Create: `app/src/main/java/com/example/kirvana/domain/validation/EmailValidator.kt`
- Create: `app/src/main/java/com/example/kirvana/domain/validation/PhoneFormatter.kt`
- Test: `app/src/test/java/com/example/kirvana/domain/validation/PasswordRulesTest.kt`, `EmailValidatorTest.kt`, `PhoneFormatterTest.kt`

**Interfaces:**
- Consumes: nothing (pure Kotlin; only needs Task 1's JUnit setup).
- Produces (package `com.example.kirvana.domain.validation`):
  - `enum class PasswordRule(val label: String) { MIN_LENGTH, CAPITAL, NUMBER, SYMBOL }`
  - `object PasswordRules { fun evaluate(password: String): Set<PasswordRule>; fun header(met: Set<PasswordRule>): String }`
  - `sealed interface EmailError { data object Empty; data object MissingAt; data class MissingEnding(val suggestion: String); data object Invalid }`
  - `object EmailValidator { fun validate(email: String): EmailError?; fun message(error: EmailError): String }`
  - `object PhoneFormatter { fun digits(input: String, max: Int = 10): String; fun formatUs(digits: String): String; fun isComplete(digits: String): Boolean }`

**Acceptance (from spec):**
- Rule labels (verbatim, S-06a): "At least 8 characters", "One capital letter", "One number", "One symbol, like ! or #".
- Header: "Your password needs" (none met) → "Your password needs · 2 of 4 done" (S-06b) → "All 4 needs met" (S-06c).
- Example password "Sunrise#2026" meets all 4.
- `margaret.ellis@gmail` → "This email is missing its ending. Try margaret.ellis@gmail.com" (S-06b). Leading and trailing whitespace is ignored (autofill/paste often adds a trailing space).
- Phone: "Number auto-formats as typed; numeric keypad". Display "(555) 012-3456" for US +1. A pasted "+1 (555) 012-3456" becomes the 10 national digits.
- Validation runs on blur (the VM decides when). This layer is pure and side-effect free.
- The EmailError messages other than MissingEnding have no designed copy. The plain-language strings below are authored for this plan (same voice: say what's wrong and how to fix it).

- [ ] **Step 1: Write the failing test**

`app/src/test/java/com/example/kirvana/domain/validation/PasswordRulesTest.kt`:

```kotlin
package com.example.kirvana.domain.validation

import com.example.kirvana.domain.validation.PasswordRule.CAPITAL
import com.example.kirvana.domain.validation.PasswordRule.MIN_LENGTH
import com.example.kirvana.domain.validation.PasswordRule.NUMBER
import com.example.kirvana.domain.validation.PasswordRule.SYMBOL
import org.junit.Assert.assertEquals
import org.junit.Test

class PasswordRulesTest {

    @Test
    fun labelsMatchDesignCopy() {
        assertEquals("At least 8 characters", MIN_LENGTH.label)
        assertEquals("One capital letter", CAPITAL.label)
        assertEquals("One number", NUMBER.label)
        assertEquals("One symbol, like ! or #", SYMBOL.label)
    }

    @Test
    fun emptyPasswordMeetsNothing() {
        assertEquals(emptySet<PasswordRule>(), PasswordRules.evaluate(""))
    }

    @Test
    fun designExamplePasswordMeetsAll() {
        assertEquals(setOf(MIN_LENGTH, CAPITAL, NUMBER, SYMBOL), PasswordRules.evaluate("Sunrise#2026"))
    }

    @Test
    fun sevenCharsWithCapitalAndNumberIsTwoOfFour() {
        // S-06b shows 7 dots with "2 of 4 done": capital + number met
        assertEquals(setOf(CAPITAL, NUMBER), PasswordRules.evaluate("Sunris1"))
    }

    @Test
    fun exactlyEightCharactersMeetsLength() {
        assertEquals(setOf(MIN_LENGTH), PasswordRules.evaluate("abcdefgh"))
        assertEquals(emptySet<PasswordRule>(), PasswordRules.evaluate("abcdefg"))
    }

    @Test
    fun spacesCountTowardsLengthButAreNotSymbols() {
        assertEquals(setOf(MIN_LENGTH), PasswordRules.evaluate("abc defgh"))
    }

    @Test
    fun unicodeSymbolsCountAsSymbols() {
        assertEquals(setOf(SYMBOL), PasswordRules.evaluate("€"))
        assertEquals(setOf(SYMBOL), PasswordRules.evaluate("✓"))
        assertEquals(setOf(SYMBOL), PasswordRules.evaluate("£"))
        assertEquals(setOf(SYMBOL), PasswordRules.evaluate("😀"))
    }

    @Test
    fun asciiPunctuationCountsAsSymbol() {
        "!#@\$%^&*()-_=+[]{};:'\",.<>/?\\|`~".forEach { c ->
            assertEquals("char $c", setOf(SYMBOL), PasswordRules.evaluate(c.toString()))
        }
    }

    @Test
    fun accentedCapitalCountsAsCapital() {
        assertEquals(setOf(CAPITAL), PasswordRules.evaluate("É"))
    }

    @Test
    fun accentedLowercaseIsNotASymbol() {
        assertEquals(emptySet<PasswordRule>(), PasswordRules.evaluate("é"))
    }

    @Test
    fun lengthCountsCharactersNotUtf16Units() {
        // 4 emoji (8 UTF-16 units) + "Aa1" = 7 visible characters → length not met
        val result = PasswordRules.evaluate("😀😀😀😀Aa1")
        assertEquals(setOf(CAPITAL, NUMBER, SYMBOL), result)
    }

    @Test
    fun headerWithNothingMet() {
        assertEquals("Your password needs", PasswordRules.header(emptySet()))
    }

    @Test
    fun headerWithSomeMet() {
        assertEquals("Your password needs · 1 of 4 done", PasswordRules.header(setOf(NUMBER)))
        assertEquals("Your password needs · 2 of 4 done", PasswordRules.header(setOf(CAPITAL, NUMBER)))
        assertEquals("Your password needs · 3 of 4 done", PasswordRules.header(setOf(CAPITAL, NUMBER, SYMBOL)))
    }

    @Test
    fun headerWithAllMet() {
        assertEquals("All 4 needs met", PasswordRules.header(PasswordRule.entries.toSet()))
    }
}
```

`app/src/test/java/com/example/kirvana/domain/validation/EmailValidatorTest.kt`:

```kotlin
package com.example.kirvana.domain.validation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class EmailValidatorTest {

    @Test
    fun emptyAndBlankAreEmpty() {
        assertEquals(EmailError.Empty, EmailValidator.validate(""))
        assertEquals(EmailError.Empty, EmailValidator.validate("   "))
        assertEquals(EmailError.Empty, EmailValidator.validate("\t\n"))
    }

    @Test
    fun validEmailPasses() {
        assertNull(EmailValidator.validate("margaret.ellis@gmail.com"))
        assertNull(EmailValidator.validate("name@example.com"))
        assertNull(EmailValidator.validate("a+tag@sub.example.co.uk"))
        assertNull(EmailValidator.validate("MARGARET@GMAIL.COM"))
        assertNull(EmailValidator.validate("o'brien@example.ie"))
    }

    @Test
    fun surroundingWhitespaceIsIgnored() {
        assertNull(EmailValidator.validate("  margaret.ellis@gmail.com "))
        assertNull(EmailValidator.validate("margaret.ellis@gmail.com\n"))
    }

    @Test
    fun missingTldSuggestsDotCom() {
        assertEquals(
            EmailError.MissingEnding("margaret.ellis@gmail.com"),
            EmailValidator.validate("margaret.ellis@gmail"),
        )
    }

    @Test
    fun trailingDotSuggestsDotCom() {
        assertEquals(
            EmailError.MissingEnding("margaret.ellis@gmail.com"),
            EmailValidator.validate("margaret.ellis@gmail."),
        )
    }

    @Test
    fun missingTldIsDetectedAfterTrimming() {
        assertEquals(
            EmailError.MissingEnding("margaret.ellis@gmail.com"),
            EmailValidator.validate("  margaret.ellis@gmail  "),
        )
    }

    @Test
    fun missingEndingMessageMatchesDesign() {
        assertEquals(
            "This email is missing its ending. Try margaret.ellis@gmail.com",
            EmailValidator.message(EmailError.MissingEnding("margaret.ellis@gmail.com")),
        )
    }

    @Test
    fun noAtSignIsMissingAt() {
        assertEquals(EmailError.MissingAt, EmailValidator.validate("margaret.ellisgmail.com"))
        assertEquals(EmailError.MissingAt, EmailValidator.validate("margaret"))
    }

    @Test
    fun malformedAddressesAreInvalid() {
        listOf(
            "margaret ellis@gmail.com",  // inner space
            "@gmail.com",                // no local part
            "margaret@",                 // no domain
            "a@@b.com",
            "a@b@c.com",
            "a@gmail..com",
            "a@.com",
            ".a@b.com",
            "a.@b.com",
            "a..b@c.com",
            "a@b.c",                     // 1-letter ending
            "a@gmail.c0m",               // ending must be letters
            "a@-gmail.com",
            "a@gmail-.com",
            "a@gm_ail.com",
            "a(b)@c.com",
        ).forEach { email ->
            assertEquals("for \"$email\"", EmailError.Invalid, EmailValidator.validate(email))
        }
    }

    @Test
    fun otherMessagesAreHelpful() {
        assertEquals("Enter your email address.", EmailValidator.message(EmailError.Empty))
        assertEquals(
            "This email is missing an @. Check it looks like name@example.com",
            EmailValidator.message(EmailError.MissingAt),
        )
        assertEquals(
            "Check your email. It should look like name@example.com",
            EmailValidator.message(EmailError.Invalid),
        )
    }
}
```

`app/src/test/java/com/example/kirvana/domain/validation/PhoneFormatterTest.kt`:

```kotlin
package com.example.kirvana.domain.validation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PhoneFormatterTest {

    @Test
    fun digitsStripsFormatting() {
        assertEquals("5550123456", PhoneFormatter.digits("(555) 012-3456"))
        assertEquals("555012", PhoneFormatter.digits("555.012"))
        assertEquals("", PhoneFormatter.digits("abc-()"))
    }

    @Test
    fun pastedNumberWithUsCountryCodeDropsLeadingOne() {
        assertEquals("5550123456", PhoneFormatter.digits("+1 (555) 012-3456"))
        assertEquals("5550123456", PhoneFormatter.digits("1-555-012-3456"))
        assertEquals("5550123456", PhoneFormatter.digits("15550123456"))
    }

    @Test
    fun elevenDigitsNotStartingWithOneAreTruncated() {
        assertEquals("5550123456", PhoneFormatter.digits("55501234567"))
    }

    @Test
    fun tenDigitsStartingWithOneAreKept() {
        assertEquals("1550123456", PhoneFormatter.digits("1550123456"))
    }

    @Test
    fun capsAtMax() {
        assertEquals("5550123456", PhoneFormatter.digits("5550123456789"))
        assertEquals("91234", PhoneFormatter.digits("9123456", max = 5))
    }

    @Test
    fun countryCodeStripOnlyAppliesToTenDigitMax() {
        assertEquals("155501234567", PhoneFormatter.digits("155501234567", max = 12))
    }

    @Test
    fun nonAsciiDigitsAreNormalised() {
        assertEquals("555", PhoneFormatter.digits("５５５"))      // full-width
        assertEquals("555", PhoneFormatter.digits("٥٥٥"))         // Arabic-Indic
    }

    @Test
    fun formatUsIsProgressive() {
        assertEquals("", PhoneFormatter.formatUs(""))
        assertEquals("(5", PhoneFormatter.formatUs("5"))
        assertEquals("(55", PhoneFormatter.formatUs("55"))
        assertEquals("(555", PhoneFormatter.formatUs("555"))
        assertEquals("(555) 0", PhoneFormatter.formatUs("5550"))
        assertEquals("(555) 01", PhoneFormatter.formatUs("55501"))
        assertEquals("(555) 012", PhoneFormatter.formatUs("555012"))
        assertEquals("(555) 012-3", PhoneFormatter.formatUs("5550123"))
        assertEquals("(555) 012-34", PhoneFormatter.formatUs("55501234"))
        assertEquals("(555) 012-345", PhoneFormatter.formatUs("555012345"))
        assertEquals("(555) 012-3456", PhoneFormatter.formatUs("5550123456"))
    }

    @Test
    fun formatUsIgnoresNonDigitsAndExtraDigits() {
        assertEquals("(555) 012-3456", PhoneFormatter.formatUs("(555) 012-3456"))
        assertEquals("(555) 012-3456", PhoneFormatter.formatUs("555012345678"))
    }

    @Test
    fun isCompleteNeedsExactlyTenDigits() {
        assertTrue(PhoneFormatter.isComplete("5550123456"))
        assertFalse(PhoneFormatter.isComplete("555012345"))
        assertFalse(PhoneFormatter.isComplete("55501234567"))
        assertFalse(PhoneFormatter.isComplete("(555) 012-3456"))
        assertFalse(PhoneFormatter.isComplete(""))
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

```bash
./gradlew :app:testDebugUnitTest --tests "com.example.kirvana.domain.validation.*"
```

Expected: FAIL at compile time with `Unresolved reference 'PasswordRules'`, `'PasswordRule'`, `'EmailValidator'`, `'EmailError'` and `'PhoneFormatter'`.

- [ ] **Step 3: Implement**

**Step 3a — `domain/validation/PasswordRules.kt`:**

```kotlin
package com.example.kirvana.domain.validation

enum class PasswordRule(val label: String) {
    MIN_LENGTH("At least 8 characters"),
    CAPITAL("One capital letter"),
    NUMBER("One number"),
    SYMBOL("One symbol, like ! or #"),
}

object PasswordRules {

    private const val MIN_LENGTH = 8

    /** Rules the password currently meets. Evaluated live on every keystroke. */
    fun evaluate(password: String): Set<PasswordRule> {
        val met = mutableSetOf<PasswordRule>()
        if (password.codePointCount(0, password.length) >= MIN_LENGTH) met += PasswordRule.MIN_LENGTH
        if (password.any { it.isUpperCase() }) met += PasswordRule.CAPITAL
        if (password.any { it.isDigit() }) met += PasswordRule.NUMBER
        // Anything that is not a letter, digit or whitespace counts: ASCII punctuation, €, ✓, emoji (surrogates).
        if (password.any { !it.isLetterOrDigit() && !it.isWhitespace() }) met += PasswordRule.SYMBOL
        return met
    }

    fun header(met: Set<PasswordRule>): String {
        val total = PasswordRule.entries.size
        val done = met.size
        return when {
            done == 0 -> "Your password needs"
            done >= total -> "All $total needs met"
            else -> "Your password needs · $done of $total done"
        }
    }
}
```

**Step 3b — `domain/validation/EmailValidator.kt`:**

```kotlin
package com.example.kirvana.domain.validation

sealed interface EmailError {
    data object Empty : EmailError
    data object MissingAt : EmailError
    /** The domain has no ending such as ".com". [suggestion] is the full corrected address. */
    data class MissingEnding(val suggestion: String) : EmailError
    data object Invalid : EmailError
}

object EmailValidator {

    private const val LOCAL_SPECIALS = ".!#$%&'*+/=?^_`{|}~-"

    /** Returns null when the (trimmed) email is valid. */
    fun validate(email: String): EmailError? {
        val e = email.trim()
        if (e.isEmpty()) return EmailError.Empty
        if (e.any { it.isWhitespace() }) return EmailError.Invalid

        val atCount = e.count { it == '@' }
        if (atCount == 0) return EmailError.MissingAt
        if (atCount > 1) return EmailError.Invalid

        val local = e.substringBefore('@')
        val domain = e.substringAfter('@')
        if (!isValidLocal(local) || domain.isEmpty()) return EmailError.Invalid

        val domainNoTrailingDot = domain.trimEnd('.')
        if (!domainNoTrailingDot.contains('.')) {
            return if (isValidLabel(domainNoTrailingDot)) {
                EmailError.MissingEnding("$local@$domainNoTrailingDot.com")
            } else {
                EmailError.Invalid
            }
        }

        val labels = domain.split('.')
        if (labels.any { !isValidLabel(it) }) return EmailError.Invalid
        val tld = labels.last()
        if (tld.length < 2 || !tld.all { it in 'a'..'z' || it in 'A'..'Z' }) return EmailError.Invalid
        return null
    }

    fun message(error: EmailError): String = when (error) {
        EmailError.Empty -> "Enter your email address."
        EmailError.MissingAt -> "This email is missing an @. Check it looks like name@example.com"
        is EmailError.MissingEnding -> "This email is missing its ending. Try ${error.suggestion}"
        EmailError.Invalid -> "Check your email. It should look like name@example.com"
    }

    private fun isValidLocal(local: String): Boolean =
        local.isNotEmpty() &&
            !local.startsWith('.') &&
            !local.endsWith('.') &&
            !local.contains("..") &&
            local.all { it.isAsciiLetterOrDigit() || it in LOCAL_SPECIALS }

    private fun isValidLabel(label: String): Boolean =
        label.isNotEmpty() &&
            !label.startsWith('-') &&
            !label.endsWith('-') &&
            label.all { it.isAsciiLetterOrDigit() || it == '-' }

    private fun Char.isAsciiLetterOrDigit(): Boolean =
        this in 'a'..'z' || this in 'A'..'Z' || this in '0'..'9'
}
```

**Step 3c — `domain/validation/PhoneFormatter.kt`:**

```kotlin
package com.example.kirvana.domain.validation

object PhoneFormatter {

    private const val US_LENGTH = 10

    /**
     * Keeps only digits (any script, normalised to ASCII) and caps at [max].
     * For US numbers (max = 10) a pasted 11-digit number starting with the
     * country code 1, like "+1 (555) 012-3456", drops that leading 1.
     */
    fun digits(input: String, max: Int = US_LENGTH): String {
        val all = buildString {
            input.forEach { c ->
                val d = Character.digit(c, 10)
                if (d >= 0) append('0' + d)
            }
        }
        val national = if (max == US_LENGTH && all.length == US_LENGTH + 1 && all.startsWith('1')) {
            all.drop(1)
        } else {
            all
        }
        return national.take(max)
    }

    /** Progressive US display: "5"→"(5", "5550"→"(555) 0", "5550123456"→"(555) 012-3456". */
    fun formatUs(digits: String): String {
        val d = digits.filter { it in '0'..'9' }.take(US_LENGTH)
        return when {
            d.isEmpty() -> ""
            d.length <= 3 -> "($d"
            d.length <= 6 -> "(${d.substring(0, 3)}) ${d.substring(3)}"
            else -> "(${d.substring(0, 3)}) ${d.substring(3, 6)}-${d.substring(6)}"
        }
    }

    fun isComplete(digits: String): Boolean =
        digits.length == US_LENGTH && digits.all { it in '0'..'9' }
}
```

- [ ] **Step 4: Run tests to verify they pass**

```bash
./gradlew :app:testDebugUnitTest --tests "com.example.kirvana.domain.validation.*"
```

Expected: `BUILD SUCCESSFUL`, with all tests in PasswordRulesTest, EmailValidatorTest and PhoneFormatterTest passing.

- [ ] **Step 5: Manual check**

There is no UI in this task. Read `PasswordRules.header` output aloud against the S-06a/b/c frames in `design/KIRVANA v2 Blue.dc.html` and check that the `·` is a middle dot (U+00B7) with a space either side.

- [ ] **Step 6: Commit**

```bash
git add app/src/main/java/com/example/kirvana/domain app/src/test/java/com/example/kirvana/domain
git commit -m "feat(validation): add password rules, email validator and US phone formatter"
```

---
### Task 4: Data layer (models, session, mock auth, mock content, reading prefs, DI)

**Files:**
- Create: `app/src/main/java/com/example/kirvana/data/model/Profile.kt`
- Create: `app/src/main/java/com/example/kirvana/data/model/Country.kt`
- Create: `app/src/main/java/com/example/kirvana/data/model/Content.kt`
- Create: `app/src/main/java/com/example/kirvana/data/model/TextSize.kt`
- Create: `app/src/main/java/com/example/kirvana/data/session/SessionStore.kt`
- Create: `app/src/main/java/com/example/kirvana/data/auth/AuthRepository.kt`
- Create: `app/src/main/java/com/example/kirvana/data/auth/MockAuthRepository.kt`
- Create: `app/src/main/java/com/example/kirvana/data/content/ContentRepository.kt`
- Create: `app/src/main/java/com/example/kirvana/data/content/MockContentRepository.kt`
- Create: `app/src/main/java/com/example/kirvana/data/content/MockContent.kt`
- Create: `app/src/main/java/com/example/kirvana/data/prefs/ReadingPrefsRepository.kt`
- Create: `app/src/main/java/com/example/kirvana/di/AppContainer.kt`
- Modify: `app/src/main/java/com/example/kirvana/KirvanaApp.kt`
- Test: `app/src/test/java/com/example/kirvana/data/model/ProfileModelTest.kt`, `data/model/CountriesTest.kt`, `data/session/SessionStoreTest.kt`, `data/auth/MockAuthRepositoryTest.kt`, `data/content/MockContentRepositoryTest.kt`, `data/prefs/InMemoryReadingPrefsTest.kt`
- Test (instrumented): `app/src/androidTest/java/com/example/kirvana/data/prefs/DataStoreReadingPrefsTest.kt`

**Interfaces:**
- Consumes: `Clock`, `SystemClock` (Task 1), `FakeClock` (Task 1 test util), `EmailValidator`, `PasswordRules` (Task 3).
- Produces (exactly the contract "Data API"):
  - `data.model`: `AgeRange`, `Sex`, `AppLanguage` (+ `AppLanguage.fromLocale(Locale)`), `UserProfile` (+ `displayName`), `Consents`, `Country` (+ `short`), `Countries.all`, `ContentType`, `Category`, `ContentItem`, `ArticleSection`, `Article`, `TranscriptLine`, `Video`, `GalleryImage`, `Gallery`, `TextSize`
  - `data.session.SessionStore` with `profile`, `updateProfile`, `consents`, `updateConsents`, `email`, `phoneDigits`, `country`
  - `data.auth`: `SocialProvider`, `OtpChannel`, `VerifyResult`, `AuthRepository`, `MockAuthRepository(clock, latencyMs = 600)` with `MOCK_CODE = "482735"`, `MAX_TRIES = 3`, `CODE_TTL_MS = 600_000`, `RESEND_COOLDOWN_MS = 60_000`
  - `data.content`: `ContentRepository`, `MockContentRepository(latencyMs = 800)`, `MockContent.{items, articles, videos, galleries}`
  - `data.prefs`: `ReadingPrefsRepository`, `DataStoreReadingPrefs(context)`, `InMemoryReadingPrefs()`
  - `di`: `class AppContainer(context: Context)` with `clock`, `session`, `auth`, `content`, `readingPrefs`; `fun CreationExtras.appContainer(): AppContainer`
  - `KirvanaApp.container: AppContainer`
  - **Contract extension (non-breaking):** `Article` has one extra trailing property, `val heroCaption: String = item.imageCaption`. The S-15a list card shows "nurse checking blood pressure" but the S-16a article hero shows "home blood pressure cuff", so the article needs its own caption.
  - `Article.pullQuote` is stored **without** surrounding quotation marks. The article screen adds the `"` characters when it renders the quote.
  - `Article.relatedIds` may reference any `ContentItem.id` (article, video or gallery). Resolve the type through `MockContent.items`.

**Acceptance (from spec):**
- Mock data only. No network. All repository calls `delay(latencyMs)` so loading states (S-15b skeleton, button spinners) are visible. Tests run under `runTest` virtual time, so the delays cost nothing.
- OTP: code `482735`, 3 tries, a code lasts 10 minutes, resend cooldown 60 s. A wrong code reports tries left. A third wrong code locks. Resending issues a fresh code and resets the tries.
- "Show the same message whether or not the email exists": `sendPasswordReset` always succeeds.
- Learn: Category chips "All, Heart Health, Nutrition, Exercise, Lifestyle, Mental Wellbeing". The featured article comes first. Searching "potassium smoothie" gives S-15c empty. "Mental Wellbeing" has no items (empty-category state "No videos here yet").
- Article S-16a/b copy, video S-17 copy, gallery S-18 copy are verbatim from `screens.txt`.
- Text size: Default / Large / Extra large = body 18/27, 22/33, 26/39. Persisted with DataStore and applied to all articles.
- Countries: US pinned first, then Puerto Rico +1, Canada +1, Mexico +52, Philippines +63, India +91, United Kingdom +44, Vietnam +84 (S-07b). "Country code is text, not a flag" → `short` = "US +1".
- Language options exactly: English, Español · Spanish, 中文 · Chinese, Tiếng Việt · Vietnamese, Tagalog, 한국어 · Korean. Preselected from the device locale.

- [ ] **Step 1: Write the failing test**

`app/src/test/java/com/example/kirvana/data/model/ProfileModelTest.kt`:

```kotlin
package com.example.kirvana.data.model

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Locale

class ProfileModelTest {

    @Test
    fun ageLabelsMatchDesign() {
        assertEquals(
            listOf("Under 40", "40–49", "50–59", "60–69", "70–79", "80 or older"),
            AgeRange.entries.map { it.label },
        )
    }

    @Test
    fun sexLabelsMatchDesign() {
        assertEquals(listOf("Female", "Male", "Intersex", "I'd rather not say"), Sex.entries.map { it.label })
    }

    @Test
    fun languageLabelsMatchDesign() {
        assertEquals(
            listOf("English", "Español · Spanish", "中文 · Chinese", "Tiếng Việt · Vietnamese", "Tagalog", "한국어 · Korean"),
            AppLanguage.entries.map { it.label },
        )
    }

    @Test
    fun languageFromLocale() {
        assertEquals(AppLanguage.ES, AppLanguage.fromLocale(Locale.forLanguageTag("es-MX")))
        assertEquals(AppLanguage.ZH, AppLanguage.fromLocale(Locale.forLanguageTag("zh-Hant-TW")))
        assertEquals(AppLanguage.VI, AppLanguage.fromLocale(Locale.forLanguageTag("vi-VN")))
        assertEquals(AppLanguage.KO, AppLanguage.fromLocale(Locale.KOREA))
        assertEquals(AppLanguage.TL, AppLanguage.fromLocale(Locale.forLanguageTag("fil-PH")))
        assertEquals(AppLanguage.TL, AppLanguage.fromLocale(Locale.forLanguageTag("tl")))
        assertEquals(AppLanguage.EN, AppLanguage.fromLocale(Locale.US))
        assertEquals(AppLanguage.EN, AppLanguage.fromLocale(Locale.FRANCE))
    }

    @Test
    fun displayNamePrefersNickname() {
        assertEquals("Maggie", UserProfile(firstName = "Margaret", nickname = "Maggie").displayName)
        assertEquals("Margaret", UserProfile(firstName = "Margaret", nickname = null).displayName)
        assertEquals("Margaret", UserProfile(firstName = "Margaret", nickname = "   ").displayName)
    }

    @Test
    fun defaultsAreEmptyAndEnglish() {
        val p = UserProfile()
        assertEquals("", p.firstName)
        assertEquals(null, p.ageRange)
        assertEquals(AppLanguage.EN, p.language)
        assertEquals(Consents(hipaaAgreed = false, personalisedTips = false, research = false), Consents())
    }

    @Test
    fun textSizeSteps() {
        assertEquals(listOf(18, 22, 26), TextSize.entries.map { it.bodySp })
        assertEquals(listOf(27, 33, 39), TextSize.entries.map { it.lineSp })
        assertEquals(listOf("Default", "Large", "Extra large"), TextSize.entries.map { it.label })
    }

    @Test
    fun categoryLabels() {
        assertEquals(
            listOf("All", "Heart Health", "Nutrition", "Exercise", "Lifestyle", "Mental Wellbeing"),
            Category.entries.map { it.label },
        )
    }
}
```

`app/src/test/java/com/example/kirvana/data/model/CountriesTest.kt`:

```kotlin
package com.example.kirvana.data.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CountriesTest {

    @Test
    fun designedOrderComesFirst() {
        assertEquals(
            listOf(
                "United States +1", "Puerto Rico +1", "Canada +1", "Mexico +52",
                "Philippines +63", "India +91", "United Kingdom +44", "Vietnam +84",
            ),
            Countries.all.take(8).map { "${it.name} ${it.dialCode}" },
        )
    }

    @Test
    fun shortLabelIsIsoAndCode() {
        assertEquals("US +1", Countries.all.first().short)
    }

    @Test
    fun restIsAlphabeticalAndIsoCodesAreUnique() {
        val rest = Countries.all.drop(8).map { it.name }
        assertTrue(rest.size >= 10)
        assertEquals(rest.sorted(), rest)
        assertEquals(Countries.all.size, Countries.all.map { it.iso }.toSet().size)
    }
}
```

`app/src/test/java/com/example/kirvana/data/session/SessionStoreTest.kt`:

```kotlin
package com.example.kirvana.data.session

import com.example.kirvana.data.model.AgeRange
import com.example.kirvana.data.model.Countries
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SessionStoreTest {

    @Test
    fun updatesProfile() {
        val store = SessionStore()
        store.updateProfile { it.copy(firstName = "Margaret", ageRange = AgeRange.AGE_60_69) }
        store.updateProfile { it.copy(nickname = "Maggie") }
        assertEquals("Maggie", store.profile.value.displayName)
        assertEquals(AgeRange.AGE_60_69, store.profile.value.ageRange)
    }

    @Test
    fun updatesConsents() {
        val store = SessionStore()
        store.updateConsents { it.copy(hipaaAgreed = true) }
        assertTrue(store.consents.value.hipaaAgreed)
    }

    @Test
    fun authFieldsDefault() {
        val store = SessionStore()
        assertEquals("", store.email)
        assertEquals("", store.phoneDigits)
        assertEquals(Countries.all.first(), store.country)
    }
}
```

`app/src/test/java/com/example/kirvana/data/auth/MockAuthRepositoryTest.kt`:

```kotlin
package com.example.kirvana.data.auth

import com.example.kirvana.data.auth.MockAuthRepository.Companion.CODE_TTL_MS
import com.example.kirvana.data.auth.MockAuthRepository.Companion.MOCK_CODE
import com.example.kirvana.testutil.FakeClock
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MockAuthRepositoryTest {

    private val clock = FakeClock(nowMs = 1_000_000L)
    private val repo = MockAuthRepository(clock)

    @Test
    fun correctCodeSucceeds() = runTest {
        repo.sendCode(OtpChannel.SMS, "5550123456")
        assertEquals(VerifyResult.Success, repo.verifyCode(MOCK_CODE))
    }

    @Test
    fun wrongCodeDecrementsTries() = runTest {
        repo.sendCode(OtpChannel.SMS, "5550123456")
        assertEquals(VerifyResult.Wrong(triesLeft = 2), repo.verifyCode("000000"))
        assertEquals(VerifyResult.Wrong(triesLeft = 1), repo.verifyCode("111111"))
    }

    @Test
    fun threeWrongCodesLock() = runTest {
        repo.sendCode(OtpChannel.EMAIL, "margaret.ellis@gmail.com")
        repo.verifyCode("000000")
        repo.verifyCode("000000")
        assertEquals(VerifyResult.Locked, repo.verifyCode("000000"))
        // Even the right code is refused once locked.
        assertEquals(VerifyResult.Locked, repo.verifyCode(MOCK_CODE))
    }

    @Test
    fun codeStillValidJustBeforeTenMinutes() = runTest {
        repo.sendCode(OtpChannel.SMS, "5550123456")
        clock.advance(CODE_TTL_MS - 1)
        assertEquals(VerifyResult.Success, repo.verifyCode(MOCK_CODE))
    }

    @Test
    fun codeExpiresAtTenMinutes() = runTest {
        repo.sendCode(OtpChannel.SMS, "5550123456")
        clock.advance(CODE_TTL_MS)
        assertEquals(VerifyResult.Expired, repo.verifyCode(MOCK_CODE))
    }

    @Test
    fun verifyingBeforeAnyCodeWasSentIsExpired() = runTest {
        assertEquals(VerifyResult.Expired, repo.verifyCode(MOCK_CODE))
    }

    @Test
    fun resendResetsTries() = runTest {
        repo.sendCode(OtpChannel.SMS, "5550123456")
        repo.verifyCode("000000")
        repo.verifyCode("000000")
        repo.sendCode(OtpChannel.SMS, "5550123456")
        assertEquals(VerifyResult.Wrong(triesLeft = 2), repo.verifyCode("000000"))
    }

    @Test
    fun resendUnlocksAndRestartsTimer() = runTest {
        repo.sendCode(OtpChannel.SMS, "5550123456")
        repeat(3) { repo.verifyCode("000000") }
        clock.advance(CODE_TTL_MS + 5)
        repo.sendCode(OtpChannel.SMS, "5550123456")
        assertEquals(VerifyResult.Success, repo.verifyCode(MOCK_CODE))
    }

    @Test
    fun callsTakeMockLatency() = runTest {
        repo.sendCode(OtpChannel.SMS, "5550123456")
        assertEquals(600L, currentTime)
    }

    @Test
    fun logInNeedsValidEmailAndPassword() = runTest {
        assertTrue(repo.logIn("margaret.ellis@gmail.com", "Sunrise#2026").isSuccess)
        val badEmail = repo.logIn("margaret.ellis@gmail", "Sunrise#2026")
        assertTrue(badEmail.isFailure)
        assertEquals("Check your email and password and try again.", badEmail.exceptionOrNull()?.message)
        assertTrue(repo.logIn("margaret.ellis@gmail.com", "").isFailure)
    }

    @Test
    fun emailSignUpNeedsAllPasswordRules() = runTest {
        assertTrue(repo.startEmailSignUp("margaret.ellis@gmail.com", "Sunrise#2026").isSuccess)
        assertTrue(repo.startEmailSignUp("margaret.ellis@gmail.com", "Sunris1").isFailure)
        assertTrue(repo.startEmailSignUp("margaret.ellis", "Sunrise#2026").isFailure)
    }

    @Test
    fun socialSignInAndPasswordResetAlwaysSucceed() = runTest {
        assertTrue(repo.signInWithProvider(SocialProvider.GOOGLE).isSuccess)
        assertTrue(repo.signInWithProvider(SocialProvider.APPLE).isSuccess)
        assertTrue(repo.sendPasswordReset("unknown@example.com").isSuccess)
    }
}
```

`app/src/test/java/com/example/kirvana/data/content/MockContentRepositoryTest.kt`:

```kotlin
package com.example.kirvana.data.content

import com.example.kirvana.data.model.Category
import com.example.kirvana.data.model.ContentType
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MockContentRepositoryTest {

    private val repo = MockContentRepository()

    @Test
    fun allListsEverythingFeaturedFirst() = runTest {
        val items = repo.list("", Category.ALL)
        assertEquals(MockContent.items.size, items.size)
        assertEquals("bp-explained", items.first().id)
        assertTrue(items.first().featured)
        assertEquals(1, items.count { it.featured })
    }

    @Test
    fun listTakesMockLatency() = runTest {
        repo.list("", Category.ALL)
        assertEquals(800L, currentTime)
    }

    @Test
    fun searchPotassiumFindsPotassiumFoods() = runTest {
        assertEquals(listOf("potassium-foods"), repo.list("potassium", Category.ALL).map { it.id })
    }

    @Test
    fun searchIsTrimmedAndCaseInsensitive() = runTest {
        assertEquals(listOf("potassium-foods"), repo.list("  POTASSIUM  ", Category.ALL).map { it.id })
    }

    @Test
    fun everyWordMustMatch() = runTest {
        assertEquals(emptyList<String>(), repo.list("potassium smoothie", Category.ALL).map { it.id })
        assertEquals(
            setOf("bp-explained", "bp-at-home"),
            repo.list("blood pressure", Category.ALL).map { it.id }.toSet(),
        )
    }

    @Test
    fun searchResultsKeepFeaturedFirst() = runTest {
        val ids = repo.list("heart", Category.ALL).map { it.id }
        assertEquals("bp-explained", ids.first())
        assertTrue(ids.containsAll(listOf("gentle-exercises", "heart-meals", "sleep-heart")))
    }

    @Test
    fun mentalWellbeingIsEmpty() = runTest {
        assertEquals(emptyList<String>(), repo.list("", Category.MENTAL_WELLBEING).map { it.id })
    }

    @Test
    fun categoryFilters() = runTest {
        assertEquals(listOf("heart-meals", "potassium-foods"), repo.list("", Category.NUTRITION).map { it.id })
        assertEquals(listOf("bp-explained", "bp-at-home"), repo.list("", Category.HEART_HEALTH).map { it.id })
        assertEquals(listOf("potassium-foods"), repo.list("salt", Category.NUTRITION).map { it.id })
        assertEquals(emptyList<String>(), repo.list("potassium", Category.EXERCISE))
    }

    @Test
    fun requiredItemsMatchContract() {
        val byId = MockContent.items.associateBy { it.id }
        with(byId.getValue("bp-explained")) {
            assertEquals(ContentType.ARTICLE, type); assertEquals(Category.HEART_HEALTH, category); assertTrue(featured)
            assertEquals("Your blood pressure numbers, explained", title)
            assertEquals("6 min read · American Heart Association", meta)
            assertEquals("nurse checking blood pressure", imageCaption)
        }
        with(byId.getValue("gentle-exercises")) {
            assertEquals(ContentType.VIDEO, type); assertEquals(Category.EXERCISE, category)
            assertEquals("5 gentle exercises for a stronger heart", title)
            assertEquals("4 min watch · KIRVANA Care Team", meta)
            assertEquals("seated arm raises", imageCaption)
        }
        assertEquals("How to take your blood pressure at home", byId.getValue("bp-at-home").title)
        assertEquals("5 min read", byId.getValue("bp-at-home").meta)
        assertEquals(ContentType.GALLERY, byId.getValue("heart-meals").type)
        assertEquals("A week of heart-healthy meals", byId.getValue("heart-meals").title)
        assertEquals("Swap some salt for potassium-rich foods", byId.getValue("potassium-foods").title)
        assertEquals("A 10-minute walking plan for beginners", byId.getValue("walk-plan").title)
        assertEquals("How sleep affects your heart", byId.getValue("sleep-heart").title)
    }

    @Test
    fun everyItemHasItsDetail() {
        MockContent.items.forEach { item ->
            when (item.type) {
                ContentType.ARTICLE -> assertEquals(item, MockContent.articles.getValue(item.id).item)
                ContentType.VIDEO -> assertEquals(item, MockContent.videos.getValue(item.id).item)
                ContentType.GALLERY -> assertEquals(item, MockContent.galleries.getValue(item.id).item)
            }
        }
        val ids = MockContent.items.map { it.id }.toSet()
        MockContent.articles.values.forEach { a -> assertTrue(a.relatedIds.all { it in ids }) }
    }

    @Test
    fun bpArticleCopyIsVerbatim() = runTest {
        val a = repo.article("bp-explained")
        assertEquals("Blood pressure, explained", a.shortTitle)
        assertEquals(
            "What the top and bottom numbers mean, and when a reading is worth calling your doctor about.",
            a.dek,
        )
        assertEquals("Dr. Priya Raman, MD, FACC", a.reviewer)
        assertEquals("American Heart Association · Sep 2026 · 6 min", a.sourceLine)
        assertEquals("home blood pressure cuff", a.heroCaption)
        assertEquals(
            "A blood pressure reading has two numbers, like 128 over 82. Both tell your doctor how hard your heart is working.",
            a.sections.first().paragraphs.first(),
        )
        val twoNumbers = a.sections.first { it.heading == "What do the two numbers mean?" }
        assertEquals(
            "The top number is the pressure when your heart beats. The bottom number is the pressure when your heart rests between beats.",
            twoNumbers.paragraphs.first(),
        )
        assertEquals("One high reading isn't a diagnosis. What matters is the pattern over a few weeks.", a.pullQuote)
        assertEquals("Dr. Priya Raman, cardiologist", a.pullQuoteBy)
        assertEquals(listOf("bp-at-home"), a.relatedIds)
        assertTrue(a.sections.sumOf { it.paragraphs.size } >= 6)
    }

    @Test
    fun videoCopy() = runTest {
        val v = repo.video("gentle-exercises")
        assertEquals(270, v.durationSec)
        assertEquals("4 min 30 s · KIRVANA Care Team · Reviewed by Dr. Priya Raman", v.metaLine)
        assertEquals(
            "Easy moves you can do from a chair. Stop if you feel chest pain, dizziness or shortness of breath.",
            v.description,
        )
        assertTrue(v.transcript.size >= 8)
        assertTrue(v.transcript.contains(com.example.kirvana.data.model.TranscriptLine(58, "Breathe in through your nose.")))
        assertTrue(v.transcript.contains(com.example.kirvana.data.model.TranscriptLine(72, "Sit tall and raise both arms slowly.")))
        assertEquals(v.transcript.sortedBy { it.atSec }, v.transcript)
        assertTrue(v.transcript.all { it.atSec < v.durationSec })
    }

    @Test
    fun galleryCopy() = runTest {
        val g = repo.gallery("heart-meals")
        assertEquals(8, g.images.size)
        with(g.images[2]) {
            assertEquals("Breakfast: oats with berries", title)
            assertEquals(
                "Oats have fibre that helps lower cholesterol. Add berries for sweetness instead of sugar, and a few walnuts for healthy fats.",
                body,
            )
            assertEquals("KIRVANA Nutrition Team · Reviewed by a registered dietitian", credit)
            assertEquals("oatmeal, berries, walnuts", imageCaption)
        }
        assertEquals(8, g.images.map { it.title }.toSet().size)
    }

    @Test(expected = NoSuchElementException::class)
    fun unknownArticleThrows() = runTest {
        repo.article("nope")
    }
}
```

`app/src/test/java/com/example/kirvana/data/prefs/InMemoryReadingPrefsTest.kt`:

```kotlin
package com.example.kirvana.data.prefs

import com.example.kirvana.data.model.TextSize
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class InMemoryReadingPrefsTest {

    @Test
    fun defaultsToDefaultAndRemembersChoice() = runTest {
        val prefs = InMemoryReadingPrefs()
        assertEquals(TextSize.DEFAULT, prefs.textSize.first())
        prefs.setTextSize(TextSize.LARGE)
        assertEquals(TextSize.LARGE, prefs.textSize.first())
    }
}
```

`app/src/androidTest/java/com/example/kirvana/data/prefs/DataStoreReadingPrefsTest.kt`:

```kotlin
package com.example.kirvana.data.prefs

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.kirvana.data.model.TextSize
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DataStoreReadingPrefsTest {

    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    @After
    fun reset() = runBlocking { DataStoreReadingPrefs(context).setTextSize(TextSize.DEFAULT) }

    @Test
    fun persistsAcrossInstances() = runBlocking {
        DataStoreReadingPrefs(context).setTextSize(TextSize.EXTRA_LARGE)
        assertEquals(TextSize.EXTRA_LARGE, DataStoreReadingPrefs(context).textSize.first())
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

```bash
./gradlew :app:testDebugUnitTest --tests "com.example.kirvana.data.*"
```

Expected: FAIL at compile time with `Unresolved reference` errors for `AgeRange`, `Countries`, `SessionStore`, `MockAuthRepository`, `MockContentRepository`, `MockContent`, `InMemoryReadingPrefs`, etc.

- [ ] **Step 3: Implement**

**Step 3a — `data/model/Profile.kt`:**

```kotlin
package com.example.kirvana.data.model

import java.util.Locale

enum class AgeRange(val label: String) {
    UNDER_40("Under 40"),
    AGE_40_49("40–49"),
    AGE_50_59("50–59"),
    AGE_60_69("60–69"),
    AGE_70_79("70–79"),
    AGE_80_PLUS("80 or older"),
}

enum class Sex(val label: String) {
    FEMALE("Female"),
    MALE("Male"),
    INTERSEX("Intersex"),
    NOT_SAID("I'd rather not say"),
}

enum class AppLanguage(val tag: String, val label: String) {
    EN("en", "English"),
    ES("es", "Español · Spanish"),
    ZH("zh", "中文 · Chinese"),
    VI("vi", "Tiếng Việt · Vietnamese"),
    TL("tl", "Tagalog"),
    KO("ko", "한국어 · Korean");

    companion object {
        /** Device locale → preselected language (S-10d). Filipino ("fil") maps to Tagalog. */
        fun fromLocale(locale: Locale): AppLanguage {
            val language = locale.language.lowercase(Locale.ROOT)
            if (language == "fil" || language == "tl") return TL
            return entries.firstOrNull { it.tag == language } ?: EN
        }
    }
}

data class UserProfile(
    val firstName: String = "",
    val lastName: String = "",
    val nickname: String? = null,
    val ageRange: AgeRange? = null,
    val sex: Sex? = null,
    val language: AppLanguage = AppLanguage.EN,
) {
    /** "You're all set, {nickname}" — falls back to first name. */
    val displayName: String get() = nickname?.takeIf { it.isNotBlank() } ?: firstName
}

data class Consents(
    val hipaaAgreed: Boolean = false,
    val personalisedTips: Boolean = false,
    val research: Boolean = false,
)
```

**Step 3b — `data/model/Country.kt`:**

```kotlin
package com.example.kirvana.data.model

data class Country(val iso: String, val name: String, val dialCode: String) {
    /** Shown in the phone field: text, not a flag (S-07a) — e.g. "US +1". */
    val short: String get() = "$iso $dialCode"
}

object Countries {
    val all: List<Country> = listOf(
        // Designed order (S-07b): US pinned first, then most likely for the audience.
        Country("US", "United States", "+1"),
        Country("PR", "Puerto Rico", "+1"),
        Country("CA", "Canada", "+1"),
        Country("MX", "Mexico", "+52"),
        Country("PH", "Philippines", "+63"),
        Country("IN", "India", "+91"),
        Country("GB", "United Kingdom", "+44"),
        Country("VN", "Vietnam", "+84"),
        // The rest, alphabetical by name.
        Country("AU", "Australia", "+61"),
        Country("BR", "Brazil", "+55"),
        Country("CN", "China", "+86"),
        Country("CO", "Colombia", "+57"),
        Country("DO", "Dominican Republic", "+1"),
        Country("SV", "El Salvador", "+503"),
        Country("FR", "France", "+33"),
        Country("DE", "Germany", "+49"),
        Country("GT", "Guatemala", "+502"),
        Country("HT", "Haiti", "+509"),
        Country("JM", "Jamaica", "+1"),
        Country("JP", "Japan", "+81"),
        Country("NG", "Nigeria", "+234"),
        Country("KR", "South Korea", "+82"),
    )
}
```

**Step 3c — `data/model/Content.kt`:**

```kotlin
package com.example.kirvana.data.model

enum class ContentType { ARTICLE, VIDEO, GALLERY }

enum class Category(val label: String) {
    ALL("All"),
    HEART_HEALTH("Heart Health"),
    NUTRITION("Nutrition"),
    EXERCISE("Exercise"),
    LIFESTYLE("Lifestyle"),
    MENTAL_WELLBEING("Mental Wellbeing"),
}

data class ContentItem(
    val id: String,
    val type: ContentType,
    val category: Category,
    val title: String,
    val meta: String,
    /** Placeholder caption for the list image, e.g. "nurse checking blood pressure". */
    val imageCaption: String,
    val featured: Boolean = false,
    val keywords: List<String> = emptyList(),
)

/** [heading] null = intro paragraphs directly under the source line. */
data class ArticleSection(val heading: String?, val paragraphs: List<String>)

data class Article(
    val item: ContentItem,
    /** Collapsed app-bar title, e.g. "Blood pressure, explained". */
    val shortTitle: String,
    val dek: String,
    val reviewer: String,
    val sourceLine: String,
    val sections: List<ArticleSection>,
    /** Without surrounding quotation marks; the UI adds them. */
    val pullQuote: String,
    val pullQuoteBy: String,
    /** Any ContentItem ids (article, video or gallery). */
    val relatedIds: List<String>,
    /** Hero image placeholder caption (can differ from the list caption). */
    val heroCaption: String = item.imageCaption,
)

data class TranscriptLine(val atSec: Int, val text: String)

data class Video(
    val item: ContentItem,
    val durationSec: Int,
    val metaLine: String,
    val description: String,
    val transcript: List<TranscriptLine>,
)

data class GalleryImage(val title: String, val body: String, val credit: String, val imageCaption: String)

data class Gallery(val item: ContentItem, val images: List<GalleryImage>)
```

**Step 3d — `data/model/TextSize.kt`:**

```kotlin
package com.example.kirvana.data.model

/** Article body size (S-16c). Applied on top of the system font scale. */
enum class TextSize(val bodySp: Int, val lineSp: Int, val label: String) {
    DEFAULT(18, 27, "Default"),
    LARGE(22, 33, "Large"),
    EXTRA_LARGE(26, 39, "Extra large"),
}
```

**Step 3e — `data/session/SessionStore.kt`:**

```kotlin
package com.example.kirvana.data.session

import com.example.kirvana.data.model.Consents
import com.example.kirvana.data.model.Countries
import com.example.kirvana.data.model.Country
import com.example.kirvana.data.model.UserProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** In-memory session for the current run. One instance lives in AppContainer. */
class SessionStore {

    private val _profile = MutableStateFlow(UserProfile())
    val profile: StateFlow<UserProfile> = _profile.asStateFlow()
    fun updateProfile(transform: (UserProfile) -> UserProfile) = _profile.update(transform)

    private val _consents = MutableStateFlow(Consents())
    val consents: StateFlow<Consents> = _consents.asStateFlow()
    fun updateConsents(transform: (Consents) -> Consents) = _consents.update(transform)

    /** Last values typed in the auth flow (used to prefill Forgot password, OTP "sent to"). */
    @Volatile var email: String = ""
    @Volatile var phoneDigits: String = ""
    @Volatile var country: Country = Countries.all.first()
}
```

**Step 3f — `data/auth/AuthRepository.kt`:**

```kotlin
package com.example.kirvana.data.auth

enum class SocialProvider { GOOGLE, APPLE }

enum class OtpChannel { SMS, EMAIL }

sealed interface VerifyResult {
    data object Success : VerifyResult
    data class Wrong(val triesLeft: Int) : VerifyResult
    data object Expired : VerifyResult
    data object Locked : VerifyResult
}

interface AuthRepository {
    suspend fun logIn(email: String, password: String): Result<Unit>
    suspend fun signInWithProvider(provider: SocialProvider): Result<Unit>
    suspend fun startEmailSignUp(email: String, password: String): Result<Unit>
    /** (Re)issues a code: resets tries to MAX_TRIES and restarts the 10-minute timer. */
    suspend fun sendCode(channel: OtpChannel, destination: String): Result<Unit>
    suspend fun verifyCode(code: String): VerifyResult
    /** Always succeeds, so the app never reveals whether an account exists. */
    suspend fun sendPasswordReset(email: String): Result<Unit>
}
```

**Step 3g — `data/auth/MockAuthRepository.kt`:**

```kotlin
package com.example.kirvana.data.auth

import com.example.kirvana.core.Clock
import com.example.kirvana.domain.validation.EmailValidator
import com.example.kirvana.domain.validation.PasswordRule
import com.example.kirvana.domain.validation.PasswordRules
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** No backend: every call waits [latencyMs] and answers from local rules. */
class MockAuthRepository(
    private val clock: Clock,
    private val latencyMs: Long = 600,
) : AuthRepository {

    companion object {
        const val MOCK_CODE = "482735"
        const val MAX_TRIES = 3
        const val CODE_TTL_MS = 10 * 60_000L
        const val RESEND_COOLDOWN_MS = 60_000L
    }

    private val mutex = Mutex()
    private var triesLeft = MAX_TRIES
    private var issuedAt: Long? = null

    override suspend fun logIn(email: String, password: String): Result<Unit> {
        delay(latencyMs)
        return if (EmailValidator.validate(email) == null && password.isNotEmpty()) {
            Result.success(Unit)
        } else {
            Result.failure(IllegalArgumentException("Check your email and password and try again."))
        }
    }

    override suspend fun signInWithProvider(provider: SocialProvider): Result<Unit> {
        delay(latencyMs)
        return Result.success(Unit)
    }

    override suspend fun startEmailSignUp(email: String, password: String): Result<Unit> {
        delay(latencyMs)
        val allRulesMet = PasswordRules.evaluate(password).size == PasswordRule.entries.size
        return if (EmailValidator.validate(email) == null && allRulesMet) {
            Result.success(Unit)
        } else {
            Result.failure(IllegalArgumentException("Fix your email and password and try again."))
        }
    }

    override suspend fun sendCode(channel: OtpChannel, destination: String): Result<Unit> {
        delay(latencyMs)
        mutex.withLock {
            triesLeft = MAX_TRIES
            issuedAt = clock.now()
        }
        return Result.success(Unit)
    }

    override suspend fun verifyCode(code: String): VerifyResult {
        delay(latencyMs)
        return mutex.withLock {
            val issued = issuedAt
            when {
                issued == null || clock.now() - issued >= CODE_TTL_MS -> VerifyResult.Expired
                triesLeft <= 0 -> VerifyResult.Locked
                code == MOCK_CODE -> VerifyResult.Success
                else -> {
                    triesLeft -= 1
                    if (triesLeft == 0) VerifyResult.Locked else VerifyResult.Wrong(triesLeft)
                }
            }
        }
    }

    override suspend fun sendPasswordReset(email: String): Result<Unit> {
        delay(latencyMs)
        return Result.success(Unit)
    }
}
```

**Step 3h — `data/content/ContentRepository.kt`:**

```kotlin
package com.example.kirvana.data.content

import com.example.kirvana.data.model.Article
import com.example.kirvana.data.model.Category
import com.example.kirvana.data.model.ContentItem
import com.example.kirvana.data.model.Gallery
import com.example.kirvana.data.model.Video

interface ContentRepository {
    /** Featured items first. Blank [query] = no text filter; [Category.ALL] = no category filter. */
    suspend fun list(query: String, category: Category): List<ContentItem>
    /** @throws NoSuchElementException for an unknown id. */
    suspend fun article(id: String): Article
    suspend fun video(id: String): Video
    suspend fun gallery(id: String): Gallery
}
```

**Step 3i — `data/content/MockContentRepository.kt`:**

```kotlin
package com.example.kirvana.data.content

import com.example.kirvana.data.model.Article
import com.example.kirvana.data.model.Category
import com.example.kirvana.data.model.ContentItem
import com.example.kirvana.data.model.Gallery
import com.example.kirvana.data.model.Video
import kotlinx.coroutines.delay
import java.util.Locale

class MockContentRepository(private val latencyMs: Long = 800) : ContentRepository {

    override suspend fun list(query: String, category: Category): List<ContentItem> {
        delay(latencyMs)
        val words = query.trim().lowercase(Locale.ROOT).split(Regex("\\s+")).filter { it.isNotEmpty() }
        return MockContent.items
            .filter { category == Category.ALL || it.category == category }
            .filter { item ->
                if (words.isEmpty()) return@filter true
                val haystack = (item.title + " " + item.keywords.joinToString(" ")).lowercase(Locale.ROOT)
                words.all { it in haystack }
            }
            .sortedByDescending { it.featured } // stable: keeps catalogue order otherwise
    }

    override suspend fun article(id: String): Article {
        delay(latencyMs)
        return MockContent.articles[id] ?: throw NoSuchElementException("No article \"$id\"")
    }

    override suspend fun video(id: String): Video {
        delay(latencyMs)
        return MockContent.videos[id] ?: throw NoSuchElementException("No video \"$id\"")
    }

    override suspend fun gallery(id: String): Gallery {
        delay(latencyMs)
        return MockContent.galleries[id] ?: throw NoSuchElementException("No gallery \"$id\"")
    }
}
```

**Step 3j — `data/content/MockContent.kt`.** Copy marked "verbatim" comes from `screens.txt`. The rest is plain-language, medically conservative and has no dosing advice:

```kotlin
package com.example.kirvana.data.content

import com.example.kirvana.data.model.Article
import com.example.kirvana.data.model.ArticleSection
import com.example.kirvana.data.model.Category
import com.example.kirvana.data.model.ContentItem
import com.example.kirvana.data.model.ContentType
import com.example.kirvana.data.model.Gallery
import com.example.kirvana.data.model.GalleryImage
import com.example.kirvana.data.model.TranscriptLine
import com.example.kirvana.data.model.Video

object MockContent {

    private const val REVIEWER = "Dr. Priya Raman, MD, FACC"
    private const val CARDIOLOGIST = "Dr. Priya Raman, cardiologist"
    private const val NUTRITION_CREDIT = "KIRVANA Nutrition Team · Reviewed by a registered dietitian"

    private val bpExplained = ContentItem(
        id = "bp-explained",
        type = ContentType.ARTICLE,
        category = Category.HEART_HEALTH,
        title = "Your blood pressure numbers, explained",            // verbatim S-15a
        meta = "6 min read · American Heart Association",            // verbatim S-15a
        imageCaption = "nurse checking blood pressure",              // verbatim S-15a
        featured = true,
        keywords = listOf("blood pressure", "heart", "systolic", "diastolic", "hypertension", "numbers", "reading"),
    )
    private val gentleExercises = ContentItem(
        id = "gentle-exercises",
        type = ContentType.VIDEO,
        category = Category.EXERCISE,
        title = "5 gentle exercises for a stronger heart",           // verbatim S-15a
        meta = "4 min watch · KIRVANA Care Team",                    // verbatim S-15a
        imageCaption = "seated arm raises",                          // verbatim S-17
        keywords = listOf("exercise", "chair", "seated", "stretch", "movement", "arms"),
    )
    private val bpAtHome = ContentItem(
        id = "bp-at-home",
        type = ContentType.ARTICLE,
        category = Category.HEART_HEALTH,
        title = "How to take your blood pressure at home",          // verbatim S-16b
        meta = "5 min read",                                         // verbatim S-16b
        imageCaption = "arm in a blood pressure cuff at a kitchen table",
        keywords = listOf("blood pressure", "monitor", "cuff", "measure", "home", "reading"),
    )
    private val heartMeals = ContentItem(
        id = "heart-meals",
        type = ContentType.GALLERY,
        category = Category.NUTRITION,
        title = "A week of heart-healthy meals",                    // verbatim S-18
        meta = "8 photos · KIRVANA Nutrition Team",
        imageCaption = "oatmeal, berries, walnuts",
        keywords = listOf("meals", "food", "recipes", "breakfast", "lunch", "dinner", "oats", "berries", "fibre", "cholesterol"),
    )
    private val potassiumFoods = ContentItem(
        id = "potassium-foods",
        type = ContentType.ARTICLE,
        category = Category.NUTRITION,
        title = "Swap some salt for potassium-rich foods",
        meta = "4 min read · KIRVANA Nutrition Team",
        imageCaption = "bananas, beans and spinach on a counter",
        keywords = listOf("potassium", "salt", "banana", "sodium", "food", "diet"),
    )
    private val walkPlan = ContentItem(
        id = "walk-plan",
        type = ContentType.ARTICLE,
        category = Category.EXERCISE,
        title = "A 10-minute walking plan for beginners",
        meta = "3 min read · KIRVANA Care Team",
        imageCaption = "two people walking in a park",
        keywords = listOf("walking", "walk", "exercise", "steps", "beginner", "activity"),
    )
    private val sleepHeart = ContentItem(
        id = "sleep-heart",
        type = ContentType.ARTICLE,
        category = Category.LIFESTYLE,
        title = "How sleep affects your heart",
        meta = "5 min read · KIRVANA Care Team",
        imageCaption = "bedroom in soft morning light",
        keywords = listOf("sleep", "rest", "snoring", "sleep apnea", "habits"),
    )

    /** Catalogue order. Mental Wellbeing intentionally has no items (empty-category state). */
    val items: List<ContentItem> = listOf(
        bpExplained, gentleExercises, bpAtHome, heartMeals, potassiumFoods, walkPlan, sleepHeart,
    )

    val articles: Map<String, Article> = listOf(
        Article(
            item = bpExplained,
            shortTitle = "Blood pressure, explained",                                      // verbatim S-16b
            dek = "What the top and bottom numbers mean, and when a reading is worth calling your doctor about.", // verbatim S-16a
            reviewer = REVIEWER,                                                           // verbatim S-16a
            sourceLine = "American Heart Association · Sep 2026 · 6 min",                  // verbatim S-16a
            heroCaption = "home blood pressure cuff",                                      // verbatim S-16a
            sections = listOf(
                ArticleSection(
                    heading = null,
                    paragraphs = listOf(
                        "A blood pressure reading has two numbers, like 128 over 82. Both tell your doctor how hard your heart is working.", // verbatim S-16a
                        "You don't need to remember every detail. Knowing what the numbers mean helps you notice changes and ask good questions at your next visit.",
                    ),
                ),
                ArticleSection(
                    heading = "What do the two numbers mean?",                                // verbatim S-16b
                    paragraphs = listOf(
                        "The top number is the pressure when your heart beats. The bottom number is the pressure when your heart rests between beats.", // verbatim S-16b
                        "Doctors call the top number systolic and the bottom number diastolic. Both matter, and either one can be too high.",
                    ),
                ),
                ArticleSection(
                    heading = "What is a healthy reading?",
                    paragraphs = listOf(
                        "For most adults, a reading under 120 over 80 is in the normal range. A top number from 120 to 129 is called elevated.",
                        "Readings of 130 over 80 or higher, when they happen again and again, may mean high blood pressure. Your doctor will look at your readings over time before deciding anything.",
                        "Your own goal may be different because of your age, health or medicines. Ask your doctor which numbers are right for you.",
                    ),
                ),
                ArticleSection(
                    heading = "When should I call my doctor?",
                    paragraphs = listOf(
                        "Call your doctor if your readings are higher than usual for several days in a row, or if they are often above the goal you agreed on.",
                        "If a reading is higher than 180 over 120, wait five minutes and check again. If it is still that high, call your doctor right away.",
                        "Call 911 if a high reading comes with chest pain, shortness of breath, back pain, numbness, weakness, a change in vision or trouble speaking.",
                    ),
                ),
            ),
            pullQuote = "One high reading isn't a diagnosis. What matters is the pattern over a few weeks.", // verbatim S-16b
            pullQuoteBy = CARDIOLOGIST,                                                    // verbatim S-16b
            relatedIds = listOf("bp-at-home"),
        ),
        Article(
            item = bpAtHome,
            shortTitle = "Blood pressure at home",
            dek = "A few simple habits make your home readings more accurate and more useful to your doctor.",
            reviewer = REVIEWER,
            sourceLine = "KIRVANA Care Team · Aug 2026 · 5 min",
            heroCaption = "upper-arm blood pressure monitor on a table",
            sections = listOf(
                ArticleSection(
                    heading = null,
                    paragraphs = listOf(
                        "Checking your blood pressure at home shows your doctor how your numbers look in everyday life, not just at the clinic.",
                    ),
                ),
                ArticleSection(
                    heading = "Before you start",
                    paragraphs = listOf(
                        "Use an upper-arm cuff that fits your arm. If you're not sure about the size, ask your pharmacist or care team to check it.",
                        "Avoid caffeine, exercise and smoking for 30 minutes before you measure. Use the bathroom first.",
                    ),
                ),
                ArticleSection(
                    heading = "How to sit",
                    paragraphs = listOf(
                        "Sit in a chair with your back supported and both feet flat on the floor. Don't cross your legs.",
                        "Rest your arm on a table so the cuff is at the level of your heart. Put the cuff on bare skin, not over a sleeve.",
                        "Sit quietly for five minutes before you start, and don't talk while the cuff is working.",
                    ),
                ),
                ArticleSection(
                    heading = "Take two readings",
                    paragraphs = listOf(
                        "Take two readings, one minute apart, in the morning and again in the evening. Write down both numbers, or let your monitor save them.",
                        "Bring your log or your monitor to your next visit so your doctor can see the pattern.",
                    ),
                ),
            ),
            pullQuote = "Sit still, feet flat, arm at heart level. Small habits make your numbers more accurate.",
            pullQuoteBy = CARDIOLOGIST,
            relatedIds = listOf("bp-explained"),
        ),
        Article(
            item = potassiumFoods,
            shortTitle = "Potassium-rich foods",
            dek = "Eating less salt and more potassium can help keep your blood pressure in a healthy range.",
            reviewer = "Dana Ortiz, RD, registered dietitian",
            sourceLine = "KIRVANA Nutrition Team · Jul 2026 · 4 min",
            sections = listOf(
                ArticleSection(
                    heading = null,
                    paragraphs = listOf(
                        "Most of the salt we eat comes from packaged and restaurant food, not from the salt shaker. Cutting back on salt and adding potassium-rich foods can help your heart.",
                    ),
                ),
                ArticleSection(
                    heading = "Why potassium helps",
                    paragraphs = listOf(
                        "Potassium helps your body get rid of extra sodium. It also helps ease tension in the walls of your blood vessels.",
                    ),
                ),
                ArticleSection(
                    heading = "Foods to try",
                    paragraphs = listOf(
                        "Bananas, oranges, potatoes with the skin on, beans, lentils, spinach, tomatoes and plain yogurt are all good sources.",
                        "Choose fresh or frozen vegetables without added sauces. Rinse canned beans to wash away some of the salt.",
                        "Season food with herbs, lemon, garlic or pepper instead of salt. Your taste buds adjust in a few weeks.",
                    ),
                ),
                ArticleSection(
                    heading = "Check with your doctor first",
                    paragraphs = listOf(
                        "If you have kidney disease or take certain blood pressure or heart medicines, too much potassium can be harmful. Ask your doctor before making big changes to what you eat.",
                    ),
                ),
            ),
            pullQuote = "Small swaps add up. Start with one meal a day.",
            pullQuoteBy = "Dana Ortiz, registered dietitian",
            relatedIds = listOf("heart-meals", "bp-explained"),
        ),
        Article(
            item = walkPlan,
            shortTitle = "10-minute walking plan",
            dek = "Start small and build up. Ten minutes a day is a good first step for your heart.",
            reviewer = REVIEWER,
            sourceLine = "KIRVANA Care Team · Jun 2026 · 3 min",
            sections = listOf(
                ArticleSection(
                    heading = null,
                    paragraphs = listOf(
                        "Walking is one of the easiest ways to be more active. You don't need special equipment, just comfortable shoes and a safe place to walk.",
                    ),
                ),
                ArticleSection(
                    heading = "Weeks 1 and 2",
                    paragraphs = listOf(
                        "Walk for 10 minutes on most days at a pace where you can still talk. If 10 minutes feels like too much, start with 5 and add a minute each day.",
                    ),
                ),
                ArticleSection(
                    heading = "Weeks 3 and 4",
                    paragraphs = listOf(
                        "Add a second 10-minute walk on a few days, or make one walk a little longer. Walking after meals is a good habit to build.",
                        "Track your steps or minutes so you can see your progress over time.",
                    ),
                ),
                ArticleSection(
                    heading = "Stay safe",
                    paragraphs = listOf(
                        "Warm up with a slow first few minutes and cool down at the end.",
                        "Stop and rest if you feel chest pain, dizziness or shortness of breath. Call your doctor if it happens again.",
                        "Talk to your doctor before starting a new activity plan, especially if you have a heart condition.",
                    ),
                ),
            ),
            pullQuote = "The best exercise is the one you'll keep doing.",
            pullQuoteBy = CARDIOLOGIST,
            relatedIds = listOf("gentle-exercises"),
        ),
        Article(
            item = sleepHeart,
            shortTitle = "Sleep and your heart",
            dek = "Good sleep gives your heart time to rest and recover.",
            reviewer = REVIEWER,
            sourceLine = "KIRVANA Care Team · May 2026 · 5 min",
            sections = listOf(
                ArticleSection(
                    heading = null,
                    paragraphs = listOf(
                        "Most adults need 7 to 9 hours of sleep a night. Regularly getting less can raise your risk of high blood pressure and heart disease.",
                    ),
                ),
                ArticleSection(
                    heading = "What happens while you sleep",
                    paragraphs = listOf(
                        "During deep sleep, your heart rate slows and your blood pressure drops. This gives your heart and blood vessels a break.",
                        "When sleep is short or broken, your blood pressure may stay higher for longer.",
                    ),
                ),
                ArticleSection(
                    heading = "Habits that help",
                    paragraphs = listOf(
                        "Go to bed and get up at the same time each day, even on weekends.",
                        "Keep your bedroom cool, dark and quiet. Put screens away 30 minutes before bed.",
                        "Avoid caffeine in the afternoon and large meals late in the evening.",
                    ),
                ),
                ArticleSection(
                    heading = "When to talk to your doctor",
                    paragraphs = listOf(
                        "Loud snoring, gasping during sleep or feeling very tired during the day can be signs of sleep apnea. It can be treated, so mention it at your next visit.",
                    ),
                ),
            ),
            pullQuote = "Sleep is not lost time. It's when your heart gets to slow down.",
            pullQuoteBy = CARDIOLOGIST,
            relatedIds = listOf("walk-plan", "bp-explained"),
        ),
    ).associateBy { it.item.id }

    val videos: Map<String, Video> = listOf(
        Video(
            item = gentleExercises,
            durationSec = 270,
            metaLine = "4 min 30 s · KIRVANA Care Team · Reviewed by Dr. Priya Raman", // verbatim S-17
            description = "Easy moves you can do from a chair. Stop if you feel chest pain, dizziness or shortness of breath.", // verbatim S-17
            transcript = listOf(
                TranscriptLine(0, "Welcome. Today we'll do five gentle moves you can do from a chair."),
                TranscriptLine(12, "Sit near the front of a sturdy chair with your feet flat on the floor."),
                TranscriptLine(26, "Go at your own pace. If you feel chest pain, dizziness or shortness of breath, stop and rest."),
                TranscriptLine(42, "Let's warm up with a few slow, deep breaths."),
                TranscriptLine(58, "Breathe in through your nose."),                // verbatim S-17
                TranscriptLine(65, "Breathe out slowly through your mouth."),
                TranscriptLine(72, "Sit tall and raise both arms slowly."),         // verbatim S-17
                TranscriptLine(90, "Lower them back down. Let's do that five more times."),
                TranscriptLine(120, "Next, march your feet in place, one at a time."),
                TranscriptLine(160, "Now roll your shoulders forward, then backward."),
                TranscriptLine(195, "Straighten one leg, hold for three seconds, then lower it. Switch legs."),
                TranscriptLine(235, "Finish with three slow breaths. Well done."),
                TranscriptLine(255, "Try these moves most days, and talk to your doctor before starting anything new."),
            ),
        ),
    ).associateBy { it.item.id }

    val galleries: Map<String, Gallery> = listOf(
        Gallery(
            item = heartMeals,
            images = listOf(
                GalleryImage(
                    title = "Start with the plate method",
                    body = "Fill half your plate with vegetables, a quarter with whole grains and a quarter with lean protein like fish, beans or chicken.",
                    credit = NUTRITION_CREDIT,
                    imageCaption = "plate with vegetables, brown rice and fish",
                ),
                GalleryImage(
                    title = "Shopping list basics",
                    body = "Stock up on oats, beans, frozen vegetables, fruit, unsalted nuts and plain yogurt. Check labels and choose lower-sodium options.",
                    credit = NUTRITION_CREDIT,
                    imageCaption = "grocery basket with vegetables and fruit",
                ),
                GalleryImage(
                    title = "Breakfast: oats with berries",                                    // verbatim S-18
                    body = "Oats have fibre that helps lower cholesterol. Add berries for sweetness instead of sugar, and a few walnuts for healthy fats.", // verbatim S-18
                    credit = NUTRITION_CREDIT,                                                 // verbatim S-18
                    imageCaption = "oatmeal, berries, walnuts",                                // verbatim S-18
                ),
                GalleryImage(
                    title = "Lunch: bean and vegetable soup",
                    body = "Make a big pot on Sunday for easy lunches. Use low-sodium broth and add herbs and garlic for flavour.",
                    credit = NUTRITION_CREDIT,
                    imageCaption = "bowl of bean and vegetable soup",
                ),
                GalleryImage(
                    title = "Snack: fruit and unsalted nuts",
                    body = "An apple or a handful of unsalted almonds keeps you going between meals without extra salt or sugar.",
                    credit = NUTRITION_CREDIT,
                    imageCaption = "apple slices and almonds",
                ),
                GalleryImage(
                    title = "Dinner: baked salmon with greens",
                    body = "Oily fish like salmon has omega-3 fats that are good for your heart. Aim for fish twice a week.",
                    credit = NUTRITION_CREDIT,
                    imageCaption = "baked salmon with green beans",
                ),
                GalleryImage(
                    title = "Dinner: chicken and vegetable stir-fry",
                    body = "Use lots of colourful vegetables and a little low-sodium soy sauce. Serve with brown rice for extra fibre.",
                    credit = NUTRITION_CREDIT,
                    imageCaption = "chicken and vegetable stir-fry in a pan",
                ),
                GalleryImage(
                    title = "Dessert: yogurt with fruit",
                    body = "Plain yogurt topped with sliced fruit is a sweet finish without added sugar. A little cinnamon adds flavour.",
                    credit = NUTRITION_CREDIT,
                    imageCaption = "yogurt topped with sliced peaches",
                ),
            ),
        ),
    ).associateBy { it.item.id }
}
```

**Step 3k — `data/prefs/ReadingPrefsRepository.kt`:**

```kotlin
package com.example.kirvana.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.kirvana.data.model.TextSize
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import java.io.IOException

interface ReadingPrefsRepository {
    val textSize: Flow<TextSize>
    suspend fun setTextSize(size: TextSize)
}

private val Context.readingPrefsDataStore: DataStore<Preferences> by preferencesDataStore(name = "reading_prefs")

class DataStoreReadingPrefs(context: Context) : ReadingPrefsRepository {

    private val store = context.applicationContext.readingPrefsDataStore
    private val key = stringPreferencesKey("text_size")

    override val textSize: Flow<TextSize> = store.data
        .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
        .map { prefs -> prefs[key]?.let { name -> TextSize.entries.firstOrNull { it.name == name } } ?: TextSize.DEFAULT }
        .distinctUntilChanged()

    override suspend fun setTextSize(size: TextSize) {
        store.edit { it[key] = size.name }
    }
}

class InMemoryReadingPrefs(initial: TextSize = TextSize.DEFAULT) : ReadingPrefsRepository {
    private val state = MutableStateFlow(initial)
    override val textSize: Flow<TextSize> = state.asStateFlow()
    override suspend fun setTextSize(size: TextSize) {
        state.value = size
    }
}
```

**Step 3l — `di/AppContainer.kt`:**

```kotlin
package com.example.kirvana.di

import android.content.Context
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import com.example.kirvana.KirvanaApp
import com.example.kirvana.core.Clock
import com.example.kirvana.core.SystemClock
import com.example.kirvana.data.auth.AuthRepository
import com.example.kirvana.data.auth.MockAuthRepository
import com.example.kirvana.data.content.ContentRepository
import com.example.kirvana.data.content.MockContentRepository
import com.example.kirvana.data.prefs.DataStoreReadingPrefs
import com.example.kirvana.data.prefs.ReadingPrefsRepository
import com.example.kirvana.data.session.SessionStore

/** Manual DI. One instance per process, owned by KirvanaApp. */
class AppContainer(context: Context) {
    val clock: Clock = SystemClock
    val session = SessionStore()
    val auth: AuthRepository = MockAuthRepository(clock)
    val content: ContentRepository = MockContentRepository()
    val readingPrefs: ReadingPrefsRepository = DataStoreReadingPrefs(context.applicationContext)
}

/**
 * Use inside `viewModelFactory { initializer { val c = appContainer(); MyViewModel(c.auth) } }`.
 */
fun CreationExtras.appContainer(): AppContainer =
    (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as KirvanaApp).container
```

**Step 3m — `KirvanaApp.kt`** (replace contents):

```kotlin
package com.example.kirvana

import android.app.Application
import com.example.kirvana.di.AppContainer

class KirvanaApp : Application() {
    /** Public setter so instrumented tests can swap in a container with fakes. */
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
```

- [ ] **Step 4: Run tests to verify they pass**

```bash
./gradlew :app:testDebugUnitTest --tests "com.example.kirvana.data.*"
./gradlew :app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.example.kirvana.data.prefs.DataStoreReadingPrefsTest
./gradlew :app:assembleDebug
```

Expected: `BUILD SUCCESSFUL`. Every test in ProfileModelTest, CountriesTest, SessionStoreTest, MockAuthRepositoryTest (12), MockContentRepositoryTest (15) and InMemoryReadingPrefsTest passes, and DataStoreReadingPrefsTest passes on the emulator.

- [ ] **Step 5: Manual check**

There is no UI in this task. Launch the app once (`./gradlew :app:installDebug`, then open it) and check in Logcat that it does not crash with `UninitializedPropertyAccessException`, which would mean `KirvanaApp` is not registered in the manifest. Proofread `MockContent.kt` against S-15a, S-16a/b, S-17 and S-18 in `screens.txt`. The `·` must be U+00B7, `40–49` must use an en dash, and apostrophes stay straight (`'`) to match the source.

- [ ] **Step 6: Commit**

```bash
git add app/src/main/java/com/example/kirvana/data app/src/main/java/com/example/kirvana/di \
  app/src/main/java/com/example/kirvana/KirvanaApp.kt \
  app/src/test/java/com/example/kirvana/data app/src/androidTest/java/com/example/kirvana/data
git commit -m "feat(data): add models, session store, mock auth and content repositories, reading prefs and AppContainer"
```

---


## Phase 0 — Shared components (Tasks 5–6)

This phase builds every shared composable in `com.example.kirvana.ui.components` (the contract's "Component API"), pixel-matched to the README component specs and the `data-screen-label="Design system"` frame plus the screen frames that use them.
Depends on Task 2 (theme: `KColors`, `KTypography`, `KTextExtras`, `KShapes`, `KShadow`/`kShadow`, `KirvanaTheme`), Task 3 (`PasswordRule`, `PasswordRules`) and Task 4 (`ContentItem`, `ContentType`, `Category`).
Task 5 (form & action components) and Task 6 (selection, navigation & content components) touch disjoint files; Task 6 may run in parallel with Task 4 as long as the content cards (`ContentCards.kt`, `ContentIcons.kt`) are done last, after Task 4 has merged.

---

### Task 5: Form & action components

**Screens:** used by S-02…S-18 (buttons, fields, OTP, alerts, top bar, social sign-in). Visual reference: design frame "Design system" → Components (BUTTONS, TEXT FIELD, OTP INPUT, INLINE ALERTS, TOP APP BAR) and S-04, S-05, S-06a/b/c, S-08a–e.

#### Vector assets needed by Tasks 5 and 6 (do this first)

Material Symbols with no matching `Icons.Rounded.*` and brand logos are imported as vector XML into `app/src/main/res/drawable/`:

| Symbol / asset | File | Used in |
|---|---|---|
| `arrow_outward` | `ic_arrow_outward.xml` | `PrimaryButton` (48dp blue circle) |
| `ecg_heart` | `ic_ecg_heart.xml` | `Wordmark` logo tile (Task 6) |
| `monitor_heart` | `ic_monitor_heart.xml` | `KBottomNav` "Check" tab (Task 6) |
| `local_library` | `ic_local_library.xml` | `KBottomNav` "Learn" tab (Task 6) |
| Google "G" logo (multicolour, official) | `ic_google_g.xml` | `GoogleButton` |
| Apple logo (official, monochrome) | `ic_apple_logo.xml` | `AppleButton` |

How to add them:
- **Material Symbols** (`ic_arrow_outward`, `ic_ecg_heart`, `ic_monitor_heart`, `ic_local_library`): Android Studio → File → New → Vector Asset → Clip art → Material Symbols **Rounded**, weight 400, fill 0, grade 0, optical size 24 → name exactly as in the table. If your Android Studio only offers the old Material Icons set, download the SVG from https://fonts.google.com/icons (style Rounded, Fill 0, Weight 400, Grade 0, Optical size 24) and import it with Vector Asset → Local file (SVG). Size 24×24dp, leave colour black (Compose tints it).
- **Google G**: download the official "G" logo SVG from Google's Sign-In branding guidelines (https://developers.google.com/identity/branding-guidelines → "Download Google sign-in assets"), import via Vector Asset → Local file → `ic_google_g.xml`, 24×24dp. Do **not** redraw or recolour it; it is rendered with `Image` (no tint).
- **Apple logo**: download the official Apple logo from Apple's "Sign in with Apple" resources (https://developer.apple.com/design/resources/ → Sign in with Apple), import the logo-only SVG via Vector Asset → Local file → `ic_apple_logo.xml`, 24×24dp. It is rendered white via `ColorFilter.tint(Color.White)`.

Icons used from `Icons.Rounded.*` (no asset needed): `Info`, `Error`, `CheckCircle`, `Lock`, `Visibility`, `VisibilityOff`, `RadioButtonUnchecked`, `RadioButtonChecked`, `Check`, `Schedule`, `ArrowBackIosNew`, `ChevronRight`, `PlayCircle`, `Article`, `SmartDisplay`, `PhotoLibrary`, `Home`, `Person` (all in `androidx.compose.material:material-icons-extended`, added in Task 1).

**Files:**
- Create: `app/src/main/res/drawable/ic_arrow_outward.xml`, `ic_ecg_heart.xml`, `ic_monitor_heart.xml`, `ic_local_library.xml`, `ic_google_g.xml`, `ic_apple_logo.xml` (imported, see table)
- Create: `app/src/main/java/com/example/kirvana/ui/components/Modifiers.kt`
- Create: `app/src/main/java/com/example/kirvana/ui/components/Buttons.kt`
- Create: `app/src/main/java/com/example/kirvana/ui/components/KTextField.kt`
- Create: `app/src/main/java/com/example/kirvana/ui/components/PasswordRulesChecklist.kt`
- Create: `app/src/main/java/com/example/kirvana/ui/components/OtpField.kt`
- Create: `app/src/main/java/com/example/kirvana/ui/components/InlineAlert.kt`
- Create: `app/src/main/java/com/example/kirvana/ui/components/TopBar.kt`
- Create: `app/src/main/java/com/example/kirvana/ui/components/FormComponentsPreview.kt`
- Test: `app/src/test/java/com/example/kirvana/ui/components/OtpInputTest.kt`
- Test: `app/src/androidTest/java/com/example/kirvana/ui/components/FormComponentsTest.kt`

**Interfaces:**
- Consumes:
  - `com.example.kirvana.ui.theme.{KColors, KShapes, KTextExtras, KirvanaTheme}` and `MaterialTheme.typography` roles `labelLarge (17/24/500)`, `labelMedium (14/20/500)`, `bodyMedium (16/24/400)`, `bodySmall (14/20/400)`, `titleLarge (20/28/500)`, `headlineLarge (28/36/500)` (Task 2)
  - `com.example.kirvana.domain.validation.PasswordRule` (`entries`, `.label`) and `PasswordRules.header(met: Set<PasswordRule>): String` (Task 3)
- Produces (exact contract signatures, package `com.example.kirvana.ui.components`):
  ```kotlin
  @Composable fun PrimaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true, disabledReason: String? = null)
  @Composable fun SecondaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, leadingIcon: ImageVector? = null)
  @Composable fun LinkButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier)
  @Composable fun BottomActionBar(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit)
  @Composable fun InfoLine(text: String, modifier: Modifier = Modifier, icon: ImageVector = Icons.Rounded.Info)
  enum class FieldStatus { Default, Error, Valid, Disabled }
  @Composable fun KTextField(value: String, onValueChange: (String) -> Unit, label: String, modifier: Modifier = Modifier, placeholder: String? = null, status: FieldStatus = FieldStatus.Default, errorMessage: String? = null, isPassword: Boolean = false, keyboardOptions: KeyboardOptions = KeyboardOptions.Default, onFocusLost: () -> Unit = {}, leading: (@Composable () -> Unit)? = null, singleLine: Boolean = true)
  @Composable fun PasswordRulesChecklist(met: Set<PasswordRule>, modifier: Modifier = Modifier)
  enum class OtpVisualState { Default, Error, Expired, Success }
  @Composable fun OtpField(value: String, onValueChange: (String) -> Unit, visualState: OtpVisualState, modifier: Modifier = Modifier, focusRequester: FocusRequester = remember { FocusRequester() }, length: Int = 6)
  enum class AlertKind { Info, Success, Warning, Error }
  @Composable fun InlineAlert(kind: AlertKind, text: String, modifier: Modifier = Modifier, icon: ImageVector? = null, liveRegion: Boolean = false)
  @Composable fun KTopBar(onBack: (() -> Unit)?, modifier: Modifier = Modifier, title: String? = null, navIcon: ImageVector = Icons.Rounded.ArrowBackIosNew, navContentDescription: String = "Back", actions: @Composable RowScope.() -> Unit = {})
  @Composable fun KIconAction(icon: ImageVector, contentDescription: String, onClick: () -> Unit, modifier: Modifier = Modifier, tint: Color = KColors.Ink)
  @Composable fun ScreenTitle(text: String, modifier: Modifier = Modifier)
  // Contract extension (additive, defaulted): compact = 3-across grid style used on S-05 ("Google" / "Apple", 14sp, logo + label centred)
  @Composable fun GoogleButton(onClick: () -> Unit, modifier: Modifier = Modifier, label: String = "Continue with Google", compact: Boolean = false)
  @Composable fun AppleButton(onClick: () -> Unit, modifier: Modifier = Modifier, label: String = "Continue with Apple", compact: Boolean = false)
  // internal helpers (same package only): Modifier.pillFocusRing(visible), Modifier.dashedBorder(width, color, cornerRadius), sanitizeOtpInput(previous, raw, length)
  ```

**Acceptance (from spec):**
- Primary button: 60dp min height, full width, pill, fill `Ink #1C1F26`, white 17sp/500 label left-aligned, padding 0 6 0 24, 48dp `Primary` circle with white `arrow_outward` 24dp. Pressed: circle turns `PrimaryPressed` and a focus ring (2dp white + 2dp primary) shows; keyboard focus shows the same ring.
- Disabled primary: fill `#E4E7EC`, text `#5B6270` (16sp/500, centred), **no** arrow circle, followed by an `InfoLine` (`info` 20dp + 14sp `#444B59`, gap 8) explaining why; the node is not enabled.
- Secondary: 56dp, pill, white, 1dp `#8C93A0`, 16sp/500 ink label; optional leading icon 24dp primary at start (padding 0 20, label centred).
- Link: 16sp/500 primary, underlined, min height 48dp.
- Bottom action bar: pinned, padding 16 top / 24 sides / 24 bottom + navigation-bar inset, gap 8.
- Text field: label 14/500 above (gap 6; label turns primary when focused, error-red in error, `#5B6270` when disabled); 56dp min, radius 16, white, 1dp `#8C93A0`; focused 2dp primary; Error 2dp `#B3261E` + trailing `error` + message row below (`error` 18 + 14sp red, gap 6) that is announced politely and exposed as error semantics; Valid trailing `check_circle` success green; Disabled `#E4E7EC` fill, dashed 1dp border, trailing `lock`; placeholder `#444B59`; password: trailing 48dp `visibility`/`visibility_off` toggle whose content description flips "Show password" ↔ "Hide password".
- `onFocusLost` is called only when the field loses focus after having had it (never on first composition) — this is how email validation runs on blur.
- Password checklist: header from `PasswordRules.header(met)`; rule rows `radio_button_unchecked` + `#444B59` 16sp/400 until met, then `check_circle` + success green + 500 weight; container white radius 24 padding 16 gap 10, switching to `SuccessContainer` radius 20 + green header when all 4 met; each row is one TalkBack node "One number, done" / "One number, not done", polite live region.
- OTP: ONE `BasicTextField` drawn as 6 boxes (60dp min, gap 8, digit 28sp/500); Default box radius 16 white 1dp border; current box (focused, next empty) 2dp primary + 2×28dp caret; Error: all boxes 2dp `#B3261E` on `#FCE9E7` radius 20; Expired: dashed 1dp `#8C93A0` on `#E4E7EC`, radius 20, input disabled; Success: 2dp `#1E7B4A` on `#E4F3EA`. Only digits accepted, max 6; paste/autofill of a longer string fills all 6. Single semantics node "Verification code, N of 6 digits entered"; SMS autofill content type.
- Inline alert: radius 20, padding 12 16, gap 12, 24dp icon + 16/24 text, container fill + on-colour, always icon + text; optional polite live region.
- Top app bar: 64dp min, padding 0 16, back = 48dp white circle with `arrow_back_ios_new` 24 ("Back"); optional title 20/28/500 (heading); action icons 48dp targets.
- Google: white, 1dp `#8C93A0` border, official multicolour G. Apple: `#000` fill, white official logo + white text. Full-width (S-04: 56dp, padding 0 20, label centred 16sp/500) or compact (S-05 grid: logo 20/18 + label 14sp/500 centred, gap 8).
- Every text container uses `heightIn(min = …)`, never a fixed height; all touch targets ≥ 48dp.

- [ ] **Step 1: Write the failing test**

`app/src/test/java/com/example/kirvana/ui/components/OtpInputTest.kt`
```kotlin
package com.example.kirvana.ui.components

import org.junit.Assert.assertEquals
import org.junit.Test

class OtpInputTest {

    @Test fun typing_filters_non_digits() {
        assertEquals("482", sanitizeOtpInput(previous = "", raw = "48a2", length = 6))
    }

    @Test fun paste_into_empty_field_takes_first_six() {
        assertEquals("482735", sanitizeOtpInput(previous = "", raw = "482735999", length = 6))
    }

    @Test fun paste_after_existing_digits_replaces_with_pasted_code() {
        assertEquals("482735", sanitizeOtpInput(previous = "48", raw = "48482735", length = 6))
    }

    @Test fun typing_seventh_digit_is_ignored() {
        assertEquals("482735", sanitizeOtpInput(previous = "482735", raw = "4827351", length = 6))
    }

    @Test fun backspace_removes_last_digit() {
        assertEquals("4827", sanitizeOtpInput(previous = "48273", raw = "4827", length = 6))
    }

    @Test fun formatted_sms_code_with_spaces_and_dash() {
        assertEquals("482735", sanitizeOtpInput(previous = "", raw = "482-735", length = 6))
    }
}
```

`app/src/androidTest/java/com/example/kirvana/ui/components/FormComponentsTest.kt`
```kotlin
package com.example.kirvana.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import com.example.kirvana.domain.validation.PasswordRule
import com.example.kirvana.ui.theme.KirvanaTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class FormComponentsTest {

    @get:Rule val rule = createComposeRule()

    @Test fun disabledPrimaryButton_showsReason_andIsNotEnabled() {
        var clicks = 0
        rule.setContent {
            KirvanaTheme {
                PrimaryButton(
                    text = "Create account",
                    onClick = { clicks++ },
                    enabled = false,
                    disabledReason = "Enter your email and a password that meets all 4 needs.",
                )
            }
        }
        rule.onNodeWithText("Create account").assertIsNotEnabled().performClick()
        rule.onNodeWithText("Enter your email and a password that meets all 4 needs.").assertIsDisplayed()
        assertEquals(0, clicks)
    }

    @Test fun enabledPrimaryButton_clicks_andHasNoReason() {
        var clicks = 0
        rule.setContent {
            KirvanaTheme { PrimaryButton(text = "Get started", onClick = { clicks++ }) }
        }
        rule.onNodeWithText("Get started").assertIsEnabled().performClick()
        assertEquals(1, clicks)
    }

    @Test fun textFieldError_showsMessage_andExposesErrorSemantics() {
        val message = "This email is missing its ending. Try margaret.ellis@gmail.com"
        rule.setContent {
            KirvanaTheme {
                KTextField(
                    value = "margaret.ellis@gmail",
                    onValueChange = {},
                    label = "Email",
                    status = FieldStatus.Error,
                    errorMessage = message,
                )
            }
        }
        rule.onNodeWithText(message).assertIsDisplayed()
        rule.onNode(
            hasSetTextAction() and hasContentDescription("Email") and
                SemanticsMatcher.expectValue(SemanticsProperties.Error, message),
        ).assertExists()
    }

    @Test fun passwordToggle_flipsContentDescription() {
        rule.setContent {
            KirvanaTheme {
                var value by remember { mutableStateOf("Sunrise#2026") }
                KTextField(value = value, onValueChange = { value = it }, label = "Password", isPassword = true)
            }
        }
        rule.onNodeWithContentDescription("Show password").performClick()
        rule.onNodeWithContentDescription("Hide password").assertExists()
        rule.onNodeWithContentDescription("Show password").assertDoesNotExist()
        rule.onNodeWithContentDescription("Hide password").performClick()
        rule.onNodeWithContentDescription("Show password").assertExists()
    }

    @Test fun onFocusLost_firesOnlyAfterFieldHadFocus() {
        var lost = 0
        rule.setContent {
            KirvanaTheme {
                Column {
                    KTextField(value = "", onValueChange = {}, label = "Email", onFocusLost = { lost++ },
                        modifier = Modifier.testTag("email"))
                    KTextField(value = "", onValueChange = {}, label = "Password", isPassword = true,
                        modifier = Modifier.testTag("password"))
                }
            }
        }
        rule.waitForIdle()
        assertEquals(0, lost)
        rule.onNode(hasSetTextAction() and hasContentDescription("Email")).performClick()
        rule.waitForIdle()
        assertEquals(0, lost)
        rule.onNode(hasSetTextAction() and hasContentDescription("Password")).performClick()
        rule.waitForIdle()
        assertEquals(1, lost)
    }

    @Test fun otpField_filtersDigits_pasteFillsAll_singleNode() {
        var captured = ""
        rule.setContent {
            KirvanaTheme {
                var code by remember { mutableStateOf("") }
                OtpField(
                    value = code,
                    onValueChange = { code = it; captured = it },
                    visualState = OtpVisualState.Default,
                )
            }
        }
        rule.onNode(hasSetTextAction()).performTextInput("48a2")
        rule.waitForIdle()
        assertEquals("482", captured)
        rule.onNodeWithContentDescription("Verification code, 3 of 6 digits entered").assertExists()

        rule.onNode(hasSetTextAction()).performTextReplacement("482735999")
        rule.waitForIdle()
        assertEquals("482735", captured)
        rule.onAllNodesWithContentDescription("Verification code", substring = true).assertCountEquals(1)
        rule.onNodeWithContentDescription("Verification code, 6 of 6 digits entered").assertExists()
        // The six visual boxes must not leak extra semantics nodes (digits are not separate nodes).
        rule.onAllNodesWithText("4").assertCountEquals(0)
    }

    @Test fun passwordChecklist_headerAndRuleSemantics_forTwoMet() {
        rule.setContent {
            KirvanaTheme {
                PasswordRulesChecklist(met = setOf(PasswordRule.CAPITAL, PasswordRule.NUMBER))
            }
        }
        rule.onNodeWithText("Your password needs · 2 of 4 done").assertIsDisplayed()
        rule.onNodeWithContentDescription("One number, done").assertExists()
        rule.onNodeWithContentDescription("At least 8 characters, not done").assertExists()
    }
}
```
- [ ] **Step 2: Run test to verify it fails**

```bash
./gradlew :app:testDebugUnitTest --tests "com.example.kirvana.ui.components.OtpInputTest"
./gradlew :app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.example.kirvana.ui.components.FormComponentsTest
```
Expected: both FAIL at compile time — `Unresolved reference: sanitizeOtpInput`, `PrimaryButton`, `KTextField`, `FieldStatus`, `OtpField`, `OtpVisualState`, `PasswordRulesChecklist`.

- [ ] **Step 3: Implement**

**Step 3a — import the vector assets** listed in the table above (all six files must exist before compiling: `R.drawable.ic_arrow_outward`, `ic_google_g`, `ic_apple_logo` are referenced in this task; `ic_ecg_heart`, `ic_monitor_heart`, `ic_local_library` in Task 6).

**Step 3b — `ui/components/Modifiers.kt`**
```kotlin
package com.example.kirvana.ui.components

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.kirvana.ui.theme.KColors

/**
 * README focus ring: `0 0 0 2 #fff, 0 0 0 4 #2D6BEA` around a pill.
 * Drawn OUTSIDE the bounds, so apply it BEFORE `clip()` in the modifier chain.
 */
internal fun Modifier.pillFocusRing(visible: Boolean): Modifier =
    if (!visible) this else this.drawBehind {
        val ring = 2.dp.toPx()
        val outer = ring * 2
        drawRoundRect(
            color = KColors.Primary,
            topLeft = Offset(-outer, -outer),
            size = Size(size.width + outer * 2, size.height + outer * 2),
            cornerRadius = CornerRadius(size.height / 2 + outer),
        )
        drawRoundRect(
            color = Color.White,
            topLeft = Offset(-ring, -ring),
            size = Size(size.width + ring * 2, size.height + ring * 2),
            cornerRadius = CornerRadius(size.height / 2 + ring),
        )
    }

/** Dashed rounded border (Expired OTP boxes, disabled text field). Apply AFTER `background()`. */
internal fun Modifier.dashedBorder(
    width: Dp,
    color: Color,
    cornerRadius: Dp,
    dash: Dp = 6.dp,
    gap: Dp = 4.dp,
): Modifier = this.drawBehind {
    val stroke = width.toPx()
    drawRoundRect(
        color = color,
        topLeft = Offset(stroke / 2, stroke / 2),
        size = Size(size.width - stroke, size.height - stroke),
        cornerRadius = CornerRadius(cornerRadius.toPx()),
        style = Stroke(
            width = stroke,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(dash.toPx(), gap.toPx()), 0f),
        ),
    )
}
```

**Step 3c — `ui/components/Buttons.kt`**
```kotlin
package com.example.kirvana.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kirvana.R
import com.example.kirvana.ui.theme.KColors
import com.example.kirvana.ui.theme.KShapes

/** "Pill + arrow" primary CTA. One per screen. Disabled state always shows [disabledReason] below. */
@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    disabledReason: String? = null,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val focused by interaction.collectIsFocusedAsState()
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 60.dp)
                .pillFocusRing(enabled && (pressed || focused))
                .clip(KShapes.Pill)
                .background(if (enabled) KColors.Ink else KColors.DisabledContainer)
                .clickable(
                    interactionSource = interaction,
                    indication = ripple(color = Color.White),
                    enabled = enabled,
                    role = Role.Button,
                    onClick = onClick,
                )
                .padding(start = 24.dp, end = if (enabled) 6.dp else 24.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (enabled) {
                Text(
                    text = text,
                    modifier = Modifier.weight(1f).padding(end = 12.dp),
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White,
                )
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(if (pressed) KColors.PrimaryPressed else KColors.Primary),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = ImageVector.vectorResource(R.drawable.ic_arrow_outward),
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(24.dp),
                    )
                }
            } else {
                Text(
                    text = text,
                    modifier = Modifier.weight(1f).padding(vertical = 12.dp),
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 16.sp),
                    color = KColors.OnDisabled,
                    textAlign = TextAlign.Center,
                )
            }
        }
        if (!enabled && disabledReason != null) {
            InfoLine(text = disabledReason)
        }
    }
}

@Composable
fun SecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clip(KShapes.Pill)
            .background(KColors.Surface)
            .border(1.dp, KColors.FieldBorder, KShapes.Pill)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leadingIcon != null) {
            Icon(leadingIcon, contentDescription = null, tint = KColors.Primary, modifier = Modifier.size(24.dp))
        }
        Text(
            text = text,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
            color = KColors.Ink,
            textAlign = TextAlign.Center,
        )
        if (leadingIcon != null) Spacer(Modifier.width(24.dp)) // keeps the label optically centred
    }
}

/** Text button: 16sp/500 primary, underlined, ≥ 48dp tall. */
@Composable
fun LinkButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 4.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.Medium,
                textDecoration = TextDecoration.Underline,
            ),
            color = KColors.Primary,
        )
    }
}

/** Pinned bottom area for the screen's CTA(s). Put it in Scaffold.bottomBar or at the bottom of a Column. */
@Composable
fun BottomActionBar(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(KColors.ScreenBackground)
            .navigationBarsPadding()
            .padding(start = 24.dp, end = 24.dp, top = 16.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        content = content,
    )
}

/** `info` 20dp + 14sp #444B59, gap 8. Used under disabled CTAs. Read as one TalkBack node. */
@Composable
fun InfoLine(text: String, modifier: Modifier = Modifier, icon: ImageVector = Icons.Rounded.Info) {
    Row(
        modifier = modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(icon, contentDescription = null, tint = KColors.OnSurfaceVariant, modifier = Modifier.size(20.dp))
        Text(text = text, style = MaterialTheme.typography.bodySmall, color = KColors.OnSurfaceVariant)
    }
}

/** Google brand button. Official G asset `R.drawable.ic_google_g` rendered untinted. */
@Composable
fun GoogleButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    label: String = "Continue with Google",
    compact: Boolean = false,
) {
    SocialButton(
        label = label,
        onClick = onClick,
        modifier = modifier,
        compact = compact,
        container = KColors.Surface,
        content = KColors.Ink,
        borderColor = KColors.FieldBorder,
        logo = { size ->
            Image(painterResource(R.drawable.ic_google_g), contentDescription = null, modifier = Modifier.size(size))
        },
        logoSize = if (compact) 20.dp else 24.dp,
    )
}

/** Apple brand button: black fill, white official logo `R.drawable.ic_apple_logo` + white text. */
@Composable
fun AppleButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    label: String = "Continue with Apple",
    compact: Boolean = false,
) {
    SocialButton(
        label = label,
        onClick = onClick,
        modifier = modifier,
        compact = compact,
        container = Color.Black,
        content = Color.White,
        borderColor = null,
        logo = { size ->
            Image(
                painterResource(R.drawable.ic_apple_logo),
                contentDescription = null,
                colorFilter = ColorFilter.tint(Color.White),
                modifier = Modifier.size(size),
            )
        },
        logoSize = if (compact) 18.dp else 22.dp,
    )
}

@Composable
private fun SocialButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier,
    compact: Boolean,
    container: Color,
    content: Color,
    borderColor: Color?,
    logo: @Composable (Dp) -> Unit,
    logoSize: Dp,
) {
    val base = modifier
        .fillMaxWidth()
        .heightIn(min = 56.dp)
        .clip(KShapes.Pill)
        .background(container)
        .then(if (borderColor != null) Modifier.border(1.dp, borderColor, KShapes.Pill) else Modifier)
        .clickable(role = Role.Button, indication = ripple(color = content),
            interactionSource = remember { MutableInteractionSource() }, onClick = onClick)
    if (compact) {
        Row(
            modifier = base.padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        ) {
            logo(logoSize)
            Text(label, style = MaterialTheme.typography.labelMedium, color = content)
        }
    } else {
        Row(
            modifier = base.padding(horizontal = 20.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            logo(logoSize)
            Text(
                text = label,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = content,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.width(logoSize))
        }
    }
}
```

**Step 3d — `ui/components/KTextField.kt`**
```kotlin
package com.example.kirvana.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Error
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.kirvana.ui.theme.KColors
import com.example.kirvana.ui.theme.KShapes

enum class FieldStatus { Default, Error, Valid, Disabled }

/**
 * Label-above text field (README "Text field").
 * - [onFocusLost] fires only when the field loses focus after having had it (validation on blur).
 * - Password fields get a 48dp show/hide toggle whose content description flips.
 */
@Composable
fun KTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    status: FieldStatus = FieldStatus.Default,
    errorMessage: String? = null,
    isPassword: Boolean = false,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    onFocusLost: () -> Unit = {},
    leading: (@Composable () -> Unit)? = null,
    singleLine: Boolean = true,
) {
    var focused by remember { mutableStateOf(false) }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    val currentOnFocusLost by rememberUpdatedState(onFocusLost)

    val enabled = status != FieldStatus.Disabled
    val isError = status == FieldStatus.Error
    val labelColor = when {
        !enabled -> KColors.OnDisabled
        isError -> KColors.Error
        focused -> KColors.Primary
        else -> KColors.Ink
    }
    val (borderWidth, borderColor) = when {
        isError -> 2.dp to KColors.Error
        focused && enabled -> 2.dp to KColors.Primary
        else -> 1.dp to KColors.FieldBorder
    }
    val effectiveKeyboard =
        if (isPassword && keyboardOptions.keyboardType == KeyboardType.Unspecified) {
            keyboardOptions.copy(keyboardType = KeyboardType.Password)
        } else keyboardOptions
    val textStyle = MaterialTheme.typography.bodyMedium.copy(
        color = if (enabled) KColors.Ink else KColors.OnDisabled,
    )

    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        // The label is announced through the field's contentDescription, so hide this copy from TalkBack.
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = labelColor,
            modifier = Modifier.clearAndSetSemantics {},
        )
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            enabled = enabled,
            singleLine = singleLine,
            textStyle = textStyle,
            keyboardOptions = effectiveKeyboard,
            visualTransformation = if (isPassword && !passwordVisible) PasswordVisualTransformation()
            else VisualTransformation.None,
            cursorBrush = SolidColor(KColors.Primary),
            modifier = Modifier
                .fillMaxWidth()
                .onFocusChanged { state ->
                    val wasFocused = focused
                    focused = state.isFocused
                    if (wasFocused && !state.isFocused) currentOnFocusLost()
                }
                .semantics {
                    contentDescription = label
                    if (isError && errorMessage != null) error(errorMessage)
                },
            decorationBox = { innerTextField ->
                val shape = KShapes.Input
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .clip(shape)
                        .background(if (enabled) KColors.Surface else KColors.DisabledContainer)
                        .then(
                            if (enabled) Modifier.border(borderWidth, borderColor, shape)
                            else Modifier.dashedBorder(1.dp, KColors.FieldBorder, 16.dp),
                        )
                        .padding(start = 16.dp, end = if (isPassword) 4.dp else 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    if (leading != null) leading()
                    Box(Modifier.weight(1f).padding(vertical = 16.dp)) {
                        if (value.isEmpty() && placeholder != null) {
                            Text(
                                text = placeholder,
                                style = MaterialTheme.typography.bodyMedium,
                                color = KColors.OnSurfaceVariant,
                                modifier = Modifier.clearAndSetSemantics {},
                            )
                        }
                        innerTextField()
                    }
                    when {
                        isPassword -> PasswordToggle(
                            visible = passwordVisible,
                            onToggle = { passwordVisible = !passwordVisible },
                        )
                        isError -> Icon(Icons.Rounded.Error, contentDescription = null,
                            tint = KColors.Error, modifier = Modifier.size(24.dp))
                        status == FieldStatus.Valid -> Icon(Icons.Rounded.CheckCircle, contentDescription = null,
                            tint = KColors.Success, modifier = Modifier.size(24.dp))
                        !enabled -> Icon(Icons.Rounded.Lock, contentDescription = null,
                            tint = KColors.OnDisabled, modifier = Modifier.size(20.dp))
                    }
                }
            },
        )
        if (isError && errorMessage != null) {
            Row(
                modifier = Modifier.fillMaxWidth().semantics(mergeDescendants = true) {
                    liveRegion = LiveRegionMode.Polite
                },
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(Icons.Rounded.Error, contentDescription = null, tint = KColors.Error,
                    modifier = Modifier.padding(top = 1.dp).size(18.dp))
                Text(errorMessage, style = MaterialTheme.typography.bodySmall, color = KColors.Error)
            }
        }
    }
}

@Composable
private fun PasswordToggle(visible: Boolean, onToggle: () -> Unit) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onToggle),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = if (visible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
            contentDescription = if (visible) "Hide password" else "Show password",
            tint = KColors.OnSurfaceVariant,
            modifier = Modifier.size(24.dp),
        )
    }
}
```

**Step 3e — `ui/components/PasswordRulesChecklist.kt`**
```kotlin
package com.example.kirvana.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.kirvana.domain.validation.PasswordRule
import com.example.kirvana.domain.validation.PasswordRules
import com.example.kirvana.ui.theme.KColors
import com.example.kirvana.ui.theme.KShapes

/** Live password-rules list. Each rule is one TalkBack node: "One number, done" / "One number, not done". */
@Composable
fun PasswordRulesChecklist(met: Set<PasswordRule>, modifier: Modifier = Modifier) {
    val allMet = met.containsAll(PasswordRule.entries)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(if (allMet) KShapes.Card else RoundedCornerShape(24.dp))
            .background(if (allMet) KColors.SuccessContainer else KColors.Surface)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = PasswordRules.header(met),
            style = MaterialTheme.typography.labelMedium,
            color = if (allMet) KColors.Success else KColors.Ink,
            modifier = Modifier.semantics { heading() },
        )
        PasswordRule.entries.forEach { rule ->
            val done = rule in met
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 24.dp)
                    .clearAndSetSemantics {
                        contentDescription = "${rule.label}, ${if (done) "done" else "not done"}"
                        liveRegion = LiveRegionMode.Polite
                    },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    imageVector = if (done) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                    contentDescription = null,
                    tint = if (done) KColors.Success else KColors.OnSurfaceVariant,
                    modifier = Modifier.size(22.dp),
                )
                Text(
                    text = rule.label,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = if (done) FontWeight.Medium else FontWeight.Normal,
                    ),
                    color = if (done) KColors.Success else KColors.OnSurfaceVariant,
                )
            }
        }
    }
}
```

**Step 3f — `ui/components/OtpField.kt`**
```kotlin
package com.example.kirvana.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.contentType
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import com.example.kirvana.ui.theme.KColors
import com.example.kirvana.ui.theme.KTextExtras

enum class OtpVisualState { Default, Error, Expired, Success }

/**
 * Pure input rule for the OTP field:
 * - keeps digits only, max [length];
 * - a multi-character insert after existing digits (paste / SMS autofill) replaces the code with the pasted digits;
 * - typing past [length] is ignored.
 */
internal fun sanitizeOtpInput(previous: String, raw: String, length: Int): String {
    val digits = raw.filter { it.isDigit() }
    return when {
        digits.length <= length -> digits
        digits.length - previous.length > 1 && digits.startsWith(previous) ->
            digits.drop(previous.length).take(length)
        else -> digits.take(length)
    }
}

/**
 * ONE text field visually split into [length] boxes so TalkBack reads it as a single input.
 * Caret always sits at the end: typing advances, backspace moves back.
 */
@Composable
fun OtpField(
    value: String,
    onValueChange: (String) -> Unit,
    visualState: OtpVisualState,
    modifier: Modifier = Modifier,
    focusRequester: FocusRequester = remember { FocusRequester() },
    length: Int = 6,
) {
    var focused by remember { mutableStateOf(false) }
    val enabled = visualState != OtpVisualState.Expired
    val description = "Verification code, ${value.length} of $length digits entered"

    BasicTextField(
        value = TextFieldValue(text = value, selection = TextRange(value.length)),
        onValueChange = { tfv ->
            val next = sanitizeOtpInput(previous = value, raw = tfv.text, length = length)
            if (next != value) onValueChange(next)
        },
        enabled = enabled,
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
        cursorBrush = SolidColor(KColors.Primary),
        modifier = modifier
            .fillMaxWidth()
            .focusRequester(focusRequester)
            .onFocusChanged { focused = it.isFocused }
            .semantics {
                contentDescription = description
                contentType = ContentType.SmsOtpCode
            },
        decorationBox = { innerTextField ->
            Box {
                // The real (invisible) text input; must be composed exactly once.
                Box(Modifier.size(1.dp).alpha(0f)) { innerTextField() }
                Row(
                    modifier = Modifier.fillMaxWidth().clearAndSetSemantics {},
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    val currentIndex = value.length
                    repeat(length) { index ->
                        OtpBox(
                            digit = value.getOrNull(index),
                            isCurrent = focused && visualState == OtpVisualState.Default && index == currentIndex,
                            state = visualState,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        },
    )
}

@Composable
private fun OtpBox(digit: Char?, isCurrent: Boolean, state: OtpVisualState, modifier: Modifier) {
    val shape = RoundedCornerShape(if (state == OtpVisualState.Default) 16.dp else 20.dp)
    val fill = when (state) {
        OtpVisualState.Default -> KColors.Surface
        OtpVisualState.Error -> KColors.ErrorContainer
        OtpVisualState.Expired -> KColors.DisabledContainer
        OtpVisualState.Success -> KColors.SuccessContainer
    }
    val borderModifier = when (state) {
        OtpVisualState.Default ->
            if (isCurrent) Modifier.border(2.dp, KColors.Primary, shape)
            else Modifier.border(1.dp, KColors.FieldBorder, shape)
        OtpVisualState.Error -> Modifier.border(2.dp, KColors.Error, shape)
        OtpVisualState.Expired -> Modifier.dashedBorder(1.dp, KColors.FieldBorder, 20.dp)
        OtpVisualState.Success -> Modifier.border(2.dp, KColors.Success, shape)
    }
    Box(
        modifier = modifier
            .heightIn(min = 60.dp)
            .clip(shape)
            .background(fill)
            .then(borderModifier),
        contentAlignment = Alignment.Center,
    ) {
        when {
            digit != null && state != OtpVisualState.Expired ->
                Text(text = digit.toString(), style = KTextExtras.OtpDigit, color = KColors.Ink)
            isCurrent ->
                Box(Modifier.width(2.dp).height(28.dp).background(KColors.Primary))
        }
    }
}
```

**Step 3g — `ui/components/InlineAlert.kt`**
```kotlin
package com.example.kirvana.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Error
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.kirvana.ui.theme.KColors
import com.example.kirvana.ui.theme.KShapes

enum class AlertKind { Info, Success, Warning, Error }

private data class AlertColors(val container: Color, val content: Color, val icon: ImageVector)

private fun AlertKind.colors(): AlertColors = when (this) {
    AlertKind.Info -> AlertColors(KColors.PrimaryContainer, KColors.Primary, Icons.Rounded.Info)
    AlertKind.Success -> AlertColors(KColors.SuccessContainer, KColors.Success, Icons.Rounded.CheckCircle)
    AlertKind.Warning -> AlertColors(KColors.WarningContainer, KColors.Warning, Icons.Rounded.Schedule)
    AlertKind.Error -> AlertColors(KColors.ErrorContainer, KColors.Error, Icons.Rounded.Error)
}

/** Status is never colour alone: always icon + text. Set [liveRegion] for results that must be announced. */
@Composable
fun InlineAlert(
    kind: AlertKind,
    text: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    liveRegion: Boolean = false,
) {
    val c = kind.colors()
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(KShapes.Card)
            .background(c.container)
            .semantics(mergeDescendants = true) {
                if (liveRegion) this.liveRegion = LiveRegionMode.Polite
            }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(icon ?: c.icon, contentDescription = null, tint = c.content, modifier = Modifier.size(24.dp))
        Text(text = text, style = MaterialTheme.typography.bodyMedium, color = c.content, modifier = Modifier.weight(1f))
    }
}
```

**Step 3h — `ui/components/TopBar.kt`**
```kotlin
package com.example.kirvana.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBackIosNew
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.kirvana.ui.theme.KColors

/** 64dp top bar: optional 48dp white back circle, optional 20/28 title, trailing 48dp actions. */
@Composable
fun KTopBar(
    onBack: (() -> Unit)?,
    modifier: Modifier = Modifier,
    title: String? = null,
    navIcon: ImageVector = Icons.Rounded.ArrowBackIosNew,
    navContentDescription: String = "Back",
    actions: @Composable RowScope.() -> Unit = {},
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        if (onBack != null) {
            KIconAction(icon = navIcon, contentDescription = navContentDescription, onClick = onBack)
        }
        if (title != null) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = KColors.Ink,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f).semantics { heading() },
            )
        } else {
            Spacer(Modifier.weight(1f))
        }
        Row(verticalAlignment = Alignment.CenterVertically, content = actions)
    }
}

/** 48dp white circular icon action (back, text size, bookmark, share, close). */
@Composable
fun KIconAction(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = KColors.Ink,
) {
    Box(
        modifier = modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(KColors.Surface)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = contentDescription, tint = tint, modifier = Modifier.size(24.dp))
    }
}

/** H1 screen title: headlineLarge 28/36/500, -0.025em, announced as a heading. */
@Composable
fun ScreenTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.headlineLarge,
        color = KColors.Ink,
        modifier = modifier.semantics { heading() },
    )
}
```

**Step 3i — `ui/components/FormComponentsPreview.kt`** (for the manual check)
```kotlin
package com.example.kirvana.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.TimerOff
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.kirvana.domain.validation.PasswordRule
import com.example.kirvana.ui.theme.KColors
import com.example.kirvana.ui.theme.KirvanaTheme

@Preview(widthDp = 360, heightDp = 2200, showBackground = true)
@Composable
private fun FormComponentsPreview() {
    KirvanaTheme {
        Column(
            Modifier.background(KColors.ScreenBackground).verticalScroll(rememberScrollState()).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            KTopBar(onBack = {}, title = "Reset password")
            ScreenTitle("Create your account")
            PrimaryButton("Get started", onClick = {})
            PrimaryButton("Create account", onClick = {}, enabled = false,
                disabledReason = "Enter your email and a password that meets all 4 needs.")
            SecondaryButton("Continue with phone", onClick = {}, leadingIcon = Icons.Rounded.Smartphone)
            LinkButton("Forgot password?", onClick = {})
            GoogleButton(onClick = {})
            AppleButton(onClick = {})
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GoogleButton(onClick = {}, label = "Google", compact = true, modifier = Modifier.weight(1f))
                AppleButton(onClick = {}, label = "Apple", compact = true, modifier = Modifier.weight(1f))
            }
            KTextField("", {}, label = "Email", placeholder = "name@example.com")
            KTextField("margaret.ellis@gmail", {}, label = "Email", status = FieldStatus.Error,
                errorMessage = "This email is missing its ending. Try margaret.ellis@gmail.com")
            KTextField("margaret.ellis@gmail.com", {}, label = "Email", status = FieldStatus.Valid)
            KTextField("margaret.ellis@gmail.com", {}, label = "Email", status = FieldStatus.Disabled)
            KTextField("Sunrise#2026", {}, label = "Password", isPassword = true)
            PasswordRulesChecklist(met = setOf(PasswordRule.CAPITAL, PasswordRule.NUMBER))
            PasswordRulesChecklist(met = PasswordRule.entries.toSet())
            OtpField("48", {}, OtpVisualState.Default)
            OtpField("482190", {}, OtpVisualState.Error)
            OtpField("", {}, OtpVisualState.Expired)
            OtpField("482735", {}, OtpVisualState.Success)
            InlineAlert(AlertKind.Error, "That code doesn't match. Check your texts and try again. You have 2 tries left.")
            InlineAlert(AlertKind.Warning, "This code has expired. For your safety, codes only work for 10 minutes.",
                icon = Icons.Rounded.TimerOff)
            InlineAlert(AlertKind.Success, "Phone number confirmed")
            InlineAlert(AlertKind.Info, "Not in your inbox? Check your Spam or Promotions folder.")
            KTopBar(onBack = {}, navIcon = Icons.Rounded.Close, navContentDescription = "Close")
            BottomActionBar { PrimaryButton("Continue", onClick = {}) }
        }
    }
}
```

- [ ] **Step 4: Run tests to verify they pass**

```bash
./gradlew :app:testDebugUnitTest --tests "com.example.kirvana.ui.components.OtpInputTest"
./gradlew :app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.example.kirvana.ui.components.FormComponentsTest
```
Expected: `OtpInputTest` 6 tests PASS; `FormComponentsTest` 7 tests PASS (emulator API 34+ running).

- [ ] **Step 5: Manual check**
- Open `FormComponentsPreview` in Android Studio and compare against the "Design system" frame (BUTTONS, TEXT FIELD, OTP INPUT, INLINE ALERTS, TOP APP BAR) and S-05 / S-06b / S-06c / S-08a / S-08c / S-08d / S-08e: 60dp primary pill with left label and 48dp blue arrow circle; disabled grey pill without circle + info line; field radius 16, 2dp blue on focus, red border + trailing error + red message row; OTP current box 2dp blue with caret, red/dashed-grey/green states; Google white with border, Apple black.
- Preview with `@Preview(fontScale = 2f)` (or Settings → Display → Font size max on the emulator): button, field, alert, OTP and checklist text wrap and grow; nothing is clipped.
- TalkBack on a scratch screen: password toggle reads "Show password" then "Hide password"; checklist rows read "One number, done"; the OTP reads once as "Verification code, 3 of 6 digits entered" (boxes are not separate stops); the disabled CTA reads as disabled and the next swipe reads its reason.
- Keyboard (connect hardware keyboard / Tab): focused primary button shows the 2dp white + 2dp blue ring.

- [ ] **Step 6: Commit**
```bash
git add app/src/main/res/drawable/ic_arrow_outward.xml app/src/main/res/drawable/ic_ecg_heart.xml \
  app/src/main/res/drawable/ic_monitor_heart.xml app/src/main/res/drawable/ic_local_library.xml \
  app/src/main/res/drawable/ic_google_g.xml app/src/main/res/drawable/ic_apple_logo.xml \
  app/src/main/java/com/example/kirvana/ui/components/Modifiers.kt \
  app/src/main/java/com/example/kirvana/ui/components/Buttons.kt \
  app/src/main/java/com/example/kirvana/ui/components/KTextField.kt \
  app/src/main/java/com/example/kirvana/ui/components/PasswordRulesChecklist.kt \
  app/src/main/java/com/example/kirvana/ui/components/OtpField.kt \
  app/src/main/java/com/example/kirvana/ui/components/InlineAlert.kt \
  app/src/main/java/com/example/kirvana/ui/components/TopBar.kt \
  app/src/main/java/com/example/kirvana/ui/components/FormComponentsPreview.kt \
  app/src/test/java/com/example/kirvana/ui/components/OtpInputTest.kt \
  app/src/androidTest/java/com/example/kirvana/ui/components/FormComponentsTest.kt
git commit -m "feat(components): form and action components (buttons, text field, OTP, alerts, top bar, social)"
```

---

### Task 6: Selection, navigation & content components

**Screens:** used by S-01, S-02, S-03a–c, S-10a–d, S-11, S-13, S-15a–c, S-16a/b, and the main bottom nav. Visual reference: "Design system" frame (CHIPS, PROGRESS STEPPER, LIST CARD, ARTICLE CARD, BOTTOM NAVIGATION, SPOT ILLUSTRATION) and S-01, S-03a, S-10b, S-10c, S-10d, S-13, S-15a, S-15b.

**Files:**
- Create: `app/src/main/java/com/example/kirvana/ui/components/Selection.kt`
- Create: `app/src/main/java/com/example/kirvana/ui/components/Progress.kt`
- Create: `app/src/main/java/com/example/kirvana/ui/components/Illustration.kt`
- Create: `app/src/main/java/com/example/kirvana/ui/components/ContentIcons.kt`
- Create: `app/src/main/java/com/example/kirvana/ui/components/ContentCards.kt`
- Create: `app/src/main/java/com/example/kirvana/ui/components/SkeletonBlock.kt`
- Create: `app/src/main/java/com/example/kirvana/ui/components/KBottomNav.kt`
- Create: `app/src/main/java/com/example/kirvana/ui/components/Brand.kt`
- Create: `app/src/main/java/com/example/kirvana/ui/components/SelectionComponentsPreview.kt`
- Create (only if not present yet): `app/src/main/java/com/example/kirvana/navigation/MainTab.kt`, `app/src/main/java/com/example/kirvana/core/Motion.kt`
- Test: `app/src/androidTest/java/com/example/kirvana/ui/components/SelectionComponentsTest.kt`

**Interfaces:**
- Consumes:
  - Theme (Task 2): `KColors.*`, `KShapes.{Input, Card, FeatureCard, Sheet, Pill}`, `KTextExtras.Wordmark`, `KShadow.BottomNav`, `fun Modifier.kShadow(kind: KShadow, shape: Shape): Modifier`, `KirvanaTheme`, typography roles.
  - `@Composable fun rememberAnimationsEnabled(): Boolean` in `com.example.kirvana.core` (`core/Motion.kt`).
  - `enum class MainTab(val route: String, val label: String) { HOME, CHECK, LEARN, ACCOUNT }` in `com.example.kirvana.navigation`.
  - Task 4: `ContentItem(id, type, category, title, meta, imageCaption, featured, keywords)`, `ContentType { ARTICLE, VIDEO, GALLERY }`, `Category.label`.
  - Task 5: vector assets `R.drawable.ic_ecg_heart`, `ic_monitor_heart`, `ic_local_library` (imported in Task 5 Step 3a).
- Produces (exact contract signatures, package `com.example.kirvana.ui.components`):
  ```kotlin
  @Composable fun KChip(label: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier)
  @Composable fun ChipRow(labels: List<String>, selected: String, onSelect: (String) -> Unit, modifier: Modifier = Modifier)
  @Composable fun SelectionTile(label: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier)
  // Contract extension (additive, defaulted): bordered=false gives the S-10d language-list style (no border, tint only when selected)
  @Composable fun RadioRow(label: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier, bordered: Boolean = true)
  @Composable fun ProfileStepper(currentStep: Int, modifier: Modifier = Modifier)
  @Composable fun TourProgressBars(current: Int, count: Int, modifier: Modifier = Modifier)
  @Composable fun SpotIllustration(symbol: ImageVector, badge: ImageVector, modifier: Modifier = Modifier, size: Dp = 200.dp)
  @Composable fun ImagePlaceholder(caption: String, modifier: Modifier = Modifier, shape: Shape = KShapes.FeatureCard)
  @Composable fun TypeRow(icon: ImageVector, text: String, modifier: Modifier = Modifier)
  fun ContentType.icon(): ImageVector
  fun ContentType.label(): String
  @Composable fun FeaturedArticleCard(item: ContentItem, onClick: () -> Unit, modifier: Modifier = Modifier)
  @Composable fun CompactMediaRow(item: ContentItem, onClick: () -> Unit, modifier: Modifier = Modifier)
  @Composable fun ListCard(icon: ImageVector, title: String, modifier: Modifier = Modifier, subtitle: String? = null, onClick: (() -> Unit)? = null)
  @Composable fun BenefitRow(icon: ImageVector, title: String, subtitle: String, modifier: Modifier = Modifier)
  @Composable fun SkeletonBlock(modifier: Modifier = Modifier, shape: Shape = KShapes.Input)
  @Composable fun KBottomNav(current: MainTab, onSelect: (MainTab) -> Unit, modifier: Modifier = Modifier)
  @Composable fun Wordmark(modifier: Modifier = Modifier, showTile: Boolean = true)
  @Composable fun EcgLine(modifier: Modifier = Modifier)
  // internal (same module, used by tests): SkeletonBlockImpl(modifier, shape, animate), EcgLineImpl(modifier, animate)
  ```

**Acceptance (from spec):**
- Chips: 40dp visual / 48dp touch, pill, 14sp/500; unselected white + 1dp `#8C93A0`, padding 0 16; selected `#2D6BEA` fill, white text, leading `check` 18, padding 0 16 0 10, gap 6. `ChipRow` = horizontal scroll, gap 8, 24dp start padding (last chip cut off on purpose), single-select group; each chip exposes selected state (Role.Tab, matching the design's `role="tablist"`).
- Selection tile: 72dp min, unselected radius 16 white 1dp `#8C93A0` 20sp/500 ink; selected radius 20, 2dp primary, `PrimaryContainer` fill, `check_circle` 22 + 20sp/700 primary. Radio semantics (`Modifier.selectable(role = Role.RadioButton)`); parents wrap tiles in `Modifier.selectableGroup()`. 2-col → 1-col at 200% is the screen's job (Track C).
- Radio row: `radio_button_checked`/`radio_button_unchecked` 24 + 16sp label, 56dp min, gap 12, padding 0 16; selected = primary icon + 500 primary text + `PrimaryContainer` tint (+2dp primary border when bordered); label suffix after " · " in `#444B59` (language list). Role.RadioButton.
- Profile stepper: 4 columns (gap 4) — 32dp circle + 14sp label, gap 6. Done: success fill + white `check` 20, label 500 ink. Current: primary fill + white number 14/500, label 700 primary. Upcoming: 1.5dp outline border, `#444B59` number, label 400 `#444B59`. One TalkBack node "Step 2 of 4: Age".
- Tour progress: N bars 6dp tall, radius 3, gap 8; active `#2D6BEA`, others `#D5DAE3`; one node "Step 1 of 3".
- Spot illustration: 200dp `#E3ECFD` disc, 104dp primary symbol centred, 56dp ink circle badge with white 28dp icon top-right (right 4 / top 12 at 200dp; scales with `size`); decorative.
- Image placeholder: diagonal stripes `#E3ECFD`/`#EEF3FE` (135°, 10dp each), caption bottom-left in monospace 12sp `#444B59`; decorative (placeholder slot, not UI).
- Featured article card: radius 20, 1dp `#D5DAE3`, 140dp image with "Featured" `#C8102E` pill badge (white 14sp/500, padding 4 10) top-left at 12; body padding 12 16 16, gap 4: type row (`article` 18 + "Article · Heart Health" 14/500 primary), title 18/26/500, meta 14 `#444B59`. One clickable node.
- Compact media row: 88×88 thumbnail radius 16 (video: `play_circle` 32 primary overlay), gap 16, then type row ("Video"), title 16/22/500, meta 14 `#444B59`, gap 2.
- List card: leading icon on a fixed 40dp column (circle `#E3ECFD`, icon 24 primary), title 16/24/500 + subtitle 14/20 `#444B59`, trailing `chevron_right` when clickable; radius 20, 1dp `#D5DAE3`, padding 16, gap 16.
- Benefit row: 40dp icon column (circle `#E3ECFD`, 24 primary icon), gap 16, title 16/24/500, subtitle 14/20 `#444B59`, top-aligned.
- Skeleton: `#E4E7EC` block, slow opacity pulse 0.4 ↔ 1 over 1200ms (no shimmer sweep); static (alpha 1) when system "Remove animations" is on.
- Bottom nav: 80dp min, white, top corners 28, bottom-nav shadow, 4 items with labels always visible (Home `home`, Check `monitor_heart`, Learn `local_library`, Account `person`); active = 64×32 primary pill + white icon, label 14/700 primary; inactive `#444B59` icon, label 14/500; each item `Modifier.selectable(role = Role.Tab)` inside `selectableGroup()`; respects navigation-bar inset.
- Wordmark: 36dp tile radius 10 primary + white `ecg_heart` 22, gap 10, "KIRVANA" `KTextExtras.Wordmark` (18/700, +0.14em) primary; read once as "KIRVANA".
- ECG: 240×56 path `M2 28 H84 L92 28 L100 14 L110 44 L120 6 L130 50 L138 28 H238`, 3dp primary round stroke, 2.6s ease-in-out loop (draw in 0→55%, erase 55→100%, as in the HTML `kv-ecg` keyframes); full static line when animations are off; decorative.

- [ ] **Step 1: Write the failing test**

`app/src/androidTest/java/com/example/kirvana/ui/components/SelectionComponentsTest.kt`
```kotlin
package com.example.kirvana.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import com.example.kirvana.navigation.MainTab
import com.example.kirvana.ui.theme.KirvanaTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class SelectionComponentsTest {

    @get:Rule val rule = createComposeRule()

    private val categories = listOf("All", "Heart Health", "Nutrition", "Exercise", "Lifestyle", "Mental Wellbeing")

    @Test fun chipRow_reportsSelection_andExposesSelectedState() {
        var picked: String? = null
        rule.setContent {
            KirvanaTheme {
                var selected by remember { mutableStateOf("All") }
                ChipRow(labels = categories, selected = selected, onSelect = { picked = it; selected = it })
            }
        }
        rule.onNodeWithText("All").assertIsSelected()
        rule.onNodeWithText("Nutrition").assertIsNotSelected().performClick()
        assertEquals("Nutrition", picked)
        rule.onNodeWithText("Nutrition").assertIsSelected()
        rule.onNodeWithText("All").assertIsNotSelected()
    }

    @Test fun selectionTile_exposesSelectedState_andRadioRole() {
        var clicked = ""
        rule.setContent {
            KirvanaTheme {
                Column(Modifier.selectableGroup()) {
                    SelectionTile(label = "60–69", selected = true, onClick = { clicked = "60–69" })
                    SelectionTile(label = "Under 40", selected = false, onClick = { clicked = "Under 40" })
                }
            }
        }
        rule.onNodeWithText("60–69")
            .assertIsSelected()
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.RadioButton))
        rule.onNodeWithText("Under 40").assertIsNotSelected().performClick()
        assertEquals("Under 40", clicked)
    }

    @Test fun radioRow_exposesSelectedState() {
        rule.setContent {
            KirvanaTheme {
                Column(Modifier.selectableGroup()) {
                    RadioRow(label = "Female", selected = true, onClick = {})
                    RadioRow(label = "Español · Spanish", selected = false, onClick = {}, bordered = false)
                }
            }
        }
        rule.onNodeWithText("Female").assertIsSelected()
        rule.onNodeWithText("Español · Spanish").assertIsNotSelected()
    }

    @Test fun bottomNav_selectedTabSemantics_andLabelsVisible() {
        var picked: MainTab? = null
        rule.setContent {
            KirvanaTheme { KBottomNav(current = MainTab.LEARN, onSelect = { picked = it }) }
        }
        listOf("Home", "Check", "Learn", "Account").forEach { rule.onNodeWithText(it).assertIsDisplayed() }
        rule.onNodeWithText("Learn")
            .assertIsSelected()
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab))
        rule.onNodeWithText("Home").assertIsNotSelected()
        rule.onNodeWithText("Check").assertIsNotSelected().performClick()
        assertEquals(MainTab.CHECK, picked)
    }

    @Test fun skeletonBlock_rendersWhenAnimationsDisabled() {
        rule.setContent {
            KirvanaTheme {
                SkeletonBlockImpl(
                    modifier = Modifier.testTag("skeleton").size(width = 120.dp, height = 18.dp),
                    shape = com.example.kirvana.ui.theme.KShapes.Input,
                    animate = false,
                )
            }
        }
        rule.onNodeWithTag("skeleton")
            .assertIsDisplayed()
            .assertWidthIsEqualTo(120.dp)
            .assertHeightIsEqualTo(18.dp)
    }

    @Test fun skeletonBlock_rendersWhenAnimating() {
        rule.mainClock.autoAdvance = false
        rule.setContent {
            KirvanaTheme {
                SkeletonBlockImpl(
                    modifier = Modifier.testTag("skeleton").size(88.dp),
                    shape = com.example.kirvana.ui.theme.KShapes.Input,
                    animate = true,
                )
            }
        }
        rule.mainClock.advanceTimeBy(600)
        rule.onNodeWithTag("skeleton").assertIsDisplayed()
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

```bash
./gradlew :app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.example.kirvana.ui.components.SelectionComponentsTest
```
Expected: FAIL at compile time — `Unresolved reference: ChipRow`, `SelectionTile`, `RadioRow`, `KBottomNav`, `SkeletonBlockImpl` (and `MainTab` if Task 7 has not run yet).

- [ ] **Step 3: Implement**

**Step 3a — prerequisites that may not exist yet.** Phase 0 runs Task 6 before Task 7, so check both files:

If `app/src/main/java/com/example/kirvana/navigation/MainTab.kt` does not exist, create it now (route strings are identical to the `Routes` constants Task 7 defines; Task 7 keeps this file and may switch the literals to `Routes.HOME` etc. without changing behaviour):
```kotlin
package com.example.kirvana.navigation

/** Bottom-nav destinations. Icons are resolved in KBottomNav: home, monitor_heart, local_library, person. */
enum class MainTab(val route: String, val label: String) {
    HOME("home", "Home"),
    CHECK("check", "Check"),
    LEARN("learn", "Learn"),
    ACCOUNT("account", "Account"),
}
```

If `app/src/main/java/com/example/kirvana/core/Motion.kt` does not exist, create it:
```kotlin
package com.example.kirvana.core

import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

/** False when the system "Remove animations" setting is on (ANIMATOR_DURATION_SCALE == 0). */
@Composable
fun rememberAnimationsEnabled(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) != 0f
    }
}
```

**Step 3b — `ui/components/Selection.kt`**
```kotlin
package com.example.kirvana.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.RadioButtonChecked
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.example.kirvana.ui.theme.KColors
import com.example.kirvana.ui.theme.KShapes

/** 40dp visual / 48dp touch filter chip. Selected = primary fill + check. */
@Composable
fun KChip(label: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .heightIn(min = 40.dp)
            .clip(KShapes.Pill)
            .background(if (selected) KColors.Primary else KColors.Surface)
            .then(if (selected) Modifier else Modifier.border(1.dp, KColors.FieldBorder, KShapes.Pill))
            .selectable(selected = selected, role = Role.Tab, onClick = onClick)
            .padding(start = if (selected) 10.dp else 16.dp, end = 16.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (selected) {
            Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) Color.White else KColors.Ink,
        )
    }
}

/** Horizontally scrolling single-select chip row; 24dp start padding so the last chip is cut off on purpose. */
@Composable
fun ChipRow(labels: List<String>, selected: String, onSelect: (String) -> Unit, modifier: Modifier = Modifier) {
    LazyRow(
        modifier = modifier.fillMaxWidth().selectableGroup(),
        contentPadding = PaddingValues(start = 24.dp, end = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        items(labels, key = { it }) { label ->
            KChip(label = label, selected = label == selected, onClick = { onSelect(label) })
        }
    }
}

/** Age-range tile (radio). Parent must apply Modifier.selectableGroup(). */
@Composable
fun SelectionTile(label: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val shape = if (selected) KShapes.Card else KShapes.Input
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 72.dp)
            .clip(shape)
            .background(if (selected) KColors.PrimaryContainer else KColors.Surface)
            .border(if (selected) 2.dp else 1.dp, if (selected) KColors.Primary else KColors.FieldBorder, shape)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
    ) {
        if (selected) {
            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = KColors.Primary, modifier = Modifier.size(22.dp))
        }
        Text(
            text = label,
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            ),
            color = if (selected) KColors.Primary else KColors.Ink,
            textAlign = TextAlign.Center,
        )
    }
}

/**
 * Radio list row (sex, language). [bordered] = S-10c card style; false = S-10d list style
 * (caller draws dividers). Text after " · " renders in onSurfaceVariant when not selected.
 */
@Composable
fun RadioRow(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    bordered: Boolean = true,
) {
    val shape = if (selected || !bordered) KShapes.Card else KShapes.Input
    val borderModifier = when {
        !bordered -> Modifier
        selected -> Modifier.border(2.dp, KColors.Primary, shape)
        else -> Modifier.border(1.dp, KColors.FieldBorder, shape)
    }
    val background = when {
        selected -> KColors.PrimaryContainer
        bordered -> KColors.Surface
        else -> Color.Transparent
    }
    val text = buildAnnotatedString {
        val split = label.indexOf(" · ")
        if (split < 0 || selected) {
            append(label)
        } else {
            append(label.substring(0, split))
            withStyle(SpanStyle(color = KColors.OnSurfaceVariant)) { append(label.substring(split)) }
        }
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clip(shape)
            .background(background)
            .then(borderModifier)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(
            imageVector = if (selected) Icons.Rounded.RadioButtonChecked else Icons.Rounded.RadioButtonUnchecked,
            contentDescription = null,
            tint = if (selected) KColors.Primary else KColors.OnSurfaceVariant,
            modifier = Modifier.size(24.dp),
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal,
            ),
            color = if (selected) KColors.Primary else KColors.Ink,
            modifier = Modifier.weight(1f),
        )
    }
}
```

**Step 3c — `ui/components/Progress.kt`**
```kotlin
package com.example.kirvana.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.kirvana.ui.theme.KColors

private val ProfileStepLabels = listOf("Name", "Age", "Sex", "Language")

/** 4-step profile stepper. [currentStep] is 1..4. Read by TalkBack as "Step 2 of 4: Age". */
@Composable
fun ProfileStepper(currentStep: Int, modifier: Modifier = Modifier) {
    val step = currentStep.coerceIn(1, ProfileStepLabels.size)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clearAndSetSemantics {
                contentDescription = "Step $step of ${ProfileStepLabels.size}: ${ProfileStepLabels[step - 1]}"
            },
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        ProfileStepLabels.forEachIndexed { index, label ->
            val number = index + 1
            val done = number < step
            val current = number == step
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                done -> KColors.Success
                                current -> KColors.Primary
                                else -> Color.Transparent
                            },
                        )
                        .then(if (!done && !current) Modifier.border(1.5.dp, KColors.Outline, CircleShape) else Modifier),
                    contentAlignment = Alignment.Center,
                ) {
                    if (done) {
                        Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                    } else {
                        Text(
                            text = number.toString(),
                            style = MaterialTheme.typography.labelMedium,
                            color = if (current) Color.White else KColors.OnSurfaceVariant,
                        )
                    }
                }
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = when {
                            current -> FontWeight.Bold
                            done -> FontWeight.Medium
                            else -> FontWeight.Normal
                        },
                    ),
                    color = when {
                        current -> KColors.Primary
                        done -> KColors.Ink
                        else -> KColors.OnSurfaceVariant
                    },
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

/** Tour bars: 6dp tall, radius 3, gap 8. [current] is 0-based. Read as "Step 1 of 3". */
@Composable
fun TourProgressBars(current: Int, count: Int, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clearAndSetSemantics { contentDescription = "Step ${current + 1} of $count" },
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        repeat(count) { index ->
            Box(
                Modifier
                    .weight(1f)
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(if (index == current) KColors.Primary else KColors.OutlineVariant),
            )
        }
    }
}
```

**Step 3d — `ui/components/Illustration.kt`**
```kotlin
package com.example.kirvana.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kirvana.ui.theme.KColors
import com.example.kirvana.ui.theme.KShapes

/**
 * 200dp primaryContainer disc + 104dp primary symbol + 56dp ink badge (white icon) top-right.
 * All proportions scale with [size]. Decorative: hidden from TalkBack.
 */
@Composable
fun SpotIllustration(symbol: ImageVector, badge: ImageVector, modifier: Modifier = Modifier, size: Dp = 200.dp) {
    Box(modifier.size(size).clearAndSetSemantics {}) {
        Box(
            modifier = Modifier.size(size).clip(CircleShape).background(KColors.PrimaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Icon(symbol, contentDescription = null, tint = KColors.Primary, modifier = Modifier.size(size * 0.52f))
        }
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = -(size * 0.02f), y = size * 0.06f)
                .size(size * 0.28f)
                .clip(CircleShape)
                .background(KColors.Ink),
            contentAlignment = Alignment.Center,
        ) {
            Icon(badge, contentDescription = null, tint = Color.White, modifier = Modifier.size(size * 0.14f))
        }
    }
}

private val PlaceholderCaption = TextStyle(
    fontFamily = FontFamily.Monospace, // JetBrains-Mono-like
    fontSize = 12.sp,
    lineHeight = 16.sp,
    color = KColors.OnSurfaceVariant,
)

/**
 * Striped slot for real photography (README: not part of the UI). Size comes from [modifier].
 * Blank [caption] draws stripes only (thumbnails). Decorative.
 */
@Composable
fun ImagePlaceholder(caption: String, modifier: Modifier = Modifier, shape: Shape = KShapes.FeatureCard) {
    Box(
        modifier = modifier
            .clip(shape)
            .background(KColors.PrimaryContainer)
            .drawBehind {
                // 135° repeating stripes: 10dp primaryContainer / 10dp primaryContainerAlt (measured perpendicular).
                val stripe = 10.dp.toPx()
                val period = (stripe * 2) * 1.41421356f // perpendicular period projected onto x
                val h = size.height
                var x = -h
                while (x < size.width + h) {
                    drawLine(
                        color = KColors.PrimaryContainerAlt,
                        start = Offset(x, h),
                        end = Offset(x + h, 0f),
                        strokeWidth = stripe,
                    )
                    x += period
                }
            }
            .clearAndSetSemantics {},
        contentAlignment = Alignment.BottomStart,
    ) {
        if (caption.isNotBlank()) {
            Text(text = caption, style = PlaceholderCaption, modifier = Modifier.padding(12.dp))
        }
    }
}
```

**Step 3e — `ui/components/ContentIcons.kt`**
```kotlin
package com.example.kirvana.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Article
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.SmartDisplay
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.kirvana.data.model.ContentType

/** article / smart_display / photo_library */
fun ContentType.icon(): ImageVector = when (this) {
    ContentType.ARTICLE -> Icons.Rounded.Article
    ContentType.VIDEO -> Icons.Rounded.SmartDisplay
    ContentType.GALLERY -> Icons.Rounded.PhotoLibrary
}

fun ContentType.label(): String = when (this) {
    ContentType.ARTICLE -> "Article"
    ContentType.VIDEO -> "Video"
    ContentType.GALLERY -> "Gallery"
}
```
(If the compiler flags `Icons.Rounded.Article` as deprecated in favour of `Icons.AutoMirrored.Rounded.Article`, use the auto-mirrored one — same glyph.)

**Step 3f — `ui/components/ContentCards.kt`**
```kotlin
package com.example.kirvana.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kirvana.data.model.ContentItem
import com.example.kirvana.data.model.ContentType
import com.example.kirvana.ui.theme.KColors
import com.example.kirvana.ui.theme.KShapes

/** 18dp primary icon + 14/500 primary text ("Article · Heart Health"). */
@Composable
fun TypeRow(icon: ImageVector, text: String, modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Icon(icon, contentDescription = null, tint = KColors.Primary, modifier = Modifier.size(18.dp))
        Text(text = text, style = MaterialTheme.typography.labelMedium, color = KColors.Primary)
    }
}

@Composable
fun FeaturedArticleCard(item: ContentItem, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(KShapes.Card)
            .background(KColors.Surface)
            .border(1.dp, KColors.OutlineVariant, KShapes.Card)
            .clickable(role = Role.Button, onClick = onClick),
    ) {
        Box(Modifier.fillMaxWidth().height(140.dp)) {
            ImagePlaceholder(
                caption = "photo: ${item.imageCaption}",
                modifier = Modifier.fillMaxWidth().height(140.dp),
                shape = RectangleShape,
            )
            if (item.featured) {
                Text(
                    text = "Featured",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp)
                        .clip(KShapes.Pill)
                        .background(KColors.Accent)
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                )
            }
        }
        Column(
            modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            TypeRow(item.type.icon(), "${item.type.label()} · ${item.category.label}")
            Text(item.title, style = MaterialTheme.typography.titleMedium, color = KColors.Ink)
            Text(item.meta, style = MaterialTheme.typography.bodySmall, color = KColors.OnSurfaceVariant)
        }
    }
}

@Composable
fun CompactMediaRow(item: ContentItem, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 88.dp)
            .clip(KShapes.Input)
            .clickable(role = Role.Button, onClick = onClick),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Box(Modifier.size(88.dp), contentAlignment = Alignment.Center) {
            ImagePlaceholder(caption = "", modifier = Modifier.size(88.dp), shape = KShapes.Input)
            if (item.type == ContentType.VIDEO) {
                Icon(Icons.Rounded.PlayCircle, contentDescription = null, tint = KColors.Primary, modifier = Modifier.size(32.dp))
            }
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            TypeRow(item.type.icon(), item.type.label())
            Text(
                text = item.title,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium, lineHeight = 22.sp),
                color = KColors.Ink,
            )
            Text(item.meta, style = MaterialTheme.typography.bodySmall, color = KColors.OnSurfaceVariant)
        }
    }
}

@Composable
fun ListCard(
    icon: ImageVector,
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    onClick: (() -> Unit)? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clip(KShapes.Card)
            .background(KColors.Surface)
            .border(1.dp, KColors.OutlineVariant, KShapes.Card)
            .then(
                if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick)
                else Modifier.semantics(mergeDescendants = true) {},
            )
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        IconDisc(icon)
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium), color = KColors.Ink)
            if (subtitle != null) {
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = KColors.OnSurfaceVariant)
            }
        }
        if (onClick != null) {
            Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = KColors.OnSurfaceVariant, modifier = Modifier.size(24.dp))
        }
    }
}

/** Notification benefits: icon on a fixed 40dp column so text aligns. */
@Composable
fun BenefitRow(icon: ImageVector, title: String, subtitle: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.Top,
    ) {
        IconDisc(icon)
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium), color = KColors.Ink)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = KColors.OnSurfaceVariant)
        }
    }
}

@Composable
private fun IconDisc(icon: ImageVector) {
    Box(
        modifier = Modifier.size(40.dp).clip(CircleShape).background(KColors.PrimaryContainer),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = null, tint = KColors.Primary, modifier = Modifier.size(24.dp))
    }
}
```

**Step 3g — `ui/components/SkeletonBlock.kt`**
```kotlin
package com.example.kirvana.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import com.example.kirvana.core.rememberAnimationsEnabled
import com.example.kirvana.ui.theme.KColors
import com.example.kirvana.ui.theme.KShapes

/** Loading placeholder: slow opacity pulse (0.4 ↔ 1, 1200ms), no shimmer. Static when animations are off. */
@Composable
fun SkeletonBlock(modifier: Modifier = Modifier, shape: Shape = KShapes.Input) {
    SkeletonBlockImpl(modifier = modifier, shape = shape, animate = rememberAnimationsEnabled())
}

@Composable
internal fun SkeletonBlockImpl(modifier: Modifier, shape: Shape, animate: Boolean) {
    val alpha: State<Float>? = if (animate) {
        rememberInfiniteTransition(label = "skeleton").animateFloat(
            initialValue = 1f,
            targetValue = 0.4f,
            animationSpec = infiniteRepeatable(tween(1200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "skeletonAlpha",
        )
    } else null
    Box(
        modifier = modifier
            .graphicsLayer { this.alpha = alpha?.value ?: 1f }
            .clip(shape)
            .background(KColors.DisabledContainer),
    )
}
```
Screens put `Modifier.semantics { contentDescription = "Loading articles" }` (or similar) on the skeleton container; the blocks themselves carry no semantics.

**Step 3h — `ui/components/KBottomNav.kt`**
```kotlin
package com.example.kirvana.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.kirvana.R
import com.example.kirvana.navigation.MainTab
import com.example.kirvana.ui.theme.KColors
import com.example.kirvana.ui.theme.KShadow
import com.example.kirvana.ui.theme.KShapes
import com.example.kirvana.ui.theme.kShadow

@Composable
private fun MainTab.icon(): ImageVector = when (this) {
    MainTab.HOME -> Icons.Rounded.Home
    MainTab.CHECK -> ImageVector.vectorResource(R.drawable.ic_monitor_heart)
    MainTab.LEARN -> ImageVector.vectorResource(R.drawable.ic_local_library)
    MainTab.ACCOUNT -> Icons.Rounded.Person
}

/** 80dp bottom navigation, labels always visible. Active = 64×32 primary pill + bold primary label. */
@Composable
fun KBottomNav(current: MainTab, onSelect: (MainTab) -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .kShadow(KShadow.BottomNav, KShapes.Sheet)
            .clip(KShapes.Sheet)
            .background(KColors.Surface)
            .navigationBarsPadding()
            .heightIn(min = 80.dp)
            .selectableGroup(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        MainTab.entries.forEach { tab ->
            val selected = tab == current
            Column(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 80.dp)
                    .selectable(selected = selected, role = Role.Tab, onClick = { onSelect(tab) })
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 64.dp, height = 32.dp)
                        .clip(KShapes.Pill)
                        .background(if (selected) KColors.Primary else Color.Transparent),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = tab.icon(),
                        contentDescription = null,
                        tint = if (selected) Color.White else KColors.OnSurfaceVariant,
                        modifier = Modifier.size(24.dp),
                    )
                }
                Text(
                    text = tab.label,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    ),
                    color = if (selected) KColors.Primary else KColors.OnSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}
```

**Step 3i — `ui/components/Brand.kt`**
```kotlin
package com.example.kirvana.ui.components

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import com.example.kirvana.R
import com.example.kirvana.core.rememberAnimationsEnabled
import com.example.kirvana.ui.theme.KColors
import com.example.kirvana.ui.theme.KTextExtras

/** Logo tile (36dp, radius 10, primary, white ecg_heart 22) + "KIRVANA" wordmark. Read once as "KIRVANA". */
@Composable
fun Wordmark(modifier: Modifier = Modifier, showTile: Boolean = true) {
    Row(
        modifier = modifier.clearAndSetSemantics { contentDescription = "KIRVANA" },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (showTile) {
            Box(
                modifier = Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(KColors.Primary),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = ImageVector.vectorResource(R.drawable.ic_ecg_heart),
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
        Text(text = "KIRVANA", style = KTextExtras.Wordmark, color = KColors.Primary)
    }
}

/** CSS `ease-in-out` (cubic-bezier(.42,0,.58,1)), as used by the HTML `kv-ecg` keyframes. */
private val EcgEasing = CubicBezierEasing(0.42f, 0f, 0.58f, 1f)
private const val ECG_DRAW_FRACTION = 0.55f

/** `M2 28 H84 L92 28 L100 14 L110 44 L120 6 L130 50 L138 28 H238` in a 240×56 viewBox, scaled to the canvas. */
private fun ecgPath(sx: Float, sy: Float): Path = Path().apply {
    moveTo(2f * sx, 28f * sy)
    lineTo(84f * sx, 28f * sy)
    lineTo(92f * sx, 28f * sy)
    lineTo(100f * sx, 14f * sy)
    lineTo(110f * sx, 44f * sy)
    lineTo(120f * sx, 6f * sy)
    lineTo(130f * sx, 50f * sy)
    lineTo(138f * sx, 28f * sy)
    lineTo(238f * sx, 28f * sy)
}

/** Splash ECG: 240×56dp, 3dp primary stroke, 2.6s trace loop; static full line when animations are off. */
@Composable
fun EcgLine(modifier: Modifier = Modifier) {
    EcgLineImpl(modifier = modifier, animate = rememberAnimationsEnabled())
}

@Composable
internal fun EcgLineImpl(modifier: Modifier, animate: Boolean) {
    val phase: State<Float>? = if (animate) {
        rememberInfiniteTransition(label = "ecg").animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(durationMillis = 2600, easing = LinearEasing), RepeatMode.Restart),
            label = "ecgPhase",
        )
    } else null
    val measure = remember { PathMeasure() }
    val segment = remember { Path() }

    Canvas(modifier.size(width = 240.dp, height = 56.dp).clearAndSetSemantics {}) {
        val full = ecgPath(size.width / 240f, size.height / 56f)
        val stroke = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val p = phase?.value
        if (p == null) {
            drawPath(full, color = KColors.Primary, style = stroke)
            return@Canvas
        }
        measure.setPath(full, false)
        val length = measure.length
        // 0 → 55 %: dash-offset 340 → 0 (line draws in). 55 → 100 %: 0 → -340 (line erases from the start).
        val start: Float
        val end: Float
        if (p <= ECG_DRAW_FRACTION) {
            start = 0f
            end = length * EcgEasing.transform(p / ECG_DRAW_FRACTION)
        } else {
            start = length * EcgEasing.transform((p - ECG_DRAW_FRACTION) / (1f - ECG_DRAW_FRACTION))
            end = length
        }
        if (end > start) {
            segment.reset()
            measure.getSegment(start, end, segment, true)
            drawPath(segment, color = KColors.Primary, style = stroke)
        }
    }
}
```

**Step 3j — `ui/components/SelectionComponentsPreview.kt`** (for the manual check)
```kotlin
package com.example.kirvana.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.kirvana.R
import com.example.kirvana.data.model.Category
import com.example.kirvana.data.model.ContentItem
import com.example.kirvana.data.model.ContentType
import com.example.kirvana.navigation.MainTab
import com.example.kirvana.ui.theme.KColors
import com.example.kirvana.ui.theme.KirvanaTheme

private val PreviewFeatured = ContentItem(
    id = "bp-explained", type = ContentType.ARTICLE, category = Category.HEART_HEALTH,
    title = "Your blood pressure numbers, explained", meta = "6 min read · American Heart Association",
    imageCaption = "nurse checking blood pressure", featured = true,
)
private val PreviewVideo = ContentItem(
    id = "gentle-exercises", type = ContentType.VIDEO, category = Category.EXERCISE,
    title = "5 gentle exercises for a stronger heart", meta = "4 min watch · KIRVANA Care Team",
    imageCaption = "seated arm raises",
)

@Preview(widthDp = 360, heightDp = 2400, showBackground = true)
@Composable
private fun SelectionComponentsPreview() {
    KirvanaTheme {
        Column(
            Modifier.background(KColors.ScreenBackground).verticalScroll(rememberScrollState()).padding(vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Wordmark(Modifier.padding(horizontal = 24.dp))
            EcgLine(Modifier.padding(horizontal = 24.dp))
            ChipRow(listOf("All", "Heart Health", "Nutrition", "Exercise", "Lifestyle", "Mental Wellbeing"), "All", {})
            Column(Modifier.padding(horizontal = 24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                ProfileStepper(currentStep = 2)
                Row(Modifier.selectableGroup(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    SelectionTile("50–59", false, {}, Modifier.weight(1f))
                    SelectionTile("60–69", true, {}, Modifier.weight(1f))
                }
                Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    RadioRow("Female", true, {})
                    RadioRow("Male", false, {})
                    RadioRow("English", true, {}, bordered = false)
                    RadioRow("Español · Spanish", false, {}, bordered = false)
                }
                TourProgressBars(current = 0, count = 3)
                SpotIllustration(ImageVector.vectorResource(R.drawable.ic_monitor_heart), Icons.Rounded.Favorite)
                ImagePlaceholder("photo: smiling cardiologist", Modifier.fillMaxWidth().height(140.dp))
                FeaturedArticleCard(PreviewFeatured, {})
                CompactMediaRow(PreviewVideo, {})
                ListCard(Icons.Rounded.EventAvailable, "Appointment reminders", subtitle = "A day and an hour before", onClick = {})
                BenefitRow(Icons.Rounded.Lightbulb, "One daily heart tip", "At a time you choose")
                SkeletonBlock(Modifier.fillMaxWidth().height(236.dp), shape = com.example.kirvana.ui.theme.KShapes.Card)
                SkeletonBlock(Modifier.size(88.dp))
            }
            KBottomNav(current = MainTab.LEARN, onSelect = {})
        }
    }
}
```

- [ ] **Step 4: Run tests to verify they pass**

```bash
./gradlew :app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.example.kirvana.ui.components.SelectionComponentsTest
./gradlew :app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.example.kirvana.ui.components.FormComponentsTest
```
Expected: `SelectionComponentsTest` 6 tests PASS; `FormComponentsTest` still 7/7 PASS.

- [ ] **Step 5: Manual check**
- Open `SelectionComponentsPreview` and compare with the "Design system" frame and S-15a (chips: selected blue with check, last chip cut off; featured card with red "Featured" pill and 140dp striped image; compact row with play_circle overlay; bottom nav with the blue 64×32 pill on Learn and top radius 28 with soft upward shadow), S-10b (tiles), S-10c (bordered radio rows), S-10d (list radio rows with grey " · Spanish"), S-10b stepper (green check / blue current / outlined upcoming), S-03a (bars + spot illustration: badge overlaps the disc's top-right), S-13 (benefit rows on a 40dp column), S-02/S-01 (wordmark).
- Run the app on the emulator with Developer options → "Remove animations"/"Animator duration scale = off": ECG shows a full static line and skeletons are solid; turn animations back on: ECG traces in and out every 2.6s, skeletons pulse slowly (no sweep).
- Font scale 200%: chips, tiles, stepper labels, nav labels and cards grow without clipping (no fixed heights on text containers).
- TalkBack: chip reads "Nutrition, tab, not selected"; tile reads "60–69, radio button, selected"; stepper reads once "Step 2 of 4: Age"; tour bars "Step 1 of 3"; bottom nav item "Learn, tab, selected"; the wordmark reads "KIRVANA"; spot illustration, ECG and image placeholders are skipped.

- [ ] **Step 6: Commit**
```bash
git add app/src/main/java/com/example/kirvana/ui/components/Selection.kt \
  app/src/main/java/com/example/kirvana/ui/components/Progress.kt \
  app/src/main/java/com/example/kirvana/ui/components/Illustration.kt \
  app/src/main/java/com/example/kirvana/ui/components/ContentIcons.kt \
  app/src/main/java/com/example/kirvana/ui/components/ContentCards.kt \
  app/src/main/java/com/example/kirvana/ui/components/SkeletonBlock.kt \
  app/src/main/java/com/example/kirvana/ui/components/KBottomNav.kt \
  app/src/main/java/com/example/kirvana/ui/components/Brand.kt \
  app/src/main/java/com/example/kirvana/ui/components/SelectionComponentsPreview.kt \
  app/src/main/java/com/example/kirvana/navigation/MainTab.kt \
  app/src/main/java/com/example/kirvana/core/Motion.kt \
  app/src/androidTest/java/com/example/kirvana/ui/components/SelectionComponentsTest.kt
git commit -m "feat(components): selection, navigation and content components (chips, tiles, stepper, cards, bottom nav, wordmark, ECG)"
```


## Phase 0 — Navigation skeleton (Task 7)

Task 7 runs last in Phase 0, after Tasks 5–6, because `KirvanaRoot` draws `KBottomNav`. When it is done, the app builds and you can click through every flow on stub screens. That is the starting point for the four parallel tracks.

### Task 7: Navigation skeleton (routes, root scaffold, stub graphs, MainActivity)

> Depends on Tasks 2, 4, 5 and 6. It uses `KBottomNav`, `ScreenTitle`, `SecondaryButton` and `InfoLine` from `com.example.kirvana.ui.components`, and `OtpChannel` from Task 4.

**Files:**
- Create: `app/src/main/java/com/example/kirvana/navigation/Routes.kt`
- Create: `app/src/main/java/com/example/kirvana/navigation/MainTab.kt`
- Create: `app/src/main/java/com/example/kirvana/navigation/NavExt.kt`
- Create: `app/src/main/java/com/example/kirvana/navigation/StubScreen.kt`
- Create: `app/src/main/java/com/example/kirvana/navigation/KirvanaRoot.kt`
- Create: `app/src/main/java/com/example/kirvana/feature/main/PlaceholderTabScreen.kt`
- Create: `app/src/main/java/com/example/kirvana/feature/main/MainGraph.kt` (final)
- Create (stubs, later owned by tracks): `feature/entry/EntryGraph.kt` (Track A), `feature/auth/AuthGraph.kt` (Track B), `feature/profile/ProfileGraph.kt` and `feature/permissions/PermissionsGraph.kt` (Track C), `feature/learn/LearnGraph.kt` (Track D)
- Modify (final): `app/src/main/java/com/example/kirvana/MainActivity.kt`
- Test: `app/src/androidTest/java/com/example/kirvana/navigation/KirvanaRootTest.kt`

**Interfaces:**
- Consumes: `KirvanaTheme`, `KColors`, `Dimens` (Task 2); `OtpChannel` (Task 4); `KBottomNav(current: MainTab, onSelect: (MainTab) -> Unit, modifier: Modifier = Modifier)`, `ScreenTitle(text, modifier)`, `SecondaryButton(text, onClick, modifier, leadingIcon)`, `InfoLine(text, modifier, icon)` (Tasks 5–6).
- Produces (package `com.example.kirvana.navigation`, exactly as the contract):
  - `object Routes { SPLASH, WELCOME, TOUR, AUTH_GRAPH, CREATE_ACCOUNT, LOGIN, EMAIL_SIGNUP, PHONE, OTP + otp(channel), FORGOT_PASSWORD + forgotPassword(email = ""), CHECK_EMAIL + checkEmail(email), PROFILE, LOCATION, CONSENT, CONSENT_DETAIL + consentDetail(item), NOTIFICATIONS, ALL_SET, HOME, CHECK, LEARN, ACCOUNT, ARTICLE + article(id), VIDEO + video(id), GALLERY + gallery(id) }`
  - `enum class MainTab(val route: String, val label: String) { HOME, CHECK, LEARN, ACCOUNT }`. **Extension:** `companion object { fun fromRoute(route: String?): MainTab? }`
  - `fun NavHostController.navigateToTab(tab: MainTab)`, `fun NavHostController.enterMain(tab: MainTab = MainTab.HOME)`, `fun NavHostController.finishAuth()`
  - `@Composable fun StubScreen(label: String, vararg actions: Pair<String, () -> Unit>)`
  - `val LocalSnackbarHostState: ProvidableCompositionLocal<SnackbarHostState>`
  - `@Composable fun KirvanaRoot(navController: NavHostController = rememberNavController())`. **Extension:** the optional `navController` parameter, so tests can inject one.
  - `internal const val BOTTOM_NAV_TAG = "kirvana_bottom_nav"` (test tag on the bottom bar)
  - `fun NavGraphBuilder.entryGraph(nav)`, `authGraph(nav)`, `profileGraph(nav)`, `permissionsGraph(nav)`, `mainGraph(nav)`, `learnGraph(nav)`
  - `@Composable fun PlaceholderTabScreen(title: String, modifier: Modifier = Modifier)` in `com.example.kirvana.feature.main`
- **Inset convention every track must follow:** `KirvanaRoot`'s Scaffold uses `contentWindowInsets = WindowInsets(0)`. The NavHost is padded only by the bottom bar's height when the bar is visible. Each screen handles its own top inset (`Modifier.statusBarsPadding()` or `KTopBar`). Screens without the bottom nav handle the bottom inset with `BottomActionBar` (which applies `navigationBarsPadding`) or with `Modifier.navigationBarsPadding()`.
- **`enterMain(tab)` behaviour:** it always places HOME at the root, then pushes `tab` if it is not HOME. That makes Back from CHECK (reached via "Start heart risk check") land on Home, and keeps `navigateToTab`'s `popUpTo(Routes.HOME)` valid.

**Acceptance (from spec):**
- Bottom navigation starts after S-14 All set. It shows only on the four tab routes (Home, Check, Learn, Account) and is hidden on detail screens (S-16 "Bottom nav hides on detail screens for reading space").
- Flow edges (README "→"):
  - Splash → Welcome (Splash removed from the back stack).
  - Welcome: Get started → Tour; Log in → Login.
  - Tour: Skip / Get started → Create account.
  - Create account: Google/Apple → Profile (auth graph cleared); email → Email sign-up; phone → Phone; Log in → Login.
  - Login: Log in → Home (onboarding cleared); Forgot → Forgot password(email); Create account → Create account (Login popped).
  - Email sign-up → OTP(EMAIL). Phone → OTP(SMS). OTP: Continue → Profile; Change → back.
  - Forgot: Send → Check email; Back to log in → Login. Check email: Back to log in → Login.
  - Profile → Location → Consent (Learn more → Consent detail) → Notifications → All set.
  - All set: Start heart risk check → Check tab; Go to Home → Home.
  - Learn item → article / video / gallery.
- Standard M3 transitions between screens (the NavHost default fade).
- Screens can show snackbars through `LocalSnackbarHostState.current.showSnackbar(...)` (used by "Saved to your list" and "Email sent again").
- The system bars use dark icons on the light theme (single light theme, edge-to-edge).

- [ ] **Step 1: Write the failing test**

`app/src/androidTest/java/com/example/kirvana/navigation/KirvanaRootTest.kt`:

```kotlin
package com.example.kirvana.navigation

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.espresso.Espresso
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.kirvana.ui.theme.KirvanaTheme
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class KirvanaRootTest {

    @get:Rule
    val rule = createComposeRule()

    @Before
    fun setUp() {
        rule.setContent { KirvanaTheme { KirvanaRoot() } }
    }

    private fun click(text: String) {
        rule.onNodeWithText(text).performClick()
        rule.waitForIdle()
    }

    private fun assertScreen(label: String) {
        rule.onNodeWithText(label).assertIsDisplayed()
    }

    private fun bottomNav() = rule.onNodeWithTag(BOTTOM_NAV_TAG)

    private fun clickTab(label: String) {
        rule.onNode(hasText(label) and hasAnyAncestor(hasTestTag(BOTTOM_NAV_TAG))).performClick()
        rule.waitForIdle()
    }

    private fun goToAllSet() {
        click("Continue")
        assertScreen("S-02 Welcome")
        click("Get started")
        assertScreen("S-03 Tour")
        click("Skip")
        assertScreen("S-04 Create account")
        click("Continue with Google")
        assertScreen("S-10 Profile")
        click("Finish profile")
        assertScreen("S-11 Location")
        click("Not now")
        assertScreen("S-12 Your privacy")
        click("Continue")
        assertScreen("S-13 Notifications")
        click("Maybe later")
        assertScreen("S-14 All set")
    }

    @Test
    fun startsAtSplashWithoutBottomNav() {
        assertScreen("S-01 Splash")
        bottomNav().assertDoesNotExist()
    }

    @Test
    fun onboardingStubsLeadToHomeWithBottomNav() {
        goToAllSet()
        bottomNav().assertDoesNotExist()
        click("Go to Home")
        rule.onNodeWithText("Home is coming soon.").assertIsDisplayed()
        bottomNav().assertIsDisplayed()
    }

    @Test
    fun startHeartRiskCheckOpensCheckTabAndBackGoesHome() {
        goToAllSet()
        click("Start heart risk check")
        rule.onNodeWithText("Check is coming soon.").assertIsDisplayed()
        bottomNav().assertIsDisplayed()
        Espresso.pressBack()
        rule.waitForIdle()
        rule.onNodeWithText("Home is coming soon.").assertIsDisplayed()
    }

    @Test
    fun bottomNavVisibleOnTabsHiddenOnArticle() {
        click("Continue")
        click("Log in")
        assertScreen("S-05 Log in")
        click("Log in")
        rule.onNodeWithText("Home is coming soon.").assertIsDisplayed()
        bottomNav().assertIsDisplayed()

        clickTab("Learn")
        assertScreen("S-15 Learn")
        bottomNav().assertIsDisplayed()

        click("Open article")
        assertScreen("S-16 Article · bp-explained")
        bottomNav().assertDoesNotExist()

        Espresso.pressBack()
        rule.waitForIdle()
        assertScreen("S-15 Learn")
        bottomNav().assertIsDisplayed()
    }

    @Test
    fun forgotPasswordRoundTripReturnsToLogin() {
        click("Continue")
        click("Log in")
        click("Forgot password?")
        assertScreen("S-09a Forgot password")
        click("Send")
        assertScreen("S-09b Check your email · margaret.ellis@gmail.com")
        click("Back to log in")
        assertScreen("S-05 Log in")
    }

    @Test
    fun phoneSignUpPassesChannelToOtp() {
        click("Continue")
        click("Get started")
        click("Skip")
        click("Continue with phone")
        assertScreen("S-07 Phone number")
        click("Send code")
        assertScreen("S-08 Verify code · SMS")
        click("Change number or email")
        assertScreen("S-07 Phone number")
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

```bash
./gradlew :app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.example.kirvana.navigation.KirvanaRootTest
```

Expected: FAIL at `compileDebugAndroidTestKotlin` with `Unresolved reference 'KirvanaRoot'` and `Unresolved reference 'BOTTOM_NAV_TAG'`.

- [ ] **Step 3: Implement**

**Step 3a — `navigation/Routes.kt`:**

```kotlin
package com.example.kirvana.navigation

import android.net.Uri
import com.example.kirvana.data.auth.OtpChannel

object Routes {
    const val SPLASH = "splash"
    const val WELCOME = "welcome"
    const val TOUR = "tour"

    const val AUTH_GRAPH = "auth"
    const val CREATE_ACCOUNT = "create_account"
    const val LOGIN = "login"
    const val EMAIL_SIGNUP = "email_signup"
    const val PHONE = "phone"
    const val OTP = "otp/{channel}"
    fun otp(channel: OtpChannel) = "otp/${channel.name}"
    const val FORGOT_PASSWORD = "forgot_password?email={email}"
    fun forgotPassword(email: String = "") = "forgot_password?email=${Uri.encode(email)}"
    const val CHECK_EMAIL = "check_email/{email}"
    fun checkEmail(email: String) = "check_email/${Uri.encode(email)}"

    const val PROFILE = "profile"

    const val LOCATION = "location"
    const val CONSENT = "consent"
    const val CONSENT_DETAIL = "consent_detail/{item}"
    /** [item] ∈ "hipaa" | "tips" | "research" */
    fun consentDetail(item: String) = "consent_detail/$item"
    const val NOTIFICATIONS = "notifications"
    const val ALL_SET = "all_set"

    const val HOME = "home"
    const val CHECK = "check"
    const val LEARN = "learn"
    const val ACCOUNT = "account"

    const val ARTICLE = "article/{id}"
    fun article(id: String) = "article/$id"
    const val VIDEO = "video/{id}"
    fun video(id: String) = "video/$id"
    const val GALLERY = "gallery/{id}"
    fun gallery(id: String) = "gallery/$id"
}
```

**Step 3b — `navigation/MainTab.kt`** (Task 6 may already have created this file with literal route strings; overwrite it with this version):

```kotlin
package com.example.kirvana.navigation

/** Bottom-nav destinations. Icons (home, monitor_heart, local_library, person) are resolved in KBottomNav. */
enum class MainTab(val route: String, val label: String) {
    HOME(Routes.HOME, "Home"),
    CHECK(Routes.CHECK, "Check"),
    LEARN(Routes.LEARN, "Learn"),
    ACCOUNT(Routes.ACCOUNT, "Account");

    companion object {
        /** The tab whose route equals [route], or null for every non-tab destination. */
        fun fromRoute(route: String?): MainTab? = entries.firstOrNull { it.route == route }
    }
}
```

**Step 3c — `navigation/NavExt.kt`:**

```kotlin
package com.example.kirvana.navigation

import androidx.navigation.NavHostController

/** Bottom-nav tab switch: one back stack per tab, Home at the root. */
fun NavHostController.navigateToTab(tab: MainTab) {
    navigate(tab.route) {
        popUpTo(Routes.HOME) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

/**
 * Leaves onboarding/auth for the main app. Clears the whole back stack, puts Home at the root
 * and, if [tab] is not Home, opens [tab] on top (so Back from Check returns to Home).
 */
fun NavHostController.enterMain(tab: MainTab = MainTab.HOME) {
    navigate(Routes.HOME) {
        popUpTo(graph.id) { inclusive = true }
    }
    if (tab != MainTab.HOME) {
        navigate(tab.route) { launchSingleTop = true }
    }
}

/** After sign-up/sign-in: go to Profile and drop the auth graph from the back stack. */
fun NavHostController.finishAuth() {
    navigate(Routes.PROFILE) {
        popUpTo(Routes.AUTH_GRAPH) { inclusive = true }
    }
}
```

**Step 3d — `navigation/StubScreen.kt`:**

```kotlin
package com.example.kirvana.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.kirvana.ui.components.ScreenTitle
import com.example.kirvana.ui.components.SecondaryButton
import com.example.kirvana.ui.theme.Dimens
import com.example.kirvana.ui.theme.KColors

/**
 * Temporary destination used until a track replaces it with the real screen.
 * Shows [label] as the title and one button per action (label → onClick).
 */
@Composable
fun StubScreen(label: String, vararg actions: Pair<String, () -> Unit>) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(KColors.ScreenBackground)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(Dimens.ScreenMargin),
        verticalArrangement = Arrangement.spacedBy(Dimens.InGroup),
    ) {
        ScreenTitle(text = label)
        actions.forEach { (text, onClick) ->
            SecondaryButton(text = text, onClick = onClick, modifier = Modifier.fillMaxWidth())
        }
    }
}
```

**Step 3e — `navigation/KirvanaRoot.kt`:**

```kotlin
package com.example.kirvana.navigation

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.kirvana.feature.auth.authGraph
import com.example.kirvana.feature.entry.entryGraph
import com.example.kirvana.feature.learn.learnGraph
import com.example.kirvana.feature.main.mainGraph
import com.example.kirvana.feature.permissions.permissionsGraph
import com.example.kirvana.feature.profile.profileGraph
import com.example.kirvana.ui.components.KBottomNav
import com.example.kirvana.ui.theme.KColors

/** Screens call `LocalSnackbarHostState.current.showSnackbar("Saved to your list")`. */
val LocalSnackbarHostState: ProvidableCompositionLocal<SnackbarHostState> =
    staticCompositionLocalOf { error("LocalSnackbarHostState not provided; wrap content in KirvanaRoot") }

internal const val BOTTOM_NAV_TAG = "kirvana_bottom_nav"

@Composable
fun KirvanaRoot(navController: NavHostController = rememberNavController()) {
    val snackbarHostState = remember { SnackbarHostState() }
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentTab = MainTab.fromRoute(backStackEntry?.destination?.route)

    CompositionLocalProvider(LocalSnackbarHostState provides snackbarHostState) {
        Scaffold(
            containerColor = KColors.ScreenBackground,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = {
                SnackbarHost(
                    hostState = snackbarHostState,
                    // With no bottom bar, keep the snackbar above the gesture/nav bar.
                    modifier = if (currentTab == null) Modifier.navigationBarsPadding() else Modifier,
                )
            },
            bottomBar = {
                if (currentTab != null) {
                    KBottomNav(
                        current = currentTab,
                        onSelect = { tab -> navController.navigateToTab(tab) },
                        modifier = Modifier.testTag(BOTTOM_NAV_TAG),
                    )
                }
            },
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = Routes.SPLASH,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                entryGraph(navController)
                authGraph(navController)
                profileGraph(navController)
                permissionsGraph(navController)
                mainGraph(navController)
                learnGraph(navController)
            }
        }
    }
}
```

**Step 3f — `feature/main/PlaceholderTabScreen.kt`** (undesigned tabs get the minimum: title plus one info line; "{title} is coming soon." is authored copy):

```kotlin
package com.example.kirvana.feature.main

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.kirvana.ui.components.InfoLine
import com.example.kirvana.ui.components.ScreenTitle
import com.example.kirvana.ui.theme.Dimens
import com.example.kirvana.ui.theme.KColors

/** Home / Check / Account have no designs yet. */
@Composable
fun PlaceholderTabScreen(title: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(KColors.ScreenBackground)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(Dimens.ScreenMargin),
        verticalArrangement = Arrangement.spacedBy(Dimens.InGroup),
    ) {
        ScreenTitle(text = title)
        InfoLine(text = "$title is coming soon.")
    }
}
```

**Step 3g — `feature/main/MainGraph.kt`** (final):

```kotlin
package com.example.kirvana.feature.main

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.example.kirvana.navigation.MainTab
import com.example.kirvana.navigation.Routes

/** HOME, CHECK, ACCOUNT placeholders. LEARN lives in learnGraph (Track D). */
@Suppress("UNUSED_PARAMETER")
fun NavGraphBuilder.mainGraph(nav: NavHostController) {
    composable(Routes.HOME) { PlaceholderTabScreen(title = MainTab.HOME.label) }
    composable(Routes.CHECK) { PlaceholderTabScreen(title = MainTab.CHECK.label) }
    composable(Routes.ACCOUNT) { PlaceholderTabScreen(title = MainTab.ACCOUNT.label) }
}
```

**Step 3h — `feature/entry/EntryGraph.kt`** (STUB, Track A replaces the bodies):

```kotlin
package com.example.kirvana.feature.entry

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.example.kirvana.navigation.Routes
import com.example.kirvana.navigation.StubScreen

fun NavGraphBuilder.entryGraph(nav: NavHostController) {
    composable(Routes.SPLASH) {
        StubScreen(
            "S-01 Splash",
            "Continue" to {
                nav.navigate(Routes.WELCOME) { popUpTo(Routes.SPLASH) { inclusive = true } }
            },
        )
    }
    composable(Routes.WELCOME) {
        StubScreen(
            "S-02 Welcome",
            "Get started" to { nav.navigate(Routes.TOUR) },
            "Log in" to { nav.navigate(Routes.LOGIN) },
        )
    }
    composable(Routes.TOUR) {
        StubScreen(
            "S-03 Tour",
            "Skip" to { nav.navigate(Routes.CREATE_ACCOUNT) },
            "Get started" to { nav.navigate(Routes.CREATE_ACCOUNT) },
        )
    }
}
```

**Step 3i — `feature/auth/AuthGraph.kt`** (STUB, Track B replaces the bodies but keeps the `navigation(...)` wrapper and the arguments):

```kotlin
package com.example.kirvana.feature.auth

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.navArgument
import com.example.kirvana.data.auth.OtpChannel
import com.example.kirvana.navigation.MainTab
import com.example.kirvana.navigation.Routes
import com.example.kirvana.navigation.StubScreen
import com.example.kirvana.navigation.enterMain
import com.example.kirvana.navigation.finishAuth

fun NavGraphBuilder.authGraph(nav: NavHostController) {
    navigation(startDestination = Routes.CREATE_ACCOUNT, route = Routes.AUTH_GRAPH) {
        composable(Routes.CREATE_ACCOUNT) {
            StubScreen(
                "S-04 Create account",
                "Continue with Google" to { nav.finishAuth() },
                "Continue with Apple" to { nav.finishAuth() },
                "Continue with email" to { nav.navigate(Routes.EMAIL_SIGNUP) },
                "Continue with phone" to { nav.navigate(Routes.PHONE) },
                "Log in" to { nav.navigate(Routes.LOGIN) },
            )
        }
        composable(Routes.LOGIN) {
            StubScreen(
                "S-05 Log in",
                "Log in" to { nav.enterMain(MainTab.HOME) },
                "Forgot password?" to { nav.navigate(Routes.forgotPassword("")) },
                "Create account" to {
                    nav.navigate(Routes.CREATE_ACCOUNT) { popUpTo(Routes.LOGIN) { inclusive = true } }
                },
            )
        }
        composable(Routes.EMAIL_SIGNUP) {
            StubScreen(
                "S-06 Sign up with email",
                "Create account" to { nav.navigate(Routes.otp(OtpChannel.EMAIL)) },
            )
        }
        composable(Routes.PHONE) {
            StubScreen(
                "S-07 Phone number",
                "Send code" to { nav.navigate(Routes.otp(OtpChannel.SMS)) },
            )
        }
        composable(
            route = Routes.OTP,
            arguments = listOf(navArgument("channel") { type = NavType.StringType }),
        ) { entry ->
            val channel = entry.arguments?.getString("channel").orEmpty()
            StubScreen(
                "S-08 Verify code · $channel",
                "Continue" to { nav.finishAuth() },
                "Change number or email" to {
                    nav.popBackStack()
                    Unit
                },
            )
        }
        composable(
            route = Routes.FORGOT_PASSWORD,
            arguments = listOf(
                navArgument("email") {
                    type = NavType.StringType
                    defaultValue = ""
                },
            ),
        ) { entry ->
            val email = entry.arguments?.getString("email").orEmpty()
            StubScreen(
                "S-09a Forgot password",
                "Send" to { nav.navigate(Routes.checkEmail(email.ifBlank { "margaret.ellis@gmail.com" })) },
                "Back to log in" to {
                    nav.popBackStack(Routes.LOGIN, inclusive = false)
                    Unit
                },
            )
        }
        composable(
            route = Routes.CHECK_EMAIL,
            arguments = listOf(navArgument("email") { type = NavType.StringType }),
        ) { entry ->
            val email = entry.arguments?.getString("email").orEmpty()
            StubScreen(
                "S-09b Check your email · $email",
                "Back to log in" to {
                    nav.popBackStack(Routes.LOGIN, inclusive = false)
                    Unit
                },
            )
        }
    }
}
```

(`popBackStack` returns `Boolean`, so those lambdas end in `Unit` to match `() -> Unit`.)

**Step 3j — `feature/profile/ProfileGraph.kt`** (STUB, Track C):

```kotlin
package com.example.kirvana.feature.profile

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.example.kirvana.navigation.Routes
import com.example.kirvana.navigation.StubScreen

fun NavGraphBuilder.profileGraph(nav: NavHostController) {
    composable(Routes.PROFILE) {
        StubScreen(
            "S-10 Profile",
            "Finish profile" to { nav.navigate(Routes.LOCATION) },
        )
    }
}
```

**Step 3k — `feature/permissions/PermissionsGraph.kt`** (STUB, Track C):

```kotlin
package com.example.kirvana.feature.permissions

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.kirvana.navigation.MainTab
import com.example.kirvana.navigation.Routes
import com.example.kirvana.navigation.StubScreen
import com.example.kirvana.navigation.enterMain

fun NavGraphBuilder.permissionsGraph(nav: NavHostController) {
    composable(Routes.LOCATION) {
        StubScreen(
            "S-11 Location",
            "Allow location" to { nav.navigate(Routes.CONSENT) },
            "Enter ZIP code instead" to { nav.navigate(Routes.CONSENT) },
            "Not now" to { nav.navigate(Routes.CONSENT) },
        )
    }
    composable(Routes.CONSENT) {
        StubScreen(
            "S-12 Your privacy",
            "Continue" to { nav.navigate(Routes.NOTIFICATIONS) },
            "Learn more" to { nav.navigate(Routes.consentDetail("hipaa")) },
        )
    }
    composable(
        route = Routes.CONSENT_DETAIL,
        arguments = listOf(navArgument("item") { type = NavType.StringType }),
    ) { entry ->
        val item = entry.arguments?.getString("item").orEmpty()
        StubScreen(
            "S-12 Learn more · $item",
            "Back" to {
                nav.popBackStack()
                Unit
            },
        )
    }
    composable(Routes.NOTIFICATIONS) {
        StubScreen(
            "S-13 Notifications",
            "Allow notifications" to { nav.navigate(Routes.ALL_SET) },
            "Maybe later" to { nav.navigate(Routes.ALL_SET) },
        )
    }
    composable(Routes.ALL_SET) {
        StubScreen(
            "S-14 All set",
            "Start heart risk check" to { nav.enterMain(MainTab.CHECK) },
            "Go to Home" to { nav.enterMain(MainTab.HOME) },
        )
    }
}
```

**Step 3l — `feature/learn/LearnGraph.kt`** (STUB, Track D):

```kotlin
package com.example.kirvana.feature.learn

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.kirvana.navigation.Routes
import com.example.kirvana.navigation.StubScreen

fun NavGraphBuilder.learnGraph(nav: NavHostController) {
    composable(Routes.LEARN) {
        StubScreen(
            "S-15 Learn",
            "Open article" to { nav.navigate(Routes.article("bp-explained")) },
            "Open video" to { nav.navigate(Routes.video("gentle-exercises")) },
            "Open gallery" to { nav.navigate(Routes.gallery("heart-meals")) },
        )
    }
    composable(Routes.ARTICLE, arguments = listOf(navArgument("id") { type = NavType.StringType })) { entry ->
        StubScreen(
            "S-16 Article · ${entry.arguments?.getString("id").orEmpty()}",
            "Back" to {
                nav.popBackStack()
                Unit
            },
        )
    }
    composable(Routes.VIDEO, arguments = listOf(navArgument("id") { type = NavType.StringType })) { entry ->
        StubScreen(
            "S-17 Video · ${entry.arguments?.getString("id").orEmpty()}",
            "Back" to {
                nav.popBackStack()
                Unit
            },
        )
    }
    composable(Routes.GALLERY, arguments = listOf(navArgument("id") { type = NavType.StringType })) { entry ->
        StubScreen(
            "S-18 Gallery · ${entry.arguments?.getString("id").orEmpty()}",
            "Back" to {
                nav.popBackStack()
                Unit
            },
        )
    }
}
```

**Step 3m — `MainActivity.kt`** (final; replace the Task 2 version):

```kotlin
package com.example.kirvana

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.kirvana.navigation.KirvanaRoot
import com.example.kirvana.ui.theme.KirvanaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Single light theme → always dark system-bar icons, even when the device is in dark mode.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
        )
        setContent {
            KirvanaTheme {
                KirvanaRoot()
            }
        }
    }
}
```

- [ ] **Step 4: Run tests to verify they pass**

```bash
./gradlew :app:assembleDebug :app:testDebugUnitTest
./gradlew :app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.example.kirvana.navigation.KirvanaRootTest
```

Expected: `BUILD SUCCESSFUL`. All unit tests from Tasks 1–4 still pass, and the 6 KirvanaRootTest tests pass on an API 34+ emulator.

- [ ] **Step 5: Manual check**

Install and launch (`./gradlew :app:installDebug`):
1. The app opens on "S-01 Splash" with dark status-bar icons over `#F5F6FC`. Tap through Continue → Get started → Skip → Continue with Google → Finish profile → Not now → Continue → Maybe later → Go to Home. Bottom nav first appears on Home; compare it with the bottom nav in frame S-15a of `design/KIRVANA v2 Blue.dc.html`.
2. Tap Learn → Open article: the bottom nav disappears. System Back returns to Learn with the nav visible. Tap Home, then Learn again: you land back on Learn (tab state restored).
3. Press system Back on Home: the app exits. Onboarding must not reappear, because `enterMain` cleared the stack.
4. Enable gesture navigation and 3-button navigation in turn. The bottom nav must sit above the system navigation bar (this is KBottomNav's inset handling from Task 6), and no stub content may be hidden under the status bar.
5. Set the system font size to 200%. Stub titles and buttons wrap without clipping.
6. With TalkBack on, swipe through the Home placeholder. It reads "Home", then "Home is coming soon.", then the four nav items.

- [ ] **Step 6: Commit**

```bash
git add app/src/main/java/com/example/kirvana/navigation app/src/main/java/com/example/kirvana/feature \
  app/src/main/java/com/example/kirvana/MainActivity.kt app/src/androidTest/java/com/example/kirvana/navigation
git commit -m "feat(navigation): add routes, root scaffold with bottom nav, stub graphs for all flows"
```


## Track A — Entry (S-01 → S-03c)

Track A delivers the first three steps of the app: the Splash (S-01), the Welcome screen (S-02) with its privacy bottom sheet, and the 3-slide value tour (S-03a–c), all in package `com.example.kirvana.feature.entry`. It replaces the Phase 0 stub `feature/entry/EntryGraph.kt` and keeps its signature. Task 8 must land before Task 9, because both edit `EntryGraph.kt`. Track A runs in parallel with Tracks B, C and D.

Ground rules for this track:
- Only touch `app/src/main/java/com/example/kirvana/feature/entry/**`, the matching test folders, and new `res/drawable/ic_*.xml` files. The one exception is the window background change in `res/values/themes.xml` + `res/values/colors.xml` in Task 8. The assignment asked for it, and it is additive only.
- Use only the contract APIs: `KColors`, `KTextExtras`, `KShapes`, `KShadow`/`Modifier.kShadow`, `KirvanaTheme`, the `ui.components` composables, `Routes`, `rememberAnimationsEnabled()` and `StubScreen`.
- All copy below comes verbatim from `screens.txt` (straight apostrophes as in the source). The only exception is the privacy sheet text, which is an undesigned surface (see Task 8).

---

### Task 8: Splash (S-01) + Welcome (S-02) + privacy sheet

**Screens:** S-01 Splash, S-02 Welcome (+ undesigned "privacy sheet")

**Files:**
- Create: `app/src/main/java/com/example/kirvana/feature/entry/SplashScreen.kt`
- Create: `app/src/main/java/com/example/kirvana/feature/entry/WelcomeScreen.kt`
- Create (only if Phase 0 did not already add it; never edit an existing one): `app/src/main/res/drawable/ic_ecg_heart.xml`, `app/src/main/res/drawable/ic_stethoscope.xml`
- Create: `app/src/main/res/drawable/doctor.webp` (copy of `/Users/raviparmar/Downloads/design_handoff_kirvana_android/assets/doctor.webp`, skip if Phase 0 already copied it)
- Modify: `app/src/main/java/com/example/kirvana/feature/entry/EntryGraph.kt` (replace Phase 0 stub)
- Modify: `app/src/main/res/values/colors.xml`, `app/src/main/res/values/themes.xml` (window background, no white flash before Compose draws)
- Test: `app/src/androidTest/java/com/example/kirvana/feature/entry/SplashScreenTest.kt`
- Test: `app/src/androidTest/java/com/example/kirvana/feature/entry/WelcomeScreenTest.kt`

**Interfaces:**
- Consumes:
  - `com.example.kirvana.ui.components`: `Wordmark(modifier: Modifier = Modifier, showTile: Boolean = true)`, `EcgLine(modifier: Modifier = Modifier)`, `PrimaryButton(text, onClick, modifier, enabled, disabledReason)`, `SecondaryButton(text, onClick, modifier, leadingIcon)`, `BottomActionBar(modifier, content: @Composable ColumnScope.() -> Unit)`, `BenefitRow(icon, title, subtitle, modifier)`
  - `com.example.kirvana.ui.theme`: `KColors.*`, `KTextExtras.WelcomeHero`, `KTextExtras.Wordmark`, `KShapes.FeatureCard`, `KShapes.Sheet`, `KShapes.Pill`, `KShadow.Feature`, `KShadow.BlueFeature`, `fun Modifier.kShadow(kind: KShadow, shape: Shape): Modifier`, `KirvanaTheme { }`
  - `com.example.kirvana.navigation`: `Routes.SPLASH`, `Routes.WELCOME`, `Routes.TOUR`, `Routes.LOGIN`, `Routes.CREATE_ACCOUNT`, `StubScreen(label: String, vararg actions: Pair<String, () -> Unit>)`
- Produces:
  - `const val SPLASH_DURATION_MS: Long = 1_500L`
  - `@Composable fun SplashScreen(onFinished: () -> Unit, modifier: Modifier = Modifier)`
  - `@Composable fun WelcomeScreen(onGetStarted: () -> Unit, onLogIn: () -> Unit, modifier: Modifier = Modifier)`
  - `fun NavGraphBuilder.entryGraph(nav: NavHostController)`: SPLASH and WELCOME are real; TOUR stays a stub until Task 9

**Acceptance (from spec):**
- Splash: logo tile (primary, white `ecg_heart`) + "KIRVANA" wordmark, ECG line (2.6s loop, static when animations are off, which `EcgLine` handles), "Know your heart before it speaks.", lock icon + "Private, secure, HIPAA compliant".
- Splash shows for at most 1.5s, then goes to WELCOME with `popUpTo(SPLASH) { inclusive = true }`, so Back on Welcome exits the app. No dots and no tap targets (zero clickable nodes).
- No white flash at cold start: the window background is `#F5F6FC` (screenBackground).
- Welcome: KIRVANA wordmark header. Hero "Know your heart with ease" at 34/42 (`KTextExtras.WelcomeHero`), marked as a heading.
- Hero image is 140dp tall, full width, radius 28, `R.drawable.doctor`, `ContentScale.Crop`, contentDescription "Smiling cardiologist".
- Two feature cards, gap 12, padding 16, radius 28:
  - White card with a 48dp ink circle and white `ecg_heart`, "Check your risk" / "10 minutes", `KShadow.Feature`.
  - Blue (Primary) card with a 48dp white circle and primary `stethoscope`, "See a doctor" / "By video", `KShadow.BlueFeature`.
  - 2 columns of equal height. Stacked in 1 column when `LocalDensity.current.fontScale >= 1.5f`.
- "Get started" (`PrimaryButton`) → TOUR. "Have an account? Log in" (with "Log in" in 600 primary) → LOGIN, with a 48dp min touch target.
- "HIPAA compliant · Data encrypted" pill (white, `verified_user`, 14/500 primary, 48dp min touch target) opens a `ModalBottomSheet` with short privacy copy and a "Got it" close button.
- The middle content scrolls so nothing is clipped at 200% font scale. No fixed heights on text containers.

- [ ] **Step 1: Write the failing tests**

`app/src/androidTest/java/com/example/kirvana/feature/entry/SplashScreenTest.kt`
```kotlin
package com.example.kirvana.feature.entry

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.kirvana.ui.theme.KirvanaTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SplashScreenTest {

    @get:Rule
    val rule = createComposeRule()

    @Test
    fun callsOnFinished_onlyAfter1500ms() {
        var finished = 0
        // EcgLine animates forever; with autoAdvance=false we control the clock ourselves.
        rule.mainClock.autoAdvance = false
        rule.setContent { KirvanaTheme { SplashScreen(onFinished = { finished++ }) } }

        rule.mainClock.advanceTimeBy(1_400)
        assertEquals(0, finished)

        rule.mainClock.advanceTimeBy(200)
        assertEquals(1, finished)

        // Never fires twice.
        rule.mainClock.advanceTimeBy(3_000)
        assertEquals(1, finished)
    }

    @Test
    fun showsBrandCopy_andHasNoTapTargets() {
        rule.mainClock.autoAdvance = false
        rule.setContent { KirvanaTheme { SplashScreen(onFinished = {}) } }

        rule.onNodeWithText("KIRVANA").assertIsDisplayed()
        rule.onNodeWithText("Know your heart before it speaks.").assertIsDisplayed()
        rule.onNodeWithText("Private, secure, HIPAA compliant").assertIsDisplayed()
        rule.onAllNodes(hasClickAction()).assertCountEquals(0)
    }
}
```

`app/src/androidTest/java/com/example/kirvana/feature/entry/WelcomeScreenTest.kt`
```kotlin
package com.example.kirvana.feature.entry

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Density
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.kirvana.ui.theme.KirvanaTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class WelcomeScreenTest {

    @get:Rule
    val rule = createComposeRule()

    private var getStarted = 0
    private var logIn = 0

    private fun launch(fontScale: Float? = null) {
        rule.setContent {
            val base = LocalDensity.current
            val density = if (fontScale == null) base else Density(base.density, fontScale)
            CompositionLocalProvider(LocalDensity provides density) {
                KirvanaTheme {
                    WelcomeScreen(onGetStarted = { getStarted++ }, onLogIn = { logIn++ })
                }
            }
        }
    }

    @Test
    fun showsHeroImageAndFeatureCards() {
        launch()
        rule.onNodeWithText("Know your heart with ease").assertIsDisplayed()
        rule.onNodeWithContentDescription("Smiling cardiologist").assertIsDisplayed()
        rule.onNodeWithText("Check your risk").assertIsDisplayed()
        rule.onNodeWithText("10 minutes").assertIsDisplayed()
        rule.onNodeWithText("See a doctor").assertIsDisplayed()
        rule.onNodeWithText("By video").assertIsDisplayed()
    }

    @Test
    fun getStarted_firesCallback() {
        launch()
        rule.onNodeWithText("Get started").performClick()
        assertEquals(1, getStarted)
        assertEquals(0, logIn)
    }

    @Test
    fun logInLink_firesCallback() {
        launch()
        rule.onNodeWithText("Have an account? Log in").performClick()
        assertEquals(1, logIn)
        assertEquals(0, getStarted)
    }

    @Test
    fun hipaaPill_opensPrivacySheet_andGotItClosesIt() {
        launch()
        rule.onNodeWithText(PRIVACY_SHEET_TITLE).assertDoesNotExist()

        rule.onNodeWithText("HIPAA compliant · Data encrypted").performClick()
        rule.onNodeWithText(PRIVACY_SHEET_TITLE).assertIsDisplayed()
        rule.onNodeWithText("We never sell your health information.").assertExists()

        rule.onNodeWithText("Got it").performScrollTo().performClick()
        rule.waitForIdle()
        rule.onNodeWithText(PRIVACY_SHEET_TITLE).assertDoesNotExist()
    }

    @Test
    fun featureCards_sitSideBySide_atDefaultFontScale() {
        launch()
        val check = rule.onNodeWithTag(WELCOME_FEATURE_CHECK_TAG).getBoundsInRoot()
        val doctor = rule.onNodeWithTag(WELCOME_FEATURE_DOCTOR_TAG).getBoundsInRoot()
        assertEquals(check.top, doctor.top)
        assertTrue(doctor.left >= check.right)
    }

    @Test
    fun featureCards_stack_atLargeFontScale() {
        launch(fontScale = 2f)
        val check = rule.onNodeWithTag(WELCOME_FEATURE_CHECK_TAG).getBoundsInRoot()
        val doctor = rule.onNodeWithTag(WELCOME_FEATURE_DOCTOR_TAG).getBoundsInRoot()
        assertTrue(doctor.top >= check.bottom)
    }
}
```

- [ ] **Step 2: Run the tests to verify they fail**

```bash
./gradlew :app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.example.kirvana.feature.entry.SplashScreenTest
./gradlew :app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.example.kirvana.feature.entry.WelcomeScreenTest
```
Expected: `compileDebugAndroidTestKotlin` FAILS with `Unresolved reference 'SplashScreen'`, `'WelcomeScreen'`, `'PRIVACY_SHEET_TITLE'`, `'WELCOME_FEATURE_CHECK_TAG'`.

- [ ] **Step 3a: Add the icons and the doctor image**

1. Vector icons: check first that `app/src/main/res/drawable/ic_ecg_heart.xml` and `ic_stethoscope.xml` exist. Phase 0's `Wordmark` may already have added `ic_ecg_heart`. For any that is missing, use Android Studio → *File → New → Vector Asset* → *Clip art* → search **Material Symbols Rounded**. Set weight 400, fill 0, size 24dp, and name the file `ic_ecg_heart` / `ic_stethoscope`. (`Icons.Rounded` has neither symbol.) Never edit an existing `ic_*.xml`.
2. Doctor image: if `app/src/main/res/drawable/doctor.webp` does not exist yet, run:
   ```bash
   cp /Users/raviparmar/Downloads/design_handoff_kirvana_android/assets/doctor.webp app/src/main/res/drawable/doctor.webp
   ```

- [ ] **Step 3b: Set the window background (no white flash)**

Keep the Compose splash; do not add `core-splashscreen`. The window background just has to match `screenBackground`, so the frame before Compose's first draw is not white.

`app/src/main/res/values/colors.xml`: **add** this line inside `<resources>` and keep the existing entries:
```xml
    <color name="screen_background">#FFF5F6FC</color>
```

`app/src/main/res/values/themes.xml`: replace the self-closing style with this:
```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>

    <style name="Theme.KIRVANA" parent="android:Theme.Material.Light.NoActionBar">
        <!-- Matches KColors.ScreenBackground so cold start never flashes white before the Compose splash draws. -->
        <item name="android:windowBackground">@color/screen_background</item>
    </style>
</resources>
```
(If Phase 0 already added items to `Theme.KIRVANA`, keep them and only add the `android:windowBackground` item.)

- [ ] **Step 3c: Implement `SplashScreen.kt`**

The splash frame uses a larger logo than the shared `Wordmark`: an 88dp tile with radius 24 and a 52dp icon, plus a 32/40 wordmark. So it uses a private `SplashLogo` in this package.

`app/src/main/java/com/example/kirvana/feature/entry/SplashScreen.kt`
```kotlin
package com.example.kirvana.feature.entry

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kirvana.R
import com.example.kirvana.ui.components.EcgLine
import com.example.kirvana.ui.theme.KColors
import com.example.kirvana.ui.theme.KTextExtras
import com.example.kirvana.ui.theme.KirvanaTheme
import kotlinx.coroutines.delay

/** S-01 shows for at most this long while the (mock) session loads. */
const val SPLASH_DURATION_MS: Long = 1_500L

/**
 * S-01 Splash. Stateless: it only reports when its time is up; [entryGraph] does the navigation.
 * It has no tap targets by design.
 */
@Composable
fun SplashScreen(onFinished: () -> Unit, modifier: Modifier = Modifier) {
    val currentOnFinished by rememberUpdatedState(onFinished)
    LaunchedEffect(Unit) {
        delay(SPLASH_DURATION_MS)
        currentOnFinished()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(KColors.ScreenBackground)
            .systemBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp, Alignment.CenterVertically),
        ) {
            SplashLogo()
            Text(
                text = "KIRVANA",
                style = KTextExtras.Wordmark.copy(fontSize = 32.sp, lineHeight = 40.sp),
                color = KColors.Primary,
            )
            Text(
                text = "Know your heart before it speaks.",
                style = MaterialTheme.typography.bodyLarge,
                color = KColors.OnSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            EcgLine(Modifier.padding(top = 8.dp))
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Rounded.Lock,
                contentDescription = null,
                tint = KColors.Primary,
                modifier = Modifier.size(20.dp),
            )
            Text(
                text = "Private, secure, HIPAA compliant",
                style = MaterialTheme.typography.bodySmall,
                color = KColors.OnSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}

/** 88dp primary tile with a white `ecg_heart` (decorative; the "KIRVANA" text names the brand). */
@Composable
private fun SplashLogo(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(88.dp)
            .background(KColors.Primary, RoundedCornerShape(24.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = ImageVector.vectorResource(R.drawable.ic_ecg_heart),
            contentDescription = null,
            tint = KColors.Surface,
            modifier = Modifier.size(52.dp),
        )
    }
}

@Preview(name = "S-01 Splash", widthDp = 360, heightDp = 800, showBackground = true)
@Composable
private fun SplashScreenPreview() {
    KirvanaTheme { SplashScreen(onFinished = {}) }
}

@Preview(name = "S-01 Splash · 200%", widthDp = 360, heightDp = 800, fontScale = 2f, showBackground = true)
@Composable
private fun SplashScreenLargeFontPreview() {
    KirvanaTheme { SplashScreen(onFinished = {}) }
}
```

- [ ] **Step 3d: Implement `WelcomeScreen.kt`**

The privacy sheet is an undesigned surface. Its copy reuses the app's existing lines ("HIPAA compliant · Data encrypted", "We never sell your health information.", "We never share your number or use it for ads.") and puts them in three plain-language rows.

`app/src/main/java/com/example/kirvana/feature/entry/WelcomeScreen.kt`
```kotlin
package com.example.kirvana.feature.entry

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.example.kirvana.R
import com.example.kirvana.ui.components.BenefitRow
import com.example.kirvana.ui.components.BottomActionBar
import com.example.kirvana.ui.components.PrimaryButton
import com.example.kirvana.ui.components.SecondaryButton
import com.example.kirvana.ui.components.Wordmark
import com.example.kirvana.ui.theme.KColors
import com.example.kirvana.ui.theme.KShadow
import com.example.kirvana.ui.theme.KShapes
import com.example.kirvana.ui.theme.KTextExtras
import com.example.kirvana.ui.theme.KirvanaTheme
import com.example.kirvana.ui.theme.kShadow
import kotlinx.coroutines.launch

internal const val WELCOME_FEATURE_CHECK_TAG = "welcome_feature_check"
internal const val WELCOME_FEATURE_DOCTOR_TAG = "welcome_feature_doctor"
internal const val PRIVACY_SHEET_TITLE = "How we keep your data safe"

/** Feature cards fall back to one column at this font scale and above (200% text). */
private const val STACK_FONT_SCALE = 1.5f

/**
 * S-02 Welcome. Stateless with respect to navigation; only the privacy-sheet visibility is local UI state.
 */
@Composable
fun WelcomeScreen(
    onGetStarted: () -> Unit,
    onLogIn: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showPrivacy by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(KColors.ScreenBackground)
            .statusBarsPadding(),
    ) {
        Wordmark(Modifier.padding(start = 24.dp, end = 24.dp, top = 20.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(start = 24.dp, end = 24.dp, top = 20.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = "Know your heart with ease",
                style = KTextExtras.WelcomeHero,
                color = KColors.Ink,
                modifier = Modifier.semantics { heading() },
            )
            Image(
                painter = painterResource(R.drawable.doctor),
                contentDescription = "Smiling cardiologist",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .clip(KShapes.FeatureCard),
            )
            FeatureCards()
        }

        BottomActionBar {
            PrimaryButton(
                text = "Get started",
                onClick = onGetStarted,
                modifier = Modifier.fillMaxWidth(),
            )
            LogInPrompt(
                onLogIn = onLogIn,
                modifier = Modifier.align(Alignment.CenterHorizontally),
            )
            PrivacyPill(
                onClick = { showPrivacy = true },
                modifier = Modifier.align(Alignment.CenterHorizontally),
            )
        }
    }

    if (showPrivacy) {
        PrivacySheet(onDismiss = { showPrivacy = false })
    }
}

@Composable
private fun FeatureCards(modifier: Modifier = Modifier) {
    val stacked = LocalDensity.current.fontScale >= STACK_FONT_SCALE
    val ecgHeart = ImageVector.vectorResource(R.drawable.ic_ecg_heart)
    val stethoscope = ImageVector.vectorResource(R.drawable.ic_stethoscope)

    if (stacked) {
        Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            FeatureCard(
                icon = ecgHeart, title = "Check your risk", subtitle = "10 minutes", highlighted = false,
                modifier = Modifier.fillMaxWidth().testTag(WELCOME_FEATURE_CHECK_TAG),
            )
            FeatureCard(
                icon = stethoscope, title = "See a doctor", subtitle = "By video", highlighted = true,
                modifier = Modifier.fillMaxWidth().testTag(WELCOME_FEATURE_DOCTOR_TAG),
            )
        }
    } else {
        Row(
            modifier = modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            FeatureCard(
                icon = ecgHeart, title = "Check your risk", subtitle = "10 minutes", highlighted = false,
                modifier = Modifier.weight(1f).fillMaxHeight().testTag(WELCOME_FEATURE_CHECK_TAG),
            )
            FeatureCard(
                icon = stethoscope, title = "See a doctor", subtitle = "By video", highlighted = true,
                modifier = Modifier.weight(1f).fillMaxHeight().testTag(WELCOME_FEATURE_DOCTOR_TAG),
            )
        }
    }
}

/**
 * White card (ink icon circle) or blue Primary card (white icon circle). Informational only, not clickable.
 * White on Primary #2D6BEA is about 4.9:1, which passes for the 14sp subtitle.
 */
@Composable
private fun FeatureCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    highlighted: Boolean,
    modifier: Modifier = Modifier,
) {
    val container = if (highlighted) KColors.Primary else KColors.Surface
    val titleColor = if (highlighted) KColors.Surface else KColors.Ink
    val subtitleColor = if (highlighted) KColors.Surface else KColors.OnSurfaceVariant
    val circleColor = if (highlighted) KColors.Surface else KColors.Ink
    val iconTint = if (highlighted) KColors.Primary else KColors.Surface

    Column(
        modifier = modifier
            .kShadow(if (highlighted) KShadow.BlueFeature else KShadow.Feature, KShapes.FeatureCard)
            .background(container, KShapes.FeatureCard)
            .semantics(mergeDescendants = true) {}
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .background(circleColor, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(26.dp))
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.SemiBold,
                lineHeight = 24.sp,
                letterSpacing = (-0.02).em,
            ),
            color = titleColor,
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = subtitleColor,
        )
    }
}

/** "Have an account? Log in": one 48dp-min button so TalkBack reads it as a single action. */
@Composable
private fun LogInPrompt(onLogIn: () -> Unit, modifier: Modifier = Modifier) {
    val text = buildAnnotatedString {
        append("Have an account? ")
        withStyle(SpanStyle(color = KColors.Primary, fontWeight = FontWeight.SemiBold)) {
            append("Log in")
        }
    }
    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(KShapes.Pill)
            .clickable(role = Role.Button, onClickLabel = "Log in", onClick = onLogIn)
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = KColors.OnSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

/** White pill "HIPAA compliant · Data encrypted". M3 clickable Surface already enforces a 48dp touch target. */
@Composable
private fun PrivacyPill(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        onClick = onClick,
        shape = KShapes.Pill,
        color = KColors.Surface,
        contentColor = KColors.Primary,
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Rounded.VerifiedUser, contentDescription = null, modifier = Modifier.size(20.dp))
            Text(
                text = "HIPAA compliant · Data encrypted",
                style = MaterialTheme.typography.labelMedium,
                color = KColors.Primary,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PrivacySheet(onDismiss: () -> Unit) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = KShapes.Sheet,
        containerColor = KColors.Surface,
    ) {
        PrivacySheetContent(
            onClose = {
                scope.launch { sheetState.hide() }.invokeOnCompletion {
                    if (!sheetState.isVisible) onDismiss()
                }
            },
        )
    }
}

@Composable
private fun PrivacySheetContent(onClose: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(start = 24.dp, end = 24.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = PRIVACY_SHEET_TITLE,
            style = MaterialTheme.typography.titleLarge,
            color = KColors.Ink,
            modifier = Modifier.semantics { heading() },
        )
        BenefitRow(
            icon = Icons.Rounded.Lock,
            title = "Your data is encrypted",
            subtitle = "Your health information is locked when it's stored and when it's sent.",
        )
        BenefitRow(
            icon = Icons.Rounded.VerifiedUser,
            title = "HIPAA compliant",
            subtitle = "We follow U.S. health privacy law to keep your records private.",
        )
        BenefitRow(
            icon = Icons.Rounded.Block,
            title = "We never sell your health information.",
            subtitle = "We never share it or use it for ads. You choose what to share.",
        )
        SecondaryButton(
            text = "Got it",
            onClick = onClose,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Preview(name = "S-02 Welcome", widthDp = 360, heightDp = 800, showBackground = true)
@Composable
private fun WelcomeScreenPreview() {
    KirvanaTheme { WelcomeScreen(onGetStarted = {}, onLogIn = {}) }
}

@Preview(name = "S-02 Welcome · 200%", widthDp = 360, heightDp = 800, fontScale = 2f, showBackground = true)
@Composable
private fun WelcomeScreenLargeFontPreview() {
    KirvanaTheme { WelcomeScreen(onGetStarted = {}, onLogIn = {}) }
}

@Preview(name = "S-02 Privacy sheet content", widthDp = 360, showBackground = true)
@Composable
private fun PrivacySheetContentPreview() {
    KirvanaTheme { PrivacySheetContent(onClose = {}) }
}
```

- [ ] **Step 3e: Replace `EntryGraph.kt` (TOUR stays a stub until Task 9)**

`app/src/main/java/com/example/kirvana/feature/entry/EntryGraph.kt`
```kotlin
package com.example.kirvana.feature.entry

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.example.kirvana.navigation.Routes
import com.example.kirvana.navigation.StubScreen

fun NavGraphBuilder.entryGraph(nav: NavHostController) {
    composable(Routes.SPLASH) {
        SplashScreen(
            onFinished = {
                nav.navigate(Routes.WELCOME) {
                    popUpTo(Routes.SPLASH) { inclusive = true }
                    launchSingleTop = true
                }
            },
        )
    }
    composable(Routes.WELCOME) {
        WelcomeScreen(
            onGetStarted = { nav.navigate(Routes.TOUR) },
            onLogIn = { nav.navigate(Routes.LOGIN) },
        )
    }
    composable(Routes.TOUR) {
        StubScreen("S-03 Tour", "Get started" to { nav.navigate(Routes.CREATE_ACCOUNT) })
    }
}
```

- [ ] **Step 4: Run the tests to verify they pass**

```bash
./gradlew :app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.example.kirvana.feature.entry.SplashScreenTest
./gradlew :app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.example.kirvana.feature.entry.WelcomeScreenTest
```
Expected: `BUILD SUCCESSFUL`. SplashScreenTest 2/2 PASS, WelcomeScreenTest 6/6 PASS.

- [ ] **Step 5: Manual check**

- Cold-start the app (`adb shell am force-stop com.example.kirvana`, then launch). There must be no white frame before the splash, because the window is `#F5F6FC` from the first frame. Compare with the design frame `data-screen-label="S-01 Splash"`: 88dp blue tile, KIRVANA 32sp letter-spaced, tagline, ECG tracing, and the lock line at the bottom. After about 1.5s it lands on Welcome. Pressing Back on Welcome exits the app; it does not go back to the splash.
- Turn on Settings → Accessibility → Remove animations. The ECG line is static and the splash still advances.
- Compare Welcome with `S-02 Welcome`:
  - Header tile + wordmark, hero on two lines, 140dp photo with radius 28.
  - Cards side by side with equal height, soft grey shadow on the white card and a blue glow on the blue card.
  - Pill CTA, login line, white HIPAA pill.
- Tap the pill. The sheet slides up with the title + 3 rows + "Got it", and drag-down / scrim tap / "Got it" all close it.
- Set font size to 200% (Settings → Display → Font size max + Display size). The cards stack into 1 column, the middle content scrolls, no text is clipped, and the bottom actions remain usable.
- TalkBack:
  - Hero is announced as a heading and the photo as "Smiling cardiologist".
  - Each feature card reads as one item ("Check your risk, 10 minutes").
  - "Have an account? Log in" reads as one button.
  - The HIPAA pill reads as a button. The splash has no focusable buttons.

- [ ] **Step 6: Commit**

```bash
git add app/src/main/java/com/example/kirvana/feature/entry/SplashScreen.kt \
        app/src/main/java/com/example/kirvana/feature/entry/WelcomeScreen.kt \
        app/src/main/java/com/example/kirvana/feature/entry/EntryGraph.kt \
        app/src/main/res/drawable/ic_ecg_heart.xml app/src/main/res/drawable/ic_stethoscope.xml \
        app/src/main/res/drawable/doctor.webp \
        app/src/main/res/values/colors.xml app/src/main/res/values/themes.xml \
        app/src/androidTest/java/com/example/kirvana/feature/entry/SplashScreenTest.kt \
        app/src/androidTest/java/com/example/kirvana/feature/entry/WelcomeScreenTest.kt
git commit -m "feat(entry): splash, welcome and privacy sheet (S-01, S-02)"
```
(`git add` of an icon or image that Phase 0 already committed is a harmless no-op.)

---

### Task 9: Value tour (S-03a–c)

**Screens:** S-03a Tour 1, S-03b Tour 2, S-03c Tour 3

**Files:**
- Create: `app/src/main/java/com/example/kirvana/feature/entry/OnboardingViewModel.kt`
- Create: `app/src/main/java/com/example/kirvana/feature/entry/TourScreen.kt`
- Create (only if missing; never edit existing): `app/src/main/res/drawable/ic_monitor_heart.xml`, `app/src/main/res/drawable/ic_event_repeat.xml` (`ic_stethoscope.xml` comes from Task 8)
- Modify: `app/src/main/java/com/example/kirvana/feature/entry/EntryGraph.kt` (TOUR destination becomes real)
- Test: `app/src/test/java/com/example/kirvana/feature/entry/OnboardingViewModelTest.kt`
- Test: `app/src/androidTest/java/com/example/kirvana/feature/entry/TourScreenTest.kt`

**Interfaces:**
- Consumes:
  - `com.example.kirvana.ui.components`: `SpotIllustration(symbol: ImageVector, badge: ImageVector, modifier: Modifier = Modifier, size: Dp = 200.dp)`, `TourProgressBars(current: Int, count: Int, modifier: Modifier = Modifier)` (0-based current), `PrimaryButton(...)`, `KIconAction(icon, contentDescription, onClick, modifier, tint)`
  - `com.example.kirvana.core.rememberAnimationsEnabled(): Boolean`
  - `KColors`, `KirvanaTheme`, `Routes.TOUR`, `Routes.CREATE_ACCOUNT`; `SplashScreen` and `WelcomeScreen` from Task 8
- Produces:
  - `class OnboardingViewModel(savedStateHandle: SavedStateHandle) : ViewModel` with:
    - `val page: StateFlow<Int>`
    - `val isLast: Boolean`
    - `fun next()`, `fun back()`, `fun onPageSettled(index: Int)`
    - `companion object { const val PAGE_COUNT = 3; const val KEY_PAGE = "tour_page"; val Factory: ViewModelProvider.Factory }`
  - `@Composable fun TourRoute(onSkip: () -> Unit, onDone: () -> Unit, viewModel: OnboardingViewModel = viewModel(factory = OnboardingViewModel.Factory))`
  - `@Composable fun TourScreen(page: Int, onNext: () -> Unit, onBack: () -> Unit, onSkip: () -> Unit, onDone: () -> Unit, onPageSettled: (Int) -> Unit, modifier: Modifier = Modifier)` (stateless: the page index is hoisted to the VM)
  - `internal const val TOUR_PAGER_TAG = "tour_pager"`
  - Final `fun NavGraphBuilder.entryGraph(nav: NavHostController)`

**Acceptance (from spec):**
- `HorizontalPager` with 3 slides. Swipe or "Next" advances. The pager and the VM page index stay in sync both ways.
- Slides:
  - S-03a `monitor_heart` + badge `favorite`: "Understand your risk" / "Answer simple questions about your health. In about 10 minutes, you'll see your heart risk explained in plain words."
  - S-03b `stethoscope` + badge `videocam`: "Talk to a cardiologist" / "Book a video visit with a board-certified heart doctor. Go over your results and ask questions from home."
  - S-03c `directions_walk` + badge `event_repeat`: "Build a daily heart habit" / "Get one short tip each day, track your blood pressure and steps, and see your progress over time."
- Top bar (64dp):
  - "N of 3" (14/500 OnSurfaceVariant) top-left, announced politely (`liveRegion = Polite`) when it changes, marked as a heading.
  - Back arrow (48dp, "Back") shown from slide 2.
  - "Skip" (16/500 primary, 48dp min) top-right, hidden on slide 3.
- Progress shown as text and as `TourProgressBars` (3 bars, 6dp, gap 8) above the CTA. Status is never colour-only, because the text says "N of 3".
- CTA "Next" on slides 1–2; "Get started" on slide 3 → CREATE_ACCOUNT. Skip → CREATE_ACCOUNT.
- System Back on slides 2–3 goes to the previous slide; on slide 1 it leaves the tour (back to Welcome).
- Slide title 28/36 (`headlineLarge`, heading), body 18/27 (`bodyLarge`, OnSurfaceVariant). Slide content scrolls vertically at 200% font scale.
- Page transitions animate only when `rememberAnimationsEnabled()` is true; otherwise they jump.

- [ ] **Step 1: Write the failing tests**

`app/src/test/java/com/example/kirvana/feature/entry/OnboardingViewModelTest.kt`
```kotlin
package com.example.kirvana.feature.entry

import androidx.lifecycle.SavedStateHandle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OnboardingViewModelTest {

    private fun vm(handle: SavedStateHandle = SavedStateHandle()) = OnboardingViewModel(handle)

    @Test
    fun startsOnFirstPage_notLast() {
        val vm = vm()
        assertEquals(0, vm.page.value)
        assertFalse(vm.isLast)
    }

    @Test
    fun next_advancesOnePage() {
        val vm = vm()
        vm.next()
        assertEquals(1, vm.page.value)
        assertFalse(vm.isLast)
    }

    @Test
    fun next_twice_reachesLastPage() {
        val vm = vm()
        vm.next(); vm.next()
        assertEquals(2, vm.page.value)
        assertTrue(vm.isLast)
    }

    @Test
    fun next_onLastPage_staysOnLastPage() {
        val vm = vm()
        repeat(5) { vm.next() }
        assertEquals(OnboardingViewModel.PAGE_COUNT - 1, vm.page.value)
    }

    @Test
    fun back_goesToPreviousPage() {
        val vm = vm()
        vm.next(); vm.next()
        vm.back()
        assertEquals(1, vm.page.value)
    }

    @Test
    fun back_onFirstPage_staysOnFirstPage() {
        val vm = vm()
        vm.back()
        assertEquals(0, vm.page.value)
    }

    @Test
    fun onPageSettled_followsSwipes_andClampsOutOfRange() {
        val vm = vm()
        vm.onPageSettled(2)
        assertEquals(2, vm.page.value)
        vm.onPageSettled(9)
        assertEquals(2, vm.page.value)
        vm.onPageSettled(-1)
        assertEquals(0, vm.page.value)
    }

    @Test
    fun page_isPersistedInSavedStateHandle() {
        val handle = SavedStateHandle()
        vm(handle).next()
        assertEquals(1, handle.get<Int>(OnboardingViewModel.KEY_PAGE))

        val restored = vm(SavedStateHandle(mapOf(OnboardingViewModel.KEY_PAGE to 2)))
        assertEquals(2, restored.page.value)
        assertTrue(restored.isLast)
    }
}
```

`app/src/androidTest/java/com/example/kirvana/feature/entry/TourScreenTest.kt`
```kotlin
package com.example.kirvana.feature.entry

import androidx.compose.runtime.remember
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.lifecycle.SavedStateHandle
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.kirvana.ui.theme.KirvanaTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TourScreenTest {

    @get:Rule
    val rule = createComposeRule()

    private var skipped = 0
    private var done = 0

    private fun launch() {
        rule.setContent {
            KirvanaTheme {
                TourRoute(
                    onSkip = { skipped++ },
                    onDone = { done++ },
                    viewModel = remember { OnboardingViewModel(SavedStateHandle()) },
                )
            }
        }
    }

    @Test
    fun firstSlide_showsCounterSkip_andNoBack() {
        launch()
        rule.onNodeWithText("1 of 3").assertIsDisplayed()
        rule.onNodeWithText("Understand your risk").assertIsDisplayed()
        rule.onNodeWithText("Skip").assertIsDisplayed()
        rule.onNodeWithText("Next").assertIsDisplayed()
        rule.onNodeWithContentDescription("Back").assertDoesNotExist()
    }

    @Test
    fun next_advancesTo2of3_andShowsBack() {
        launch()
        rule.onNodeWithText("Next").performClick()
        rule.waitForIdle()
        rule.onNodeWithText("2 of 3").assertIsDisplayed()
        rule.onNodeWithText("Talk to a cardiologist").assertIsDisplayed()
        rule.onNodeWithContentDescription("Back").assertIsDisplayed()
    }

    @Test
    fun back_returnsToPreviousSlide() {
        launch()
        rule.onNodeWithText("Next").performClick()
        rule.waitForIdle()
        rule.onNodeWithContentDescription("Back").performClick()
        rule.waitForIdle()
        rule.onNodeWithText("1 of 3").assertIsDisplayed()
        rule.onNodeWithText("Understand your risk").assertIsDisplayed()
    }

    @Test
    fun skip_isAbsentOnLastSlide() {
        launch()
        rule.onNodeWithText("Next").performClick()
        rule.waitForIdle()
        rule.onNodeWithText("Next").performClick()
        rule.waitForIdle()
        rule.onNodeWithText("3 of 3").assertIsDisplayed()
        rule.onNodeWithText("Build a daily heart habit").assertIsDisplayed()
        rule.onNodeWithText("Skip").assertDoesNotExist()
    }

    @Test
    fun getStarted_onLastSlide_firesOnDone() {
        launch()
        rule.onNodeWithText("Next").performClick()
        rule.waitForIdle()
        rule.onNodeWithText("Next").performClick()
        rule.waitForIdle()
        rule.onNodeWithText("Get started").performClick()
        assertEquals(1, done)
        assertEquals(0, skipped)
    }

    @Test
    fun skip_firesOnSkip() {
        launch()
        rule.onNodeWithText("Skip").performClick()
        assertEquals(1, skipped)
        assertEquals(0, done)
    }

    @Test
    fun swipeLeft_advancesCounter() {
        launch()
        rule.onNodeWithTag(TOUR_PAGER_TAG).performTouchInput { swipeLeft() }
        rule.waitForIdle()
        rule.onNodeWithText("2 of 3").assertIsDisplayed()
    }
}
```

- [ ] **Step 2: Run the tests to verify they fail**

```bash
./gradlew :app:testDebugUnitTest --tests "com.example.kirvana.feature.entry.OnboardingViewModelTest"
./gradlew :app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.example.kirvana.feature.entry.TourScreenTest
```
Expected: both FAIL at compile time with `Unresolved reference 'OnboardingViewModel'` (and `'TourRoute'`, `'TOUR_PAGER_TAG'`).

- [ ] **Step 3a: Add the icons**

Check `app/src/main/res/drawable/` for `ic_monitor_heart.xml` (Phase 0's `KBottomNav` may already have added it) and `ic_event_repeat.xml`. For each one that is missing, use Android Studio → *File → New → Vector Asset* → *Clip art* → **Material Symbols Rounded**. Set weight 400, fill 0, size 24dp, and name the file `ic_monitor_heart` / `ic_event_repeat`. Do not edit existing files. `favorite`, `videocam` and `directions_walk` come from `Icons.Rounded` / `Icons.AutoMirrored.Rounded`.

- [ ] **Step 3b: Implement `OnboardingViewModel.kt`**

`app/src/main/java/com/example/kirvana/feature/entry/OnboardingViewModel.kt`
```kotlin
package com.example.kirvana.feature.entry

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.flow.StateFlow

/**
 * Holds the value-tour page index (0-based). It is the single source of truth for the pager, the "N of 3" text,
 * the progress bars, Skip/Back visibility and the CTA label. Saved in [SavedStateHandle] so it survives process death.
 */
class OnboardingViewModel(
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {

    val page: StateFlow<Int> = savedStateHandle.getStateFlow(KEY_PAGE, 0)

    val isLast: Boolean
        get() = page.value == PAGE_COUNT - 1

    fun next() = setPage(page.value + 1)

    fun back() = setPage(page.value - 1)

    /** Called when the user's swipe settles on [index]. */
    fun onPageSettled(index: Int) = setPage(index)

    private fun setPage(index: Int) {
        savedStateHandle[KEY_PAGE] = index.coerceIn(0, PAGE_COUNT - 1)
    }

    companion object {
        const val PAGE_COUNT = 3
        const val KEY_PAGE = "tour_page"

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer { OnboardingViewModel(createSavedStateHandle()) }
        }
    }
}
```

- [ ] **Step 3c: Implement `TourScreen.kt`**

How the pager and the VM stay in sync:
1. VM → pager: when `page` changes, a `LaunchedEffect(page)` scrolls the pager. It animates when animations are on and jumps when they are off.
2. Pager → VM: a `snapshotFlow { pagerState.settledPage }` reports finished swipes back through `onPageSettled`.
3. Next and Back are ignored while the pager is scrolling. This stops a half-finished programmatic scroll from settling on an in-between page and overwriting the VM.

`app/src/main/java/com/example/kirvana/feature/entry/TourScreen.kt`
```kotlin
package com.example.kirvana.feature.entry

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.ArrowBackIosNew
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.kirvana.R
import com.example.kirvana.core.rememberAnimationsEnabled
import com.example.kirvana.ui.components.KIconAction
import com.example.kirvana.ui.components.PrimaryButton
import com.example.kirvana.ui.components.SpotIllustration
import com.example.kirvana.ui.components.TourProgressBars
import com.example.kirvana.ui.theme.KColors
import com.example.kirvana.ui.theme.KirvanaTheme
import kotlinx.coroutines.flow.distinctUntilChanged

internal const val TOUR_PAGER_TAG = "tour_pager"

private class TourSlide(
    val title: String,
    val body: String,
    val symbol: @Composable () -> ImageVector,
    val badge: @Composable () -> ImageVector,
)

private val TourSlides = listOf(
    TourSlide(
        title = "Understand your risk",
        body = "Answer simple questions about your health. In about 10 minutes, you'll see your heart risk explained in plain words.",
        symbol = { ImageVector.vectorResource(R.drawable.ic_monitor_heart) },
        badge = { Icons.Rounded.Favorite },
    ),
    TourSlide(
        title = "Talk to a cardiologist",
        body = "Book a video visit with a board-certified heart doctor. Go over your results and ask questions from home.",
        symbol = { ImageVector.vectorResource(R.drawable.ic_stethoscope) },
        badge = { Icons.Rounded.Videocam },
    ),
    TourSlide(
        title = "Build a daily heart habit",
        body = "Get one short tip each day, track your blood pressure and steps, and see your progress over time.",
        symbol = { Icons.AutoMirrored.Rounded.DirectionsWalk },
        badge = { ImageVector.vectorResource(R.drawable.ic_event_repeat) },
    ),
)

/** Stateful entry point used by [entryGraph]: wires [OnboardingViewModel] to the stateless [TourScreen]. */
@Composable
fun TourRoute(
    onSkip: () -> Unit,
    onDone: () -> Unit,
    viewModel: OnboardingViewModel = viewModel(factory = OnboardingViewModel.Factory),
) {
    val page by viewModel.page.collectAsStateWithLifecycle()

    // System Back steps back through the slides; on slide 1 it is not consumed, so the user returns to Welcome.
    BackHandler(enabled = page > 0) { viewModel.back() }

    TourScreen(
        page = page,
        onNext = viewModel::next,
        onBack = viewModel::back,
        onSkip = onSkip,
        onDone = onDone,
        onPageSettled = viewModel::onPageSettled,
    )
}

/** S-03a–c. [page] is 0-based and hoisted; the pager follows it and reports settled swipes via [onPageSettled]. */
@Composable
fun TourScreen(
    page: Int,
    onNext: () -> Unit,
    onBack: () -> Unit,
    onSkip: () -> Unit,
    onDone: () -> Unit,
    onPageSettled: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val pageCount = TourSlides.size
    val pagerState = rememberPagerState(initialPage = page) { pageCount }
    val animationsEnabled = rememberAnimationsEnabled()
    val currentOnPageSettled by rememberUpdatedState(onPageSettled)

    // VM -> pager
    LaunchedEffect(page) {
        if (pagerState.currentPage != page || pagerState.currentPageOffsetFraction != 0f) {
            if (animationsEnabled) pagerState.animateScrollToPage(page) else pagerState.scrollToPage(page)
        }
    }
    // pager -> VM (user swipes)
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.settledPage }
            .distinctUntilChanged()
            .collect { currentOnPageSettled(it) }
    }

    val isLast = page == pageCount - 1
    val whenIdle: (() -> Unit) -> () -> Unit = { action ->
        { if (!pagerState.isScrollInProgress) action() }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(KColors.ScreenBackground)
            .systemBarsPadding(),
    ) {
        TourTopBar(
            page = page,
            pageCount = pageCount,
            showBack = page > 0,
            showSkip = !isLast,
            onBack = whenIdle(onBack),
            onSkip = onSkip,
        )

        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .testTag(TOUR_PAGER_TAG),
            verticalAlignment = Alignment.CenterVertically,
        ) { index ->
            TourSlidePage(TourSlides[index])
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            TourProgressBars(current = page, count = pageCount, modifier = Modifier.fillMaxWidth())
            PrimaryButton(
                text = if (isLast) "Get started" else "Next",
                onClick = if (isLast) onDone else whenIdle(onNext),
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun TourTopBar(
    page: Int,
    pageCount: Int,
    showBack: Boolean,
    showSkip: Boolean,
    onBack: () -> Unit,
    onSkip: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .padding(start = if (showBack) 4.dp else 24.dp, end = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (showBack) {
            KIconAction(
                icon = Icons.Rounded.ArrowBackIosNew,
                contentDescription = "Back",
                onClick = onBack,
            )
        }
        Text(
            text = "${page + 1} of $pageCount",
            style = MaterialTheme.typography.labelMedium,
            color = KColors.OnSurfaceVariant,
            modifier = Modifier.semantics {
                heading()
                liveRegion = LiveRegionMode.Polite
            },
        )
        Spacer(Modifier.weight(1f))
        if (showSkip) {
            TextButton(
                onClick = onSkip,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .widthIn(min = 64.dp),
                contentPadding = PaddingValues(horizontal = 16.dp),
                colors = ButtonDefaults.textButtonColors(contentColor = KColors.Primary),
            ) {
                Text(
                    text = "Skip",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                )
            }
        }
    }
}

@Composable
private fun TourSlidePage(slide: TourSlide) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .heightIn(min = maxHeight)
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        ) {
            SpotIllustration(
                symbol = slide.symbol(),
                badge = slide.badge(),
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(bottom = 24.dp),
            )
            Text(
                text = slide.title,
                style = MaterialTheme.typography.headlineLarge,
                color = KColors.Ink,
                modifier = Modifier.semantics { heading() },
            )
            Text(
                text = slide.body,
                style = MaterialTheme.typography.bodyLarge,
                color = KColors.OnSurfaceVariant,
            )
        }
    }
}

@Composable
private fun TourPreview(page: Int) {
    KirvanaTheme {
        TourScreen(page = page, onNext = {}, onBack = {}, onSkip = {}, onDone = {}, onPageSettled = {})
    }
}

@Preview(name = "S-03a Tour 1", widthDp = 360, heightDp = 800, showBackground = true)
@Composable
private fun TourPage1Preview() = TourPreview(page = 0)

@Preview(name = "S-03b Tour 2", widthDp = 360, heightDp = 800, showBackground = true)
@Composable
private fun TourPage2Preview() = TourPreview(page = 1)

@Preview(name = "S-03c Tour 3", widthDp = 360, heightDp = 800, showBackground = true)
@Composable
private fun TourPage3Preview() = TourPreview(page = 2)

@Preview(name = "S-03a Tour 1 · 200%", widthDp = 360, heightDp = 800, fontScale = 2f, showBackground = true)
@Composable
private fun TourLargeFontPreview() = TourPreview(page = 0)
```

- [ ] **Step 3d: Final `EntryGraph.kt`**

`app/src/main/java/com/example/kirvana/feature/entry/EntryGraph.kt`
```kotlin
package com.example.kirvana.feature.entry

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.example.kirvana.navigation.Routes

fun NavGraphBuilder.entryGraph(nav: NavHostController) {
    composable(Routes.SPLASH) {
        SplashScreen(
            onFinished = {
                nav.navigate(Routes.WELCOME) {
                    popUpTo(Routes.SPLASH) { inclusive = true }
                    launchSingleTop = true
                }
            },
        )
    }
    composable(Routes.WELCOME) {
        WelcomeScreen(
            onGetStarted = { nav.navigate(Routes.TOUR) },
            onLogIn = { nav.navigate(Routes.LOGIN) },
        )
    }
    composable(Routes.TOUR) {
        // viewModel() inside TourRoute is scoped to this back-stack entry (SavedStateHandle provided by it).
        TourRoute(
            onSkip = { nav.navigate(Routes.CREATE_ACCOUNT) },
            onDone = { nav.navigate(Routes.CREATE_ACCOUNT) },
        )
    }
}
```

- [ ] **Step 4: Run the tests to verify they pass**

```bash
./gradlew :app:testDebugUnitTest --tests "com.example.kirvana.feature.entry.OnboardingViewModelTest"
./gradlew :app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.example.kirvana.feature.entry.TourScreenTest
```
Expected: `BUILD SUCCESSFUL`. OnboardingViewModelTest 8/8 PASS, TourScreenTest 7/7 PASS. Re-run Task 8's `SplashScreenTest` and `WelcomeScreenTest` to confirm nothing regressed.

- [ ] **Step 5: Manual check**

- Go Welcome → "Get started" and compare with `S-03a Tour 1` / `S-03b Tour 2` / `S-03c Tour 3`:
  - "1 of 3" top-left and "Skip" top-right.
  - 200dp light-blue disc with a blue symbol and an ink badge at top-right.
  - Title 28sp, body 18sp grey.
  - 3 bars above the "Next" pill.
- Swiping and "Next" both advance the slide. The counter, bars and back arrow update. A back arrow appears on slide 2.
- On slide 3, "Skip" is gone and the CTA reads "Get started" → Create account. "Skip" on slides 1–2 → Create account.
- System Back on slide 3 → slide 2 → slide 1 → Welcome.
- Rotate the device on slide 2. It stays on slide 2 (VM + SavedStateHandle).
- With Remove animations on, Next/Back jump with no slide animation.
- At 200% font scale the slide text scrolls inside the page, nothing is clipped, and Skip/Next remain reachable.
- TalkBack:
  - Moving to a new slide announces "2 of 3" politely.
  - The counter and slide title are headings.
  - "Back" and "Skip" are 48dp buttons.
  - The illustration is not focusable (decorative).

- [ ] **Step 6: Commit**

```bash
git add app/src/main/java/com/example/kirvana/feature/entry/OnboardingViewModel.kt \
        app/src/main/java/com/example/kirvana/feature/entry/TourScreen.kt \
        app/src/main/java/com/example/kirvana/feature/entry/EntryGraph.kt \
        app/src/main/res/drawable/ic_monitor_heart.xml app/src/main/res/drawable/ic_event_repeat.xml \
        app/src/test/java/com/example/kirvana/feature/entry/OnboardingViewModelTest.kt \
        app/src/androidTest/java/com/example/kirvana/feature/entry/TourScreenTest.kt
git commit -m "feat(entry): 3-slide value tour with OnboardingViewModel (S-03a-c)"
```


## Track B — Account & Verify (S-04 → S-09b)

Track B covers everything between the value tour and profile setup: create account, log in, email sign-up with live password rules, phone entry with a country picker, the 6-digit code screen (SMS and email) with its timers, and the forgot-password pair. All code lives in `com.example.kirvana.feature.auth`, plus `feature/auth/AuthGraph.kt`, which replaces the Phase 0 stub.
Tasks 10 → 14 run **in order** inside this track. Each one adds to `AuthGraph.kt` and/or `AuthViewModel.kt`, and Tasks 11 and 12 add methods to the ViewModel from Task 10. The whole track runs in parallel with Tracks A, C and D.

Shared conventions for every task in this track:
- Base path `app/src/main/java/com/example/kirvana/feature/auth/`. JVM tests go in `app/src/test/java/com/example/kirvana/feature/auth/` and Compose UI tests in `app/src/androidTest/java/com/example/kirvana/feature/auth/`.
- Shared test helpers come from Phase 0: `com.example.kirvana.testutil.FakeClock` and `com.example.kirvana.testutil.MainDispatcherRule`.
- Use copy exactly as it appears in the design (straight apostrophes, as in `screens.txt`).

---

### Task 10: AuthViewModel, Create account and Log in

**Screens:** S-04, S-05

**Files:**
- Create: `app/src/main/java/com/example/kirvana/feature/auth/AuthViewModel.kt` (AuthUiState, AuthEvent, AuthViewModel, `normalizePhoneDigits`)
- Create: `app/src/main/java/com/example/kirvana/feature/auth/AuthCommon.kt` (private-to-feature layout helpers)
- Create: `app/src/main/java/com/example/kirvana/feature/auth/CreateAccountScreen.kt`
- Create: `app/src/main/java/com/example/kirvana/feature/auth/LoginScreen.kt`
- Modify (replace the stub): `app/src/main/java/com/example/kirvana/feature/auth/AuthGraph.kt`
- Test: `app/src/test/java/com/example/kirvana/feature/auth/AuthViewModelTest.kt`
- Test: `app/src/androidTest/java/com/example/kirvana/feature/auth/LoginScreenTest.kt`

**Interfaces:**
- Consumes (contract):
  - `AuthRepository.logIn`, `AuthRepository.signInWithProvider`, `MockAuthRepository(clock, latencyMs)`, `SocialProvider`, `OtpChannel`
  - `SessionStore.email/phoneDigits/country`, `Country`, `Countries.all`
  - `EmailValidator.validate/message`, `EmailError`, `PasswordRules.evaluate`, `PasswordRule`, `PhoneFormatter.digits/isComplete`
  - `CreationExtras.appContainer()`
  - `Routes.*`, `MainTab`, `NavHostController.enterMain()`, `NavHostController.finishAuth()`, `StubScreen`
  - Components: `KTopBar`, `ScreenTitle`, `KTextField`, `FieldStatus`, `PrimaryButton`, `SecondaryButton`, `LinkButton`, `GoogleButton`, `AppleButton`, `InlineAlert`, `AlertKind`
  - Tokens: `KColors`, `Dimens`, `KShapes`, `KirvanaTheme`
- Produces (used by Tasks 11–14):
  ```kotlin
  data class AuthUiState(email, password, emailTouched, emailError: EmailError?, passwordRules: Set<PasswordRule>, phoneDigits, country: Country,
      socialLoading: SocialProvider?, loginLoading, loginError: String?, signUpLoading, smsLoading) {
      val emailStatus: FieldStatus; val emailErrorMessage: String?; val canCreateAccount: Boolean; val canSendCode: Boolean }
  sealed interface AuthEvent { LoggedIn; SocialSignedIn; EmailCodeSent; SmsCodeSent }
  class AuthViewModel(auth: AuthRepository, session: SessionStore) : ViewModel {
      val state: StateFlow<AuthUiState>; val events: Flow<AuthEvent>
      fun onEmailChange(String); fun onEmailBlur(); fun onPasswordChange(String); fun onPhoneChange(String); fun onCountrySelected(Country)
      fun logIn(); fun signInWith(SocialProvider)
      companion object { const val LOGIN_FAILED: String; val Factory: ViewModelProvider.Factory } }
  internal fun normalizePhoneDigits(raw: String): String
  internal fun Modifier.authScreen(): Modifier
  @Composable internal fun AuthProgress(visible: Boolean)
  @Composable internal fun PromptRow(prompt: String, modifier: Modifier = Modifier, centered: Boolean = false, trailing: @Composable () -> Unit)
  @Composable internal fun FooterPrompt(prompt: String, action: String, onAction: () -> Unit, modifier: Modifier = Modifier)
  // AuthGraph.kt (private): authViewModel(nav, entry), AuthEventsEffect(vm, nav)
  ```

**Acceptance (from spec):**
- S-04 shows the title "Create your account" and the subtitle "Choose how you'd like to sign up. You can add another way later.". Below that are 4 full-width buttons with a 12dp gap: Google, Apple, "Continue with email" (`mail` in primary), "Continue with phone" (`smartphone` in primary). Then comes the terms paragraph at 14sp/22 with underlined "Terms of Service" and "Privacy Policy", and the footer "Already have an account? Log in".
- Navigation from S-04: Google/Apple run the 600ms mock and then `finishAuth()`. Email goes to `EMAIL_SIGNUP`, phone to `PHONE`, Log in to `LOGIN`.
- S-05 contents, in order:
  - "Welcome back"
  - Email field
  - Password field with show/hide toggle
  - "Forgot password?" right-aligned directly under Password (goes to `forgotPassword(email)`)
  - "Log in" primary button
  - an "or log in with" divider
  - a 3-across Google / Apple / Phone grid with an 8dp gap, which drops to 1 column at font scale ≥ 1.5
  - the footer "New to KIRVANA? Create account", which goes to `CREATE_ACCOUNT` (popUpTo `LOGIN` inclusive)
- Log in on success → `enterMain(HOME)`. On failure, show an error `InlineAlert` (icon + text, polite live region) with "Check your email and password and try again.".
- Email validation runs **on blur only** and never per keystroke. Once an error is shown, it updates live and disappears as soon as the email is valid. An empty field that loses focus shows no error.
- Password rules tick live.
- Email, phone digits and country are written into `SessionStore`, so they survive the graph being recreated (Login → Create account pops the graph).
- 48dp touch targets everywhere. The footer link row wraps (FlowRow) at 200% text size.

- [ ] **Step 1: Write the failing test**

`app/src/test/java/com/example/kirvana/feature/auth/AuthViewModelTest.kt`
```kotlin
package com.example.kirvana.feature.auth

import com.example.kirvana.data.auth.MockAuthRepository
import com.example.kirvana.data.auth.SocialProvider
import com.example.kirvana.data.model.Countries
import com.example.kirvana.data.session.SessionStore
import com.example.kirvana.domain.validation.EmailError
import com.example.kirvana.domain.validation.PasswordRule
import com.example.kirvana.testutil.FakeClock
import com.example.kirvana.testutil.MainDispatcherRule
import com.example.kirvana.ui.components.FieldStatus
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AuthViewModelTest {

    @get:Rule val mainRule = MainDispatcherRule()

    private val clock = FakeClock()
    private lateinit var session: SessionStore
    private lateinit var vm: AuthViewModel

    @Before
    fun setUp() {
        session = SessionStore()
        vm = AuthViewModel(MockAuthRepository(clock), session)
    }

    // ---- blur rules -------------------------------------------------------

    @Test
    fun `typing an invalid email shows no error before blur`() {
        vm.onEmailChange("margaret.ellis@gmail")
        assertNull(vm.state.value.emailError)
        assertEquals(FieldStatus.Default, vm.state.value.emailStatus)
    }

    @Test
    fun `blur on an invalid email shows the error`() {
        vm.onEmailChange("margaret.ellis@gmail")
        vm.onEmailBlur()
        val s = vm.state.value
        assertTrue(s.emailError is EmailError.MissingEnding)
        assertEquals("This email is missing its ending. Try margaret.ellis@gmail.com", s.emailErrorMessage)
        assertEquals(FieldStatus.Error, s.emailStatus)
        assertTrue(s.emailTouched)
    }

    @Test
    fun `blur on an empty email shows no error`() {
        vm.onEmailBlur()
        assertNull(vm.state.value.emailError)
        assertTrue(vm.state.value.emailTouched)
    }

    @Test
    fun `fixing the email after blur clears the error immediately`() {
        vm.onEmailChange("margaret.ellis@gmail")
        vm.onEmailBlur()
        vm.onEmailChange("margaret.ellis@gmail.com")
        assertNull(vm.state.value.emailError)
        assertEquals(FieldStatus.Valid, vm.state.value.emailStatus)
    }

    @Test
    fun `a new mistake after the error cleared waits for the next blur`() {
        vm.onEmailChange("margaret.ellis@gmail")
        vm.onEmailBlur()
        vm.onEmailChange("margaret.ellis@gmail.com")
        vm.onEmailChange("margaret.ellis@")
        assertNull(vm.state.value.emailError)
        vm.onEmailBlur()
        assertTrue(vm.state.value.emailError != null)
    }

    @Test
    fun `whitespace is stripped from email`() {
        vm.onEmailChange(" margaret.ellis@gmail.com ")
        assertEquals("margaret.ellis@gmail.com", vm.state.value.email)
    }

    // ---- password + canCreateAccount -------------------------------------

    @Test
    fun `password rules tick live`() {
        vm.onPasswordChange("S")
        assertEquals(setOf(PasswordRule.CAPITAL), vm.state.value.passwordRules)
        vm.onPasswordChange("Sunrise#2026")
        assertEquals(PasswordRule.entries.toSet(), vm.state.value.passwordRules)
    }

    @Test
    fun `canCreateAccount needs a valid email and all four rules`() {
        assertFalse(vm.state.value.canCreateAccount)
        vm.onEmailChange("margaret.ellis@gmail.com")
        assertFalse(vm.state.value.canCreateAccount)
        vm.onPasswordChange("Sunrise2026")              // no symbol
        assertFalse(vm.state.value.canCreateAccount)
        vm.onPasswordChange("Sunrise#2026")
        assertTrue(vm.state.value.canCreateAccount)
        vm.onEmailChange("margaret.ellis@gmail")        // invalid again
        assertFalse(vm.state.value.canCreateAccount)
    }

    // ---- session + phone --------------------------------------------------

    @Test
    fun `email phone and country are written to the session`() {
        val mexico = Countries.all.first { it.iso == "MX" }
        vm.onEmailChange("margaret.ellis@gmail.com")
        vm.onPhoneChange("(555) 012-3456")
        vm.onCountrySelected(mexico)
        assertEquals("margaret.ellis@gmail.com", session.email)
        assertEquals("5550123456", session.phoneDigits)
        assertEquals(mexico, session.country)
        assertEquals(mexico, vm.state.value.country)
    }

    @Test
    fun `state starts from the session values`() {
        session.email = "margaret.ellis@gmail.com"
        session.phoneDigits = "555012"
        val fresh = AuthViewModel(MockAuthRepository(clock), session)
        assertEquals("margaret.ellis@gmail.com", fresh.state.value.email)
        assertEquals("555012", fresh.state.value.phoneDigits)
    }

    @Test
    fun `phone keeps at most 10 digits and drops a pasted leading 1`() {
        assertEquals("5550123456", normalizePhoneDigits("+1 (555) 012-3456"))
        assertEquals("5550123456", normalizePhoneDigits("55501234567"))
        assertEquals("555", normalizePhoneDigits("5a5b5"))
        vm.onPhoneChange("5550123456")
        assertTrue(vm.state.value.canSendCode)
        vm.onPhoneChange("555012345")
        assertFalse(vm.state.value.canSendCode)
    }

    // ---- logIn ------------------------------------------------------------

    @Test
    fun `logIn success emits LoggedIn and clears loading`() = runTest {
        val events = mutableListOf<AuthEvent>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.events.toList(events) }
        vm.onEmailChange("margaret.ellis@gmail.com")
        vm.onPasswordChange("anything")
        vm.logIn()
        runCurrent()
        assertTrue(vm.state.value.loginLoading)
        advanceUntilIdle()
        assertFalse(vm.state.value.loginLoading)
        assertNull(vm.state.value.loginError)
        assertEquals(listOf<AuthEvent>(AuthEvent.LoggedIn), events)
    }

    @Test
    fun `logIn failure shows the message and emits nothing`() = runTest {
        val events = mutableListOf<AuthEvent>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.events.toList(events) }
        vm.onEmailChange("margaret.ellis@gmail")
        vm.onPasswordChange("anything")
        vm.logIn()
        advanceUntilIdle()
        assertEquals("Check your email and password and try again.", vm.state.value.loginError)
        assertTrue(events.isEmpty())
    }

    @Test
    fun `typing after a failed log in clears the login error`() = runTest {
        vm.onEmailChange("margaret.ellis@gmail")
        vm.logIn()
        advanceUntilIdle()
        vm.onPasswordChange("x")
        assertNull(vm.state.value.loginError)
    }

    @Test
    fun `social sign in emits SocialSignedIn and ignores double taps`() = runTest {
        val events = mutableListOf<AuthEvent>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.events.toList(events) }
        vm.signInWith(SocialProvider.GOOGLE)
        vm.signInWith(SocialProvider.APPLE)
        runCurrent()
        assertEquals(SocialProvider.GOOGLE, vm.state.value.socialLoading)
        advanceUntilIdle()
        assertNull(vm.state.value.socialLoading)
        assertEquals(listOf<AuthEvent>(AuthEvent.SocialSignedIn), events)
    }
}
```

`app/src/androidTest/java/com/example/kirvana/feature/auth/LoginScreenTest.kt`
```kotlin
package com.example.kirvana.feature.auth

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.kirvana.ui.theme.KirvanaTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class LoginScreenTest {

    @get:Rule val rule = createComposeRule()

    @Test
    fun forgotPasswordAndSocialGridCallBack() {
        var forgot = 0; var google = 0; var apple = 0; var phone = 0
        rule.setContent {
            KirvanaTheme {
                LoginScreen(
                    state = AuthUiState(email = "margaret.ellis@gmail.com"),
                    onBack = {}, onEmailChange = {}, onEmailBlur = {}, onPasswordChange = {},
                    onForgotPassword = { forgot++ }, onLogIn = {},
                    onGoogle = { google++ }, onApple = { apple++ }, onPhone = { phone++ },
                    onCreateAccount = {},
                )
            }
        }
        rule.onNodeWithText("Forgot password?").performClick()
        rule.onNodeWithContentDescription("Log in with Google").performClick()
        rule.onNodeWithContentDescription("Log in with Apple").performClick()
        rule.onNodeWithContentDescription("Log in with phone").performClick()
        assertEquals(listOf(1, 1, 1, 1), listOf(forgot, google, apple, phone))
    }

    @Test
    fun loginErrorIsShownAsText() {
        rule.setContent {
            KirvanaTheme {
                LoginScreen(
                    state = AuthUiState(loginError = AuthViewModel.LOGIN_FAILED),
                    onBack = {}, onEmailChange = {}, onEmailBlur = {}, onPasswordChange = {},
                    onForgotPassword = {}, onLogIn = {}, onGoogle = {}, onApple = {}, onPhone = {}, onCreateAccount = {},
                )
            }
        }
        rule.onNodeWithText("Check your email and password and try again.").assertIsDisplayed()
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `./gradlew :app:testDebugUnitTest --tests "com.example.kirvana.feature.auth.AuthViewModelTest"`
Expected: FAIL at compile time with `Unresolved reference: AuthViewModel` (also `normalizePhoneDigits`, `AuthEvent`).

- [ ] **Step 3a: Implement `AuthViewModel.kt`**

```kotlin
package com.example.kirvana.feature.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.kirvana.data.auth.AuthRepository
import com.example.kirvana.data.auth.SocialProvider
import com.example.kirvana.data.model.Countries
import com.example.kirvana.data.model.Country
import com.example.kirvana.data.session.SessionStore
import com.example.kirvana.di.appContainer
import com.example.kirvana.domain.validation.EmailError
import com.example.kirvana.domain.validation.EmailValidator
import com.example.kirvana.domain.validation.PasswordRule
import com.example.kirvana.domain.validation.PasswordRules
import com.example.kirvana.domain.validation.PhoneFormatter
import com.example.kirvana.ui.components.FieldStatus
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val email: String = "",
    val password: String = "",
    /** True once the email field has lost focus at least once. */
    val emailTouched: Boolean = false,
    /** The error that is SHOWN. It is only set on blur, and after that it updates live until it clears. */
    val emailError: EmailError? = null,
    val passwordRules: Set<PasswordRule> = emptySet(),
    val phoneDigits: String = "",
    val country: Country = Countries.all.first(),
    val socialLoading: SocialProvider? = null,
    val loginLoading: Boolean = false,
    val loginError: String? = null,
    val signUpLoading: Boolean = false,
    val smsLoading: Boolean = false,
) {
    val emailStatus: FieldStatus
        get() = when {
            emailError != null -> FieldStatus.Error
            emailTouched && EmailValidator.validate(email) == null -> FieldStatus.Valid
            else -> FieldStatus.Default
        }

    val emailErrorMessage: String? get() = emailError?.let(EmailValidator::message)

    val canCreateAccount: Boolean
        get() = EmailValidator.validate(email) == null && passwordRules.size == PasswordRule.entries.size

    val canSendCode: Boolean get() = PhoneFormatter.isComplete(phoneDigits)
}

sealed interface AuthEvent {
    data object LoggedIn : AuthEvent
    data object SocialSignedIn : AuthEvent
    data object EmailCodeSent : AuthEvent
    data object SmsCodeSent : AuthEvent
}

/**
 * Keeps digits only and at most 10 of them. If the user pastes "+1 555 012 3456"
 * (11 digits starting with 1), the leading country 1 is dropped.
 */
internal fun normalizePhoneDigits(raw: String): String {
    val all = raw.filter(Char::isDigit)
    val national = if (all.length == 11 && all.startsWith("1")) all.drop(1) else all
    return PhoneFormatter.digits(national)
}

class AuthViewModel(
    private val auth: AuthRepository,
    private val session: SessionStore,
) : ViewModel() {

    private val _state = MutableStateFlow(
        AuthUiState(email = session.email, phoneDigits = session.phoneDigits, country = session.country),
    )
    val state: StateFlow<AuthUiState> = _state.asStateFlow()

    private val _events = Channel<AuthEvent>(Channel.BUFFERED)
    val events: Flow<AuthEvent> = _events.receiveAsFlow()

    fun onEmailChange(value: String) {
        val email = value.filterNot(Char::isWhitespace)
        session.email = email
        _state.update { s ->
            s.copy(
                email = email,
                // Before an error has been shown: never validate while typing.
                // After an error has been shown: update it live so it disappears as soon as the email is fixed.
                emailError = if (s.emailError != null) EmailValidator.validate(email) else null,
                loginError = null,
            )
        }
    }

    fun onEmailBlur() {
        _state.update { s ->
            s.copy(
                emailTouched = true,
                emailError = if (s.email.isEmpty()) null else EmailValidator.validate(s.email),
            )
        }
    }

    fun onPasswordChange(value: String) {
        _state.update { it.copy(password = value, passwordRules = PasswordRules.evaluate(value), loginError = null) }
    }

    fun onPhoneChange(raw: String) {
        val digits = normalizePhoneDigits(raw)
        session.phoneDigits = digits
        _state.update { it.copy(phoneDigits = digits) }
    }

    fun onCountrySelected(country: Country) {
        session.country = country
        _state.update { it.copy(country = country) }
    }

    fun logIn() {
        val s = _state.value
        if (s.loginLoading) return
        _state.update { it.copy(loginLoading = true, loginError = null) }
        viewModelScope.launch {
            val result = auth.logIn(s.email, s.password)
            _state.update {
                it.copy(
                    loginLoading = false,
                    loginError = result.exceptionOrNull()?.let { e -> e.message ?: LOGIN_FAILED },
                )
            }
            if (result.isSuccess) _events.send(AuthEvent.LoggedIn)
        }
    }

    fun signInWith(provider: SocialProvider) {
        if (_state.value.socialLoading != null) return
        _state.update { it.copy(socialLoading = provider, loginError = null) }
        viewModelScope.launch {
            val result = auth.signInWithProvider(provider)
            _state.update { it.copy(socialLoading = null, loginError = result.exceptionOrNull()?.message) }
            if (result.isSuccess) _events.send(AuthEvent.SocialSignedIn)
        }
    }

    companion object {
        const val LOGIN_FAILED = "Check your email and password and try again."

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val container = appContainer()
                AuthViewModel(container.auth, container.session)
            }
        }
    }
}
```

- [ ] **Step 3b: Implement `AuthCommon.kt`**

```kotlin
package com.example.kirvana.feature.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.kirvana.ui.components.LinkButton
import com.example.kirvana.ui.theme.Dimens
import com.example.kirvana.ui.theme.KColors

/** Root modifier for every auth screen: screen background, status bar inset, and moves up with the keyboard. */
internal fun Modifier.authScreen(): Modifier =
    this.fillMaxSize().background(KColors.ScreenBackground).statusBarsPadding().imePadding()

/** A 4dp indeterminate bar under the top bar while a mock request runs. It reserves its space so the layout doesn't jump. */
@Composable
internal fun AuthProgress(visible: Boolean) {
    if (visible) {
        LinearProgressIndicator(
            modifier = Modifier.fillMaxWidth(),
            color = KColors.Primary,
            trackColor = KColors.PrimaryContainer,
        )
    } else {
        Spacer(Modifier.height(4.dp))
    }
}

/** "Didn't get it? Resend code"–style row. Wraps at 200% text, and the prompt is centred in a 48dp line box. */
@Composable
internal fun PromptRow(
    prompt: String,
    modifier: Modifier = Modifier,
    centered: Boolean = false,
    trailing: @Composable () -> Unit,
) {
    FlowRow(
        modifier = modifier,
        horizontalArrangement = if (centered) {
            Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally)
        } else {
            Arrangement.spacedBy(4.dp)
        },
    ) {
        Text(
            text = prompt,
            modifier = Modifier
                .heightIn(min = Dimens.MinTouch)
                .wrapContentHeight(Alignment.CenterVertically),
            style = MaterialTheme.typography.bodyMedium,
            color = KColors.OnSurfaceVariant,
        )
        trailing()
    }
}

/** Bottom footer such as "Already have an account? Log in". */
@Composable
internal fun FooterPrompt(prompt: String, action: String, onAction: () -> Unit, modifier: Modifier = Modifier) {
    PromptRow(
        prompt = prompt,
        centered = true,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = Dimens.ScreenMargin, vertical = 16.dp)
            .navigationBarsPadding(),
    ) {
        LinkButton(text = action, onClick = onAction)
    }
}
```

- [ ] **Step 3c: Implement `CreateAccountScreen.kt` (S-04)**

```kotlin
package com.example.kirvana.feature.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Mail
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kirvana.data.auth.SocialProvider
import com.example.kirvana.ui.components.AppleButton
import com.example.kirvana.ui.components.GoogleButton
import com.example.kirvana.ui.components.KTopBar
import com.example.kirvana.ui.components.ScreenTitle
import com.example.kirvana.ui.components.SecondaryButton
import com.example.kirvana.ui.theme.Dimens
import com.example.kirvana.ui.theme.KColors
import com.example.kirvana.ui.theme.KirvanaTheme

@Composable
fun CreateAccountScreen(
    socialLoading: SocialProvider?,
    onBack: () -> Unit,
    onGoogle: () -> Unit,
    onApple: () -> Unit,
    onEmail: () -> Unit,
    onPhone: () -> Unit,
    onLogIn: () -> Unit,
    onTerms: () -> Unit,
    onPrivacy: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.authScreen()) {
        KTopBar(onBack = onBack)
        AuthProgress(visible = socialLoading != null)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Dimens.ScreenMargin),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ScreenTitle("Create your account")
                Text(
                    text = "Choose how you'd like to sign up. You can add another way later.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = KColors.OnSurfaceVariant,
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                GoogleButton(onClick = onGoogle, modifier = Modifier.fillMaxWidth())
                AppleButton(onClick = onApple, modifier = Modifier.fillMaxWidth())
                SecondaryButton(
                    text = "Continue with email",
                    onClick = onEmail,
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = Icons.Rounded.Mail,
                )
                SecondaryButton(
                    text = "Continue with phone",
                    onClick = onPhone,
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = Icons.Rounded.Smartphone,
                )
            }
            TermsText(onTerms = onTerms, onPrivacy = onPrivacy)
            Spacer(Modifier.height(8.dp))
        }
        FooterPrompt(prompt = "Already have an account?", action = "Log in", onAction = onLogIn)
    }
}

@Composable
private fun TermsText(onTerms: () -> Unit, onPrivacy: () -> Unit) {
    val linkStyles = TextLinkStyles(
        style = SpanStyle(
            color = KColors.Primary,
            fontWeight = FontWeight.Medium,
            textDecoration = TextDecoration.Underline,
        ),
    )
    val text = buildAnnotatedString {
        append("By continuing, you agree to our ")
        withLink(LinkAnnotation.Clickable(tag = "terms", styles = linkStyles) { onTerms() }) {
            append("Terms of Service")
        }
        append(" and ")
        withLink(LinkAnnotation.Clickable(tag = "privacy", styles = linkStyles) { onPrivacy() }) {
            append("Privacy Policy")
        }
        append(". We never sell your health information.")
    }
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall.copy(lineHeight = 22.sp),
        color = KColors.OnSurfaceVariant,
    )
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun CreateAccountPreview() {
    KirvanaTheme {
        CreateAccountScreen(
            socialLoading = null,
            onBack = {}, onGoogle = {}, onApple = {}, onEmail = {}, onPhone = {},
            onLogIn = {}, onTerms = {}, onPrivacy = {},
        )
    }
}
```

- [ ] **Step 3d: Implement `LoginScreen.kt` (S-05)**

```kotlin
package com.example.kirvana.feature.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.kirvana.ui.components.AlertKind
import com.example.kirvana.ui.components.AppleButton
import com.example.kirvana.ui.components.GoogleButton
import com.example.kirvana.ui.components.InlineAlert
import com.example.kirvana.ui.components.KTextField
import com.example.kirvana.ui.components.KTopBar
import com.example.kirvana.ui.components.LinkButton
import com.example.kirvana.ui.components.PrimaryButton
import com.example.kirvana.ui.components.ScreenTitle
import com.example.kirvana.ui.theme.Dimens
import com.example.kirvana.ui.theme.KColors
import com.example.kirvana.ui.theme.KShapes
import com.example.kirvana.ui.theme.KirvanaTheme

@Composable
fun LoginScreen(
    state: AuthUiState,
    onBack: () -> Unit,
    onEmailChange: (String) -> Unit,
    onEmailBlur: () -> Unit,
    onPasswordChange: (String) -> Unit,
    onForgotPassword: () -> Unit,
    onLogIn: () -> Unit,
    onGoogle: () -> Unit,
    onApple: () -> Unit,
    onPhone: () -> Unit,
    onCreateAccount: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.authScreen()) {
        KTopBar(onBack = onBack)
        AuthProgress(visible = state.loginLoading || state.socialLoading != null)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Dimens.ScreenMargin),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            ScreenTitle("Welcome back", Modifier.padding(bottom = 4.dp))
            KTextField(
                value = state.email,
                onValueChange = onEmailChange,
                label = "Email",
                status = state.emailStatus,
                errorMessage = state.emailErrorMessage,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                onFocusLost = onEmailBlur,
            )
            // "Forgot password?" sits directly under the field it relates to.
            Column(Modifier.fillMaxWidth()) {
                KTextField(
                    value = state.password,
                    onValueChange = onPasswordChange,
                    label = "Password",
                    isPassword = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                )
                LinkButton(
                    text = "Forgot password?",
                    onClick = onForgotPassword,
                    modifier = Modifier.align(Alignment.End),
                )
            }
            state.loginError?.let { InlineAlert(kind = AlertKind.Error, text = it, liveRegion = true) }
            PrimaryButton(text = "Log in", onClick = onLogIn, modifier = Modifier.fillMaxWidth())
            OrDivider(text = "or log in with", modifier = Modifier.padding(top = 4.dp))
            SocialGrid(onGoogle = onGoogle, onApple = onApple, onPhone = onPhone)
        }
        FooterPrompt(
            prompt = "New to KIRVANA?",
            action = "Create account",
            onAction = onCreateAccount,
            modifier = Modifier.padding(top = 8.dp),
        )
    }
}

@Composable
private fun OrDivider(text: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        HorizontalDivider(Modifier.weight(1f), color = KColors.OutlineVariant)
        Text(text, style = MaterialTheme.typography.bodySmall, color = KColors.OnSurfaceVariant)
        HorizontalDivider(Modifier.weight(1f), color = KColors.OutlineVariant)
    }
}

/** 3-across grid with an 8dp gap. At font scale ≥ 1.5 it falls back to 1 column. */
@Composable
private fun SocialGrid(onGoogle: () -> Unit, onApple: () -> Unit, onPhone: () -> Unit) {
    val stacked = LocalDensity.current.fontScale >= 1.5f
    // Short visible labels need full TalkBack labels.
    fun Modifier.a11y(label: String, action: () -> Unit) = clearAndSetSemantics {
        contentDescription = label
        role = Role.Button
        onClick { action(); true }
    }
    if (stacked) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            GoogleButton(onGoogle, Modifier.fillMaxWidth().a11y("Log in with Google", onGoogle), label = "Google")
            AppleButton(onApple, Modifier.fillMaxWidth().a11y("Log in with Apple", onApple), label = "Apple")
            CompactPhoneButton(onPhone, Modifier.fillMaxWidth().a11y("Log in with phone", onPhone))
        }
    } else {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            GoogleButton(onGoogle, Modifier.weight(1f).a11y("Log in with Google", onGoogle), label = "Google")
            AppleButton(onApple, Modifier.weight(1f).a11y("Log in with Apple", onApple), label = "Apple")
            CompactPhoneButton(onPhone, Modifier.weight(1f).a11y("Log in with phone", onPhone))
        }
    }
}

/** Compact secondary pill for the S-05 grid: 56dp, 1dp field border, 20dp primary `smartphone` icon + 14sp/500 "Phone". */
@Composable
private fun CompactPhoneButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .heightIn(min = Dimens.SecondaryButtonHeight)
            .clip(KShapes.Pill)
            .background(KColors.Surface)
            .border(1.dp, KColors.FieldBorder, KShapes.Pill)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Rounded.Smartphone, contentDescription = null, tint = KColors.Primary, modifier = Modifier.size(20.dp))
        Text("Phone", style = MaterialTheme.typography.labelMedium, color = KColors.Ink)
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun LoginPreview() {
    KirvanaTheme {
        LoginScreen(
            state = AuthUiState(email = "margaret.ellis@gmail.com", password = "Sunrise#"),
            onBack = {}, onEmailChange = {}, onEmailBlur = {}, onPasswordChange = {}, onForgotPassword = {},
            onLogIn = {}, onGoogle = {}, onApple = {}, onPhone = {}, onCreateAccount = {},
        )
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800, fontScale = 2f)
@Composable
private fun LoginLargeTextPreview() {
    KirvanaTheme {
        LoginScreen(
            state = AuthUiState(loginError = AuthViewModel.LOGIN_FAILED),
            onBack = {}, onEmailChange = {}, onEmailBlur = {}, onPasswordChange = {}, onForgotPassword = {},
            onLogIn = {}, onGoogle = {}, onApple = {}, onPhone = {}, onCreateAccount = {},
        )
    }
}
```

- [ ] **Step 3e: Replace `AuthGraph.kt`.** This version wires S-04 and S-05 for real. The other auth routes stay as `StubScreen` until their tasks replace them.

```kotlin
package com.example.kirvana.feature.auth

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalUriHandler
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.navArgument
import com.example.kirvana.data.auth.OtpChannel
import com.example.kirvana.data.auth.SocialProvider
import com.example.kirvana.navigation.MainTab
import com.example.kirvana.navigation.Routes
import com.example.kirvana.navigation.StubScreen
import com.example.kirvana.navigation.enterMain
import com.example.kirvana.navigation.finishAuth

private const val TERMS_URL = "https://kirvana.example/terms"
private const val PRIVACY_URL = "https://kirvana.example/privacy"

fun NavGraphBuilder.authGraph(nav: NavHostController) {
    navigation(route = Routes.AUTH_GRAPH, startDestination = Routes.CREATE_ACCOUNT) {

        composable(Routes.CREATE_ACCOUNT) { entry ->
            val vm = authViewModel(nav, entry)
            val state by vm.state.collectAsStateWithLifecycle()
            AuthEventsEffect(vm, nav)
            val uriHandler = LocalUriHandler.current
            CreateAccountScreen(
                socialLoading = state.socialLoading,
                onBack = { nav.popBackStack() },
                onGoogle = { vm.signInWith(SocialProvider.GOOGLE) },
                onApple = { vm.signInWith(SocialProvider.APPLE) },
                onEmail = { nav.navigate(Routes.EMAIL_SIGNUP) },
                onPhone = { nav.navigate(Routes.PHONE) },
                onLogIn = { nav.navigate(Routes.LOGIN) { launchSingleTop = true } },
                onTerms = { uriHandler.openUri(TERMS_URL) },
                onPrivacy = { uriHandler.openUri(PRIVACY_URL) },
            )
        }

        composable(Routes.LOGIN) { entry ->
            val vm = authViewModel(nav, entry)
            val state by vm.state.collectAsStateWithLifecycle()
            AuthEventsEffect(vm, nav)
            LoginScreen(
                state = state,
                onBack = { nav.popBackStack() },
                onEmailChange = vm::onEmailChange,
                onEmailBlur = vm::onEmailBlur,
                onPasswordChange = vm::onPasswordChange,
                onForgotPassword = { nav.navigate(Routes.forgotPassword(state.email)) },
                onLogIn = vm::logIn,
                onGoogle = { vm.signInWith(SocialProvider.GOOGLE) },
                onApple = { vm.signInWith(SocialProvider.APPLE) },
                onPhone = { nav.navigate(Routes.PHONE) },
                onCreateAccount = {
                    nav.navigate(Routes.CREATE_ACCOUNT) { popUpTo(Routes.LOGIN) { inclusive = true } }
                },
            )
        }

        composable(Routes.EMAIL_SIGNUP) {
            StubScreen("S-06 Email sign-up", "Create account" to { nav.navigate(Routes.otp(OtpChannel.EMAIL)) })
        }
        composable(Routes.PHONE) {
            StubScreen("S-07 Phone", "Send code" to { nav.navigate(Routes.otp(OtpChannel.SMS)) })
        }
        composable(Routes.OTP, arguments = listOf(navArgument("channel") { type = NavType.StringType })) {
            StubScreen("S-08 OTP", "Continue" to { nav.finishAuth() })
        }
        composable(
            Routes.FORGOT_PASSWORD,
            arguments = listOf(navArgument("email") { type = NavType.StringType; defaultValue = "" }),
        ) { entry ->
            val email = entry.arguments?.getString("email").orEmpty()
            StubScreen("S-09a Forgot password", "Send reset link" to { nav.navigate(Routes.checkEmail(email)) })
        }
        composable(Routes.CHECK_EMAIL, arguments = listOf(navArgument("email") { type = NavType.StringType })) {
            StubScreen("S-09b Check email", "Back to log in" to { nav.popBackStack(Routes.LOGIN, false) })
        }
    }
}

/** Graph-scoped AuthViewModel: one instance is shared by every destination inside `auth`. */
@Composable
private fun authViewModel(nav: NavHostController, entry: NavBackStackEntry): AuthViewModel {
    val parentEntry = remember(entry) { nav.getBackStackEntry(Routes.AUTH_GRAPH) }
    return viewModel(parentEntry, factory = AuthViewModel.Factory)
}

/** Collects one-shot navigation events while this destination is on screen. */
@Composable
private fun AuthEventsEffect(vm: AuthViewModel, nav: NavHostController) {
    LaunchedEffect(vm) {
        vm.events.collect { event ->
            when (event) {
                AuthEvent.LoggedIn -> nav.enterMain(MainTab.HOME)
                AuthEvent.SocialSignedIn -> nav.finishAuth()
                AuthEvent.EmailCodeSent -> nav.navigate(Routes.otp(OtpChannel.EMAIL))
                AuthEvent.SmsCodeSent -> nav.navigate(Routes.otp(OtpChannel.SMS))
            }
        }
    }
}
```

- [ ] **Step 4: Run tests to verify they pass**

Run: `./gradlew :app:testDebugUnitTest --tests "com.example.kirvana.feature.auth.AuthViewModelTest"`
Expected: PASS (15 tests).
Run: `./gradlew :app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.example.kirvana.feature.auth.LoginScreenTest`
Expected: PASS (2 tests).

- [ ] **Step 5: Manual check**
- Compare the `CreateAccountPreview` and `LoginPreview` previews with the frames `S-04 Create account` and `S-05 Log in` in `KIRVANA v2 Blue.dc.html`. Check:
  - 24dp margins, 24dp group gap on S-04, 16dp on S-05
  - 12dp gap between buttons on S-04
  - "Forgot password?" right-aligned directly under the password field
  - the 3-across grid with an 8dp gap
- Check `LoginLargeTextPreview` (fontScale 2): the social grid is a single column, the footer wraps, and nothing is clipped.
- Emulator flow: Welcome → "Log in". Type `margaret.ellis@gmail`, then tap Password. The error appears only now, not while typing. Fix it to `.com` and the error disappears while you type. Log in with any password → Home with the bottom nav. From S-04, tap Google → about 0.6s progress bar → Profile stub.
- TalkBack:
  - The social grid reads "Log in with Google, button", and the same for Apple and phone.
  - A failed log in announces "Check your email and password and try again.".

- [ ] **Step 6: Commit**
```bash
git add app/src/main/java/com/example/kirvana/feature/auth app/src/test/java/com/example/kirvana/feature/auth/AuthViewModelTest.kt app/src/androidTest/java/com/example/kirvana/feature/auth/LoginScreenTest.kt
git commit -m "feat(auth): add AuthViewModel, create account and log in screens"
```

---

### Task 11: Email sign-up

**Screens:** S-06a, S-06b, S-06c

**Files:**
- Create: `app/src/main/java/com/example/kirvana/feature/auth/EmailSignUpCopy.kt`
- Create: `app/src/main/java/com/example/kirvana/feature/auth/EmailSignUpScreen.kt`
- Modify: `app/src/main/java/com/example/kirvana/feature/auth/AuthViewModel.kt` (add `createAccount()`)
- Modify: `app/src/main/java/com/example/kirvana/feature/auth/AuthGraph.kt` (replace the `EMAIL_SIGNUP` stub)
- Test: `app/src/test/java/com/example/kirvana/feature/auth/EmailSignUpTest.kt`
- Test: `app/src/androidTest/java/com/example/kirvana/feature/auth/EmailSignUpScreenTest.kt`

**Interfaces:**
- Consumes:
  - `AuthUiState`, `AuthViewModel`, `AuthEvent.EmailCodeSent`, `authScreen()` (Task 10)
  - `AuthRepository.startEmailSignUp`, `AuthRepository.sendCode(OtpChannel.EMAIL, email)`
  - `PasswordRulesChecklist`, `KTextField`, `BottomActionBar`, `PrimaryButton`, `KTopBar`
- Produces:
  ```kotlin
  fun disabledReason(emailError: EmailError?, met: Set<PasswordRule>): String?
  val AuthUiState.createAccountDisabledReason: String?
  fun AuthViewModel.createAccount()   // member function
  @Composable fun EmailSignUpScreen(state: AuthUiState, onBack: () -> Unit, onEmailChange: (String) -> Unit, onEmailBlur: () -> Unit,
      onPasswordChange: (String) -> Unit, onCreateAccount: () -> Unit, modifier: Modifier = Modifier)
  ```

**Acceptance (from spec):**
- The top bar has a back button and the title "Sign up with email". Below it: Email field (placeholder "name@example.com"), Password field (placeholder "Create a password", with show/hide toggle whose icon and TalkBack label flip), then `PasswordRulesChecklist`. The gap is 20dp and the top padding is 8.
- S-06a: "Create account" is disabled, with "Enter your email and a password that meets all 4 needs.".
- S-06b: the email is validated **on blur**. The message is "This email is missing its ending. Try margaret.ellis@gmail.com", and the disabled reason is "Fix your email and finish the 2 password needs left.".
- S-06c: all 4 rules are met ("All 4 needs met") and the email is valid (check_circle). The button is enabled. Create account → `startEmailSignUp` then `sendCode(EMAIL)` → `otp(EMAIL)`.
- The disabled reason is derived by `disabledReason(emailError, met)`. An email the user has not yet left is described as "Enter your email…", never as "Fix your email…". This way an error is never implied before blur.

- [ ] **Step 1: Write the failing test**

`app/src/test/java/com/example/kirvana/feature/auth/EmailSignUpTest.kt`
```kotlin
package com.example.kirvana.feature.auth

import com.example.kirvana.data.auth.MockAuthRepository
import com.example.kirvana.data.session.SessionStore
import com.example.kirvana.domain.validation.EmailError
import com.example.kirvana.domain.validation.EmailValidator
import com.example.kirvana.domain.validation.PasswordRule
import com.example.kirvana.testutil.FakeClock
import com.example.kirvana.testutil.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class EmailSignUpTest {

    @get:Rule val mainRule = MainDispatcherRule()

    private val none = emptySet<PasswordRule>()
    private val two = setOf(PasswordRule.CAPITAL, PasswordRule.NUMBER)
    private val three = setOf(PasswordRule.CAPITAL, PasswordRule.NUMBER, PasswordRule.SYMBOL)
    private val all = PasswordRule.entries.toSet()
    private val wrongEmail: EmailError = EmailValidator.validate("margaret.ellis@gmail")!!

    // ---- disabledReason (pure) -------------------------------------------

    @Test fun `empty form`() =
        assertEquals("Enter your email and a password that meets all 4 needs.", disabledReason(EmailError.Empty, none))

    @Test fun `S-06b wrong email and 2 needs left`() =
        assertEquals("Fix your email and finish the 2 password needs left.", disabledReason(wrongEmail, two))

    @Test fun `wrong email and 1 need left is singular`() =
        assertEquals("Fix your email and finish the 1 password need left.", disabledReason(wrongEmail, three))

    @Test fun `wrong email and nothing met`() =
        assertEquals("Fix your email and finish the 4 password needs left.", disabledReason(wrongEmail, none))

    @Test fun `wrong email only`() = assertEquals("Fix your email.", disabledReason(wrongEmail, all))

    @Test fun `empty email and partial password`() =
        assertEquals("Enter your email and finish the 2 password needs left.", disabledReason(EmailError.Empty, two))

    @Test fun `empty email only`() = assertEquals("Enter your email.", disabledReason(EmailError.Empty, all))

    @Test fun `valid email and no password`() =
        assertEquals("Enter a password that meets all 4 needs.", disabledReason(null, none))

    @Test fun `valid email and 2 needs left`() =
        assertEquals("Finish the 2 password needs left.", disabledReason(null, two))

    @Test fun `valid email and 1 need left`() =
        assertEquals("Finish the 1 password need left.", disabledReason(null, three))

    @Test fun `everything valid`() = assertNull(disabledReason(null, all))

    // ---- state extension: never imply an error before blur ---------------

    @Test fun `untouched invalid email reads as enter your email`() {
        val s = AuthUiState(email = "margaret.ellis@gmail", passwordRules = two, emailTouched = false)
        assertEquals("Enter your email and finish the 2 password needs left.", s.createAccountDisabledReason)
    }

    @Test fun `touched invalid email reads as fix your email`() {
        val s = AuthUiState(email = "margaret.ellis@gmail", passwordRules = two, emailTouched = true, emailError = wrongEmail)
        assertEquals("Fix your email and finish the 2 password needs left.", s.createAccountDisabledReason)
    }

    @Test fun `valid form has no reason`() {
        val s = AuthUiState(email = "margaret.ellis@gmail.com", passwordRules = all, emailTouched = true)
        assertNull(s.createAccountDisabledReason)
    }

    // ---- createAccount ----------------------------------------------------

    @Test fun `createAccount sends the email code and emits EmailCodeSent`() = runTest {
        val vm = AuthViewModel(MockAuthRepository(FakeClock()), SessionStore())
        val events = mutableListOf<AuthEvent>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.events.toList(events) }
        vm.onEmailChange("margaret.ellis@gmail.com")
        vm.onPasswordChange("Sunrise#2026")
        vm.createAccount()
        assertTrue(vm.state.value.signUpLoading)
        advanceUntilIdle()
        assertEquals(listOf<AuthEvent>(AuthEvent.EmailCodeSent), events)
        assertEquals(false, vm.state.value.signUpLoading)
    }

    @Test fun `createAccount does nothing while the form is invalid`() = runTest {
        val vm = AuthViewModel(MockAuthRepository(FakeClock()), SessionStore())
        val events = mutableListOf<AuthEvent>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.events.toList(events) }
        vm.onEmailChange("margaret.ellis@gmail.com")
        vm.onPasswordChange("Sunrise2026")
        vm.createAccount()
        advanceUntilIdle()
        assertTrue(events.isEmpty())
    }
}
```

`app/src/androidTest/java/com/example/kirvana/feature/auth/EmailSignUpScreenTest.kt`
```kotlin
package com.example.kirvana.feature.auth

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.example.kirvana.core.SystemClock
import com.example.kirvana.data.auth.MockAuthRepository
import com.example.kirvana.data.session.SessionStore
import com.example.kirvana.ui.theme.KirvanaTheme
import org.junit.Rule
import org.junit.Test

class EmailSignUpScreenTest {

    @get:Rule val rule = createComposeRule()

    private val missingEnding = "This email is missing its ending. Try margaret.ellis@gmail.com"

    private fun launch(): AuthViewModel {
        val vm = AuthViewModel(MockAuthRepository(SystemClock, latencyMs = 0), SessionStore())
        rule.setContent {
            KirvanaTheme {
                val state by vm.state.collectAsState()
                EmailSignUpScreen(
                    state = state,
                    onBack = {},
                    onEmailChange = vm::onEmailChange,
                    onEmailBlur = vm::onEmailBlur,
                    onPasswordChange = vm::onPasswordChange,
                    onCreateAccount = vm::createAccount,
                )
            }
        }
        return vm
    }

    @Test
    fun emptyFormIsDisabledWithReason() {
        launch()
        rule.onNodeWithText("Enter your email and a password that meets all 4 needs.").assertIsDisplayed()
        rule.onNodeWithText("Create account").assertIsNotEnabled()
        rule.onNodeWithText("Your password needs").assertIsDisplayed()
    }

    @Test
    fun blurTriggersEmailErrorNotKeystroke() {
        launch()
        val fields = rule.onAllNodes(hasSetTextAction())
        fields[0].performClick()
        fields[0].performTextInput("margaret.ellis@gmail")
        rule.waitForIdle()
        // Typed but still focused → no error yet.
        rule.onAllNodesWithText(missingEnding).assertCountEquals(0)
        // Move focus to Password → email blurs → error appears.
        fields[1].performClick()
        rule.waitForIdle()
        rule.onAllNodesWithText(missingEnding).onFirst().assertIsDisplayed()
        rule.onNodeWithText("Fix your email and finish the 4 password needs left.").assertIsDisplayed()
    }

    @Test
    fun validFormEnablesCreateAccount() {
        launch()
        val fields = rule.onAllNodes(hasSetTextAction())
        fields[0].performClick()
        fields[0].performTextInput("margaret.ellis@gmail.com")
        fields[1].performClick()
        fields[1].performTextInput("Sunrise#2026")
        rule.onNodeWithText("All 4 needs met").assertIsDisplayed()
        rule.onNodeWithText("Create account").assertIsEnabled()
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `./gradlew :app:testDebugUnitTest --tests "com.example.kirvana.feature.auth.EmailSignUpTest"`
Expected: FAIL at compile time with `Unresolved reference: disabledReason`, `createAccountDisabledReason`, `createAccount`.

- [ ] **Step 3a: Implement `EmailSignUpCopy.kt`**

```kotlin
package com.example.kirvana.feature.auth

import com.example.kirvana.domain.validation.EmailError
import com.example.kirvana.domain.validation.EmailValidator
import com.example.kirvana.domain.validation.PasswordRule

/**
 * Explains why "Create account" is disabled on S-06. Returns null when the form is valid.
 *
 * @param emailError null = valid, [EmailError.Empty] = nothing typed (or not yet left the field), anything else = wrong email.
 * @param met password rules met so far.
 */
fun disabledReason(emailError: EmailError?, met: Set<PasswordRule>): String? {
    val total = PasswordRule.entries.size
    val left = total - met.size
    val needs = if (left == 1) "need" else "needs"
    return when {
        emailError == null && left == 0 -> null
        emailError == null && met.isEmpty() -> "Enter a password that meets all $total needs."
        emailError == null -> "Finish the $left password $needs left."
        emailError is EmailError.Empty && met.isEmpty() -> "Enter your email and a password that meets all $total needs."
        emailError is EmailError.Empty && left == 0 -> "Enter your email."
        emailError is EmailError.Empty -> "Enter your email and finish the $left password $needs left."
        left == 0 -> "Fix your email."
        else -> "Fix your email and finish the $left password $needs left."
    }
}

/**
 * The reason shown under "Create account". If the email is invalid but the user hasn't left the field yet,
 * it counts as Empty ("Enter your email…"). That way the copy never hints at an error before blur.
 */
val AuthUiState.createAccountDisabledReason: String?
    get() {
        if (canCreateAccount) return null
        val raw = EmailValidator.validate(email)
        val forReason = when {
            raw == null -> null
            raw is EmailError.Empty || !emailTouched -> EmailError.Empty
            else -> raw
        }
        return disabledReason(forReason, passwordRules)
    }
```

- [ ] **Step 3b: Add `createAccount()` to `AuthViewModel`.** Put it inside the class, after `onCountrySelected`, and add `import com.example.kirvana.data.auth.OtpChannel`.

```kotlin
    fun createAccount() {
        val s = _state.value
        if (!s.canCreateAccount || s.signUpLoading) return
        _state.update { it.copy(signUpLoading = true) }
        viewModelScope.launch {
            val result = auth.startEmailSignUp(s.email, s.password)
                .mapCatching { auth.sendCode(OtpChannel.EMAIL, s.email).getOrThrow() }
            _state.update { it.copy(signUpLoading = false) }
            if (result.isSuccess) _events.send(AuthEvent.EmailCodeSent)
        }
    }
```

- [ ] **Step 3c: Implement `EmailSignUpScreen.kt`**

```kotlin
package com.example.kirvana.feature.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.kirvana.domain.validation.EmailValidator
import com.example.kirvana.domain.validation.PasswordRule
import com.example.kirvana.domain.validation.PasswordRules
import com.example.kirvana.ui.components.BottomActionBar
import com.example.kirvana.ui.components.KTextField
import com.example.kirvana.ui.components.KTopBar
import com.example.kirvana.ui.components.PasswordRulesChecklist
import com.example.kirvana.ui.components.PrimaryButton
import com.example.kirvana.ui.theme.Dimens
import com.example.kirvana.ui.theme.KirvanaTheme

@Composable
fun EmailSignUpScreen(
    state: AuthUiState,
    onBack: () -> Unit,
    onEmailChange: (String) -> Unit,
    onEmailBlur: () -> Unit,
    onPasswordChange: (String) -> Unit,
    onCreateAccount: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.authScreen()) {
        KTopBar(onBack = onBack, title = "Sign up with email")
        AuthProgress(visible = state.signUpLoading)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(start = Dimens.ScreenMargin, end = Dimens.ScreenMargin, top = 8.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            KTextField(
                value = state.email,
                onValueChange = onEmailChange,
                label = "Email",
                placeholder = "name@example.com",
                status = state.emailStatus,
                errorMessage = state.emailErrorMessage,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                onFocusLost = onEmailBlur,
            )
            KTextField(
                value = state.password,
                onValueChange = onPasswordChange,
                label = "Password",
                placeholder = "Create a password",
                isPassword = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
            )
            PasswordRulesChecklist(met = state.passwordRules)
        }
        BottomActionBar {
            PrimaryButton(
                text = "Create account",
                onClick = onCreateAccount,
                modifier = Modifier.fillMaxWidth(),
                enabled = state.canCreateAccount,
                disabledReason = state.createAccountDisabledReason,
            )
        }
    }
}

@Preview(name = "S-06a Empty", showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun EmailEmptyPreview() {
    KirvanaTheme { EmailSignUpScreen(AuthUiState(), {}, {}, {}, {}, {}) }
}

@Preview(name = "S-06b Error", showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun EmailErrorPreview() {
    val email = "margaret.ellis@gmail"
    KirvanaTheme {
        EmailSignUpScreen(
            AuthUiState(
                email = email,
                password = "Sunris2",
                emailTouched = true,
                emailError = EmailValidator.validate(email),
                passwordRules = setOf(PasswordRule.CAPITAL, PasswordRule.NUMBER),
            ),
            {}, {}, {}, {}, {},
        )
    }
}

@Preview(name = "S-06c Valid", showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun EmailValidPreview() {
    KirvanaTheme {
        EmailSignUpScreen(
            AuthUiState(
                email = "margaret.ellis@gmail.com",
                password = "Sunrise#2026",
                emailTouched = true,
                passwordRules = PasswordRules.evaluate("Sunrise#2026"),
            ),
            {}, {}, {}, {}, {},
        )
    }
}
```

- [ ] **Step 3d: In `AuthGraph.kt`, replace the `composable(Routes.EMAIL_SIGNUP) { StubScreen(...) }` block with:**

```kotlin
        composable(Routes.EMAIL_SIGNUP) { entry ->
            val vm = authViewModel(nav, entry)
            val state by vm.state.collectAsStateWithLifecycle()
            AuthEventsEffect(vm, nav)          // EmailCodeSent → otp(EMAIL)
            EmailSignUpScreen(
                state = state,
                onBack = { nav.popBackStack() },
                onEmailChange = vm::onEmailChange,
                onEmailBlur = vm::onEmailBlur,
                onPasswordChange = vm::onPasswordChange,
                onCreateAccount = vm::createAccount,
            )
        }
```

- [ ] **Step 4: Run tests to verify they pass**

Run: `./gradlew :app:testDebugUnitTest --tests "com.example.kirvana.feature.auth.EmailSignUpTest"`
Expected: PASS (16 tests).
Run: `./gradlew :app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.example.kirvana.feature.auth.EmailSignUpScreenTest`
Expected: PASS (3 tests).

- [ ] **Step 5: Manual check**
- Compare the three previews with frames `S-06a Email empty`, `S-06b Email error` and `S-06c Email valid`:
  - the disabled pill is grey with the info line below it
  - the error state has a red 2dp border, an error icon and the message row
  - met rules show check_circle, green and a bolder weight
- Emulator: type `Sunris2` and watch the header change from "Your password needs · 2 of 4 done" to "All 4 needs met" as you finish it. Tap the eye icon: the text is revealed and the TalkBack label flips between "Show password" and "Hide password".
- TalkBack: when a rule is met it announces e.g. "One number, done" (this comes from the checklist component). The disabled button is followed by its reason.
- At 200% font scale, the content scrolls and the bottom bar stays pinned above the keyboard (`imePadding`).

- [ ] **Step 6: Commit**
```bash
git add app/src/main/java/com/example/kirvana/feature/auth app/src/test/java/com/example/kirvana/feature/auth/EmailSignUpTest.kt app/src/androidTest/java/com/example/kirvana/feature/auth/EmailSignUpScreenTest.kt
git commit -m "feat(auth): add email sign-up with blur validation and dynamic disabled reason"
```

---

### Task 12: Phone number and country picker

**Screens:** S-07a, S-07b

**Files:**
- Create: `app/src/main/java/com/example/kirvana/feature/auth/PhoneFormatting.kt` (VisualTransformation + OffsetMapping, `smsDestination`, `phoneDisabledReason`, `filterCountries`)
- Create: `app/src/main/java/com/example/kirvana/feature/auth/CountryPickerSheet.kt`
- Create: `app/src/main/java/com/example/kirvana/feature/auth/PhoneScreen.kt`
- Modify: `app/src/main/java/com/example/kirvana/feature/auth/AuthViewModel.kt` (add `sendSmsCode()`)
- Modify: `app/src/main/java/com/example/kirvana/feature/auth/AuthGraph.kt` (replace the `PHONE` stub)
- Test: `app/src/test/java/com/example/kirvana/feature/auth/PhoneFormattingTest.kt`
- Test: `app/src/androidTest/java/com/example/kirvana/feature/auth/PhoneScreenTest.kt`

**Interfaces:**
- Consumes:
  - `PhoneFormatter.formatUs/isComplete`, `Country`, `Country.short`, `Countries.all`
  - `AuthViewModel.onPhoneChange/onCountrySelected`, `AuthUiState.canSendCode/smsLoading`, `AuthEvent.SmsCodeSent` (Task 10)
  - `AuthRepository.sendCode(OtpChannel.SMS, …)`
  - `KIconAction`, `KTopBar`, `ScreenTitle`, `BottomActionBar`, `PrimaryButton`
- Produces (Task 13 uses `smsDestination`):
  ```kotlin
  internal object UsPhoneVisualTransformation : VisualTransformation
  internal class PhoneOffsetMapping(digitCount: Int, formatted: String) : OffsetMapping
  fun smsDestination(country: Country, digits: String): String       // "(555) 012-3456" for +1, "+52 (555) 012-3456" otherwise
  fun phoneDisabledReason(digits: String): String?
  val AuthUiState.sendCodeDisabledReason: String?
  fun filterCountries(query: String, all: List<Country> = Countries.all): List<Country>
  fun AuthViewModel.sendSmsCode()   // member
  @Composable fun PhoneScreen(state: AuthUiState, pickerOpen: Boolean, countryQuery: String, onBack: () -> Unit, onPhoneChange: (String) -> Unit,
      onOpenCountryPicker: () -> Unit, onCountryQueryChange: (String) -> Unit, onCountrySelected: (Country) -> Unit,
      onDismissCountryPicker: () -> Unit, onSendCode: () -> Unit, modifier: Modifier = Modifier)
  @Composable internal fun CountryPickerSheet(selected: Country, query: String, onQueryChange: (String) -> Unit, onSelect: (Country) -> Unit, onDismiss: () -> Unit)
  ```

**Acceptance (from spec):**
- S-07a has the title "What's your phone number?" and the label "Mobile number" (primary colour while focused).
- The country selector is **text** "US +1" plus `arrow_drop_down` in a 104dp-wide, 56dp-high box. TalkBack reads "Country: United States, plus 1".
- The number field is 18sp, auto-formats as you type "(555) 012-3456", and opens the phone keypad (`KeyboardType.Phone`). The ViewModel stores digits only. Formatting is display-only through a `VisualTransformation` with a correct `OffsetMapping`.
- "Why we ask" block: white, radius 24, padding 16, a primary `help` icon, the title "Why we ask", and the body "We'll text you a code to confirm it's you, and send visit reminders. We never share your number or use it for ads.".
- "Send code" stays disabled until there are 10 digits, and always shows a reason. Send → `sendCode(SMS)` → `otp(SMS)`.
- S-07b is a `ModalBottomSheet` (top radius 28, drag handle 32×4) titled "Choose your country", with a Close (X) button (48dp, "Close"). The search field reads "Search country or code" and matches the name or the dial code. Rows are at least 56dp. US is pinned first. The selected row shows a check icon, primary tint on a primaryContainer background, and SemiBold weight, and exposes `Role.RadioButton` + selected.

- [ ] **Step 1: Write the failing test**

`app/src/test/java/com/example/kirvana/feature/auth/PhoneFormattingTest.kt`
```kotlin
package com.example.kirvana.feature.auth

import androidx.compose.ui.text.AnnotatedString
import com.example.kirvana.data.auth.MockAuthRepository
import com.example.kirvana.data.model.Countries
import com.example.kirvana.data.session.SessionStore
import com.example.kirvana.testutil.FakeClock
import com.example.kirvana.testutil.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PhoneFormattingTest {

    @get:Rule val mainRule = MainDispatcherRule()

    private fun transform(digits: String) = UsPhoneVisualTransformation.filter(AnnotatedString(digits))

    // ---- VisualTransformation -------------------------------------------

    @Test fun `full number is formatted`() =
        assertEquals("(555) 012-3456", transform("5550123456").text.text)

    @Test fun `partial numbers format progressively`() {
        assertEquals("(5", transform("5").text.text)
        assertEquals("(555", transform("555").text.text)
        assertEquals("(555) 0", transform("5550").text.text)
        assertEquals("", transform("").text.text)
    }

    @Test fun `original to transformed puts the cursor after the right digit`() {
        val map = transform("5550123456").offsetMapping
        assertEquals(1, map.originalToTransformed(0))    // after "("
        assertEquals(6, map.originalToTransformed(3))    // after "(555) "
        assertEquals(10, map.originalToTransformed(6))   // after "(555) 012-"
        assertEquals(14, map.originalToTransformed(10))  // end
    }

    @Test fun `transformed to original counts digits before the cursor`() {
        val map = transform("5550123456").offsetMapping
        assertEquals(0, map.transformedToOriginal(0))
        assertEquals(3, map.transformedToOriginal(5))    // inside ") "
        assertEquals(3, map.transformedToOriginal(6))
        assertEquals(6, map.transformedToOriginal(10))
        assertEquals(10, map.transformedToOriginal(14))
    }

    @Test fun `partial number cursor at end maps to end`() {
        val t = transform("555")
        assertEquals(4, t.offsetMapping.originalToTransformed(3))
        assertEquals(3, t.offsetMapping.transformedToOriginal(4))
    }

    @Test fun `offset mapping stays in bounds for every prefix`() {
        val full = "5550123456"
        for (n in 0..full.length) {
            val digits = full.take(n)
            val t = transform(digits)
            val out = t.text.length
            for (o in 0..n) {
                val tr = t.offsetMapping.originalToTransformed(o)
                assertTrue("o=$o n=$n tr=$tr", tr in 0..out)
            }
            for (tr in 0..out) {
                val o = t.offsetMapping.transformedToOriginal(tr)
                assertTrue("tr=$tr n=$n o=$o", o in 0..n)
            }
        }
    }

    // ---- copy + destination ----------------------------------------------

    @Test fun `send code disabled reasons`() {
        assertEquals("Enter your 10-digit mobile number.", phoneDisabledReason(""))
        assertEquals("4 more numbers to go.", phoneDisabledReason("555012"))
        assertEquals("1 more number to go.", phoneDisabledReason("555012345"))
        assertNull(phoneDisabledReason("5550123456"))
    }

    @Test fun `sms destination`() {
        val us = Countries.all.first { it.iso == "US" }
        val mx = Countries.all.first { it.iso == "MX" }
        assertEquals("(555) 012-3456", smsDestination(us, "5550123456"))
        assertEquals("+52 (555) 012-3456", smsDestination(mx, "5550123456"))
    }

    // ---- country filter ---------------------------------------------------

    @Test fun `blank query returns all countries with US first`() {
        assertEquals(Countries.all, filterCountries("  "))
        assertEquals("US", filterCountries("").first().iso)
    }

    @Test fun `search by name is case-insensitive`() {
        assertEquals(listOf("CA"), filterCountries("CAN").map { it.iso })
        val united = filterCountries("united").map { it.iso }
        assertEquals("US", united.first())
        assertTrue("GB" in united)
    }

    @Test fun `search by dial code with or without plus`() {
        val plusOne = filterCountries("+1")
        assertEquals("US", plusOne.first().iso)
        assertTrue(plusOne.all { it.dialCode.startsWith("+1") })
        assertTrue(plusOne.any { it.iso == "PR" } && plusOne.any { it.iso == "CA" })
        assertTrue(filterCountries("52").all { it.dialCode.startsWith("+52") })
        assertTrue(filterCountries("52").any { it.iso == "MX" })
    }

    @Test fun `no match returns empty`() = assertTrue(filterCountries("zzzz").isEmpty())

    // ---- sendSmsCode ------------------------------------------------------

    @Test fun `sendSmsCode emits SmsCodeSent only with 10 digits`() = runTest {
        val vm = AuthViewModel(MockAuthRepository(FakeClock()), SessionStore())
        val events = mutableListOf<AuthEvent>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.events.toList(events) }
        vm.onPhoneChange("555012345")
        vm.sendSmsCode()
        advanceUntilIdle()
        assertTrue(events.isEmpty())
        vm.onPhoneChange("5550123456")
        vm.sendSmsCode()
        assertTrue(vm.state.value.smsLoading)
        advanceUntilIdle()
        assertEquals(listOf<AuthEvent>(AuthEvent.SmsCodeSent), events)
    }
}
```

`app/src/androidTest/java/com/example/kirvana/feature/auth/PhoneScreenTest.kt`
```kotlin
package com.example.kirvana.feature.auth

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.example.kirvana.core.SystemClock
import com.example.kirvana.data.auth.MockAuthRepository
import com.example.kirvana.data.session.SessionStore
import com.example.kirvana.ui.theme.KirvanaTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class PhoneScreenTest {

    @get:Rule val rule = createComposeRule()

    private fun launch() {
        val vm = AuthViewModel(MockAuthRepository(SystemClock, latencyMs = 0), SessionStore())
        rule.setContent {
            KirvanaTheme {
                val state by vm.state.collectAsState()
                var open by remember { mutableStateOf(false) }
                var query by remember { mutableStateOf("") }
                PhoneScreen(
                    state = state, pickerOpen = open, countryQuery = query,
                    onBack = {}, onPhoneChange = vm::onPhoneChange,
                    onOpenCountryPicker = { open = true }, onCountryQueryChange = { query = it },
                    onCountrySelected = vm::onCountrySelected,
                    onDismissCountryPicker = { open = false; query = "" },
                    onSendCode = vm::sendSmsCode,
                )
            }
        }
    }

    @Test
    fun sendCodeDisabledUntilTenDigits() {
        launch()
        rule.onNodeWithText("Enter your 10-digit mobile number.").assertIsDisplayed()
        rule.onNodeWithText("Send code").assertIsNotEnabled()
        rule.onNodeWithContentDescription("Mobile number").performTextInput("555012")
        rule.onNodeWithText("4 more numbers to go.").assertIsDisplayed()
        rule.onNodeWithContentDescription("Mobile number").performTextInput("3456")
        rule.onNodeWithText("Send code").assertIsEnabled()
    }

    @Test
    fun countryPickerSearchesAndSelects() {
        launch()
        rule.onNodeWithContentDescription("Country: United States, plus 1").performClick()
        rule.onNodeWithText("Choose your country").assertIsDisplayed()
        rule.onNodeWithText("United States").assertIsSelected()
        rule.onNodeWithContentDescription("Search country or code").performTextInput("mex")
        assertTrue(rule.onAllNodesWithText("Canada").fetchSemanticsNodes().isEmpty())
        rule.onNodeWithText("Mexico").performClick()
        rule.waitUntil(3_000) { rule.onAllNodesWithText("Choose your country").fetchSemanticsNodes().isEmpty() }
        rule.onNodeWithContentDescription("Country: Mexico, plus 52").assertIsDisplayed()
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `./gradlew :app:testDebugUnitTest --tests "com.example.kirvana.feature.auth.PhoneFormattingTest"`
Expected: FAIL at compile time with `Unresolved reference: UsPhoneVisualTransformation`, `phoneDisabledReason`, `smsDestination`, `filterCountries`, `sendSmsCode`.

- [ ] **Step 3a: Implement `PhoneFormatting.kt`.** The VisualTransformation keeps the ViewModel value as raw digits, so the cursor never jumps.

```kotlin
package com.example.kirvana.feature.auth

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import com.example.kirvana.data.model.Countries
import com.example.kirvana.data.model.Country
import com.example.kirvana.domain.validation.PhoneFormatter

private const val PHONE_DIGITS = 10

/**
 * Shows raw digits ("5550123456") as "(555) 012-3456" while the field value stays digits-only.
 * It is an `object`, so the field doesn't re-run the transformation because of a new instance on every recomposition.
 */
internal object UsPhoneVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val digits = text.text
        val formatted = PhoneFormatter.formatUs(digits)
        return TransformedText(AnnotatedString(formatted), PhoneOffsetMapping(digits.length, formatted))
    }
}

/**
 * Maps cursor positions between the raw digits and the formatted text.
 * original → transformed: the cursor after `o` digits sits just before the (o)th digit in the formatted text,
 *                         or at the end once all digits are passed.
 * transformed → original: the number of digits to the left of the cursor.
 */
internal class PhoneOffsetMapping(
    private val digitCount: Int,
    private val formatted: String,
) : OffsetMapping {

    private val digitPositions: IntArray =
        formatted.indices.filter { formatted[it].isDigit() }.toIntArray()

    override fun originalToTransformed(offset: Int): Int = when {
        offset <= 0 -> if (digitPositions.isEmpty()) 0 else digitPositions[0]
        offset >= digitPositions.size -> formatted.length
        else -> digitPositions[offset]
    }

    override fun transformedToOriginal(offset: Int): Int {
        val end = offset.coerceIn(0, formatted.length)
        return formatted.substring(0, end).count(Char::isDigit).coerceAtMost(digitCount)
    }
}

/** What the OTP screen shows and the mock "sends" to. */
fun smsDestination(country: Country, digits: String): String {
    val national = PhoneFormatter.formatUs(digits)
    return if (country.dialCode == "+1") national else "${country.dialCode} $national"
}

/** Reason shown under the disabled "Send code" button. Null once the number is complete. */
fun phoneDisabledReason(digits: String): String? = when (val left = PHONE_DIGITS - digits.length) {
    PHONE_DIGITS -> "Enter your 10-digit mobile number."
    1 -> "1 more number to go."
    in 2 until PHONE_DIGITS -> "$left more numbers to go."
    else -> null
}

val AuthUiState.sendCodeDisabledReason: String?
    get() = if (canSendCode) null else phoneDisabledReason(phoneDigits)

/**
 * Matches the country name (case-insensitive substring), the ISO code, or the start of the dial code ("+52" or "52").
 * Keeps the order of [Countries.all], so US stays first whenever it matches.
 */
fun filterCountries(query: String, all: List<Country> = Countries.all): List<Country> {
    val q = query.trim().lowercase()
    if (q.isEmpty()) return all
    val dial = q.removePrefix("+")
    val isDial = dial.isNotEmpty() && dial.all(Char::isDigit)
    return all.filter { c ->
        c.name.lowercase().contains(q) ||
            c.iso.lowercase() == q ||
            (isDial && c.dialCode.removePrefix("+").startsWith(dial))
    }
}
```

- [ ] **Step 3b: Add `sendSmsCode()` to `AuthViewModel`.** Put it inside the class, after `createAccount()`. The `OtpChannel` import is already present from Task 11.

```kotlin
    fun sendSmsCode() {
        val s = _state.value
        if (!s.canSendCode || s.smsLoading) return
        _state.update { it.copy(smsLoading = true) }
        viewModelScope.launch {
            val result = auth.sendCode(OtpChannel.SMS, smsDestination(s.country, s.phoneDigits))
            _state.update { it.copy(smsLoading = false) }
            if (result.isSuccess) _events.send(AuthEvent.SmsCodeSent)
        }
    }
```

- [ ] **Step 3c: Implement `CountryPickerSheet.kt` (S-07b)**

```kotlin
package com.example.kirvana.feature.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.kirvana.data.model.Countries
import com.example.kirvana.data.model.Country
import com.example.kirvana.ui.components.KIconAction
import com.example.kirvana.ui.theme.Dimens
import com.example.kirvana.ui.theme.KColors
import com.example.kirvana.ui.theme.KShapes
import com.example.kirvana.ui.theme.KirvanaTheme
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun CountryPickerSheet(
    selected: Country,
    query: String,
    onQueryChange: (String) -> Unit,
    onSelect: (Country) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    val hideThenDismiss: () -> Unit = {
        scope.launch { sheetState.hide() }.invokeOnCompletion { onDismiss() }
    }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = KShapes.Sheet,
        containerColor = KColors.Surface,
        dragHandle = { BottomSheetDefaults.DragHandle(width = 32.dp, height = 4.dp, color = KColors.Outline) },
    ) {
        CountryPickerContent(
            selected = selected,
            query = query,
            onQueryChange = onQueryChange,
            onSelect = { country -> onSelect(country); hideThenDismiss() },
            onClose = hideThenDismiss,
        )
    }
}

@Composable
private fun CountryPickerContent(
    selected: Country,
    query: String,
    onQueryChange: (String) -> Unit,
    onSelect: (Country) -> Unit,
    onClose: () -> Unit,
) {
    val results = remember(query) { filterCountries(query) }
    Column(Modifier.navigationBarsPadding()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = Dimens.ScreenMargin, end = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Choose your country",
                style = MaterialTheme.typography.titleLarge,
                color = KColors.Ink,
                modifier = Modifier.weight(1f).semantics { heading() },
            )
            KIconAction(icon = Icons.Rounded.Close, contentDescription = "Close", onClick = onClose)
        }
        CountrySearchField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier.padding(start = Dimens.ScreenMargin, end = Dimens.ScreenMargin, top = 8.dp, bottom = 12.dp),
        )
        LazyColumn(Modifier.fillMaxWidth().selectableGroup()) {
            itemsIndexed(results, key = { _, c -> c.iso }) { index, country ->
                CountryRow(
                    country = country,
                    selected = country.iso == selected.iso,
                    onClick = { onSelect(country) },
                )
                if (index < results.lastIndex) HorizontalDivider(color = KColors.OutlineVariant)
            }
        }
    }
}

@Composable
private fun CountrySearchField(value: String, onValueChange: (String) -> Unit, modifier: Modifier = Modifier) {
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        textStyle = MaterialTheme.typography.bodyMedium.copy(color = KColors.Ink),
        cursorBrush = SolidColor(KColors.Primary),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        modifier = modifier
            .fillMaxWidth()
            .semantics { contentDescription = "Search country or code" },
        decorationBox = { inner ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = Dimens.FieldHeight)
                    .background(KColors.Surface, KShapes.Input)
                    .border(1.dp, KColors.FieldBorder, KShapes.Input)
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Icon(Icons.Rounded.Search, contentDescription = null, tint = KColors.OnSurfaceVariant)
                Box(Modifier.weight(1f)) {
                    if (value.isEmpty()) {
                        Text("Search country or code", style = MaterialTheme.typography.bodyMedium, color = KColors.OnSurfaceVariant)
                    }
                    inner()
                }
            }
        },
    )
}

/** 56dp+ row. Selected = check icon + primary tint on primaryContainer + SemiBold, so it is never shown by colour alone. */
@Composable
private fun CountryRow(country: Country, selected: Boolean, onClick: () -> Unit) {
    val weight = if (selected) FontWeight.SemiBold else FontWeight.Normal
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .background(if (selected) KColors.PrimaryContainer else Color.Transparent)
            .padding(start = Dimens.ScreenMargin, end = if (selected) Dimens.ScreenMargin else 60.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = country.name,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = weight),
            color = if (selected) KColors.Primary else KColors.Ink,
        )
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = country.dialCode,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = weight),
                color = if (selected) KColors.Primary else KColors.OnSurfaceVariant,
            )
            if (selected) Icon(Icons.Rounded.Check, contentDescription = null, tint = KColors.Primary)
        }
    }
}

@Preview(name = "S-07b Country picker", showBackground = true, widthDp = 360, heightDp = 700)
@Composable
private fun CountryPickerPreview() {
    KirvanaTheme {
        Box(Modifier.background(KColors.Surface)) {
            CountryPickerContent(selected = Countries.all.first(), query = "", onQueryChange = {}, onSelect = {}, onClose = {})
        }
    }
}
```

- [ ] **Step 3d: Implement `PhoneScreen.kt` (S-07a)**

```kotlin
package com.example.kirvana.feature.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.contentType
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import com.example.kirvana.data.model.Countries
import com.example.kirvana.data.model.Country
import com.example.kirvana.ui.components.BottomActionBar
import com.example.kirvana.ui.components.KTopBar
import com.example.kirvana.ui.components.PrimaryButton
import com.example.kirvana.ui.components.ScreenTitle
import com.example.kirvana.ui.theme.Dimens
import com.example.kirvana.ui.theme.KColors
import com.example.kirvana.ui.theme.KShapes
import com.example.kirvana.ui.theme.KirvanaTheme

@Composable
fun PhoneScreen(
    state: AuthUiState,
    pickerOpen: Boolean,
    countryQuery: String,
    onBack: () -> Unit,
    onPhoneChange: (String) -> Unit,
    onOpenCountryPicker: () -> Unit,
    onCountryQueryChange: (String) -> Unit,
    onCountrySelected: (Country) -> Unit,
    onDismissCountryPicker: () -> Unit,
    onSendCode: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()

    Column(modifier.authScreen()) {
        KTopBar(onBack = onBack)
        AuthProgress(visible = state.smsLoading)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Dimens.ScreenMargin)
                .padding(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            ScreenTitle("What's your phone number?")
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Mobile number",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (focused) KColors.Primary else KColors.Ink,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CountrySelector(country = state.country, onClick = onOpenCountryPicker)
                    PhoneNumberField(
                        digits = state.phoneDigits,
                        onDigitsChange = onPhoneChange,
                        onDone = onSendCode,
                        focused = focused,
                        interactionSource = interaction,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            WhyWeAskCard()
        }
        BottomActionBar {
            PrimaryButton(
                text = "Send code",
                onClick = onSendCode,
                modifier = Modifier.fillMaxWidth(),
                enabled = state.canSendCode,
                disabledReason = state.sendCodeDisabledReason,
            )
        }
    }

    if (pickerOpen) {
        CountryPickerSheet(
            selected = state.country,
            query = countryQuery,
            onQueryChange = onCountryQueryChange,
            onSelect = onCountrySelected,
            onDismiss = onDismissCountryPicker,
        )
    }
}

/** Shows "US +1" as text (not a flag), so it reads clearly and TalkBack reads "Country: United States, plus 1". */
@Composable
private fun CountrySelector(country: Country, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .widthIn(min = 104.dp)
            .heightIn(min = Dimens.FieldHeight)
            .clip(KShapes.Input)
            .background(KColors.Surface)
            .border(1.dp, KColors.FieldBorder, KShapes.Input)
            .clickable(role = Role.Button, onClickLabel = "Choose country", onClick = onClick)
            .semantics { contentDescription = "Country: ${country.name}, plus ${country.dialCode.removePrefix("+")}" }
            .padding(start = 14.dp, end = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = country.short,
            modifier = Modifier.clearAndSetSemantics { },
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
            color = KColors.Ink,
        )
        Icon(Icons.Rounded.ArrowDropDown, contentDescription = null, tint = KColors.OnSurfaceVariant)
    }
}

/** Value = digits only. The display is formatted by [UsPhoneVisualTransformation]. Opens the phone keypad. */
@Composable
private fun PhoneNumberField(
    digits: String,
    onDigitsChange: (String) -> Unit,
    onDone: () -> Unit,
    focused: Boolean,
    interactionSource: MutableInteractionSource,
    modifier: Modifier = Modifier,
) {
    BasicTextField(
        value = digits,
        onValueChange = onDigitsChange,
        modifier = modifier.semantics {
            contentDescription = "Mobile number"
            contentType = ContentType.PhoneNumberNational
        },
        singleLine = true,
        textStyle = MaterialTheme.typography.bodyLarge.copy(color = KColors.Ink, letterSpacing = 0.02.em),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone, imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = { onDone() }),
        visualTransformation = UsPhoneVisualTransformation,
        interactionSource = interactionSource,
        cursorBrush = SolidColor(KColors.Primary),
        decorationBox = { inner ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = Dimens.FieldHeight)
                    .background(KColors.Surface, KShapes.Input)
                    .border(
                        width = if (focused) 2.dp else 1.dp,
                        color = if (focused) KColors.Primary else KColors.FieldBorder,
                        shape = KShapes.Input,
                    )
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.CenterStart,
            ) { inner() }
        },
    )
}

@Composable
private fun WhyWeAskCard() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(KColors.Surface)
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Icon(Icons.AutoMirrored.Rounded.HelpOutline, contentDescription = null, tint = KColors.Primary)
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                "Why we ask",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = KColors.Ink,
            )
            Text(
                "We'll text you a code to confirm it's you, and send visit reminders. We never share your number or use it for ads.",
                style = MaterialTheme.typography.bodyMedium,
                color = KColors.OnSurfaceVariant,
            )
        }
    }
}

@Preview(name = "S-07a Phone", showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun PhonePreview() {
    KirvanaTheme {
        PhoneScreen(
            state = AuthUiState(phoneDigits = "5550123456", country = Countries.all.first()),
            pickerOpen = false, countryQuery = "",
            onBack = {}, onPhoneChange = {}, onOpenCountryPicker = {}, onCountryQueryChange = {},
            onCountrySelected = {}, onDismissCountryPicker = {}, onSendCode = {},
        )
    }
}

@Preview(name = "S-07a Phone partial", showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun PhonePartialPreview() {
    KirvanaTheme {
        PhoneScreen(
            state = AuthUiState(phoneDigits = "555012"),
            pickerOpen = false, countryQuery = "",
            onBack = {}, onPhoneChange = {}, onOpenCountryPicker = {}, onCountryQueryChange = {},
            onCountrySelected = {}, onDismissCountryPicker = {}, onSendCode = {},
        )
    }
}
```

- [ ] **Step 3e: In `AuthGraph.kt`, replace the `composable(Routes.PHONE) { StubScreen(...) }` block.** Add the imports `androidx.compose.runtime.mutableStateOf`, `androidx.compose.runtime.saveable.rememberSaveable` and `androidx.compose.runtime.setValue`.

```kotlin
        composable(Routes.PHONE) { entry ->
            val vm = authViewModel(nav, entry)
            val state by vm.state.collectAsStateWithLifecycle()
            AuthEventsEffect(vm, nav)          // SmsCodeSent → otp(SMS)
            var pickerOpen by rememberSaveable { mutableStateOf(false) }
            var query by rememberSaveable { mutableStateOf("") }
            PhoneScreen(
                state = state,
                pickerOpen = pickerOpen,
                countryQuery = query,
                onBack = { nav.popBackStack() },
                onPhoneChange = vm::onPhoneChange,
                onOpenCountryPicker = { pickerOpen = true },
                onCountryQueryChange = { query = it },
                onCountrySelected = vm::onCountrySelected,
                onDismissCountryPicker = { pickerOpen = false; query = "" },
                onSendCode = vm::sendSmsCode,
            )
        }
```

- [ ] **Step 4: Run tests to verify they pass**

Run: `./gradlew :app:testDebugUnitTest --tests "com.example.kirvana.feature.auth.PhoneFormattingTest"`
Expected: PASS (13 tests).
Run: `./gradlew :app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.example.kirvana.feature.auth.PhoneScreenTest`
Expected: PASS (2 tests).

- [ ] **Step 5: Manual check**
- Compare `PhonePreview` with frame `S-07a Phone`: 104dp "US +1 ▾" box, 8dp gap, 18sp number, "Why we ask" card with a 16dp gap, and "Send code" pinned at the bottom. Compare `CountryPickerPreview` with `S-07b Country picker`: United States is highlighted with a check, and the other rows have dial codes in grey and dividers.
- Emulator:
  - Typing shows "(555) 012-3456" as you go.
  - Put the cursor in the middle and delete a digit: the cursor stays in place and doesn't jump to the end.
  - Pasting "+1 555 012 3456" gives "(555) 012-3456".
  - The keyboard is the phone dial pad.
- Tap "US +1": the sheet opens fully expanded. Search "+52" → Mexico, then select it. The sheet closes and the box shows "MX +52". Rotate while the sheet is open: the sheet and the search query survive (`rememberSaveable`).
- TalkBack:
  - The selector reads "Country: United States, plus 1, button, double-tap to choose country".
  - Rows read "Mexico, +52, not selected / selected" (radio role).
  - The search field is labelled "Search country or code".
- At 200% font scale, rows grow (no clipping) and the "Why we ask" text wraps.

- [ ] **Step 6: Commit**
```bash
git add app/src/main/java/com/example/kirvana/feature/auth app/src/test/java/com/example/kirvana/feature/auth/PhoneFormattingTest.kt app/src/androidTest/java/com/example/kirvana/feature/auth/PhoneScreenTest.kt
git commit -m "feat(auth): add phone entry with formatted input and country picker sheet"
```

---

### Task 13: OTP verification (SMS and email)

**Screens:** S-08a, S-08b, S-08c, S-08d, S-08e, S-08f

**Files:**
- Create: `app/src/main/java/com/example/kirvana/feature/auth/OtpCopy.kt`
- Create: `app/src/main/java/com/example/kirvana/feature/auth/OtpViewModel.kt`
- Create: `app/src/main/java/com/example/kirvana/feature/auth/OtpScreen.kt`
- Modify: `app/src/main/java/com/example/kirvana/feature/auth/AuthGraph.kt` (replace the `OTP` stub)
- Test: `app/src/test/java/com/example/kirvana/feature/auth/OtpCopyTest.kt`
- Test: `app/src/test/java/com/example/kirvana/feature/auth/OtpViewModelTest.kt`
- Test: `app/src/androidTest/java/com/example/kirvana/feature/auth/OtpScreenTest.kt`

**Interfaces:**
- Consumes:
  - `AuthRepository.sendCode/verifyCode`, `VerifyResult`, `OtpChannel`
  - `MockAuthRepository.{MOCK_CODE, MAX_TRIES, CODE_TTL_MS, RESEND_COOLDOWN_MS}`
  - `Clock`, `SystemClock`, `SessionStore`, `smsDestination` (Task 12)
  - `OtpField(value, onValueChange, visualState, modifier, focusRequester, length)`, `OtpVisualState`, `InlineAlert`, `AlertKind`, `LinkButton`, `PrimaryButton`, `BottomActionBar`, `KTopBar`, `ScreenTitle`
  - `PromptRow`, `authScreen()` (Task 10)
  - `NavHostController.finishAuth()`
- Produces:
  ```kotlin
  sealed interface OtpStatus { Default; Entering; Verifying; data class Error(val triesLeft: Int); Locked; Expired; Success }
  data class OtpUiState(channel, destination, code, status, expiresInSec, resendInSec, announcement, focusRequests, sending) {
      val canVerify: Boolean; val canResend: Boolean; val timersVisible: Boolean }
  class OtpViewModel(channel: OtpChannel, destination: String, auth: AuthRepository, clock: Clock, handle: SavedStateHandle = SavedStateHandle()) : ViewModel {
      val state: StateFlow<OtpUiState>
      fun onCodeChange(String); fun verify(); fun tryAgain(); fun resend(); fun sendNewCode()
      companion object { const val OTP_LENGTH = 6; val Factory } }
  object OtpCopy { … }
  @Composable fun OtpScreen(state: OtpUiState, onBack, onChangeDestination, onCodeChange, onVerify, onTryAgain, onResend, onSendNewCode, onContinue, modifier, focusRequester)
  ```

**Acceptance (from spec):**
- **S-08a:**
  - Title "Enter the 6-digit code". The line "We sent a text to **(555) 012-3456**." has the number in ink at weight 500.
  - Below it are the link "Change number" (→ `popBackStack()`), "Code expires in 9:58" with a `schedule` icon, and "Didn't get it? Resend in 0:58".
  - Verify is disabled with "Enter all 6 numbers to continue.".
- **S-08b:** with partial digits the hint reads "3 more numbers to go." (singular for 1).
- **S-08c:** wrong code → every box turns red. An error alert (icon + text, polite live region) reads "That code doesn't match. Check your texts and try again. You have 2 tries left." ("1 try left" when singular). The CTA becomes "Try again", which clears the boxes and focuses box 1. Resend shows "Resend code" once 60s have passed.
- **S-08d:** after 10:00 the boxes lock (dashed and grey). A `timer_off` warning reads "This code has expired. For your safety, codes only work for 10 minutes." and the CTA becomes "Send a new code".
- **Locked** (3 wrong codes): shown like Expired, with "That code didn't work 3 times. For your safety, send a new code." and the CTA "Send a new code". A new code resets tries to 3.
- **S-08e:** success boxes and a success alert "Phone number confirmed" (email: "Email confirmed") in a live region. **No auto-redirect**: "Continue" → `finishAuth()`. The Change link and the timers are hidden.
- **S-08f:**
  - Title "Check your email for a code".
  - "We sent a 6-digit code to **margaret.ellis@gmail.com**." with "Change email".
  - An info alert reads "Not in your inbox? Check your Spam or Promotions folder.".
  - The error copy says "Check your email" instead of "Check your texts".
- Verify enables only at 6 digits, and the **user taps it**. There is no auto-verify.
- The timer is live text. TalkBack hears it at most once per 30s: the live-region content only changes at 30s boundaries.
- Timers are derived from `expiresAtMs`/`resendAtMs` (stored in `SavedStateHandle`) against `Clock`, so rotation and process death don't reset them. A 1s ticker runs only while the UI collects (`WhileSubscribed`).
- Pasted or autofilled input keeps only the first 6 digits ("482 735", "Your code is 482735", 9 digits). SMS autofill comes from `OtpField` (`ContentType.SmsOtpCode`).

- [ ] **Step 1: Write the failing test**

`app/src/test/java/com/example/kirvana/feature/auth/OtpCopyTest.kt`
```kotlin
package com.example.kirvana.feature.auth

import com.example.kirvana.data.auth.OtpChannel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class OtpCopyTest {

    @Test fun titles() {
        assertEquals("Enter the 6-digit code", OtpCopy.title(OtpChannel.SMS))
        assertEquals("Check your email for a code", OtpCopy.title(OtpChannel.EMAIL))
        assertEquals("We sent a text to ", OtpCopy.sentPrefix(OtpChannel.SMS))
        assertEquals("We sent a 6-digit code to ", OtpCopy.sentPrefix(OtpChannel.EMAIL))
        assertEquals("Change number", OtpCopy.changeLabel(OtpChannel.SMS))
        assertEquals("Change email", OtpCopy.changeLabel(OtpChannel.EMAIL))
    }

    @Test fun timers() {
        assertEquals("Code expires in 9:58", OtpCopy.expiresIn(598))
        assertEquals("Code expires in 10:00", OtpCopy.expiresIn(600))
        assertEquals("Resend in 0:58", OtpCopy.resendIn(58))
        assertEquals("Resend in 0:05", OtpCopy.resendIn(5))
    }

    @Test fun verifyHints() {
        assertEquals("Enter all 6 numbers to continue.", OtpCopy.verifyHint(0))
        assertEquals("3 more numbers to go.", OtpCopy.verifyHint(3))
        assertEquals("1 more number to go.", OtpCopy.verifyHint(5))
        assertNull(OtpCopy.verifyHint(6))
    }

    @Test fun wrongCodePluralises() {
        assertEquals(
            "That code doesn't match. Check your texts and try again. You have 2 tries left.",
            OtpCopy.wrongCode(OtpChannel.SMS, 2),
        )
        assertEquals(
            "That code doesn't match. Check your texts and try again. You have 1 try left.",
            OtpCopy.wrongCode(OtpChannel.SMS, 1),
        )
        assertEquals(
            "That code doesn't match. Check your email and try again. You have 2 tries left.",
            OtpCopy.wrongCode(OtpChannel.EMAIL, 2),
        )
    }

    @Test fun fixedCopy() {
        assertEquals("This code has expired. For your safety, codes only work for 10 minutes.", OtpCopy.EXPIRED)
        assertEquals("That code didn't work 3 times. For your safety, send a new code.", OtpCopy.LOCKED)
        assertEquals("Phone number confirmed", OtpCopy.success(OtpChannel.SMS))
        assertEquals("Email confirmed", OtpCopy.success(OtpChannel.EMAIL))
        assertEquals("Not in your inbox? Check your Spam or Promotions folder.", OtpCopy.SPAM_HINT)
    }

    @Test fun announcementRoundsUpTo30sBuckets() {
        assertEquals("Code expires in 10 minutes.", OtpCopy.announcement(600))
        assertEquals("Code expires in 10 minutes.", OtpCopy.announcement(571))
        assertEquals("Code expires in 9 minutes 30 seconds.", OtpCopy.announcement(570))
        assertEquals("Code expires in 1 minute.", OtpCopy.announcement(45))
        assertEquals("Code expires in 30 seconds.", OtpCopy.announcement(30))
        assertEquals("Code expires in 30 seconds.", OtpCopy.announcement(1))
        assertEquals("", OtpCopy.announcement(0))
    }
}
```

`app/src/test/java/com/example/kirvana/feature/auth/OtpViewModelTest.kt`
```kotlin
package com.example.kirvana.feature.auth

import androidx.lifecycle.SavedStateHandle
import com.example.kirvana.data.auth.MockAuthRepository
import com.example.kirvana.data.auth.OtpChannel
import com.example.kirvana.testutil.FakeClock
import com.example.kirvana.testutil.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/**
 * NOTE: the ViewModel has an endless 1s ticker. Never call advanceUntilIdle() here, because it would never return.
 * Time moves with [elapse]: move the FakeClock, then let exactly one ticker tick run.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class OtpViewModelTest {

    @get:Rule val mainRule = MainDispatcherRule()

    private val clock = FakeClock(nowMs = 1_000_000L)
    private val auth = MockAuthRepository(clock, latencyMs = 0)
    private val handle = SavedStateHandle()
    private val phone = "(555) 012-3456"

    private suspend fun TestScope.newVm(
        channel: OtpChannel = OtpChannel.SMS,
        h: SavedStateHandle = handle,
        issueCode: Boolean = true,
    ): OtpViewModel {
        if (issueCode) auth.sendCode(channel, phone)          // the previous screen sent it
        val vm = OtpViewModel(channel, phone, auth, clock, h)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.state.collect {} }
        runCurrent()
        return vm
    }

    private fun TestScope.elapse(ms: Long) {
        clock.advance(ms)
        advanceTimeBy(1_000)
        runCurrent()
    }

    private fun TestScope.type(vm: OtpViewModel, code: String) {
        vm.onCodeChange(code); runCurrent()
    }

    private fun TestScope.submit(vm: OtpViewModel, code: String) {
        type(vm, code); vm.verify(); runCurrent()
    }

    private val OtpViewModel.ui get() = state.value

    @Test fun `initial state is Default with full timers`() = runTest {
        val vm = newVm()
        assertEquals(OtpStatus.Default, vm.ui.status)
        assertEquals(600, vm.ui.expiresInSec)
        assertEquals(60, vm.ui.resendInSec)
        assertFalse(vm.ui.canResend)
        assertFalse(vm.ui.canVerify)
        assertEquals("Code expires in 10 minutes.", vm.ui.announcement)
    }

    @Test fun `partial code is Entering and cannot verify`() = runTest {
        val vm = newVm()
        type(vm, "482")
        assertEquals(OtpStatus.Entering, vm.ui.status)
        assertFalse(vm.ui.canVerify)
        assertEquals("3 more numbers to go.", OtpCopy.verifyHint(vm.ui.code.length))
    }

    @Test fun `six digits enable verify but do not auto-verify`() = runTest {
        val vm = newVm()
        type(vm, "482735")
        assertTrue(vm.ui.canVerify)
        assertEquals(OtpStatus.Entering, vm.ui.status)
    }

    @Test fun `pasted or autofilled input keeps the first 6 digits`() = runTest {
        val vm = newVm()
        type(vm, "482 735"); assertEquals("482735", vm.ui.code)
        type(vm, "Your code is 482735"); assertEquals("482735", vm.ui.code)
        type(vm, "482735999"); assertEquals("482735", vm.ui.code)
    }

    @Test fun `correct code succeeds`() = runTest {
        val vm = newVm()
        submit(vm, MockAuthRepository.MOCK_CODE)
        assertEquals(OtpStatus.Success, vm.ui.status)
        assertFalse(vm.ui.timersVisible)
        assertEquals("", vm.ui.announcement)
    }

    @Test fun `wrong code gives Error with 2 tries left`() = runTest {
        val vm = newVm()
        submit(vm, "111111")
        assertEquals(OtpStatus.Error(2), vm.ui.status)
        assertFalse(vm.ui.canVerify)
    }

    @Test fun `typing after an error leaves the error state`() = runTest {
        val vm = newVm()
        submit(vm, "111111")
        type(vm, "11111")
        assertEquals(OtpStatus.Entering, vm.ui.status)
    }

    @Test fun `three wrong codes lock the code`() = runTest {
        val vm = newVm()
        submit(vm, "111111"); assertEquals(OtpStatus.Error(2), vm.ui.status)
        vm.tryAgain(); runCurrent()
        submit(vm, "222222"); assertEquals(OtpStatus.Error(1), vm.ui.status)
        vm.tryAgain(); runCurrent()
        submit(vm, "333333")
        assertEquals(OtpStatus.Locked, vm.ui.status)
        type(vm, "4")                                           // locked boxes ignore input
        assertEquals("333333", vm.ui.code)
        vm.verify(); runCurrent()
        assertEquals(OtpStatus.Locked, vm.ui.status)
    }

    @Test fun `tryAgain clears the code and requests focus`() = runTest {
        val vm = newVm()
        submit(vm, "111111")
        val before = vm.ui.focusRequests
        vm.tryAgain(); runCurrent()
        assertEquals("", vm.ui.code)
        assertEquals(OtpStatus.Default, vm.ui.status)
        assertEquals(before + 1, vm.ui.focusRequests)
    }

    @Test fun `resend unlocks at 60 seconds`() = runTest {
        val vm = newVm()
        elapse(59_000)
        assertEquals(1, vm.ui.resendInSec)
        assertFalse(vm.ui.canResend)
        vm.resend(); runCurrent()                               // ignored while locked
        assertEquals(1, vm.ui.resendInSec)
        elapse(1_000)
        assertEquals(0, vm.ui.resendInSec)
        assertTrue(vm.ui.canResend)
    }

    @Test fun `resend resets both timers, the code and the tries`() = runTest {
        val vm = newVm()
        submit(vm, "111111")
        elapse(61_000)
        vm.resend(); runCurrent()
        assertEquals(600, vm.ui.expiresInSec)
        assertEquals(60, vm.ui.resendInSec)
        assertEquals("", vm.ui.code)
        assertEquals(OtpStatus.Default, vm.ui.status)
        submit(vm, "111111")
        assertEquals(OtpStatus.Error(2), vm.ui.status)          // tries back to 3
    }

    @Test fun `code expires at exactly 10 minutes`() = runTest {
        val vm = newVm()
        elapse(599_000)
        assertEquals(1, vm.ui.expiresInSec)
        assertEquals(OtpStatus.Default, vm.ui.status)
        elapse(1_000)
        assertEquals(0, vm.ui.expiresInSec)
        assertEquals(OtpStatus.Expired, vm.ui.status)
        type(vm, "1")
        assertEquals("", vm.ui.code)                            // boxes locked
    }

    @Test fun `sendNewCode after expiry restarts the code`() = runTest {
        val vm = newVm()
        elapse(600_000)
        assertEquals(OtpStatus.Expired, vm.ui.status)
        vm.sendNewCode(); runCurrent()
        assertEquals(OtpStatus.Default, vm.ui.status)
        assertEquals(600, vm.ui.expiresInSec)
        submit(vm, MockAuthRepository.MOCK_CODE)
        assertEquals(OtpStatus.Success, vm.ui.status)
    }

    @Test fun `sendNewCode after lock resets tries`() = runTest {
        val vm = newVm()
        repeat(3) { i -> submit(vm, "11111$i"); if (i < 2) { vm.tryAgain(); runCurrent() } }
        assertEquals(OtpStatus.Locked, vm.ui.status)
        vm.sendNewCode(); runCurrent()
        submit(vm, "999999")
        assertEquals(OtpStatus.Error(2), vm.ui.status)
    }

    @Test fun `announcement only changes at 30 second boundaries`() = runTest {
        val vm = newVm()
        val first = vm.ui.announcement
        assertEquals("Code expires in 10 minutes.", first)
        elapse(1_000);  assertEquals(first, vm.ui.announcement)          // 599 s
        elapse(28_000); assertEquals(first, vm.ui.announcement)          // 571 s
        elapse(1_000)                                                     // 570 s
        val second = vm.ui.announcement
        assertEquals("Code expires in 9 minutes 30 seconds.", second)
        elapse(1_000);  assertEquals(second, vm.ui.announcement)         // 569 s
        assertEquals("Code expires in 9:29", OtpCopy.expiresIn(vm.ui.expiresInSec)) // visible text still ticks
    }

    @Test fun `timers survive recreation via SavedStateHandle`() = runTest {
        val first = newVm()
        type(first, "48")
        elapse(30_000)
        val recreated = newVm(h = handle, issueCode = false)
        assertEquals(570, recreated.ui.expiresInSec)
        assertEquals(30, recreated.ui.resendInSec)
        assertEquals("48", recreated.ui.code)
    }

    @Test fun `email channel copy`() = runTest {
        val vm = newVm(channel = OtpChannel.EMAIL)
        assertEquals(OtpChannel.EMAIL, vm.ui.channel)
        submit(vm, MockAuthRepository.MOCK_CODE)
        assertEquals("Email confirmed", OtpCopy.success(vm.ui.channel))
    }
}
```

`app/src/androidTest/java/com/example/kirvana/feature/auth/OtpScreenTest.kt`
```kotlin
package com.example.kirvana.feature.auth

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.lifecycle.SavedStateHandle
import com.example.kirvana.core.SystemClock
import com.example.kirvana.data.auth.MockAuthRepository
import com.example.kirvana.data.auth.OtpChannel
import com.example.kirvana.ui.theme.KirvanaTheme
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class OtpScreenTest {

    @get:Rule val rule = createComposeRule()
    private var continued = 0

    private fun launch(channel: OtpChannel = OtpChannel.SMS) {
        val auth = MockAuthRepository(SystemClock, latencyMs = 0)
        runBlocking { auth.sendCode(channel, "(555) 012-3456") }
        val vm = OtpViewModel(channel, "(555) 012-3456", auth, SystemClock, SavedStateHandle())
        rule.setContent {
            KirvanaTheme {
                val state by vm.state.collectAsState()
                OtpScreen(
                    state = state,
                    onBack = {}, onChangeDestination = {},
                    onCodeChange = vm::onCodeChange, onVerify = vm::verify, onTryAgain = vm::tryAgain,
                    onResend = vm::resend, onSendNewCode = vm::sendNewCode, onContinue = { continued++ },
                )
            }
        }
    }

    private fun waitForText(text: String) =
        rule.waitUntil(5_000) { rule.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty() }

    @Test
    fun defaultStateExplainsDisabledVerify() {
        launch()
        rule.onNodeWithText("Enter the 6-digit code").assertIsDisplayed()
        rule.onNodeWithText("Enter all 6 numbers to continue.").assertIsDisplayed()
        rule.onNodeWithText("Verify").assertIsNotEnabled()
        rule.onNodeWithText("Change number").assertIsDisplayed()
    }

    @Test
    fun wrongCodeThenTryAgainClearsAndFocusesField() {
        launch()
        rule.onNodeWithContentDescription("Verification code, 0 of 6 digits entered").performTextInput("111111")
        rule.onNodeWithText("Verify").performClick()
        waitForText("Try again")
        rule.onNodeWithText("That code doesn't match. Check your texts and try again. You have 2 tries left.").assertIsDisplayed()
        rule.onNodeWithText("Try again").performClick()
        rule.waitForIdle()
        rule.onNodeWithContentDescription("Verification code, 0 of 6 digits entered").assertIsFocused()
    }

    @Test
    fun successNeedsContinueTap() {
        launch()
        rule.onNodeWithContentDescription("Verification code, 0 of 6 digits entered").performTextInput("482735")
        rule.onNodeWithText("Verify").performClick()
        waitForText("Phone number confirmed")
        rule.mainClock.advanceTimeBy(3_000)
        assertEquals(0, continued)                       // no auto-redirect
        rule.onNodeWithText("Continue").performClick()
        assertEquals(1, continued)
    }

    @Test
    fun emailVariantShowsSpamHint() {
        launch(OtpChannel.EMAIL)
        rule.onNodeWithText("Check your email for a code").assertIsDisplayed()
        rule.onNodeWithText("Not in your inbox? Check your Spam or Promotions folder.").assertIsDisplayed()
        rule.onNodeWithText("Change email").assertIsDisplayed()
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `./gradlew :app:testDebugUnitTest --tests "com.example.kirvana.feature.auth.OtpCopyTest" --tests "com.example.kirvana.feature.auth.OtpViewModelTest"`
Expected: FAIL at compile time with `Unresolved reference: OtpCopy`, `OtpViewModel`, `OtpStatus`.

- [ ] **Step 3a: Implement `OtpCopy.kt`**

```kotlin
package com.example.kirvana.feature.auth

import com.example.kirvana.data.auth.MockAuthRepository
import com.example.kirvana.data.auth.OtpChannel

object OtpCopy {
    const val VERIFY = "Verify"
    const val TRY_AGAIN = "Try again"
    const val SEND_NEW_CODE = "Send a new code"
    const val CONTINUE = "Continue"
    const val DIDNT_GET_IT = "Didn't get it?"
    const val RESEND_CODE = "Resend code"
    const val EXPIRED = "This code has expired. For your safety, codes only work for 10 minutes."
    val LOCKED = "That code didn't work ${MockAuthRepository.MAX_TRIES} times. For your safety, send a new code."
    const val SPAM_HINT = "Not in your inbox? Check your Spam or Promotions folder."

    fun title(channel: OtpChannel) = when (channel) {
        OtpChannel.SMS -> "Enter the 6-digit code"
        OtpChannel.EMAIL -> "Check your email for a code"
    }

    /** Followed by the destination in ink/500, then "." */
    fun sentPrefix(channel: OtpChannel) = when (channel) {
        OtpChannel.SMS -> "We sent a text to "
        OtpChannel.EMAIL -> "We sent a 6-digit code to "
    }

    fun changeLabel(channel: OtpChannel) = when (channel) {
        OtpChannel.SMS -> "Change number"
        OtpChannel.EMAIL -> "Change email"
    }

    fun clock(seconds: Int): String = "%d:%02d".format(seconds / 60, seconds % 60)

    fun expiresIn(seconds: Int) = "Code expires in ${clock(seconds)}"

    fun resendIn(seconds: Int) = "Resend in ${clock(seconds)}"

    /** Disabled reason under Verify. Null when all 6 digits are in. */
    fun verifyHint(entered: Int): String? = when (val left = OtpViewModel.OTP_LENGTH - entered) {
        OtpViewModel.OTP_LENGTH -> "Enter all 6 numbers to continue."
        1 -> "1 more number to go."
        in 2 until OtpViewModel.OTP_LENGTH -> "$left more numbers to go."
        else -> null
    }

    fun wrongCode(channel: OtpChannel, triesLeft: Int): String {
        val where = if (channel == OtpChannel.SMS) "texts" else "email"
        val tries = if (triesLeft == 1) "try" else "tries"
        return "That code doesn't match. Check your $where and try again. You have $triesLeft $tries left."
    }

    fun success(channel: OtpChannel) = when (channel) {
        OtpChannel.SMS -> "Phone number confirmed"
        OtpChannel.EMAIL -> "Email confirmed"
    }

    /**
     * Spoken text for the polite live region. The seconds are rounded UP to a 30s bucket, so the text
     * (and therefore the TalkBack announcement) changes at most once every 30 seconds.
     */
    fun announcement(seconds: Int): String {
        if (seconds <= 0) return ""
        val bucket = ((seconds + 29) / 30) * 30
        val m = bucket / 60
        val s = bucket % 60
        val parts = buildList {
            if (m > 0) add(if (m == 1) "1 minute" else "$m minutes")
            if (s > 0) add("$s seconds")
        }
        return "Code expires in ${parts.joinToString(" ")}."
    }
}
```

- [ ] **Step 3b: Implement `OtpViewModel.kt`**

```kotlin
package com.example.kirvana.feature.auth

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.kirvana.core.Clock
import com.example.kirvana.data.auth.AuthRepository
import com.example.kirvana.data.auth.MockAuthRepository
import com.example.kirvana.data.auth.OtpChannel
import com.example.kirvana.data.auth.VerifyResult
import com.example.kirvana.di.appContainer
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface OtpStatus {
    data object Default : OtpStatus
    data object Entering : OtpStatus
    data object Verifying : OtpStatus
    data class Error(val triesLeft: Int) : OtpStatus
    data object Locked : OtpStatus
    data object Expired : OtpStatus
    data object Success : OtpStatus
}

data class OtpUiState(
    val channel: OtpChannel,
    val destination: String,
    val code: String = "",
    val status: OtpStatus = OtpStatus.Default,
    val expiresInSec: Int = 0,
    val resendInSec: Int = 0,
    /** Live-region text. It only changes at 30s boundaries. */
    val announcement: String = "",
    /** Incremented when the field should take focus again (Try again, new code). */
    val focusRequests: Int = 0,
    val sending: Boolean = false,
) {
    val canVerify: Boolean get() = status == OtpStatus.Entering && code.length == OtpViewModel.OTP_LENGTH
    val canResend: Boolean get() = resendInSec == 0 && !sending
    val timersVisible: Boolean
        get() = status == OtpStatus.Default || status == OtpStatus.Entering ||
            status == OtpStatus.Verifying || status is OtpStatus.Error
}

class OtpViewModel(
    val channel: OtpChannel,
    val destination: String,
    private val auth: AuthRepository,
    private val clock: Clock,
    private val handle: SavedStateHandle = SavedStateHandle(),
) : ViewModel() {

    private sealed interface Phase {
        data object Input : Phase
        data object Verifying : Phase
        data class Wrong(val triesLeft: Int) : Phase
        data object Locked : Phase
        data object ServerExpired : Phase
        data object Success : Phase
    }

    private data class Core(
        val code: String,
        val phase: Phase,
        val expiresAtMs: Long,
        val resendAtMs: Long,
        val focusRequests: Int = 0,
        val sending: Boolean = false,
    )

    private val core = MutableStateFlow(restoreCore())

    /** Ticks once a second while someone collects [state]. It stops 5s after the UI goes away. */
    private val ticker = flow {
        while (true) {
            emit(Unit)
            delay(TICK_MS)
        }
    }

    val state: StateFlow<OtpUiState> = combine(core, ticker) { c, _ -> c.toUi(clock.now()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), core.value.toUi(clock.now()))

    fun onCodeChange(raw: String) {
        val status = current().status
        val editable = status == OtpStatus.Default || status == OtpStatus.Entering || status is OtpStatus.Error
        if (!editable) return
        val digits = raw.filter(Char::isDigit).take(OTP_LENGTH)
        handle[KEY_CODE] = digits
        core.update { it.copy(code = digits, phase = Phase.Input) }
    }

    /** Only the user's tap calls this. There is no auto-verify on the 6th digit. */
    fun verify() {
        val snapshot = core.value
        if (!snapshot.toUi(clock.now()).canVerify) return
        core.update { it.copy(phase = Phase.Verifying) }
        viewModelScope.launch {
            val next = when (val result = auth.verifyCode(snapshot.code)) {
                VerifyResult.Success -> Phase.Success
                is VerifyResult.Wrong -> Phase.Wrong(result.triesLeft)
                VerifyResult.Expired -> Phase.ServerExpired
                VerifyResult.Locked -> Phase.Locked
            }
            core.update { it.copy(phase = next) }
        }
    }

    fun tryAgain() {
        if (current().status !is OtpStatus.Error) return
        handle[KEY_CODE] = ""
        core.update { it.copy(code = "", phase = Phase.Input, focusRequests = it.focusRequests + 1) }
    }

    /** "Resend code" link. Only works once the 60s cooldown has passed. */
    fun resend() {
        val ui = current()
        if (!ui.canResend || !ui.timersVisible) return
        reissue()
    }

    /** "Send a new code" CTA for Expired / Locked. */
    fun sendNewCode() {
        val status = current().status
        if (status != OtpStatus.Expired && status != OtpStatus.Locked) return
        reissue()
    }

    private fun reissue() {
        if (core.value.sending) return
        core.update { it.copy(sending = true) }
        viewModelScope.launch {
            auth.sendCode(channel, destination)            // resets tries to 3 in the repository
            val now = clock.now()
            val expiresAt = now + CODE_TTL_MS
            val resendAt = now + RESEND_COOLDOWN_MS
            handle[KEY_EXPIRES_AT] = expiresAt
            handle[KEY_RESEND_AT] = resendAt
            handle[KEY_CODE] = ""
            core.update {
                it.copy(
                    code = "",
                    phase = Phase.Input,
                    expiresAtMs = expiresAt,
                    resendAtMs = resendAt,
                    focusRequests = it.focusRequests + 1,
                    sending = false,
                )
            }
        }
    }

    private fun current(): OtpUiState = core.value.toUi(clock.now())

    private fun restoreCore(): Core {
        val now = clock.now()
        // The code was sent by the previous screen just before navigating here.
        // On recreation, the stored timestamps win, so the countdown doesn't restart.
        val expiresAt = handle.get<Long>(KEY_EXPIRES_AT) ?: (now + CODE_TTL_MS)
        val resendAt = handle.get<Long>(KEY_RESEND_AT) ?: (now + RESEND_COOLDOWN_MS)
        handle[KEY_EXPIRES_AT] = expiresAt
        handle[KEY_RESEND_AT] = resendAt
        return Core(
            code = handle.get<String>(KEY_CODE).orEmpty(),
            phase = Phase.Input,
            expiresAtMs = expiresAt,
            resendAtMs = resendAt,
        )
    }

    private fun Core.toUi(now: Long): OtpUiState {
        val expiresIn = secondsUntil(expiresAtMs, now)
        val resendIn = secondsUntil(resendAtMs, now)
        val phase = phase
        val status = when {
            phase == Phase.Success -> OtpStatus.Success
            phase == Phase.Locked -> OtpStatus.Locked
            phase == Phase.ServerExpired || expiresIn == 0 -> OtpStatus.Expired
            phase == Phase.Verifying -> OtpStatus.Verifying
            phase is Phase.Wrong -> OtpStatus.Error(phase.triesLeft)
            code.isEmpty() -> OtpStatus.Default
            else -> OtpStatus.Entering
        }
        val ui = OtpUiState(
            channel = channel,
            destination = destination,
            code = code,
            status = status,
            expiresInSec = expiresIn,
            resendInSec = resendIn,
            focusRequests = focusRequests,
            sending = sending,
        )
        return ui.copy(announcement = if (ui.timersVisible) OtpCopy.announcement(expiresIn) else "")
    }

    companion object {
        const val OTP_LENGTH = 6
        const val TICK_MS = 1_000L
        const val CODE_TTL_MS = MockAuthRepository.CODE_TTL_MS
        const val RESEND_COOLDOWN_MS = MockAuthRepository.RESEND_COOLDOWN_MS
        private const val KEY_EXPIRES_AT = "otp_expires_at_ms"
        private const val KEY_RESEND_AT = "otp_resend_at_ms"
        private const val KEY_CODE = "otp_code"

        /** Whole seconds remaining, rounded up (599.2s → 600), and never negative. */
        internal fun secondsUntil(targetMs: Long, nowMs: Long): Int {
            val ms = (targetMs - nowMs).coerceAtLeast(0L)
            return ((ms + 999L) / 1_000L).toInt()
        }

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val container = appContainer()
                val handle = createSavedStateHandle()
                val channel = OtpChannel.valueOf(checkNotNull(handle.get<String>("channel")))
                val destination = when (channel) {
                    OtpChannel.SMS -> smsDestination(container.session.country, container.session.phoneDigits)
                    OtpChannel.EMAIL -> container.session.email
                }
                OtpViewModel(channel, destination, container.auth, container.clock, handle)
            }
        }
    }
}
```

- [ ] **Step 3c: Implement `OtpScreen.kt`**

```kotlin
package com.example.kirvana.feature.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Error
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.TimerOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.kirvana.data.auth.OtpChannel
import com.example.kirvana.ui.components.AlertKind
import com.example.kirvana.ui.components.BottomActionBar
import com.example.kirvana.ui.components.InlineAlert
import com.example.kirvana.ui.components.KTopBar
import com.example.kirvana.ui.components.LinkButton
import com.example.kirvana.ui.components.OtpField
import com.example.kirvana.ui.components.OtpVisualState
import com.example.kirvana.ui.components.PrimaryButton
import com.example.kirvana.ui.components.ScreenTitle
import com.example.kirvana.ui.theme.Dimens
import com.example.kirvana.ui.theme.KColors
import com.example.kirvana.ui.theme.KirvanaTheme

@Composable
fun OtpScreen(
    state: OtpUiState,
    onBack: () -> Unit,
    onChangeDestination: () -> Unit,
    onCodeChange: (String) -> Unit,
    onVerify: () -> Unit,
    onTryAgain: () -> Unit,
    onResend: () -> Unit,
    onSendNewCode: () -> Unit,
    onContinue: () -> Unit,
    modifier: Modifier = Modifier,
    focusRequester: FocusRequester = remember { FocusRequester() },
) {
    val status = state.status
    val canType = status == OtpStatus.Default || status == OtpStatus.Entering || status is OtpStatus.Error
    // Focus box 1 on entry, after "Try again" and after a new code is sent.
    LaunchedEffect(state.focusRequests, canType) {
        if (canType) focusRequester.requestFocus()
    }

    Column(modifier.authScreen()) {
        KTopBar(onBack = onBack)
        AuthProgress(visible = status == OtpStatus.Verifying || state.sending)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Dimens.ScreenMargin)
                .padding(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ScreenTitle(OtpCopy.title(state.channel))
                Text(
                    text = buildAnnotatedString {
                        append(OtpCopy.sentPrefix(state.channel))
                        withStyle(SpanStyle(color = KColors.Ink, fontWeight = FontWeight.Medium)) { append(state.destination) }
                        append(".")
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = KColors.OnSurfaceVariant,
                )
                if (status != OtpStatus.Success) {
                    LinkButton(text = OtpCopy.changeLabel(state.channel), onClick = onChangeDestination)
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OtpField(
                    value = state.code,
                    onValueChange = onCodeChange,
                    visualState = status.toVisualState(),
                    focusRequester = focusRequester,
                )
                StatusAlert(state)
            }
            if (state.timersVisible) Timers(state, onResend)
            if (state.channel == OtpChannel.EMAIL && status != OtpStatus.Success) {
                InlineAlert(kind = AlertKind.Info, text = OtpCopy.SPAM_HINT)
            }
        }
        BottomActionBar {
            val fill = Modifier.fillMaxWidth()
            when (status) {
                is OtpStatus.Error -> PrimaryButton(OtpCopy.TRY_AGAIN, onTryAgain, fill)
                OtpStatus.Expired, OtpStatus.Locked -> PrimaryButton(OtpCopy.SEND_NEW_CODE, onSendNewCode, fill)
                OtpStatus.Success -> PrimaryButton(OtpCopy.CONTINUE, onContinue, fill)
                else -> PrimaryButton(
                    text = OtpCopy.VERIFY,
                    onClick = onVerify,
                    modifier = fill,
                    // While Verifying the button stays enabled (the VM ignores taps), so it never shows a disabled pill without a reason.
                    enabled = state.canVerify || status == OtpStatus.Verifying,
                    disabledReason = OtpCopy.verifyHint(state.code.length),
                )
            }
        }
    }
}

private fun OtpStatus.toVisualState(): OtpVisualState = when (this) {
    is OtpStatus.Error -> OtpVisualState.Error
    OtpStatus.Expired, OtpStatus.Locked -> OtpVisualState.Expired
    OtpStatus.Success -> OtpVisualState.Success
    else -> OtpVisualState.Default
}

/** Results are shown as icon + text in a polite live region, never as colour alone. */
@Composable
private fun StatusAlert(state: OtpUiState) {
    when (val s = state.status) {
        is OtpStatus.Error -> InlineAlert(AlertKind.Error, OtpCopy.wrongCode(state.channel, s.triesLeft), icon = Icons.Rounded.Error, liveRegion = true)
        OtpStatus.Expired -> InlineAlert(AlertKind.Warning, OtpCopy.EXPIRED, icon = Icons.Rounded.TimerOff, liveRegion = true)
        OtpStatus.Locked -> InlineAlert(AlertKind.Warning, OtpCopy.LOCKED, icon = Icons.Rounded.Lock, liveRegion = true)
        OtpStatus.Success -> InlineAlert(AlertKind.Success, OtpCopy.success(state.channel), icon = Icons.Rounded.CheckCircle, liveRegion = true)
        else -> Unit
    }
}

@Composable
private fun Timers(state: OtpUiState, onResend: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        // The visible text ticks every second. The semantics (live region) only change every 30s, so TalkBack isn't chatty.
        Row(
            modifier = Modifier.clearAndSetSemantics {
                contentDescription = state.announcement
                liveRegion = LiveRegionMode.Polite
            },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(Icons.Rounded.Schedule, contentDescription = null, tint = KColors.OnSurfaceVariant, modifier = Modifier.size(20.dp))
            Text(OtpCopy.expiresIn(state.expiresInSec), style = MaterialTheme.typography.bodyMedium, color = KColors.OnSurfaceVariant)
        }
        PromptRow(prompt = OtpCopy.DIDNT_GET_IT) {
            if (state.canResend) {
                LinkButton(text = OtpCopy.RESEND_CODE, onClick = onResend)
            } else {
                Text(
                    text = OtpCopy.resendIn(state.resendInSec),
                    modifier = Modifier
                        .heightIn(min = Dimens.MinTouch)
                        .wrapContentHeight(Alignment.CenterVertically)
                        .padding(horizontal = 4.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = KColors.OnDisabled,
                )
            }
        }
    }
}

// ---- Previews ---------------------------------------------------------------

private fun preview(status: OtpStatus, code: String = "", channel: OtpChannel = OtpChannel.SMS, expires: Int = 598, resend: Int = 58) =
    OtpUiState(
        channel = channel,
        destination = if (channel == OtpChannel.SMS) "(555) 012-3456" else "margaret.ellis@gmail.com",
        code = code, status = status, expiresInSec = expires, resendInSec = resend,
        announcement = OtpCopy.announcement(expires),
    )

@Composable
private fun OtpPreviewHost(state: OtpUiState) {
    KirvanaTheme { OtpScreen(state, {}, {}, {}, {}, {}, {}, {}, {}) }
}

@Preview(name = "S-08a Default", showBackground = true, widthDp = 360, heightDp = 800)
@Composable private fun OtpDefaultPreview() = OtpPreviewHost(preview(OtpStatus.Default))

@Preview(name = "S-08b Entering", showBackground = true, widthDp = 360, heightDp = 800)
@Composable private fun OtpEnteringPreview() = OtpPreviewHost(preview(OtpStatus.Entering, "482", expires = 581, resend = 41))

@Preview(name = "S-08c Error", showBackground = true, widthDp = 360, heightDp = 800)
@Composable private fun OtpErrorPreview() = OtpPreviewHost(preview(OtpStatus.Error(2), "482190", expires = 492, resend = 0))

@Preview(name = "S-08d Expired", showBackground = true, widthDp = 360, heightDp = 800)
@Composable private fun OtpExpiredPreview() = OtpPreviewHost(preview(OtpStatus.Expired, expires = 0, resend = 0))

@Preview(name = "S-08e Success", showBackground = true, widthDp = 360, heightDp = 800)
@Composable private fun OtpSuccessPreview() = OtpPreviewHost(preview(OtpStatus.Success, "482735"))

@Preview(name = "S-08f Email", showBackground = true, widthDp = 360, heightDp = 800)
@Composable private fun OtpEmailPreview() = OtpPreviewHost(preview(OtpStatus.Entering, "7", OtpChannel.EMAIL, expires = 590, resend = 50))
```

- [ ] **Step 3d: In `AuthGraph.kt`, replace the `composable(Routes.OTP, …) { StubScreen(...) }` block with the following:**

```kotlin
        composable(Routes.OTP, arguments = listOf(navArgument("channel") { type = NavType.StringType })) {
            val vm: OtpViewModel = viewModel(factory = OtpViewModel.Factory)
            val state by vm.state.collectAsStateWithLifecycle()
            OtpScreen(
                state = state,
                onBack = { nav.popBackStack() },
                onChangeDestination = { nav.popBackStack() },
                onCodeChange = vm::onCodeChange,
                onVerify = vm::verify,
                onTryAgain = vm::tryAgain,
                onResend = vm::resend,
                onSendNewCode = vm::sendNewCode,
                onContinue = { nav.finishAuth() },      // no auto-redirect: only on tap
            )
        }
```

- [ ] **Step 4: Run tests to verify they pass**

Run: `./gradlew :app:testDebugUnitTest --tests "com.example.kirvana.feature.auth.OtpCopyTest" --tests "com.example.kirvana.feature.auth.OtpViewModelTest"`
Expected: PASS (6 + 17 tests).
Run: `./gradlew :app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.example.kirvana.feature.auth.OtpScreenTest`
Expected: PASS (4 tests).

- [ ] **Step 5: Manual check**
- Compare the 6 previews with frames `S-08a`–`S-08f`:
  - six 60dp boxes with an 8dp gap
  - error: every box red with a tinted fill, plus the alert
  - expired: dashed grey boxes and the warning alert with `timer_off`
  - success: green boxes and "Phone number confirmed"
  - email: spam hint in an info alert
- Emulator (phone flow): enter `5550123456` → Send code → OTP.
  - Type `111111` → Verify → error with "2 tries left". "Try again" clears the boxes and the keyboard stays on box 1.
  - Three wrong codes show the locked message and "Send a new code". Tap it: the timers reset to 10:00 and 1:00.
  - Enter `482735` → Verify → success. Nothing happens until you tap Continue → Profile.
- Rotate mid-countdown: the timer continues (it doesn't restart at 10:00). Background the app for 70s and return: Resend is unlocked.
- Wait 60s: "Resend in 0:01" turns into the "Resend code" link.
- TalkBack:
  - The 6 boxes read as ONE field: "Verification code, 3 of 6 digits entered".
  - The timer is announced at most every 30s (e.g. "Code expires in 9 minutes 30 seconds.") and never every second.
  - The error and success results are announced.
- At 200% font scale: "Didn't get it? Resend in 0:58" wraps, the boxes keep their 60dp min height, and nothing is clipped.
- SMS autofill: on a device with Autofill enabled, the code suggestion chip fills all 6 boxes (from `OtpField`'s `ContentType.SmsOtpCode`).

- [ ] **Step 6: Commit**
```bash
git add app/src/main/java/com/example/kirvana/feature/auth app/src/test/java/com/example/kirvana/feature/auth/OtpCopyTest.kt app/src/test/java/com/example/kirvana/feature/auth/OtpViewModelTest.kt app/src/androidTest/java/com/example/kirvana/feature/auth/OtpScreenTest.kt
git commit -m "feat(auth): add OTP verification with restorable timers, lock and live-region status"
```

---

### Task 14: Forgot password and Check your email

**Screens:** S-09a, S-09b

**Files:**
- Create: `app/src/main/java/com/example/kirvana/feature/auth/PasswordResetViewModel.kt`
- Create: `app/src/main/java/com/example/kirvana/feature/auth/ForgotPasswordScreen.kt`
- Create: `app/src/main/java/com/example/kirvana/feature/auth/CheckEmailScreen.kt` (screen + `CheckEmailRoute` + `Context.openEmailApp()`)
- Create (only if Phase 0 did not add it): `app/src/main/res/drawable/ic_mark_email_unread.xml`
- Modify: `app/src/main/java/com/example/kirvana/feature/auth/AuthGraph.kt` (final version shown in full below)
- Test: `app/src/test/java/com/example/kirvana/feature/auth/PasswordResetViewModelTest.kt`
- Test: `app/src/androidTest/java/com/example/kirvana/feature/auth/PasswordResetScreensTest.kt`

**Interfaces:**
- Consumes:
  - `AuthRepository.sendPasswordReset`, `EmailValidator`, `EmailError`
  - `Routes.FORGOT_PASSWORD` (`email` query arg), `Routes.CHECK_EMAIL` (`email` path arg), `Routes.checkEmail(email)`
  - `LocalSnackbarHostState` (`com.example.kirvana.navigation`)
  - `SpotIllustration(symbol, badge, modifier, size)`, `KTopBar(navIcon, navContentDescription)`, `SecondaryButton`, `LinkButton`, `PrimaryButton`, `BottomActionBar`, `KTextField`
  - `PromptRow`, `authScreen()`, `AuthProgress` (Task 10)
- Produces:
  ```kotlin
  data class PasswordResetUiState(email: String = "", emailError: EmailError? = null, sending: Boolean = false) { val emailStatus: FieldStatus; val emailErrorMessage: String? }
  sealed interface PasswordResetEvent { data class LinkSent(val email: String); data object SentAgain }
  class PasswordResetViewModel(auth: AuthRepository, handle: SavedStateHandle) : ViewModel {
      val state: StateFlow<PasswordResetUiState>; val events: Flow<PasswordResetEvent>
      fun onEmailChange(String); fun onEmailBlur(); fun sendLink(); fun resend(); companion object { val Factory } }
  @Composable fun ForgotPasswordScreen(state, onBack, onEmailChange, onEmailBlur, onSend, onBackToLogIn, modifier)
  @Composable fun CheckEmailScreen(email, onClose, onResend, onOpenEmailApp, onBackToLogIn, modifier)
  @Composable internal fun CheckEmailRoute(vm: PasswordResetViewModel, onBackToLogIn: () -> Unit)
  internal fun Context.openEmailApp(): Boolean
  ```

**Acceptance (from spec):**
- **S-09a:**
  - Top bar with back and the title "Reset password". Title "Forgot your password?", body "No problem. Enter the email you signed up with and we'll send you a link to make a new one.".
  - The Email field is **pre-filled** from the log-in screen through the route argument. It uses the same blur rules.
  - "Send reset link" (primary) → `sendPasswordReset` → `checkEmail(email)`. "Back to log in" (text link) → `popBackStack(LOGIN, false)`.
- **S-09b:**
  - A full screen, not a toast. Close (X) is at the top left, labelled "Close". It shows a `SpotIllustration` (176dp, `mark_email_unread` + `key` badge) and "Check your email".
  - The body is "We sent a reset link to **margaret.ellis@gmail.com**. The link works for 30 minutes.". It shows the same message whether or not the email exists.
  - "Didn't get it? Resend email" → snackbar "Email sent again" (through `LocalSnackbarHostState`).
  - "Open email app" (primary) → `Intent(ACTION_MAIN).addCategory(CATEGORY_APP_EMAIL)`. If there is no app, the snackbar reads "No email app found".
  - "Back to log in" (outlined secondary) and Close → `popBackStack(LOGIN, false)`.

- [ ] **Step 1: Write the failing test**

`app/src/test/java/com/example/kirvana/feature/auth/PasswordResetViewModelTest.kt`
```kotlin
package com.example.kirvana.feature.auth

import androidx.lifecycle.SavedStateHandle
import com.example.kirvana.data.auth.MockAuthRepository
import com.example.kirvana.domain.validation.EmailError
import com.example.kirvana.testutil.FakeClock
import com.example.kirvana.testutil.MainDispatcherRule
import com.example.kirvana.ui.components.FieldStatus
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PasswordResetViewModelTest {

    @get:Rule val mainRule = MainDispatcherRule()

    private fun vm(email: String? = null) = PasswordResetViewModel(
        MockAuthRepository(FakeClock()),
        SavedStateHandle(if (email == null) emptyMap() else mapOf("email" to email)),
    )

    private fun TestScope.events(vm: PasswordResetViewModel): MutableList<PasswordResetEvent> {
        val list = mutableListOf<PasswordResetEvent>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.events.toList(list) }
        return list
    }

    @Test fun `email is prefilled from the route argument`() =
        assertEquals("margaret.ellis@gmail.com", vm("margaret.ellis@gmail.com").state.value.email)

    @Test fun `missing argument means empty email`() = assertEquals("", vm().state.value.email)

    @Test fun `no error while typing, error on blur`() {
        val v = vm()
        v.onEmailChange("margaret.ellis@gmail")
        assertNull(v.state.value.emailError)
        v.onEmailBlur()
        assertTrue(v.state.value.emailError is EmailError.MissingEnding)
        assertEquals(FieldStatus.Error, v.state.value.emailStatus)
    }

    @Test fun `sendLink with an invalid email shows the error and sends nothing`() = runTest {
        val v = vm("margaret.ellis@gmail")
        val events = events(v)
        v.sendLink()
        advanceUntilIdle()
        assertTrue(v.state.value.emailError != null)
        assertTrue(events.isEmpty())
    }

    @Test fun `sendLink with a valid email emits LinkSent`() = runTest {
        val v = vm("margaret.ellis@gmail.com")
        val events = events(v)
        v.sendLink()
        assertTrue(v.state.value.sending)
        advanceUntilIdle()
        assertEquals(listOf<PasswordResetEvent>(PasswordResetEvent.LinkSent("margaret.ellis@gmail.com")), events)
        assertEquals(false, v.state.value.sending)
    }

    @Test fun `resend emits SentAgain`() = runTest {
        val v = vm("margaret.ellis@gmail.com")
        val events = events(v)
        v.resend()
        advanceUntilIdle()
        assertEquals(listOf<PasswordResetEvent>(PasswordResetEvent.SentAgain), events)
    }
}
```

`app/src/androidTest/java/com/example/kirvana/feature/auth/PasswordResetScreensTest.kt`
```kotlin
package com.example.kirvana.feature.auth

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.lifecycle.SavedStateHandle
import com.example.kirvana.core.SystemClock
import com.example.kirvana.data.auth.MockAuthRepository
import com.example.kirvana.navigation.LocalSnackbarHostState
import com.example.kirvana.ui.theme.KirvanaTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class PasswordResetScreensTest {

    @get:Rule val rule = createComposeRule()

    private fun resetVm() = PasswordResetViewModel(
        MockAuthRepository(SystemClock, latencyMs = 0),
        SavedStateHandle(mapOf("email" to "margaret.ellis@gmail.com")),
    )

    @Test
    fun forgotPasswordShowsPrefilledEmail() {
        rule.setContent {
            KirvanaTheme {
                ForgotPasswordScreen(
                    state = PasswordResetUiState(email = "margaret.ellis@gmail.com"),
                    onBack = {}, onEmailChange = {}, onEmailBlur = {}, onSend = {}, onBackToLogIn = {},
                )
            }
        }
        rule.onNodeWithText("Forgot your password?").assertIsDisplayed()
        rule.onNodeWithText("margaret.ellis@gmail.com").assertIsDisplayed()
        rule.onNodeWithText("Send reset link").assertIsDisplayed()
        rule.onNodeWithText("Back to log in").assertIsDisplayed()
    }

    @Test
    fun resendEmailShowsSnackbar() {
        val host = SnackbarHostState()
        val vm = resetVm()
        rule.setContent {
            KirvanaTheme {
                CompositionLocalProvider(LocalSnackbarHostState provides host) {
                    Box {
                        CheckEmailRoute(vm = vm, onBackToLogIn = {})
                        SnackbarHost(host)
                    }
                }
            }
        }
        rule.onNodeWithText("Check your email").assertIsDisplayed()
        rule.onNodeWithText("Resend email").performClick()
        rule.waitUntil(5_000) { rule.onAllNodesWithText("Email sent again").fetchSemanticsNodes().isNotEmpty() }
    }

    @Test
    fun closeAndBackToLogInBothReturn() {
        var back = 0
        rule.setContent {
            KirvanaTheme {
                CompositionLocalProvider(LocalSnackbarHostState provides SnackbarHostState()) {
                    CheckEmailRoute(vm = resetVm(), onBackToLogIn = { back++ })
                }
            }
        }
        rule.onNodeWithContentDescription("Close").performClick()
        rule.onNodeWithText("Back to log in").performClick()
        assertEquals(2, back)
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `./gradlew :app:testDebugUnitTest --tests "com.example.kirvana.feature.auth.PasswordResetViewModelTest"`
Expected: FAIL at compile time with `Unresolved reference: PasswordResetViewModel`.

- [ ] **Step 3a: Implement `PasswordResetViewModel.kt`.** One class serves both destinations, and each destination gets its own back-stack-scoped instance that reads `email` from its route arguments.

```kotlin
package com.example.kirvana.feature.auth

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.kirvana.data.auth.AuthRepository
import com.example.kirvana.di.appContainer
import com.example.kirvana.domain.validation.EmailError
import com.example.kirvana.domain.validation.EmailValidator
import com.example.kirvana.ui.components.FieldStatus
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PasswordResetUiState(
    val email: String = "",
    val emailError: EmailError? = null,
    val sending: Boolean = false,
) {
    val emailStatus: FieldStatus get() = if (emailError != null) FieldStatus.Error else FieldStatus.Default
    val emailErrorMessage: String? get() = emailError?.let(EmailValidator::message)
}

sealed interface PasswordResetEvent {
    data class LinkSent(val email: String) : PasswordResetEvent
    data object SentAgain : PasswordResetEvent
}

class PasswordResetViewModel(
    private val auth: AuthRepository,
    handle: SavedStateHandle,
) : ViewModel() {

    private val _state = MutableStateFlow(PasswordResetUiState(email = handle.get<String>(ARG_EMAIL).orEmpty()))
    val state: StateFlow<PasswordResetUiState> = _state.asStateFlow()

    private val _events = Channel<PasswordResetEvent>(Channel.BUFFERED)
    val events: Flow<PasswordResetEvent> = _events.receiveAsFlow()

    fun onEmailChange(value: String) {
        val email = value.filterNot(Char::isWhitespace)
        _state.update { s -> s.copy(email = email, emailError = if (s.emailError != null) EmailValidator.validate(email) else null) }
    }

    fun onEmailBlur() {
        _state.update { s -> s.copy(emailError = if (s.email.isEmpty()) null else EmailValidator.validate(s.email)) }
    }

    /** The user pressed Send, so showing the validation result now counts as after the action, not mid-typing. */
    fun sendLink() {
        val s = _state.value
        if (s.sending) return
        val error = EmailValidator.validate(s.email)
        if (error != null) {
            _state.update { it.copy(emailError = error) }
            return
        }
        _state.update { it.copy(sending = true) }
        viewModelScope.launch {
            auth.sendPasswordReset(s.email)       // always succeeds: same message whether or not the email exists
            _state.update { it.copy(sending = false) }
            _events.send(PasswordResetEvent.LinkSent(s.email))
        }
    }

    fun resend() {
        val email = _state.value.email
        viewModelScope.launch {
            auth.sendPasswordReset(email)
            _events.send(PasswordResetEvent.SentAgain)
        }
    }

    companion object {
        const val ARG_EMAIL = "email"

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer { PasswordResetViewModel(appContainer().auth, createSavedStateHandle()) }
        }
    }
}
```

- [ ] **Step 3b: Implement `ForgotPasswordScreen.kt` (S-09a)**

```kotlin
package com.example.kirvana.feature.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.kirvana.ui.components.BottomActionBar
import com.example.kirvana.ui.components.KTextField
import com.example.kirvana.ui.components.KTopBar
import com.example.kirvana.ui.components.LinkButton
import com.example.kirvana.ui.components.PrimaryButton
import com.example.kirvana.ui.components.ScreenTitle
import com.example.kirvana.ui.theme.Dimens
import com.example.kirvana.ui.theme.KColors
import com.example.kirvana.ui.theme.KirvanaTheme

@Composable
fun ForgotPasswordScreen(
    state: PasswordResetUiState,
    onBack: () -> Unit,
    onEmailChange: (String) -> Unit,
    onEmailBlur: () -> Unit,
    onSend: () -> Unit,
    onBackToLogIn: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.authScreen()) {
        KTopBar(onBack = onBack, title = "Reset password")
        AuthProgress(visible = state.sending)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(start = Dimens.ScreenMargin, end = Dimens.ScreenMargin, top = 8.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ScreenTitle("Forgot your password?")
                Text(
                    text = "No problem. Enter the email you signed up with and we'll send you a link to make a new one.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = KColors.OnSurfaceVariant,
                )
            }
            KTextField(
                value = state.email,
                onValueChange = onEmailChange,
                label = "Email",
                status = state.emailStatus,
                errorMessage = state.emailErrorMessage,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Done),
                onFocusLost = onEmailBlur,
            )
        }
        BottomActionBar {
            PrimaryButton(text = "Send reset link", onClick = onSend, modifier = Modifier.fillMaxWidth())
            LinkButton(text = "Back to log in", onClick = onBackToLogIn, modifier = Modifier.align(Alignment.CenterHorizontally))
        }
    }
}

@Preview(name = "S-09a Forgot password", showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun ForgotPasswordPreview() {
    KirvanaTheme {
        ForgotPasswordScreen(PasswordResetUiState(email = "margaret.ellis@gmail.com"), {}, {}, {}, {}, {})
    }
}
```

- [ ] **Step 3c: Add the `mark_email_unread` vector.** Check first: `ls app/src/main/res/drawable/ic_mark_email_unread.xml`. If it is missing, go to Android Studio → File → New → Vector Asset → Clip art → Material Symbols **Rounded**, search `mark_email_unread`, weight 400, fill 0, 24dp. Name it `ic_mark_email_unread` and Finish. (The contract says to use Vector Assets for symbols that have no `Icons.Rounded` equivalent. Adding files is allowed, but don't edit existing `ic_*`.)

- [ ] **Step 3d: Implement `CheckEmailScreen.kt` (S-09b)**

```kotlin
package com.example.kirvana.feature.auth

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.kirvana.R
import com.example.kirvana.navigation.LocalSnackbarHostState
import com.example.kirvana.ui.components.BottomActionBar
import com.example.kirvana.ui.components.KTopBar
import com.example.kirvana.ui.components.LinkButton
import com.example.kirvana.ui.components.PrimaryButton
import com.example.kirvana.ui.components.SecondaryButton
import com.example.kirvana.ui.components.SpotIllustration
import com.example.kirvana.ui.theme.Dimens
import com.example.kirvana.ui.theme.KColors
import com.example.kirvana.ui.theme.KirvanaTheme
import kotlinx.coroutines.launch

@Composable
fun CheckEmailScreen(
    email: String,
    onClose: () -> Unit,
    onResend: () -> Unit,
    onOpenEmailApp: () -> Unit,
    onBackToLogIn: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.authScreen()) {
        KTopBar(onBack = onClose, navIcon = Icons.Rounded.Close, navContentDescription = "Close")
        BoxWithConstraints(Modifier.weight(1f)) {
            // Vertically centred when it fits, scrollable at 200% text.
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .heightIn(min = maxHeight)
                    .padding(horizontal = Dimens.ScreenMargin),
                verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                SpotIllustration(
                    symbol = ImageVector.vectorResource(R.drawable.ic_mark_email_unread),
                    badge = Icons.Rounded.Key,
                    size = 176.dp,
                    modifier = Modifier.padding(bottom = 16.dp),
                )
                Text(
                    text = "Check your email",
                    style = MaterialTheme.typography.headlineLarge,
                    color = KColors.Ink,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.semantics { heading() },
                )
                Text(
                    text = buildAnnotatedString {
                        append("We sent a reset link to ")
                        withStyle(SpanStyle(color = KColors.Ink, fontWeight = FontWeight.Medium)) { append(email) }
                        append(". The link works for 30 minutes.")
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = KColors.OnSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                PromptRow(prompt = "Didn't get it?", centered = true, modifier = Modifier.fillMaxWidth()) {
                    LinkButton(text = "Resend email", onClick = onResend)
                }
            }
        }
        BottomActionBar {
            PrimaryButton(text = "Open email app", onClick = onOpenEmailApp, modifier = Modifier.fillMaxWidth())
            SecondaryButton(text = "Back to log in", onClick = onBackToLogIn, modifier = Modifier.fillMaxWidth())
        }
    }
}

/** Holds the side effects (snackbars, Intent) so that [CheckEmailScreen] stays stateless. The graph and tests call this. */
@Composable
internal fun CheckEmailRoute(vm: PasswordResetViewModel, onBackToLogIn: () -> Unit) {
    val state by vm.state.collectAsStateWithLifecycle()
    val snackbar = LocalSnackbarHostState.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    LaunchedEffect(vm) {
        vm.events.collect { event ->
            if (event is PasswordResetEvent.SentAgain) snackbar.showSnackbar("Email sent again")
        }
    }
    CheckEmailScreen(
        email = state.email,
        onClose = onBackToLogIn,
        onResend = vm::resend,
        onOpenEmailApp = {
            if (!context.openEmailApp()) scope.launch { snackbar.showSnackbar("No email app found") }
        },
        onBackToLogIn = onBackToLogIn,
    )
}

/** Opens the user's email inbox app. Returns false when no app handles CATEGORY_APP_EMAIL. */
internal fun Context.openEmailApp(): Boolean = try {
    startActivity(
        Intent(Intent.ACTION_MAIN)
            .addCategory(Intent.CATEGORY_APP_EMAIL)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
    )
    true
} catch (e: ActivityNotFoundException) {
    false
}

@Preview(name = "S-09b Check email", showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun CheckEmailPreview() {
    KirvanaTheme { CheckEmailScreen("margaret.ellis@gmail.com", {}, {}, {}, {}) }
}
```

- [ ] **Step 3e: Final `AuthGraph.kt` (full file, replacing everything)**

```kotlin
package com.example.kirvana.feature.auth

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalUriHandler
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.navArgument
import com.example.kirvana.data.auth.OtpChannel
import com.example.kirvana.data.auth.SocialProvider
import com.example.kirvana.navigation.MainTab
import com.example.kirvana.navigation.Routes
import com.example.kirvana.navigation.enterMain
import com.example.kirvana.navigation.finishAuth

private const val TERMS_URL = "https://kirvana.example/terms"
private const val PRIVACY_URL = "https://kirvana.example/privacy"

fun NavGraphBuilder.authGraph(nav: NavHostController) {
    navigation(route = Routes.AUTH_GRAPH, startDestination = Routes.CREATE_ACCOUNT) {

        composable(Routes.CREATE_ACCOUNT) { entry ->
            val vm = authViewModel(nav, entry)
            val state by vm.state.collectAsStateWithLifecycle()
            AuthEventsEffect(vm, nav)
            val uriHandler = LocalUriHandler.current
            CreateAccountScreen(
                socialLoading = state.socialLoading,
                onBack = { nav.popBackStack() },
                onGoogle = { vm.signInWith(SocialProvider.GOOGLE) },
                onApple = { vm.signInWith(SocialProvider.APPLE) },
                onEmail = { nav.navigate(Routes.EMAIL_SIGNUP) },
                onPhone = { nav.navigate(Routes.PHONE) },
                onLogIn = { nav.navigate(Routes.LOGIN) { launchSingleTop = true } },
                onTerms = { uriHandler.openUri(TERMS_URL) },
                onPrivacy = { uriHandler.openUri(PRIVACY_URL) },
            )
        }

        composable(Routes.LOGIN) { entry ->
            val vm = authViewModel(nav, entry)
            val state by vm.state.collectAsStateWithLifecycle()
            AuthEventsEffect(vm, nav)
            LoginScreen(
                state = state,
                onBack = { nav.popBackStack() },
                onEmailChange = vm::onEmailChange,
                onEmailBlur = vm::onEmailBlur,
                onPasswordChange = vm::onPasswordChange,
                onForgotPassword = { nav.navigate(Routes.forgotPassword(state.email)) },
                onLogIn = vm::logIn,
                onGoogle = { vm.signInWith(SocialProvider.GOOGLE) },
                onApple = { vm.signInWith(SocialProvider.APPLE) },
                onPhone = { nav.navigate(Routes.PHONE) },
                onCreateAccount = {
                    nav.navigate(Routes.CREATE_ACCOUNT) { popUpTo(Routes.LOGIN) { inclusive = true } }
                },
            )
        }

        composable(Routes.EMAIL_SIGNUP) { entry ->
            val vm = authViewModel(nav, entry)
            val state by vm.state.collectAsStateWithLifecycle()
            AuthEventsEffect(vm, nav)
            EmailSignUpScreen(
                state = state,
                onBack = { nav.popBackStack() },
                onEmailChange = vm::onEmailChange,
                onEmailBlur = vm::onEmailBlur,
                onPasswordChange = vm::onPasswordChange,
                onCreateAccount = vm::createAccount,
            )
        }

        composable(Routes.PHONE) { entry ->
            val vm = authViewModel(nav, entry)
            val state by vm.state.collectAsStateWithLifecycle()
            AuthEventsEffect(vm, nav)
            var pickerOpen by rememberSaveable { mutableStateOf(false) }
            var query by rememberSaveable { mutableStateOf("") }
            PhoneScreen(
                state = state,
                pickerOpen = pickerOpen,
                countryQuery = query,
                onBack = { nav.popBackStack() },
                onPhoneChange = vm::onPhoneChange,
                onOpenCountryPicker = { pickerOpen = true },
                onCountryQueryChange = { query = it },
                onCountrySelected = vm::onCountrySelected,
                onDismissCountryPicker = { pickerOpen = false; query = "" },
                onSendCode = vm::sendSmsCode,
            )
        }

        composable(Routes.OTP, arguments = listOf(navArgument("channel") { type = NavType.StringType })) {
            val vm: OtpViewModel = viewModel(factory = OtpViewModel.Factory)
            val state by vm.state.collectAsStateWithLifecycle()
            OtpScreen(
                state = state,
                onBack = { nav.popBackStack() },
                onChangeDestination = { nav.popBackStack() },
                onCodeChange = vm::onCodeChange,
                onVerify = vm::verify,
                onTryAgain = vm::tryAgain,
                onResend = vm::resend,
                onSendNewCode = vm::sendNewCode,
                onContinue = { nav.finishAuth() },
            )
        }

        composable(
            Routes.FORGOT_PASSWORD,
            arguments = listOf(navArgument(PasswordResetViewModel.ARG_EMAIL) { type = NavType.StringType; defaultValue = "" }),
        ) {
            val vm: PasswordResetViewModel = viewModel(factory = PasswordResetViewModel.Factory)
            val state by vm.state.collectAsStateWithLifecycle()
            LaunchedEffect(vm) {
                vm.events.collect { event ->
                    if (event is PasswordResetEvent.LinkSent) nav.navigate(Routes.checkEmail(event.email))
                }
            }
            ForgotPasswordScreen(
                state = state,
                onBack = { nav.popBackStack() },
                onEmailChange = vm::onEmailChange,
                onEmailBlur = vm::onEmailBlur,
                onSend = vm::sendLink,
                onBackToLogIn = { nav.backToLogIn() },
            )
        }

        composable(
            Routes.CHECK_EMAIL,
            arguments = listOf(navArgument(PasswordResetViewModel.ARG_EMAIL) { type = NavType.StringType }),
        ) {
            val vm: PasswordResetViewModel = viewModel(factory = PasswordResetViewModel.Factory)
            CheckEmailRoute(vm = vm, onBackToLogIn = { nav.backToLogIn() })
        }
    }
}

/** Graph-scoped AuthViewModel: one instance is shared by every destination inside `auth`. */
@Composable
private fun authViewModel(nav: NavHostController, entry: NavBackStackEntry): AuthViewModel {
    val parentEntry = remember(entry) { nav.getBackStackEntry(Routes.AUTH_GRAPH) }
    return viewModel(parentEntry, factory = AuthViewModel.Factory)
}

/** Collects one-shot navigation events while this destination is on screen. */
@Composable
private fun AuthEventsEffect(vm: AuthViewModel, nav: NavHostController) {
    LaunchedEffect(vm) {
        vm.events.collect { event ->
            when (event) {
                AuthEvent.LoggedIn -> nav.enterMain(MainTab.HOME)
                AuthEvent.SocialSignedIn -> nav.finishAuth()
                AuthEvent.EmailCodeSent -> nav.navigate(Routes.otp(OtpChannel.EMAIL))
                AuthEvent.SmsCodeSent -> nav.navigate(Routes.otp(OtpChannel.SMS))
            }
        }
    }
}

/** Contract edge: popBackStack(LOGIN, false). Falls back to opening LOGIN if it is somehow not on the stack. */
private fun NavHostController.backToLogIn() {
    if (!popBackStack(Routes.LOGIN, inclusive = false)) navigate(Routes.LOGIN)
}
```

- [ ] **Step 4: Run tests to verify they pass**

Run: `./gradlew :app:testDebugUnitTest --tests "com.example.kirvana.feature.auth.*"`
Expected: PASS. That is every Track B JVM test: AuthViewModelTest, EmailSignUpTest, PhoneFormattingTest, OtpCopyTest, OtpViewModelTest and PasswordResetViewModelTest.
Run: `./gradlew :app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.package=com.example.kirvana.feature.auth`
Expected: PASS. That is LoginScreenTest, EmailSignUpScreenTest, PhoneScreenTest, OtpScreenTest and PasswordResetScreensTest.

- [ ] **Step 5: Manual check**
- Compare `ForgotPasswordPreview` with `S-09a Forgot password`: "Reset password" in the top bar, the pinned "Send reset link" button, and the "Back to log in" text link below it.
- Compare `CheckEmailPreview` with `S-09b Check email`:
  - X at the top left
  - 176dp disc with the envelope and the ink `key` badge top right
  - centred copy with the email in ink 500
  - "Open email app" primary and "Back to log in" outlined
- Emulator flow:
  - Log in → type `margaret.ellis@gmail.com` → "Forgot password?" → the email is pre-filled.
  - Clear the email and press "Send reset link": the error is shown.
  - Enter a valid email and send: you reach Check email.
  - "Resend email" shows the snackbar "Email sent again".
  - "Open email app" opens Gmail. On an emulator without a mail app, the snackbar reads "No email app found".
  - X and "Back to log in" both return to Log in with the email still filled in.
- TalkBack: X reads "Close". "Check your email" is a heading. Snackbars are announced.
- At 200% font scale the content scrolls, the illustration stays centred, and the buttons stay pinned.

- [ ] **Step 6: Commit**
```bash
git add app/src/main/java/com/example/kirvana/feature/auth app/src/main/res/drawable/ic_mark_email_unread.xml app/src/test/java/com/example/kirvana/feature/auth/PasswordResetViewModelTest.kt app/src/androidTest/java/com/example/kirvana/feature/auth/PasswordResetScreensTest.kt
git commit -m "feat(auth): add forgot password and check email screens; finalize auth graph"
```


## Track C — Profile & Permissions (S-10a → S-14)

Track C delivers the post-auth onboarding: the 4-step profile (S-10a–d), the location pre-permission screen with the ZIP fallback (S-11), privacy consent and its "Learn more" detail screens (S-12a/b), the notification pre-permission screen (S-13) and the "All set" hand-off into the main tabs (S-14).
Task 15 (`feature/profile`) can run in parallel with Tasks 16–18. Tasks 16 → 17 → 18 run **in order**, because each one rewrites `feature/permissions/PermissionsGraph.kt`.
Track C adds two `<uses-permission>` lines to `AndroidManifest.xml` (Tasks 16 and 18) and two vector icons (`ic_emergency`, `ic_lab_research`). Track C changes no other shared file.

---

### Task 15: Profile setup, 4 steps (Name / Age / Sex / Language)

**Screens:** S-10a, S-10b, S-10c, S-10d

**Files:**
- Create: `app/src/main/java/com/example/kirvana/feature/profile/ProfileViewModel.kt`
- Create: `app/src/main/java/com/example/kirvana/feature/profile/ProfileScreen.kt`
- Modify (replace stub, keep signature): `app/src/main/java/com/example/kirvana/feature/profile/ProfileGraph.kt`
- Test: `app/src/test/java/com/example/kirvana/feature/profile/ProfileViewModelTest.kt`
- Test: `app/src/androidTest/java/com/example/kirvana/feature/profile/ProfileScreenTest.kt`

**Interfaces:**
- Consumes:
  - `com.example.kirvana.data.session.SessionStore` (`profile: StateFlow<UserProfile>`, `updateProfile(transform)`)
  - `com.example.kirvana.data.model.{UserProfile, AgeRange, Sex, AppLanguage}` incl. `AppLanguage.fromLocale(Locale)` and `UserProfile.displayName`
  - `com.example.kirvana.di.appContainer` (`CreationExtras.appContainer()`)
  - `com.example.kirvana.core.rememberAnimationsEnabled()`
  - `com.example.kirvana.ui.components.{KTopBar, ProfileStepper, KTextField, SelectionTile, RadioRow, InlineAlert, AlertKind, BottomActionBar, PrimaryButton}`
  - `com.example.kirvana.ui.theme.{KColors, KirvanaTheme}`
  - `com.example.kirvana.navigation.Routes.{PROFILE, LOCATION}`
- Produces:
  - `data class ProfileUiState(step, firstName, lastName, nickname, ageRange, sex, language)` with `canContinue`, `disabledReason`, `isLastStep`, `ctaLabel`
  - `class ProfileViewModel(session: SessionStore, defaultLanguage: AppLanguage = AppLanguage.fromLocale(Locale.getDefault())) : ViewModel` with `state: StateFlow<ProfileUiState>`, `onFirstNameChange/onLastNameChange/onNicknameChange(String)`, `onAgeSelect(AgeRange)`, `onSexSelect(Sex)`, `onLanguageSelect(AppLanguage)`, `next(): Boolean`, `back(): Boolean`, `finish(): Boolean`, `companion object { const val STEP_COUNT = 4; val Factory }`
  - `@Composable fun ProfileScreen(...)` (stateless) and `@Composable internal fun ProfileRoute(vm, onExit, onFinished)`
  - `fun NavGraphBuilder.profileGraph(nav: NavHostController)`: same signature as the stub. On finish it navigates to `Routes.LOCATION`.

**Acceptance (from spec):**
- The top bar has the title "Your profile" and a Back button. `ProfileStepper` shows the current step (1–4): finished steps show a check, and the current step is bold.
- S-10a: "What should we call you?" / "Your doctor sees your full name. We use your nickname in the app." Fields: "First name", "Last name", "Nickname (optional)". Required is the default, so only the optional field is marked. Names use Words capitalisation. The keyboard action is Next on first and last name, and Done on nickname.
- S-10b: "What's your age range?" / "Age is one of the biggest factors in heart health." Six `SelectionTile`s (Under 40, 40–49, 50–59, 60–69, 70–79, 80 or older) sit in a 2-column grid inside a `selectableGroup`. The grid falls back to 1 column when `fontScale ≥ 1.5f`.
- S-10c: "What sex were you assigned at birth?". The Info `InlineAlert` "Heart disease can show different signs in men and women. This helps us use the right medical guidelines." comes **before** the four `RadioRow`s (Female / Male / Intersex / I'd rather not say). The footnote "You can add your gender identity later in Account." follows them.
- S-10d: "Which language do you prefer?" / "We'll use it in the app and offer interpreters for doctor visits." Six `RadioRow`s use `AppLanguage.label`, and the language is pre-selected from the device locale.
- The CTA reads "Continue" on steps 1–3 and "Finish profile" on step 4, then goes to LOCATION. A disabled CTA always shows a reason:
  - step 1: "Enter your first and last name to continue."
  - step 2: "Choose your age range to continue."
  - step 3: "Choose an option to continue."
- Back (top bar or system) goes to the previous step. On step 1 it pops the screen.
- Step changes animate (slide + fade) and do not animate when Remove animations is on.
- `finish()` writes the trimmed profile to `SessionStore`. A blank nickname is stored as `null`, so `displayName` falls back to the first name.

- [ ] **Step 1: Write the failing test**

`app/src/test/java/com/example/kirvana/feature/profile/ProfileViewModelTest.kt`
```kotlin
package com.example.kirvana.feature.profile

import com.example.kirvana.data.model.AgeRange
import com.example.kirvana.data.model.AppLanguage
import com.example.kirvana.data.model.Sex
import com.example.kirvana.data.model.UserProfile
import com.example.kirvana.data.session.SessionStore
import java.util.Locale
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ProfileViewModelTest {

    private val originalLocale: Locale = Locale.getDefault()

    @After
    fun restoreLocale() {
        Locale.setDefault(originalLocale)
    }

    private fun vm(session: SessionStore = SessionStore(), language: AppLanguage = AppLanguage.EN) =
        ProfileViewModel(session, language)

    private fun ProfileViewModel.fillName(first: String = "Margaret", last: String = "Ellis", nick: String = "") {
        onFirstNameChange(first)
        onLastNameChange(last)
        onNicknameChange(nick)
    }

    /** Moves a fresh VM to [step] with valid answers on every earlier step. */
    private fun ProfileViewModel.advanceTo(step: Int, nick: String = "Maggie") {
        fillName(nick = nick)
        if (step >= 2) assertTrue(next())
        if (step >= 3) { onAgeSelect(AgeRange.AGE_60_69); assertTrue(next()) }
        if (step >= 4) { onSexSelect(Sex.FEMALE); assertTrue(next()) }
    }

    @Test
    fun startsOnStepOneWithContinueDisabledAndReason() {
        val s = vm().state.value
        assertEquals(1, s.step)
        assertFalse(s.canContinue)
        assertEquals("Enter your first and last name to continue.", s.disabledReason)
        assertEquals("Continue", s.ctaLabel)
    }

    @Test
    fun nameStepNeedsBothFirstAndLastName() {
        val vm = vm()
        vm.onFirstNameChange("Margaret")
        assertFalse(vm.state.value.canContinue)
        vm.onLastNameChange("   ")
        assertFalse(vm.state.value.canContinue)
        vm.onLastNameChange("Ellis")
        assertTrue(vm.state.value.canContinue)
        assertNull(vm.state.value.disabledReason)
    }

    @Test
    fun nicknameIsOptional() {
        val vm = vm()
        vm.fillName(nick = "")
        assertTrue(vm.state.value.canContinue)
    }

    @Test
    fun nextIsBlockedWhileStepIsInvalid() {
        val vm = vm()
        assertFalse(vm.next())
        assertEquals(1, vm.state.value.step)
        vm.fillName()
        assertTrue(vm.next())
        assertEquals(2, vm.state.value.step)
    }

    @Test
    fun ageStepNeedsSelection() {
        val vm = vm()
        vm.advanceTo(2)
        assertFalse(vm.state.value.canContinue)
        assertEquals("Choose your age range to continue.", vm.state.value.disabledReason)
        assertFalse(vm.next())
        vm.onAgeSelect(AgeRange.AGE_60_69)
        assertTrue(vm.state.value.canContinue)
        assertTrue(vm.next())
        assertEquals(3, vm.state.value.step)
    }

    @Test
    fun sexStepNeedsSelection() {
        val vm = vm()
        vm.advanceTo(3)
        assertFalse(vm.state.value.canContinue)
        assertEquals("Choose an option to continue.", vm.state.value.disabledReason)
        vm.onSexSelect(Sex.NOT_SAID)
        assertTrue(vm.state.value.canContinue)
    }

    @Test
    fun languageStepAlwaysContinuesAndShowsFinishLabel() {
        val vm = vm()
        vm.advanceTo(4)
        val s = vm.state.value
        assertEquals(4, s.step)
        assertTrue(s.canContinue)
        assertTrue(s.isLastStep)
        assertEquals("Finish profile", s.ctaLabel)
        assertFalse("next() never moves past step 4", vm.next())
        assertEquals(4, vm.state.value.step)
    }

    @Test
    fun backOnFirstStepReturnsFalse() {
        val vm = vm()
        assertFalse(vm.back())
        assertEquals(1, vm.state.value.step)
    }

    @Test
    fun backGoesToPreviousStepAndKeepsAnswers() {
        val vm = vm()
        vm.advanceTo(3)
        assertTrue(vm.back())
        val s = vm.state.value
        assertEquals(2, s.step)
        assertEquals(AgeRange.AGE_60_69, s.ageRange)
        assertEquals("Margaret", s.firstName)
    }

    @Test
    fun finishWritesTrimmedProfileToSession() {
        val session = SessionStore()
        val vm = vm(session, AppLanguage.ES)
        vm.onFirstNameChange("  Margaret ")
        vm.onLastNameChange(" Ellis")
        vm.onNicknameChange(" Maggie ")
        vm.next(); vm.onAgeSelect(AgeRange.AGE_60_69)
        vm.next(); vm.onSexSelect(Sex.FEMALE)
        vm.next()
        assertTrue(vm.finish())
        assertEquals(
            UserProfile(
                firstName = "Margaret",
                lastName = "Ellis",
                nickname = "Maggie",
                ageRange = AgeRange.AGE_60_69,
                sex = Sex.FEMALE,
                language = AppLanguage.ES,
            ),
            session.profile.value,
        )
        assertEquals("Maggie", session.profile.value.displayName)
    }

    @Test
    fun blankNicknameIsStoredAsNullAndDisplayNameFallsBackToFirstName() {
        val session = SessionStore()
        val vm = vm(session)
        vm.advanceTo(4, nick = "   ")
        assertTrue(vm.finish())
        assertNull(session.profile.value.nickname)
        assertEquals("Margaret", session.profile.value.displayName)
    }

    @Test
    fun finishBeforeLastStepDoesNothing() {
        val session = SessionStore()
        val vm = vm(session)
        vm.advanceTo(2)
        assertFalse(vm.finish())
        assertEquals(UserProfile(), session.profile.value)
    }

    @Test
    fun languageDefaultsFromLocale() {
        fun langFor(tag: String) =
            ProfileViewModel(SessionStore(), AppLanguage.fromLocale(Locale.forLanguageTag(tag))).state.value.language
        assertEquals(AppLanguage.ES, langFor("es-US"))
        assertEquals(AppLanguage.TL, langFor("fil"))
        assertEquals(AppLanguage.EN, langFor("de"))
    }

    @Test
    fun defaultParameterUsesDeviceLocale() {
        Locale.setDefault(Locale.forLanguageTag("es-US"))
        assertEquals(AppLanguage.ES, ProfileViewModel(SessionStore()).state.value.language)
        Locale.setDefault(Locale.forLanguageTag("fil-PH"))
        assertEquals(AppLanguage.TL, ProfileViewModel(SessionStore()).state.value.language)
        Locale.setDefault(Locale.GERMANY)
        assertEquals(AppLanguage.EN, ProfileViewModel(SessionStore()).state.value.language)
    }

    @Test
    fun prefillsFromExistingSessionProfile() {
        val session = SessionStore()
        session.updateProfile {
            it.copy(firstName = "Margaret", lastName = "Ellis", nickname = "Maggie",
                ageRange = AgeRange.AGE_70_79, sex = Sex.FEMALE, language = AppLanguage.KO)
        }
        val s = ProfileViewModel(session, AppLanguage.EN).state.value
        assertEquals("Maggie", s.nickname)
        assertEquals(AgeRange.AGE_70_79, s.ageRange)
        assertEquals("A finished profile keeps its language", AppLanguage.KO, s.language)
    }
}
```

`app/src/androidTest/java/com/example/kirvana/feature/profile/ProfileScreenTest.kt`
```kotlin
package com.example.kirvana.feature.profile

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.Density
import com.example.kirvana.data.model.AgeRange
import com.example.kirvana.data.model.AppLanguage
import com.example.kirvana.data.session.SessionStore
import com.example.kirvana.ui.theme.KirvanaTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class ProfileScreenTest {

    @get:Rule
    val rule = createComposeRule()

    private fun vmOnAgeStep() = ProfileViewModel(SessionStore(), AppLanguage.EN).apply {
        onFirstNameChange("Margaret")
        onLastNameChange("Ellis")
        check(next())
    }

    @Test
    fun ageGrid_selectTileThenContinue_movesToSexStep() {
        val vm = vmOnAgeStep()
        rule.setContent { KirvanaTheme { ProfileRoute(vm = vm, onExit = {}, onFinished = {}) } }

        rule.onNodeWithText("What's your age range?").assertIsDisplayed()
        rule.onNodeWithText("Choose your age range to continue.").assertIsDisplayed()
        rule.onNodeWithText("Continue").assertIsNotEnabled()

        rule.onNodeWithText("60–69").performClick()
        rule.onNodeWithText("60–69").assertIsSelected()
        rule.onNodeWithText("Choose your age range to continue.").assertDoesNotExist()

        rule.onNodeWithText("Continue").assertIsEnabled().performClick()
        rule.onNodeWithText("What sex were you assigned at birth?").assertIsDisplayed()
        assertEquals(AgeRange.AGE_60_69, vm.state.value.ageRange)
    }

    @Test
    fun ageGrid_defaultFontScale_usesTwoColumns() {
        val vm = vmOnAgeStep()
        rule.setContent { KirvanaTheme { ProfileRoute(vm = vm, onExit = {}, onFinished = {}) } }
        val first = rule.onNodeWithText("Under 40").getUnclippedBoundsInRoot()
        val second = rule.onNodeWithText("40–49").getUnclippedBoundsInRoot()
        assertNotEquals(first.left, second.left)
        assertEquals(first.top, second.top)
    }

    @Test
    fun ageGrid_doubleFontScale_fallsBackToOneColumn() {
        val vm = vmOnAgeStep()
        rule.setContent {
            val base = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(base.density, fontScale = 2f)) {
                KirvanaTheme { ProfileRoute(vm = vm, onExit = {}, onFinished = {}) }
            }
        }
        val first = rule.onNodeWithText("Under 40").getUnclippedBoundsInRoot()
        val second = rule.onNodeWithText("40–49").getUnclippedBoundsInRoot()
        assertEquals(first.left, second.left)
        assertTrue(second.top > first.top)
    }

    @Test
    fun backOnFirstStep_callsOnExit() {
        val vm = ProfileViewModel(SessionStore(), AppLanguage.EN)
        var exited = false
        rule.setContent { KirvanaTheme { ProfileRoute(vm = vm, onExit = { exited = true }, onFinished = {}) } }
        rule.onNodeWithContentDescription("Back").performClick()
        assertTrue(exited)
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

```bash
./gradlew :app:testDebugUnitTest --tests "com.example.kirvana.feature.profile.ProfileViewModelTest"
```
Expected: compilation FAILS with `Unresolved reference 'ProfileViewModel'`. The UI test fails to compile for the same reason, plus `ProfileRoute`.

- [ ] **Step 3a: Implement `ProfileViewModel.kt`**

```kotlin
package com.example.kirvana.feature.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.kirvana.data.model.AgeRange
import com.example.kirvana.data.model.AppLanguage
import com.example.kirvana.data.model.Sex
import com.example.kirvana.data.model.UserProfile
import com.example.kirvana.data.session.SessionStore
import com.example.kirvana.di.appContainer
import java.util.Locale
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class ProfileUiState(
    val step: Int = 1,
    val firstName: String = "",
    val lastName: String = "",
    val nickname: String = "",
    val ageRange: AgeRange? = null,
    val sex: Sex? = null,
    val language: AppLanguage = AppLanguage.EN,
) {
    val hasName: Boolean get() = firstName.isNotBlank() && lastName.isNotBlank()

    val canContinue: Boolean
        get() = when (step) {
            1 -> hasName
            2 -> ageRange != null
            3 -> sex != null
            else -> true
        }

    val disabledReason: String?
        get() = if (canContinue) null else when (step) {
            1 -> "Enter your first and last name to continue."
            2 -> "Choose your age range to continue."
            else -> "Choose an option to continue."
        }

    val isLastStep: Boolean get() = step == ProfileViewModel.STEP_COUNT

    val ctaLabel: String get() = if (isLastStep) "Finish profile" else "Continue"
}

class ProfileViewModel(
    private val session: SessionStore,
    defaultLanguage: AppLanguage = AppLanguage.fromLocale(Locale.getDefault()),
) : ViewModel() {

    private val _state = MutableStateFlow(initialState(session.profile.value, defaultLanguage))
    val state: StateFlow<ProfileUiState> = _state.asStateFlow()

    fun onFirstNameChange(value: String) = _state.update { it.copy(firstName = value) }
    fun onLastNameChange(value: String) = _state.update { it.copy(lastName = value) }
    fun onNicknameChange(value: String) = _state.update { it.copy(nickname = value) }
    fun onAgeSelect(value: AgeRange) = _state.update { it.copy(ageRange = value) }
    fun onSexSelect(value: Sex) = _state.update { it.copy(sex = value) }
    fun onLanguageSelect(value: AppLanguage) = _state.update { it.copy(language = value) }

    /** Moves to the next step. Returns false if the step is incomplete or this is the last step. */
    fun next(): Boolean {
        val s = _state.value
        if (!s.canContinue || s.isLastStep) return false
        _state.update { it.copy(step = it.step + 1) }
        return true
    }

    /** Goes back one step. Returns false on step 1, so the caller pops the screen. */
    fun back(): Boolean {
        if (_state.value.step <= 1) return false
        _state.update { it.copy(step = it.step - 1) }
        return true
    }

    /** Persists the profile. Only valid on the last step with every required answer present. */
    fun finish(): Boolean {
        val s = _state.value
        if (!s.isLastStep || !s.hasName || s.ageRange == null || s.sex == null) return false
        session.updateProfile {
            it.copy(
                firstName = s.firstName.trim(),
                lastName = s.lastName.trim(),
                nickname = s.nickname.trim().ifBlank { null },
                ageRange = s.ageRange,
                sex = s.sex,
                language = s.language,
            )
        }
        return true
    }

    companion object {
        const val STEP_COUNT = 4

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer { ProfileViewModel(session = appContainer().session) }
        }

        private fun initialState(existing: UserProfile, defaultLanguage: AppLanguage) = ProfileUiState(
            firstName = existing.firstName,
            lastName = existing.lastName,
            nickname = existing.nickname.orEmpty(),
            ageRange = existing.ageRange,
            sex = existing.sex,
            // A profile that was never finished has a blank first name: pre-select from the device locale.
            language = if (existing.firstName.isBlank()) defaultLanguage else existing.language,
        )
    }
}
```

- [ ] **Step 3b: Implement `ProfileScreen.kt`** (stateless screen + steps + route wiring)

```kotlin
package com.example.kirvana.feature.profile

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.kirvana.core.rememberAnimationsEnabled
import com.example.kirvana.data.model.AgeRange
import com.example.kirvana.data.model.AppLanguage
import com.example.kirvana.data.model.Sex
import com.example.kirvana.ui.components.AlertKind
import com.example.kirvana.ui.components.BottomActionBar
import com.example.kirvana.ui.components.InlineAlert
import com.example.kirvana.ui.components.KTextField
import com.example.kirvana.ui.components.KTopBar
import com.example.kirvana.ui.components.PrimaryButton
import com.example.kirvana.ui.components.ProfileStepper
import com.example.kirvana.ui.components.RadioRow
import com.example.kirvana.ui.components.SelectionTile
import com.example.kirvana.ui.theme.KColors
import com.example.kirvana.ui.theme.KirvanaTheme

/** Connects [ProfileViewModel] to the stateless [ProfileScreen]. The system Back key steps back while step > 1. */
@Composable
internal fun ProfileRoute(
    vm: ProfileViewModel,
    onExit: () -> Unit,
    onFinished: () -> Unit,
) {
    val state by vm.state.collectAsStateWithLifecycle()
    BackHandler(enabled = state.step > 1) { vm.back() }
    ProfileScreen(
        state = state,
        onBack = { if (!vm.back()) onExit() },
        onFirstNameChange = vm::onFirstNameChange,
        onLastNameChange = vm::onLastNameChange,
        onNicknameChange = vm::onNicknameChange,
        onAgeSelect = vm::onAgeSelect,
        onSexSelect = vm::onSexSelect,
        onLanguageSelect = vm::onLanguageSelect,
        onContinue = {
            if (state.isLastStep) {
                if (vm.finish()) onFinished()
            } else {
                vm.next()
            }
        },
    )
}

@Composable
fun ProfileScreen(
    state: ProfileUiState,
    onBack: () -> Unit,
    onFirstNameChange: (String) -> Unit,
    onLastNameChange: (String) -> Unit,
    onNicknameChange: (String) -> Unit,
    onAgeSelect: (AgeRange) -> Unit,
    onSexSelect: (Sex) -> Unit,
    onLanguageSelect: (AppLanguage) -> Unit,
    onContinue: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val animationsEnabled = rememberAnimationsEnabled()
    Column(
        modifier
            .fillMaxSize()
            .background(KColors.ScreenBackground)
            .imePadding(),
    ) {
        KTopBar(onBack = onBack, title = "Your profile")
        ProfileStepper(
            currentStep = state.step,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
        )
        HorizontalDivider(color = KColors.OutlineVariant)
        AnimatedContent(
            targetState = state.step,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            transitionSpec = {
                if (!animationsEnabled) {
                    EnterTransition.None togetherWith ExitTransition.None
                } else {
                    val forward = targetState > initialState
                    (slideInHorizontally { w -> if (forward) w / 4 else -w / 4 } + fadeIn()) togetherWith
                        (slideOutHorizontally { w -> if (forward) -w / 4 else w / 4 } + fadeOut())
                }
            },
            label = "profileStep",
        ) { step ->
            Column(
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp)
                    .padding(top = 24.dp, bottom = 16.dp),
            ) {
                when (step) {
                    1 -> NameStep(state, onFirstNameChange, onLastNameChange, onNicknameChange)
                    2 -> AgeStep(selected = state.ageRange, onSelect = onAgeSelect)
                    3 -> SexStep(selected = state.sex, onSelect = onSexSelect)
                    else -> LanguageStep(selected = state.language, onSelect = onLanguageSelect)
                }
            }
        }
        BottomActionBar {
            PrimaryButton(
                text = state.ctaLabel,
                onClick = onContinue,
                modifier = Modifier.fillMaxWidth(),
                enabled = state.canContinue,
                disabledReason = state.disabledReason,
            )
        }
    }
}

@Composable
private fun StepHeader(title: String, subtitle: String?) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium.copy(letterSpacing = (-0.025).em),
            color = KColors.Ink,
            modifier = Modifier.semantics { heading() },
        )
        if (subtitle != null) {
            Text(text = subtitle, style = MaterialTheme.typography.bodyMedium, color = KColors.OnSurfaceVariant)
        }
    }
}

private val NameKeyboardNext = KeyboardOptions(
    capitalization = KeyboardCapitalization.Words,
    autoCorrectEnabled = false,
    keyboardType = KeyboardType.Text,
    imeAction = ImeAction.Next,
)
private val NameKeyboardDone = NameKeyboardNext.copy(imeAction = ImeAction.Done)

@Composable
private fun NameStep(
    state: ProfileUiState,
    onFirstNameChange: (String) -> Unit,
    onLastNameChange: (String) -> Unit,
    onNicknameChange: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
        StepHeader(
            title = "What should we call you?",
            subtitle = "Your doctor sees your full name. We use your nickname in the app.",
        )
        KTextField(
            value = state.firstName,
            onValueChange = onFirstNameChange,
            label = "First name",
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = NameKeyboardNext,
        )
        KTextField(
            value = state.lastName,
            onValueChange = onLastNameChange,
            label = "Last name",
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = NameKeyboardNext,
        )
        KTextField(
            value = state.nickname,
            onValueChange = onNicknameChange,
            label = "Nickname (optional)",
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = NameKeyboardDone,
        )
    }
}

@Composable
private fun AgeStep(selected: AgeRange?, onSelect: (AgeRange) -> Unit) {
    val columns = if (LocalDensity.current.fontScale >= 1.5f) 1 else 2
    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
        StepHeader(
            title = "What's your age range?",
            subtitle = "Age is one of the biggest factors in heart health.",
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .selectableGroup(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            AgeRange.entries.chunked(columns).forEach { rowItems ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    rowItems.forEach { age ->
                        SelectionTile(
                            label = age.label,
                            selected = age == selected,
                            onClick = { onSelect(age) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    repeat(columns - rowItems.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}

@Composable
private fun SexStep(selected: Sex?, onSelect: (Sex) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        StepHeader(title = "What sex were you assigned at birth?", subtitle = null)
        InlineAlert(
            kind = AlertKind.Info,
            text = "Heart disease can show different signs in men and women. This helps us use the right medical guidelines.",
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .selectableGroup(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Sex.entries.forEach { sex ->
                RadioRow(label = sex.label, selected = sex == selected, onClick = { onSelect(sex) })
            }
        }
        Text(
            text = "You can add your gender identity later in Account.",
            style = MaterialTheme.typography.bodySmall,
            color = KColors.OnSurfaceVariant,
        )
    }
}

@Composable
private fun LanguageStep(selected: AppLanguage, onSelect: (AppLanguage) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        StepHeader(
            title = "Which language do you prefer?",
            subtitle = "We'll use it in the app and offer interpreters for doctor visits.",
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .selectableGroup(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            AppLanguage.entries.forEach { language ->
                RadioRow(label = language.label, selected = language == selected, onClick = { onSelect(language) })
            }
        }
    }
}

@Composable
private fun PreviewProfile(state: ProfileUiState) {
    KirvanaTheme {
        ProfileScreen(
            state = state,
            onBack = {}, onFirstNameChange = {}, onLastNameChange = {}, onNicknameChange = {},
            onAgeSelect = {}, onSexSelect = {}, onLanguageSelect = {}, onContinue = {},
        )
    }
}

@Preview(name = "S-10a Name", widthDp = 360, heightDp = 800)
@Composable
private fun ProfileNamePreview() =
    PreviewProfile(ProfileUiState(step = 1, firstName = "Margaret", lastName = "Ellis", nickname = "Maggie"))

@Preview(name = "S-10a Name – disabled", widthDp = 360, heightDp = 800)
@Composable
private fun ProfileNameDisabledPreview() = PreviewProfile(ProfileUiState(step = 1))

@Preview(name = "S-10b Age", widthDp = 360, heightDp = 800)
@Composable
private fun ProfileAgePreview() = PreviewProfile(ProfileUiState(step = 2, ageRange = AgeRange.AGE_60_69))

@Preview(name = "S-10b Age – 200%", widthDp = 360, heightDp = 800, fontScale = 2f)
@Composable
private fun ProfileAgeLargeTextPreview() = PreviewProfile(ProfileUiState(step = 2, ageRange = AgeRange.AGE_60_69))

@Preview(name = "S-10c Sex", widthDp = 360, heightDp = 800)
@Composable
private fun ProfileSexPreview() = PreviewProfile(ProfileUiState(step = 3, sex = Sex.FEMALE))

@Preview(name = "S-10d Language", widthDp = 360, heightDp = 800)
@Composable
private fun ProfileLanguagePreview() = PreviewProfile(ProfileUiState(step = 4, language = AppLanguage.EN))
```

- [ ] **Step 3c: Replace `ProfileGraph.kt`**

```kotlin
package com.example.kirvana.feature.profile

import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.example.kirvana.navigation.Routes

fun NavGraphBuilder.profileGraph(nav: NavHostController) {
    composable(Routes.PROFILE) {
        val vm: ProfileViewModel = viewModel(factory = ProfileViewModel.Factory)
        ProfileRoute(
            vm = vm,
            onExit = { nav.popBackStack() },
            onFinished = { nav.navigate(Routes.LOCATION) },
        )
    }
}
```

- [ ] **Step 4: Run tests to verify they pass**

```bash
./gradlew :app:testDebugUnitTest --tests "com.example.kirvana.feature.profile.ProfileViewModelTest"
./gradlew :app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.example.kirvana.feature.profile.ProfileScreenTest
```
Expected: `BUILD SUCCESSFUL`, with 15 JVM tests and 4 instrumented tests passing.

- [ ] **Step 5: Manual check**
- Compare each preview (S-10a … S-10d) with the frames "S-10a Profile name" … "S-10d Profile language" in `design/KIRVANA v2 Blue.dc.html`:
  - stepper, then a divider (`OutlineVariant`), then a 24dp gap before the 24/32 heading
  - name fields 20dp apart; age tiles with a 12dp gap; sex rows with an 8dp gap
- On the emulator, open Settings → Display → Font size at maximum (200%):
  - The age grid becomes 1 column.
  - The CTA and disabled reason stay visible above the keyboard (`imePadding`).
  - Nothing is clipped.
- Set the device language to Español (US) and reinstall. Step 4 should pre-select "Español · Spanish".
- Turn on Settings → Accessibility → Remove animations. Steps should switch with no slide.
- TalkBack:
  - Stepper → heading → fields, in that order.
  - Age tiles read "60–69, radio button, selected, 4 of 6"-style group info.
  - The disabled CTA is followed by its reason.
  - System Back on step 3 returns to step 2. Back on step 1 leaves the screen.

- [ ] **Step 6: Commit**

```bash
git add app/src/main/java/com/example/kirvana/feature/profile app/src/test/java/com/example/kirvana/feature/profile app/src/androidTest/java/com/example/kirvana/feature/profile
git commit -m "feat(profile): 4-step profile setup with locale-default language"
```

---

### Task 16: Location pre-permission + ZIP fallback

**Screens:** S-11 (+ undesigned "Enter ZIP code instead" AlertDialog)

**Files:**
- Create: `app/src/main/java/com/example/kirvana/feature/permissions/PermissionsViewModel.kt`
- Create: `app/src/main/java/com/example/kirvana/feature/permissions/LocationScreen.kt`
- Modify (replace stub, keep signature): `app/src/main/java/com/example/kirvana/feature/permissions/PermissionsGraph.kt`
- Modify: `app/src/main/AndroidManifest.xml` (add `ACCESS_COARSE_LOCATION`)
- Test: `app/src/test/java/com/example/kirvana/feature/permissions/PermissionsViewModelTest.kt`
- Test: `app/src/androidTest/java/com/example/kirvana/feature/permissions/ZipCodeDialogTest.kt`

**Interfaces:**
- Consumes:
  - `ui.components.{PrimaryButton, SecondaryButton, LinkButton, BottomActionBar, SpotIllustration, ScreenTitle, KTextField, InfoLine}`
  - `ui.theme.{KColors, KShapes, KirvanaTheme}`
  - `navigation.{Routes, StubScreen, MainTab, enterMain}`
- Produces:
  - `sealed interface PermissionResult { Granted; Denied; Skipped; data class Zip(code: String) }`
  - `data class PermissionsUiState(location: PermissionResult?, notifications: PermissionResult?)`
  - `class PermissionsViewModel : ViewModel` with:
    - `state`
    - `onLocationPermissionResult(Boolean)`, `onLocationSkipped()`, `onZipEntered(String): Boolean`
    - `onNotificationPermissionResult(Boolean)`, `onNotificationsSkipped()`
    - `companion { ZIP_LENGTH; sanitizeZip(String); isValidZip(String); needsNotificationPermission(sdkInt: Int); Factory }`
  - `@Composable internal fun activityPermissionsViewModel(): PermissionsViewModel`. It is scoped to the Activity, so S-11 and S-13 share one instance.
  - `@Composable fun LocationScreen(...)`, `@Composable fun ZipCodeDialog(...)`, `@Composable internal fun LocationRoute(vm, onDone)`

**Acceptance (from spec):**
- This is a pre-permission screen. The illustration has `location_on` with a `local_hospital` badge. Below it:
  - "Find heart care near you"
  - "Your location helps us show cardiologists licensed in your state and labs close to home."
  - a lock row: "We only check your location while you use the app. We never share it."
- The system dialog appears **only after** "Allow location" is tapped. It requests `ACCESS_COARSE_LOCATION`, which is "while using" by default. Any result (granted or denied) goes to CONSENT.
- "Enter ZIP code instead" (`SecondaryButton`) opens an AlertDialog:
  - a 5-digit numeric `KTextField`
  - "Save", which stays disabled until there are 5 digits and shows the reason "Enter all 5 digits to save." meanwhile
  - "Cancel", which closes the dialog
  - Save stores the code only in VM memory and goes to CONSENT.
- "Not now" (`LinkButton`) goes to CONSENT.
- All touch targets are at least 48dp. The content scrolls at 200% text.

- [ ] **Step 1: Write the failing test**

`app/src/test/java/com/example/kirvana/feature/permissions/PermissionsViewModelTest.kt`
```kotlin
package com.example.kirvana.feature.permissions

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PermissionsViewModelTest {

    @Test
    fun startsWithNoResults() {
        val s = PermissionsViewModel().state.value
        assertNull(s.location)
        assertNull(s.notifications)
    }

    @Test
    fun locationGrantedAndDenied() {
        val vm = PermissionsViewModel()
        vm.onLocationPermissionResult(granted = true)
        assertEquals(PermissionResult.Granted, vm.state.value.location)
        vm.onLocationPermissionResult(granted = false)
        assertEquals(PermissionResult.Denied, vm.state.value.location)
    }

    @Test
    fun locationSkipped() {
        val vm = PermissionsViewModel()
        vm.onLocationSkipped()
        assertEquals(PermissionResult.Skipped, vm.state.value.location)
    }

    @Test
    fun validZipIsStored() {
        val vm = PermissionsViewModel()
        assertTrue(vm.onZipEntered("94110"))
        assertEquals(PermissionResult.Zip("94110"), vm.state.value.location)
    }

    @Test
    fun invalidZipIsRejectedAndNothingStored() {
        val vm = PermissionsViewModel()
        assertFalse(vm.onZipEntered("9411"))
        assertFalse(vm.onZipEntered("9411a"))
        assertFalse(vm.onZipEntered("941100"))
        assertNull(vm.state.value.location)
    }

    @Test
    fun sanitizeZipKeepsFirstFiveAsciiDigits() {
        assertEquals("94110", PermissionsViewModel.sanitizeZip("94a1-10 99"))
        assertEquals("", PermissionsViewModel.sanitizeZip("abc"))
        assertEquals("123", PermissionsViewModel.sanitizeZip("１23")) // full-width digit dropped
    }

    @Test
    fun isValidZip() {
        assertTrue(PermissionsViewModel.isValidZip("00501"))
        assertFalse(PermissionsViewModel.isValidZip(""))
        assertFalse(PermissionsViewModel.isValidZip("1234"))
    }

    @Test
    fun notificationResults() {
        val vm = PermissionsViewModel()
        vm.onNotificationPermissionResult(granted = false)
        assertEquals(PermissionResult.Denied, vm.state.value.notifications)
        vm.onNotificationsSkipped()
        assertEquals(PermissionResult.Skipped, vm.state.value.notifications)
        vm.onNotificationPermissionResult(granted = true)
        assertEquals(PermissionResult.Granted, vm.state.value.notifications)
    }

    @Test
    fun notificationPermissionOnlyNeededFromApi33() {
        assertFalse(PermissionsViewModel.needsNotificationPermission(32))
        assertTrue(PermissionsViewModel.needsNotificationPermission(33))
        assertTrue(PermissionsViewModel.needsNotificationPermission(37))
    }
}
```

`app/src/androidTest/java/com/example/kirvana/feature/permissions/ZipCodeDialogTest.kt`
```kotlin
package com.example.kirvana.feature.permissions

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.example.kirvana.ui.theme.KirvanaTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class ZipCodeDialogTest {

    @get:Rule
    val rule = createComposeRule()

    @Test
    fun saveDisabledUntilFiveDigits_thenSaves() {
        var saved: String? = null
        rule.setContent {
            KirvanaTheme {
                var zip by remember { mutableStateOf("") }
                ZipCodeDialog(zip = zip, onZipChange = { zip = it }, onSave = { saved = zip }, onDismiss = {})
            }
        }
        rule.onNodeWithText("Save").assertIsNotEnabled()
        rule.onNodeWithText("Enter all 5 digits to save.").assertIsDisplayed()

        rule.onNode(hasSetTextAction()).performTextInput("94a11") // letters are filtered out → "9411"
        rule.onNodeWithText("Save").assertIsNotEnabled()

        rule.onNode(hasSetTextAction()).performTextInput("0")
        rule.onNodeWithText("Enter all 5 digits to save.").assertDoesNotExist()
        rule.onNodeWithText("Save").assertIsEnabled().performClick()
        assertEquals("94110", saved)
    }

    @Test
    fun cancelDismisses() {
        var dismissed = false
        rule.setContent {
            KirvanaTheme { ZipCodeDialog(zip = "", onZipChange = {}, onSave = {}, onDismiss = { dismissed = true }) }
        }
        rule.onNodeWithText("Cancel").performClick()
        assertTrue(dismissed)
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

```bash
./gradlew :app:testDebugUnitTest --tests "com.example.kirvana.feature.permissions.PermissionsViewModelTest"
```
Expected: compilation FAILS with `Unresolved reference 'PermissionsViewModel'` / `'PermissionResult'`.

- [ ] **Step 3a: Implement `PermissionsViewModel.kt`**

```kotlin
package com.example.kirvana.feature.permissions

import android.content.Context
import android.content.ContextWrapper
import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** Result of a permission step. A sealed type rather than an enum, because Zip carries the code. */
sealed interface PermissionResult {
    data object Granted : PermissionResult
    data object Denied : PermissionResult
    data object Skipped : PermissionResult
    data class Zip(val code: String) : PermissionResult
}

data class PermissionsUiState(
    val location: PermissionResult? = null,
    val notifications: PermissionResult? = null,
)

class PermissionsViewModel : ViewModel() {

    private val _state = MutableStateFlow(PermissionsUiState())
    val state: StateFlow<PermissionsUiState> = _state.asStateFlow()

    fun onLocationPermissionResult(granted: Boolean) =
        _state.update { it.copy(location = if (granted) PermissionResult.Granted else PermissionResult.Denied) }

    fun onLocationSkipped() = _state.update { it.copy(location = PermissionResult.Skipped) }

    /** Keeps a valid ZIP code in memory only (mock app: nothing is sent anywhere). */
    fun onZipEntered(code: String): Boolean {
        if (!isValidZip(code)) return false
        _state.update { it.copy(location = PermissionResult.Zip(code)) }
        return true
    }

    fun onNotificationPermissionResult(granted: Boolean) =
        _state.update { it.copy(notifications = if (granted) PermissionResult.Granted else PermissionResult.Denied) }

    fun onNotificationsSkipped() = _state.update { it.copy(notifications = PermissionResult.Skipped) }

    companion object {
        const val ZIP_LENGTH = 5

        fun sanitizeZip(input: String): String = input.filter { it in '0'..'9' }.take(ZIP_LENGTH)

        fun isValidZip(code: String): Boolean = code.length == ZIP_LENGTH && code.all { it in '0'..'9' }

        /** POST_NOTIFICATIONS is a runtime permission only from API 33 (Tiramisu). */
        fun needsNotificationPermission(sdkInt: Int): Boolean = sdkInt >= 33

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer { PermissionsViewModel() }
        }
    }
}

/** One instance per Activity, so S-11 and S-13 record into the same state. */
@Composable
internal fun activityPermissionsViewModel(): PermissionsViewModel {
    val activity = LocalContext.current.findComponentActivity()
    return viewModel(viewModelStoreOwner = activity, factory = PermissionsViewModel.Factory)
}

private tailrec fun Context.findComponentActivity(): ComponentActivity = when (this) {
    is ComponentActivity -> this
    is ContextWrapper -> baseContext.findComponentActivity()
    else -> error("Permissions screens must be hosted in a ComponentActivity")
}
```

- [ ] **Step 3b: Implement `LocationScreen.kt`**

```kotlin
package com.example.kirvana.feature.permissions

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.kirvana.ui.components.BottomActionBar
import com.example.kirvana.ui.components.InfoLine
import com.example.kirvana.ui.components.KTextField
import com.example.kirvana.ui.components.LinkButton
import com.example.kirvana.ui.components.PrimaryButton
import com.example.kirvana.ui.components.ScreenTitle
import com.example.kirvana.ui.components.SecondaryButton
import com.example.kirvana.ui.components.SpotIllustration
import com.example.kirvana.ui.theme.KColors
import com.example.kirvana.ui.theme.KShapes
import com.example.kirvana.ui.theme.KirvanaTheme

@Composable
internal fun LocationRoute(vm: PermissionsViewModel, onDone: () -> Unit) {
    var showZipDialog by rememberSaveable { mutableStateOf(false) }
    var zip by rememberSaveable { mutableStateOf("") }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        vm.onLocationPermissionResult(granted)
        onDone()
    }
    LocationScreen(
        onAllowLocation = { launcher.launch(Manifest.permission.ACCESS_COARSE_LOCATION) },
        onEnterZip = { showZipDialog = true },
        onNotNow = {
            vm.onLocationSkipped()
            onDone()
        },
    )
    if (showZipDialog) {
        ZipCodeDialog(
            zip = zip,
            onZipChange = { zip = it },
            onSave = {
                if (vm.onZipEntered(zip)) {
                    showZipDialog = false
                    onDone()
                }
            },
            onDismiss = { showZipDialog = false },
        )
    }
}

@Composable
fun LocationScreen(
    onAllowLocation: () -> Unit,
    onEnterZip: () -> Unit,
    onNotNow: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier
            .fillMaxSize()
            .background(KColors.ScreenBackground)
            .statusBarsPadding(),
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        ) {
            SpotIllustration(
                symbol = Icons.Rounded.LocationOn,
                badge = Icons.Rounded.LocalHospital,
                size = 176.dp,
                modifier = Modifier.align(Alignment.CenterHorizontally),
            )
            Spacer(Modifier.size(0.dp)) // + 16dp gap = the 16dp margin under the illustration in the design
            ScreenTitle(text = "Find heart care near you")
            Text(
                text = "Your location helps us show cardiologists licensed in your state and labs close to home.",
                style = MaterialTheme.typography.bodyLarge,
                color = KColors.OnSurfaceVariant,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = KColors.Primary,
                    modifier = Modifier.size(20.dp),
                )
                Text(
                    text = "We only check your location while you use the app. We never share it.",
                    style = MaterialTheme.typography.bodySmall,
                    color = KColors.OnSurfaceVariant,
                )
            }
        }
        BottomActionBar {
            PrimaryButton(text = "Allow location", onClick = onAllowLocation, modifier = Modifier.fillMaxWidth())
            SecondaryButton(text = "Enter ZIP code instead", onClick = onEnterZip, modifier = Modifier.fillMaxWidth())
            LinkButton(text = "Not now", onClick = onNotNow, modifier = Modifier.align(Alignment.CenterHorizontally))
        }
    }
}

@Composable
fun ZipCodeDialog(
    zip: String,
    onZipChange: (String) -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit,
) {
    val valid = PermissionsViewModel.isValidZip(zip)
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = KColors.Surface,
        shape = KShapes.FeatureCard,
        title = {
            Text("Enter your ZIP code", style = MaterialTheme.typography.titleLarge, color = KColors.Ink)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(
                    text = "We'll use it to show cardiologists and labs near you.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = KColors.OnSurfaceVariant,
                )
                KTextField(
                    value = zip,
                    onValueChange = { onZipChange(PermissionsViewModel.sanitizeZip(it)) },
                    label = "ZIP code",
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = "5 digits",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                )
                if (!valid) InfoLine(text = "Enter all 5 digits to save.")
            }
        },
        confirmButton = {
            TextButton(onClick = onSave, enabled = valid, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("Save", style = MaterialTheme.typography.labelLarge)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("Cancel", style = MaterialTheme.typography.labelLarge)
            }
        },
    )
}

@Preview(name = "S-11 Location", widthDp = 360, heightDp = 800)
@Composable
private fun LocationScreenPreview() {
    KirvanaTheme { LocationScreen(onAllowLocation = {}, onEnterZip = {}, onNotNow = {}) }
}

@Preview(name = "S-11 Location – 200%", widthDp = 360, heightDp = 800, fontScale = 2f)
@Composable
private fun LocationScreenLargePreview() {
    KirvanaTheme { LocationScreen(onAllowLocation = {}, onEnterZip = {}, onNotNow = {}) }
}

@Preview(name = "ZIP dialog")
@Composable
private fun ZipCodeDialogPreview() {
    KirvanaTheme { ZipCodeDialog(zip = "941", onZipChange = {}, onSave = {}, onDismiss = {}) }
}
```

- [ ] **Step 3c: Replace `PermissionsGraph.kt`** (Location is real; the other routes stay stubs until Tasks 17–18)

```kotlin
package com.example.kirvana.feature.permissions

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.example.kirvana.navigation.MainTab
import com.example.kirvana.navigation.Routes
import com.example.kirvana.navigation.StubScreen
import com.example.kirvana.navigation.enterMain

fun NavGraphBuilder.permissionsGraph(nav: NavHostController) {
    composable(Routes.LOCATION) {
        LocationRoute(vm = activityPermissionsViewModel(), onDone = { nav.navigate(Routes.CONSENT) })
    }
    composable(Routes.CONSENT) {
        StubScreen("S-12 Consent", "Continue" to { nav.navigate(Routes.NOTIFICATIONS) })
    }
    composable(Routes.CONSENT_DETAIL) {
        StubScreen("Consent detail", "Back" to { nav.popBackStack(); Unit })
    }
    composable(Routes.NOTIFICATIONS) {
        StubScreen("S-13 Notifications", "Continue" to { nav.navigate(Routes.ALL_SET) })
    }
    composable(Routes.ALL_SET) {
        StubScreen(
            "S-14 All set",
            "Start heart risk check" to { nav.enterMain(MainTab.CHECK) },
            "Go to Home" to { nav.enterMain(MainTab.HOME) },
        )
    }
}
```

- [ ] **Step 3d: Declare the permission in `app/src/main/AndroidManifest.xml`**. Add it directly inside `<manifest>`, before `<application>`:

```xml
    <uses-permission android:name="android.permission.ACCESS_COARSE_LOCATION" />
```

- [ ] **Step 4: Run tests to verify they pass**

```bash
./gradlew :app:testDebugUnitTest --tests "com.example.kirvana.feature.permissions.PermissionsViewModelTest"
./gradlew :app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.example.kirvana.feature.permissions.ZipCodeDialogTest
```
Expected: `BUILD SUCCESSFUL`, with 9 JVM tests and 2 instrumented tests passing.

- [ ] **Step 5: Manual check**
- Compare the preview with the frame "S-11 Location":
  - the 176dp disc is centred and the content block is vertically centred
  - title 28/36, body 18/27 `OnSurfaceVariant`, lock row 14/20 with a 20dp primary icon
  - three actions stacked in the bottom bar
- On an API 34 emulator after a fresh install, tap "Allow location". The system dialog shows the "Only this time / While using the app / Don't allow" options. Then:
  - Either answer lands on the Consent stub.
  - Reinstall, tap "Allow location", then choose "Don't allow". This also lands on Consent.
- In the ZIP dialog:
  - Typing letters inserts nothing, and the keypad is numeric.
  - "Save" stays disabled with "Enter all 5 digits to save." until 5 digits are typed.
  - "Cancel" closes the dialog and stays on S-11.
  - "Save" goes to Consent.
- "Not now" goes to Consent.
- At 200% font the content scrolls, and the buttons stay pinned and unclipped.
- TalkBack reads: illustration (decorative, skipped) → title → body → lock text → "Allow location" → "Enter ZIP code instead" → "Not now".

- [ ] **Step 6: Commit**

```bash
git add app/src/main/java/com/example/kirvana/feature/permissions app/src/main/AndroidManifest.xml app/src/test/java/com/example/kirvana/feature/permissions app/src/androidTest/java/com/example/kirvana/feature/permissions
git commit -m "feat(permissions): location pre-permission screen with ZIP fallback"
```

---

### Task 17: Privacy consent + "Learn more" detail

**Screens:** S-12a, S-12b (+ undesigned consent detail)

**Files:**
- Create: `app/src/main/java/com/example/kirvana/feature/permissions/ConsentItem.kt`
- Create: `app/src/main/java/com/example/kirvana/feature/permissions/ConsentViewModel.kt`
- Create: `app/src/main/java/com/example/kirvana/feature/permissions/ConsentScreen.kt`
- Create: `app/src/main/java/com/example/kirvana/feature/permissions/ConsentDetailScreen.kt`
- Create: `app/src/main/res/drawable/ic_emergency.xml` (Vector Asset)
- Modify: `app/src/main/java/com/example/kirvana/feature/permissions/PermissionsGraph.kt`
- Test: `app/src/test/java/com/example/kirvana/feature/permissions/ConsentViewModelTest.kt`
- Test: `app/src/androidTest/java/com/example/kirvana/feature/permissions/ConsentScreenTest.kt`

**Interfaces:**
- Consumes:
  - `SessionStore.consents: StateFlow<Consents>`, `SessionStore.updateConsents(transform)`
  - `data class Consents(hipaaAgreed, personalisedTips, research)`
  - `Routes.{CONSENT, CONSENT_DETAIL, consentDetail(item), NOTIFICATIONS}`
  - `ui.components.{KTopBar, BottomActionBar, PrimaryButton}`
  - `ui.theme.{KColors, KShapes, KirvanaTheme}`
  - `appContainer()`
- Produces:
  - `enum class ConsentItem(val routeArg: String, val title: String) { HIPAA, TIPS, RESEARCH; companion fun fromRouteArg(String?): ConsentItem }`
  - `data class ConsentUiState(hipaaAgreed, personalisedTips, research)` with `canContinue`, `disabledReason`
  - `class ConsentViewModel(session: SessionStore)` with `state`, `setHipaaAgreed(Boolean)`, `setPersonalisedTips(Boolean)`, `setResearch(Boolean)`, `submit(): Boolean`, `Factory`
  - `ConsentScreen(...)`, `internal ConsentRoute(vm, onBack, onLearnMore, onContinue)`, `ConsentDetailScreen(item, onBack)`

**Acceptance (from spec):**
- The top bar reads "Your privacy". The intro "You decide how your data is used. Change this anytime." and three cards scroll above a pinned `BottomActionBar`.
- HIPAA card:
  - The badge reads "Required" with the `emergency` icon (accent on accentContainer). After the box is ticked it becomes "Agreed" with `check` (success on successContainer), so the state is never shown by colour alone.
  - Body: "Lets KIRVANA and your doctors use your health information to check your heart risk and care for you."
  - The whole "I agree" row is one `toggleable(role = Checkbox)` target, at least 48dp tall.
  - The card border goes from 1dp `FieldBorder` with radius 16 to 2dp `Primary` with radius 20.
- Optional cards ("Personalised tips": "Use your answers to suggest tips and articles that fit you."; "Anonymised research": "Share data with your name removed to help heart research."):
  - The header row is `toggleable(role = Switch)` and holds an M3 Switch, off by default.
  - The state is written as text: "Optional · On" / "Optional · Off".
- Each card has a "Learn more ›" link (≥48dp). It opens `consent_detail/{hipaa|tips|research}`.
- "Continue" stays disabled with "Agree to the HIPAA Authorization to continue." until HIPAA is ticked. On Continue the consents are saved to SessionStore and the app navigates to NOTIFICATIONS.
- Detail screen:
  - top bar title = item title
  - an "In plain language" heading with 4 short bullets
  - a "Full legal text" heading with mock legal paragraphs, scrollable

- [ ] **Step 1: Write the failing test**

`app/src/test/java/com/example/kirvana/feature/permissions/ConsentViewModelTest.kt`
```kotlin
package com.example.kirvana.feature.permissions

import com.example.kirvana.data.model.Consents
import com.example.kirvana.data.session.SessionStore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ConsentViewModelTest {

    @Test
    fun defaultsAreAllOffAndContinueDisabled() {
        val s = ConsentViewModel(SessionStore()).state.value
        assertFalse(s.hipaaAgreed)
        assertFalse(s.personalisedTips)
        assertFalse(s.research)
        assertFalse(s.canContinue)
        assertEquals("Agree to the HIPAA Authorization to continue.", s.disabledReason)
    }

    @Test
    fun agreeingToHipaaEnablesContinue() {
        val vm = ConsentViewModel(SessionStore())
        vm.setHipaaAgreed(true)
        assertTrue(vm.state.value.canContinue)
        assertNull(vm.state.value.disabledReason)
    }

    @Test
    fun optionalTogglesDoNotEnableContinue() {
        val vm = ConsentViewModel(SessionStore())
        vm.setPersonalisedTips(true)
        vm.setResearch(true)
        assertFalse(vm.state.value.canContinue)
    }

    @Test
    fun submitWithoutHipaaIsRejectedAndNothingPersisted() {
        val session = SessionStore()
        val vm = ConsentViewModel(session)
        vm.setPersonalisedTips(true)
        assertFalse(vm.submit())
        assertEquals(Consents(), session.consents.value)
    }

    @Test
    fun togglesAreNotPersistedUntilSubmit() {
        val session = SessionStore()
        val vm = ConsentViewModel(session)
        vm.setHipaaAgreed(true)
        assertEquals(Consents(), session.consents.value)
        assertTrue(vm.submit())
        assertEquals(Consents(hipaaAgreed = true), session.consents.value)
    }

    @Test
    fun submitPersistsAllChoices() {
        val session = SessionStore()
        val vm = ConsentViewModel(session)
        vm.setHipaaAgreed(true)
        vm.setPersonalisedTips(true)
        vm.setResearch(false)
        assertTrue(vm.submit())
        assertEquals(Consents(hipaaAgreed = true, personalisedTips = true, research = false), session.consents.value)
    }

    @Test
    fun startsFromStoredConsents() {
        val session = SessionStore()
        session.updateConsents { Consents(hipaaAgreed = true, personalisedTips = false, research = true) }
        val s = ConsentViewModel(session).state.value
        assertTrue(s.hipaaAgreed)
        assertTrue(s.research)
    }

    @Test
    fun consentItemRouteArgs() {
        assertEquals("hipaa", ConsentItem.HIPAA.routeArg)
        assertEquals("tips", ConsentItem.TIPS.routeArg)
        assertEquals("research", ConsentItem.RESEARCH.routeArg)
        assertEquals(ConsentItem.TIPS, ConsentItem.fromRouteArg("tips"))
        assertEquals(ConsentItem.HIPAA, ConsentItem.fromRouteArg("unknown"))
        assertEquals(ConsentItem.HIPAA, ConsentItem.fromRouteArg(null))
    }
}
```

`app/src/androidTest/java/com/example/kirvana/feature/permissions/ConsentScreenTest.kt`
```kotlin
package com.example.kirvana.feature.permissions

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.example.kirvana.data.session.SessionStore
import com.example.kirvana.ui.theme.KirvanaTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class ConsentScreenTest {

    @get:Rule
    val rule = createComposeRule()

    private val session = SessionStore()
    private val vm = ConsentViewModel(session)
    private var continued = false
    private var learnMore: ConsentItem? = null

    private fun setContent() = rule.setContent {
        KirvanaTheme {
            ConsentRoute(
                vm = vm,
                onBack = {},
                onLearnMore = { learnMore = it },
                onContinue = { continued = true },
            )
        }
    }

    @Test
    fun continueDisabledUntilHipaaChecked() {
        setContent()
        rule.onNodeWithText("Continue").assertIsNotEnabled()
        rule.onNodeWithText("Agree to the HIPAA Authorization to continue.").assertIsDisplayed()
        rule.onNodeWithText("Required").assertIsDisplayed()

        rule.onNode(hasText("I agree") and isToggleable()).assertIsOff().performClick()
        rule.onNode(hasText("I agree") and isToggleable()).assertIsOn()
        rule.onNodeWithText("Agreed").assertIsDisplayed()
        rule.onNodeWithText("Required").assertDoesNotExist()
        rule.onNodeWithText("Agree to the HIPAA Authorization to continue.").assertDoesNotExist()

        rule.onNodeWithText("Continue").assertIsEnabled().performClick()
        assertTrue(continued)
        assertTrue(session.consents.value.hipaaAgreed)
    }

    @Test
    fun switchLabelTextFlips() {
        setContent()
        rule.onAllNodesWithText("Optional · Off").assertCountEquals(2)
        rule.onNode(hasText("Personalised tips") and isToggleable()).performScrollTo().performClick()
        rule.onNode(hasText("Personalised tips") and isToggleable()).assertIsOn()
        rule.onNodeWithText("Optional · On").assertIsDisplayed()
        rule.onAllNodesWithText("Optional · Off").assertCountEquals(1)
    }

    @Test
    fun learnMoreOpensMatchingItem() {
        setContent()
        rule.onAllNodesWithText("Learn more")[2].performScrollTo().performClick()
        assertEquals(ConsentItem.RESEARCH, learnMore)
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

```bash
./gradlew :app:testDebugUnitTest --tests "com.example.kirvana.feature.permissions.ConsentViewModelTest"
```
Expected: compilation FAILS with `Unresolved reference 'ConsentViewModel'` / `'ConsentItem'`.

- [ ] **Step 3a: Add the `emergency` icon.** Android Studio → right-click `res/drawable` → New → Vector Asset → Clip art → **Material Symbols Rounded**, search `emergency`, weight 400, fill 0, name `ic_emergency`, size 24dp → Finish. This creates `app/src/main/res/drawable/ic_emergency.xml`. (Skip if the file already exists. Only add, never edit, shared drawables.)

- [ ] **Step 3b: Implement `ConsentItem.kt`**

```kotlin
package com.example.kirvana.feature.permissions

enum class ConsentItem(val routeArg: String, val title: String) {
    HIPAA("hipaa", "HIPAA Authorization"),
    TIPS("tips", "Personalised tips"),
    RESEARCH("research", "Anonymised research");

    companion object {
        fun fromRouteArg(arg: String?): ConsentItem = entries.firstOrNull { it.routeArg == arg } ?: HIPAA
    }
}
```

- [ ] **Step 3c: Implement `ConsentViewModel.kt`**

```kotlin
package com.example.kirvana.feature.permissions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.kirvana.data.model.Consents
import com.example.kirvana.data.session.SessionStore
import com.example.kirvana.di.appContainer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class ConsentUiState(
    val hipaaAgreed: Boolean = false,
    val personalisedTips: Boolean = false,
    val research: Boolean = false,
) {
    val canContinue: Boolean get() = hipaaAgreed
    val disabledReason: String? get() = if (canContinue) null else "Agree to the HIPAA Authorization to continue."
    fun toConsents() = Consents(hipaaAgreed = hipaaAgreed, personalisedTips = personalisedTips, research = research)
}

class ConsentViewModel(private val session: SessionStore) : ViewModel() {

    private val _state = MutableStateFlow(
        session.consents.value.let { ConsentUiState(it.hipaaAgreed, it.personalisedTips, it.research) },
    )
    val state: StateFlow<ConsentUiState> = _state.asStateFlow()

    fun setHipaaAgreed(value: Boolean) = _state.update { it.copy(hipaaAgreed = value) }
    fun setPersonalisedTips(value: Boolean) = _state.update { it.copy(personalisedTips = value) }
    fun setResearch(value: Boolean) = _state.update { it.copy(research = value) }

    /** Saves the choices to the session. Returns false (and saves nothing) until HIPAA is agreed. */
    fun submit(): Boolean {
        val s = _state.value
        if (!s.canContinue) return false
        session.updateConsents { s.toConsents() }
        return true
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer { ConsentViewModel(session = appContainer().session) }
        }
    }
}
```

- [ ] **Step 3d: Implement `ConsentScreen.kt`**

```kotlin
package com.example.kirvana.feature.permissions

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.kirvana.R
import com.example.kirvana.ui.components.BottomActionBar
import com.example.kirvana.ui.components.KTopBar
import com.example.kirvana.ui.components.PrimaryButton
import com.example.kirvana.ui.theme.KColors
import com.example.kirvana.ui.theme.KShapes
import com.example.kirvana.ui.theme.KirvanaTheme

@Composable
internal fun ConsentRoute(
    vm: ConsentViewModel,
    onBack: () -> Unit,
    onLearnMore: (ConsentItem) -> Unit,
    onContinue: () -> Unit,
) {
    val state by vm.state.collectAsStateWithLifecycle()
    ConsentScreen(
        state = state,
        onBack = onBack,
        onHipaaChange = vm::setHipaaAgreed,
        onTipsChange = vm::setPersonalisedTips,
        onResearchChange = vm::setResearch,
        onLearnMore = onLearnMore,
        onContinue = { if (vm.submit()) onContinue() },
    )
}

@Composable
fun ConsentScreen(
    state: ConsentUiState,
    onBack: () -> Unit,
    onHipaaChange: (Boolean) -> Unit,
    onTipsChange: (Boolean) -> Unit,
    onResearchChange: (Boolean) -> Unit,
    onLearnMore: (ConsentItem) -> Unit,
    onContinue: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier
            .fillMaxSize()
            .background(KColors.ScreenBackground),
    ) {
        KTopBar(onBack = onBack, title = "Your privacy")
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = "You decide how your data is used. Change this anytime.",
                style = MaterialTheme.typography.bodyMedium,
                color = KColors.OnSurfaceVariant,
            )
            HipaaCard(
                agreed = state.hipaaAgreed,
                onAgreedChange = onHipaaChange,
                onLearnMore = { onLearnMore(ConsentItem.HIPAA) },
            )
            OptionalConsentCard(
                item = ConsentItem.TIPS,
                description = "Use your answers to suggest tips and articles that fit you.",
                checked = state.personalisedTips,
                onCheckedChange = onTipsChange,
                onLearnMore = { onLearnMore(ConsentItem.TIPS) },
            )
            OptionalConsentCard(
                item = ConsentItem.RESEARCH,
                description = "Share data with your name removed to help heart research.",
                checked = state.research,
                onCheckedChange = onResearchChange,
                onLearnMore = { onLearnMore(ConsentItem.RESEARCH) },
            )
        }
        HorizontalDivider(color = KColors.OutlineVariant)
        BottomActionBar {
            PrimaryButton(
                text = "Continue",
                onClick = onContinue,
                modifier = Modifier.fillMaxWidth(),
                enabled = state.canContinue,
                disabledReason = state.disabledReason,
            )
        }
    }
}

private val CardTitleStyle @Composable get() = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium)

@Composable
private fun HipaaCard(agreed: Boolean, onAgreedChange: (Boolean) -> Unit, onLearnMore: () -> Unit) {
    val shape = if (agreed) KShapes.Card else KShapes.Input
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(KColors.Surface)
            .border(
                width = if (agreed) 2.dp else 1.dp,
                color = if (agreed) KColors.Primary else KColors.FieldBorder,
                shape = shape,
            )
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = ConsentItem.HIPAA.title,
                style = CardTitleStyle,
                color = KColors.Ink,
                modifier = Modifier
                    .weight(1f)
                    .semantics { heading() },
            )
            if (agreed) {
                StatusBadge(Icons.Rounded.Check, "Agreed", KColors.SuccessContainer, KColors.Success)
            } else {
                StatusBadge(
                    ImageVector.vectorResource(R.drawable.ic_emergency),
                    "Required",
                    KColors.AccentContainer,
                    KColors.Accent,
                )
            }
        }
        Text(
            text = "Lets KIRVANA and your doctors use your health information to check your heart risk and care for you.",
            style = MaterialTheme.typography.bodySmall,
            color = KColors.OnSurfaceVariant,
        )
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .toggleable(value = agreed, role = Role.Checkbox, onValueChange = onAgreedChange),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Checkbox(
                    checked = agreed,
                    onCheckedChange = null,
                    colors = CheckboxDefaults.colors(
                        checkedColor = KColors.Primary,
                        uncheckedColor = KColors.Outline,
                        checkmarkColor = KColors.Surface,
                    ),
                )
                Text(text = "I agree", style = CardTitleStyle, color = KColors.Ink)
            }
            LearnMoreLink(itemTitle = ConsentItem.HIPAA.title, onClick = onLearnMore)
        }
    }
}

@Composable
private fun OptionalConsentCard(
    item: ConsentItem,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    onLearnMore: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(KShapes.Card)
            .background(KColors.Surface)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .toggleable(value = checked, role = Role.Switch, onValueChange = onCheckedChange),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(text = item.title, style = CardTitleStyle, color = KColors.Ink)
                Text(
                    text = if (checked) "Optional · On" else "Optional · Off",
                    style = MaterialTheme.typography.bodySmall,
                    color = KColors.OnSurfaceVariant,
                )
            }
            Switch(
                checked = checked,
                onCheckedChange = null,
                thumbContent = if (checked) {
                    { Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(SwitchDefaults.IconSize)) }
                } else {
                    null
                },
                colors = SwitchDefaults.colors(
                    checkedTrackColor = KColors.Primary,
                    checkedThumbColor = KColors.Surface,
                    checkedIconColor = KColors.Primary,
                    uncheckedTrackColor = KColors.DisabledContainer,
                    uncheckedBorderColor = KColors.Outline,
                    uncheckedThumbColor = KColors.Outline,
                ),
            )
        }
        Text(text = description, style = MaterialTheme.typography.bodySmall, color = KColors.OnSurfaceVariant)
        LearnMoreLink(itemTitle = item.title, onClick = onLearnMore)
    }
}

@Composable
private fun StatusBadge(icon: ImageVector, text: String, container: Color, content: Color) {
    Row(
        modifier = Modifier
            .clip(KShapes.Pill)
            .background(container)
            .padding(horizontal = 8.dp, vertical = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = content, modifier = Modifier.size(16.dp))
        Text(text = text, style = MaterialTheme.typography.labelMedium, color = content)
    }
}

@Composable
private fun LearnMoreLink(itemTitle: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .heightIn(min = 48.dp)
            .clickable(role = Role.Button, onClickLabel = "Learn more about $itemTitle", onClick = onClick)
            .padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = "Learn more", style = MaterialTheme.typography.labelMedium, color = KColors.Primary)
        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = KColors.Primary, modifier = Modifier.size(18.dp))
    }
}

@Composable
private fun PreviewConsent(state: ConsentUiState) {
    KirvanaTheme {
        ConsentScreen(
            state = state, onBack = {}, onHipaaChange = {}, onTipsChange = {}, onResearchChange = {},
            onLearnMore = {}, onContinue = {},
        )
    }
}

@Preview(name = "S-12a Consent default", widthDp = 360, heightDp = 800)
@Composable
private fun ConsentDefaultPreview() = PreviewConsent(ConsentUiState())

@Preview(name = "S-12b Consent given", widthDp = 360, heightDp = 800)
@Composable
private fun ConsentGivenPreview() = PreviewConsent(ConsentUiState(hipaaAgreed = true, personalisedTips = true))

@Preview(name = "S-12a – 200%", widthDp = 360, heightDp = 800, fontScale = 2f)
@Composable
private fun ConsentLargePreview() = PreviewConsent(ConsentUiState())
```

- [ ] **Step 3e: Implement `ConsentDetailScreen.kt`**

```kotlin
package com.example.kirvana.feature.permissions

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.kirvana.ui.components.KTopBar
import com.example.kirvana.ui.theme.KColors
import com.example.kirvana.ui.theme.KShapes
import com.example.kirvana.ui.theme.KirvanaTheme

private data class ConsentDetailCopy(val summary: List<String>, val legal: List<String>)

private fun ConsentItem.detailCopy(): ConsentDetailCopy = when (this) {
    ConsentItem.HIPAA -> ConsentDetailCopy(
        summary = listOf(
            "KIRVANA and your care team can see the health information you share in the app.",
            "We use it only to check your heart risk, arrange your care and keep your records.",
            "We never sell your information or use it for ads.",
            "You can take back this permission at any time in Account. It doesn't affect care you've already had.",
        ),
        legal = listOf(
            "1. Information covered. This authorization covers the health information you give KIRVANA, including your answers, measurements, visit notes and test results, and information your doctors share with KIRVANA to care for you.",
            "2. Who may use and share it. KIRVANA, its affiliated cardiologists and clinical staff, and the laboratories and pharmacies involved in your care may use and share this information only for treatment, payment and health care operations.",
            "3. Purpose. The information is used to assess your heart risk, provide and coordinate care, and keep accurate medical records.",
            "4. Your rights. You may refuse to sign this authorization; your treatment does not depend on it. You may revoke it in writing or in Account at any time, except where KIRVANA has already acted on it. Information shared under this authorization may be re-disclosed by the recipient and may no longer be protected by federal privacy rules.",
            "5. Expiration. This authorization stays in effect until you revoke it or close your KIRVANA account.",
        ),
    )
    ConsentItem.TIPS -> ConsentDetailCopy(
        summary = listOf(
            "We look at your answers, like your age range and check results.",
            "We use them to choose tips and articles that fit you.",
            "Your care from your doctors doesn't depend on this setting.",
            "You can turn it off at any time in Account.",
        ),
        legal = listOf(
            "1. Scope. With your permission, KIRVANA processes your profile answers, heart risk check results and in-app activity to personalise educational content.",
            "2. Limits. Personalisation is performed within KIRVANA. Your information is not sold, is not used for third-party advertising and is not shared with content partners.",
            "3. Withdrawal. You may withdraw this permission at any time in Account. After withdrawal, content will no longer be personalised, and the information used only for personalisation will be deleted within 30 days.",
        ),
    )
    ConsentItem.RESEARCH -> ConsentDetailCopy(
        summary = listOf(
            "We remove your name and other details that could identify you.",
            "Heart researchers study the data to learn how to prevent heart disease.",
            "Researchers can't use it to contact you.",
            "You can stop sharing at any time in Account.",
        ),
        legal = listOf(
            "1. De-identification. Before any data is shared for research, KIRVANA removes direct identifiers in line with the HIPAA de-identification standard (45 CFR 164.514).",
            "2. Recipients. De-identified data may be shared with academic institutions and non-profit research organisations studying cardiovascular health under written data use agreements that forbid re-identification.",
            "3. Withdrawal. You may stop sharing at any time in Account. Data that has already been shared in de-identified form cannot be recalled.",
            "4. No payment. You will not be paid for the use of de-identified data, and taking part does not affect your care.",
        ),
    )
}

@Composable
fun ConsentDetailScreen(item: ConsentItem, onBack: () -> Unit, modifier: Modifier = Modifier) {
    val copy = item.detailCopy()
    Column(
        modifier
            .fillMaxSize()
            .background(KColors.ScreenBackground),
    ) {
        KTopBar(onBack = onBack, title = item.title)
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(top = 8.dp, bottom = 24.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = "In plain language",
                style = MaterialTheme.typography.titleLarge,
                color = KColors.Ink,
                modifier = Modifier.semantics { heading() },
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(KShapes.Card)
                    .background(KColors.Surface)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                copy.summary.forEach { line ->
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(
                            Modifier
                                .padding(top = 9.dp)
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(KColors.Primary),
                        )
                        Text(text = line, style = MaterialTheme.typography.bodyMedium, color = KColors.Ink)
                    }
                }
            }
            Text(
                text = "Full legal text",
                style = MaterialTheme.typography.titleLarge,
                color = KColors.Ink,
                modifier = Modifier
                    .padding(top = 16.dp)
                    .semantics { heading() },
            )
            copy.legal.forEach { paragraph ->
                Text(text = paragraph, style = MaterialTheme.typography.bodyMedium, color = KColors.OnSurfaceVariant)
            }
        }
    }
}

@Preview(name = "Consent detail – HIPAA", widthDp = 360, heightDp = 800)
@Composable
private fun ConsentDetailHipaaPreview() {
    KirvanaTheme { ConsentDetailScreen(item = ConsentItem.HIPAA, onBack = {}) }
}

@Preview(name = "Consent detail – Research", widthDp = 360, heightDp = 800)
@Composable
private fun ConsentDetailResearchPreview() {
    KirvanaTheme { ConsentDetailScreen(item = ConsentItem.RESEARCH, onBack = {}) }
}
```

- [ ] **Step 3f: Update `PermissionsGraph.kt`** (full file; Consent + detail are now real)

```kotlin
package com.example.kirvana.feature.permissions

import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.kirvana.navigation.MainTab
import com.example.kirvana.navigation.Routes
import com.example.kirvana.navigation.StubScreen
import com.example.kirvana.navigation.enterMain

fun NavGraphBuilder.permissionsGraph(nav: NavHostController) {
    composable(Routes.LOCATION) {
        LocationRoute(vm = activityPermissionsViewModel(), onDone = { nav.navigate(Routes.CONSENT) })
    }
    composable(Routes.CONSENT) {
        val vm: ConsentViewModel = viewModel(factory = ConsentViewModel.Factory)
        ConsentRoute(
            vm = vm,
            onBack = { nav.popBackStack() },
            onLearnMore = { item -> nav.navigate(Routes.consentDetail(item.routeArg)) },
            onContinue = { nav.navigate(Routes.NOTIFICATIONS) },
        )
    }
    composable(
        route = Routes.CONSENT_DETAIL,
        arguments = listOf(navArgument("item") { type = NavType.StringType }),
    ) { entry ->
        ConsentDetailScreen(
            item = ConsentItem.fromRouteArg(entry.arguments?.getString("item")),
            onBack = { nav.popBackStack() },
        )
    }
    composable(Routes.NOTIFICATIONS) {
        StubScreen("S-13 Notifications", "Continue" to { nav.navigate(Routes.ALL_SET) })
    }
    composable(Routes.ALL_SET) {
        StubScreen(
            "S-14 All set",
            "Start heart risk check" to { nav.enterMain(MainTab.CHECK) },
            "Go to Home" to { nav.enterMain(MainTab.HOME) },
        )
    }
}
```

- [ ] **Step 4: Run tests to verify they pass**

```bash
./gradlew :app:testDebugUnitTest --tests "com.example.kirvana.feature.permissions.ConsentViewModelTest"
./gradlew :app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.example.kirvana.feature.permissions.ConsentScreenTest
```
Expected: `BUILD SUCCESSFUL`, with 8 JVM tests and 3 instrumented tests passing.

- [ ] **Step 5: Manual check**
- Compare the previews with "S-12a Consent default" and "S-12b Consent given":
  - before ticking: 1dp grey border with radius 16 and a red "Required" pill with the emergency icon
  - after ticking: 2dp blue border with radius 20 and a green "Agreed" pill with a check
  - the switch thumb shows a check when on
  - the divider sits above the pinned bar
- The disabled grey "Continue" button is followed by the info line.
- At 200% font the cards scroll under the pinned bar, and the badge wraps without overlapping the title.
- TalkBack:
  - "I agree, checkbox, not checked" (one stop for the whole row)
  - "Personalised tips, Optional · Off, switch, off". Double-tap → "On".
  - "Learn more, button, double-tap to learn more about Anonymised research"
- Tap each "Learn more". The detail top bar shows the item title, back returns, and the toggles keep their state.
- The legal paragraphs are mock copy. Flag for legal review before release.

- [ ] **Step 6: Commit**

```bash
git add app/src/main/java/com/example/kirvana/feature/permissions app/src/main/res/drawable/ic_emergency.xml app/src/test/java/com/example/kirvana/feature/permissions app/src/androidTest/java/com/example/kirvana/feature/permissions
git commit -m "feat(permissions): privacy consent with required HIPAA checkbox and detail screens"
```

---

### Task 18: Notifications pre-permission + All set

**Screens:** S-13, S-14

**Files:**
- Create: `app/src/main/java/com/example/kirvana/feature/permissions/NotificationsScreen.kt`
- Create: `app/src/main/java/com/example/kirvana/feature/permissions/AllSetViewModel.kt`
- Create: `app/src/main/java/com/example/kirvana/feature/permissions/AllSetScreen.kt`
- Create: `app/src/main/res/drawable/ic_lab_research.xml` (Vector Asset)
- Modify: `app/src/main/java/com/example/kirvana/feature/permissions/PermissionsGraph.kt` (final version)
- Modify: `app/src/main/AndroidManifest.xml` (add `POST_NOTIFICATIONS`)
- Test: `app/src/test/java/com/example/kirvana/feature/permissions/AllSetViewModelTest.kt`
- Test: `app/src/androidTest/java/com/example/kirvana/feature/permissions/AllSetScreenTest.kt`

**Interfaces:**
- Consumes:
  - `PermissionsViewModel` and `activityPermissionsViewModel()` (Task 16)
  - `SessionStore.profile`, `UserProfile.displayName`
  - `ui.components.{BenefitRow, SpotIllustration, ScreenTitle, PrimaryButton, LinkButton, BottomActionBar}`
  - `ui.theme.{KColors, KShapes, KShadow, kShadow, KirvanaTheme}`
  - `navigation.{MainTab, enterMain, Routes}`
  - `R.drawable.ic_ecg_heart` (created in Phase 0 for `Wordmark`)
  - `MainDispatcherRule` (test util)
- Produces:
  - `NotificationsScreen(onAllow, onMaybeLater)`, `internal NotificationsRoute(vm, onDone)`
  - `class AllSetViewModel(session: SessionStore)` with `title: StateFlow<String>`, `companion { fun allSetTitle(displayName: String): String; Factory }`
  - `AllSetScreen(title, onStartCheck, onGoHome)`
  - final `permissionsGraph(nav)`

**Acceptance (from spec):**
- S-13:
  - A sample notification card on `PrimaryContainer` (radius 20, padding 20/16) holds a white inner card (radius 16, Small shadow). It contains:
    - a 20dp primary tile with `ecg_heart`, then "KIRVANA · now"
    - "Your video visit starts in 1 hour"
    - "Dr. Priya Raman, Cardiology · 3:00 PM. Tap to check your camera."
  - TalkBack reads it as one "Example notification".
  - Then "Never miss what matters" / "Turn on notifications for gentle, useful reminders. No ads."
  - Three `BenefitRow`s with icons on a 40dp column:
    - Visit reminders / A day before and an hour before (`event_available`)
    - Results ready / Know when your risk report is in (`lab_research`)
    - One daily heart tip / At a time you choose (`lightbulb`)
- "Allow notifications":
  - On API 33+, the system POST_NOTIFICATIONS dialog appears, and any result goes to ALL_SET.
  - Below 33 it records Granted and goes straight to ALL_SET.
  - "Maybe later" records Skipped and goes to ALL_SET.
- S-14:
  - `SpotIllustration(task_alt, favorite)`
  - "You're all set, {displayName}" from SessionStore, with the fallback "You're all set" when the name is blank
  - "Next, take your heart risk check. It's the first step to knowing your heart."
  - three fact rows: `timer` Takes about 10 minutes / `pause_circle` Pause and finish later / `verified` Reviewed by cardiologists
- "Start heart risk check" → `enterMain(MainTab.CHECK)`. "Go to Home" (`LinkButton`) → `enterMain(MainTab.HOME)`. Onboarding is cleared, and bottom nav starts.

- [ ] **Step 1: Write the failing test**

`app/src/test/java/com/example/kirvana/feature/permissions/AllSetViewModelTest.kt`
```kotlin
package com.example.kirvana.feature.permissions

import com.example.kirvana.data.session.SessionStore
import com.example.kirvana.testutil.MainDispatcherRule
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class AllSetViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    @Test
    fun titleUsesNickname() {
        val session = SessionStore()
        session.updateProfile { it.copy(firstName = "Margaret", nickname = "Maggie") }
        assertEquals("You're all set, Maggie", AllSetViewModel(session).title.value)
    }

    @Test
    fun titleFallsBackToFirstNameWhenNicknameBlank() {
        val session = SessionStore()
        session.updateProfile { it.copy(firstName = "Margaret", nickname = null) }
        assertEquals("You're all set, Margaret", AllSetViewModel(session).title.value)
    }

    @Test
    fun titleWithoutAnyNameHasNoTrailingComma() {
        assertEquals("You're all set", AllSetViewModel(SessionStore()).title.value)
        assertEquals("You're all set", AllSetViewModel.allSetTitle("   "))
    }

    @Test
    fun titleFollowsProfileUpdates() = runTest(mainRule.dispatcher) {
        val session = SessionStore()
        val vm = AllSetViewModel(session)
        backgroundScope.launch { vm.title.collect {} }
        session.updateProfile { it.copy(firstName = "Margaret", nickname = "Maggie") }
        advanceUntilIdle()
        assertEquals("You're all set, Maggie", vm.title.value)
    }
}
```

`app/src/androidTest/java/com/example/kirvana/feature/permissions/AllSetScreenTest.kt`
```kotlin
package com.example.kirvana.feature.permissions

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.kirvana.ui.theme.KirvanaTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class AllSetScreenTest {

    @get:Rule
    val rule = createComposeRule()

    @Test
    fun showsTitleAndRoutesBothActions() {
        val clicks = mutableListOf<String>()
        rule.setContent {
            KirvanaTheme {
                AllSetScreen(
                    title = AllSetViewModel.allSetTitle("Maggie"),
                    onStartCheck = { clicks += "check" },
                    onGoHome = { clicks += "home" },
                )
            }
        }
        rule.onNodeWithText("You're all set, Maggie").assertIsDisplayed()
        rule.onNodeWithText("Takes about 10 minutes").assertIsDisplayed()
        rule.onNodeWithText("Start heart risk check").performClick()
        rule.onNodeWithText("Go to Home").performClick()
        assertEquals(listOf("check", "home"), clicks)
    }

    @Test
    fun fallbackTitleWhenNoName() {
        rule.setContent {
            KirvanaTheme { AllSetScreen(title = AllSetViewModel.allSetTitle(""), onStartCheck = {}, onGoHome = {}) }
        }
        rule.onNodeWithText("You're all set").assertIsDisplayed()
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

```bash
./gradlew :app:testDebugUnitTest --tests "com.example.kirvana.feature.permissions.AllSetViewModelTest"
```
Expected: compilation FAILS with `Unresolved reference 'AllSetViewModel'`.

- [ ] **Step 3a: Add the `lab_research` icon.** Android Studio → New → Vector Asset → Material Symbols Rounded, `lab_research`, weight 400, fill 0, name `ic_lab_research`, 24dp. This creates `app/src/main/res/drawable/ic_lab_research.xml`. Skip if it already exists. Also confirm that `res/drawable/ic_ecg_heart.xml` exists from Phase 0. If it is missing, add it the same way (`ecg_heart` → `ic_ecg_heart`).

- [ ] **Step 3b: Implement `AllSetViewModel.kt`**

```kotlin
package com.example.kirvana.feature.permissions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.kirvana.data.session.SessionStore
import com.example.kirvana.di.appContainer
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class AllSetViewModel(session: SessionStore) : ViewModel() {

    val title: StateFlow<String> = session.profile
        .map { allSetTitle(it.displayName) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = allSetTitle(session.profile.value.displayName),
        )

    companion object {
        fun allSetTitle(displayName: String): String {
            val name = displayName.trim()
            return if (name.isEmpty()) "You're all set" else "You're all set, $name"
        }

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer { AllSetViewModel(session = appContainer().session) }
        }
    }
}
```

- [ ] **Step 3c: Implement `NotificationsScreen.kt`**

```kotlin
package com.example.kirvana.feature.permissions

import android.Manifest
import android.annotation.SuppressLint
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.kirvana.R
import com.example.kirvana.ui.components.BenefitRow
import com.example.kirvana.ui.components.BottomActionBar
import com.example.kirvana.ui.components.LinkButton
import com.example.kirvana.ui.components.PrimaryButton
import com.example.kirvana.ui.components.ScreenTitle
import com.example.kirvana.ui.theme.KColors
import com.example.kirvana.ui.theme.KShadow
import com.example.kirvana.ui.theme.KShapes
import com.example.kirvana.ui.theme.KirvanaTheme
import com.example.kirvana.ui.theme.kShadow

@SuppressLint("InlinedApi") // POST_NOTIFICATIONS is only launched when SDK_INT >= 33.
@Composable
internal fun NotificationsRoute(vm: PermissionsViewModel, onDone: () -> Unit) {
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        vm.onNotificationPermissionResult(granted)
        onDone()
    }
    NotificationsScreen(
        onAllow = {
            if (PermissionsViewModel.needsNotificationPermission(Build.VERSION.SDK_INT)) {
                launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                vm.onNotificationPermissionResult(granted = true) // notifications are on by default below API 33
                onDone()
            }
        },
        onMaybeLater = {
            vm.onNotificationsSkipped()
            onDone()
        },
    )
}

@Composable
fun NotificationsScreen(
    onAllow: () -> Unit,
    onMaybeLater: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier
            .fillMaxSize()
            .background(KColors.ScreenBackground)
            .statusBarsPadding(),
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(top = 24.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            SampleNotificationCard()
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ScreenTitle(text = "Never miss what matters")
                Text(
                    text = "Turn on notifications for gentle, useful reminders. No ads.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = KColors.OnSurfaceVariant,
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                BenefitRow(
                    icon = Icons.Rounded.EventAvailable,
                    title = "Visit reminders",
                    subtitle = "A day before and an hour before",
                )
                BenefitRow(
                    icon = ImageVector.vectorResource(R.drawable.ic_lab_research),
                    title = "Results ready",
                    subtitle = "Know when your risk report is in",
                )
                BenefitRow(
                    icon = Icons.Rounded.Lightbulb,
                    title = "One daily heart tip",
                    subtitle = "At a time you choose",
                )
            }
        }
        BottomActionBar {
            PrimaryButton(text = "Allow notifications", onClick = onAllow, modifier = Modifier.fillMaxWidth())
            LinkButton(text = "Maybe later", onClick = onMaybeLater, modifier = Modifier.align(Alignment.CenterHorizontally))
        }
    }
}

private const val SAMPLE_TITLE = "Your video visit starts in 1 hour"
private const val SAMPLE_BODY = "Dr. Priya Raman, Cardiology · 3:00 PM. Tap to check your camera."

@Composable
private fun SampleNotificationCard() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(KShapes.Card)
            .background(KColors.PrimaryContainer)
            .padding(horizontal = 16.dp, vertical = 20.dp)
            .clearAndSetSemantics {
                contentDescription = "Example notification. KIRVANA · now. $SAMPLE_TITLE. $SAMPLE_BODY"
            },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .kShadow(KShadow.Small, KShapes.Input)
                .clip(KShapes.Input)
                .background(KColors.Surface)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            NotificationAppRow()
            Text(
                text = SAMPLE_TITLE,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = KColors.Ink,
            )
            Text(text = SAMPLE_BODY, style = MaterialTheme.typography.bodySmall, color = KColors.OnSurfaceVariant)
        }
    }
}

/** Small wordmark row as shown in a system notification header: 20dp logo tile + "KIRVANA · now". */
@Composable
private fun NotificationAppRow() {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(20.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(KColors.Primary),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = ImageVector.vectorResource(R.drawable.ic_ecg_heart),
                contentDescription = null,
                tint = KColors.Surface,
                modifier = Modifier.size(14.dp),
            )
        }
        Text(text = "KIRVANA · now", style = MaterialTheme.typography.bodySmall, color = KColors.OnSurfaceVariant)
    }
}

@Preview(name = "S-13 Notifications", widthDp = 360, heightDp = 800)
@Composable
private fun NotificationsScreenPreview() {
    KirvanaTheme { NotificationsScreen(onAllow = {}, onMaybeLater = {}) }
}

@Preview(name = "S-13 Notifications – 200%", widthDp = 360, heightDp = 800, fontScale = 2f)
@Composable
private fun NotificationsScreenLargePreview() {
    KirvanaTheme { NotificationsScreen(onAllow = {}, onMaybeLater = {}) }
}
```

- [ ] **Step 3d: Implement `AllSetScreen.kt`**

```kotlin
package com.example.kirvana.feature.permissions

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.PauseCircle
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.kirvana.ui.components.BottomActionBar
import com.example.kirvana.ui.components.LinkButton
import com.example.kirvana.ui.components.PrimaryButton
import com.example.kirvana.ui.components.SpotIllustration
import com.example.kirvana.ui.theme.KColors
import com.example.kirvana.ui.theme.KShapes
import com.example.kirvana.ui.theme.KirvanaTheme

@Composable
internal fun AllSetRoute(vm: AllSetViewModel, onStartCheck: () -> Unit, onGoHome: () -> Unit) {
    val title by vm.title.collectAsStateWithLifecycle()
    AllSetScreen(title = title, onStartCheck = onStartCheck, onGoHome = onGoHome)
}

@Composable
fun AllSetScreen(
    title: String,
    onStartCheck: () -> Unit,
    onGoHome: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier
            .fillMaxSize()
            .background(KColors.ScreenBackground)
            .statusBarsPadding(),
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        ) {
            SpotIllustration(
                symbol = Icons.Rounded.TaskAlt,
                badge = Icons.Rounded.Favorite,
                size = 176.dp,
                modifier = Modifier.align(Alignment.CenterHorizontally),
            )
            Spacer(Modifier.size(0.dp)) // + 16dp gap = 16dp margin under the illustration
            Text(
                text = title,
                style = MaterialTheme.typography.headlineLarge,
                color = KColors.Ink,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { heading() },
            )
            Text(
                text = "Next, take your heart risk check. It's the first step to knowing your heart.",
                style = MaterialTheme.typography.bodyLarge,
                color = KColors.OnSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
            Column(
                modifier = Modifier
                    .padding(top = 8.dp)
                    .fillMaxWidth()
                    .clip(KShapes.Card)
                    .background(KColors.Surface)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                FactRow(Icons.Rounded.Timer, "Takes about 10 minutes")
                FactRow(Icons.Rounded.PauseCircle, "Pause and finish later")
                FactRow(Icons.Rounded.Verified, "Reviewed by cardiologists")
            }
        }
        BottomActionBar {
            PrimaryButton(text = "Start heart risk check", onClick = onStartCheck, modifier = Modifier.fillMaxWidth())
            LinkButton(text = "Go to Home", onClick = onGoHome, modifier = Modifier.align(Alignment.CenterHorizontally))
        }
    }
}

@Composable
private fun FactRow(icon: ImageVector, text: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = KColors.Primary, modifier = Modifier.size(24.dp))
        Text(text = text, style = MaterialTheme.typography.bodyMedium, color = KColors.Ink)
    }
}

@Preview(name = "S-14 All set", widthDp = 360, heightDp = 800)
@Composable
private fun AllSetPreview() {
    KirvanaTheme { AllSetScreen(title = "You're all set, Maggie", onStartCheck = {}, onGoHome = {}) }
}

@Preview(name = "S-14 All set – no name, 200%", widthDp = 360, heightDp = 800, fontScale = 2f)
@Composable
private fun AllSetFallbackLargePreview() {
    KirvanaTheme { AllSetScreen(title = "You're all set", onStartCheck = {}, onGoHome = {}) }
}
```

- [ ] **Step 3e: Final `PermissionsGraph.kt`**

```kotlin
package com.example.kirvana.feature.permissions

import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.kirvana.navigation.MainTab
import com.example.kirvana.navigation.Routes
import com.example.kirvana.navigation.enterMain

fun NavGraphBuilder.permissionsGraph(nav: NavHostController) {
    composable(Routes.LOCATION) {
        LocationRoute(vm = activityPermissionsViewModel(), onDone = { nav.navigate(Routes.CONSENT) })
    }
    composable(Routes.CONSENT) {
        val vm: ConsentViewModel = viewModel(factory = ConsentViewModel.Factory)
        ConsentRoute(
            vm = vm,
            onBack = { nav.popBackStack() },
            onLearnMore = { item -> nav.navigate(Routes.consentDetail(item.routeArg)) },
            onContinue = { nav.navigate(Routes.NOTIFICATIONS) },
        )
    }
    composable(
        route = Routes.CONSENT_DETAIL,
        arguments = listOf(navArgument("item") { type = NavType.StringType }),
    ) { entry ->
        ConsentDetailScreen(
            item = ConsentItem.fromRouteArg(entry.arguments?.getString("item")),
            onBack = { nav.popBackStack() },
        )
    }
    composable(Routes.NOTIFICATIONS) {
        NotificationsRoute(vm = activityPermissionsViewModel(), onDone = { nav.navigate(Routes.ALL_SET) })
    }
    composable(Routes.ALL_SET) {
        val vm: AllSetViewModel = viewModel(factory = AllSetViewModel.Factory)
        AllSetRoute(
            vm = vm,
            onStartCheck = { nav.enterMain(MainTab.CHECK) },
            onGoHome = { nav.enterMain(MainTab.HOME) },
        )
    }
}
```

- [ ] **Step 3f: Declare the permission in `app/src/main/AndroidManifest.xml`**, next to the location permission:

```xml
    <uses-permission android:name="android.permission.POST_NOTIFICATIONS" />
```

- [ ] **Step 4: Run tests to verify they pass**

```bash
./gradlew :app:testDebugUnitTest --tests "com.example.kirvana.feature.permissions.*"
./gradlew :app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.example.kirvana.feature.permissions.AllSetScreenTest
```
Expected: `BUILD SUCCESSFUL`. All permissions JVM tests pass: PermissionsViewModelTest 9, ConsentViewModelTest 8 and AllSetViewModelTest 4. The 2 instrumented tests also pass.

- [ ] **Step 5: Manual check**
- Compare the previews with "S-13 Notifications" and "S-14 All set":
  - the sample card's blue outer card holds a white inner card with a small shadow
  - the benefit icons sit on 40dp discs and the text aligns
  - the All set disc is 176dp, with a centred title and body and a white facts card (radius 24 in the design; `KShapes.Card` 20 is the closest token)
- On an API 34 emulator after a fresh install, run the full flow Profile → Location → Consent → Notifications:
  - "Allow notifications" shows the system dialog. Either answer lands on All set.
  - "Maybe later" also lands on All set.
- On an API 30 emulator, "Allow notifications" goes straight to All set with no dialog.
- The All set title reads "You're all set, Maggie" when the profile nickname is Maggie. It reads "You're all set, Margaret" when the nickname is blank.
- "Start heart risk check" opens the Check tab with the bottom nav, and Back exits the app instead of returning to onboarding. "Go to Home" opens Home.
- At 200% font both screens scroll and nothing is clipped.
- TalkBack:
  - The sample card is read once as "Example notification. KIRVANA · now. Your video visit starts in 1 hour. …"
  - The All set title is announced as a heading.

- [ ] **Step 6: Commit**

```bash
git add app/src/main/java/com/example/kirvana/feature/permissions app/src/main/res/drawable/ic_lab_research.xml app/src/main/AndroidManifest.xml app/src/test/java/com/example/kirvana/feature/permissions app/src/androidTest/java/com/example/kirvana/feature/permissions
git commit -m "feat(permissions): notifications pre-permission and all-set hand-off to main"
```


## Track D — Learn (S-15a → S-18)

Track D delivers the Learn tab (list with search, category chips, loading skeleton and empty states) and the three detail screens it opens: Article (with the text size sheet), Video (mock player with captions and transcript) and Gallery (pager with 48dp arrows). Everything lives in `com.example.kirvana.feature.learn` and is wired up through `feature/learn/LearnGraph.kt`.
Order: run Task 19, then Task 20. Task 20 creates `Bookmarks.kt` and `LearnActions.kt`, which Tasks 21 and 22 both use. After that, Tasks 21 and 22 can run in parallel. Each one swaps out only its own `composable(...)` block in `LearnGraph.kt`.
Assumption from the contract: `MockContentRepository` simulates latency with a plain `delay(latencyMs)` on the caller's dispatcher (no `withContext`), so virtual time in `runTest` controls it.

---

### Task 19: Learn list (search, chips, loading, empty)

**Screens:** S-15a, S-15b, S-15c

**Files:**
- Create: `app/src/main/java/com/example/kirvana/feature/learn/LearnShared.kt`
- Create: `app/src/main/java/com/example/kirvana/feature/learn/LearnViewModel.kt`
- Create: `app/src/main/java/com/example/kirvana/feature/learn/LearnScreen.kt`
- Modify: `app/src/main/java/com/example/kirvana/feature/learn/LearnGraph.kt` (replace the Phase 0 stub)
- Test: `app/src/test/java/com/example/kirvana/feature/learn/LearnViewModelTest.kt`
- Test: `app/src/test/java/com/example/kirvana/feature/learn/LearnRoutingTest.kt`
- Test: `app/src/androidTest/java/com/example/kirvana/feature/learn/LearnScreenTest.kt`

**Interfaces:**
- Consumes (contract):
  - `ContentRepository.list(query: String, category: Category): List<ContentItem>` (featured first), `MockContentRepository(latencyMs: Long = 800)`, `MockContent.items`
  - `Category`, `ContentItem`, `ContentType`
  - `Routes.LEARN/ARTICLE/VIDEO/GALLERY`, `Routes.article(id)`, `Routes.video(id)`, `Routes.gallery(id)`, `StubScreen(label, vararg actions)`
  - `CreationExtras.appContainer()`
  - Components: `ScreenTitle`, `ChipRow`, `FeaturedArticleCard`, `CompactMediaRow`, `SkeletonBlock`, `SpotIllustration`, `SecondaryButton`
  - Theme: `KColors`, `KShapes`, `Dimens`, `KirvanaTheme`
  - Test helpers: `MainDispatcherRule`
  - Libraries (added in Phase 0): `lifecycle-viewmodel-compose`, `lifecycle-runtime-compose`, `navigation-compose`, `material-icons-extended`, `kotlinx-coroutines-test`
- Produces:
  - `fun NavGraphBuilder.learnGraph(nav: NavHostController)` (LEARN real; ARTICLE/VIDEO/GALLERY are stubs until Tasks 20–22)
  - `sealed interface LearnUiState { data object Loading; data class Content(val featured: ContentItem?, val rows: List<ContentItem>); data class Empty(val query: String, val category: Category) }`
  - `class LearnViewModel(content: ContentRepository)` with `query: StateFlow<String>`, `category: StateFlow<Category>`, `uiState: StateFlow<LearnUiState>`, `onQueryChange(String)`, `onCategorySelect(Category)`, `clearSearch()`, `companion object { const val SEARCH_DEBOUNCE_MS = 300L; val Factory }`
  - `@Composable fun LearnRoute(onOpen: (ContentItem) -> Unit, viewModel: LearnViewModel = viewModel(factory = LearnViewModel.Factory))`
  - `@Composable fun LearnScreen(query: String, category: Category, uiState: LearnUiState, onQueryChange: (String) -> Unit, onCategorySelect: (Category) -> Unit, onClearSearch: () -> Unit, onOpen: (ContentItem) -> Unit, modifier: Modifier = Modifier)`
  - `internal fun routeFor(item: ContentItem): String`, `internal fun placeholderCaption(prefix: String, raw: String): String` (used by Tasks 20–22)

**Acceptance (from spec):**
- "Learn" screen title (28/36). Search field "Search articles and videos" (56dp, radius 16, 1dp `#8C93A0` border, 2dp primary when focused, leading `search` icon). When the field has text, a trailing 48dp `close` button with contentDescription "Clear search" appears. IME action is Search.
- Search is debounced by 300ms. A blank query loads immediately. Each settled query or category shows Loading first, then Content or Empty.
- Category chips come from `Category.entries`: All, Heart Health, Nutrition, Exercise, Lifestyle, Mental Wellbeing. They scroll sideways with a 24dp start padding, and the cut-off chip signals there's more.
- Content shows the featured article card (bottom-padded 24h), then compact rows with a 12dp gap. The list has bottom content padding of 80dp nav + system nav inset + 24dp so the last item clears the bottom nav, which `KirvanaRoot` draws for the LEARN route.
- Loading (S-15b): the skeleton mirrors the featured card (140dp image plus 3 text bars) and 3 compact rows (88dp thumb plus 4 bars), using a slow pulse (`SkeletonBlock`). The parent node has contentDescription "Loading articles" and a polite liveRegion. Child semantics are cleared.
- Empty search (S-15c):
  - Shows `search_off` with a `favorite` badge (144dp), title `No results for "<query>"` and body `Try one word, like "potassium", or check the spelling.`
  - SecondaryButton "Clear search" clears the query.
  - Empty category with a blank query: "No videos here yet" / "Try another topic." / "Show all", which selects ALL.
  - The title is a heading with a polite liveRegion.
- Tapping an item routes by type to `article/{id}`, `video/{id}` or `gallery/{id}`.
- 200% font scale: the header stays usable, no text container has a fixed height, and the empty state scrolls.

- [ ] **Step 1: Write the failing tests**

`app/src/test/java/com/example/kirvana/feature/learn/LearnViewModelTest.kt`
```kotlin
package com.example.kirvana.feature.learn

import com.example.kirvana.data.content.ContentRepository
import com.example.kirvana.data.content.MockContentRepository
import com.example.kirvana.data.model.Category
import com.example.kirvana.data.model.ContentItem
import com.example.kirvana.testutil.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LearnViewModelTest {

    @get:Rule val mainRule = MainDispatcherRule()

    /** Records every query that actually reached the repository. */
    private class CountingRepo(
        private val delegate: ContentRepository = MockContentRepository(latencyMs = 800),
    ) : ContentRepository by delegate {
        val queries = mutableListOf<String>()
        override suspend fun list(query: String, category: Category): List<ContentItem> {
            queries += query
            return delegate.list(query, category)
        }
    }

    private fun TestScope.subscribe(vm: LearnViewModel) {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
    }

    private fun TestScope.advance(ms: Long) {
        advanceTimeBy(ms)
        runCurrent()
    }

    @Test
    fun initialLoad_goesFromLoadingToContent_withFeaturedFirst() = runTest {
        val vm = LearnViewModel(MockContentRepository(latencyMs = 800))
        subscribe(vm)

        assertEquals(LearnUiState.Loading, vm.uiState.value)

        advance(800)
        val state = vm.uiState.value
        assertTrue("expected Content but was $state", state is LearnUiState.Content)
        state as LearnUiState.Content
        assertEquals("bp-explained", state.featured?.id)
        assertTrue(state.rows.isNotEmpty())
        assertTrue(state.rows.none { it.id == "bp-explained" })
    }

    @Test
    fun noMatchingQuery_showsLoadingThenEmpty() = runTest {
        val vm = LearnViewModel(MockContentRepository(latencyMs = 800))
        subscribe(vm)
        advance(800)

        vm.onQueryChange("potassium smoothie")
        advance(150)
        assertTrue("old results stay while typing", vm.uiState.value is LearnUiState.Content)

        advance(200) // debounce (300ms) has now elapsed
        assertEquals(LearnUiState.Loading, vm.uiState.value)

        advance(800)
        assertEquals(LearnUiState.Empty("potassium smoothie", Category.ALL), vm.uiState.value)
    }

    @Test
    fun emptyCategory_withBlankQuery_showsEmpty() = runTest {
        val vm = LearnViewModel(MockContentRepository(latencyMs = 800))
        subscribe(vm)
        advance(800)

        vm.onCategorySelect(Category.MENTAL_WELLBEING)
        runCurrent()
        assertEquals(Category.MENTAL_WELLBEING, vm.category.value)
        assertEquals(LearnUiState.Loading, vm.uiState.value)

        advance(800)
        assertEquals(LearnUiState.Empty("", Category.MENTAL_WELLBEING), vm.uiState.value)
    }

    @Test
    fun debounce_collapsesRapidTyping_intoOneLoad() = runTest {
        val repo = CountingRepo()
        val vm = LearnViewModel(repo)
        subscribe(vm)
        advance(800)

        listOf("p", "po", "pot", "pota", "potas", "potassium").forEach {
            vm.onQueryChange(it)
            advance(100)
        }
        advance(300 + 800)

        assertEquals(listOf("", "potassium"), repo.queries)
        val state = vm.uiState.value as LearnUiState.Content
        assertTrue((listOfNotNull(state.featured) + state.rows).any { it.id == "potassium-foods" })
    }

    @Test
    fun clearSearch_resetsQuery_andReloadsImmediately() = runTest {
        val vm = LearnViewModel(MockContentRepository(latencyMs = 800))
        subscribe(vm)
        advance(800)
        vm.onQueryChange("potassium smoothie")
        advance(300 + 800)
        assertTrue(vm.uiState.value is LearnUiState.Empty)

        vm.clearSearch()
        assertEquals("", vm.query.value)
        runCurrent()
        assertEquals(LearnUiState.Loading, vm.uiState.value)
        advance(800)
        assertTrue(vm.uiState.value is LearnUiState.Content)
    }
}
```

`app/src/test/java/com/example/kirvana/feature/learn/LearnRoutingTest.kt`
```kotlin
package com.example.kirvana.feature.learn

import com.example.kirvana.data.content.MockContent
import org.junit.Assert.assertEquals
import org.junit.Test

class LearnRoutingTest {
    private fun item(id: String) = MockContent.items.first { it.id == id }

    @Test fun article_routesToArticle() = assertEquals("article/bp-explained", routeFor(item("bp-explained")))
    @Test fun video_routesToVideo() = assertEquals("video/gentle-exercises", routeFor(item("gentle-exercises")))
    @Test fun gallery_routesToGallery() = assertEquals("gallery/heart-meals", routeFor(item("heart-meals")))

    @Test fun placeholderCaption_addsPrefixOnce() {
        assertEquals("photo: oatmeal, berries, walnuts", placeholderCaption("photo", "oatmeal, berries, walnuts"))
        assertEquals("video: seated arm raises", placeholderCaption("video", "video: seated arm raises"))
    }
}
```

`app/src/androidTest/java/com/example/kirvana/feature/learn/LearnScreenTest.kt`
```kotlin
package com.example.kirvana.feature.learn

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.kirvana.data.content.MockContent
import com.example.kirvana.data.model.Category
import com.example.kirvana.ui.theme.KirvanaTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class LearnScreenTest {

    @get:Rule val composeRule = createComposeRule()

    private val featured = MockContent.items.first { it.featured }

    @Test
    fun emptySearch_clearSearchButton_restoresList() {
        composeRule.setContent {
            KirvanaTheme {
                var query by remember { mutableStateOf("potassium smoothie") }
                val state = if (query.isBlank()) LearnUiState.Content(featured, emptyList())
                else LearnUiState.Empty(query, Category.ALL)
                LearnScreen(
                    query = query, category = Category.ALL, uiState = state,
                    onQueryChange = { query = it }, onCategorySelect = {},
                    onClearSearch = { query = "" }, onOpen = {},
                )
            }
        }

        composeRule.onNodeWithText("No results for \"potassium smoothie\"").assertIsDisplayed()
        composeRule.onNodeWithText("Try one word, like \"potassium\", or check the spelling.").assertIsDisplayed()

        composeRule.onNodeWithText("Clear search").performClick()

        composeRule.onNodeWithText("No results for \"potassium smoothie\"").assertDoesNotExist()
        composeRule.onNodeWithText(featured.title).assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Clear search").assertDoesNotExist() // trailing ✕ hidden when empty
    }

    @Test
    fun emptyCategory_showAll_selectsAll() {
        var selected: Category? = null
        composeRule.setContent {
            KirvanaTheme {
                LearnScreen(
                    query = "", category = Category.MENTAL_WELLBEING,
                    uiState = LearnUiState.Empty("", Category.MENTAL_WELLBEING),
                    onQueryChange = {}, onCategorySelect = { selected = it },
                    onClearSearch = {}, onOpen = {},
                )
            }
        }
        composeRule.onNodeWithText("No videos here yet").assertIsDisplayed()
        composeRule.onNodeWithText("Show all").performClick()
        assertEquals(Category.ALL, selected)
    }

    @Test
    fun loading_isAnnouncedAsLoadingArticles() {
        composeRule.setContent {
            KirvanaTheme {
                LearnScreen(
                    query = "", category = Category.ALL, uiState = LearnUiState.Loading,
                    onQueryChange = {}, onCategorySelect = {}, onClearSearch = {}, onOpen = {},
                )
            }
        }
        composeRule.onNodeWithContentDescription("Loading articles").assertExists()
    }

    @Test
    fun trailingClearIcon_clearsQuery() {
        composeRule.setContent {
            KirvanaTheme {
                var query by remember { mutableStateOf("potassium") }
                LearnScreen(
                    query = query, category = Category.ALL,
                    uiState = LearnUiState.Content(null, MockContent.items.filter { it.id == "potassium-foods" }),
                    onQueryChange = { query = it }, onCategorySelect = {},
                    onClearSearch = { query = "" }, onOpen = {},
                )
            }
        }
        composeRule.onNodeWithContentDescription("Clear search").performClick()
        composeRule.onNodeWithContentDescription("Clear search").assertDoesNotExist()
    }
}
```

- [ ] **Step 2: Run the tests and confirm they fail**

```
./gradlew :app:testDebugUnitTest --tests "com.example.kirvana.feature.learn.*"
```
Expected: compilation FAILS with `Unresolved reference 'LearnViewModel'`, `'LearnUiState'`, `'routeFor'` and `'placeholderCaption'`.

- [ ] **Step 3a: Implement `LearnShared.kt`**

```kotlin
package com.example.kirvana.feature.learn

import com.example.kirvana.data.model.ContentItem
import com.example.kirvana.data.model.ContentType
import com.example.kirvana.navigation.Routes

/** Detail route for a Learn item, chosen by its content type. */
internal fun routeFor(item: ContentItem): String = when (item.type) {
    ContentType.ARTICLE -> Routes.article(item.id)
    ContentType.VIDEO -> Routes.video(item.id)
    ContentType.GALLERY -> Routes.gallery(item.id)
}

/**
 * Caption for an ImagePlaceholder in the "<prefix>: <subject>" form used by the design
 * ("photo: oatmeal, berries, walnuts", "video: seated arm raises").
 * A caption that already has a prefix is returned unchanged.
 */
internal fun placeholderCaption(prefix: String, raw: String): String =
    if (raw.contains(':')) raw else "$prefix: $raw"
```

- [ ] **Step 3b: Implement `LearnViewModel.kt`**

```kotlin
package com.example.kirvana.feature.learn

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.kirvana.data.content.ContentRepository
import com.example.kirvana.data.model.Category
import com.example.kirvana.data.model.ContentItem
import com.example.kirvana.di.appContainer
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.transformLatest

sealed interface LearnUiState {
    data object Loading : LearnUiState
    data class Content(val featured: ContentItem?, val rows: List<ContentItem>) : LearnUiState
    data class Empty(val query: String, val category: Category) : LearnUiState
}

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
class LearnViewModel(private val content: ContentRepository) : ViewModel() {

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val _category = MutableStateFlow(Category.ALL)
    val category: StateFlow<Category> = _category.asStateFlow()

    /** Typing settles after 300ms. A blank query (first load, or after clearing) applies right away. */
    private val settledQuery: Flow<String> = _query
        .debounce { typed -> if (typed.isBlank()) 0L else SEARCH_DEBOUNCE_MS }
        .map { it.trim() }
        .distinctUntilChanged()

    val uiState: StateFlow<LearnUiState> = combine(settledQuery, _category) { q, c -> q to c }
        .transformLatest { (q, c) ->
            emit(LearnUiState.Loading)
            emit(toLearnUiState(q, c, content.list(q, c)))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LearnUiState.Loading)

    fun onQueryChange(value: String) { _query.value = value }

    fun onCategorySelect(value: Category) { _category.value = value }

    fun clearSearch() { _query.value = "" }

    companion object {
        const val SEARCH_DEBOUNCE_MS = 300L

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer { LearnViewModel(appContainer().content) }
        }
    }
}

internal fun toLearnUiState(query: String, category: Category, items: List<ContentItem>): LearnUiState {
    if (items.isEmpty()) return LearnUiState.Empty(query, category)
    val featured = items.firstOrNull { it.featured }
    return LearnUiState.Content(featured = featured, rows = items.filterNot { it.id == featured?.id })
}
```

- [ ] **Step 3c: Implement `LearnScreen.kt`**

```kotlin
package com.example.kirvana.feature.learn

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.kirvana.data.content.MockContent
import com.example.kirvana.data.model.Category
import com.example.kirvana.data.model.ContentItem
import com.example.kirvana.ui.components.ChipRow
import com.example.kirvana.ui.components.CompactMediaRow
import com.example.kirvana.ui.components.FeaturedArticleCard
import com.example.kirvana.ui.components.ScreenTitle
import com.example.kirvana.ui.components.SecondaryButton
import com.example.kirvana.ui.components.SkeletonBlock
import com.example.kirvana.ui.components.SpotIllustration
import com.example.kirvana.ui.theme.Dimens
import com.example.kirvana.ui.theme.KColors
import com.example.kirvana.ui.theme.KShapes
import com.example.kirvana.ui.theme.KirvanaTheme
import kotlinx.coroutines.Dispatchers

private const val SEARCH_PLACEHOLDER = "Search articles and videos"
private val CategoryLabels = Category.entries.map { it.label }

@Composable
fun LearnRoute(
    onOpen: (ContentItem) -> Unit,
    viewModel: LearnViewModel = viewModel(factory = LearnViewModel.Factory),
) {
    // Main.immediate gives the text field a synchronous read-back, so the cursor doesn't jump.
    val query by viewModel.query.collectAsStateWithLifecycle(context = Dispatchers.Main.immediate)
    val category by viewModel.category.collectAsStateWithLifecycle()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LearnScreen(
        query = query,
        category = category,
        uiState = uiState,
        onQueryChange = viewModel::onQueryChange,
        onCategorySelect = viewModel::onCategorySelect,
        onClearSearch = viewModel::clearSearch,
        onOpen = onOpen,
    )
}

@Composable
fun LearnScreen(
    query: String,
    category: Category,
    uiState: LearnUiState,
    onQueryChange: (String) -> Unit,
    onCategorySelect: (Category) -> Unit,
    onClearSearch: () -> Unit,
    onOpen: (ContentItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    // The bottom nav (80dp) is drawn over this screen by KirvanaRoot, so scrolling content must clear it.
    val navInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val bottomClearance = Dimens.BottomNavHeight + navInset + Dimens.ScreenMargin

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(KColors.ScreenBackground)
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(top = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        ScreenTitle("Learn", Modifier.padding(horizontal = Dimens.ScreenMargin))
        LearnSearchField(
            value = query,
            onValueChange = onQueryChange,
            onClear = onClearSearch,
            modifier = Modifier.padding(horizontal = Dimens.ScreenMargin),
        )
        ChipRow(
            labels = CategoryLabels,
            selected = category.label,
            onSelect = { label -> onCategorySelect(Category.entries.first { it.label == label }) },
        )
        val body = Modifier.weight(1f).fillMaxWidth()
        when (uiState) {
            LearnUiState.Loading -> LearnLoading(body)
            is LearnUiState.Content -> LearnList(uiState, onOpen, bottomClearance, body)
            is LearnUiState.Empty -> LearnEmpty(
                state = uiState,
                onClearSearch = onClearSearch,
                onShowAll = { onCategorySelect(Category.ALL) },
                bottomClearance = bottomClearance,
                modifier = body,
            )
        }
    }
}

@Composable
private fun LearnSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val keyboard = LocalSoftwareKeyboardController.current
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        textStyle = MaterialTheme.typography.bodyMedium.copy(color = KColors.Ink),
        cursorBrush = SolidColor(KColors.Primary),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { keyboard?.hide() }), // results already update live
        interactionSource = interaction,
        modifier = modifier
            .fillMaxWidth()
            .semantics { contentDescription = SEARCH_PLACEHOLDER },
        decorationBox = { innerField ->
            Row(
                modifier = Modifier
                    .heightIn(min = Dimens.FieldHeight)
                    .background(KColors.Surface, KShapes.Input)
                    .border(
                        width = if (focused) 2.dp else 1.dp,
                        color = if (focused) KColors.Primary else KColors.FieldBorder,
                        shape = KShapes.Input,
                    )
                    .padding(start = 16.dp, end = if (value.isEmpty()) 16.dp else 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Icon(Icons.Rounded.Search, contentDescription = null, tint = KColors.OnSurfaceVariant)
                Box(Modifier.weight(1f).padding(vertical = 16.dp)) {
                    if (value.isEmpty()) {
                        Text(
                            text = SEARCH_PLACEHOLDER,
                            style = MaterialTheme.typography.bodyMedium,
                            color = KColors.OnSurfaceVariant,
                            modifier = Modifier.clearAndSetSemantics { }, // already the field's description
                        )
                    }
                    innerField()
                }
                if (value.isNotEmpty()) {
                    IconButton(onClick = onClear, modifier = Modifier.size(Dimens.MinTouch)) {
                        Icon(Icons.Rounded.Close, contentDescription = "Clear search", tint = KColors.OnSurfaceVariant)
                    }
                }
            }
        },
    )
}

@Composable
private fun LearnList(
    content: LearnUiState.Content,
    onOpen: (ContentItem) -> Unit,
    bottomClearance: Dp,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(bottom = bottomClearance),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        content.featured?.let { featured ->
            item(key = featured.id) {
                FeaturedArticleCard(
                    item = featured,
                    onClick = { onOpen(featured) },
                    modifier = Modifier.padding(start = Dimens.ScreenMargin, end = Dimens.ScreenMargin, bottom = 4.dp),
                )
            }
        }
        items(content.rows, key = { it.id }) { item ->
            CompactMediaRow(
                item = item,
                onClick = { onOpen(item) },
                modifier = Modifier.padding(horizontal = Dimens.ScreenMargin),
            )
        }
    }
}

@Composable
private fun SkeletonLine(height: Dp, fraction: Float) {
    SkeletonBlock(Modifier.fillMaxWidth(fraction).height(height), shape = RoundedCornerShape(4.dp))
}

/** S-15b: mirrors the featured card and 3 compact rows. TalkBack hears one "Loading articles" node. */
@Composable
private fun LearnLoading(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clearAndSetSemantics {
                contentDescription = "Loading articles"
                liveRegion = LiveRegionMode.Polite
            }
            .padding(horizontal = Dimens.ScreenMargin),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SkeletonBlock(Modifier.fillMaxWidth().height(140.dp), shape = KShapes.Card)
            SkeletonLine(14.dp, 0.4f)
            SkeletonLine(18.dp, 0.85f)
            SkeletonLine(14.dp, 0.6f)
        }
        repeat(3) {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                SkeletonBlock(Modifier.size(88.dp), shape = KShapes.Input)
                Column(
                    modifier = Modifier.weight(1f).padding(top = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    SkeletonLine(14.dp, 0.4f)
                    SkeletonLine(16.dp, 0.95f)
                    SkeletonLine(16.dp, 0.7f)
                    SkeletonLine(14.dp, 0.55f)
                }
            }
        }
    }
}

/** S-15c, plus the empty-category variant. */
@Composable
private fun LearnEmpty(
    state: LearnUiState.Empty,
    onClearSearch: () -> Unit,
    onShowAll: () -> Unit,
    bottomClearance: Dp,
    modifier: Modifier = Modifier,
) {
    val searching = state.query.isNotBlank()
    val title = if (searching) "No results for \"${state.query}\"" else "No videos here yet"
    val body = if (searching) "Try one word, like \"potassium\", or check the spelling." else "Try another topic."
    val action = if (searching) "Clear search" else "Show all"

    BoxWithConstraints(modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .heightIn(min = maxHeight)
                .padding(start = 32.dp, end = 32.dp, top = 16.dp, bottom = bottomClearance),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
        ) {
            SpotIllustration(
                symbol = Icons.Rounded.SearchOff,
                badge = Icons.Rounded.FavoriteBorder,
                size = 144.dp,
                modifier = Modifier.padding(bottom = 8.dp),
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = KColors.Ink,
                textAlign = TextAlign.Center,
                modifier = Modifier.semantics {
                    heading()
                    liveRegion = LiveRegionMode.Polite
                },
            )
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = KColors.OnSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            SecondaryButton(
                text = action,
                onClick = if (searching) onClearSearch else onShowAll,
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
            )
        }
    }
}

@Preview(name = "S-15a Learn list", widthDp = 360, heightDp = 800)
@Composable
private fun LearnListPreview() {
    val featured = MockContent.items.first { it.featured }
    KirvanaTheme {
        LearnScreen(
            query = "", category = Category.ALL,
            uiState = LearnUiState.Content(featured, MockContent.items.filterNot { it.id == featured.id }),
            onQueryChange = {}, onCategorySelect = {}, onClearSearch = {}, onOpen = {},
        )
    }
}

@Preview(name = "S-15b Learn loading", widthDp = 360, heightDp = 800)
@Composable
private fun LearnLoadingPreview() {
    KirvanaTheme {
        LearnScreen("", Category.ALL, LearnUiState.Loading, {}, {}, {}, {})
    }
}

@Preview(name = "S-15c Learn empty", widthDp = 360, heightDp = 800)
@Composable
private fun LearnEmptyPreview() {
    KirvanaTheme {
        LearnScreen(
            "potassium smoothie", Category.ALL,
            LearnUiState.Empty("potassium smoothie", Category.ALL), {}, {}, {}, {},
        )
    }
}
```

- [ ] **Step 3d: Replace `LearnGraph.kt`**

```kotlin
package com.example.kirvana.feature.learn

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.kirvana.navigation.Routes
import com.example.kirvana.navigation.StubScreen

private val idArgument = listOf(navArgument("id") { type = NavType.StringType })

fun NavGraphBuilder.learnGraph(nav: NavHostController) {
    val back: () -> Unit = { nav.popBackStack() }

    composable(Routes.LEARN) {
        LearnRoute(onOpen = { item -> nav.navigate(routeFor(item)) })
    }

    // ARTICLE: replaced in Task 20
    composable(Routes.ARTICLE, arguments = idArgument) { entry ->
        StubScreen("Article ${entry.arguments?.getString("id")}", "Back" to back)
    }

    // VIDEO: replaced in Task 21
    composable(Routes.VIDEO, arguments = idArgument) { entry ->
        StubScreen("Video ${entry.arguments?.getString("id")}", "Back" to back)
    }

    // GALLERY: replaced in Task 22
    composable(Routes.GALLERY, arguments = idArgument) { entry ->
        StubScreen("Gallery ${entry.arguments?.getString("id")}", "Back" to back)
    }
}
```

- [ ] **Step 4: Run the tests and confirm they pass**

```
./gradlew :app:testDebugUnitTest --tests "com.example.kirvana.feature.learn.LearnViewModelTest"
./gradlew :app:testDebugUnitTest --tests "com.example.kirvana.feature.learn.LearnRoutingTest"
./gradlew :app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.example.kirvana.feature.learn.LearnScreenTest
```
Expected: BUILD SUCCESSFUL, with 5 + 4 + 4 tests passing.

- [ ] **Step 5: Manual check**
- Compare the three previews with frames S-15a, S-15b and S-15c in `KIRVANA v2 Blue.dc.html`. Check:
  - 24dp margins, 16dp gaps, 56dp search field, 40dp chips with the cut-off last chip
  - featured card, then the 88dp compact rows
- On the emulator, open the Learn tab:
  - It shows the skeleton for about 0.8s, then the list.
  - Scroll to the bottom. The last row sits fully above the 80dp bottom nav.
  - Type "potassium smoothie". Results stay put while you type, then the skeleton appears, then the empty state. The ✕ and "Clear search" both bring the list back.
  - Tap "Mental Wellbeing" to see "No videos here yet". "Show all" selects All.
- Tap the featured card to reach the Article stub, the video row to reach the Video stub, and the gallery row to reach the Gallery stub.
- TalkBack:
  - While loading, you hear "Loading articles" once.
  - The empty title is announced.
  - The search field reads "Search articles and videos, edit box".
  - Chips report their selected state.
- At 200% font (Settings → Display size and text), titles wrap, nothing is clipped, and the empty state scrolls.
- With Developer options → Remove animations on, the skeleton is static.

- [ ] **Step 6: Commit**
```
git add app/src/main/java/com/example/kirvana/feature/learn/ app/src/test/java/com/example/kirvana/feature/learn/ app/src/androidTest/java/com/example/kirvana/feature/learn/
git commit -m "feat(learn): Learn list with debounced search, category chips, skeleton and empty states"
```

---

### Task 20: Article detail + text size sheet

**Screens:** S-16a, S-16b, S-16c

**Files:**
- Create: `app/src/main/java/com/example/kirvana/feature/learn/Bookmarks.kt`
- Create: `app/src/main/java/com/example/kirvana/feature/learn/LearnActions.kt`
- Create: `app/src/main/java/com/example/kirvana/feature/learn/ArticleViewModel.kt`
- Create: `app/src/main/java/com/example/kirvana/feature/learn/ArticleScreen.kt`
- Create: `app/src/main/java/com/example/kirvana/feature/learn/TextSizeSheet.kt`
- Create (only if Phase 0 didn't add it): `app/src/main/res/drawable/ic_text_increase.xml`
- Modify: `app/src/main/java/com/example/kirvana/feature/learn/LearnGraph.kt` (ARTICLE block)
- Test: `app/src/test/java/com/example/kirvana/feature/learn/ArticleViewModelTest.kt`
- Test: `app/src/androidTest/java/com/example/kirvana/feature/learn/ArticleScreenTest.kt`

**Interfaces:**
- Consumes (contract):
  - `ContentRepository.article(id)` and `.list("", Category.ALL)`
  - `Article`, `ArticleSection`, `ContentItem`
  - `TextSize { DEFAULT(18,27,"Default"), LARGE(22,33,"Large"), EXTRA_LARGE(26,39,"Extra large") }`
  - `ReadingPrefsRepository { val textSize: Flow<TextSize>; suspend fun setTextSize(size) }`, `InMemoryReadingPrefs`
  - `LocalSnackbarHostState` (navigation/KirvanaRoot.kt)
  - `KTopBar`, `KIconAction`, `ImagePlaceholder`, `TypeRow`, `CompactMediaRow`, `PrimaryButton`
  - `ContentType.icon()`, `ContentType.label()`, `KTextExtras.ArticleLarge/ArticleXL`, `KShapes.Sheet`
  - From Task 19: `routeFor`, `placeholderCaption`
- Produces (used by Tasks 21–22):
  - `internal open class BookmarkStore { val ids: StateFlow<Set<String>>; fun toggle(id: String); fun remove(id: String) }` and `internal object Bookmarks : BookmarkStore()`
  - `internal fun Context.shareContent(title: String)`
  - `@Composable internal fun BookmarkAction(bookmarked: Boolean, onToggle: () -> Unit, onUndo: () -> Unit, snackbarHostState: SnackbarHostState)`
  - `@Composable internal fun DetailLoading(contentDescription: String, modifier: Modifier = Modifier)`
  - `data class ArticleUiState(article: Article? = null, related: List<ContentItem> = emptyList(), bookmarked: Boolean = false, textSize: TextSize = TextSize.DEFAULT)`
  - `class ArticleViewModel internal constructor(id: String, content: ContentRepository, readingPrefs: ReadingPrefsRepository, bookmarks: BookmarkStore = Bookmarks)` with `uiState`, `toggleBookmark()`, `undoBookmark()`, `setTextSize(TextSize)`, `Factory` (reads `SavedStateHandle["id"]`)
  - `@Composable fun ArticleRoute(onBack: () -> Unit, onOpen: (ContentItem) -> Unit, viewModel: ArticleViewModel = viewModel(factory = ArticleViewModel.Factory))`
  - `@Composable fun ArticleScreen(state: ArticleUiState, onBack: () -> Unit, onToggleBookmark: () -> Unit, onUndoBookmark: () -> Unit, onTextSizeChange: (TextSize) -> Unit, onOpen: (ContentItem) -> Unit, onShare: (String) -> Unit, modifier: Modifier = Modifier, snackbarHostState: SnackbarHostState = LocalSnackbarHostState.current)`

**Acceptance (from spec):**
- App bar: back, then `text_increase` ("Text size"), bookmark ("Save" / "Saved", using `bookmark_added` tinted primary when saved) and share. All are 48dp targets. Share sends `Intent.ACTION_SEND` with the article title.
- Once the hero has scrolled out (`firstVisibleItemIndex > 0`, read via `derivedStateOf`), the bar shows the short title "Blood pressure, explained" with a 1dp `#D5DAE3` divider.
- Hero placeholder "hero photo: home blood pressure cuff" (192dp, full-bleed). Then:
  - Type row "Article · Heart Health"
  - Title 26/34/500 (heading)
  - Dek 18/27 `#444B59`
  - Badge: white radius 24 card with a 44dp avatar disc, `verified` + "Medically reviewed" in success green, "Dr. Priya Raman, MD, FACC" and "American Heart Association · Sep 2026 · 6 min", merged for TalkBack
- Body text uses the chosen size: 18/27, 22/33 or 26/39. Section headings are 20/28, 24/32 or 28/36. The reading column is `widthIn(max = 600.dp)`, which on a 360dp phone gives about 38 characters per line at 18sp.
- Pull quote: 2dp primary rule on top, 1dp `#D5DAE3` below, `format_quote` 32dp in accent, quote 20/30/500 primary, attribution "Dr. Priya Raman, cardiologist".
- "Related" heading, then `CompactMediaRow` items that open the item.
- Bookmark on shows the snackbar "Saved to your list" with action "Undo" (Long duration), and Undo removes the bookmark. Bookmarks survive navigation because they're held in the process-wide `Bookmarks`.
- Text size sheet (S-16c):
  - `ModalBottomSheet` with radius 28 top and a scrim of `rgba(26,31,43,.55)`
  - "Text size" heading plus a 48dp close ("Close")
  - A 3-segment radio group with "Aa" previews at 18/22/26sp and labels Default / Large / Extra large. Selected = primary fill, `check` icon and white text, so the state isn't colour alone.
  - Note "Applies to all articles. Adds to your phone's own text size setting." and PrimaryButton "Done"
  - A selection applies live (`setTextSize` right away), so the article behind the sheet re-flows. The value persists through `ReadingPrefsRepository` (DataStore).
- The bottom nav stays hidden (not a MainTab route).

- [ ] **Step 1: Write the failing tests**

`app/src/test/java/com/example/kirvana/feature/learn/ArticleViewModelTest.kt`
```kotlin
package com.example.kirvana.feature.learn

import com.example.kirvana.data.content.MockContentRepository
import com.example.kirvana.data.model.TextSize
import com.example.kirvana.data.prefs.InMemoryReadingPrefs
import com.example.kirvana.data.prefs.ReadingPrefsRepository
import com.example.kirvana.testutil.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ArticleViewModelTest {

    @get:Rule val mainRule = MainDispatcherRule()

    private fun TestScope.vm(
        prefs: ReadingPrefsRepository = InMemoryReadingPrefs(),
        store: BookmarkStore = BookmarkStore(),
    ): ArticleViewModel {
        val vm = ArticleViewModel("bp-explained", MockContentRepository(latencyMs = 0), prefs, store)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
        advanceUntilIdle()
        return vm
    }

    @Test
    fun loadsArticle_relatedItems_andDefaults() = runTest {
        val state = vm().uiState.value
        assertEquals("Blood pressure, explained", state.article?.shortTitle)
        assertEquals(listOf("bp-at-home"), state.related.map { it.id })
        assertFalse(state.bookmarked)
        assertEquals(TextSize.DEFAULT, state.textSize)
    }

    @Test
    fun toggleBookmark_savesAndUnsaves_andUndoRemoves() = runTest {
        val store = BookmarkStore()
        val vm = vm(store = store)

        vm.toggleBookmark()
        advanceUntilIdle()
        assertTrue(vm.uiState.value.bookmarked)
        assertTrue("bp-explained" in store.ids.value)

        vm.undoBookmark()
        advanceUntilIdle()
        assertFalse(vm.uiState.value.bookmarked)

        vm.toggleBookmark(); vm.toggleBookmark()
        advanceUntilIdle()
        assertFalse(vm.uiState.value.bookmarked)
    }

    @Test
    fun bookmark_survivesViewModelRecreation() = runTest {
        val store = BookmarkStore()
        vm(store = store).toggleBookmark()
        advanceUntilIdle()
        assertTrue(vm(store = store).uiState.value.bookmarked)
    }

    @Test
    fun setTextSize_updatesStateAndPersists() = runTest {
        val prefs = InMemoryReadingPrefs()
        val vm = vm(prefs = prefs)

        vm.setTextSize(TextSize.LARGE)
        advanceUntilIdle()

        assertEquals(TextSize.LARGE, vm.uiState.value.textSize)
        assertEquals(TextSize.LARGE, prefs.textSize.first())
        assertEquals(TextSize.LARGE, vm(prefs = prefs).uiState.value.textSize)
    }
}
```

`app/src/androidTest/java/com/example/kirvana/feature/learn/ArticleScreenTest.kt`
```kotlin
package com.example.kirvana.feature.learn

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.kirvana.data.content.MockContent
import com.example.kirvana.data.model.TextSize
import com.example.kirvana.ui.theme.KirvanaTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class ArticleScreenTest {

    @get:Rule val composeRule = createComposeRule()

    private val article = MockContent.articles.getValue("bp-explained")

    @Test
    fun bookmark_showsSavedSnackbar_andUndoUnsaves() {
        composeRule.setContent {
            KirvanaTheme {
                val host = remember { SnackbarHostState() }
                var saved by remember { mutableStateOf(false) }
                Box {
                    ArticleScreen(
                        state = ArticleUiState(article = article, bookmarked = saved),
                        onBack = {},
                        onToggleBookmark = { saved = !saved },
                        onUndoBookmark = { saved = false },
                        onTextSizeChange = {},
                        onOpen = {},
                        onShare = {},
                        snackbarHostState = host,
                    )
                    SnackbarHost(host, Modifier.align(Alignment.BottomCenter))
                }
            }
        }

        composeRule.onNodeWithContentDescription("Save").performClick()

        composeRule.onNodeWithText("Saved to your list").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Saved").assertExists()

        composeRule.onNodeWithText("Undo").performClick()
        composeRule.onNodeWithContentDescription("Save").assertExists()
    }

    @Test
    fun textSizeSheet_appliesSelectionLive() {
        var picked: TextSize? = null
        composeRule.setContent {
            KirvanaTheme {
                ArticleScreen(
                    state = ArticleUiState(article = article),
                    onBack = {}, onToggleBookmark = {}, onUndoBookmark = {},
                    onTextSizeChange = { picked = it }, onOpen = {}, onShare = {},
                    snackbarHostState = remember { SnackbarHostState() },
                )
            }
        }

        composeRule.onNodeWithContentDescription("Text size").performClick()
        composeRule.onNodeWithText("Applies to all articles. Adds to your phone's own text size setting.").assertIsDisplayed()
        composeRule.onNodeWithText("Large").performClick()
        assertEquals(TextSize.LARGE, picked)
    }
}
```

- [ ] **Step 2: Run the tests and confirm they fail**

```
./gradlew :app:testDebugUnitTest --tests "com.example.kirvana.feature.learn.ArticleViewModelTest"
```
Expected: compilation FAILS with `Unresolved reference 'ArticleViewModel'`, `'BookmarkStore'` and `'ArticleUiState'`.

- [ ] **Step 3a: Add the `text_increase` icon (skip if `res/drawable/ic_text_increase.xml` already exists)**

In Android Studio, right-click `app/src/main/res/drawable` → New → Vector Asset → Clip art. Search for `text_increase`, then set style Rounded, weight 400, fill 0. Name it `ic_text_increase` → Next → Finish. Per the contract this is an ADD-only shared resource.

- [ ] **Step 3b: Implement `Bookmarks.kt`**

```kotlin
package com.example.kirvana.feature.learn

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** Saved content ids. In-memory only; lives as long as the process (survives navigation). */
internal open class BookmarkStore {
    private val _ids = MutableStateFlow<Set<String>>(emptySet())
    val ids: StateFlow<Set<String>> = _ids.asStateFlow()

    fun toggle(id: String) = _ids.update { if (id in it) it - id else it + id }

    fun remove(id: String) = _ids.update { it - id }
}

/** Process-wide store shared by Article, Video and Gallery. Tests pass a fresh BookmarkStore(). */
internal object Bookmarks : BookmarkStore()
```

- [ ] **Step 3c: Implement `LearnActions.kt`**

```kotlin
package com.example.kirvana.feature.learn

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BookmarkAdded
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import com.example.kirvana.ui.components.KIconAction
import com.example.kirvana.ui.theme.KColors
import kotlinx.coroutines.launch

/** Plain-text share sheet carrying the content title. */
internal fun Context.shareContent(title: String) {
    val send = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, title)
    }
    try {
        startActivity(Intent.createChooser(send, null))
    } catch (e: ActivityNotFoundException) {
        // No share target on this device: nothing to do in the demo.
    }
}

/**
 * Bookmark app-bar action: `bookmark` → "Save", `bookmark_added` (primary) → "Saved".
 * Saving shows "Saved to your list" with an "Undo" action. Undo calls [onUndo].
 */
@Composable
internal fun BookmarkAction(
    bookmarked: Boolean,
    onToggle: () -> Unit,
    onUndo: () -> Unit,
    snackbarHostState: SnackbarHostState,
) {
    val scope = rememberCoroutineScope()
    KIconAction(
        icon = if (bookmarked) Icons.Rounded.BookmarkAdded else Icons.Rounded.BookmarkBorder,
        contentDescription = if (bookmarked) "Saved" else "Save",
        tint = if (bookmarked) KColors.Primary else KColors.Ink,
        onClick = {
            val willSave = !bookmarked
            onToggle()
            snackbarHostState.currentSnackbarData?.dismiss()
            if (willSave) {
                scope.launch {
                    val result = snackbarHostState.showSnackbar(
                        message = "Saved to your list",
                        actionLabel = "Undo",
                        duration = SnackbarDuration.Long, // action snackbars need time for TalkBack users
                    )
                    if (result == SnackbarResult.ActionPerformed) onUndo()
                }
            }
        },
    )
}

/** Shown during the mock repository latency on detail screens. */
@Composable
internal fun DetailLoading(contentDescription: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .semantics {
                this.contentDescription = contentDescription
                liveRegion = LiveRegionMode.Polite
            },
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator(color = KColors.Primary)
    }
}
```

- [ ] **Step 3d: Implement `ArticleViewModel.kt`**

```kotlin
package com.example.kirvana.feature.learn

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.kirvana.data.content.ContentRepository
import com.example.kirvana.data.model.Article
import com.example.kirvana.data.model.Category
import com.example.kirvana.data.model.ContentItem
import com.example.kirvana.data.model.TextSize
import com.example.kirvana.data.prefs.ReadingPrefsRepository
import com.example.kirvana.di.appContainer
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ArticleUiState(
    val article: Article? = null,
    val related: List<ContentItem> = emptyList(),
    val bookmarked: Boolean = false,
    val textSize: TextSize = TextSize.DEFAULT,
)

class ArticleViewModel internal constructor(
    private val id: String,
    private val content: ContentRepository,
    private val readingPrefs: ReadingPrefsRepository,
    private val bookmarks: BookmarkStore = Bookmarks,
) : ViewModel() {

    private val loaded = MutableStateFlow<Pair<Article, List<ContentItem>>?>(null)

    init {
        viewModelScope.launch {
            loaded.value = coroutineScope {
                val article = async { content.article(id) }
                val all = async { content.list("", Category.ALL) }
                val a = article.await()
                val items = all.await()
                a to a.relatedIds.mapNotNull { rid -> items.firstOrNull { it.id == rid } }
            }
        }
    }

    val uiState: StateFlow<ArticleUiState> =
        combine(loaded, bookmarks.ids, readingPrefs.textSize) { l, ids, size ->
            ArticleUiState(
                article = l?.first,
                related = l?.second.orEmpty(),
                bookmarked = id in ids,
                textSize = size,
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ArticleUiState())

    fun toggleBookmark() = bookmarks.toggle(id)

    fun undoBookmark() = bookmarks.remove(id)

    /** Applies live (the sheet's preview re-flows right away) and persists for all articles. */
    fun setTextSize(size: TextSize) {
        viewModelScope.launch { readingPrefs.setTextSize(size) }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val container = appContainer()
                ArticleViewModel(
                    id = checkNotNull(createSavedStateHandle().get<String>("id")) { "article route needs an id" },
                    content = container.content,
                    readingPrefs = container.readingPrefs,
                )
            }
        }
    }
}
```

- [ ] **Step 3e: Implement `TextSizeSheet.kt`**

```kotlin
package com.example.kirvana.feature.learn

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kirvana.data.model.TextSize
import com.example.kirvana.ui.components.PrimaryButton
import com.example.kirvana.ui.theme.Dimens
import com.example.kirvana.ui.theme.KColors
import com.example.kirvana.ui.theme.KShapes
import kotlinx.coroutines.launch

private val SheetScrim = Color(0x8C1A1F2B) // rgba(26,31,43,.55)

/** S-16c. Each tap calls [onSelect] right away, so the article behind updates live. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun TextSizeSheet(
    selected: TextSize,
    onSelect: (TextSize) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    val close: () -> Unit = {
        scope.launch { sheetState.hide() }.invokeOnCompletion { if (!sheetState.isVisible) onDismiss() }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = KShapes.Sheet,
        containerColor = KColors.Surface,
        scrimColor = SheetScrim,
        dragHandle = {
            Box(
                Modifier
                    .padding(top = 12.dp)
                    .size(width = 32.dp, height = 4.dp)
                    .background(KColors.Outline, RoundedCornerShape(2.dp)),
            )
        },
    ) {
        Column(
            modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 8.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Text size",
                    style = MaterialTheme.typography.titleLarge,
                    color = KColors.Ink,
                    modifier = Modifier.weight(1f).semantics { heading() },
                )
                IconButton(onClick = close, modifier = Modifier.size(Dimens.MinTouch).offset(x = 12.dp)) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = KColors.Ink)
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
                    .clip(KShapes.Input)
                    .border(1.dp, KColors.Outline, KShapes.Input)
                    .selectableGroup(),
            ) {
                TextSize.entries.forEachIndexed { index, size ->
                    if (index > 0) VerticalDivider(thickness = 1.dp, color = KColors.Outline)
                    TextSizeOption(
                        size = size,
                        selected = size == selected,
                        onClick = { onSelect(size) },
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                    )
                }
            }

            Text(
                text = "Applies to all articles. Adds to your phone's own text size setting.",
                style = MaterialTheme.typography.bodySmall,
                color = KColors.OnSurfaceVariant,
            )

            PrimaryButton(text = "Done", onClick = close)
        }
    }
}

@Composable
private fun TextSizeOption(size: TextSize, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val content = if (selected) Color.White else KColors.Ink
    Column(
        modifier = modifier
            .heightIn(min = 64.dp)
            .background(if (selected) KColors.Primary else KColors.Surface)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Row(
            modifier = Modifier.clearAndSetSemantics { }, // "Aa" is a visual preview only
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            if (selected) Icon(Icons.Rounded.Check, contentDescription = null, tint = content, modifier = Modifier.size(18.dp))
            Text(
                text = "Aa",
                color = content,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = size.bodySp.sp,
                    lineHeight = (size.bodySp + 6).sp,
                    fontWeight = FontWeight.Medium,
                ),
            )
        }
        Text(
            text = size.label,
            color = if (selected) Color.White else KColors.OnSurfaceVariant,
            style = if (selected) MaterialTheme.typography.labelMedium else MaterialTheme.typography.bodySmall,
            textAlign = TextAlign.Center,
        )
    }
}
```

- [ ] **Step 3f: Implement `ArticleScreen.kt`**

```kotlin
package com.example.kirvana.feature.learn

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.kirvana.R
import com.example.kirvana.data.content.MockContent
import com.example.kirvana.data.model.Article
import com.example.kirvana.data.model.ArticleSection
import com.example.kirvana.data.model.ContentItem
import com.example.kirvana.data.model.TextSize
import com.example.kirvana.navigation.LocalSnackbarHostState
import com.example.kirvana.ui.components.CompactMediaRow
import com.example.kirvana.ui.components.ImagePlaceholder
import com.example.kirvana.ui.components.KIconAction
import com.example.kirvana.ui.components.KTopBar
import com.example.kirvana.ui.components.TypeRow
import com.example.kirvana.ui.components.icon
import com.example.kirvana.ui.components.label
import com.example.kirvana.ui.theme.Dimens
import com.example.kirvana.ui.theme.KColors
import com.example.kirvana.ui.theme.KTextExtras
import com.example.kirvana.ui.theme.KirvanaTheme

/** Task 4 gives Article its own `heroCaption` (S-16a hero differs from the S-15a list card). */
private fun heroCaption(article: Article): String =
    placeholderCaption("hero photo", article.heroCaption)

@Composable
fun ArticleRoute(
    onBack: () -> Unit,
    onOpen: (ContentItem) -> Unit,
    viewModel: ArticleViewModel = viewModel(factory = ArticleViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    ArticleScreen(
        state = state,
        onBack = onBack,
        onToggleBookmark = viewModel::toggleBookmark,
        onUndoBookmark = viewModel::undoBookmark,
        onTextSizeChange = viewModel::setTextSize,
        onOpen = onOpen,
        onShare = { title -> context.shareContent(title) },
    )
}

@Composable
fun ArticleScreen(
    state: ArticleUiState,
    onBack: () -> Unit,
    onToggleBookmark: () -> Unit,
    onUndoBookmark: () -> Unit,
    onTextSizeChange: (TextSize) -> Unit,
    onOpen: (ContentItem) -> Unit,
    onShare: (String) -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = LocalSnackbarHostState.current,
) {
    val listState = rememberLazyListState()
    val collapsed by remember { derivedStateOf { listState.firstVisibleItemIndex > 0 } }
    var showTextSize by rememberSaveable { mutableStateOf(false) }
    val article = state.article

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(KColors.ScreenBackground)
            .windowInsetsPadding(WindowInsets.statusBars),
    ) {
        KTopBar(
            onBack = onBack,
            title = if (collapsed && article != null) article.shortTitle else null,
            actions = {
                KIconAction(
                    icon = ImageVector.vectorResource(R.drawable.ic_text_increase),
                    contentDescription = "Text size",
                    onClick = { showTextSize = true },
                )
                BookmarkAction(
                    bookmarked = state.bookmarked,
                    onToggle = onToggleBookmark,
                    onUndo = onUndoBookmark,
                    snackbarHostState = snackbarHostState,
                )
                KIconAction(
                    icon = Icons.Rounded.Share,
                    contentDescription = "Share",
                    onClick = { article?.let { onShare(it.item.title) } },
                )
            },
        )
        if (collapsed) HorizontalDivider(thickness = 1.dp, color = KColors.OutlineVariant)

        if (article == null) {
            DetailLoading("Loading article", Modifier.weight(1f))
        } else {
            ArticleBody(
                article = article,
                related = state.related,
                textSize = state.textSize,
                listState = listState,
                onOpen = onOpen,
                modifier = Modifier.weight(1f),
            )
        }
    }

    if (showTextSize) {
        TextSizeSheet(
            selected = state.textSize,
            onSelect = onTextSizeChange,
            onDismiss = { showTextSize = false },
        )
    }
}

@Composable
private fun TextSize.bodyStyle(): TextStyle = when (this) {
    TextSize.DEFAULT -> MaterialTheme.typography.bodyLarge
    TextSize.LARGE -> KTextExtras.ArticleLarge
    TextSize.EXTRA_LARGE -> KTextExtras.ArticleXL
}

/** Section headings step 20/28 → 24/32 → 28/36 alongside the body text. */
@Composable
private fun TextSize.headingStyle(): TextStyle =
    MaterialTheme.typography.titleLarge.copy(fontSize = (bodySp + 2).sp, lineHeight = (bodySp + 10).sp)

/** Reading column: 24dp margins; max 600dp ≈ 38 characters per line at 18sp on a 360dp phone. */
private fun Modifier.readingColumn(): Modifier =
    this.padding(horizontal = Dimens.ScreenMargin).widthIn(max = 600.dp)

@Composable
private fun ArticleBody(
    article: Article,
    related: List<ContentItem>,
    textSize: TextSize,
    listState: LazyListState,
    onOpen: (ContentItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    val bodyStyle = textSize.bodyStyle()
    val headingStyle = textSize.headingStyle()
    val navInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val quoteAfter = minOf(1, article.sections.lastIndex) // the pull quote follows the 2nd section (S-16b)

    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(bottom = navInset + 32.dp),
    ) {
        item(key = "hero") {
            ImagePlaceholder(
                caption = heroCaption(article),
                modifier = Modifier.fillMaxWidth().height(192.dp),
                shape = RectangleShape,
            )
        }
        item(key = "header") {
            ArticleHeader(article, Modifier.readingColumn().padding(top = 16.dp))
        }
        article.sections.forEachIndexed { index, section ->
            item(key = "section-$index") {
                ArticleSectionBlock(section, headingStyle, bodyStyle, Modifier.readingColumn().padding(top = 16.dp))
            }
            if (index == quoteAfter) {
                item(key = "quote") {
                    PullQuote(article.pullQuote, article.pullQuoteBy, Modifier.readingColumn().padding(top = 16.dp))
                }
            }
        }
        if (related.isNotEmpty()) {
            item(key = "related-title") {
                Text(
                    text = "Related",
                    style = MaterialTheme.typography.titleLarge,
                    color = KColors.Ink,
                    modifier = Modifier
                        .padding(start = Dimens.ScreenMargin, end = Dimens.ScreenMargin, top = 20.dp, bottom = 6.dp)
                        .semantics { heading() },
                )
            }
            items(related, key = { "related-${it.id}" }) { item ->
                CompactMediaRow(
                    item = item,
                    onClick = { onOpen(item) },
                    modifier = Modifier.padding(horizontal = Dimens.ScreenMargin, vertical = 6.dp),
                )
            }
        }
    }
}

@Composable
private fun ArticleHeader(article: Article, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        TypeRow(
            icon = article.item.type.icon(),
            text = "${article.item.type.label()} · ${article.item.category.label}",
        )
        Text(
            text = article.item.title,
            style = MaterialTheme.typography.headlineLarge.copy(fontSize = 26.sp, lineHeight = 34.sp),
            color = KColors.Ink,
            modifier = Modifier.semantics { heading() },
        )
        Text(text = article.dek, style = MaterialTheme.typography.bodyLarge, color = KColors.OnSurfaceVariant)
        ReviewBadge(reviewer = article.reviewer, sourceLine = article.sourceLine)
    }
}

/** Credibility badge = icon + "Medically reviewed" + named reviewer + source. Read as one TalkBack item. */
@Composable
private fun ReviewBadge(reviewer: String, sourceLine: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(KColors.Surface)
            .semantics(mergeDescendants = true) { }
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(44.dp).clip(CircleShape).background(KColors.PrimaryContainer))
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Icon(Icons.Rounded.Verified, contentDescription = null, tint = KColors.Success, modifier = Modifier.size(18.dp))
                Text("Medically reviewed", style = MaterialTheme.typography.labelMedium, color = KColors.Success)
            }
            Text(reviewer, style = MaterialTheme.typography.labelMedium, color = KColors.Ink)
            Text(sourceLine, style = MaterialTheme.typography.bodySmall, color = KColors.OnSurfaceVariant)
        }
    }
}

@Composable
private fun ArticleSectionBlock(
    section: ArticleSection,
    headingStyle: TextStyle,
    bodyStyle: TextStyle,
    modifier: Modifier = Modifier,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        section.heading?.let {
            Text(it, style = headingStyle, color = KColors.Ink, modifier = Modifier.semantics { heading() })
        }
        section.paragraphs.forEach { paragraph ->
            Text(paragraph, style = bodyStyle, color = KColors.Ink)
        }
    }
}

@Composable
private fun PullQuote(quote: String, by: String, modifier: Modifier = Modifier) {
    val quoted = if (quote.startsWith("\"")) quote else "\"$quote\""
    Column(
        modifier = modifier
            .fillMaxWidth()
            .drawBehind {
                val top = 2.dp.toPx()
                val bottom = 1.dp.toPx()
                drawRect(KColors.Primary, size = Size(size.width, top))
                drawRect(KColors.OutlineVariant, topLeft = Offset(0f, size.height - bottom), size = Size(size.width, bottom))
            }
            .semantics(mergeDescendants = true) { }
            .padding(vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(Icons.Rounded.FormatQuote, contentDescription = null, tint = KColors.Accent, modifier = Modifier.size(32.dp))
        Text(quoted, style = MaterialTheme.typography.titleLarge.copy(lineHeight = 30.sp), color = KColors.Primary)
        Text(by, style = MaterialTheme.typography.bodySmall, color = KColors.OnSurfaceVariant)
    }
}

@Preview(name = "S-16a Article top", widthDp = 360, heightDp = 800)
@Composable
private fun ArticlePreview() {
    val article = MockContent.articles.getValue("bp-explained")
    KirvanaTheme {
        ArticleScreen(
            state = ArticleUiState(
                article = article,
                related = MockContent.items.filter { it.id in article.relatedIds },
            ),
            onBack = {}, onToggleBookmark = {}, onUndoBookmark = {}, onTextSizeChange = {},
            onOpen = {}, onShare = {},
            snackbarHostState = remember { SnackbarHostState() },
        )
    }
}

@Preview(name = "S-16b Article saved, Large text", widthDp = 360, heightDp = 800)
@Composable
private fun ArticleSavedLargePreview() {
    KirvanaTheme {
        ArticleScreen(
            state = ArticleUiState(
                article = MockContent.articles.getValue("bp-explained"),
                bookmarked = true,
                textSize = TextSize.LARGE,
            ),
            onBack = {}, onToggleBookmark = {}, onUndoBookmark = {}, onTextSizeChange = {},
            onOpen = {}, onShare = {},
            snackbarHostState = remember { SnackbarHostState() },
        )
    }
}
```

- [ ] **Step 3g: Wire up ARTICLE in `LearnGraph.kt`.** Replace the ARTICLE block:
```kotlin
    // ARTICLE: replaced in Task 20
    composable(Routes.ARTICLE, arguments = idArgument) { entry ->
        StubScreen("Article ${entry.arguments?.getString("id")}", "Back" to back)
    }
```
with:
```kotlin
    composable(Routes.ARTICLE, arguments = idArgument) {
        ArticleRoute(onBack = back, onOpen = { item -> nav.navigate(routeFor(item)) })
    }
```

- [ ] **Step 4: Run the tests and confirm they pass**

```
./gradlew :app:testDebugUnitTest --tests "com.example.kirvana.feature.learn.ArticleViewModelTest"
./gradlew :app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.example.kirvana.feature.learn.ArticleScreenTest
```
Expected: BUILD SUCCESSFUL, with 4 JVM tests and 2 instrumented tests passing. If the snackbar assertion races on a slow emulator, set `composeRule.mainClock.autoAdvance = false` before the Save click, then call `composeRule.mainClock.advanceTimeBy(500)` before asserting.

- [ ] **Step 5: Manual check**
- Compare against frames S-16a, S-16b and S-16c. From Learn, tap the featured card:
  - No bottom nav.
  - 192dp striped hero "hero photo: home blood pressure cuff".
  - Type row, 26sp title, grey dek.
  - White badge with green `verified` "Medically reviewed", "Dr. Priya Raman, MD, FACC" and "American Heart Association · Sep 2026 · 6 min".
  - About 38 characters per line in the body.
- Scroll past the hero. The bar shows "Blood pressure, explained" with a divider underneath. Scroll back up and the title disappears.
- The red `format_quote`, blue quote and attribution sit between the rules. "Related" opens "How to take your blood pressure at home".
- Tap bookmark:
  - The icon becomes the blue `bookmark_added`.
  - The snackbar shows "Saved to your list" / "Undo", and Undo restores the outline icon.
  - Save again, go back to Learn, reopen the article: it's still saved.
- Tap text size. The sheet opens over a dark scrim. Tap Large, and the body behind the sheet grows to 22sp right away. Tap Done, then reopen the app: Large is persisted.
- Share opens the system share sheet with the title.
- TalkBack:
  - The actions read "Text size", "Save" / "Saved" and "Share".
  - The badge reads as one item.
  - Sheet options read "Large, radio button, selected".
- Check at 200% font: the sheet segments wrap their labels, and the body re-flows.

- [ ] **Step 6: Commit**
```
git add app/src/main/java/com/example/kirvana/feature/learn/ app/src/main/res/drawable/ic_text_increase.xml app/src/test/java/com/example/kirvana/feature/learn/ app/src/androidTest/java/com/example/kirvana/feature/learn/
git commit -m "feat(learn): article detail with collapsing title, bookmarks, share and text size sheet"
```

---

### Task 21: Video detail (mock player)

**Screens:** S-17

**Files:**
- Create: `app/src/main/java/com/example/kirvana/feature/learn/VideoViewModel.kt`
- Create: `app/src/main/java/com/example/kirvana/feature/learn/VideoScreen.kt`
- Modify: `app/src/main/java/com/example/kirvana/feature/learn/LearnGraph.kt` (VIDEO block)
- Test: `app/src/test/java/com/example/kirvana/feature/learn/VideoViewModelTest.kt`

**Interfaces:**
- Consumes:
  - From the contract:
    - `ContentRepository.video(id): Video`
    - `Video(item, durationSec, metaLine, description, transcript: List<TranscriptLine>)`, `TranscriptLine(atSec, text)`
    - `MockContent.videos` ("gentle-exercises", durationSec 270, lines at 58 and 72)
    - `KTopBar`, `KIconAction`, `ImagePlaceholder`, `TypeRow`, `ContentType.icon()/label()`
    - `rememberAnimationsEnabled()`, `LocalSnackbarHostState`
  - From Task 20: `BookmarkStore`, `Bookmarks`, `BookmarkAction`, `DetailLoading`, `shareContent`
  - From Task 19: `placeholderCaption`
- Produces:
  - `internal fun formatClock(sec: Int): String` ("1:12")
  - `data class VideoUiState(video: Video? = null, positionSec: Int = 0, playing: Boolean = false, captionsOn: Boolean = true, transcriptExpanded: Boolean = true, bookmarked: Boolean = false)` with derived `durationSec`, `currentLineIndex`, `currentLine`, `timeLabel`
  - `class VideoViewModel internal constructor(id: String, content: ContentRepository, bookmarks: BookmarkStore = Bookmarks)` with:
    - `uiState`
    - `togglePlay()`, `play()`, `pause()`, `seekTo(sec: Int)`
    - `toggleCaptions()`, `toggleTranscript()`
    - `toggleBookmark()`, `undoBookmark()`
    - `Factory`
  - `@Composable fun VideoRoute(onBack: () -> Unit, viewModel: VideoViewModel = viewModel(factory = VideoViewModel.Factory))`
  - `@Composable fun VideoScreen(state: VideoUiState, onBack: () -> Unit, onTogglePlay: () -> Unit, onSeek: (Int) -> Unit, onToggleCaptions: () -> Unit, onToggleTranscript: () -> Unit, onToggleBookmark: () -> Unit, onUndoBookmark: () -> Unit, onShare: (String) -> Unit, modifier: Modifier = Modifier, snackbarHostState: SnackbarHostState = LocalSnackbarHostState.current)`

**Acceptance (from spec):**
- App bar: back, bookmark (same Save / Saved + snackbar behaviour as the article) and share.
- 16:9 player on an ink background:
  - Placeholder "video: seated arm raises"
  - A centred 64dp white play button ("Play") while paused
  - A caption overlay showing the current transcript line (white 16/24 on 80% black, radius 4) while captions are on
  - A seek slider ("Seek", stateDescription "1:12 of 4:30")
  - Controls row: 48dp play/pause, "1:12 / 4:30", then a CC toggle written in words, "CC on" / "CC off" with the `closed_caption` icon (Role.Switch), then `fullscreen`
- Captions are on by default.
- The ticker adds 1 second per 1000ms while playing and stops at the duration. Playing again from the end restarts at 0:00. Playback pauses when the screen goes to background (ON_STOP).
- Full screen opens a full-screen `Dialog` with the same player on black. The icon becomes `fullscreen_exit` ("Exit full screen").
- Below the player (padding 16 24, gap 12):
  - Type row "Video · Exercise"
  - Title 22/30/500 (heading)
  - Meta "4 min 30 s · KIRVANA Care Team · Reviewed by Dr. Priya Raman"
  - Safety description "Easy moves you can do from a chair. Stop if you feel chest pain, dizziness or shortness of breath."
- Transcript:
  - Top divider, then a 56dp header with the `subject` icon, "Transcript" and `expand_less` / `expand_more`. TalkBack reads "Transcript, expanded" / "Transcript, collapsed".
  - Each line has a 48dp monospace timestamp button that seeks ("Play from 1:12").
  - The current line is SemiBold and primary, and has the stateDescription "Now playing", so the state isn't colour alone.
  - Expand/collapse animates only when `rememberAnimationsEnabled()`.

- [ ] **Step 1: Write the failing test**

`app/src/test/java/com/example/kirvana/feature/learn/VideoViewModelTest.kt`
```kotlin
package com.example.kirvana.feature.learn

import com.example.kirvana.data.content.MockContentRepository
import com.example.kirvana.testutil.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class VideoViewModelTest {

    @get:Rule val mainRule = MainDispatcherRule()

    private fun TestScope.loadedVm(): VideoViewModel {
        val vm = VideoViewModel("gentle-exercises", MockContentRepository(latencyMs = 0), BookmarkStore())
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
        runCurrent()
        return vm
    }

    private fun TestScope.advance(ms: Long) {
        advanceTimeBy(ms)
        runCurrent()
    }

    @Test
    fun captionsAreOnByDefault_andToggle() = runTest {
        val vm = loadedVm()
        assertEquals(270, vm.uiState.value.durationSec)
        assertTrue(vm.uiState.value.captionsOn)
        assertFalse(vm.uiState.value.playing)

        vm.toggleCaptions()
        assertFalse(vm.uiState.value.captionsOn)
    }

    @Test
    fun ticker_advancesOneSecondPerSecond_andPauseStopsIt() = runTest {
        val vm = loadedVm()
        vm.togglePlay()
        advance(3_000)
        assertEquals(3, vm.uiState.value.positionSec)
        assertTrue(vm.uiState.value.playing)

        vm.togglePlay()
        advance(5_000)
        assertEquals(3, vm.uiState.value.positionSec)
        assertFalse(vm.uiState.value.playing)
    }

    @Test
    fun ticker_stopsAtDuration() = runTest {
        val vm = loadedVm()
        vm.seekTo(268)
        vm.togglePlay()
        advance(2_000)
        assertEquals(270, vm.uiState.value.positionSec)
        assertFalse(vm.uiState.value.playing)

        advance(5_000)
        assertEquals(270, vm.uiState.value.positionSec)

        vm.togglePlay() // replay from the start
        assertEquals(0, vm.uiState.value.positionSec)
        assertTrue(vm.uiState.value.playing)
        vm.pause()
    }

    @Test
    fun currentLine_at72s_isSitTall() = runTest {
        val vm = loadedVm()
        vm.seekTo(72)
        val state = vm.uiState.value
        assertEquals("Sit tall and raise both arms slowly.", state.currentLine?.text)
        assertEquals(state.video!!.transcript.indexOfFirst { it.atSec == 72 }, state.currentLineIndex)
        assertEquals("1:12 / 4:30", state.timeLabel)
    }

    @Test
    fun seekTo_jumpsAndClamps() = runTest {
        val vm = loadedVm()
        vm.seekTo(58)
        assertEquals("Breathe in through your nose.", vm.uiState.value.currentLine?.text)
        vm.seekTo(-10)
        assertEquals(0, vm.uiState.value.positionSec)
        vm.seekTo(10_000)
        assertEquals(270, vm.uiState.value.positionSec)
    }

    @Test
    fun toggleTranscript_flipsExpanded() = runTest {
        val vm = loadedVm()
        assertTrue(vm.uiState.value.transcriptExpanded)
        vm.toggleTranscript()
        assertFalse(vm.uiState.value.transcriptExpanded)
    }

    @Test
    fun formatClock_formatsMinutesAndSeconds() {
        assertEquals("0:00", formatClock(0))
        assertEquals("0:58", formatClock(58))
        assertEquals("1:12", formatClock(72))
        assertEquals("4:30", formatClock(270))
    }
}
```

- [ ] **Step 2: Run the test and confirm it fails**

```
./gradlew :app:testDebugUnitTest --tests "com.example.kirvana.feature.learn.VideoViewModelTest"
```
Expected: compilation FAILS with `Unresolved reference 'VideoViewModel'` and `'formatClock'`.

- [ ] **Step 3a: Implement `VideoViewModel.kt`**

```kotlin
package com.example.kirvana.feature.learn

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.kirvana.data.content.ContentRepository
import com.example.kirvana.data.model.TranscriptLine
import com.example.kirvana.data.model.Video
import com.example.kirvana.di.appContainer
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** 72 → "1:12". */
internal fun formatClock(sec: Int): String = "%d:%02d".format(sec / 60, sec % 60)

data class VideoUiState(
    val video: Video? = null,
    val positionSec: Int = 0,
    val playing: Boolean = false,
    val captionsOn: Boolean = true,
    val transcriptExpanded: Boolean = true,
    val bookmarked: Boolean = false,
) {
    val durationSec: Int get() = video?.durationSec ?: 0

    /** Index of the last transcript line with atSec ≤ position, or -1. */
    val currentLineIndex: Int get() = video?.transcript?.indexOfLast { it.atSec <= positionSec } ?: -1

    val currentLine: TranscriptLine? get() = video?.transcript?.getOrNull(currentLineIndex)

    val timeLabel: String get() = "${formatClock(positionSec)} / ${formatClock(durationSec)}"
}

/** Mock player: no media library. A coroutine ticker adds 1s per 1000ms while playing. */
class VideoViewModel internal constructor(
    private val id: String,
    private val content: ContentRepository,
    private val bookmarks: BookmarkStore = Bookmarks,
) : ViewModel() {

    private val _state = MutableStateFlow(VideoUiState())
    private var ticker: Job? = null

    val uiState: StateFlow<VideoUiState> =
        combine(_state, bookmarks.ids) { s, ids -> s.copy(bookmarked = id in ids) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), VideoUiState())

    init {
        viewModelScope.launch {
            val video = content.video(id)
            _state.update { it.copy(video = video) }
        }
    }

    fun togglePlay() = if (_state.value.playing) pause() else play()

    fun play() {
        val s = _state.value
        if (s.video == null || s.playing) return
        if (s.positionSec >= s.durationSec) _state.update { it.copy(positionSec = 0) }
        _state.update { it.copy(playing = true) }
        ticker?.cancel()
        ticker = viewModelScope.launch {
            while (_state.value.positionSec < _state.value.durationSec) {
                delay(1_000)
                _state.update { it.copy(positionSec = (it.positionSec + 1).coerceAtMost(it.durationSec)) }
            }
            _state.update { it.copy(playing = false) }
        }
    }

    fun pause() {
        ticker?.cancel()
        ticker = null
        _state.update { it.copy(playing = false) }
    }

    fun seekTo(sec: Int) = _state.update { it.copy(positionSec = sec.coerceIn(0, it.durationSec)) }

    fun toggleCaptions() = _state.update { it.copy(captionsOn = !it.captionsOn) }

    fun toggleTranscript() = _state.update { it.copy(transcriptExpanded = !it.transcriptExpanded) }

    fun toggleBookmark() = bookmarks.toggle(id)

    fun undoBookmark() = bookmarks.remove(id)

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                VideoViewModel(
                    id = checkNotNull(createSavedStateHandle().get<String>("id")) { "video route needs an id" },
                    content = appContainer().content,
                )
            }
        }
    }
}
```

- [ ] **Step 3b: Implement `VideoScreen.kt`**

```kotlin
package com.example.kirvana.feature.learn

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Subject
import androidx.compose.material.icons.rounded.ClosedCaption
import androidx.compose.material.icons.rounded.ClosedCaptionOff
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.kirvana.core.rememberAnimationsEnabled
import com.example.kirvana.data.content.MockContent
import com.example.kirvana.data.model.TranscriptLine
import com.example.kirvana.navigation.LocalSnackbarHostState
import com.example.kirvana.ui.components.ImagePlaceholder
import com.example.kirvana.ui.components.KIconAction
import com.example.kirvana.ui.components.KTopBar
import com.example.kirvana.ui.components.TypeRow
import com.example.kirvana.ui.components.icon
import com.example.kirvana.ui.components.label
import com.example.kirvana.ui.theme.Dimens
import com.example.kirvana.ui.theme.KColors
import com.example.kirvana.ui.theme.KShapes
import com.example.kirvana.ui.theme.KirvanaTheme
import kotlin.math.roundToInt

@Composable
fun VideoRoute(
    onBack: () -> Unit,
    viewModel: VideoViewModel = viewModel(factory = VideoViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { viewModel.pause() }
    VideoScreen(
        state = state,
        onBack = onBack,
        onTogglePlay = viewModel::togglePlay,
        onSeek = viewModel::seekTo,
        onToggleCaptions = viewModel::toggleCaptions,
        onToggleTranscript = viewModel::toggleTranscript,
        onToggleBookmark = viewModel::toggleBookmark,
        onUndoBookmark = viewModel::undoBookmark,
        onShare = { title -> context.shareContent(title) },
    )
}

@Composable
fun VideoScreen(
    state: VideoUiState,
    onBack: () -> Unit,
    onTogglePlay: () -> Unit,
    onSeek: (Int) -> Unit,
    onToggleCaptions: () -> Unit,
    onToggleTranscript: () -> Unit,
    onToggleBookmark: () -> Unit,
    onUndoBookmark: () -> Unit,
    onShare: (String) -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = LocalSnackbarHostState.current,
) {
    var fullScreen by rememberSaveable { mutableStateOf(false) }
    val video = state.video

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(KColors.ScreenBackground)
            .windowInsetsPadding(WindowInsets.statusBars),
    ) {
        KTopBar(
            onBack = onBack,
            actions = {
                BookmarkAction(state.bookmarked, onToggleBookmark, onUndoBookmark, snackbarHostState)
                KIconAction(
                    icon = Icons.Rounded.Share,
                    contentDescription = "Share",
                    onClick = { video?.let { onShare(it.item.title) } },
                )
            },
        )
        if (video == null) {
            DetailLoading("Loading video", Modifier.weight(1f))
        } else {
            VideoPlayer(
                state = state,
                onTogglePlay = onTogglePlay,
                onSeek = onSeek,
                onToggleCaptions = onToggleCaptions,
                isFullScreen = false,
                onToggleFullScreen = { fullScreen = true },
                modifier = Modifier.fillMaxWidth(),
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(start = Dimens.ScreenMargin, end = Dimens.ScreenMargin, top = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                TypeRow(icon = video.item.type.icon(), text = "${video.item.type.label()} · ${video.item.category.label}")
                Text(
                    text = video.item.title,
                    style = MaterialTheme.typography.headlineMedium.copy(fontSize = 22.sp, lineHeight = 30.sp),
                    color = KColors.Ink,
                    modifier = Modifier.semantics { heading() },
                )
                Text(video.metaLine, style = MaterialTheme.typography.bodySmall, color = KColors.OnSurfaceVariant)
                Text(video.description, style = MaterialTheme.typography.bodyMedium, color = KColors.Ink)
                Transcript(
                    lines = video.transcript,
                    currentIndex = state.currentLineIndex,
                    expanded = state.transcriptExpanded,
                    onToggle = onToggleTranscript,
                    onSeek = onSeek,
                )
                Spacer(Modifier.navigationBarsPadding().padding(bottom = 24.dp))
            }
        }
    }

    if (fullScreen && video != null) {
        Dialog(
            onDismissRequest = { fullScreen = false },
            properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
        ) {
            Box(Modifier.fillMaxSize().background(Color.Black), contentAlignment = Alignment.Center) {
                VideoPlayer(
                    state = state,
                    onTogglePlay = onTogglePlay,
                    onSeek = onSeek,
                    onToggleCaptions = onToggleCaptions,
                    isFullScreen = true,
                    onToggleFullScreen = { fullScreen = false },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun VideoPlayer(
    state: VideoUiState,
    onTogglePlay: () -> Unit,
    onSeek: (Int) -> Unit,
    onToggleCaptions: () -> Unit,
    isFullScreen: Boolean,
    onToggleFullScreen: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val playLabel = if (state.playing) "Pause" else "Play"
    Column(modifier.background(KColors.Ink)) {
        Box(Modifier.fillMaxWidth().aspectRatio(16f / 9f)) {
            ImagePlaceholder(
                caption = placeholderCaption("video", state.video?.item?.imageCaption.orEmpty()),
                modifier = Modifier.fillMaxSize(),
                shape = RectangleShape,
            )
            if (!state.playing) {
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.95f))
                        .clickable(role = Role.Button, onClick = onTogglePlay)
                        .semantics { contentDescription = playLabel },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = KColors.Primary, modifier = Modifier.size(40.dp))
                }
            }
            val line = state.currentLine
            if (state.captionsOn && line != null) {
                Text(
                    text = line.text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(start = 16.dp, end = 16.dp, bottom = 10.dp)
                        .background(Color.Black.copy(alpha = 0.8f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                )
            }
        }
        Column(Modifier.padding(horizontal = 8.dp, vertical = 4.dp)) {
            Slider(
                value = state.positionSec.toFloat(),
                onValueChange = { onSeek(it.roundToInt()) },
                valueRange = 0f..state.durationSec.coerceAtLeast(1).toFloat(),
                colors = SliderDefaults.colors(
                    thumbColor = Color.White,
                    activeTrackColor = Color.White,
                    inactiveTrackColor = KColors.OnDisabled,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp)
                    .semantics {
                        contentDescription = "Seek"
                        stateDescription = "${formatClock(state.positionSec)} of ${formatClock(state.durationSec)}"
                    },
            )
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onTogglePlay) {
                    Icon(
                        imageVector = if (state.playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = playLabel,
                        tint = Color.White,
                    )
                }
                Text(state.timeLabel, style = MaterialTheme.typography.bodySmall, color = Color.White)
                Spacer(Modifier.weight(1f))
                CaptionsToggle(on = state.captionsOn, onToggle = onToggleCaptions)
                IconButton(onClick = onToggleFullScreen) {
                    Icon(
                        imageVector = if (isFullScreen) Icons.Rounded.FullscreenExit else Icons.Rounded.Fullscreen,
                        contentDescription = if (isFullScreen) "Exit full screen" else "Full screen",
                        tint = Color.White,
                    )
                }
            }
        }
    }
}

/** State written in words ("CC on" / "CC off"): a 36dp pill inside a 48dp touch target. */
@Composable
private fun CaptionsToggle(on: Boolean, onToggle: () -> Unit) {
    Box(
        modifier = Modifier
            .heightIn(min = Dimens.MinTouch)
            .toggleable(value = on, role = Role.Switch, onValueChange = { onToggle() })
            .padding(horizontal = 4.dp),
        contentAlignment = Alignment.Center,
    ) {
        val pill = Modifier
            .heightIn(min = 36.dp)
            .clip(KShapes.Pill)
            .then(
                if (on) Modifier.background(Color.White)
                else Modifier.border(1.dp, Color.White, KShapes.Pill),
            )
            .padding(horizontal = 10.dp)
        Row(pill, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            val tint = if (on) KColors.Ink else Color.White
            Icon(
                imageVector = if (on) Icons.Rounded.ClosedCaption else Icons.Rounded.ClosedCaptionOff,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(20.dp),
            )
            Text(if (on) "CC on" else "CC off", style = MaterialTheme.typography.labelMedium, color = tint)
        }
    }
}

@Composable
private fun Transcript(
    lines: List<TranscriptLine>,
    currentIndex: Int,
    expanded: Boolean,
    onToggle: () -> Unit,
    onSeek: (Int) -> Unit,
) {
    val animate = rememberAnimationsEnabled()
    Column(Modifier.fillMaxWidth()) {
        HorizontalDivider(thickness = 1.dp, color = KColors.OutlineVariant)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .clickable(role = Role.Button, onClickLabel = if (expanded) "Collapse" else "Expand", onClick = onToggle)
                .semantics(mergeDescendants = true) { stateDescription = if (expanded) "expanded" else "collapsed" },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.AutoMirrored.Rounded.Subject, contentDescription = null, tint = KColors.Primary)
            Text(
                text = "Transcript",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = KColors.Ink,
                modifier = Modifier.weight(1f).padding(start = 8.dp),
            )
            Icon(
                imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                contentDescription = null,
                tint = KColors.Ink,
            )
        }
        AnimatedVisibility(
            visible = expanded,
            enter = if (animate) expandVertically() + fadeIn() else EnterTransition.None,
            exit = if (animate) shrinkVertically() + fadeOut() else ExitTransition.None,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                lines.forEachIndexed { index, line ->
                    TranscriptRow(line = line, current = index == currentIndex, onSeek = onSeek)
                }
            }
        }
    }
}

@Composable
private fun TranscriptRow(line: TranscriptLine, current: Boolean, onSeek: (Int) -> Unit) {
    val color = if (current) KColors.Primary else KColors.OnSurfaceVariant
    val stamp = formatClock(line.atSec)
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Top) {
        Box(
            modifier = Modifier
                .sizeIn(minWidth = Dimens.MinTouch, minHeight = Dimens.MinTouch)
                .clip(KShapes.Input)
                .clickable(role = Role.Button, onClick = { onSeek(line.atSec) })
                .semantics { contentDescription = "Play from $stamp" },
            contentAlignment = Alignment.CenterStart,
        ) {
            Text(
                text = stamp,
                color = color,
                style = TextStyle(fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 24.sp),
            )
        }
        Text(
            text = line.text,
            color = color,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = if (current) FontWeight.SemiBold else FontWeight.Normal),
            modifier = Modifier
                .weight(1f)
                .padding(vertical = 12.dp)
                .semantics { if (current) stateDescription = "Now playing" },
        )
    }
}

@Preview(name = "S-17 Video", widthDp = 360, heightDp = 800)
@Composable
private fun VideoPreview() {
    KirvanaTheme {
        VideoScreen(
            state = VideoUiState(video = MockContent.videos.getValue("gentle-exercises"), positionSec = 72),
            onBack = {}, onTogglePlay = {}, onSeek = {}, onToggleCaptions = {}, onToggleTranscript = {},
            onToggleBookmark = {}, onUndoBookmark = {}, onShare = {},
            snackbarHostState = remember { SnackbarHostState() },
        )
    }
}
```

- [ ] **Step 3c: Wire up VIDEO in `LearnGraph.kt`.** Replace:
```kotlin
    // VIDEO: replaced in Task 21
    composable(Routes.VIDEO, arguments = idArgument) { entry ->
        StubScreen("Video ${entry.arguments?.getString("id")}", "Back" to back)
    }
```
with:
```kotlin
    composable(Routes.VIDEO, arguments = idArgument) {
        VideoRoute(onBack = back)
    }
```
(Once Task 22 has also landed, the `StubScreen` import is unused. Remove it then.)

- [ ] **Step 4: Run the test and confirm it passes**

```
./gradlew :app:testDebugUnitTest --tests "com.example.kirvana.feature.learn.VideoViewModelTest"
```
Expected: BUILD SUCCESSFUL, 7 tests passing.

- [ ] **Step 5: Manual check**
- Compare the preview (position 72s) with frame S-17. Check:
  - ink player block
  - caption chip "Sit tall and raise both arms slowly."
  - "1:12 / 4:30"
  - white "CC on" pill and `fullscreen`
  - "Video · Exercise", the 22sp title, meta, safety note
  - transcript with the 1:12 line in blue SemiBold
- On the emulator, open the video from Learn:
  - Play. The time ticks once a second, captions follow the transcript, and the highlight moves.
  - Tap "0:58" and the position jumps.
  - The CC toggle switches between "CC on" and "CC off" and hides the overlay.
  - Full screen opens a black dialog. Exit and the back gesture both close it.
  - Press Home while playing, come back: playback is paused.
- TalkBack:
  - "Play, button"
  - "CC on, switch, on"
  - "Transcript, expanded, button"
  - "Play from 1:12, button"
  - The current line reads "…, Now playing"
- At 200% font, the controls row and transcript wrap without clipping.
- With Remove animations on, the transcript expands without animating.

- [ ] **Step 6: Commit**
```
git add app/src/main/java/com/example/kirvana/feature/learn/ app/src/test/java/com/example/kirvana/feature/learn/VideoViewModelTest.kt
git commit -m "feat(learn): video detail with mock player, captions, transcript seek and full screen"
```

---

### Task 22: Image gallery detail

**Screens:** S-18

**Files:**
- Create: `app/src/main/java/com/example/kirvana/feature/learn/GalleryViewModel.kt`
- Create: `app/src/main/java/com/example/kirvana/feature/learn/GalleryScreen.kt`
- Modify: `app/src/main/java/com/example/kirvana/feature/learn/LearnGraph.kt` (GALLERY block)
- Test: `app/src/androidTest/java/com/example/kirvana/feature/learn/GalleryScreenTest.kt`

**Interfaces:**
- Consumes:
  - From the contract:
    - `ContentRepository.gallery(id): Gallery`
    - `Gallery(item, images: List<GalleryImage>)`, `GalleryImage(title, body, credit, imageCaption)`
    - `MockContent.galleries["heart-meals"]` (8 images; index 2 = "Breakfast: oats with berries")
    - `KIconAction`, `ImagePlaceholder`, `TypeRow`, `ContentType.icon()/label()`
    - `KShadow.Small` + `Modifier.kShadow`, `rememberAnimationsEnabled()`, `LocalSnackbarHostState`
  - From Task 20: `BookmarkStore`, `Bookmarks`, `BookmarkAction`, `DetailLoading`, `shareContent`
  - From Task 19: `placeholderCaption`
- Produces:
  - `data class GalleryUiState(val gallery: Gallery? = null, val bookmarked: Boolean = false)`
  - `class GalleryViewModel internal constructor(id: String, content: ContentRepository, bookmarks: BookmarkStore = Bookmarks)` with `uiState`, `toggleBookmark()`, `undoBookmark()`, `Factory`
  - `@Composable fun GalleryRoute(onBack: () -> Unit, viewModel: GalleryViewModel = viewModel(factory = GalleryViewModel.Factory))`
  - `@Composable fun GalleryScreen(state: GalleryUiState, onBack: () -> Unit, onToggleBookmark: () -> Unit, onUndoBookmark: () -> Unit, onShare: (String) -> Unit, modifier: Modifier = Modifier, initialPage: Int = 0, snackbarHostState: SnackbarHostState = LocalSnackbarHostState.current)`

**Acceptance (from spec):**
- App bar: 48dp back, the title "Image N of 8" (16/24/500, heading, polite liveRegion so page changes are announced), then the bookmark and share actions.
- `HorizontalPager` of 320dp `ImagePlaceholder` pages, e.g. "photo: oatmeal, berries, walnuts". Swipe works.
- 48dp white (95%) circular `chevron_left` / `chevron_right` buttons sit over the image, inset 8dp and vertically centred, with the small shadow. contentDescriptions are "Previous image" / "Next image". They're disabled at the ends. Nothing is swipe-only.
- Thumbnail strip: 56dp radius 16 tiles with a gap of 8 and padding 12 24. The selected tile has a 3dp primary ring and a 20dp `check` badge. Each tile is selectable, "Image N: <title>".
- Caption block under the image (padding 8 24, gap 8):
  - TypeRow `photo_library` "Gallery · A week of heart-healthy meals"
  - Title 20/28 (heading), body 18/27, credit 14 `#444B59`
  - TalkBack reaches the caption after the image (natural order).
- Starts at page 0. The preview shows page 2 to match the frame.
- Page changes animate only when `rememberAnimationsEnabled()`. Otherwise they jump.

- [ ] **Step 1: Write the failing test**

`app/src/androidTest/java/com/example/kirvana/feature/learn/GalleryScreenTest.kt`
```kotlin
package com.example.kirvana.feature.learn

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.remember
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.kirvana.data.content.MockContent
import com.example.kirvana.ui.theme.KirvanaTheme
import org.junit.Rule
import org.junit.Test

class GalleryScreenTest {

    @get:Rule val composeRule = createComposeRule()

    private val gallery = MockContent.galleries.getValue("heart-meals")

    private fun setScreen(initialPage: Int = 0) {
        composeRule.setContent {
            KirvanaTheme {
                GalleryScreen(
                    state = GalleryUiState(gallery = gallery),
                    onBack = {}, onToggleBookmark = {}, onUndoBookmark = {}, onShare = {},
                    initialPage = initialPage,
                    snackbarHostState = remember { SnackbarHostState() },
                )
            }
        }
    }

    @Test
    fun nextButton_updatesPositionTitle() {
        setScreen()
        composeRule.onNodeWithText("Image 1 of 8").assertIsDisplayed()

        composeRule.onNodeWithContentDescription("Next image").performClick()

        composeRule.onNodeWithText("Image 2 of 8").assertIsDisplayed()
    }

    @Test
    fun previousButton_isDisabledOnFirstImage() {
        setScreen()
        composeRule.onNodeWithContentDescription("Previous image").assertIsNotEnabled()
        composeRule.onNodeWithContentDescription("Next image").assertIsEnabled()
    }

    @Test
    fun nextButton_isDisabledOnLastImage() {
        setScreen(initialPage = 7)
        composeRule.onNodeWithText("Image 8 of 8").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Next image").assertIsNotEnabled()
    }

    @Test
    fun captionBlock_showsCurrentImageCopy() {
        setScreen(initialPage = 2)
        composeRule.onNodeWithText("Image 3 of 8").assertIsDisplayed()
        composeRule.onNodeWithText("Breakfast: oats with berries").assertIsDisplayed()
        composeRule.onNodeWithText("Gallery · A week of heart-healthy meals").assertIsDisplayed()
    }
}
```

- [ ] **Step 2: Run the test and confirm it fails**

```
./gradlew :app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.example.kirvana.feature.learn.GalleryScreenTest
```
Expected: `compileDebugAndroidTestKotlin` FAILS with `Unresolved reference 'GalleryScreen'` and `'GalleryUiState'`.

- [ ] **Step 3a: Implement `GalleryViewModel.kt`**

```kotlin
package com.example.kirvana.feature.learn

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.kirvana.data.content.ContentRepository
import com.example.kirvana.data.model.Gallery
import com.example.kirvana.di.appContainer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class GalleryUiState(val gallery: Gallery? = null, val bookmarked: Boolean = false)

class GalleryViewModel internal constructor(
    private val id: String,
    private val content: ContentRepository,
    private val bookmarks: BookmarkStore = Bookmarks,
) : ViewModel() {

    private val gallery = MutableStateFlow<Gallery?>(null)

    init {
        viewModelScope.launch { gallery.value = content.gallery(id) }
    }

    val uiState: StateFlow<GalleryUiState> =
        combine(gallery, bookmarks.ids) { g, ids -> GalleryUiState(gallery = g, bookmarked = id in ids) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), GalleryUiState())

    fun toggleBookmark() = bookmarks.toggle(id)

    fun undoBookmark() = bookmarks.remove(id)

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                GalleryViewModel(
                    id = checkNotNull(createSavedStateHandle().get<String>("id")) { "gallery route needs an id" },
                    content = appContainer().content,
                )
            }
        }
    }
}
```

- [ ] **Step 3b: Implement `GalleryScreen.kt`**

The app bar is a private `GalleryTopBar` built from `KIconAction`s, not `KTopBar`. This is the only way to attach the polite liveRegion to the title text alone; putting it on all of `KTopBar` would make TalkBack re-read the actions too.

```kotlin
package com.example.kirvana.feature.learn

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBackIosNew
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.kirvana.core.rememberAnimationsEnabled
import com.example.kirvana.data.content.MockContent
import com.example.kirvana.data.model.Gallery
import com.example.kirvana.navigation.LocalSnackbarHostState
import com.example.kirvana.ui.components.ImagePlaceholder
import com.example.kirvana.ui.components.KIconAction
import com.example.kirvana.ui.components.TypeRow
import com.example.kirvana.ui.components.icon
import com.example.kirvana.ui.components.label
import com.example.kirvana.ui.theme.Dimens
import com.example.kirvana.ui.theme.KColors
import com.example.kirvana.ui.theme.KShadow
import com.example.kirvana.ui.theme.KShapes
import com.example.kirvana.ui.theme.KirvanaTheme
import com.example.kirvana.ui.theme.kShadow
import kotlinx.coroutines.launch

@Composable
fun GalleryRoute(
    onBack: () -> Unit,
    viewModel: GalleryViewModel = viewModel(factory = GalleryViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    GalleryScreen(
        state = state,
        onBack = onBack,
        onToggleBookmark = viewModel::toggleBookmark,
        onUndoBookmark = viewModel::undoBookmark,
        onShare = { title -> context.shareContent(title) },
    )
}

@Composable
fun GalleryScreen(
    state: GalleryUiState,
    onBack: () -> Unit,
    onToggleBookmark: () -> Unit,
    onUndoBookmark: () -> Unit,
    onShare: (String) -> Unit,
    modifier: Modifier = Modifier,
    initialPage: Int = 0,
    snackbarHostState: SnackbarHostState = LocalSnackbarHostState.current,
) {
    val gallery = state.gallery
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(KColors.ScreenBackground)
            .windowInsetsPadding(WindowInsets.statusBars),
    ) {
        if (gallery == null) {
            GalleryTopBar(
                title = null, onBack = onBack, bookmarked = state.bookmarked,
                onToggleBookmark = onToggleBookmark, onUndoBookmark = onUndoBookmark,
                onShare = {}, snackbarHostState = snackbarHostState,
            )
            DetailLoading("Loading gallery", Modifier.weight(1f))
        } else {
            GalleryContent(
                gallery = gallery,
                initialPage = initialPage,
                bookmarked = state.bookmarked,
                onBack = onBack,
                onToggleBookmark = onToggleBookmark,
                onUndoBookmark = onUndoBookmark,
                onShare = { onShare(gallery.item.title) },
                snackbarHostState = snackbarHostState,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun GalleryContent(
    gallery: Gallery,
    initialPage: Int,
    bookmarked: Boolean,
    onBack: () -> Unit,
    onToggleBookmark: () -> Unit,
    onUndoBookmark: () -> Unit,
    onShare: () -> Unit,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier,
) {
    val count = gallery.images.size
    val pagerState = rememberPagerState(initialPage = initialPage.coerceIn(0, count - 1)) { count }
    val page = pagerState.currentPage
    val image = gallery.images[page]
    val animate = rememberAnimationsEnabled()
    val scope = rememberCoroutineScope()
    val goTo: (Int) -> Unit = { target ->
        scope.launch {
            if (animate) pagerState.animateScrollToPage(target) else pagerState.scrollToPage(target)
        }
    }

    GalleryTopBar(
        title = "Image ${page + 1} of $count",
        onBack = onBack,
        bookmarked = bookmarked,
        onToggleBookmark = onToggleBookmark,
        onUndoBookmark = onUndoBookmark,
        onShare = onShare,
        snackbarHostState = snackbarHostState,
    )

    Column(modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
        Box(Modifier.fillMaxWidth().height(320.dp)) {
            HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { index ->
                ImagePlaceholder(
                    caption = placeholderCaption("photo", gallery.images[index].imageCaption),
                    modifier = Modifier.fillMaxSize(),
                    shape = RectangleShape,
                )
            }
            PagerArrow(
                icon = Icons.Rounded.ChevronLeft,
                contentDescription = "Previous image",
                enabled = page > 0,
                onClick = { goTo(page - 1) },
                modifier = Modifier.align(Alignment.CenterStart).padding(start = 8.dp),
            )
            PagerArrow(
                icon = Icons.Rounded.ChevronRight,
                contentDescription = "Next image",
                enabled = page < count - 1,
                onClick = { goTo(page + 1) },
                modifier = Modifier.align(Alignment.CenterEnd).padding(end = 8.dp),
            )
        }

        ThumbnailStrip(gallery = gallery, selected = page, onSelect = goTo)

        Column(
            modifier = Modifier.padding(start = Dimens.ScreenMargin, end = Dimens.ScreenMargin, top = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            TypeRow(icon = gallery.item.type.icon(), text = "${gallery.item.type.label()} · ${gallery.item.title}")
            Text(
                text = image.title,
                style = MaterialTheme.typography.titleLarge,
                color = KColors.Ink,
                modifier = Modifier.semantics { heading() },
            )
            Text(image.body, style = MaterialTheme.typography.bodyLarge, color = KColors.Ink)
            Text(image.credit, style = MaterialTheme.typography.bodySmall, color = KColors.OnSurfaceVariant)
        }
        Spacer(Modifier.navigationBarsPadding().padding(bottom = 24.dp))
    }
}

/** Matches KTopBar visually (64dp, padding 0 16), and adds a polite live region on the position title. */
@Composable
private fun GalleryTopBar(
    title: String?,
    onBack: () -> Unit,
    bookmarked: Boolean,
    onToggleBookmark: () -> Unit,
    onUndoBookmark: () -> Unit,
    onShare: () -> Unit,
    snackbarHostState: SnackbarHostState,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = Dimens.TopBarHeight)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        KIconAction(icon = Icons.Rounded.ArrowBackIosNew, contentDescription = "Back", onClick = onBack)
        Text(
            text = title.orEmpty(),
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
            color = KColors.Ink,
            modifier = Modifier
                .weight(1f)
                .padding(start = 4.dp)
                .semantics {
                    heading()
                    liveRegion = LiveRegionMode.Polite
                },
        )
        BookmarkAction(bookmarked, onToggleBookmark, onUndoBookmark, snackbarHostState)
        KIconAction(icon = Icons.Rounded.Share, contentDescription = "Share", onClick = onShare)
    }
}

@Composable
private fun PagerArrow(
    icon: ImageVector,
    contentDescription: String,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(Dimens.MinTouch)
            .alpha(if (enabled) 1f else 0.6f)
            .kShadow(KShadow.Small, CircleShape)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.95f))
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = null, tint = if (enabled) KColors.Ink else KColors.OnDisabled)
    }
}

@Composable
private fun ThumbnailStrip(gallery: Gallery, selected: Int, onSelect: (Int) -> Unit) {
    val listState = rememberLazyListState()
    val animate = rememberAnimationsEnabled()
    LaunchedEffect(selected) {
        if (animate) listState.animateScrollToItem(selected) else listState.scrollToItem(selected)
    }
    LazyRow(
        state = listState,
        contentPadding = PaddingValues(horizontal = Dimens.ScreenMargin, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        itemsIndexed(gallery.images) { index, image ->
            val isSelected = index == selected
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .selectable(selected = isSelected, role = Role.Tab, onClick = { onSelect(index) })
                    .semantics { contentDescription = "Image ${index + 1}: ${image.title}" },
            ) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .clip(KShapes.Input)
                        .background(KColors.PrimaryContainer)
                        .then(if (isSelected) Modifier.border(3.dp, KColors.Primary, KShapes.Input) else Modifier),
                )
                if (isSelected) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = 6.dp, y = (-6).dp)
                            .size(20.dp)
                            .background(KColors.Primary, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                    }
                }
            }
        }
        item { Spacer(Modifier.width(1.dp)) }
    }
}

@Preview(name = "S-18 Gallery (image 3 of 8)", widthDp = 360, heightDp = 800)
@Composable
private fun GalleryPreview() {
    KirvanaTheme {
        GalleryScreen(
            state = GalleryUiState(gallery = MockContent.galleries.getValue("heart-meals")),
            onBack = {}, onToggleBookmark = {}, onUndoBookmark = {}, onShare = {},
            initialPage = 2,
            snackbarHostState = remember { SnackbarHostState() },
        )
    }
}
```

- [ ] **Step 3c: Wire up GALLERY in `LearnGraph.kt`.** Replace:
```kotlin
    // GALLERY: replaced in Task 22
    composable(Routes.GALLERY, arguments = idArgument) { entry ->
        StubScreen("Gallery ${entry.arguments?.getString("id")}", "Back" to back)
    }
```
with:
```kotlin
    composable(Routes.GALLERY, arguments = idArgument) {
        GalleryRoute(onBack = back)
    }
```
Once Tasks 20–22 are all merged, delete the now-unused `import com.example.kirvana.navigation.StubScreen` from `LearnGraph.kt`.

- [ ] **Step 4: Run the test and confirm it passes**

```
./gradlew :app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.example.kirvana.feature.learn.GalleryScreenTest
```
Expected: BUILD SUCCESSFUL, 4 tests passing.

- [ ] **Step 5: Manual check**
- Compare the preview (initialPage = 2) with frame S-18. Check:
  - "Image 3 of 8" beside the back circle
  - 320dp striped image "photo: oatmeal, berries, walnuts" with two 48dp white arrow circles
  - thumbnail strip with the ringed and checked third tile
  - "Gallery · A week of heart-healthy meals", "Breakfast: oats with berries", body, credit
- On the emulator, open the gallery from Learn:
  - It starts at "Image 1 of 8", and Previous is dimmed and disabled.
  - Next and swiping both advance, and the thumbnail ring follows.
  - Tap a thumbnail to jump to it.
  - On image 8, Next is disabled.
- TalkBack:
  - Each page change announces "Image N of 8".
  - The arrows read "Previous image" / "Next image" (with "disabled" at the ends).
  - Reading order is image, then the caption title, body and credit.
- At 200% font, the caption wraps and the page scrolls.
- With Remove animations on, the arrows jump pages without animating.

- [ ] **Step 6: Commit**
```
git add app/src/main/java/com/example/kirvana/feature/learn/ app/src/androidTest/java/com/example/kirvana/feature/learn/GalleryScreenTest.kt
git commit -m "feat(learn): image gallery with 48dp pager arrows, thumbnails and announced position"
```


## Phase 3 — Integration & verification (Tasks 23–25)

Start this phase only after all four tracks are merged and `./gradlew :app:testDebugUnitTest :app:assembleDebug` is green. These tasks run one after another. They test the real `MainActivity` with the real `AppContainer` (mock repositories), so they catch wiring mistakes between tracks that no single track can see.

### Task 23: End-to-end happy-path UI tests

**Files:**
- Create: `app/src/androidTest/java/com/example/kirvana/e2e/OnboardingFlowTest.kt`
- Create: `app/src/androidTest/java/com/example/kirvana/e2e/LearnFlowTest.kt`
- Create: `app/src/androidTest/java/com/example/kirvana/e2e/E2eExt.kt`
- Delete: the stub click-through cases in `app/src/androidTest/java/com/example/kirvana/navigation/KirvanaRootTest.kt` (from Task 7). Keep its bottom-nav visibility assertions and point them at the real screens.

**Interfaces:**
- Consumes: `MainActivity`, every route in `Routes`, the copy on every screen, `MockAuthRepository.MOCK_CODE`.
- Produces: nothing for other tasks. This is the regression net.

**Acceptance (from spec):**
- Phone path: Splash → Welcome → Tour (3 slides) → Create account → Phone → OTP (wrong code, then right code) → Profile ×4 → Location (Not now) → Consent → Notifications (Maybe later) → All set → Home, with the bottom nav visible.
- Email path: Create account → Email sign-up → Email OTP → Profile.
- Learn path: Learn tab → article → bookmark snackbar → back → empty search → Clear search → video → gallery.

- [ ] **Step 1: Write the helpers and the failing tests**

```kotlin
// E2eExt.kt
package com.example.kirvana.e2e

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.AndroidComposeTestRule

const val LONG = 5_000L

fun AndroidComposeTestRule<*, *>.waitForText(text: String, substring: Boolean = false) =
    waitUntil(LONG) { onAllNodesWithText(text, substring = substring).fetchSemanticsNodes().isNotEmpty() }

fun AndroidComposeTestRule<*, *>.tap(text: String) {
    waitForText(text)
    onNodeWithText(text).performScrollTo().performClick()
}
```

```kotlin
// OnboardingFlowTest.kt
package com.example.kirvana.e2e

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.example.kirvana.MainActivity
import com.example.kirvana.data.auth.MockAuthRepository
import org.junit.Rule
import org.junit.Test

class OnboardingFlowTest {
    @get:Rule val rule = createAndroidComposeRule<MainActivity>()

    @Test fun phonePath_reachesHomeWithBottomNav() = with(rule) {
        waitForText("Know your heart with ease")
        tap("Get started")
        waitForText("Understand your risk"); tap("Next")
        waitForText("Talk to a cardiologist"); tap("Next")
        waitForText("Build a daily heart habit"); tap("Get started")

        waitForText("Create your account"); tap("Continue with phone")
        waitForText("What's your phone number?")
        onNode(hasSetTextAction()).performTextInput("5550123456")
        onNodeWithText("(555) 012-3456", substring = true).assertExists()
        tap("Send code")

        waitForText("Enter the 6-digit code")
        val otp = onNode(hasSetTextAction())
        otp.performTextInput("482190")
        tap("Verify")
        waitForText("You have 2 tries left", substring = true)
        tap("Try again")
        onNode(hasSetTextAction()).performTextInput(MockAuthRepository.MOCK_CODE)
        tap("Verify")
        waitForText("Phone number confirmed")
        tap("Continue")

        waitForText("What should we call you?")
        onNode(hasContentDescription("First name") and hasSetTextAction()).performTextInput("Margaret")
        onNode(hasContentDescription("Last name") and hasSetTextAction()).performTextInput("Ellis")
        onNode(hasContentDescription("Nickname (optional)") and hasSetTextAction()).performTextInput("Maggie")
        tap("Continue")
        waitForText("What's your age range?"); tap("60–69"); tap("Continue")
        waitForText("What sex were you assigned at birth?"); tap("Female"); tap("Continue")
        waitForText("Which language do you prefer?"); tap("English"); tap("Finish profile")

        waitForText("Find heart care near you"); tap("Not now")
        waitForText("You decide how your data is used. Change this anytime.")
        onNodeWithText("Continue").assertIsNotEnabled()
        tap("I agree"); tap("Continue")
        waitForText("Never miss what matters"); tap("Maybe later")
        waitForText("You're all set, Maggie"); tap("Go to Home")

        waitForText("Home")
        onNodeWithText("Learn").assertIsDisplayed()
        onNodeWithText("Account").assertIsDisplayed()
    }

    @Test fun emailPath_reachesProfile() = with(rule) {
        waitForText("Know your heart with ease")
        tap("Get started")
        waitForText("Skip"); tap("Skip")
        tap("Continue with email")
        waitForText("Sign up with email")
        onNode(hasContentDescription("Email") and hasSetTextAction()).performTextInput("margaret.ellis@gmail.com")
        onNode(hasContentDescription("Password") and hasSetTextAction()).performTextInput("Sunrise#2026")
        waitForText("All 4 needs met")
        tap("Create account")
        waitForText("Check your email for a code")
        waitForText("Not in your inbox? Check your Spam or Promotions folder.")
        onNode(hasSetTextAction()).performTextInput(MockAuthRepository.MOCK_CODE)
        tap("Verify")
        waitForText("Email confirmed"); tap("Continue")
        waitForText("What should we call you?")
    }
}
```

```kotlin
// LearnFlowTest.kt
package com.example.kirvana.e2e

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.espresso.Espresso.pressBack
import com.example.kirvana.MainActivity
import org.junit.Rule
import org.junit.Test

class LearnFlowTest {
    @get:Rule val rule = createAndroidComposeRule<MainActivity>()

    private fun goToLearn() = with(rule) {
        tap("Have an account? Log in")
        waitForText("Welcome back")
        onNode(hasContentDescription("Email") and hasSetTextAction()).performTextInput("margaret.ellis@gmail.com")
        onNode(hasContentDescription("Password") and hasSetTextAction()).performTextInput("anything")
        onNode(hasText("Log in") and hasClickAction()).performClick()
        waitForText("Learn"); onNodeWithText("Learn").performClick()
        waitForText("Your blood pressure numbers, explained")
    }

    @Test fun article_bookmark_showsSnackbar_andHidesBottomNav() = with(rule) {
        goToLearn()
        tap("Your blood pressure numbers, explained")
        waitForText("Medically reviewed")
        onNodeWithText("Account").assertDoesNotExist()
        onNodeWithContentDescription("Save").performClick()
        waitForText("Saved to your list")
        pressBack()
        waitForText("Account")
    }

    @Test fun emptySearch_thenClear() = with(rule) {
        goToLearn()
        onNode(hasSetTextAction()).performTextInput("potassium smoothie")
        waitForText("No results for \"potassium smoothie\"")
        tap("Clear search")
        waitForText("Your blood pressure numbers, explained")
    }

    @Test fun video_and_gallery_open() = with(rule) {
        goToLearn()
        tap("5 gentle exercises for a stronger heart")
        waitForText("CC on"); tap("CC on"); waitForText("CC off")
        pressBack()
        tap("Nutrition")
        tap("A week of heart-healthy meals")
        waitForText("Image 1 of 8")
        onNodeWithContentDescription("Next image").performClick()
        waitForText("Image 2 of 8")
    }
}
```

- [ ] **Step 2: Run them and expect wiring failures**

Run: `./gradlew :app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.package=com.example.kirvana.e2e` with an API 34 emulator running.
Expected: a first run usually fails on cross-track wiring, such as a wrong `popUpTo` or a missing route argument. The failing step tells you which edge it is.

- [ ] **Step 3: Fix the wiring in the owning track's graph file**

Fix only the graph file of the track that owns the broken edge. Cross-check every edge against the **Flow edges** list in the Shared Contract. In particular:
- `finishAuth()` must pop the whole `AUTH_GRAPH`.
- `enterMain()` must clear onboarding, so pressing Back on Home exits the app.

- [ ] **Step 4: Run again and expect all tests to pass**

Run the same command. Expected: `BUILD SUCCESSFUL`, with 5 tests and 0 failures.

- [ ] **Step 5: Commit**

```bash
git add app/src/androidTest/java/com/example/kirvana/e2e
git commit -m "test(e2e): onboarding, email and learn happy paths"
```

### Task 24: Accessibility, font-scale and motion audit

**Files:**
- Create: `app/src/androidTest/java/com/example/kirvana/a11y/FontScaleTest.kt`
- Modify: only the screen files that fail an item in the checklist below (owner track's package)

**Interfaces:**
- Consumes: `KirvanaTheme`, the screens `ProfileScreen`, `WelcomeScreen` and `EmailSignupScreen` (stateless overloads from Tasks 8, 11 and 15).
- Produces: nothing.

**Acceptance (from spec):** Text scales to 200%, grids drop to 1 column, no text is clipped, and every icon-only button has a content description. Timers announce at most every 30 s, and the ECG and skeletons are static when animations are off.

- [ ] **Step 1: Write the failing font-scale test**

```kotlin
package com.example.kirvana.a11y

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.Density
import com.example.kirvana.feature.entry.WelcomeScreen
import com.example.kirvana.ui.theme.KirvanaTheme
import org.junit.Rule
import org.junit.Test

class FontScaleTest {
    @get:Rule val rule = createComposeRule()

    @Test fun welcome_at200percent_primaryCtaStillReachable() {
        rule.setContent {
            val d = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(d.density, fontScale = 2f)) {
                KirvanaTheme { WelcomeScreen(onGetStarted = {}, onLogIn = {}) }
            }
        }
        rule.onNodeWithText("Get started").assertIsDisplayed().assertHasClickAction()
        rule.onNodeWithText("Check your risk").performScrollTo().assertIsDisplayed()
        rule.onNodeWithText("See a doctor").performScrollTo().assertIsDisplayed()
    }

    @Test fun allIconOnlyButtons_haveContentDescriptions_onWelcome() {
        rule.setContent { KirvanaTheme { WelcomeScreen(onGetStarted = {}, onLogIn = {}) } }
        rule.onAllNodes(hasClickAction() and !hasText("", substring = true))
            .fetchSemanticsNodes()
            .forEach { node ->
                val cd = node.config.getOrNull(androidx.compose.ui.semantics.SemanticsProperties.ContentDescription)
                assert(!cd.isNullOrEmpty()) { "Clickable node ${node.id} has no text or content description" }
            }
    }
}
```

- [ ] **Step 2: Run it.** `./gradlew :app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.example.kirvana.a11y.FontScaleTest`. Fix any clipping by replacing fixed `height(...)` with `heightIn(min = ...)` and wrapping content in `verticalScroll` above the `BottomActionBar`.

- [ ] **Step 3: Manual audit on an API 34 emulator.** Tick each item:
  - [ ] Settings → Display → Font size at the largest, plus Display size at the largest. Walk S-02, S-06, S-08, S-10b (the age grid is 1 column), S-12, S-15a and S-16. Nothing should be clipped, and every CTA should be reachable.
  - [ ] TalkBack on, on S-08a:
    - The code reads as one field: "Verification code, 0 of 6 digits entered".
    - The countdown is announced about every 30 s, not every second.
    - A wrong code announces the error message once.
    - Success announces "Phone number confirmed".
  - [ ] TalkBack on S-06: typing a valid digit announces "One number, done".
  - [ ] TalkBack on S-12: each switch reads "Personalised tips, Optional · Off, switch".
  - [ ] TalkBack on S-15b: it reads "Loading articles" once.
  - [ ] Developer options → Animator duration scale off. The splash ECG and the skeletons are static, and screen transitions are instant.
  - [ ] Reading order on every screen goes top to bottom and left to right, and the app bar back button is reached first.
  - [ ] Every interactive element is at least 48 dp. Check with Layout Inspector or Accessibility Scanner.

- [ ] **Step 4: Commit the fixes**

```bash
git add -A
git commit -m "fix(a11y): font-scale and TalkBack audit fixes"
```

### Task 25: Final verification & visual review against the design

**Files:** none new. Fixes go only into the owning track's files.

- [ ] **Step 1: Full build and tests.** Run `./gradlew clean :app:testDebugUnitTest :app:connectedDebugAndroidTest :app:assembleDebug :app:lintDebug`. Expected: all green, with no lint errors at "Error" severity.
- [ ] **Step 2: Side-by-side visual pass.** Open `KIRVANA v2 Blue.dc.html` in Chrome next to a 360 × 800 dp emulator (Pixel 4a-like, density 2.75 → 1080 × 2340 also works). For each frame S-01 to S-18:
  - Compare the colours, the 24 dp screen margin, the radii (16/20/28/pill), the type sizes and the copy.
  - Note any mismatch with its frame label, then fix it.
- [ ] **Step 3: Mock-data sanity checks.**
  - A wrong OTP 3× locks the code, and "Send a new code" resets it.
  - The email error appears only after leaving the field.
  - Text size Large persists after you kill and relaunch the app (DataStore).
  - "potassium" finds the potassium article.
  - Mental Wellbeing shows "No videos here yet".
- [ ] **Step 4: Request the final review.** Use superpowers:requesting-code-review on the whole branch, then superpowers:finishing-a-development-branch.
- [ ] **Step 5: Commit and tag**

```bash
git add -A
git commit -m "chore: final visual polish against design v2"
git tag v0.1.0-mock
```

---

## Appendix — Shared Contract

The binding API every task uses is reproduced below. Tracks must not change these signatures. If a track needs more, it adds private code inside its own package.


### Decisions (do not re-litigate)
- Keep package `com.example.kirvana`. No Hilt — manual DI via `AppContainer` held by `KirvanaApp : Application`.
- Navigation Compose with **string routes** (no serialization plugin). One `NavHost`. Bottom nav shown only when current route is a `MainTab` route.
- ViewModel + `StateFlow<UiState>`; each VM exposes `companion object { val Factory: ViewModelProvider.Factory }` built with `viewModelFactory { initializer { ... } }` using `CreationExtras.appContainer()`.
- Icons: `androidx.compose.material:material-icons-extended` (`Icons.Rounded.*`). Where a Material Symbol has no Icons.Rounded equivalent (e.g. `ecg_heart`, `monitor_heart`, `lab_research`, `arrow_outward`, `emergency`, `text_increase`, `event_repeat`, `mark_email_unread`, `local_library`), import it as a Vector Asset XML into `res/drawable/ic_<symbol_name>.xml` (Android Studio → New → Vector Asset → Material Symbols Rounded, weight 400, fill 0) and reference via `ImageVector.vectorResource(R.drawable.ic_<name>)`. Always check Icons.Rounded first.
- Fonts: Inter 400/500/600/700 bundled in `res/font/inter_regular.ttf`, `inter_medium.ttf`, `inter_semibold.ttf`, `inter_bold.ttf` (from https://github.com/rsms/inter/releases/download/v4.1/Inter-4.1.zip → `extras/ttf/Inter-{Regular,Medium,SemiBold,Bold}.ttf`).
- Image slots are `ImagePlaceholder` (striped primaryContainer/primaryContainerAlt box with monospace caption), except Welcome hero which uses `R.drawable.doctor` (copied from `assets/doctor.webp`).
- Google/Apple/email delivery/SMS are mocked by `MockAuthRepository`. Google/Apple tap → 600ms mock → straight to Profile (skip OTP).
- Undesigned surfaces get the minimum: Home / Check / Account tabs = `PlaceholderTabScreen(title)`; Welcome privacy sheet; Consent "Learn more" full-screen detail; "Enter ZIP code instead" AlertDialog. Each uses existing components and tokens only.
- Testing: JVM unit tests (`app/src/test`) for all logic & ViewModels with `kotlinx-coroutines-test` (`runTest`, `StandardTestDispatcher`, `Dispatchers.setMain`) and a `FakeClock`. Compose UI tests (`app/src/androidTest`, `createComposeRule()`) for components and per-screen key behaviour. Run: `./gradlew :app:testDebugUnitTest` and `./gradlew :app:connectedDebugAndroidTest` (emulator API 34+ running).
- Commits: the project is NOT a git repo yet; Task 1 runs `git init`. Commit after each task with conventional-commit messages.

### File layout (base `app/src/main/java/com/example/kirvana/`)
```
KirvanaApp.kt                      Application; `lateinit var container: AppContainer`
MainActivity.kt                    setContent { KirvanaTheme { KirvanaRoot() } }; enableEdgeToEdge()
di/AppContainer.kt                 class AppContainer(context) + fun CreationExtras.appContainer()
core/Clock.kt                      interface Clock { fun now(): Long }; object SystemClock : Clock
core/Motion.kt                     @Composable fun rememberAnimationsEnabled(): Boolean
ui/theme/Color.kt Type.kt Dimens.kt Theme.kt Shadow.kt
ui/components/…                    (signatures below)
domain/validation/PasswordRules.kt EmailValidator.kt PhoneFormatter.kt
data/model/Profile.kt Country.kt Content.kt TextSize.kt
data/session/SessionStore.kt
data/auth/AuthRepository.kt MockAuthRepository.kt
data/content/ContentRepository.kt MockContentRepository.kt MockContent.kt
data/prefs/ReadingPrefsRepository.kt
navigation/Routes.kt MainTab.kt KirvanaRoot.kt NavExt.kt StubScreen.kt
feature/main/PlaceholderTabScreen.kt MainGraph.kt
feature/entry/EntryGraph.kt + screens          (Track A)
feature/auth/AuthGraph.kt + screens + VMs      (Track B)
feature/profile/ProfileGraph.kt + …            (Track C)
feature/permissions/PermissionsGraph.kt + …    (Track C)
feature/learn/LearnGraph.kt + …                (Track D)
```
Test mirrors: `app/src/test/java/com/example/kirvana/...`, `app/src/androidTest/java/com/example/kirvana/...`.
Shared test helpers (Phase 0 creates): `app/src/test/java/com/example/kirvana/testutil/FakeClock.kt` (`class FakeClock(var nowMs: Long = 0L) : Clock { override fun now() = nowMs; fun advance(ms: Long) { nowMs += ms } }`) and `MainDispatcherRule.kt` (JUnit4 TestWatcher setting `Dispatchers.setMain(StandardTestDispatcher())`, exposes `val dispatcher: TestDispatcher`).

### Theme API (Phase 0 / Task 2)
`KColors.*` (exactly the README tokens incl. `InkDeep`), `KTypography` (M3 roles as in compose/Type.kt), `KTextExtras.{WelcomeHero, Wordmark, OtpDigit, ArticleLarge, ArticleXL}`, `Dimens.*`, `KShapes.{Input(16), Card(20), FeatureCard(28), Sheet(top 28), Pill}`, `KirvanaTheme { }`.
`ui/theme/Shadow.kt`: `enum class KShadow { Feature, BlueFeature, BottomNav, Small }` + `fun Modifier.kShadow(kind: KShadow, shape: Shape): Modifier` (uses `Modifier.dropShadow` from Compose 1.9+ `androidx.compose.ui.graphics.shadow.Shadow` with radius/offset/color from README; fallback `shadow(elevation, shape, ambientColor, spotColor)`).

### Component API (Phase 0 / Tasks 5–6) — package `com.example.kirvana.ui.components`
```kotlin
@Composable fun PrimaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true, disabledReason: String? = null)
  // 60dp pill ink fill, label left, 48dp primary circle w/ arrow_outward. Disabled: DisabledContainer/OnDisabled, no circle, InfoLine(disabledReason) below.
@Composable fun SecondaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, leadingIcon: ImageVector? = null)
@Composable fun LinkButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier)   // 16sp/500 primary underlined, min 48dp
@Composable fun BottomActionBar(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) // pinned, padding 16h24? -> horizontal 24, top 16, bottom 24 + navigationBarsPadding, gap 8
@Composable fun InfoLine(text: String, modifier: Modifier = Modifier, icon: ImageVector = Icons.Rounded.Info)
enum class FieldStatus { Default, Error, Valid, Disabled }
@Composable fun KTextField(value: String, onValueChange: (String) -> Unit, label: String, modifier: Modifier = Modifier,
    placeholder: String? = null, status: FieldStatus = FieldStatus.Default, errorMessage: String? = null,
    isPassword: Boolean = false, keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    onFocusLost: () -> Unit = {}, leading: (@Composable () -> Unit)? = null, singleLine: Boolean = true)
  // password: internal visibility toggle, 48dp, contentDescription "Show password"/"Hide password".
@Composable fun PasswordRulesChecklist(met: Set<PasswordRule>, modifier: Modifier = Modifier)
enum class OtpVisualState { Default, Error, Expired, Success }
@Composable fun OtpField(value: String, onValueChange: (String) -> Unit, visualState: OtpVisualState, modifier: Modifier = Modifier,
    focusRequester: FocusRequester = remember { FocusRequester() }, length: Int = 6)
  // ONE BasicTextField (KeyboardType.NumberPassword? no → KeyboardType.Number), decorationBox draws 6 boxes; filters to digits, take(length);
  // semantics: contentDescription "Verification code, N of 6 digits entered"; enabled = visualState != Expired; autofill ContentType.SmsOtpCode.
@Composable fun KChip(label: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier)
@Composable fun ChipRow(labels: List<String>, selected: String, onSelect: (String) -> Unit, modifier: Modifier = Modifier) // LazyRow, contentPadding start 24
@Composable fun SelectionTile(label: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) // 72dp min, Role.RadioButton
@Composable fun RadioRow(label: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) // 56dp min, Role.RadioButton
enum class AlertKind { Info, Success, Warning, Error }
@Composable fun InlineAlert(kind: AlertKind, text: String, modifier: Modifier = Modifier, icon: ImageVector? = null, liveRegion: Boolean = false)
@Composable fun KTopBar(onBack: (() -> Unit)?, modifier: Modifier = Modifier, title: String? = null,
    navIcon: ImageVector = Icons.Rounded.ArrowBackIosNew, navContentDescription: String = "Back", actions: @Composable RowScope.() -> Unit = {})
@Composable fun KIconAction(icon: ImageVector, contentDescription: String, onClick: () -> Unit, modifier: Modifier = Modifier, tint: Color = KColors.Ink)
@Composable fun KBottomNav(current: MainTab, onSelect: (MainTab) -> Unit, modifier: Modifier = Modifier)
@Composable fun SpotIllustration(symbol: ImageVector, badge: ImageVector, modifier: Modifier = Modifier, size: Dp = 200.dp)
@Composable fun ImagePlaceholder(caption: String, modifier: Modifier = Modifier, shape: Shape = KShapes.FeatureCard)
@Composable fun ProfileStepper(currentStep: Int, modifier: Modifier = Modifier) // 1..4, labels Name/Age/Sex/Language
@Composable fun TourProgressBars(current: Int, count: Int, modifier: Modifier = Modifier) // 0-based current
@Composable fun TypeRow(icon: ImageVector, text: String, modifier: Modifier = Modifier) // 18dp icon + 14/500 primary
@Composable fun FeaturedArticleCard(item: ContentItem, onClick: () -> Unit, modifier: Modifier = Modifier)
@Composable fun CompactMediaRow(item: ContentItem, onClick: () -> Unit, modifier: Modifier = Modifier)
@Composable fun ListCard(icon: ImageVector, title: String, modifier: Modifier = Modifier, subtitle: String? = null, onClick: (() -> Unit)? = null)
@Composable fun BenefitRow(icon: ImageVector, title: String, subtitle: String, modifier: Modifier = Modifier) // icon on fixed 40dp column
@Composable fun SkeletonBlock(modifier: Modifier = Modifier, shape: Shape = KShapes.Input) // slow alpha pulse 0.4↔1, 1200ms; static if !rememberAnimationsEnabled()
@Composable fun GoogleButton(onClick: () -> Unit, modifier: Modifier = Modifier, label: String = "Continue with Google")
@Composable fun AppleButton(onClick: () -> Unit, modifier: Modifier = Modifier, label: String = "Continue with Apple")
@Composable fun Wordmark(modifier: Modifier = Modifier, showTile: Boolean = true)
@Composable fun EcgLine(modifier: Modifier = Modifier) // 240x56 path, 3dp primary, 2.6s dash loop; static when animations off
@Composable fun ScreenTitle(text: String, modifier: Modifier = Modifier) // headlineLarge 28/36
```
Content type → icon mapping helper in `ui/components/ContentIcons.kt`: `fun ContentType.icon(): ImageVector` (ARTICLE→article, VIDEO→smart_display, GALLERY→photo_library) and `fun ContentType.label(): String` ("Article","Video","Gallery").

### Domain validation API (Phase 0 / Task 3) — package `com.example.kirvana.domain.validation`
```kotlin
enum class PasswordRule(val label: String) { MIN_LENGTH("At least 8 characters"), CAPITAL("One capital letter"), NUMBER("One number"), SYMBOL("One symbol, like ! or #") }
object PasswordRules { fun evaluate(password: String): Set<PasswordRule>; fun header(met: Set<PasswordRule>): String }
  // header: 0 met → "Your password needs"; 1..3 → "Your password needs · N of 4 done"; 4 → "All 4 needs met"
sealed interface EmailError { data object Empty; data object MissingAt; data class MissingEnding(val suggestion: String); data object Invalid }
object EmailValidator { fun validate(email: String): EmailError?; fun message(error: EmailError): String }
  // MissingEnding("margaret.ellis@gmail") → "This email is missing its ending. Try margaret.ellis@gmail.com" (suggest ".com")
object PhoneFormatter { fun digits(input: String, max: Int = 10): String; fun formatUs(digits: String): String; fun isComplete(digits: String): Boolean }
  // formatUs progressive: "5"→"(5", "555"→"(555", "5550"→"(555) 0", "5550123456"→"(555) 012-3456"
```

### Data API (Phase 0 / Task 4)
```kotlin
// data/model/Profile.kt
enum class AgeRange(val label: String) { UNDER_40("Under 40"), AGE_40_49("40–49"), AGE_50_59("50–59"), AGE_60_69("60–69"), AGE_70_79("70–79"), AGE_80_PLUS("80 or older") }
enum class Sex(val label: String) { FEMALE("Female"), MALE("Male"), INTERSEX("Intersex"), NOT_SAID("I'd rather not say") }
enum class AppLanguage(val tag: String, val label: String) { EN("en","English"), ES("es","Español · Spanish"), ZH("zh","中文 · Chinese"), VI("vi","Tiếng Việt · Vietnamese"), TL("tl","Tagalog"), KO("ko","한국어 · Korean");
  companion object { fun fromLocale(locale: java.util.Locale): AppLanguage /* match language, "fil"→TL, default EN */ } }
data class UserProfile(val firstName: String = "", val lastName: String = "", val nickname: String? = null, val ageRange: AgeRange? = null, val sex: Sex? = null, val language: AppLanguage = AppLanguage.EN) {
  val displayName: String get() = nickname?.takeIf { it.isNotBlank() } ?: firstName }
data class Consents(val hipaaAgreed: Boolean = false, val personalisedTips: Boolean = false, val research: Boolean = false)
// data/model/Country.kt
data class Country(val iso: String, val name: String, val dialCode: String) { val short: String get() = "$iso $dialCode" }  // "US +1"
object Countries { val all: List<Country> } // US first, then Puerto Rico +1, Canada +1, Mexico +52, Philippines +63, India +91, United Kingdom +44, Vietnam +84, then ~10 more alphabetical
// data/model/Content.kt
enum class ContentType { ARTICLE, VIDEO, GALLERY }
enum class Category(val label: String) { ALL("All"), HEART_HEALTH("Heart Health"), NUTRITION("Nutrition"), EXERCISE("Exercise"), LIFESTYLE("Lifestyle"), MENTAL_WELLBEING("Mental Wellbeing") }
data class ContentItem(val id: String, val type: ContentType, val category: Category, val title: String, val meta: String, val imageCaption: String, val featured: Boolean = false, val keywords: List<String> = emptyList())
data class ArticleSection(val heading: String?, val paragraphs: List<String>)
data class Article(val item: ContentItem, val shortTitle: String, val dek: String, val reviewer: String, val sourceLine: String, val sections: List<ArticleSection>, val pullQuote: String, val pullQuoteBy: String, val relatedIds: List<String>)
data class TranscriptLine(val atSec: Int, val text: String)
data class Video(val item: ContentItem, val durationSec: Int, val metaLine: String, val description: String, val transcript: List<TranscriptLine>)
data class GalleryImage(val title: String, val body: String, val credit: String, val imageCaption: String)
data class Gallery(val item: ContentItem, val images: List<GalleryImage>)
// data/model/TextSize.kt
enum class TextSize(val bodySp: Int, val lineSp: Int, val label: String) { DEFAULT(18,27,"Default"), LARGE(22,33,"Large"), EXTRA_LARGE(26,39,"Extra large") }

// data/session/SessionStore.kt  (in-memory singleton in AppContainer)
class SessionStore {
  val profile: StateFlow<UserProfile>; fun updateProfile(transform: (UserProfile) -> UserProfile)
  val consents: StateFlow<Consents>; fun updateConsents(transform: (Consents) -> Consents)
  var email: String; var phoneDigits: String; var country: Country   // last values typed in auth flow
}

// data/auth/AuthRepository.kt
enum class SocialProvider { GOOGLE, APPLE }
enum class OtpChannel { SMS, EMAIL }
sealed interface VerifyResult { data object Success : VerifyResult; data class Wrong(val triesLeft: Int) : VerifyResult; data object Expired : VerifyResult; data object Locked : VerifyResult }
interface AuthRepository {
  suspend fun logIn(email: String, password: String): Result<Unit>
  suspend fun signInWithProvider(provider: SocialProvider): Result<Unit>
  suspend fun startEmailSignUp(email: String, password: String): Result<Unit>
  suspend fun sendCode(channel: OtpChannel, destination: String): Result<Unit>   // (re)issues code: resets tries=3, issuedAt=clock.now()
  suspend fun verifyCode(code: String): VerifyResult
  suspend fun sendPasswordReset(email: String): Result<Unit>                     // always success (same message whether or not email exists)
}
class MockAuthRepository(private val clock: Clock, private val latencyMs: Long = 600) : AuthRepository {
  companion object { const val MOCK_CODE = "482735"; const val MAX_TRIES = 3; const val CODE_TTL_MS = 10 * 60_000L; const val RESEND_COOLDOWN_MS = 60_000L } }
  // logIn: success iff email valid (EmailValidator null) && password non-empty, else failure(IllegalArgumentException("Check your email and password and try again."))
  // verifyCode: expired if now-issuedAt >= TTL → Expired; tries==0 → Locked; code==MOCK_CODE → Success; else tries-- → Wrong(tries) (if tries hits 0 → Locked)

// data/content/ContentRepository.kt
interface ContentRepository {
  suspend fun list(query: String, category: Category): List<ContentItem>   // featured first
  suspend fun article(id: String): Article
  suspend fun video(id: String): Video
  suspend fun gallery(id: String): Gallery
}
class MockContentRepository(private val latencyMs: Long = 800) : ContentRepository
  // search: trim+lowercase; split on whitespace; item matches iff EVERY word is contained in (title + keywords).lowercase(). Blank query = no filter. Category.ALL = no filter.
// data/content/MockContent.kt — object MockContent { val items: List<ContentItem>; val articles: Map<String, Article>; val videos: Map<String, Video>; val galleries: Map<String, Gallery> }
//   Required IDs:
//   "bp-explained"    ARTICLE HEART_HEALTH featured  "Your blood pressure numbers, explained"  meta "6 min read · American Heart Association"  caption "nurse checking blood pressure" (list) / hero "home blood pressure cuff"
//   "gentle-exercises" VIDEO  EXERCISE  "5 gentle exercises for a stronger heart" meta "4 min watch · KIRVANA Care Team" caption "seated arm raises" durationSec 270
//   "bp-at-home"      ARTICLE HEART_HEALTH "How to take your blood pressure at home" meta "5 min read"
//   "heart-meals"     GALLERY NUTRITION "A week of heart-healthy meals" 8 images; image index 2 (3rd) = "Breakfast: oats with berries" (copy from screens.txt S-18)
//   "potassium-foods" ARTICLE NUTRITION "Swap some salt for potassium-rich foods" keywords ["potassium","salt","banana"]
//   "walk-plan"       ARTICLE EXERCISE "A 10-minute walking plan for beginners"
//   "sleep-heart"     ARTICLE LIFESTYLE "How sleep affects your heart"
//   MENTAL_WELLBEING has NO items (demonstrates empty-category state "No videos here yet").
//   Article "bp-explained" copy (dek, reviewer "Dr. Priya Raman, MD, FACC", sourceLine "American Heart Association · Sep 2026 · 6 min", section "What do the two numbers mean?", pull quote, related ["bp-at-home"]) — verbatim from screens.txt S-16a/b; write 4–6 more plausible plain-language paragraphs (medically conservative, no dosing advice).
//   Video transcript: ≥8 lines including 0:58 "Breathe in through your nose." and 1:12 "Sit tall and raise both arms slowly."; metaLine "4 min 30 s · KIRVANA Care Team · Reviewed by Dr. Priya Raman"; description = S-17 copy.

// data/prefs/ReadingPrefsRepository.kt
interface ReadingPrefsRepository { val textSize: Flow<TextSize>; suspend fun setTextSize(size: TextSize) }
class DataStoreReadingPrefs(context: Context) : ReadingPrefsRepository   // preferencesDataStore("reading_prefs"), key "text_size"
class InMemoryReadingPrefs : ReadingPrefsRepository                       // for tests

// di/AppContainer.kt
class AppContainer(context: Context) { val clock: Clock = SystemClock; val session = SessionStore(); val auth: AuthRepository = MockAuthRepository(clock); val content: ContentRepository = MockContentRepository(); val readingPrefs: ReadingPrefsRepository = DataStoreReadingPrefs(context) }
fun CreationExtras.appContainer(): AppContainer = (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as KirvanaApp).container
```

### Navigation API (Phase 0 / Task 7) — package `com.example.kirvana.navigation`
```kotlin
object Routes {
  const val SPLASH = "splash"; const val WELCOME = "welcome"; const val TOUR = "tour"
  const val AUTH_GRAPH = "auth"; const val CREATE_ACCOUNT = "create_account"; const val LOGIN = "login"; const val EMAIL_SIGNUP = "email_signup"; const val PHONE = "phone"
  const val OTP = "otp/{channel}";            fun otp(channel: OtpChannel) = "otp/${channel.name}"
  const val FORGOT_PASSWORD = "forgot_password?email={email}"; fun forgotPassword(email: String = "") = "forgot_password?email=${Uri.encode(email)}"
  const val CHECK_EMAIL = "check_email/{email}"; fun checkEmail(email: String) = "check_email/${Uri.encode(email)}"
  const val PROFILE = "profile"
  const val LOCATION = "location"; const val CONSENT = "consent"; const val CONSENT_DETAIL = "consent_detail/{item}"; fun consentDetail(item: String) = "consent_detail/$item" // item ∈ hipaa|tips|research
  const val NOTIFICATIONS = "notifications"; const val ALL_SET = "all_set"
  const val HOME = "home"; const val CHECK = "check"; const val LEARN = "learn"; const val ACCOUNT = "account"
  const val ARTICLE = "article/{id}"; fun article(id: String) = "article/$id"
  const val VIDEO = "video/{id}"; fun video(id: String) = "video/$id"
  const val GALLERY = "gallery/{id}"; fun gallery(id: String) = "gallery/$id"
}
enum class MainTab(val route: String, val label: String) { HOME(Routes.HOME,"Home"), CHECK(Routes.CHECK,"Check"), LEARN(Routes.LEARN,"Learn"), ACCOUNT(Routes.ACCOUNT,"Account") }
  // icons resolved in KBottomNav: home, monitor_heart, local_library, person
// NavExt.kt
fun NavHostController.navigateToTab(tab: MainTab)         // popUpTo(Routes.HOME){saveState=true}; launchSingleTop; restoreState
fun NavHostController.enterMain(tab: MainTab = MainTab.HOME) // navigate(tab.route){ popUpTo(graph.id){ inclusive = true } } – clears onboarding
fun NavHostController.finishAuth()                          // navigate(Routes.PROFILE){ popUpTo(Routes.AUTH_GRAPH){ inclusive = true } }
// KirvanaRoot.kt: rememberNavController(); Scaffold(bottomBar = { if (currentRoute in MainTab routes) KBottomNav(...) }, snackbarHost) { NavHost(startDestination = Routes.SPLASH) { entryGraph(nav); authGraph(nav); profileGraph(nav); permissionsGraph(nav); mainGraph(nav); learnGraph(nav) } }
//   provides `LocalSnackbarHostState` (staticCompositionLocalOf<SnackbarHostState>) defined in navigation/KirvanaRoot.kt for screens to show snackbars.
// Graph builder signatures — each owned by exactly ONE track; Phase 0 creates stub versions using StubScreen(label, next buttons):
fun NavGraphBuilder.entryGraph(nav: NavHostController)        // SPLASH, WELCOME, TOUR               – Track A
fun NavGraphBuilder.authGraph(nav: NavHostController)         // navigation(route=AUTH_GRAPH, startDestination=CREATE_ACCOUNT){ CREATE_ACCOUNT, LOGIN, EMAIL_SIGNUP, PHONE, OTP, FORGOT_PASSWORD, CHECK_EMAIL } – Track B
fun NavGraphBuilder.profileGraph(nav: NavHostController)      // PROFILE                             – Track C
fun NavGraphBuilder.permissionsGraph(nav: NavHostController)  // LOCATION, CONSENT, CONSENT_DETAIL, NOTIFICATIONS, ALL_SET – Track C
fun NavGraphBuilder.mainGraph(nav: NavHostController)         // HOME, CHECK, ACCOUNT placeholders    – Phase 0 (final)
fun NavGraphBuilder.learnGraph(nav: NavHostController)        // LEARN, ARTICLE, VIDEO, GALLERY      – Track D
@Composable fun StubScreen(label: String, vararg actions: Pair<String, () -> Unit>)
```
Flow edges (the "→" in README): Splash(≤1.5s)→Welcome (popUpTo SPLASH inclusive). Welcome: Get started→TOUR, Log in→LOGIN. Tour: Skip / last Get started→CREATE_ACCOUNT. CreateAccount: Google/Apple→finishAuth(); email→EMAIL_SIGNUP; phone→PHONE; Log in→LOGIN. Login: Log in success→enterMain(HOME); Forgot→forgotPassword(email); Create account→CREATE_ACCOUNT (popUpTo LOGIN inclusive). EmailSignup: Create account→otp(EMAIL). Phone: Send code→otp(SMS). OTP: Continue→finishAuth(); Change number/email→popBackStack(). Forgot: Send→checkEmail(email); Back to log in→popBackStack(LOGIN,false). CheckEmail: close/Back to log in→popBackStack(LOGIN,false). Profile finish→LOCATION. Location (any choice)→CONSENT. Consent Continue→NOTIFICATIONS. Notifications (any)→ALL_SET. AllSet: Start heart risk check→enterMain(CHECK); Go to Home→enterMain(HOME). Learn list item→article/video/gallery by type.

### Parallelism rules
- Phase 0 (Tasks 1–7) is sequential and must be complete (app builds & runs through stubs) before Tracks start.
- Tracks A/B/C/D run in parallel; each track edits ONLY its own `feature/<x>/` package, its own graph file, its own tests, and may ADD (never edit) `res/drawable/ic_*.xml` vector icons. Need for a new shared component → put a private composable inside the feature package instead.
- Phase 3 (integration) runs after all tracks merge.
