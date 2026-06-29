package com.lawrathod.fastfeed.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lawrathod.fastfeed.data.local.SessionStateDataSource
import com.lawrathod.fastfeed.data.model.FeedApp
import com.lawrathod.fastfeed.data.model.FeedConfig
import com.lawrathod.fastfeed.data.provider.InstalledAppsProvider
import com.lawrathod.fastfeed.data.repository.AppConfigRepository
import com.lawrathod.fastfeed.util.PermissionChecker
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    appConfigRepository: AppConfigRepository,
    private val permissionChecker: PermissionChecker,
    installedAppsProvider: InstalledAppsProvider,
    sessionStateDataSource: SessionStateDataSource
) : ViewModel() {

    private val installedPackages: Flow<Set<String>> = flow {
        emit(installedAppsProvider.getInstalledApps().map { it.packageName }.toSet())
    }

    val uiState: StateFlow<HomeUiState> = combine(
        appConfigRepository.activeConfig,
        installedPackages,
        sessionStateDataSource.activeSession
    ) { config, installed, activeSession ->
        val installedApps = config?.apps?.filter { installed.contains(it.packageName) } ?: emptyList()
        val missingApps = config?.apps?.filterNot { installed.contains(it.packageName) } ?: emptyList()

        HomeUiState(
            activeConfig = config,
            activeConfigApps = installedApps,
            missingAppLabels = missingApps.map { it.label },
            hasActivePersistedSession = activeSession != null,
            canStartSession = config?.apps?.isNotEmpty() == true &&
                installedApps.isNotEmpty() &&
                permissionChecker.hasUsageStatsPermission() &&
                permissionChecker.canPostNotifications(),
            canResumeSession = activeSession != null &&
                permissionChecker.hasUsageStatsPermission() &&
                permissionChecker.canPostNotifications()
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HomeUiState())
}

data class HomeUiState(
    val activeConfig: FeedConfig? = null,
    val activeConfigApps: List<FeedApp> = emptyList(),
    val missingAppLabels: List<String> = emptyList(),
    val hasActivePersistedSession: Boolean = false,
    val canStartSession: Boolean = false,
    val canResumeSession: Boolean = false
)
