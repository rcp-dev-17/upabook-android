package com.upabook.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upabook.app.data.Property
import com.upabook.app.data.Meter
import com.upabook.app.data.Repository
import com.upabook.app.data.Tenant
import com.upabook.app.data.WorkspacePlan
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AppUiState(
    val loading: Boolean = true,
    val signedIn: Boolean = false,
    val properties: List<Property> = emptyList(),
    val tenants: List<Tenant> = emptyList(),
    val meters: List<Meter> = emptyList(),
    val plan: WorkspacePlan? = null,
    val error: String? = null,
)

class UpaBookViewModel(private val repository: Repository = Repository()) : ViewModel() {
    private val _state = MutableStateFlow(AppUiState())
    val state: StateFlow<AppUiState> = _state

    init { refreshSession() }

    fun refreshSession() = viewModelScope.launch {
        _state.update { it.copy(loading = true, error = null) }
        try {
            val signedIn = repository.hasSession()
            _state.update { it.copy(loading = false, signedIn = signedIn) }
            if (signedIn) refreshData()
        } catch (error: Throwable) {
            _state.update { it.copy(loading = false, signedIn = false, error = error.message) }
        }
    }

    fun signIn(email: String, password: String) = viewModelScope.launch {
        _state.update { it.copy(loading = true, error = null) }
        try {
            repository.signIn(email, password)
            _state.update { it.copy(loading = false, signedIn = true) }
            refreshData()
        } catch (error: Throwable) {
            _state.update { it.copy(loading = false, error = error.message ?: "Sign-in failed") }
        }
    }

    fun signOut() = viewModelScope.launch {
        repository.signOut()
        _state.update { AppUiState(loading = false, signedIn = false) }
    }

    fun refreshData() = viewModelScope.launch {
        _state.update { it.copy(loading = true, error = null) }
        try {
            val properties = repository.properties()
            val tenants = repository.tenants()
            val plan = repository.plan()
            _state.update { it.copy(loading = false, properties = properties, tenants = tenants, plan = plan) }
        } catch (error: Throwable) {
            _state.update { it.copy(loading = false, error = error.message ?: "Could not load data") }
        }
    }

        fun loadMeters(unitId: String) = viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            try {
                val meters = repository.meters(unitId)
                _state.update { it.copy(loading = false, meters = meters) }
            } catch (error: Throwable) {
                _state.update { it.copy(loading = false, error = error.message ?: "Could not load meters") }
            }
        }

        fun recordPayment(tenancyId: String, date: String, amount: String) = viewModelScope.launch {
            val amountCentavos = (amount.toDoubleOrNull()?.times(100)?.toLong()) ?: 0L
            if (tenancyId.isBlank() || amountCentavos <= 0L) {
                _state.update { it.copy(error = "Enter a tenancy ID and amount") }
                return@launch
            }
            try {
                repository.recordPayment(tenancyId, date, amountCentavos, "cash")
                _state.update { it.copy(error = "Payment recorded") }
            } catch (error: Throwable) {
                _state.update { it.copy(error = error.message ?: "Payment failed") }
            }
        }

        fun loadMetersForProperty(propertyId: String) = viewModelScope.launch {
            try {
                val units = repository.units(propertyId)
                val meters = units.firstOrNull()?.let { repository.meters(it.id) } ?: emptyList()
                _state.update { it.copy(meters = meters) }
            } catch (error: Throwable) {
                _state.update { it.copy(error = error.message ?: "Could not load meters") }
            }
        }

        fun startTenancy(unitId: String, tenantName: String, date: String, rent: String, dueDay: String) = viewModelScope.launch {
            val rentCentavos = (rent.toDoubleOrNull()?.times(100)?.toLong()) ?: 0L
            val due = dueDay.toIntOrNull() ?: 0
            if (unitId.isBlank() || tenantName.isBlank() || rentCentavos <= 0L || due !in 1..31) {
                _state.update { it.copy(error = "Enter unit ID, tenant, rent, and due day") }
                return@launch
            }
            try {
                repository.startTenancy(unitId, tenantName, date, rentCentavos, due)
                refreshData()
            } catch (error: Throwable) {
                _state.update { it.copy(error = error.message ?: "Could not move tenant in") }
            }
        }

        fun moveOut(tenancyId: String, date: String) = viewModelScope.launch {
            try {
                repository.moveOut(tenancyId, date)
                refreshData()
            } catch (error: Throwable) {
                _state.update { it.copy(error = error.message ?: "Could not record move-out") }
            }
        }

        fun recordExpense(propertyId: String, date: String, description: String, amount: String) = viewModelScope.launch {
            val amountCentavos = (amount.toDoubleOrNull()?.times(100)?.toLong()) ?: 0L
            if (propertyId.isBlank() || description.isBlank() || amountCentavos <= 0L) {
                _state.update { it.copy(error = "Enter property, description, and amount") }
                return@launch
            }
            try {
                repository.recordExpense(propertyId, date, description, amountCentavos)
                _state.update { it.copy(error = "Expense recorded") }
            } catch (error: Throwable) {
                _state.update { it.copy(error = error.message ?: "Could not record expense") }
            }
        }
}
