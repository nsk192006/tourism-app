package com.example.tourism_budget_analyzer

class BudgetCalculator {
    fun calculateTotalCost(
        destination: Destination,
        days: Int,
        travelers: Int
    ): Double {
        val flightCost = destination.avgFlightCost
        val dailyCost = destination.avgHotelPerDay + destination.avgTransportPerDay + destination.avgFoodPerDay
        return (flightCost + (days * dailyCost)) * travelers
    }

    fun getBreakdown(destination: Destination, days: Int, travelers: Int): Map<String, Double> {
        return mapOf(
            "Flight" to destination.avgFlightCost * travelers,
            "Hotel" to destination.avgHotelPerDay * days * travelers,
            "Transport" to destination.avgTransportPerDay * days * travelers,
            "Food" to destination.avgFoodPerDay * days * travelers
        )
    }
}
