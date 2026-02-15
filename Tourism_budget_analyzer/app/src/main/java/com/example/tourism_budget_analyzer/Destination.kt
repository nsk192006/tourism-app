package com.example.tourism_budget_analyzer

data class Destination(
    val name: String,
    val type: String,
    val avgFlightCost: Double,
    val avgHotelPerDay: Double,
    val avgTransportPerDay: Double,
    val avgFoodPerDay: Double,
    val latitude: Double,
    val longitude: Double
)
