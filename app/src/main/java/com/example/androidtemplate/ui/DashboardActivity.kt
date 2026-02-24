package com.example.androidtemplate.ui

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.androidtemplate.R
import com.example.androidtemplate.databinding.ActivityDashboardBinding
import com.example.androidtemplate.ui.adapters.ReportAdapter
import com.example.androidtemplate.viewmodel.ReportViewModel

class DashboardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDashboardBinding
    private val reportViewModel: ReportViewModel by viewModels()
    private lateinit var reportAdapter: ReportAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)

        setupRecyclerView()
        setupClickListeners()
        observeReports()
    }

    override fun onResume() {
        super.onResume()
        reportViewModel.loadAllReports()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_dashboard, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_logout -> {
                logout()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun setupRecyclerView() {
        reportAdapter = ReportAdapter()
        binding.recyclerReports.apply {
            layoutManager = LinearLayoutManager(this@DashboardActivity)
            adapter = reportAdapter
        }
    }

    private fun setupClickListeners() {
        binding.fabAddReport.setOnClickListener {
            startActivity(Intent(this, CreateReportActivity::class.java))
        }
    }

    private fun observeReports() {
        reportViewModel.loadingReports.observe(this) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        }

        reportViewModel.reports.observe(this) { reports ->
            reportAdapter.submitList(reports)
            binding.tvEmpty.visibility = if (reports.isEmpty()) View.VISIBLE else View.GONE
            binding.recyclerReports.visibility = if (reports.isEmpty()) View.GONE else View.VISIBLE
        }
    }

    private fun logout() {
        // Use AuthViewModel to sign out; navigate back to LoginActivity
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        com.google.firebase.auth.FirebaseAuth.getInstance().signOut()
        startActivity(intent)
        finish()
    }
}
