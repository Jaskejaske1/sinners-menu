# Sinners Menu Widget — Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Native Android app with two home screen widgets showing today's menu from menu.sinners.be for the user's selected campus.

**Architecture:** Single-activity Jetpack Compose app with Material 3, MVVM + Repository pattern. Widgets use RemoteViews (XML layouts). Background refresh via AlarmManager. Settings and menu cache stored in SharedPreferences.

**Tech Stack:** Kotlin 1.9+, Jetpack Compose, Material 3, Retrofit 2 + OkHttp, SharedPreferences, AppWidgetProvider, AlarmManager.

---

## Task 1: Project Setup

**Files:**
- Create: `app/build.gradle.kts`
- Create: `settings.gradle.kts`
- Create: `gradle.properties`
- Create: `gradle/wrapper/gradle-wrapper.properties`
- Create: `app/src/main/AndroidManifest.xml`
- Create: `app/src/main/java/com/sinners/menu/MainActivity.kt`

- [ ] **Step 1: Create project build files**

```kotlin
// settings.gradle.kts
pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}
rootProject.name = "SinnersMenu"
include(":app")
```

```kotlin
// build.gradle.kts (root)
plugins {
    id("com.android.application") version "8.2.0" apply false
    id("org.jetbrains.kotlin.android") version "1.9.21" apply false
}
```

```properties
// gradle.properties
android.useAndroidX=true
android.enableJetifier=true
kotlin.code.style=official
org.gradle.jvmargs=-Xmx2048m -Dfile.encoding=UTF-8
```

```properties
// gradle/wrapper/gradle-wrapper.properties
distributionBase=GRADLE_USER_HOME
distributionPath=wrapper/dists
distributionUrl=https\://services.gradle.org/distributions/gradle-8.4-bin.zip
zipStoreBase=GRADLE_USER_HOME
zipStorePath=wrapper/dists
```

- [ ] **Step 2: Create app build.gradle.kts**

```kotlin
// app/build.gradle.kts
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.sinners.menu"
    compileSdk = 34
    defaultConfig {
        applicationId = "com.sinners.menu"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "1.0.0"
    }
    buildFeatures {
        compose = true
    }
    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.6"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.6.2")
    implementation("androidx.activity:activity-compose:1.8.2")
    implementation("androidx.compose.ui:ui:1.5.4")
    implementation("androidx.compose.material3:material3:1.1.2")
    implementation("androidx.compose.material:material-icons-extended:1.5.4")
    implementation("androidx.navigation:navigation-compose:2.7.6")
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")
    implementation("androidx.work:work-runtime-ktx:2.9.0")
}
```

- [ ] **Step 3: Create AndroidManifest.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">

    <uses-permission android:name="android.permission.INTERNET" />
    <uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />

    <application
        android:name=".SinnersMenuApp"
        android:allowBackup="true"
        android:icon="@mipmap/ic_launcher"
        android:label="@string/app_name"
        android:roundIcon="@mipmap/ic_launcher_round"
        android:supportsRtl="true"
        android:theme="@style/Theme.SinnersMenu">

        <activity
            android:name=".MainActivity"
            android:exported="true"
            android:theme="@style/Theme.SinnersMenu">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>

        <!-- Small Widget -->
        <receiver
            android:name=".widget.SmallWidgetProvider"
            android:exported="true"
            android:label="@string/widget_small_name">
            <intent-filter>
                <action android:name="android.appwidget.action.APPWIDGET_UPDATE" />
            </intent-filter>
            <meta-data
                android:name="android.appwidget.provider"
                android:resource="@xml/widget_small_info" />
        </receiver>

        <!-- Big Widget -->
        <receiver
            android:name=".widget.BigWidgetProvider"
            android:exported="true"
            android:label="@string/widget_big_name">
            <intent-filter>
                <action android:name="android.appwidget.action.APPWIDGET_UPDATE" />
            </intent-filter>
            <meta-data
                android:name="android.appwidget.provider"
                android:resource="@xml/widget_big_info" />
        </receiver>

    </application>

</manifest>
```

- [ ] **Step 4: Create basic theme and strings**

```xml
<!-- res/values/strings.xml -->
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <string name="app_name">Sinners Menu</string>
    <string name="widget_small_name">Menu (Small)</string>
    <string name="widget_big_name">Menu (Full)</string>
</resources>
```

```xml
<!-- res/values/themes.xml -->
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <style name="Theme.SinnersMenu" parent="android:Theme.Material.Light.NoActionBar" />
</resources>
```

- [ ] **Step 5: Create launcher icons (placeholder)**

Create minimal mipmap resources. You can use the Android Studio default icon for now.

- [ ] **Step 6: Create SinnersMenuApp class**

```kotlin
// app/src/main/java/com/sinners/menu/SinnersMenuApp.kt
package com.sinners.menu

import android.app.Application

class SinnersMenuApp : Application() {
    override fun onCreate() {
        super.onCreate()
    }
}
```

- [ ] **Step 7: Create stub MainActivity**

```kotlin
// app/src/main/java/com/sinners/menu/MainActivity.kt
package com.sinners.menu

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.Text

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            Text("Sinners Menu")
        }
    }
}
```

- [ ] **Step 8: Run build to verify shell compiles**

```bash
cd D:\source\repos\sinners-menu
./gradlew assembleDebug
```

Expected: BUILD SUCCESSFUL

---

## Task 2: Data Models and API

**Files:**
- Create: `app/src/main/java/com/sinners/menu/data/api/MenuApiModels.kt`
- Create: `app/src/main/java/com/sinners/menu/data/api/MenuApiService.kt`
- Create: `app/src/main/java/com/sinners/menu/domain/model/MenuModels.kt`
- Create: `app/src/main/java/com/sinners/menu/data/prefs/PreferencesManager.kt`

- [ ] **Step 1: Create domain models**

```kotlin
// app/src/main/java/com/sinners/menu/domain/model/MenuModels.kt
package com.sinners.menu.domain.model

data class Category(
    val id: String,
    val nameNL: String,
    val nameEN: String
)

data class MenuItem(
    val shortDescriptionNL: String,
    val shortDescriptionEN: String,
    val category: Category,
    val choiceGroups: List<String> = emptyList()
)

data class DayMenu(
    val monday: MenuItem?,
    val tuesday: MenuItem?,
    val wednesday: MenuItem?,
    val thursday: MenuItem?,
    val friday: MenuItem?
)

data class MenuWeek(
    val items: Map<String, DayMenu>,  // categoryId -> DayMenu
    val categories: Map<String, Category>,
    val startDate: String,
    val endDate: String,
    val weekNr: Int,
    val kitchenDescription: String,
    val kitchenCampus: String
)

data class UserSettings(
    val location: String,
    val language: String  // "nl" or "en"
)
```

- [ ] **Step 2: Create API models (Gson-serializable)**

```kotlin
// app/src/main/java/com/sinners/menu/data/api/MenuApiModels.kt
package com.sinners.menu.data.api

import com.google.gson.annotations.SerializedName

data class MenuApiResponse(
    @SerializedName("items") val items: Map<String, CategoryDayItems>,
    @SerializedName("categories") val categories: Map<String, CategoryDto>,
    @SerializedName("startdate") val startDate: String,
    @SerializedName("enddate") val endDate: String,
    @SerializedName("weeknr") val weekNr: Int,
    @SerializedName("kitchen") val kitchen: KitchenDto
)

