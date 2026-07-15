package com.example.trackit.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.trackit.data.model.AppStatus
import com.example.trackit.data.model.Application
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(
    onAddApplication: () -> Unit,
    onEditApplication: (String) -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = onAddApplication) {
                Icon(Icons.Default.Add, contentDescription = null)
            }
        }
    ) { padding ->
        if (uiState.isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                //Greeting header
                item {
                    Spacer(Modifier.height(16.dp))
                    Text("TRACKIT", style = MaterialTheme.typography.labelMedium)
                    Text(
                        "Hey ${uiState.userName},",
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Text("here's where you stand", style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(16.dp))
                }

                //Stats row
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatCard("${viewModel.appliedCount}", "applied", Modifier.weight(1f))
                        StatCard("${viewModel.outreachCount}", "outreach", Modifier.weight(1f))
                        StatCard("${viewModel.interviewCount}", "interview", Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(16.dp))
                }
                //Sort toggle and section label
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("recent applications", style = MaterialTheme.typography.labelMedium)
                        TextButton(onClick = { viewModel.toggleSortOrder() }) {
                            Text(
                                if (uiState.sortOrder == SortOrder.NEWEST_FIRST)
                                    "Newest first" else "Oldest first",
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }

                //Application cards
                if (uiState.applications.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 64.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("No applications yet. Hit + to add one.")
                        }
                    }
                } else {
                    items(uiState.applications, key = { it.id }) { application ->
                        ApplicationCard(
                            application = application,
                            onClick = {
                                onEditApplication(application.id)
                            }
                        )
                    }
                }
                item { Spacer(Modifier.height(80.dp)) } //FAB clearance
            }
        }
    }

}

@Composable
fun StatCard(value: String, label: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(value, style = MaterialTheme.typography.headlineSmall)
            Text(label, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
fun ApplicationCard(application: Application, onClick: () -> Unit) {
    val dateFormatter = remember { SimpleDateFormat("d MMM", Locale.getDefault()) }
    val daysSinceApplied = remember(application.dateApplied) {
        ((System.currentTimeMillis() - application.dateApplied) / (1000 * 60 * 60 * 24)).toInt()
    }

    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Text(application.company, style = MaterialTheme.typography.titleMedium)
                StatusChip(application.status)
            }
            Spacer(Modifier.height(4.dp))
            Text(
                "${application.role} · ${application.portal}",
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    dateFormatter.format(Date(application.dateApplied)),
                    style = MaterialTheme.typography.bodySmall
                )
                if (application.outreachDone && application.remarks.isNotBlank()) {
                    Spacer(Modifier.width(8.dp))
                    Text("· ${application.remarks}", style = MaterialTheme.typography.bodySmall)
                }
            }
            // Nudge row if no outreach and 3+ days old
            if (!application.outreachDone && daysSinceApplied >= 3) {
                Spacer(Modifier.height(8.dp))
                Text(
                    "no outreach yet — ${daysSinceApplied} days ago",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
fun StatusChip(status: AppStatus) {
    val label = when (status) {
        AppStatus.APPLIED -> "Applied"
        AppStatus.REACHED_OUT -> "Reached out"
        AppStatus.INTERVIEWED -> "Interview"
        AppStatus.SELECTED -> "Selected"
        AppStatus.REJECTED -> "Rejected"
    }
    Surface(
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.secondaryContainer
    ) {
        Text(
            label,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelSmall
        )
    }
}