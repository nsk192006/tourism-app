package com.example.tourism_budget_analyzer

import android.content.Context
import java.io.BufferedReader
import java.io.InputStreamReader

class CSVLoader(private val context: Context) {
    fun loadDestinations(): List<Destination> {
        val destinations = mutableListOf<Destination>()
        try {
            val inputStream = context.assets.open("destinations.csv")
            val reader = BufferedReader(InputStreamReader(inputStream))
            reader.readLine() // Skip header
            var line: String?
            while (reader.readLine().also { line = it } != null) {
                val tokens = line!!.split(",")
                if (tokens.size >= 8) {
                    destinations.add(
                        Destination(
                            name = tokens[0],
                            type = tokens[1],
                            avgFlightCost = tokens[2].toDouble(),
                            avgHotelPerDay = tokens[3].toDouble(),
                            avgTransportPerDay = tokens[4].toDouble(),
                            avgFoodPerDay = tokens[5].toDouble(),
                            latitude = tokens[6].toDouble(),
                            longitude = tokens[7].toDouble()
                        )
                    )
                }
            }
            reader.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return destinations
    }
}
