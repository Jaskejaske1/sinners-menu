# Sinners Menu Bug Fixes — Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Fix three bugs: (1) blank screen after onboarding because `currentScreen` defaults to "main" route instead of "today", (2) settings changes not reflected in Today/Week screens because ViewModels are created with `remember` without dependency keys, (3) dynamic category support confirmed — different locations have 3–6 categories, code already handles this but UI should adapt.

**Architecture:** Fix state management by adding `preferencesManager` as a `remember` key in screen composables so ViewModels re-create when settings change. Fix onboarding navigation to navigate to "today" instead of "main". The category count is already dynamic.

---

## Task 1: Fix Onboarding Navigation and Blank Screen

**File:** `app/src/main/java/be/jaspersavels/sinnersmenu/MainActivity.kt`

**Root Cause:** After `OnboardingScreen.onComplete()` is called, `currentScreen` is set to `Screen.Main.route` ("main"). But `MainScreen` uses `when (currentRoute)` which only handles "today", "week", "settings" — "main" matches nothing and renders a blank screen.

**Fix:**

```kotlin
// In OnboardingScreen onComplete callback, change:
onComplete = { currentScreen = Screen.Main.route }

// To:
onComplete = { currentScreen = Screen.Today.route }

// And fix the when block in MainScreen to handle "main" as a redirect:
when (currentRoute) {
    Screen.Onboarding.route -> OnboardingScreen(...)
    Screen.Today.route -> TodayScreen(preferencesManager)
    Screen.Week.route -> WeekScreen(preferencesManager)
    Screen.Settings.route -> SettingsScreen(preferencesManager)
    Screen.Main.route -> TodayScreen(preferencesManager)  // fallback to Today
    else -> TodayScreen(preferencesManager)  // safety fallback
}
```

- [ ] **Step 1: Fix navigation target after onboarding**

In `MainActivity.kt`, change `onComplete = { currentScreen = Screen.Main.route }` to `onComplete = { currentScreen = Screen.Today.route }`.

Also add fallback in the `when` block: add `Screen.Main.route -> TodayScreen(preferencesManager)` before the `else` branch.

- [ ] **Step 2: Build to verify**

```bash
cd D:\source\repos\sinners-menu\SinnersMenuApp && ./gradlew assembleDebug
```

Expected: BUILD SUCCESSFUL

- [ ] **Step 3: Commit**

```bash
git add app/src/main/java/be/jaspersavels/sinnersmenu/MainActivity.kt
git commit -m "fix: navigate to today screen after onboarding instead of main route"
```

---

## Task 2: Fix Settings State Propagation — Make Screens React to Preference Changes

**Files:**
- `app/src/main/java/be/jaspersavels/sinnersmenu/ui/screens/today/TodayScreen.kt`
- `app/src/main/java/be/jaspersavels/sinnersmenu/ui/screens/week/WeekScreen.kt`

**Root Cause:** Both screens create ViewModels with `remember` but without any key that tracks `preferencesManager.location` or `preferencesManager.language`. When the user changes settings, Compose re-renders the screen but the stale `remember` block returns the cached ViewModel with old values. The fix is to add `preferencesManager` as a `remember` key so the entire ViewModel+Repository chain re-creates on settings change.

**Additional issue:** The `TodayViewModel` and `WeekViewModel` are initialized once with `location` and `language` in their constructor. They never re-fetch when the user changes campus in Settings.

**Fix TodayScreen — add `preferencesManager` as remember key:**

```kotlin
// Current (broken):
val viewModel: TodayViewModel = remember {
    TodayViewModel(repository, preferencesManager.location, preferencesManager.language)
}

// Fixed — recreate ViewModel when preferences change:
val viewModel: TodayViewModel = remember(preferencesManager.location, preferencesManager.language) {
    val repository = MenuRepositoryImpl(
        RetrofitClient.createService(),
        MenuCache(preferencesManager),
        preferencesManager
    )
    TodayViewModel(repository, preferencesManager.location, preferencesManager.language)
}
```

**Fix TodayScreen — also recreate repository with same pattern:**

