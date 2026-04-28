# Sinners Menu Widget — Design Spec

**Date:** 2026-04-28
**Type:** Android native app with home screen widgets

---

## Overview

Native Android app that fetches daily menus from `menu.sinners.be/server.php` API and displays them via home screen widgets. Users configure their preferred campus and language in the app settings. Two widget sizes provide compact or detailed views of today's menu.

---

## Technology Stack

- **Language:** Kotlin 1.9+
- **UI:** Jetpack Compose (Material Design 3)
- **Min SDK:** 26 (Android 8.0)
- **Target SDK:** 34
- **Architecture:** MVVM with Repository pattern
- **Data layer:** Retrofit + OkHttp for API, SharedPreferences for settings + cached menu
- **Widget:** AppWidgetProvider + RemoteViews (widget UI in XML, not Compose)
- **Background refresh:** AlarmManager (2x/day at 06:00 and 14:00 local time)
- **DI:** Manual (no Hilt/Koin for simplicity)

---

## App Screens

### Onboarding (first launch only)

One-time setup shown on first launch (when no location is saved in SharedPreferences).

- Campus dropdown (all 7 locations)
- Language dropdown (Dutch / English)
- Save button → navigates to main app

### Bottom Navigation — 3 tabs

**Tab 1: Today**

- Shows today's items for all 3 categories
- If it's before noon, show Monday's menu (current day)
- Language matches user preference
- Pull-to-refresh

**Tab 2: Week**

- Full 5-day menu (Mon–Fri)
- Collapsible sections per category
- Language matches user preference

**Tab 3: Settings**

- Campus selector dropdown
- Language selector
- App version

**Note:** The number of menu categories varies by campus. The screens iterate over all available categories dynamically — no hardcoded category list.

---

## Widgets

### Small Widget (4x1)

- Shows 2 categories: **Lunch van de dag** + **Suggestie menu** (never soup)
- 1-line truncation per item
- Tap opens app
- Background refresh via AlarmManager 2x/day

### Big Widget (4x2)

- Header: `De Nayer — Di 28/4` (day in short Dutch format based on locale)
- All 3 categories: Soep, Lunch van de dag, Suggestie menu
- 1-line truncation per item
- Tap opens app
- Background refresh via AlarmManager 2x/day

### Refresh Logic

- On widget tap → refresh
- AlarmManager fires at 06:00 and 14:00 local time
- Widget reads from SharedPreferences cache
- If cache stale (>1hr), re-fetch from API

---

## API

**Endpoint:** `https://menu.sinners.be/server.php`
**Method:** POST
**Content-Type:** `application/json`

**Request body:**

```json
{"location":"<location_value>"}
```

**Locations (send as-is in request):**
Geel, Turnhout, Vorselaar, Lier, Mechelen, De%20Nayer, Antwerpen

**Response:** JSON array with one object containing `items`, `categories`, `startdate`, `enddate`, `weeknr`, `kitchen`.

---

## Data Models

- `MenuWeek` — contains items map, categories map, dates, week number
- `MenuItem` — ShortDescriptionNL, ShortDescriptionEN, Category, choiceGroups
- `Category` — ID, NameNL, NameEN
- `UserSettings` — location (String), language ("nl" | "en")

---

## File Structure

```
app/src/main/
  java/com/sinners/menu/
    MainActivity.kt
    data/
      api/MenuApiService.kt
      api/MenuApiModels.kt
      prefs/PreferencesManager.kt
      cache/MenuCache.kt
    domain/
      model/MenuModels.kt
      repository/MenuRepository.kt
    ui/
      screens/onboarding/OnboardingScreen.kt
      screens/today/TodayScreen.kt
      screens/week/WeekScreen.kt
      screens/settings/SettingsScreen.kt
      theme/Theme.kt
    widget/
      SmallWidgetProvider.kt
      BigWidgetProvider.kt
      WidgetDataProvider.kt
  res/
    layout/widget_small.xml
    layout/widget_big.xml
    drawable/widget_background.xml
    values/strings.xml
    values-nl/strings.xml
    values-en/strings.xml
  AndroidManifest.xml
```

---

## Refresh Strategy

1. Widget tap → Intent to AppWidgetProvider → trigger update
2. AlarmManager scheduled alarms at 06:00 and 14:00 → trigger widget update
3. On update: read location from SharedPreferences → fetch from API → cache result
4. Widget renders from cached SharedPreferences data

**Note:** The number of menu categories varies by campus. The app handles any number of categories dynamically — both the Today and Week screens iterate over `MenuWeek.categories` and `MenuWeek.items` as maps.

---

### Dynamic Category Support

The number of menu categories varies by campus:

| Campus | Categories |
|--------|------------|
| Geel | 6 (Soep, Salade, Lunch van de dag, Suggestie menu, Snack, Broodje van vandaag) |
| Turnhout | 5 (Soep, Suggestie menu, Veggie, Snack, Salade) |
| Vorselaar | 5 (Soep, Broodje van de week, Salade, Lunch van de dag, Snack) |
| Mechelen | 5 (Soep, Lunch van de dag, Suggestie menu, Pasta, Broodje van de week) |
| De Nayer | 3 (Soep, Lunch van de dag, Suggestie menu) |
| Antwerpen | 4 (Soep, Lunch van de dag, Suggestie menu, Salade) |
| Lier | Empty (no menu available) |

The app handles any number of categories dynamically. Both the Today and Week screens iterate over `MenuWeek.categories` and `MenuWeek.items` as maps, so no code changes are needed when adding/removing categories.
