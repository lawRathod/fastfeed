package com.lawrathod.fastfeed.ui.permissions

import android.content.Intent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lawrathod.fastfeed.util.PermissionChecker
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PermissionsViewModel @Inject constructor(
    private val permissionChecker: PermissionChecker
) : ViewModel() {

    private val _uiState = MutableStateFlow(PermissionsUiState())
    val uiState: StateFlow<PermissionsUiState> = _uiState

    fun refresh() {
        _uiState.value = PermissionsUiState(
            usageStatsGranted = permissionChecker.hasUsageStatsPermission(),
            notificationsGranted = permissionChecker.canPostNotifications()
        )
    }

    fun usageStatsSettingsIntent(): Intent = permissionChecker.usageStatsSettingsIntent()
    fun batteryOptimizationIntent(): Intent = permissionChecker.batteryOptimizationIntent()

    init {
        refresh()
    }
}

data class PermissionsUiState(
    val usageStatsGranted: Boolean = false,
    val notificationsGranted: Boolean = false
)
