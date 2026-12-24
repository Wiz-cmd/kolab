# Kolab Android Frontend — "Rebuild It Better" Build Prompt

> **How to use this:** paste everything below the line into your coding agent
> (Claude Code / Cursor / Gemini / any agentic IDE) with the empty repo open.
> It is written as a complete, self-contained brief: it describes the *existing*
> product faithfully so the rebuild is recognisably the same app, then layers a
> prioritised list of upgrades so the result is materially better.

---

## 1. Your role & objective

You are a **senior Android engineer** specialising in Jetpack Compose, offline-first
architecture, and production hardening. Build a **native Android app called "Kolab"**
from scratch in this repository.

The app is a **creative-collaboration marketplace for the South African market**. It
connects **creatives** (models, photographers, videographers, 3D artists, stylists)
with **brands** who want to hire them. Core loop: *discover talent → request a collab →
agree a rate → fund an escrow-backed deal → chat safely → deliver → get paid*.

Deliver a **complete, compiling, installable Android app** (`assembleDebug` produces an
APK that installs and runs on a real device), with the same product surface as described
below but with the architecture, UX, accessibility and reliability upgrades in §11.

**Write real, production-shaped code — no TODOs, no stubs, no placeholder screens.**
Every screen listed must render with believable content, including with no backend
(see §10 Offline/Demo mode).

---

## 2. Target platform & hard constraints (must match)

| Item | Value |
| --- | --- |
| Language | Kotlin (latest stable, 2.1+) |
| UI | Jetpack Compose + Material 3 + Material Icons Extended |
| `namespace` | `com.example` |
| `applicationId` | `com.aistudio.kolab.creatives` |
| `minSdk` | 24 |
| `targetSdk` / `compileSdk` | 36 |
| Build | Gradle Kotlin DSL, version catalogue (`gradle/libs.versions.toml`), committed wrapper |
| JDK | 17+ (build must work headless via `./gradlew`, no Android Studio required) |
| Currency / locale | South African Rand, `en-ZA`, ZAR formatting (`R12 450,00`) |
| Networking | Retrofit + OkHttp + a JSON converter (Kotlinx Serialization **preferred**) |
| Images | Coil (`AsyncImage`), crossfade, memory+disk cache |
| Realtime | Socket.IO client for chat |
| Secure storage | `androidx.security-crypto` (EncryptedSharedPreferences) + Android Keystore |
| Biometrics | `androidx.biometric` |
| Push | Firebase Messaging (must build with the google-services plugin set to WARN so a missing `google-services.json` does not break the build) |
| Server base URL | Injected at build time as `BuildConfig.BASE_URL`, default `http://10.0.2.2:3000/api/`, overridable via **both** `-PKOLAB_BASE_URL=…` *and* the `KOLAB_BASE_URL` env var |

Use **only** open, non-GPL dependencies. Do not add a dependency you cannot justify.

---

## 3. Architecture

Build a **modular-by-feature, offline-first** app. The *original* app used a single
`MainActivity` + a manual `enum` navigation state machine + a hand-rolled service
locator and no local database. **The rebuild must be better** (see §11):

```
:app                  – Application, MainActivity (single activity), DI wiring, navigation host
:core:designsystem    – theme, colour tokens, typography, shared glass components
:core:model           – pure Kotlin domain models (no Android/network types)
:core:network         – Retrofit/OkHttp, interceptors, auth refresh, DTOs, error mapping
:core:database        – Room entities, DAOs, migrations  ← NEW (offline-first)
:core:data            – repositories; Room = single source of truth, network syncs into it
:feature:auth         – login, sign-up, social, account-created
:feature:home         – feed (Following / For You)
:feature:discover     – creator search & profiles
:feature:places       – hotspots + leaderboard
:feature:deals        – collab request, deal detail, escrow/status
:feature:chat         – E2EE chat
:feature:profile      – profile, portfolio, payouts, rate cards, analytics
:feature:settings     – security & privacy
```

**State pattern:** each feature exposes a `ViewModel` producing an immutable
`UiState` via `StateFlow`, collected with `collectAsStateWithLifecycle()`. Model
`Loading / Content / Empty / Error` as an explicit sealed type — **never** a bare
`Boolean isLoading` plus an empty list.

**DI:** use **Hilt** (or Koin if you must), not a mutable global object. Constructor-inject
repositories into ViewModels; scope the OkHttp client, `Retrofit`, database and
repositories as singletons.

