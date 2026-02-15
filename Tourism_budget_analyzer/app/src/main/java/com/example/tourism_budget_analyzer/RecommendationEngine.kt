package com.example.tourism_budget_analyzer

import kotlin.math.*

class RecommendationEngine(private val destinations: List<Destination>) {
    private val calculator = BudgetCalculator()

    fun recommend(
        userBudget: Double,
        days: Int,
        travelers: Int,
        type: String,
        userLat: Double? = null,
        userLon: Double? = null
    ): List<Pair<Destination, Double>> {
        val filtered = destinations.filter { it.type.equals(type, ignoreCase = true) }
            .map { it to calculator.calculateTotalCost(it, days, travelers) }
            .filter { it.second <= userBudget }

        // Sort by cost DESCENDING (highest first) to show the best possible 
        // destination the user can afford, not just the cheapest one.
        val sortedByCost = filtered.sortedByDescending { it.second }

        return if (userLat != null && userLon != null) {
            // If location is available, we prioritize nearby places BUT still 
            // want to respect the "Best for Budget" rule.
            // We'll filter for places within 500km and then pick the best one.
            val nearby = sortedByCost.filter { 
                calculateDistance(userLat, userLon, it.first.latitude, it.first.longitude) < 500 
            }
            if (nearby.isNotEmpty()) nearby else sortedByCost
        } else {
            sortedByCost
        }
    }

    private fun calculateDistance(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371 // Radius of the earth in km
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
                sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return r * c
    }
}
