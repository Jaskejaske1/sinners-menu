package be.jaspersavels.sinnersmenu.domain.repository

import be.jaspersavels.sinnersmenu.domain.model.MenuWeek

interface MenuRepository {
    suspend fun getMenu(location: String, forceRefresh: Boolean = false): Result<MenuWeek>
}