**Navigation:** use **`androidx.navigation:navigation-compose`** with type-safe routes
(or a well-tested Compose Navigation 2.x graph). Support: auth graph → main graph
(bottom-nav destinations with per-tab state preservation) → detail destinations
(profile detail, deal detail, chat, settings) → results back. Preserve back-stack
correctness; the original had a hand-managed stack and lost state.

---

## 4. Design system — "Kolab Noir Glass"

The identity is **monochrome frosted glass on deep black**: pure B/W chrome, translucent
white panels, hairline light borders, generous corner radii. **Reproduce this exactly**,
and centralise every value as a design token (no magic numbers in screens).

### 4.1 Colour tokens (exact)

```kotlin
// Base
val PureBlack            = Color(0xFF000000)
val PureWhite            = Color(0xFFFFFFFF)
val OffWhite             = Color(0xFFF5F5F5)

// Text
val TextPrimary          = Color(0xFFE2E2E2)
val TextSecondary        = Color(0xFFA0A0A0)
val TextMuted            = Color(0xFF6E6E6E)

// Frosted surfaces (note: white @ low alpha — these are overlays, not solids)
val DarkSurface          = Color(0x0FFFFFFF)  // 6%  – panel
val CardBackground       = Color(0x17FFFFFF)  // 9%  – card
val SurfaceContainerHigh = Color(0x24FFFFFF)  // 14% – focused panel
val SurfaceContainerHighest = Color(0x33FFFFFF) // 20% – input
val DividerBorder        = Color(0x38FFFFFF)  // 22% – hairline glass edge
val OutlineVariant       = Color(0x4DFFFFFF)  // 30% – outline

// Accents (used sparingly)
val StarGold             = Color(0xFFFFD700)
val TrendGreen           = Color(0xFF4EBA6F)
val ErrorRed             = Color(0xFFFF5252)

// Backdrop
val GlassBaseTop         = Color(0xFF313131)
val GlassBaseMid         = Color(0xFF151515)
val GlassBaseBottom      = PureBlack
val GlassSheen           = Color(0x1AFFFFFF)
val GlassSpecular        = Color(0x66FFFFFF)
```

### 4.2 Backdrop & glass treatment

- **App backdrop:** a `Brush.linearGradient` from `GlassBaseTop → GlassBaseMid →
  GlassBaseBottom` (top-left → infinity), overlaid with a `Brush.radialGradient` sheen
  (`GlassSheen → transparent`, centre ≈ `Offset(160f, 0f)`, radius ≈ `1100f`) to fake
  "light through frosted glass". This is the base every translucent panel sits on.
- **Glass surface modifier:** `shadow(10.dp, ambient/spot = PureBlack)` → `clip(shape)` →
  `background(fill)` → `border(1.dp, DividerBorder, shape)`. Default shape
  `RoundedCornerShape(20.dp)`; cards 24.dp; buttons/pills 14.dp; toasts 28.dp.
- Use **real blur** where available (`Modifier.blur` / `graphicsLayer` RenderEffect on
  API 31+, graceful fallback below) so the frosted look is authentic, not just alpha.
- Material 3 `darkColorScheme` must map: `primary = PureWhite`, `onPrimary = PureBlack`,
  `background = PureBlack`, `surface = DarkSurface`, `outline = DividerBorder`,
  `error = ErrorRed`. Force `darkTheme = true`, `dynamicColor = false`.

### 4.3 Typography & motion

- Tight, modern type scale; display sizes with negative letter-spacing for the wordmark.
- Every interactive element gets a press animation (scale ~0.97) and a ripple/specular
  highlight. Use `spring` for sheet/notification entrances.
- Screen transitions: horizontal slide for auth ↔ auth, vertical slide+fade for
  auth → app, cross-fade for tab switches. Keep durations 200–450 ms.
- Respect **`reduce motion`** / animator duration scale where feasible.

### 4.4 Reusable components (build these once, use everywhere)

`KolabPrimaryButton` (with loading spinner state), `KolabSecondaryButton`,
`KolabIconButton`, `KolabTopBar`, `KolabBottomBar` (glass, 5 tabs), `GlassCard`,
`GlassChip`, `GlassPill`, `KolabShimmer` + `KolabSkeletons` (feed/discover/profile
loading), `KolabLikeButton` (animated), `KolabPressable` (press-scale wrapper),
`KolabTextField`, `KolabEmptyState`, `KolabErrorState` (with Retry),
`KolabInAppNotification` (top glass bubble), `KolabAvatar`, `KolabRating`, `KolabPrice`.

---

