package com.lawrathod.fastfeed.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lawrathod.fastfeed.data.model.FeedConfig
import com.lawrathod.fastfeed.data.repository.AppConfigRepository
import com.lawrathod.fastfeed.util.PermissionChecker
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    appConfigRepository: AppConfigRepository,
    private val permissionChecker: PermissionChecker
) : ViewModel() {
    val uiState: StateFlow<HomeUiState> = appConfigRepository.activeConfig
        .map { config ->
            HomeUiState(
                activeConfig = config,
                canStartSession = config?.apps?.isNotEmpty() == true && permissionChecker.hasUsageStatsPermission()
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HomeUiState())
}

data class HomeUiState(
    val activeConfig: FeedConfig? = null,
    val canStartSession: Boolean = false
)
