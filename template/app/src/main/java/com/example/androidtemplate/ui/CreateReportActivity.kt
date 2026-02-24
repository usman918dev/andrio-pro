package com.example.androidtemplate.ui

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.androidtemplate.R
import com.example.androidtemplate.databinding.ActivityCreateReportBinding
import com.example.androidtemplate.viewmodel.ReportUiState
import com.example.androidtemplate.viewmodel.ReportViewModel
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.material.snackbar.Snackbar
import java.util.Locale

class CreateReportActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCreateReportBinding
    private val reportViewModel: ReportViewModel by viewModels()
    private lateinit var fusedLocationClient: FusedLocationProviderClient

    private var currentLatitude: Double? = null
    private var currentLongitude: Double? = null

    private val locationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fineGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] ?: false
        val coarseGranted = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] ?: false
        if (fineGranted || coarseGranted) {
            fetchLocation()
        } else {
            Snackbar.make(
                binding.root,
                R.string.error_location_failed,
                Snackbar.LENGTH_LONG
            ).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCreateReportBinding.inflate(layoutInflater)
        setContentView(binding.root)

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        setSupportActionBar(binding.toolbar)
        binding.toolbar.setNavigationOnClickListener { finish() }

        setupDisasterTypeDropdown()
        setupClickListeners()
        observeSubmitState()
    }

    private fun setupDisasterTypeDropdown() {
        val disasterTypes = resources.getStringArray(R.array.disaster_types)
        val adapter = android.widget.ArrayAdapter(
            this,
            android.R.layout.simple_dropdown_item_1line,
            disasterTypes
        )
        binding.actvDisasterType.setAdapter(adapter)
    }

    private fun setupClickListeners() {
        binding.btnFetchLocation.setOnClickListener {
            requestLocationPermission()
        }

        binding.btnSubmit.setOnClickListener {
            submitReport()
        }
    }

    private fun requestLocationPermission() {
        when {
            ContextCompat.checkSelfPermission(
                this, Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED -> {
                fetchLocation()
            }
            shouldShowRequestPermissionRationale(Manifest.permission.ACCESS_FINE_LOCATION) -> {
                AlertDialog.Builder(this)
                    .setTitle("Location Permission")
                    .setMessage(getString(R.string.permission_rationale))
                    .setPositiveButton("Grant") { _, _ ->
                        locationPermissionLauncher.launch(
                            arrayOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            )
                        )
                    }
                    .setNegativeButton("Cancel", null)
                    .show()
            }
            else -> {
                locationPermissionLauncher.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                )
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun fetchLocation() {
        binding.btnFetchLocation.isEnabled = false
        fusedLocationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
            .addOnSuccessListener { location ->
                binding.btnFetchLocation.isEnabled = true
                if (location != null) {
                    currentLatitude = location.latitude
                    currentLongitude = location.longitude
                    binding.tvLatitude.text = String.format(Locale.getDefault(), "%.6f", location.latitude)
                    binding.tvLongitude.text = String.format(Locale.getDefault(), "%.6f", location.longitude)
                    Snackbar.make(binding.root, R.string.msg_location_fetched, Snackbar.LENGTH_SHORT).show()
                } else {
                    Snackbar.make(binding.root, R.string.error_location_failed, Snackbar.LENGTH_LONG).show()
                }
            }
            .addOnFailureListener {
                binding.btnFetchLocation.isEnabled = true
                Snackbar.make(binding.root, R.string.error_location_failed, Snackbar.LENGTH_LONG).show()
            }
    }

    private fun submitReport() {
        val disasterType = binding.actvDisasterType.text?.toString()?.trim() ?: ""
        val description = binding.etDescription.text?.toString()?.trim() ?: ""

        binding.tilDisasterType.error = null
        binding.tilDescription.error = null

        var isValid = true

        if (disasterType.isEmpty()) {
            binding.tilDisasterType.error = getString(R.string.error_empty_type)
            isValid = false
        }

        if (description.isEmpty()) {
            binding.tilDescription.error = getString(R.string.error_empty_description)
            isValid = false
        }

        if (currentLatitude == null || currentLongitude == null) {
            Snackbar.make(binding.root, R.string.error_no_location, Snackbar.LENGTH_LONG).show()
            isValid = false
        }

        if (isValid) {
            reportViewModel.submitReport(
                disasterType = disasterType,
                description = description,
                latitude = currentLatitude!!,
                longitude = currentLongitude!!
            )
        }
    }

    private fun observeSubmitState() {
        reportViewModel.submitState.observe(this) { state ->
            when (state) {
                is ReportUiState.Idle -> showLoading(false)
                is ReportUiState.Loading -> showLoading(true)
                is ReportUiState.Success -> {
                    showLoading(false)
                    Snackbar.make(binding.root, R.string.msg_report_submitted, Snackbar.LENGTH_SHORT).show()
                    reportViewModel.resetSubmitState()
                    // Return to Dashboard after a brief delay
                    binding.root.postDelayed({ finish() }, 1200)
                }
                is ReportUiState.Error -> {
                    showLoading(false)
                    Snackbar.make(binding.root, state.message, Snackbar.LENGTH_LONG).show()
                    reportViewModel.resetSubmitState()
                }
            }
        }
    }

    private fun showLoading(isLoading: Boolean) {
        binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        binding.btnSubmit.isEnabled = !isLoading
        binding.btnFetchLocation.isEnabled = !isLoading
    }
}
