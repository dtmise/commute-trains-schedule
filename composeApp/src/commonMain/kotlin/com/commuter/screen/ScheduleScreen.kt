package com.commuter.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.commuter.component.NearestRecord
import com.commuter.component.ScheduleRecord
import com.commuter.intent.ScheduleIntent
import com.commuter.model.ScheduleViewState
import com.commuter.viewmodel.ScheduleViewModel

@Composable
fun ScheduleScreen(viewModel: ScheduleViewModel, onBack: () -> Unit) {
    val state by viewModel.state.collectAsState()
    Column(modifier = Modifier.fillMaxSize()) {
        renderTopBar(state, viewModel, onBack)
        renderBody(state, viewModel)
    }
}

@Composable
private fun renderTopBar(
    state: ScheduleViewState,
    viewModel: ScheduleViewModel,
    onBack: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        TextButton(onClick = onBack) { Text(text = "← Back") }
        renderTitle(state)
        renderBookmarkToggle(state, viewModel)
    }
}

@Composable
private fun renderTitle(state: ScheduleViewState) {
    val titleText = when (state) {
        is ScheduleViewState.Ready -> "${state.from.name} → ${state.to.name}"
        else -> "Schedule"
    }
    Text(text = titleText, style = MaterialTheme.typography.titleMedium)
}

@Composable
private fun renderBookmarkToggle(state: ScheduleViewState, viewModel: ScheduleViewModel) {
    if (state !is ScheduleViewState.Ready) {
        TextButton(onClick = {}, enabled = false) { Text(text = " ") }
        return
    }
    TextButton(onClick = { viewModel.processIntent(ScheduleIntent.ToggleBookmarkIntent) }) {
        Text(text = if (state.isBookmarked) "★" else "☆")
    }
}

@Composable
private fun renderBody(state: ScheduleViewState, viewModel: ScheduleViewModel) {
    when (state) {
        is ScheduleViewState.Loading -> renderLoading()
        is ScheduleViewState.Ready -> renderReady(state)
        is ScheduleViewState.Error -> renderError(state.message, viewModel)
    }
}

@Composable
private fun renderLoading() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

@Composable
private fun renderReady(state: ScheduleViewState.Ready) {
    val initialIndex = (state.nearestIndex - 1).coerceAtLeast(0)
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = initialIndex)
    LaunchedEffect(state.nearestIndex) { listState.scrollToItem(initialIndex) }
    LazyColumn(state = listState, modifier = Modifier.fillMaxSize()) {
        items(state.records.size) { index -> renderRecordRow(state, index) }
    }
}

@Composable
private fun renderRecordRow(state: ScheduleViewState.Ready, index: Int) {
    val record = state.records[index]
    if (index == state.nearestIndex) NearestRecord(record) else ScheduleRecord(record)
}

@Composable
private fun renderError(message: String, viewModel: ScheduleViewModel) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(text = message)
        TextButton(onClick = { viewModel.processIntent(ScheduleIntent.RetryIntent) }) {
            Text(text = "Retry")
        }
    }
}
