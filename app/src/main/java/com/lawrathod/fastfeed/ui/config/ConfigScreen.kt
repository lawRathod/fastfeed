package com.lawrathod.fastfeed.ui.config

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.lawrathod.fastfeed.R
import com.lawrathod.fastfeed.data.model.FeedApp
import com.lawrathod.fastfeed.data.model.FeedConfig
import com.lawrathod.fastfeed.data.model.TimeRange

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConfigScreen(
    navController: NavController,
    viewModel: ConfigViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.config_title)) },
                navigationIcon = {
                    if (uiState.selectedConfig != null) {
                        IconButton(onClick = { viewModel.selectConfig(null) }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(R.string.config_back)
                            )
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            if (uiState.selectedConfig == null) {
                FloatingActionButton(onClick = { showAddDialog = true }) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = stringResource(R.string.config_add_config)
                    )
                }
            }
        }
    ) { padding ->
        ConfigContent(
            uiState = uiState,
            onSelectConfig = viewModel::selectConfig,
            onCreateConfig = { name ->
                viewModel.createConfig(name)
                showAddDialog = false
            },
            onDeleteConfig = viewModel::deleteConfig,
            onUpdateName = viewModel::updateName,
            onAddTimeRange = viewModel::addTimeRange,
            onRemoveTimeRange = viewModel::removeTimeRange,
            onUpdateTimeRange = viewModel::updateTimeRange,
            onAddApp = viewModel::addApp,
            onRemoveApp = viewModel::removeApp,
            onMoveApp = viewModel::moveApp,
            onUpdateBudget = viewModel::updateBudget,
            onDismissAddDialog = { showAddDialog = false },
            showAddDialog = showAddDialog,
            modifier = Modifier.padding(padding)
        )
    }
}

@Composable
private fun ConfigContent(
    uiState: ConfigUiState,
    onSelectConfig: (String) -> Unit,
    onCreateConfig: (String) -> Unit,
    onDeleteConfig: (String) -> Unit,
    onUpdateName: (FeedConfig, String) -> Unit,
    onAddTimeRange: (FeedConfig, TimeRange) -> Unit,
    onRemoveTimeRange: (FeedConfig, Int) -> Unit,
    onUpdateTimeRange: (FeedConfig, Int, TimeRange) -> Unit,
    onAddApp: (FeedConfig, FeedApp) -> Unit,
    onRemoveApp: (FeedConfig, String) -> Unit,
    onMoveApp: (FeedConfig, Int, Int) -> Unit,
    onUpdateBudget: (FeedConfig, String, Int) -> Unit,
    onDismissAddDialog: () -> Unit,
    showAddDialog: Boolean,
    modifier: Modifier = Modifier
) {
    if (showAddDialog) {
        AddConfigDialog(
            onConfirm = onCreateConfig,
            onDismiss = onDismissAddDialog
        )
    }

    when (val config = uiState.selectedConfig) {
        null -> ConfigList(
            configs = uiState.configs,
            onSelect = onSelectConfig,
            onDelete = onDeleteConfig,
            modifier = modifier
        )
        else -> ConfigEditor(
            config = config,
            installedApps = uiState.installedApps,
            onUpdateName = onUpdateName,
            onAddTimeRange = onAddTimeRange,
            onRemoveTimeRange = onRemoveTimeRange,
            onUpdateTimeRange = onUpdateTimeRange,
            onAddApp = onAddApp,
            onRemoveApp = onRemoveApp,
            onMoveApp = onMoveApp,
            onUpdateBudget = onUpdateBudget,
            onDelete = { onDeleteConfig(config.id) },
            modifier = modifier
        )
    }
}

@Composable
private fun ConfigList(
    configs: List<FeedConfig>,
    onSelect: (String) -> Unit,
    onDelete: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    if (configs.isEmpty()) {
        EmptyConfigList(modifier = modifier)
        return
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(configs, key = { it.id }) { config ->
            ConfigCard(
                config = config,
                onClick = { onSelect(config.id) },
                onDelete = { onDelete(config.id) }
            )
        }
    }
}

@Composable
private fun EmptyConfigList(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.config_empty_message),
            style = MaterialTheme.typography.bodyLarge
        )
    }
}