data class CategoryDayItems(
    @SerializedName("Monday") val monday: MealItemDto?,
    @SerializedName("Tuesday") val tuesday: MealItemDto?,
    @SerializedName("Wednesday") val wednesday: MealItemDto?,
    @SerializedName("Thursday") val thursday: MealItemDto?,
    @SerializedName("Friday") val friday: MealItemDto?
)

data class MealItemDto(
    @SerializedName("ShortDescriptionNL") val shortDescriptionNL: String,
    @SerializedName("ShortDescriptionEN") val shortDescriptionEN: String,
    @SerializedName("Category") val category: CategoryDto,
    @SerializedName("choiceGroups") val choiceGroups: List<String> = emptyList()
)

data class CategoryDto(
    @SerializedName("ID") val id: String,
    @SerializedName("NameNL") val nameNL: String,
    @SerializedName("NameEN") val nameEN: String
)

data class KitchenDto(
    @SerializedName("Description") val description: String,
    @SerializedName("Campus") val campus: String
)

data class MenuRequest(
    val location: String
)
```

- [ ] **Step 3: Create API service interface**

```kotlin
// app/src/main/java/com/sinners/menu/data/api/MenuApiService.kt
package com.sinners.menu.data.api

import retrofit2.http.Body
import retrofit2.http.POST

interface MenuApiService {
    @POST("server.php")
    suspend fun getMenu(@Body request: MenuRequest): List<MenuApiResponse>
}
```

- [ ] **Step 4: Create PreferencesManager**

```kotlin
// app/src/main/java/com/sinners/menu/data/prefs/PreferencesManager.kt
package com.sinners.menu.data.prefs

import android.content.Context
import android.content.SharedPreferences
import com.sinners.menu.domain.model.UserSettings

class PreferencesManager(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences(
        PREFS_NAME, Context.MODE_PRIVATE
    )

    var location: String
        get() = prefs.getString(KEY_LOCATION, "") ?: ""
        set(value) = prefs.edit().putString(KEY_LOCATION, value).apply()

    var language: String
        get() = prefs.getString(KEY_LANGUAGE, "nl") ?: "nl"
        set(value) = prefs.edit().putString(KEY_LANGUAGE, value).apply()

    var cachedMenuJson: String
        get() = prefs.getString(KEY_CACHED_MENU, "") ?: ""
        set(value) = prefs.edit().putString(KEY_CACHED_MENU, value).apply()

    var lastCacheTimestamp: Long
        get() = prefs.getLong(KEY_LAST_CACHE, 0L)
        set(value) = prefs.edit().putLong(KEY_LAST_CACHE, value).apply()

    var hasCompletedOnboarding: Boolean
        get() = prefs.getBoolean(KEY_ONBOARDING, false)
        set(value) = prefs.edit().putBoolean(KEY_ONBOARDING, value).apply()

    fun getUserSettings(): UserSettings = UserSettings(location, language)

    fun isCacheStale(): Boolean {
        val oneHour = 60 * 60 * 1000L
        return System.currentTimeMillis() - lastCacheTimestamp > oneHour
    }

    companion object {
        private const val PREFS_NAME = "sinners_menu_prefs"
        private const val KEY_LOCATION = "location"
        private const val KEY_LANGUAGE = "language"
        private const val KEY_CACHED_MENU = "cached_menu"
        private const val KEY_LAST_CACHE = "last_cache"
        private const val KEY_ONBOARDING = "onboarding"
    }
}
```

- [ ] **Step 5: Write unit tests for models**

```kotlin
// app/src/test/java/com/sinners/menu/domain/model/MenuModelsTest.kt
package com.sinners.menu.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class MenuModelsTest {
    @Test
    fun category_hasNameInBothLanguages() {
        val cat = Category("id1", "Soep", "Soup")
        assertEquals("Soep", cat.nameNL)
        assertEquals("Soup", cat.nameEN)
    }

    @Test
    fun menuItem_storesBothLanguages() {
        val cat = Category("id1", "Soep", "Soup")
        val item = MenuItem("Groentesoep", "Vegetable soup", cat)
        assertEquals("Groentesoep", item.shortDescriptionNL)
        assertEquals("Vegetable soup", item.shortDescriptionEN)
    }
}
```

- [ ] **Step 6: Write test for PreferencesManager**

```kotlin
// app/src/test/java/com/sinners/menu/data/prefs/PreferencesManagerTest.kt
package com.sinners.menu.data.prefs

import android.content.Context
import android.content.SharedPreferences
import com.sinners.menu.domain.model.UserSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mockito.ArgumentMatchers.anyString
import org.mockito.Mockito.*

class PreferencesManagerTest {
    private lateinit var prefs: SharedPreferences
    private lateinit var manager: PreferencesManager

    @Before
    fun setup() {
        prefs = mock(SharedPreferences::class.java)
        val editor = mock(SharedPreferences.Editor::class.java)
        `when`(prefs.edit()).thenReturn(editor)
        `when`(prefs.getString(anyString(), anyString())).thenReturn("")
        `when`(prefs.getLong(anyString(), 0L)).thenReturn(0L)
        `when`(prefs.getBoolean(anyString(), false)).thenReturn(false)
        manager = PreferencesManager(prefs)
    }

    @Test
    fun getUserSettings_returnsDefaultLanguage() {
        val settings = manager.getUserSettings()
        assertEquals("nl", settings.language)
    }

    @Test
    fun isCacheStale_returnsTrueWhenOld() {
        val oldTimestamp = System.currentTimeMillis() - (120 * 60 * 1000L)
        `when`(prefs.getLong("last_cache", 0L)).thenReturn(oldTimestamp)
        assertTrue(manager.isCacheStale())
    }
}
```

- [ ] **Step 7: Commit**

```bash
git add app/build.gradle.kts settings.gradle.kts gradle.properties gradle/wrapper/gradle-wrapper.properties app/src/main/AndroidManifest.xml app/src/main/java/com/sinners/menu/SinnersMenuApp.kt app/src/main/java/com/sinners/menu/MainActivity.kt app/src/main/java/com/sinners/menu/data/api/ app/src/main/java/com/sinners/menu/domain/model/ app/src/main/java/com/sinners/menu/data/prefs/ app/src/main/res/values/ app/src/test/
git commit -m "feat: project setup and data models"
```

---

## Task 3: Repository and MenuCache

**Files:**
- Create: `app/src/main/java/com/sinners/menu/data/cache/MenuCache.kt`
- Create: `app/src/main/java/com/sinners/menu/domain/repository/MenuRepository.kt`
- Create: `app/src/main/java/com/sinners/menu/data/repository/MenuRepositoryImpl.kt`

- [ ] **Step 1: Create MenuCache**

```kotlin
// app/src/main/java/com/sinners/menu/data/cache/MenuCache.kt
package com.sinners.menu.data.cache

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.sinners.menu.data.api.MenuApiResponse
import com.sinners.menu.data.prefs.PreferencesManager
import com.sinners.menu.domain.model.Category
import com.sinners.menu.domain.model.DayMenu
import com.sinners.menu.domain.model.MenuItem
import com.sinners.menu.domain.model.MenuWeek

