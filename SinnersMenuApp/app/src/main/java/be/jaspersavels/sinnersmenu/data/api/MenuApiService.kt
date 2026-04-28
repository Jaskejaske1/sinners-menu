package be.jaspersavels.sinnersmenu.data.api

import okhttp3.ResponseBody
import retrofit2.http.Body
import retrofit2.http.POST

interface MenuApiService {
    @POST("server.php")
    suspend fun getMenuRaw(@Body request: MenuRequest): ResponseBody
}