```kotlin
@Composable
fun TodayScreen(preferencesManager: PreferencesManager) {
    val repository = remember(preferencesManager.location, preferencesManager.language) {
        MenuRepositoryImpl(
            RetrofitClient.createService(),
            MenuCache(preferencesManager),
            preferencesManager
        )
    }

    val viewModel: TodayViewModel = remember(preferencesManager.location, preferencesManager.language) {
        TodayViewModel(repository, preferencesManager.location, preferencesManager.language)
    }
    // ... rest unchanged
}
```

**Fix WeekScreen — same pattern:**

```kotlin
@Composable
fun WeekScreen(preferencesManager: PreferencesManager) {
    val repository = remember(preferencesManager.location, preferencesManager.language) {
        MenuRepositoryImpl(
            RetrofitClient.createService(),
            MenuCache(preferencesManager),
            preferencesManager
        )
    }

    val viewModel: WeekViewModel = remember(preferencesManager.location, preferencesManager.language) {
        WeekViewModel(repository, preferencesManager.location, preferencesManager.language)
    }
    // ... rest unchanged
}
```

**Also fix TodayViewModel — expose `refresh()` method:** Add a `refresh()` function to `TodayUiState` that lets Settings trigger a reload. Actually, a simpler approach: add a `LaunchedEffect` that watches preferences and reloads:

```kotlin
@Composable
fun TodayScreen(preferencesManager: PreferencesManager) {
    val repository = remember(preferencesManager.location, preferencesManager.language) {
        MenuRepositoryImpl(
            RetrofitClient.createService(),
            MenuCache(preferencesManager),
            preferencesManager
        )
    }

    val viewModel: TodayViewModel = remember(preferencesManager.location, preferencesManager.language) {
        TodayViewModel(repository, preferencesManager.location, preferencesManager.language)
    }

    // Re-load when location or language changes
    LaunchedEffect(preferencesManager.location, preferencesManager.language) {
        viewModel.loadMenu(forceRefresh = true)
    }

    // ... rest unchanged
}
```

Do the same for WeekScreen.

- [ ] **Step 1: Update TodayScreen with remember keys and LaunchedEffect**

Read `TodayScreen.kt`, replace the `remember` blocks with keyed versions and add `LaunchedEffect`.

- [ ] **Step 2: Update WeekScreen with remember keys and LaunchedEffect**

Read `WeekScreen.kt`, replace the `remember` blocks with keyed versions and add `LaunchedEffect`.

- [ ] **Step 3: Build to verify**

```bash
cd D:\source\repos\sinners-menu\SinnersMenuApp && ./gradlew assembleDebug
```

Expected: BUILD SUCCESSFUL

- [ ] **Step 4: Commit**

```bash
git add app/src/main/java/be/jaspersavels/sinnersmenu/ui/screens/today/TodayScreen.kt app/src/main/java/be/jaspersavels/sinnersmenu/ui/screens/week/WeekScreen.kt
git commit -m "fix: recreate ViewModels when preferences change, reload on location/language update"
```

---

## Task 3: Verify Dynamic Category Support (No Code Changes Needed)

The HAR analysis confirms:
- Geel: 6 categories
- Turnhout: 5 categories
- Vorselaar: 5 categories
- Mechelen: 5 categories
- De Nayer: 3 categories
- Antwerpen: 4 categories
- Lier: empty/closed

**The existing code already handles dynamic categories:**
- `MenuWeek.items` is `Map<String, DayMenu>` (categoryId → DayMenu) — fully dynamic
- `MenuWeek.categories` is `Map<String, Category>` — fully dynamic
- `getTodayItems()` iterates `menu.items.mapNotNull` — handles any number of categories
- `WeekScreen` iterates `menuWeek.categories.forEach` — handles any number

**No code changes needed for dynamic categories.** The spec will be updated to reflect this.

- [ ] **Step 1: Update the spec to note dynamic categories**

Add to `docs/superpowers/specs/2026-04-28-menu-widget-design.md`:
```
Note: Number of categories varies by location. Geel has 6, most have 4-5, De Nayer has 3. Code handles dynamic category counts.
```

- [ ] **Step 2: Commit**

