package com.lawrathod.fastfeed.ui.config

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lawrathod.fastfeed.data.model.FeedApp
import com.lawrathod.fastfeed.data.model.FeedConfig
import com.lawrathod.fastfeed.data.model.TimeRange
import com.lawrathod.fastfeed.data.provider.InstalledAppsProvider
import com.lawrathod.fastfeed.data.repository.AppConfigRepository
import com.lawrathod.fastfeed.util.ConfigEditHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class ConfigViewModel @Inject constructor(
    private val appConfigRepository: AppConfigRepository,
    private val installedAppsProvider: InstalledAppsProvider
) : ViewModel() {

    private val selectedConfigId = MutableStateFlow<String?>(null)

    val installedApps: StateFlow<List<FeedApp>> = flow {
        emit(installedAppsProvider.getInstalledApps())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val uiState: StateFlow<ConfigUiState> = combine(
        appConfigRepository.configs,
        installedApps,
        selectedConfigId
    ) { configs, apps, selectedId ->
        ConfigUiState(
            configs = configs,
            installedApps = apps,
            selectedConfig = configs.find { it.id == selectedId }
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ConfigUiState())

    fun selectConfig(configId: String?) {
        selectedConfigId.value = configId
    }

    fun createConfig(name: String) {
        viewModelScope.launch {
            val config = FeedConfig(
                id = UUID.randomUUID().toString(),
                name = name.ifBlank { "New config" },
                timeRanges = listOf(TimeRange(0, 0, 23, 59)),
                apps = emptyList()
            )
            appConfigRepository.saveConfig(config)
            selectedConfigId.value = config.id
        }
    }

    fun updateConfig(config: FeedConfig) {
        viewModelScope.launch { appConfigRepository.saveConfig(config) }
    }

    fun deleteConfig(configId: String) {
        viewModelScope.launch {
            appConfigRepository.deleteConfig(configId)
            if (selectedConfigId.value == configId) {
                selectedConfigId.value = null
            }
        }
    }

    fun addTimeRange(config: FeedConfig, timeRange: TimeRange) {
        updateConfig(ConfigEditHelper.addTimeRange(config, timeRange))
    }

    fun removeTimeRange(config: FeedConfig, index: Int) {
        updateConfig(ConfigEditHelper.removeTimeRange(config, index))
    }

    fun updateTimeRange(config: FeedConfig, index: Int, timeRange: TimeRange) {
        updateConfig(ConfigEditHelper.updateTimeRange(config, index, timeRange))
    }

    fun addApp(config: FeedConfig, app: FeedApp) {
        updateConfig(ConfigEditHelper.addApp(config, app))
    }

    fun removeApp(config: FeedConfig, packageName: String) {
        updateConfig(ConfigEditHelper.removeApp(config, packageName))
    }

    fun moveApp(config: FeedConfig, fromIndex: Int, toIndex: Int) {
        updateConfig(ConfigEditHelper.moveApp(config, fromIndex, toIndex))
    }

    fun updateBudget(config: FeedConfig, packageName: String, budgetSeconds: Int) {
        updateConfig(ConfigEditHelper.updateBudget(config, packageName, budgetSeconds))
    }

    fun updateName(config: FeedConfig, name: String) {
        updateConfig(ConfigEditHelper.updateName(config, name))
    }
}

data class ConfigUiState(
    val configs: List<FeedConfig> = emptyList(),
    val installedApps: List<FeedApp> = emptyList(),
    val selectedConfig: FeedConfig? = null
)
