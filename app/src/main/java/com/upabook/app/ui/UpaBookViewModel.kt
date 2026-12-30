package com.upabook.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upabook.app.data.Property
import com.upabook.app.data.Repository
import com.upabook.app.data.Tenant
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AppUiState(
    val loading: Boolean = true,
    val signedIn: Boolean = false,
    val properties: List<Property> = emptyList(),
    val tenants: List<Tenant> = emptyList(),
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
            _state.update { it.copy(loading = false, properties = properties, tenants = tenants) }
        } catch (error: Throwable) {
            _state.update { it.copy(loading = false, error = error.message ?: "Could not load data") }
        }
    }
}