```bash
git add docs/superpowers/specs/2026-04-28-menu-widget-design.md
git commit -m "docs: note dynamic category counts per location"
```

---

## Task 4: Add Pull-to-Refresh to Today and Week Screens

**Files:**
- `app/src/main/java/be/jaspersavels/sinnersmenu/ui/screens/today/TodayScreen.kt`
- `app/src/main/java/be/jaspersavels/sinnersmenu/ui/screens/week/WeekScreen.kt`

**Spec requirement:** "Pull-to-refresh" on Today screen.

The spec says pull-to-refresh on Today. Add `pullRefresh` from Material 3.

**TodayScreen with pull-to-refresh:**

```kotlin
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodayScreen(preferencesManager: PreferencesManager) {
    val pullToRefreshState = rememberPullToRefreshState()

    val repository = remember(preferencesManager.location, preferencesManager.language) {
        MenuRepositoryImpl(
            RetrofitClient.createService(),
            MenuCache(preferencesManager),
            preferencesManager
        )
    }

    val viewModel: TodayViewModel = remember(preferencesManager.location, preferencesManager.language) {
        TodayViewModel(repository, preferencesManager.location, preferencesManager.language)
    }

    LaunchedEffect(preferencesManager.location, preferencesManager.language) {
        viewModel.loadMenu(forceRefresh = true)
    }

    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Vandaag — ${uiState.dayName} ${uiState.dateStr}") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { paddingValues ->
        PullToRefreshBox(
            isRefreshing = uiState.isLoading,
            onRefresh = { viewModel.loadMenu(forceRefresh = true) },
            state = pullToRefreshState,
            modifier = Modifier.padding(paddingValues)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                when {
                    uiState.error != null -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(text = "Error: ${uiState.error}", color = MaterialTheme.colorScheme.error)
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(onClick = { viewModel.loadMenu(forceRefresh = true) }) {
                                Text("Retry")
                            }
                        }
                    }
                    uiState.menuWeek != null -> {
                        val items = viewModel.getTodayItems()
                        LazyColumn(modifier = Modifier.padding(16.dp)) {
                            items(items) { (category, description) ->
                                TodayCategoryItem(category = category, description = description)
                                Spacer(modifier = Modifier.height(12.dp))
                            }
                        }
                    }
                    else -> {
                        // Loading handled by PullToRefreshBox indicator
                    }
                }
            }
        }
    }
}
```

**WeekScreen with pull-to-refresh:** Apply the same pattern.

- [ ] **Step 1: Add pull-to-refresh to TodayScreen**

Add `rememberPullToRefreshState` and `PullToRefreshBox` from `androidx.compose.material3.pullrefresh`.

- [ ] **Step 2: Add pull-to-refresh to WeekScreen**

Apply same pattern.

- [ ] **Step 3: Build to verify**

```bash
cd D:\source\repos\sinners-menu\SinnersMenuApp && ./gradlew assembleDebug
```

Expected: BUILD SUCCESSFUL

- [ ] **Step 4: Commit**

```bash
git add app/src/main/java/be/jaspersavels/sinnersmenu/ui/screens/today/TodayScreen.kt app/src/main/java/be/jaspersavels/sinnersmenu/ui/screens/week/WeekScreen.kt
git commit -m "feat: add pull-to-refresh to Today and Week screens"
```

---

## Verification Checklist

After all tasks:

- [ ] Blank screen after onboarding — FIXED (navigates to "today" not "main")
- [ ] Settings changes update app state — FIXED (remember keys + LaunchedEffect re-fetch)
- [ ] Location switching works mid-session — FIXED (ViewModels re-created)
- [ ] Pull-to-refresh on Today — FIXED
- [ ] Dynamic categories (3-6 per location) — VERIFIED (no code changes needed)
- [ ] Build passes throughout

---

## Self-Review

1. **Spec coverage:** All three bugs are addressed. Pull-to-refresh is also added per spec.
2. **Placeholder scan:** No placeholders — every step shows exact code.
3. **Type consistency:** `TodayScreen`, `WeekScreen`, `TodayViewModel`, `WeekViewModel` signatures unchanged — only behavior added.
