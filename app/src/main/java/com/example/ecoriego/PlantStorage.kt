package com.example.ecoriego

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

object PlantStorage {

    private const val PREFS = "ecoriego"
    private const val KEY = "plants"

    fun savePlants(
        context: Context,
        plants: List<Plant>
    ) {

        val json = Gson().toJson(plants)

        context.getSharedPreferences(
            PREFS,
            Context.MODE_PRIVATE
        )
            .edit()
            .putString(KEY, json)
            .apply()
    }

    fun loadPlants(
        context: Context
    ): List<Plant> {

        val json =
            context.getSharedPreferences(
                PREFS,
                Context.MODE_PRIVATE
            )
                .getString(KEY, null)

        if (json == null)
            return emptyList()

        val type =
            object : TypeToken<List<Plant>>() {}.type

        return Gson().fromJson(json, type)
    }
}