## 5. Screen-by-screen specification

Bottom navigation has **5 tabs**: `Home · Discover · Places · Create · Profile`, where
`Create` opens a **modal bottom sheet** rather than a tab destination.

### Auth
1. **Login** — wordmark "Kolab" + tagline "Creative professional suite"; glass form card;
   email + password fields (show/hide password); "Forgot Password?"; primary **Sign In**
   with in-button spinner; **"Explore the demo"** entry (see §10); OR divider; social
   buttons (Apple, Google, Instagram, X); footer link to Sign Up. Inline validation,
   IME "Done" submits, no pre-filled credentials.
2. **Sign Up** — name, email, password (strength hint), role selector (CREATIVE default),
   T&Cs checkbox, primary Create Account, social buttons, footer to Login, and an
   "Explore the demo" link.
3. **SocialAuthScreen** — shown for each provider; explains the flow, shows a spinner
   while completing, has a "Back to Login" affordance; handles the `configured=false`
   "not available yet" state gracefully.
4. **AccountCreatedScreen** — success animation, "Continue" → app.

### Home
- `KolabTopBar` (wordmark, current-location pill that opens `LocationPickerDialog`,
  notifications icon with unread badge).
- Segmented toggle **Following / For You**.
- Feed of posts: author row (avatar, name, location), image (16:9/4:5), actions
  (like — animated, comment/chat, share), caption, timestamp. Skeleton loaders while
  loading; empty state with a CTA; error state with retry; infinite scroll (Paging 3).
- Quick-action glass row: **New Post · Share moodboard · Find Collab · Browse creatives ·
  Hotspots · Shoot locations · My Deals · Active contracts**.

### Discover
- Debounced search field ("Search creators, models, locations…") that searches **both**
  creators and posts and shows grouped results + recent searches (persisted, clearable).
- Category chips: **All Creatives · Models · Photographers · Videographers · 3D Artists ·
  Stylists · …**.
- Creator cards: avatar, name, role, location, rating + review count, rate, `Follow`
  pill, `Request Collab` action. Tapping opens a **creator detail sheet** (bio,
  measurements where relevant, portfolio grid, followers, availability, rate card).
- Client-side filter/sort, skeletons, empty + error states.

### Places
- Toggle **List / Map** (map is optional/best-effort; do not block the screen if no
  maps key exists — degrade gracefully).
- Hotspot cards: image, name, city • province, rating, category badge
  (e.g. `BEST FOR STREET`), check-in count, **Check-in** button (optimistic + rollback),
  creator tip. Filter chips (ALL / category).
- **Province leaderboard**: rank, province, check-ins, trend arrow (up/steady/down).

### Create (bottom sheet)
- Two modes: **New Post** (image picker/upload, caption, category/tags, location) and
  **Find Collab / Request Collab** (target creative, project title, role required,
  proposed date, budget ZAR, notes). Validate budget ≥ 0 and format as ZAR.

### Profile
- Sub-tabs **My Studio** and **Public Profile**.
- Header: avatar, name, verified badge, role, location, bio, follower/following counts,
  edit action.
- **Studio & Payouts**: Available Balance (ZAR), "Next payout" date, **Withdraw Funds**
  (opens `WithdrawDialog`), profile views, engagement %, **Active Deals** list
  (campaign, type, status chip, amount, open-chat action).
- **Portfolio** grid (add/remove images), **Rate Cards** management (create/edit/delete),
  **Analytics** summary, **Verification** status + submit.
- Lock icon → **Security & Privacy**.

### Settings — Security & Privacy
- Change password (current + new, enforced server-side).
- **Two-factor auth**: setup (show secret + otpauth URI/QR), enable/disable with 6-digit code.
- **App lock**: toggle biometric lock; gate the whole app behind a `BiometricPrompt`
  (biometric *or* device credential), re-lock on background (`onStop`), on-screen
  "Unlock" fallback. Persist the enabled flag.
- **Log out of all devices**.
- **E2EE status** (keys published? fingerprint).
- **Sign out**.

### Chat (E2EE)
- Opened for a deal; header shows the peer + an **"End-to-end encrypted"** badge once
  both keys are published.
- Message list (mine right, theirs left), composer, send. Encrypted wire format §9.
- Decryption failure renders a **locked placeholder**, never a crash. No peer key →
  plaintext send with a visible "encrypted channel not ready" affordance.