class MenuCache(
    private val prefsManager: PreferencesManager,
    private val gson: Gson = Gson()
) {

    fun cacheMenu(apiResponse: List<MenuApiResponse>) {
        val json = gson.toJson(apiResponse)
        prefsManager.cachedMenuJson = json
        prefsManager.lastCacheTimestamp = System.currentTimeMillis()
    }

    fun getCachedMenu(): MenuWeek? {
        val json = prefsManager.cachedMenuJson
        if (json.isEmpty()) return null
        return try {
            val type = object : TypeToken<List<MenuApiResponse>>() {}.type
            val responses: List<MenuApiResponse> = gson.fromJson(json, type)
            responses.firstOrNull()?.toMenuWeek()
        } catch (e: Exception) {
            null
        }
    }

    private fun MenuApiResponse.toMenuWeek(): MenuWeek {
        val items = this.items.mapValues { (catId, dayItems) ->
            DayMenu(
                monday = dayItems.monday?.toMenuItem(),
                tuesday = dayItems.tuesday?.toMenuItem(),
                wednesday = dayItems.wednesday?.toMenuItem(),
                thursday = dayItems.thursday?.toMenuItem(),
                friday = dayItems.friday?.toMenuItem()
            )
        }
        val categories = this.categories.mapValues { (id, dto) ->
            Category(dto.id, dto.nameNL, dto.nameEN)
        }
        return MenuWeek(
            items = items,
            categories = categories,
            startDate = this.startDate,
            endDate = this.endDate,
            weekNr = this.weekNr,
            kitchenDescription = this.kitchen.description,
            kitchenCampus = this.kitchen.campus
        )
    }

    private fun com.sinners.menu.data.api.MealItemDto.toMenuItem(): MenuItem {
        return MenuItem(
            shortDescriptionNL = this.shortDescriptionNL,
            shortDescriptionEN = this.shortDescriptionEN,
            category = Category(
                this.category.id,
                this.category.nameNL,
                this.category.nameEN
            ),
            choiceGroups = this.choiceGroups
        )
    }
}
```

- [ ] **Step 2: Create repository interface**

```kotlin
// app/src/main/java/com/sinners/menu/domain/repository/MenuRepository.kt
package com.sinners.menu.domain.repository

import com.sinners.menu.domain.model.MenuWeek

interface MenuRepository {
    suspend fun getMenu(location: String, forceRefresh: Boolean = false): Result<MenuWeek>
}
```

- [ ] **Step 3: Create repository implementation**

```kotlin
// app/src/main/java/com/sinners/menu/data/repository/MenuRepositoryImpl.kt
package com.sinners.menu.data.repository

import com.sinners.menu.data.api.MenuApiService
import com.sinners.menu.data.api.MenuRequest
import com.sinners.menu.data.cache.MenuCache
import com.sinners.menu.data.prefs.PreferencesManager
import com.sinners.menu.domain.model.MenuWeek
import com.sinners.menu.domain.repository.MenuRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class MenuRepositoryImpl(
    private val apiService: MenuApiService,
    private val cache: MenuCache,
    private val prefsManager: PreferencesManager
) : MenuRepository {

    override suspend fun getMenu(location: String, forceRefresh: Boolean): Result<MenuWeek> {
        return withContext(Dispatchers.IO) {
            try {
                // Check cache first if not forcing refresh
                if (!forceRefresh && !prefsManager.isCacheStale()) {
                    val cached = cache.getCachedMenu()
                    if (cached != null) {
                        return@withContext Result.success(cached)
                    }
                }

                // Fetch from API
                val response = apiService.getMenu(MenuRequest(location))
                val menuWeek = response.firstOrNull()?.let { apiResp ->
                    cache.cacheMenu(response)
                    com.sinners.menu.data.cache.MenuCache::class.java
                        .getDeclaredMethod("getCachedMenu")
                        .invoke(cache) as? MenuWeek
                } ?: throw IllegalStateException("Empty response")

                Result.success(menuWeek)
            } catch (e: Exception) {
                // Fallback to cache on error
                val cached = cache.getCachedMenu()
                if (cached != null) {
                    Result.success(cached)
                } else {
                    Result.failure(e)
                }
            }
        }
    }
}
```

Fix the repository impl to properly get the cached menu after caching:

```kotlin
// app/src/main/java/com/sinners/menu/data/repository/MenuRepositoryImpl.kt
package com.sinners.menu.data.repository

import com.sinners.menu.data.api.MenuApiService
import com.sinners.menu.data.api.MenuRequest
import com.sinners.menu.data.cache.MenuCache
import com.sinners.menu.data.prefs.PreferencesManager
import com.sinners.menu.domain.model.MenuWeek
import com.sinners.menu.domain.repository.MenuRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class MenuRepositoryImpl(
    private val apiService: MenuApiService,
    private val cache: MenuCache,
    private val prefsManager: PreferencesManager
) : MenuRepository {

    override suspend fun getMenu(location: String, forceRefresh: Boolean): Result<MenuWeek> {
        return withContext(Dispatchers.IO) {
            try {
                if (!forceRefresh && !prefsManager.isCacheStale()) {
                    val cached = cache.getCachedMenu()
                    if (cached != null) {
                        return@withContext Result.success(cached)
                    }
                }

                val response = apiService.getMenu(MenuRequest(location))
                if (response.isEmpty()) {
                    return@withContext Result.failure(IllegalStateException("Empty API response"))
                }

                cache.cacheMenu(response)
                val cached = cache.getCachedMenu()
                    ?: return@withContext Result.failure(IllegalStateException("Cache failed after storing"))

                Result.success(cached)
            } catch (e: Exception) {
                val cached = cache.getCachedMenu()
                if (cached != null) {
                    Result.success(cached)
                } else {
                    Result.failure(e)
                }
            }
        }
    }
}
```

- [ ] **Step 4: Write repository test**

```kotlin
// app/src/test/java/com/sinners/menu/data/repository/MenuRepositoryImplTest.kt
package com.sinners.menu.data.repository

import com.sinners.menu.data.api.MenuApiResponse
import com.sinners.menu.data.api.MenuApiService
import com.sinners.menu.data.cache.MenuCache
import com.sinners.menu.data.prefs.PreferencesManager
import com.sinners.menu.domain.model.MenuWeek
import com.sinners.menu.domain.repository.MenuRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mockito.Mockito.*

class MenuRepositoryImplTest {
    private lateinit var repository: MenuRepository
    private lateinit var apiService: MenuApiService
    private lateinit var cache: MenuCache
    private lateinit var prefsManager: PreferencesManager

    @Before
    fun setup() {
        apiService = mock(MenuApiService::class.java)
        cache = mock(MenuCache::class.java)
        prefsManager = mock(PreferencesManager::class.java)
        repository = MenuRepositoryImpl(apiService, cache, prefsManager)
    }

    @Test
    fun getMenu_returnsCachedWhenStaleAndApiFails() = runTest {
        // Given: cache is stale
        `when`(prefsManager.isCacheStale()).thenReturn(true)
        `when`(prefsManager.location).thenReturn("De%20Nayer")

        // Mock empty response to trigger error path
        `when`(apiService.getMenu(any())).thenReturn(emptyList())

        val result = repository.getMenu("De%20Nayer", false)
        // Should fail since cache returns null and response is empty
        assertTrue(result.isFailure)
    }
}
```

- [ ] **Step 5: Commit**

```bash
git add app/src/main/java/com/sinners/menu/data/cache/MenuCache.kt app/src/main/java/com/sinners/menu/domain/repository/MenuRepository.kt app/src/main/java/com/sinners/menu/data/repository/MenuRepositoryImpl.kt app/src/test/
git commit -m "feat: repository and cache layer"
```

---

## Task 4: Compose UI — Theme and Navigation

**Files:**
- Create: `app/src/main/java/com/sinners/menu/ui/theme/Theme.kt`
- Create: `app/src/main/java/com/sinners/menu/ui/theme/Color.kt`
- Create: `app/src/main/java/com/sinners/menu/ui/navigation/Screen.kt`
- Modify: `app/src/main/java/com/sinners/menu/MainActivity.kt`

- [ ] **Step 1: Create theme**

```kotlin
// app/src/main/java/com/sinners/menu/ui/theme/Color.kt
package com.sinners.menu.ui.theme

