package be.jaspersavels.sinnersmenu.ui.screens.today

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import be.jaspersavels.sinnersmenu.data.api.RetrofitClient
import be.jaspersavels.sinnersmenu.data.cache.MenuCache
import be.jaspersavels.sinnersmenu.data.prefs.PreferencesManager
import be.jaspersavels.sinnersmenu.data.repository.MenuRepositoryImpl
import be.jaspersavels.sinnersmenu.domain.model.DayMenu
import be.jaspersavels.sinnersmenu.domain.model.MenuItem
import be.jaspersavels.sinnersmenu.domain.model.MenuWeek
import be.jaspersavels.sinnersmenu.domain.repository.MenuRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate

data class TodayUiState(
    val isLoading: Boolean = true,
    val menuWeek: MenuWeek? = null,
    val error: String? = null,
    val language: String = "nl",
    val dayName: String = "",
    val dateStr: String = ""
)

class TodayViewModel(
    private val repository: MenuRepository,
    private val location: String,
    private val language: String
) : ViewModel() {

    private val _uiState = MutableStateFlow(TodayUiState(language = language))
    val uiState: StateFlow<TodayUiState> = _uiState

    init {
        val today = LocalDate.now()
        val dayName = today.dayOfWeek.getDutchDayName()
        val dateStr = today.format(java.time.format.DateTimeFormatter.ofPattern("d/M"))
        _uiState.value = _uiState.value.copy(dayName = dayName, dateStr = dateStr)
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
        val today = LocalDate.now().dayOfWeek
        return menu.items.mapNotNull { (categoryId, dayMenu) ->
            val item = getItemForDay(dayMenu, today)
            if (item != null) {
                val catName = if (language == "nl") {
                    menu.categories[categoryId]?.nameNL ?: ""
                } else {
                    menu.categories[categoryId]?.nameEN ?: ""
                }
                val desc = if (language == "nl") {
                    item.shortDescriptionNL ?: ""
                } else {
                    item.shortDescriptionEN ?: item.shortDescriptionNL ?: ""
                }
                catName to desc
            } else null
        }
    }

    private fun getItemForDay(dayMenu: DayMenu, day: DayOfWeek): MenuItem? {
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

private fun DayOfWeek.getDutchDayName(): String = when (this) {
    DayOfWeek.MONDAY -> "maandag"
    DayOfWeek.TUESDAY -> "dinsdag"
    DayOfWeek.WEDNESDAY -> "woensdag"
    DayOfWeek.THURSDAY -> "donderdag"
    DayOfWeek.FRIDAY -> "vrijdag"
    else -> ""
}