### Overlays / cross-cutting
- **In-app notification bubble** (top, glass, animated, auto-dismiss ~3.5 s).
- **App-lock overlay** (blocks the app until unlocked).
- **Dialogs:** `WithdrawDialog`, `CollabRequestDialog`, `LocationPickerDialog`,
  report/block, confirmations.

---

## 6. Backend API surface the app must support

Assume the base is `BuildConfig.BASE_URL` (ending in `/api/`). Implement a typed Retrofit
interface covering **at least** these, grouped as shown:

- **Auth:** `POST auth/register`, `auth/login`, `auth/refresh`, `auth/logout`,
  `auth/logout-all`, `auth/change-password`, `auth/request-password-reset`,
  `auth/reset-password`, `auth/verify-email`, `auth/2fa/setup`, `auth/2fa/enable`,
  `auth/2fa/disable`.
- **Users:** `GET users` (role/location/search/take/skip), `GET users/me`,
  `GET users/{id}`, `PATCH users/me` (name, avatar, publicKey), `POST users/me/portfolio`,
  `POST|DELETE users/{id}/follow`, `GET users/{id}/followers`, `users/{id}/following`.
- **Posts:** `GET posts/feed` (search/category/tags), `GET posts/feed/for-you`,
  `GET posts/feed/for-you/public`, `POST posts`, `POST posts/{id}/like`,
  `POST posts/{id}/view`, `POST posts/{id}/collab-tap`, `DELETE posts/{id}`,
  `GET posts/interests/me`.
- **Deals:** `POST deals`, `GET deals`, `GET deals/{id}`, `PATCH deals/{id}/status`,
  `POST deals/{id}/dispute`, `POST deals/{id}/release`.
- **Messages:** `GET deals/{dealId}/messages`, `GET deals/{dealId}/messages/read`.
- **Hotspots:** `GET hotspots`, `GET hotspots/leaderboard`, `POST hotspots`,
  `POST hotspots/{id}/checkin`.
- **Withdrawals:** `POST withdrawals`, `GET withdrawals/me`.
- **Payments:** `GET payments/payfast/fund/{dealId}`, `GET payments/ozow/fund/{dealId}`.
- **Notifications:** `GET notifications`, `GET notifications/unread-count`,
  `PATCH notifications/read-all`, `PATCH notifications/{id}/read`,
  `POST notifications/devices`, `DELETE notifications/devices/{token}`.
- **Verification:** `GET verification/me`, `POST verification`.
- **Rate cards:** `GET|POST rate-cards`, `PATCH|DELETE rate-cards/{id}`.
- **Collections:** `GET|POST collections`, `POST collections/{id}/items`,
  `DELETE collections/{id}`.
- **Analytics:** `POST analytics`, `GET analytics/me`.
- **Alerts/saved searches:** `GET|POST searches`, `PATCH|DELETE searches/{id}`.
- **Reports:** `POST reports/user/{id}`, `POST reports/post/{id}`, `GET reports/me`.
- **Contracts:** `POST|GET contracts/deals/{dealId}`.
- **Uploads:** `POST uploads` (multipart, with progress), `GET uploads/presign`.
- **Social:** `GET social/{provider}/start`, `POST social/{provider}/exchange`.

Wrap every call in a typed result (`Success | HttpError(code,message) | NetworkFailure`).
**Distinguish connectivity failure from a real HTTP error** — this powers demo mode (§10).
Map HTTP error bodies (`{message}`) to user-facing text.

Realtime: Socket.IO at the API origin (strip trailing `/api`). Authenticate with the
bearer token in both the Socket.IO `auth` payload and the `Authorization` header.
Events: join/leave deal room, send message, read receipts, `newMessage`, `readReceipt`.

---

## 7. Auth, session & token handling

- Store **access token in memory only**; persist **refresh token + profile + E2EE public
  key** in EncryptedSharedPreferences (`AES256_SIV` keys, `AES256_GCM` values, master key
  in the non-exportable Keystore).
- Transparent refresh on `401` via an OkHttp `Authenticator`, **single-flight under a
  lock**; on refresh failure clear the session and return to Login.
- `clearTokens()` wipes the refresh token; `clearAll()` wipes profile + public key too.
- Deep link for social OAuth: `kolab://auth/callback?provider=…&code=…&state=…`
  (manifest intent-filter: scheme `kolab`, host `auth`, pathPrefix `/callback`), parsed
  into a callback and exchanged for tokens.
- Set `android:allowBackup="false"` (the Keystore master key is never backed up, so
  restored ciphertext would be undecryptable anyway).

---

## 8. Offline / Demo mode (first-class feature — not optional)

