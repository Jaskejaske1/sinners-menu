package be.jaspersavels.sinnersmenu.data.api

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
    @SerializedName("ShortDescriptionNL") val shortDescriptionNL: String?,
    @SerializedName("ShortDescriptionEN") val shortDescriptionEN: String?,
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
