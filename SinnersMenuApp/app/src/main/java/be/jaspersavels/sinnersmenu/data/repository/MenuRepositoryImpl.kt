package be.jaspersavels.sinnersmenu.data.repository

import be.jaspersavels.sinnersmenu.data.api.MenuApiService
import be.jaspersavels.sinnersmenu.data.api.MenuRequest
import be.jaspersavels.sinnersmenu.data.cache.MenuCache
import be.jaspersavels.sinnersmenu.data.prefs.PreferencesManager
import be.jaspersavels.sinnersmenu.domain.model.MenuWeek
import be.jaspersavels.sinnersmenu.domain.repository.MenuRepository
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.ResponseBody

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

                val responseBody = apiService.getMenuRaw(MenuRequest(location))
                val responseText = responseBody.string()

                // Handle double-encoded JSON string (starts with ")
                val jsonText = if (responseText.startsWith("\"")) {
                    Gson().fromJson(responseText, String::class.java)
                } else {
                    responseText
                }

                val listType = object : TypeToken<List<be.jaspersavels.sinnersmenu.data.api.MenuApiResponse>>() {}.type
                val apiResponses: List<be.jaspersavels.sinnersmenu.data.api.MenuApiResponse> = Gson().fromJson(jsonText, listType)
                if (apiResponses.isEmpty()) {
                    val locationName = location.replace("%20", " ")
                    val nlMsg = "Geen menu beschikbaar voor $locationName."
                    val enMsg = "No menu available for $locationName."
                    return@withContext Result.failure(IllegalStateException("$nlMsg|$enMsg"))
                }

                cache.cacheMenu(apiResponses)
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
