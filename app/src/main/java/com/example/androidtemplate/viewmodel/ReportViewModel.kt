package com.example.androidtemplate.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.androidtemplate.model.DisasterReport
import com.example.androidtemplate.repository.AuthRepository
import com.example.androidtemplate.repository.ReportRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

sealed class ReportUiState {
    object Idle : ReportUiState()
    object Loading : ReportUiState()
    object Success : ReportUiState()
    data class Error(val message: String) : ReportUiState()
}

class ReportViewModel : ViewModel() {

    private val reportRepository = ReportRepository()
    private val authRepository = AuthRepository()

    private val _submitState = MutableLiveData<ReportUiState>(ReportUiState.Idle)
    val submitState: LiveData<ReportUiState> get() = _submitState

    private val _reports = MutableLiveData<List<DisasterReport>>(emptyList())
    val reports: LiveData<List<DisasterReport>> get() = _reports

    private val _loadingReports = MutableLiveData<Boolean>(false)
    val loadingReports: LiveData<Boolean> get() = _loadingReports

    private var reportsJob: Job? = null

    fun submitReport(
        disasterType: String,
        description: String,
        latitude: Double,
        longitude: Double
    ) {
        val currentUser = authRepository.getCurrentUser()
        if (currentUser == null) {
            _submitState.value = ReportUiState.Error("User not authenticated")
            return
        }

        _submitState.value = ReportUiState.Loading
        val report = DisasterReport(
            userId = currentUser.uid,
            disasterType = disasterType,
            description = description,
            latitude = latitude,
            longitude = longitude,
            timestamp = System.currentTimeMillis()
        )

        viewModelScope.launch {
            reportRepository.submitReport(report).collect { result ->
                result.onSuccess {
                    _submitState.value = ReportUiState.Success
                }.onFailure { exception ->
                    _submitState.value = ReportUiState.Error(
                        exception.message ?: "Failed to submit report"
                    )
                }
            }
        }
    }

    fun loadAllReports() {
        reportsJob?.cancel()
        _loadingReports.value = true
        reportsJob = viewModelScope.launch {
            reportRepository.getAllReports().collect { result ->
                _loadingReports.value = false
                result.onSuccess { reportList ->
                    _reports.value = reportList
                }.onFailure {
                    _reports.value = emptyList()
                }
            }
        }
    }

    fun resetSubmitState() {
        _submitState.value = ReportUiState.Idle
    }
}
