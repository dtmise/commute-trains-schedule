package com.commuter.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.commuter.component.LocationPicker
import com.commuter.component.RouteCard
import com.commuter.intent.MainIntent
import com.commuter.model.ActivePicker
import com.commuter.model.LocationsState
import com.commuter.model.Loc
import com.commuter.viewmodel.MainNavigationEvent
import com.commuter.viewmodel.MainViewModel
import kotlinx.coroutines.flow.collect

@Composable
fun MainScreen(viewModel: MainViewModel, onOpenSchedule: (Loc, Loc) -> Unit) {
    val state by viewModel.state.collectAsState()
    listenForNavigation(viewModel, onOpenSchedule)
    LaunchedEffect(Unit) { viewModel.processIntent(MainIntent.LoadBookmarksIntent) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        renderLocationSelectors(state.locations, viewModel)
        renderBookmarksHeader()
        renderBookmarksList(state.bookmarkedRoutes.routes, viewModel)
    }
}

@Composable
private fun listenForNavigation(viewModel: MainViewModel, onOpenSchedule: (Loc, Loc) -> Unit) {
    LaunchedEffect(viewModel) {
        viewModel.navigation.collect { event ->
            when (event) {
                is MainNavigationEvent.OpenSchedule -> onOpenSchedule(event.from, event.to)
            }
        }
    }
}

@Composable
private fun renderLocationSelectors(locations: LocationsState, viewModel: MainViewModel) {
    val ready = locations as LocationsState.LocationsReady
    Column {
        LocationPicker(
            label = "From",
            selected = ready.from,
            suggestions = ready.suggestions,
            isOpen = ready.activePicker == ActivePicker.FROM,
            onOpen = { viewModel.processIntent(MainIntent.SelectFromIntent) },
            onQueryChange = { viewModel.processIntent(MainIntent.SearchLocationIntent(it)) },
            onLocationSelected = { viewModel.processIntent(MainIntent.SelectLocationIntent(it)) }
        )
        renderToRowWithSwap(ready, viewModel)
    }
}

@Composable
private fun renderToRowWithSwap(ready: LocationsState.LocationsReady, viewModel: MainViewModel) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        LocationPicker(
            label = "To",
            selected = ready.to,
            suggestions = ready.suggestions,
            isOpen = ready.activePicker == ActivePicker.TO,
            onOpen = { viewModel.processIntent(MainIntent.SelectToIntent) },
            onQueryChange = { viewModel.processIntent(MainIntent.SearchLocationIntent(it)) },
            onLocationSelected = { viewModel.processIntent(MainIntent.SelectLocationIntent(it)) }
        )
        IconButton(onClick = { viewModel.processIntent(MainIntent.SwapLocationsIntent) }) {
            Text(text = "⇅")
        }
    }
}

@Composable
private fun renderBookmarksHeader() {
    Text(
        text = "⭐ Bookmarked Routes",
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
    )
}

@Composable
private fun renderBookmarksList(
    routes: List<com.commuter.model.BookmarkedRoute>,
    viewModel: MainViewModel
) {
    LazyColumn(modifier = Modifier.fillMaxSize()) {
        items(routes) { route ->
            RouteCard(route = route) {
                viewModel.processIntent(MainIntent.OpenRouteIntent(route.id))
            }
        }
    }
}
