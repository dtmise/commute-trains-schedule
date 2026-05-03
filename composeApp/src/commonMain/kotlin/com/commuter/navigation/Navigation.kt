package com.commuter.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.commuter.model.Loc
import com.commuter.screen.MainScreen
import com.commuter.screen.ScheduleScreen
import com.commuter.viewmodel.MainViewModel
import com.commuter.viewmodel.ScheduleViewModel

sealed class Destination {
    object Main : Destination()
    data class Schedule(val from: Loc, val to: Loc) : Destination()
}

@Composable
fun AppNavigation(
    mainViewModel: MainViewModel,
    scheduleViewModelFactory: (Loc, Loc) -> ScheduleViewModel
) {
    var currentDestination by remember { mutableStateOf<Destination>(Destination.Main) }
    when (val destination = currentDestination) {
        is Destination.Main -> renderMain(mainViewModel) { from, to ->
            currentDestination = Destination.Schedule(from, to)
        }
        is Destination.Schedule -> renderSchedule(destination, scheduleViewModelFactory) {
            currentDestination = Destination.Main
        }
    }
}

@Composable
private fun renderMain(viewModel: MainViewModel, onOpenSchedule: (Loc, Loc) -> Unit) {
    MainScreen(viewModel = viewModel, onOpenSchedule = onOpenSchedule)
}

@Composable
private fun renderSchedule(
    destination: Destination.Schedule,
    factory: (Loc, Loc) -> ScheduleViewModel,
    onBack: () -> Unit
) {
    val viewModel = remember(destination) { factory(destination.from, destination.to) }
    ScheduleScreen(viewModel = viewModel, onBack = onBack)
}