The original app was **hard-blocked at login whenever no backend was reachable**: it
required `POST /auth/login` → `GET /users/me` before rendering anything. Fix that
properly:

1. **Explicit "Explore the demo" entry** on Login and Sign-Up that opens a fully local
   session with **seeded, believable South African creative content** — creators
   (models/photographers/videographers/stylists/3D), feed posts, studios/gear,
   hotspots (Maboneng, V&A Waterfront, Umhlanga, Vilakazi St, Camps Bay…),
   province leaderboard, active deals, portfolio images, a ZAR balance.
2. **Automatic fallback:** if a real login/register fails *specifically due to
   connectivity* (timeout / unknown host / connection refused) — **not** a 401/400 —
   drop into the demo session and tell the user ("Backend offline — exploring in demo
   mode"). A wrong password must still fail normally.
3. Demo mode must make **every** screen usable: loaders resolve, search filters local
   data, follow/like/check-in/withdraw/create-deal/post all work locally (optimistic).
   Backend-only actions (2FA, change password, social) return a clear
   "needs a live backend" message — never a crash or a silent lie.
4. Persist the demo flag so relaunch restores the session; **Sign out** exits demo and
   returns to Login.
5. Make demo mode **unmistakable**: show a persistent *Demo* indicator, and never present
   sample data as if it were real.

---

## 9. E2EE chat — preserve this protocol exactly

Per install:
1. Generate an **EC P-256 (secp256r1)** keypair; store the private half in
   EncryptedSharedPreferences (Keystore-encrypted). It never leaves the device.
2. Publish the public key (SPKI DER, base64) via `PATCH users/me` (`publicKey`) whenever
   it changes.
3. Send: `secret = ECDH(myPrivate, peerPublic)` → HKDF-lite
   `HMAC-SHA256(secret, "kolab-e2ee-v1")` = 32-byte AES key → **AES-256-GCM**,
   128-bit tag, fresh 12-byte IV per message.
4. Wire format: `{"v":1,"iv":"<b64>","ct":"<b64>"}`. The backend relays opaque strings only.
5. Read: same derivation from `(myPrivate, senderPublic)`. GCM auth failure → `null` →
   locked placeholder.
6. Fallbacks: no peer key → plaintext send (clearly marked); decrypt failure → locked
   placeholder, never crash.

Document the known limits honestly: no forward secrecy, keys are per-install, server
still sees metadata.

---

## 10. THE UPGRADES — make it better than the original (ranked)

Implement **all P0/P1**; do P2 as far as time allows.

### P0 — Correctness & data safety
1. **Offline-first with Room.** The original had *no local database*: every screen showed
   skeletons then empty/partial content, and a cold start with no network was useless.
   Make **Room the single source of truth**; the UI reads from Room, network writes flow
   *into* Room, and a `Flow` drives the UI. Cache feed, creators, hotspots, deals,
   profile, portfolio. Add a **write queue** for like/follow/check-in/post so actions
   survive offline and replay on reconnect, with optimistic UI + rollback.
2. **Never represent money with `Double`/`Float`.** Use `BigDecimal`/`Decimal` end-to-end
   and a single ZAR formatter (`en-ZA`, `R12 450,00`). Disable withdrawal unless the
   amount is > 0, ≤ available balance, and valid to 2 decimals. Show the platform fee
   and the net amount before confirming. Treat server-provided balances as authoritative.
3. **Correct error taxonomy.** Distinguish network vs. auth (401) vs. validation (400/422)
   vs. server (5xx). Show actionable messages and a Retry where it makes sense — the
   original collapsed most failures into a generic toast.
4. **Pagination** on feed, discover and lists (Paging 3) instead of loading everything.
5. **Idempotent, non-lying actions.** Optimistic updates must reconcile with the server
   response and roll back on failure; show a retry affordance rather than silently
   dropping the action.

### P1 — UX, quality & maintainability
6. **First-class loading / empty / error states** for every list and every screen, with
   skeletons matching final layout (no layout jump).
7. **Accessibility**: `contentDescription` on all icons/images, `semantics` for custom
   components, ≥48 dp touch targets, correct headings, screen-reader-friendly grouping,
   colour contrast checked against the frosted surfaces, and no meaning conveyed by
   colour alone.
8. **Money & locale correctness**: ZAR everywhere, thousands separators, decimal comma,
   no hard-coded `R2,500 / hr` strings in mappers (the original hard-coded rates/ratings
   in its DTO→UI mappers — derive real values or model them explicitly).
9. **Real image pipeline**: camera/gallery picker, crop, compress, upload with progress,
   retry, and Coil caching; graceful permission handling.
10. **Search that ranks** and is truly debounced; persist recent searches; unify
    creator + post + location results.
11. **Motion & polish pass**: shared-element transitions where they add clarity,
    consistent motion tokens, no janky layout thrash, shimmer reserved for real waits.
12. **Design tokens everywhere** — no hard-coded colours/dimensions in screens; a single
    source of truth so restyling is one file.
13. **Testing**: unit tests for repositories/mappers/formatters, Compose UI tests for the
    critical flows (login, demo entry, feed, deal create, withdraw validation), and
    **Roborazzi screenshot tests** for the design system. Aim for meaningful coverage of
    money and auth paths.

### P2 — Platform & release readiness
14. **Release hardening**: enable R8/minify with keep rules, remove debug-only logging
    from release, enable Firebase App Check, and ship a **Baseline Profile** for startup
    and scroll jank.
15. **CI**: a GitHub Actions workflow that builds a debug APK on push (the original
    documented one — keep it working) plus lint + unit tests.
16. **Notifications done right**: FCM token registration, notification channels,
    deep-linking into the relevant deal/chat, and **no message bodies in push payloads**
    for E2EE channels.
17. **Analytics/telemetry** with a swappable interface and user-consent gating.
18. **i18n**: all user-facing strings in `strings.xml` (no hard-coded copy), ready for
    translation; correct pluralisation.
19. **Security review**: `network_security_config.xml` forbidding cleartext except an
    explicit dev allowlist; HTTPS-only in release; tokens never logged; only
    `MainActivity` exported; `FCMService` not exported.

### Anti-requirements — do NOT carry these defects forward
- ❌ No blocking login when the backend is down → demo/offline path required.
- ❌ No `Float`/`Double` for money.
- ❌ No global mutable service locator as the DI strategy.
- ❌ No hand-rolled `enum` navigation state machine with lost back-stack/state.
- ❌ No hard-coded fake rates/ratings/counts in DTO mappers.
- ❌ No hard-coded user-facing strings scattered in composables.
- ❌ No screen that shows a spinner forever, or an empty list with no explanation.
- ❌ No silent failure of a user action.
- ❌ No stale docs: the README must describe the app as it actually is.

---

## 11. Definition of done (acceptance criteria)

The build is complete when **all** of the following hold:

1. `./gradlew assembleDebug` succeeds headless (JDK 17+, no Android Studio) and produces
   `app/build/outputs/apk/debug/app-debug.apk`; `adb install -r` succeeds on a real
   device (API 24+).
2. With **no backend reachable**, tapping **"Explore the demo"** enters a fully usable
   app: Home, Discover, Places, Create and Profile all render seeded content, and
   follow / like / check-in / withdraw / create-deal / new-post all work locally.
3. With **no backend**, a real login attempt falls back to demo **only** on a connectivity
   error; a wrong password still reports "Incorrect email or password" when a backend
   *is* reachable.
4. Rotating/relaunching preserves the session; **Sign out** returns to Login and clears
   demo state.
5. Money is formatted as ZAR with correct separators; withdrawal validates amount > 0,
   ≤ balance, ≤ 2 decimals, and shows fee + net before confirming.
6. Every list has loading (skeleton) / empty / error(+Retry) states.
7. App lock works (biometric or device credential), re-locks on background.
8. E2EE chat: two accounts in the same deal show the encrypted badge, exchange messages,
   and a tampered/undecryptable message renders a locked placeholder (never a crash).
9. `./gradlew lint` and `./gradlew testDebugUnitTest` pass; screenshot tests cover the
   design-system components.
10. All user-facing strings live in `strings.xml`; no hard-coded colours/dimensions in
    feature screens.
11. The README matches reality and documents `-PKOLAB_BASE_URL`, the demo mode, and the
    E2EE limits.

---

## 12. Working style & deliverables

- **Plan first:** output a short build plan (modules, key classes, order of work), then
  implement it.
- **Incremental & compiling:** keep the project building at every step; commit in logical
  chunks with clear messages.
- **Explain trade-offs** briefly when you make a non-obvious call.
- **Deliver:** the full source tree, `gradle/libs.versions.toml`, the committed wrapper,
  an updated README, a CI workflow, and the built debug APK.
- **Do not** invent backend behaviour beyond the API surface in §6; if something is
  ambiguous, choose the safest UX (offline-capable, honest about limits) and note it.
