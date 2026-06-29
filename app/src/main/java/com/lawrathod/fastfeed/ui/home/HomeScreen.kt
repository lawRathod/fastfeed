package com.lawrathod.fastfeed.ui.home

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.lawrathod.fastfeed.R
import com.lawrathod.fastfeed.data.model.FeedApp
import com.lawrathod.fastfeed.service.FeedSessionService

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavController,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val startSession: () -> Unit = {
        val config = uiState.activeConfig
        if (config != null) {
            val intent = Intent(context, FeedSessionService::class.java).apply {
                action = FeedSessionService.ACTION_START
                putExtra(FeedSessionService.EXTRA_CONFIG, config)
            }
            context.startForegroundService(intent)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.home_title)) }
            )
        }
    ) { padding ->
        HomeContent(
            uiState = uiState,
            onStartSession = startSession,
            onResumeSession = startSession,
            onOpenPermissions = {
                navController.navigate("permissions")
            },
            onOpenConfig = {
                navController.navigate("config")
            },
            onOpenStats = {
                navController.navigate("stats")
            },
            modifier = Modifier.padding(padding)
        )
    }
}

@Composable
private fun HomeContent(
    uiState: HomeUiState,
    onStartSession: () -> Unit,
    onResumeSession: () -> Unit,
    onOpenPermissions: () -> Unit,
    onOpenConfig: () -> Unit,
    onOpenStats: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = stringResource(R.string.home_active_config, uiState.activeConfig?.name ?: stringResource(R.string.home_no_config)),
            style = MaterialTheme.typography.headlineSmall
        )

        if (uiState.missingAppLabels.isNotEmpty()) {
            MissingAppsWarning(labels = uiState.missingAppLabels)
        }

        if (uiState.activeConfigApps.isNotEmpty()) {
            ActiveConfigCard(
                apps = uiState.activeConfigApps,
                modifier = Modifier.weight(1f)
            )
        } else if (uiState.activeConfig != null) {
            Text(
                text = stringResource(R.string.home_no_installed_apps),
                style = MaterialTheme.typography.bodyLarge
            )
        } else {
            NoConfigMessage(modifier = Modifier.weight(1f))
        }

        if (uiState.hasActivePersistedSession) {
            Button(
                onClick = onResumeSession,
                enabled = uiState.canResumeSession,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.home_resume_session))
            }
        }

        Button(
            onClick = onStartSession,
            enabled = uiState.canStartSession,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.home_start_session))
        }

        if (!uiState.canStartSession && !uiState.canResumeSession) {
            OutlinedButton(
                onClick = onOpenPermissions,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.home_grant_permissions))
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = onOpenConfig,
                modifier = Modifier.weight(1f)
            ) {
                Text(stringResource(R.string.home_edit_config))
            }
            OutlinedButton(
                onClick = onOpenStats,
                modifier = Modifier.weight(1f)
            ) {
                Text(stringResource(R.string.home_stats))
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun MissingAppsWarning(labels: List<String>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = stringResource(R.string.home_missing_apps_title),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onErrorContainer
            )
            Text(
                text = labels.joinToString(", "),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onErrorContainer
            )
        }
    }
}

@Composable
private fun ActiveConfigCard(
    apps: List<FeedApp>,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = stringResource(R.string.home_apps_title),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 4.dp)
            ) {
                items(apps.sortedBy { it.order }) { app ->
                    AppRow(app = app)
                }
            }
        }
    }
}

@Composable
private fun AppRow(app: FeedApp) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = app.label,
            style = MaterialTheme.typography.bodyLarge
        )
        Text(
            text = formatDuration(app.budgetSeconds),
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
private fun NoConfigMessage(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.home_no_config_message),
            style = MaterialTheme.typography.bodyLarge
        )
    }
}

private fun formatDuration(totalSeconds: Int): String {
    val m = totalSeconds / 60
    val s = totalSeconds % 60
    return String.format("%d:%02d", m, s)
}