@Composable
private fun ConfigCard(
    config: FeedConfig,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = config.name,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = stringResource(
                        R.string.config_summary,
                        config.apps.size,
                        config.timeRanges.size
                    ),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = stringResource(R.string.config_delete)
                )
            }
        }
    }
}

@Composable
private fun ConfigEditor(
    config: FeedConfig,
    installedApps: List<FeedApp>,
    onUpdateName: (FeedConfig, String) -> Unit,
    onAddTimeRange: (FeedConfig, TimeRange) -> Unit,
    onRemoveTimeRange: (FeedConfig, Int) -> Unit,
    onUpdateTimeRange: (FeedConfig, Int, TimeRange) -> Unit,
    onAddApp: (FeedConfig, FeedApp) -> Unit,
    onRemoveApp: (FeedConfig, String) -> Unit,
    onMoveApp: (FeedConfig, Int, Int) -> Unit,
    onUpdateBudget: (FeedConfig, String, Int) -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showAppPicker by remember { mutableStateOf(false) }

    if (showAppPicker) {
        AppPickerDialog(
            installedApps = installedApps.filterNot { app ->
                config.apps.any { it.packageName == app.packageName }
            },
            onSelect = { app ->
                onAddApp(config, app)
                showAppPicker = false
            },
            onDismiss = { showAppPicker = false }
        )
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            OutlinedTextField(
                value = config.name,
                onValueChange = { onUpdateName(config, it) },
                label = { Text(stringResource(R.string.config_name_label)) },
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            TimeRangesSection(
                config = config,
                onAdd = { onAddTimeRange(config, it) },
                onRemove = { onRemoveTimeRange(config, it) },
                onUpdate = { index, range -> onUpdateTimeRange(config, index, range) }
            )
        }

        item {
            Text(
                text = stringResource(R.string.config_apps_title),
                style = MaterialTheme.typography.titleMedium
            )
        }

        itemsIndexed(
            items = config.apps.sortedBy { it.order },
            key = { _, app -> app.packageName }
        ) { index, app ->
            AppEditorRow(
                app = app,
                isFirst = index == 0,
                isLast = index == config.apps.lastIndex,
                onMoveUp = { onMoveApp(config, index, index - 1) },
                onMoveDown = { onMoveApp(config, index, index + 1) },
                onRemove = { onRemoveApp(config, app.packageName) },
                onBudgetChange = { budget ->
                    onUpdateBudget(config, app.packageName, budget)
                }
            )
        }

        item {
            Button(
                onClick = { showAppPicker = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.config_add_app))
            }
        }

        item {
            OutlinedButton(
                onClick = onDelete,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.config_delete_config))
            }
        }

        item {
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun TimeRangesSection(
    config: FeedConfig,
    onAdd: (TimeRange) -> Unit,
    onRemove: (Int) -> Unit,
    onUpdate: (Int, TimeRange) -> Unit
) {
    var showAddRange by remember { mutableStateOf(false) }

    if (showAddRange) {
        TimeRangePickerDialog(
            onConfirm = {
                onAdd(it)
                showAddRange = false
            },
            onDismiss = { showAddRange = false }
        )
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.config_time_ranges_title),
                style = MaterialTheme.typography.titleMedium
            )
            TextButton(onClick = { showAddRange = true }) {
                Text(stringResource(R.string.config_add_time_range))
            }
        }

        if (config.timeRanges.isEmpty()) {
            Text(
                text = stringResource(R.string.config_no_time_ranges),
                style = MaterialTheme.typography.bodyMedium
            )
        } else {
            config.timeRanges.forEachIndexed { index, range ->
                TimeRangeRow(
                    range = range,
                    onUpdate = { onUpdate(index, it) },
                    onRemove = { onRemove(index) }
                )
            }
        }
    }
}

