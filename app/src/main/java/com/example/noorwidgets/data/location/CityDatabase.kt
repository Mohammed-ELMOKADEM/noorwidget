package com.example.noorwidgets.data.location

import android.content.Context
import org.json.JSONArray

data class CityEntry(
    val name: String,
    val countryCode: String,
    val latitude: Double,
    val longitude: Double
)

object CityDatabase {

    @Volatile
    private var cachedCities: List<CityEntry>? = null

    fun loadCities(context: Context): List<CityEntry> {
        cachedCities?.let { return it }
        val jsonText = context.assets.open("cities.json").bufferedReader().use { it.readText() }
        val array = JSONArray(jsonText)
        val result = buildList(array.length()) {
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                add(
                    CityEntry(
                        name = obj.getString("name"),
                        countryCode = obj.getString("countryCode"),
                        latitude = obj.getDouble("lat"),
                        longitude = obj.getDouble("lon")
                    )
                )
            }
        }
        cachedCities = result
        return result
    }

    fun search(context: Context, query: String): List<CityEntry> {
        val all = loadCities(context)
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return all
        return all.filter {
            it.name.contains(trimmed, ignoreCase = true) ||
                it.countryCode.contains(trimmed, ignoreCase = true)
        }
    }

    fun defaultMethodForCountry(countryCode: String): String {
        return when (countryCode.uppercase()) {
            "MA" -> "MOROCCO_HABOUS"
            "SA" -> "UMM_AL_QURA"
            "EG" -> "EGYPTIAN"
            "TR" -> "TURKEY"
            "US", "CA" -> "NORTH_AMERICA"
            "PK", "IN", "BD" -> "KARACHI"
            "AE" -> "DUBAI"
            "QA" -> "QATAR"
            "KW" -> "KUWAIT"
            "SG", "MY", "ID" -> "SINGAPORE"
            else -> "MUSLIM_WORLD_LEAGUE"
        }
    }
}