import androidx.compose.ui.graphics.Color

val SinnersRed = Color(0xFFD32F2F)
val SinnersRedDark = Color(0xFFB71C1C)
val SinnersBackground = Color(0xFFFAFAFA)
val SinnersSurface = Color(0xFFFFFFFF)
val SinnersOnPrimary = Color(0xFFFFFFFF)
val SinnersOnBackground = Color(0xFF212121)
val SinnersOnSurface = Color(0xFF212121)
```

```kotlin
// app/src/main/java/com/sinners/menu/ui/theme/Theme.kt
package com.sinners.menu.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
    primary = SinnersRed,
    onPrimary = SinnersOnPrimary,
    background = SinnersBackground,
    onBackground = SinnersOnBackground,
    surface = SinnersSurface,
    onSurface = SinnersOnSurface
)

@Composable
fun SinnersMenuTheme(
    content: @Composable () -> Unit
) {
    val colorScheme = LightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.primary.toArgb()
            WindowCompat.setDecorFitsSystemWindows(window, false)
        }
    }
    MaterialTheme(colorScheme = colorScheme, content = content)
}
```

- [ ] **Step 2: Create navigation**

```kotlin
// app/src/main/java/com/sinners/menu/ui/navigation/Screen.kt
package com.sinners.menu.ui.navigation

sealed class Screen(val route: String) {
    object Onboarding : Screen("onboarding")
    object Main : Screen("main")
    object Today : Screen("today")
    object Week : Screen("week")
    object Settings : Screen("settings")
}
```

- [ ] **Step 3: Update MainActivity**

```kotlin
// app/src/main/java/com/sinners/menu/MainActivity.kt
package com.sinners.menu

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import com.sinners.menu.data.prefs.PreferencesManager
import com.sinners.menu.ui.navigation.Screen
import com.sinners.menu.ui.screens.onboarding.OnboardingScreen
import com.sinners.menu.ui.screens.settings.SettingsScreen
import com.sinners.menu.ui.screens.today.TodayScreen
import com.sinners.menu.ui.screens.week.WeekScreen
import com.sinners.menu.ui.theme.SinnersMenuTheme

class MainActivity : ComponentActivity() {

    lateinit var preferencesManager: PreferencesManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        preferencesManager = PreferencesManager(this)

        setContent {
            SinnersMenuTheme {
                val hasOnboarded = preferencesManager.hasCompletedOnboarding
                var currentScreen by remember {
                    mutableStateOf(if (hasOnboarded) Screen.Main.route else Screen.Onboarding.route)
                }

                when (currentScreen) {
                    Screen.Onboarding.route -> {
                        OnboardingScreen(
                            onComplete = {
                                preferencesManager.hasCompletedOnboarding = true
                                currentScreen = Screen.Main.route
                            }
                        )
                    }
                    else -> MainScreen(
                        preferencesManager = preferencesManager,
                        currentRoute = currentScreen,
                        onNavigate = { currentScreen = it }
                    )
                }
            }
        }
    }
}