@Composable
private fun TimeRangeRow(
    range: TimeRange,
    onUpdate: (TimeRange) -> Unit,
    onRemove: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TimeField(
            value = range.startHour,
            onValueChange = { onUpdate(range.copy(startHour = it.coerceIn(0, 23))) },
            label = stringResource(R.string.config_hour)
        )
        TimeField(
            value = range.startMinute,
            onValueChange = { onUpdate(range.copy(startMinute = it.coerceIn(0, 59))) },
            label = stringResource(R.string.config_minute)
        )
        Text("—")
        TimeField(
            value = range.endHour,
            onValueChange = { onUpdate(range.copy(endHour = it.coerceIn(0, 23))) },
            label = stringResource(R.string.config_hour)
        )
        TimeField(
            value = range.endMinute,
            onValueChange = { onUpdate(range.copy(endMinute = it.coerceIn(0, 59))) },
            label = stringResource(R.string.config_minute)
        )
        IconButton(onClick = onRemove) {
            Icon(
                imageVector = Icons.Default.Delete,
                contentDescription = stringResource(R.string.config_remove_time_range)
            )
        }
    }
}

@Composable
private fun TimeField(
    value: Int,
    onValueChange: (Int) -> Unit,
    label: String,
    modifier: Modifier = Modifier
) {
    var text by remember(value) { mutableStateOf(value.toString()) }

    OutlinedTextField(
        value = text,
        onValueChange = { input ->
            text = input.filter { it.isDigit() }
            text.toIntOrNull()?.let { onValueChange(it) }
        },
        label = { Text(label) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = modifier.width(64.dp)
    )
}

@Composable
private fun AppEditorRow(
    app: FeedApp,
    isFirst: Boolean,
    isLast: Boolean,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onRemove: () -> Unit,
    onBudgetChange: (Int) -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = app.label,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.weight(1f)
                )
                Row {
                    IconButton(
                        onClick = onMoveUp,
                        enabled = !isFirst
                    ) {
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowUp,
                            contentDescription = stringResource(R.string.config_move_up)
                        )
                    }
                    IconButton(
                        onClick = onMoveDown,
                        enabled = !isLast
                    ) {
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowDown,
                            contentDescription = stringResource(R.string.config_move_down)
                        )
                    }
                    IconButton(onClick = onRemove) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = stringResource(R.string.config_remove_app)
                        )
                    }
                }
            }

            OutlinedTextField(
                value = app.budgetSeconds.toString(),
                onValueChange = { input ->
                    input.toIntOrNull()?.let { onBudgetChange(it) }
                },
                label = { Text(stringResource(R.string.config_budget_seconds)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun AddConfigDialog(
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.config_add_config_title)) },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text(stringResource(R.string.config_name_label)) },
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(name) },
                enabled = name.isNotBlank()
            ) {
                Text(stringResource(R.string.config_add))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.config_cancel))
            }
        }
    )
}

@Composable
private fun AppPickerDialog(
    installedApps: List<FeedApp>,
    onSelect: (FeedApp) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.config_select_app)) },
        text = {
            if (installedApps.isEmpty()) {
                Text(stringResource(R.string.config_no_apps_available))
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(installedApps, key = { it.packageName }) { app ->
                        TextButton(
                            onClick = { onSelect(app) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(app.label)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.config_cancel))
            }
        }
    )
}

@Composable
private fun TimeRangePickerDialog(
    onConfirm: (TimeRange) -> Unit,
    onDismiss: () -> Unit
) {
    var startHour by remember { mutableStateOf(0) }
    var startMinute by remember { mutableStateOf(0) }
    var endHour by remember { mutableStateOf(23) }
    var endMinute by remember { mutableStateOf(59) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.config_add_time_range)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.config_start_time))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TimeField(
                        value = startHour,
                        onValueChange = { startHour = it },
                        label = stringResource(R.string.config_hour)
                    )
                    TimeField(
                        value = startMinute,
                        onValueChange = { startMinute = it },
                        label = stringResource(R.string.config_minute)
                    )
                }
                Text(stringResource(R.string.config_end_time))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TimeField(
                        value = endHour,
                        onValueChange = { endHour = it },
                        label = stringResource(R.string.config_hour)
                    )
                    TimeField(
                        value = endMinute,
                        onValueChange = { endMinute = it },
                        label = stringResource(R.string.config_minute)
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onConfirm(
                        TimeRange(
                            startHour = startHour.coerceIn(0, 23),
                            startMinute = startMinute.coerceIn(0, 59),
                            endHour = endHour.coerceIn(0, 23),
                            endMinute = endMinute.coerceIn(0, 59)
                        )
                    )
                }
            ) {
                Text(stringResource(R.string.config_add))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.config_cancel))
            }
        }
    )
}
