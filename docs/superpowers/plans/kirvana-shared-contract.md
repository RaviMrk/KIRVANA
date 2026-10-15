# KIRVANA Android — Shared Contract (binding for every plan section)

Project root: `/Users/raviparmar/AndroidStudioProjects/KIRVANA` (fresh Android Studio template, Compose, single `:app` module).
Existing: package/namespace `com.example.kirvana`, AGP 9.4.1 (built-in Kotlin), Kotlin 2.2.10, Compose BOM 2026.02.01, minSdk 24, target/compile 37, version catalog `gradle/libs.versions.toml`.
Template files to replace: `app/src/main/java/com/example/kirvana/ui/theme/{Color,Theme,Type}.kt`, `MainActivity.kt`.

Design source (read-only reference): `/Users/raviparmar/Downloads/design_handoff_kirvana_android/`
- `README.md` (spec), `design/KIRVANA v2 Blue.dc.html` (canvas; open in Chrome), `compose/*.kt` (starter tokens, package `com.kirvana.ui.theme` → must be re-packaged to `com.example.kirvana.ui.theme`), `assets/doctor.webp`.
- Extracted per-screen copy: `docs/superpowers/plans/kirvana-screen-copy.txt` — ALL UI copy must be taken verbatim from here.

Goal: implement all 43 designed screens with **mock data only** — no network, no real Google/Apple/SMS/email backends. System permission dialogs (location, notifications) ARE real.

## Decisions (do not re-litigate)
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

## File layout (base `app/src/main/java/com/example/kirvana/`)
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

## Theme API (Phase 0 / Task 2)
`KColors.*` (exactly the README tokens incl. `InkDeep`), `KTypography` (M3 roles as in compose/Type.kt), `KTextExtras.{WelcomeHero, Wordmark, OtpDigit, ArticleLarge, ArticleXL}`, `Dimens.*`, `KShapes.{Input(16), Card(20), FeatureCard(28), Sheet(top 28), Pill}`, `KirvanaTheme { }`.
`ui/theme/Shadow.kt`: `enum class KShadow { Feature, BlueFeature, BottomNav, Small }` + `fun Modifier.kShadow(kind: KShadow, shape: Shape): Modifier` (uses `Modifier.dropShadow` from Compose 1.9+ `androidx.compose.ui.graphics.shadow.Shadow` with radius/offset/color from README; fallback `shadow(elevation, shape, ambientColor, spotColor)`).

## Component API (Phase 0 / Tasks 5–6) — package `com.example.kirvana.ui.components`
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

## Domain validation API (Phase 0 / Task 3) — package `com.example.kirvana.domain.validation`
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

## Data API (Phase 0 / Task 4)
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

## Navigation API (Phase 0 / Task 7) — package `com.example.kirvana.navigation`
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

## Parallelism rules
- Phase 0 (Tasks 1–7) is sequential and must be complete (app builds & runs through stubs) before Tracks start.
- Tracks A/B/C/D run in parallel; each track edits ONLY its own `feature/<x>/` package, its own graph file, its own tests, and may ADD (never edit) `res/drawable/ic_*.xml` vector icons. Need for a new shared component → put a private composable inside the feature package instead.
- Phase 3 (integration) runs after all tracks merge.