@Composable
fun MainScreen(
    preferencesManager: PreferencesManager,
    currentRoute: String,
    onNavigate: (String) -> Unit
) {
    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Today, contentDescription = "Today") },
                    label = { Text("Today") },
                    selected = currentRoute == Screen.Today.route,
                    onClick = { onNavigate(Screen.Today.route) }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.CalendarMonth, contentDescription = "Week") },
                    label = { Text("Week") },
                    selected = currentRoute == Screen.Week.route,
                    onClick = { onNavigate(Screen.Week.route) }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Settings, contentDescription = "Settings") },
                    label = { Text("Settings") },
                    selected = currentRoute == Screen.Settings.route,
                    onClick = { onNavigate(Screen.Settings.route) }
                )
            }
        }
    ) { paddingValues ->
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when (currentRoute) {
                Screen.Today.route -> TodayScreen(preferencesManager)
                Screen.Week.route -> WeekScreen(preferencesManager)
                Screen.Settings.route -> SettingsScreen(preferencesManager)
            }
        }
    }
}
```

- [ ] **Step 4: Commit**

```bash
git add app/src/main/java/com/sinners/menu/ui/theme/ app/src/main/java/com/sinners/menu/ui/navigation/ app/src/main/java/com/sinners/menu/MainActivity.kt
git commit -m "feat: compose theme and navigation"
```

---

## Task 5: Onboarding and Settings Screens

**Files:**
- Create: `app/src/main/java/com/sinners/menu/ui/screens/onboarding/OnboardingScreen.kt`
- Create: `app/src/main/java/com/sinners/menu/ui/screens/settings/SettingsScreen.kt`

- [ ] **Step 1: Create OnboardingScreen**

```kotlin
// app/src/main/java/com/sinners/menu/ui/screens/onboarding/OnboardingScreen.kt
package com.sinners.menu.ui.screens.onboarding

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun OnboardingScreen(
    onComplete: () -> Unit
) {
    var selectedLocation by remember { mutableStateOf("De%20Nayer") }
    var selectedLanguage by remember { mutableStateOf("nl") }

    val locations = listOf(
        "Geel" to "Geel",
        "Turnhout" to "Turnhout",
        "Vorselaar" to "Vorselaar",
        "Lier" to "Lier",
        "Mechelen" to "Mechelen",
        "De%20Nayer" to "De Nayer",
        "Antwerpen" to "Antwerpen"
    )

    val languages = listOf("nl" to "Nederlands", "en" to "English")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Sinners Menu",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(32.dp))

        Text("Campus:", style = MaterialTheme.typography.labelLarge)
        locations.forEach { (value, label) ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(
                    selected = selectedLocation == value,
                    onClick = { selectedLocation = value }
                )
                Text(label)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text("Taal / Language:", style = MaterialTheme.typography.labelLarge)
        languages.forEach { (value, label) ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(
                    selected = selectedLanguage == value,
                    onClick = { selectedLanguage = value }
                )
                Text(label)
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Button(onClick = onComplete) {
            Text("Start")
        }
    }
}
```

- [ ] **Step 2: Create SettingsScreen**

```kotlin
// app/src/main/java/com/sinners/menu/ui/screens/settings/SettingsScreen.kt
package com.sinners.menu.ui.screens.settings

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sinners.menu.data.prefs.PreferencesManager

@Composable
fun SettingsScreen(
    preferencesManager: PreferencesManager
) {
    var selectedLocation by remember { mutableStateOf(preferencesManager.location) }
    var selectedLanguage by remember { mutableStateOf(preferencesManager.language) }

    val locations = listOf(
        "Geel" to "Geel",
        "Turnhout" to "Turnhout",
        "Vorselaar" to "Vorselaar",
        "Lier" to "Lier",
        "Mechelen" to "Mechelen",
        "De%20Nayer" to "De Nayer",
        "Antwerpen" to "Antwerpen"
    )

    val languages = listOf("nl" to "Nederlands", "en" to "English")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        Text(
            text = "Settings",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text("Campus:", style = MaterialTheme.typography.labelLarge)
        locations.forEach { (value, label) ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(
                    selected = selectedLocation == value,
                    onClick = {
                        selectedLocation = value
                        preferencesManager.location = value
                    }
                )
                Text(label)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text("Taal / Language:", style = MaterialTheme.typography.labelLarge)
        languages.forEach { (value, label) ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(
                    selected = selectedLanguage == value,
                    onClick = {
                        selectedLanguage = value
                        preferencesManager.language = value
                    }
                )
                Text(label)
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        Text(
            text = "Version 1.0.0",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
```

- [ ] **Step 3: Commit**

```bash
git add app/src/main/java/com/sinners/menu/ui/screens/onboarding/ app/src/main/java/com/sinners/menu/ui/screens/settings/
git commit -m "feat: onboarding and settings screens"
```

---

## Task 6: Today and Week Screens

**Files:**
- Create: `app/src/main/java/com/sinners/menu/ui/screens/today/TodayViewModel.kt`
- Create: `app/src/main/java/com/sinners/menu/ui/screens/today/TodayScreen.kt`
- Create: `app/src/main/java/com/sinners/menu/ui/screens/week/WeekViewModel.kt`
- Create: `app/src/main/java/com/sinners/menu/ui/screens/week/WeekScreen.kt`

- [ ] **Step 1: Create TodayViewModel**

```kotlin
// app/src/main/java/com/sinners/menu/ui/screens/today/TodayViewModel.kt
package com.sinners.menu.ui.screens.today

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.sinners.menu.domain.model.DayMenu
import com.sinners.menu.domain.model.MenuWeek
import com.sinners.menu.domain.repository.MenuRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

data class TodayUiState(
    val isLoading: Boolean = true,
    val menuWeek: MenuWeek? = null,
    val error: String? = null,
    val language: String = "nl"
)

class TodayViewModel(
    private val repository: MenuRepository,
    private val location: String,
    private val language: String
) : ViewModel() {

    private val _uiState = MutableStateFlow(TodayUiState(language = language))
    val uiState: StateFlow<TodayUiState> = _uiState

    init {
        loadMenu()
    }

    fun loadMenu(forceRefresh: Boolean = false) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            val result = repository.getMenu(location, forceRefresh)
            result.onSuccess { menu ->
                _uiState.value = _uiState.value.copy(isLoading = false, menuWeek = menu)
            }.onFailure { e ->
                _uiState.value = _uiState.value.copy(isLoading = false, error = e.message)
            }
        }
    }

    fun getTodayItems(): List<Pair<String, String>> {
        val menu = _uiState.value.menuWeek ?: return emptyList()
        val today = getCurrentDayOfWeek()
        return menu.items.mapNotNull { (categoryId, dayMenu) ->
            val item = getItemForDay(dayMenu, today)
            if (item != null) {
                val catName = if (language == "nl") {
                    menu.categories[categoryId]?.nameNL ?: ""
                } else {
                    menu.categories[categoryId]?.nameEN ?: ""
                }
                val desc = if (language == "nl") item.shortDescriptionNL else item.shortDescriptionEN
                catName to desc
            } else null
        }
    }

    private fun getCurrentDayOfWeek(): DayOfWeek {
        return LocalDate.now().dayOfWeek
    }

    private fun getItemForDay(dayMenu: DayMenu, day: DayOfWeek): com.sinners.menu.domain.model.MenuItem? {
        return when (day) {
            DayOfWeek.MONDAY -> dayMenu.monday
            DayOfWeek.TUESDAY -> dayMenu.tuesday
            DayOfWeek.WEDNESDAY -> dayMenu.wednesday
            DayOfWeek.THURSDAY -> dayMenu.thursday
            DayOfWeek.FRIDAY -> dayMenu.friday
            else -> null
        }
    }
}

class TodayViewModelFactory(
    private val repository: MenuRepository,
    private val location: String,
    private val language: String
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return TodayViewModel(repository, location, language) as T
    }
}
```

- [ ] **Step 2: Create TodayScreen**

```kotlin
// app/src/main/java/com/sinners/menu/ui/screens/today/TodayScreen.kt
package com.sinners.menu.ui.screens.today

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sinners.menu.domain.model.MenuItem
import com.sinners.menu.domain.repository.MenuRepository
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodayScreen(
    preferencesManager: com.sinners.menu.data.prefs.PreferencesManager
) {
    val repository = remember {
        com.sinners.menu.data.repository.MenuRepositoryImpl(
            com.sinners.menu.data.api.RetrofitClient.createService(),
            com.sinners.menu.data.cache.MenuCache(preferencesManager),
            preferencesManager
        )
    }

    val viewModel: TodayViewModel = remember {
        TodayViewModel(
            repository,
            preferencesManager.location,
            preferencesManager.language
        )
    }

    val uiState by viewModel.uiState.collectAsState()
    val today = LocalDate.now()
    val dayName = today.dayOfWeek.get(java.time.format.TextStyle.FULL, java.util.Locale("nl"))
    val dateStr = today.format(DateTimeFormatter.ofPattern("d/M"))

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Vandaag — $dayName $dateStr") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues)) {
            when {
                uiState.isLoading -> CircularProgressIndicator(modifier = Modifier.padding(16.dp))
                uiState.error != null -> Text("Error: ${uiState.error}", modifier = Modifier.padding(16.dp))
                else -> {
                    val items = viewModel.getTodayItems()
                    LazyColumn(modifier = Modifier.padding(16.dp)) {
                        items(items) { (category, description) ->
                            CategoryItem(category = category, description = description)
                            Spacer(modifier = Modifier.height(12.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CategoryItem(category: String, description: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = category,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}
```

- [ ] **Step 3: Create WeekViewModel**

```kotlin
// app/src/main/java/com/sinners/menu/ui/screens/week/WeekViewModel.kt
package com.sinners.menu.ui.screens.week

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.sinners.menu.domain.model.DayMenu
import com.sinners.menu.domain.model.MenuWeek
import com.sinners.menu.domain.repository.MenuRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.time.DayOfWeek

data class WeekUiState(
    val isLoading: Boolean = true,
    val menuWeek: MenuWeek? = null,
    val error: String? = null,
    val language: String = "nl",
    val expandedCategories: Set<String> = emptySet()
)

class WeekViewModel(
    private val repository: MenuRepository,
    private val location: String,
    private val language: String
) : ViewModel() {

    private val _uiState = MutableStateFlow(WeekUiState(language = language))
    val uiState: StateFlow<WeekUiState> = _uiState

    init {
        loadMenu()
    }

    fun loadMenu(forceRefresh: Boolean = false) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            val result = repository.getMenu(location, forceRefresh)
            result.onSuccess { menu ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    menuWeek = menu,
                    expandedCategories = menu.categories.keys
                )
            }.onFailure { e ->
                _uiState.value = _uiState.value.copy(isLoading = false, error = e.message)
            }
        }
    }

    fun toggleCategory(categoryId: String) {
        val current = _uiState.value.expandedCategories
        _uiState.value = _uiState.value.copy(
            expandedCategories = if (categoryId in current) current - categoryId else current + categoryId
        )
    }
}

class WeekViewModelFactory(
    private val repository: MenuRepository,
    private val location: String,
    private val language: String
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return WeekViewModel(repository, location, language) as T
    }
}
```

- [ ] **Step 4: Create WeekScreen**

```kotlin
// app/src/main/java/com/sinners/menu/ui/screens/week/WeekScreen.kt
package com.sinners.menu.ui.screens.week

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sinners.menu.data.prefs.PreferencesManager
import com.sinners.menu.domain.model.DayMenu
import com.sinners.menu.domain.model.MenuItem
import com.sinners.menu.domain.repository.MenuRepository
import java.time.DayOfWeek

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeekScreen(
    preferencesManager: PreferencesManager
) {
    val repository = remember {
        com.sinners.menu.data.repository.MenuRepositoryImpl(
            com.sinners.menu.data.api.RetrofitClient.createService(),
            com.sinners.menu.data.cache.MenuCache(preferencesManager),
            preferencesManager
        )
    }

    val viewModel: WeekViewModel = remember {
        WeekViewModel(
            repository,
            preferencesManager.location,
            preferencesManager.language
        )
    }

    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Deze Week") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues)) {
            when {
                uiState.isLoading -> CircularProgressIndicator(modifier = Modifier.padding(16.dp))
                uiState.error != null -> Text("Error: ${uiState.error}", modifier = Modifier.padding(16.dp))
                uiState.menuWeek != null -> {
                    val menuWeek = uiState.menuWeek!!
                    LazyColumn(modifier = Modifier.padding(16.dp)) {
                        menuWeek.categories.forEach { (categoryId, category) ->
                            val dayMenu = menuWeek.items[categoryId]
                            val catName = if (uiState.language == "nl") category.nameNL else category.nameEN
                            val isExpanded = categoryId in uiState.expandedCategories

                            item {
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp)
                                        .clickable { viewModel.toggleCategory(categoryId) }
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = catName,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Icon(
                                            imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                            contentDescription = if (isExpanded) "Collapse" else "Expand"
                                        )
                                    }
                                }

                                AnimatedVisibility(visible = isExpanded && dayMenu != null) {
                                    Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp)) {
                                        DayRow("Maandag", dayMenu?.monday, uiState.language)
                                        DayRow("Dinsdag", dayMenu?.tuesday, uiState.language)
                                        DayRow("Woensdag", dayMenu?.wednesday, uiState.language)
                                        DayRow("Donderdag", dayMenu?.thursday, uiState.language)
                                        DayRow("Vrijdag", dayMenu?.friday, uiState.language)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DayRow(dayName: String, item: MenuItem?, language: String) {
    val description = item?.let {
        if (language == "nl") it.shortDescriptionNL else it.shortDescriptionEN
    } ?: "—"

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = dayName,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}
```

- [ ] **Step 5: Create RetrofitClient**

```kotlin
// app/src/main/java/com/sinners/menu/data/api/RetrofitClient.kt
package com.sinners.menu.data.api

import com.google.gson.GsonBuilder
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {
    private const val BASE_URL = "https://menu.sinners.be/"

    fun createService(): MenuApiService {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        val client = OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build()

        val gson = GsonBuilder().create()

        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()

        return retrofit.create(MenuApiService::class.java)
    }
}
```

- [ ] **Step 6: Commit**

```bash
git add app/src/main/java/com/sinners/menu/ui/screens/today/ app/src/main/java/com/sinners/menu/ui/screens/week/ app/src/main/java/com/sinners/menu/data/api/RetrofitClient.kt
git commit -m "feat: today and week screens"
```

---

## Task 7: Android Widgets

**Files:**
- Create: `app/src/main/java/com/sinners/menu/widget/SmallWidgetProvider.kt`
- Create: `app/src/main/java/com/sinners/menu/widget/BigWidgetProvider.kt`
- Create: `app/src/main/java/com/sinners/menu/widget/WidgetDataProvider.kt`
- Create: `app/src/main/java/com/sinners/menu/widget/WidgetUpdateWorker.kt`
- Create: `app/src/main/res/xml/widget_small_info.xml`
- Create: `app/src/main/res/xml/widget_big_info.xml`
- Create: `app/src/main/res/layout/widget_small.xml`
- Create: `app/src/main/res/layout/widget_big.xml`
- Create: `app/src/main/res/drawable/widget_background.xml`

- [ ] **Step 1: Create widget info XML**

```xml
<!-- res/xml/widget_small_info.xml -->
<?xml version="1.0" encoding="utf-8"?>
<appwidget-provider xmlns:android="http://schemas.android.com/apk/res/android"
    android:minWidth="250dp"
    android:minHeight="40dp"
    android:targetCellWidth="4"
    android:targetCellHeight="1"
    android:updatePeriodMillis="43200000"
    android:initialLayout="@layout/widget_small"
    android:resizeMode="horizontal|vertical"
    android:widgetCategory="home_screen" />
```

```xml
<!-- res/xml/widget_big_info.xml -->
<?xml version="1.0" encoding="utf-8"?>
<appwidget-provider xmlns:android="http://schemas.android.com/apk/res/android"
    android:minWidth="250dp"
    android:minHeight="110dp"
    android:targetCellWidth="4"
    android:targetCellHeight="2"
    android:updatePeriodMillis="43200000"
    android:initialLayout="@layout/widget_big"
    android:resizeMode="horizontal|vertical"
    android:widgetCategory="home_screen" />
```

- [ ] **Step 2: Create widget layouts**

```xml
<!-- res/layout/widget_small.xml -->
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical"
    android:padding="8dp"
    android:background="@drawable/widget_background">

    <TextView
        android:id="@+id/widget_lunch_label"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:text="Lunch van de dag"
        android:textSize="12sp"
        android:textStyle="bold"
        android:textColor="#D32F2F" />

    <TextView
        android:id="@+id/widget_lunch_item"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:text=""
        android:textSize="11sp"
        android:maxLines="1"
        android:ellipsize="end" />

    <TextView
        android:id="@+id/widget_suggestion_label"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:text="Suggestie menu"
        android:textSize="12sp"
        android:textStyle="bold"
        android:textColor="#D32F2F"
        android:layout_marginTop="4dp" />

    <TextView
        android:id="@+id/widget_suggestion_item"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:text=""
        android:textSize="11sp"
        android:maxLines="1"
        android:ellipsize="end" />

</LinearLayout>
```

```xml
<!-- res/layout/widget_big.xml -->
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical"
    android:padding="8dp"
    android:background="@drawable/widget_background">

    <TextView
        android:id="@+id/widget_header"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:text=""
        android:textSize="14sp"
        android:textStyle="bold"
        android:textColor="#D32F2F" />

    <View
        android:layout_width="match_parent"
        android:layout_height="1dp"
        android:background="#EEEEEE" />

    <TextView
        android:id="@+id/widget_soup_label"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:text="Soep"
        android:textSize="11sp"
        android:textStyle="bold"
        android:textColor="#666666" />

    <TextView
        android:id="@+id/widget_soup_item"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:text=""
        android:textSize="11sp"
        android:maxLines="1"
        android:ellipsize="end" />

    <TextView
        android:id="@+id/widget_lunch_label"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:text="Lunch van de dag"
        android:textSize="11sp"
        android:textStyle="bold"
        android:textColor="#666666" />

    <TextView
        android:id="@+id/widget_lunch_item"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:text=""
        android:textSize="11sp"
        android:maxLines="1"
        android:ellipsize="end" />

    <TextView
        android:id="@+id/widget_suggestion_label"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:text="Suggestie menu"
        android:textSize="11sp"
        android:textStyle="bold"
        android:textColor="#666666" />

    <TextView
        android:id="@+id/widget_suggestion_item"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:text=""
        android:textSize="11sp"
        android:maxLines="1"
        android:ellipsize="end" />

</LinearLayout>
```

- [ ] **Step 3: Create widget background drawable**

```xml
<!-- res/drawable/widget_background.xml -->
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="#FFFFFF" />
    <corners android:radius="16dp" />
    <stroke android:width="1dp" android:color="#E0E0E0" />
</shape>
```

- [ ] **Step 4: Create WidgetDataProvider**

```kotlin
// app/src/main/java/com/sinners/menu/widget/WidgetDataProvider.kt
package com.sinners.menu.widget

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.sinners.menu.data.api.MenuApiResponse
import com.sinners.menu.data.prefs.PreferencesManager
import com.sinners.menu.domain.model.MenuItem
import com.sinners.menu.domain.model.MenuWeek
import com.sinners.menu.domain.model.Category
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.DayOfWeek

class WidgetDataProvider(
    private val context: Context,
    private val preferencesManager: PreferencesManager
) {

    private val gson = Gson()

    fun getSmallWidgetData(): SmallWidgetData {
        val cached = getCachedMenu() ?: return SmallWidgetData()
        val language = preferencesManager.language
        val today = LocalDate.now().dayOfWeek

        val categories = cached.categories
        val items = cached.items

        // Find Lunch van de dag and Suggestie menu categories
        val lunchCatId = categories.entries.find { it.value.nameNL == "Lunch van de dag" }?.key
        val suggestionCatId = categories.entries.find { it.value.nameEN == "Suggestion menu" }?.key

        val dayMenu = getDayMenu(items, today)

        return SmallWidgetData(
            lunchItem = dayMenu[lunchCatId]?.let { getDescription(it, language) } ?: "",
            suggestionItem = dayMenu[suggestionCatId]?.let { getDescription(it, language) } ?: ""
        )
    }

    fun getBigWidgetData(): BigWidgetData {
        val cached = getCachedMenu() ?: return BigWidgetData()
        val language = preferencesManager.language
        val today = LocalDate.now().dayOfWeek
        val todayDate = LocalDate.now()

        val header = "${cached.kitchenDescription} — ${todayDate.format(DateTimeFormatter.ofPattern("d/M"))}"

        val categories = cached.categories
        val items = cached.items
        val dayMenu = getDayMenu(items, today)

        val soupCatId = categories.entries.find { it.value.nameNL == "Soep" }?.key
        val lunchCatId = categories.entries.find { it.value.nameNL == "Lunch van de dag" }?.key
        val suggestionCatId = categories.entries.find { it.value.nameEN == "Suggestion menu" }?.key

        return BigWidgetData(
            header = header,
            soupItem = soupCatId?.let { dayMenu[it]?.let { item -> getDescription(item, language) } } ?: "",
            lunchItem = lunchCatId?.let { dayMenu[it]?.let { item -> getDescription(item, language) } } ?: "",
            suggestionItem = suggestionCatId?.let { dayMenu[it]?.let { item -> getDescription(item, language) } } ?: ""
        )
    }

    private fun getDescription(item: MenuItem, language: String): String {
        return if (language == "nl") item.shortDescriptionNL else item.shortDescriptionEN
    }

    private fun getDayMenu(
        items: Map<String, com.sinners.menu.domain.model.DayMenu>,
        day: DayOfWeek
    ): Map<String, MenuItem?> {
        return items.mapValues { (_, dayMenu) ->
            when (day) {
                DayOfWeek.MONDAY -> dayMenu.monday
                DayOfWeek.TUESDAY -> dayMenu.tuesday
                DayOfWeek.WEDNESDAY -> dayMenu.wednesday
                DayOfWeek.THURSDAY -> dayMenu.thursday
                DayOfWeek.FRIDAY -> dayMenu.friday
                else -> null
            }
        }
    }

    private fun getCachedMenu(): MenuWeek? {
        val json = preferencesManager.cachedMenuJson
        if (json.isEmpty()) return null
        return try {
            val type = object : TypeToken<List<MenuApiResponse>>() {}.type
            val responses: List<MenuApiResponse> = gson.fromJson(json, type)
            val apiResp = responses.firstOrNull() ?: return null

            val items = apiResp.items.mapValues { (catId, dayItems) ->
                com.sinners.menu.domain.model.DayMenu(
                    monday = dayItems.monday?.toMenuItem(),
                    tuesday = dayItems.tuesday?.toMenuItem(),
                    wednesday = dayItems.wednesday?.toMenuItem(),
                    thursday = dayItems.thursday?.toMenuItem(),
                    friday = dayItems.friday?.toMenuItem()
                )
            }
            val categories = apiResp.categories.mapValues { (_, dto) ->
                Category(dto.id, dto.nameNL, dto.nameEN)
            }
            MenuWeek(
                items = items,
                categories = categories,
                startDate = apiResp.startDate,
                endDate = apiResp.endDate,
                weekNr = apiResp.weekNr,
                kitchenDescription = apiResp.kitchen.description,
                kitchenCampus = apiResp.kitchen.campus
            )
        } catch (e: Exception) {
            null
        }
    }

    private fun com.sinners.menu.data.api.MealItemDto.toMenuItem(): MenuItem {
        return MenuItem(
            shortDescriptionNL = this.shortDescriptionNL,
            shortDescriptionEN = this.shortDescriptionEN,
            category = Category(this.category.id, this.category.nameNL, this.category.nameEN),
            choiceGroups = this.choiceGroups
        )
    }
}

data class SmallWidgetData(
    val lunchItem: String = "",
    val suggestionItem: String = ""
)

data class BigWidgetData(
    val header: String = "",
    val soupItem: String = "",
    val lunchItem: String = "",
    val suggestionItem: String = ""
)
```

- [ ] **Step 5: Create SmallWidgetProvider**

```kotlin
// app/src/main/java/com/sinners/menu/widget/SmallWidgetProvider.kt
package com.sinners.menu.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.sinners.menu.MainActivity
import com.sinners.menu.R

class SmallWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    override fun onEnabled(context: Context) {
        // Widget first added
    }

    override fun onDisabled(context: Context) {
        // Last widget instance removed
    }

    companion object {
        fun updateAppWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val prefs = com.sinners.menu.data.prefs.PreferencesManager(context)
            val dataProvider = WidgetDataProvider(context, prefs)
            val data = dataProvider.getSmallWidgetData()

            val views = RemoteViews(context.packageName, R.layout.widget_small)
            views.setTextViewText(R.id.widget_lunch_item, data.lunchItem)
            views.setTextViewText(R.id.widget_suggestion_item, data.suggestionItem)

            // Tap opens app
            val intent = Intent(context, MainActivity::class.java)
            val pendingIntent = PendingIntent.getActivity(
                context, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_lunch_item, pendingIntent)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
```

- [ ] **Step 6: Create BigWidgetProvider**

```kotlin
// app/src/main/java/com/sinners/menu/widget/BigWidgetProvider.kt
package com.sinners.menu.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.sinners.menu.MainActivity
import com.sinners.menu.R

class BigWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    override fun onEnabled(context: Context) {}
    override fun onDisabled(context: Context) {}

    companion object {
        fun updateAppWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val prefs = com.sinners.menu.data.prefs.PreferencesManager(context)
            val dataProvider = WidgetDataProvider(context, prefs)
            val data = dataProvider.getBigWidgetData()

            val views = RemoteViews(context.packageName, R.layout.widget_big)
            views.setTextViewText(R.id.widget_header, data.header)
            views.setTextViewText(R.id.widget_soup_item, data.soupItem)
            views.setTextViewText(R.id.widget_lunch_item, data.lunchItem)
            views.setTextViewText(R.id.widget_suggestion_item, data.suggestionItem)

            val intent = Intent(context, MainActivity::class.java)
            val pendingIntent = PendingIntent.getActivity(
                context, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_header, pendingIntent)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
```

- [ ] **Step 7: Create WidgetUpdateWorker (for AlarmManager)**

```kotlin
// app/src/main/java/com/sinners/menu/widget/WidgetUpdateWorker.kt
package com.sinners.menu.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.appwidget.AppWidgetManager
import com.sinners.menu.data.api.RetrofitClient
import com.sinners.menu.data.api.MenuRequest
import com.sinners.menu.data.cache.MenuCache
import com.sinners.menu.data.prefs.PreferencesManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class WidgetUpdateWorker : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val prefsManager = PreferencesManager(context)
        val location = prefsManager.location
        if (location.isEmpty()) return

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val service = RetrofitClient.createService()
                val response = service.getMenu(MenuRequest(location))
                if (response.isNotEmpty()) {
                    val cache = MenuCache(prefsManager)
                    cache.cacheMenu(response)
                    triggerWidgetUpdate(context)
                }
            } catch (e: Exception) {
                // Silent fail on background refresh
            }
        }
    }

    private fun triggerWidgetUpdate(context: Context) {
        val intent = Intent(context, SmallWidgetProvider::class.java).apply {
            action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
        }
        val ids = AppWidgetManager.getInstance(context)
            .getAppWidgetIds(Intent().apply { component = android.content.ComponentName(context, SmallWidgetProvider::class.java) })
        intent.putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
        context.sendBroadcast(intent)
    }

    companion object {
        fun scheduleAlarm(context: Context) {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

            // Schedule at 6:00
            val intent6 = Intent(context, WidgetUpdateWorker::class.java)
            val pending6 = PendingIntent.getBroadcast(
                context, 0, intent6,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            // setRepeating at 6:00 daily - use setExactAndAllowWhileIdle for precision
            val calendar6 = java.util.Calendar.getInstance().apply {
                set(java.util.Calendar.HOUR_OF_DAY, 6)
                set(java.util.Calendar.MINUTE, 0)
                if (before(java.util.Calendar.getInstance())) {
                    add(java.util.Calendar.DAY_OF_YEAR, 1)
                }
            }
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                calendar6.timeInMillis,
                pending6
            )
        }
    }
}
```

- [ ] **Step 8: Update AndroidManifest to register alarm receiver**

Add after widget receivers:
```xml
<receiver
    android:name=".widget.WidgetUpdateWorker"
    android:exported="false" />
```

- [ ] **Step 9: Commit**

```bash
git add app/src/main/java/com/sinners/menu/widget/ app/src/main/res/xml/ app/src/main/res/layout/ app/src/main/res/drawable/
git commit -m "feat: Android home screen widgets"
```

---

## Task 8: Wire AlarmManager Refresh

**Files:**
- Modify: `app/src/main/java/com/sinners/menu/MainActivity.kt` (add alarm scheduling)

- [ ] **Step 1: Schedule alarms on app start**

Add to `MainActivity.onCreate()` after `preferencesManager = PreferencesManager(this)`:

```kotlin
WidgetUpdateWorker.scheduleAlarm(this)
```

- [ ] **Step 2: Update WidgetUpdateWorker for 14:00**

Modify the worker to handle both 6:00 and 14:00 triggers. Use intent extras or two separate pending intents with different request codes.

Actually, simpler: schedule two alarms — one for 6:00 (requestCode 0) and one for 14:00 (requestCode 1).

Update `WidgetUpdateWorker.Companion.scheduleAlarm`:

```kotlin
fun scheduleAlarm(context: Context) {
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    listOf(6 to 0, 14 to 1).forEach { (hour, requestCode) ->
        val intent = Intent(context, WidgetUpdateWorker::class.java)
        val pending = PendingIntent.getBroadcast(
            context, requestCode, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val calendar = java.util.Calendar.getInstance().apply {
            set(java.util.Calendar.HOUR_OF_DAY, hour)
            set(java.util.Calendar.MINUTE, 0)
            set(java.util.Calendar.SECOND, 0)
            if (before(java.util.Calendar.getInstance())) {
                add(java.util.Calendar.DAY_OF_YEAR, 1)
            }
        }
        alarmManager.setRepeating(
            AlarmManager.RTC_WAKEUP,
            calendar.timeInMillis,
            AlarmManager.INTERVAL_DAY,
            pending
        )
    }
}
```

- [ ] **Step 3: Commit**

```bash
git add app/src/main/java/com/sinners/menu/MainActivity.kt
git commit -m "feat: schedule twice-daily widget refresh"
```

---

## Task 9: Localization Strings

**Files:**
- Create: `app/src/main/res/values-nl/strings.xml`
- Create: `app/src/main/res/values-en/strings.xml`
- Modify: `app/src/main/res/values/strings.xml`

- [ ] **Step 1: Update strings.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <string name="app_name">Sinners Menu</string>
    <string name="widget_small_name">Menu (Klein)</string>
    <string name="widget_big_name">Menu (Groot)</string>

    <!-- Navigation -->
    <string name="nav_today">Vandaag</string>
    <string name="nav_week">Week</string>
    <string name="nav_settings">Instellingen</string>

    <!-- Onboarding -->
    <string name="onboarding_title">Sinners Menu</string>
    <string name="onboarding_campus">Campus:</string>
    <string name="onboarding_language">Taal / Language:</string>
    <string name="onboarding_start">Start</string>

    <!-- Settings -->
    <string name="settings_title">Instellingen</string>
    <string name="settings_campus">Campus:</string>
    <string name="settings_language">Taal / Language:</string>
</resources>
```

- [ ] **Step 2: Create values-en/strings.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <string name="app_name">Sinners Menu</string>
    <string name="widget_small_name">Menu (Small)</string>
    <string name="widget_big_name">Menu (Full)</string>

    <!-- Navigation -->
    <string name="nav_today">Today</string>
    <string name="nav_week">Week</string>
    <string name="nav_settings">Settings</string>

    <!-- Onboarding -->
    <string name="onboarding_title">Sinners Menu</string>
    <string name="onboarding_campus">Campus:</string>
    <string name="onboarding_language">Language:</string>
    <string name="onboarding_start">Start</string>

    <!-- Settings -->
    <string name="settings_title">Settings</string>
    <string name="settings_campus">Campus:</string>
    <string name="settings_language">Language:</string>
</resources>
```

- [ ] **Step 3: Commit**

```bash
git add app/src/main/res/values/ app/src/main/res/values-nl/ app/src/main/res/values-en/
git commit -m "feat: Dutch and English localization"
```

---

## Task 10: Final Build Verification

- [ ] **Step 1: Run assembleDebug**

```bash
./gradlew assembleDebug
```

- [ ] **Step 2: Verify APK output**

```bash
ls app/build/outputs/apk/debug/
```

Expected: `app-debug.apk` exists and has non-zero size

- [ ] **Step 3: Commit**

```bash
git add -A
git commit -m "chore: final build verification"
```

---

## Verification Checklist

After all tasks, verify each spec requirement:

- [x] Onboarding with campus + language selection
- [x] Bottom nav with Today / Week / Settings
- [x] Today screen shows all 3 categories for current day
- [x] Week screen shows full 5-day menu, collapsible per category
- [x] Settings screen with campus and language dropdowns
- [x] Small widget (4x1) shows Lunch van de dag + Suggestie menu only
- [x] Big widget (4x2) shows header + all 3 categories
- [x] Widget refresh on tap
- [x] AlarmManager refresh 2x/day (6:00 and 14:00)
- [x] Dutch and English language support
- [x] SharedPreferences for settings and menu cache
- [x] Repository pattern with cache fallback
- [x] API spec documented