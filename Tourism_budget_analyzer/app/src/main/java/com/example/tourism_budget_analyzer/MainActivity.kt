package com.example.tourism_budget_analyzer

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.graphics.Color
import android.location.Location
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import com.example.tourism_budget_analyzer.databinding.ActivityMainBinding
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import com.github.mikephil.charting.utils.ColorTemplate
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var csvLoader: CSVLoader
    private lateinit var recommendationEngine: RecommendationEngine
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private val calculator = BudgetCalculator()

    private var plannedBudget: Double = 0.0
    private var travelers: Int = 1
    private var days: Int = 1
    private var currentLat: Double? = null
    private var currentLon: Double? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        csvLoader = CSVLoader(this)
        val destinations = csvLoader.loadDestinations()
        recommendationEngine = RecommendationEngine(destinations)

        checkLocationPermission()
        setupListeners()
    }

    private fun checkLocationPermission() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.ACCESS_FINE_LOCATION), 100)
        } else {
            getCurrentLocation()
        }
    }

    @SuppressLint("MissingPermission")
    private fun getCurrentLocation() {
        fusedLocationClient.lastLocation.addOnSuccessListener { location: Location? ->
            if (location != null) {
                currentLat = location.latitude
                currentLon = location.longitude
                binding.tvLocationStatus.text = "Location: Active (${String.format("%.2f", currentLat)}, ${String.format("%.2f", currentLon)})"
            } else {
                binding.tvLocationStatus.text = "Location: Using Default (Simulated)"
                // Fallback coordinates (e.g., Chennai) for simulation if GPS is off in emulator
                currentLat = 13.0827
                currentLon = 80.2707
            }
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 100 && grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            getCurrentLocation()
        }
    }

    private fun setupListeners() {
        binding.btnStartPlanning.setOnClickListener {
            binding.viewFlipper.displayedChild = 1
        }

        binding.btnCalculate.setOnClickListener {
            processCalculation()
        }

        binding.btnUpdateSpend.setOnClickListener {
            updateExpenseTracking()
        }

        binding.btnBack.setOnClickListener {
            binding.viewFlipper.displayedChild = 1
        }

        binding.btnHome.setOnClickListener {
            binding.viewFlipper.displayedChild = 0
        }

        binding.btnTryAgain.setOnClickListener {
            binding.viewFlipper.displayedChild = 1
        }
    }

    private fun processCalculation() {
        val budgetStr = binding.etBudget.text.toString()
        val travelersStr = binding.etTravelers.text.toString()
        val durationStr = binding.etDuration.text.toString()

        if (budgetStr.isEmpty() || travelersStr.isEmpty() || durationStr.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
            return
        }

        try {
            plannedBudget = budgetStr.toDouble()
            travelers = travelersStr.toInt()
            days = durationStr.toInt()
        } catch (e: Exception) {
            Toast.makeText(this, "Invalid numbers", Toast.LENGTH_SHORT).show()
            return
        }

        val selectedTypeId = binding.toggleType.checkedButtonId
        val type = when (selectedTypeId) {
            binding.btnHill.id -> "Hill"
            binding.btnBeach.id -> "Beach"
            binding.btnCity.id -> "City"
            else -> {
                Toast.makeText(this, "Select type", Toast.LENGTH_SHORT).show()
                return
            }
        }

        val results = recommendationEngine.recommend(plannedBudget, days, travelers, type, currentLat, currentLon)

        if (results.isNotEmpty()) {
            val (bestDest, totalCost) = results[0]
            showResults(bestDest, totalCost)
        } else {
            binding.viewFlipper.displayedChild = 3 // No Results
        }
    }

    private fun showResults(destination: Destination, totalCost: Double) {
        binding.tvDestName.text = destination.name
        binding.tvTotalCost.text = "Total Estimate: ₹${String.format("%.2f", totalCost)}"
        binding.tvRemainingBudget.text = "Budget Left: ₹${String.format("%.2f", plannedBudget)}"
        binding.etActualSpend.setText("0")

        setupPieChart(destination)
        binding.viewFlipper.displayedChild = 2 // Results
    }

    private fun setupPieChart(destination: Destination) {
        val breakdown = calculator.getBreakdown(destination, days, travelers)
        val entries = ArrayList<PieEntry>()

        breakdown.forEach { (label, value) ->
            entries.add(PieEntry(value.toFloat(), label))
        }

        val dataSet = PieDataSet(entries, "")
        dataSet.colors = ColorTemplate.MATERIAL_COLORS.toList()
        dataSet.valueTextSize = 12f
        dataSet.sliceSpace = 3f

        val data = PieData(dataSet)
        binding.pieChart.data = data
        binding.pieChart.centerText = "Cost %"
        binding.pieChart.setCenterTextSize(16f)
        binding.pieChart.description.isEnabled = false
        binding.pieChart.setHoleColor(Color.TRANSPARENT)
        binding.pieChart.animateY(1000)
        binding.pieChart.invalidate()
    }

    private fun updateExpenseTracking() {
        val actualSpendStr = binding.etActualSpend.text.toString()
        if (actualSpendStr.isNotEmpty()) {
            val actualSpend = actualSpendStr.toDouble()
            val remaining = plannedBudget - actualSpend
            binding.tvRemainingBudget.text = "Budget Left: ₹${String.format("%.2f", remaining)}"
            binding.tvRemainingBudget.setTextColor(if (remaining < 0) Color.RED else Color.parseColor("#1E293B"))
        }
    }
}
