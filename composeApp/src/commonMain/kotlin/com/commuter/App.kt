package com.commuter

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import com.commuter.datasource.LocationLocalDataSource
import com.commuter.datasource.LocationRemoteDataSource
import com.commuter.datasource.ScheduleLocalDataSource
import com.commuter.datasource.ScheduleRemoteDataSource
import com.commuter.model.Loc
import com.commuter.model.TrainTime
import com.commuter.navigation.AppNavigation
import com.commuter.repository.BookmarkRepository
import com.commuter.repository.LocationRepository
import com.commuter.repository.ScheduleRepository
import com.commuter.service.BookmarkService
import com.commuter.service.LocationService
import com.commuter.service.ScheduleService
import com.commuter.theme.CommuterTheme
import com.commuter.viewmodel.MainViewModel
import com.commuter.viewmodel.ScheduleViewModel

@Composable
fun App() {
    val container = rememberAppContainer()
    LaunchedEffect(Unit) { container.preloadStations() }
    CommuterTheme {
        AppNavigation(
            mainViewModel = container.mainViewModel,
            scheduleViewModelFactory = container::buildScheduleViewModel
        )
    }
}

@Composable
private fun rememberAppContainer(): AppContainer {
    return AppContainer.create()
}

class AppContainer(
    val mainViewModel: MainViewModel,
    private val scheduleService: ScheduleService,
    private val bookmarkService: BookmarkService,
    private val locationService: LocationService
) {

    fun buildScheduleViewModel(from: Loc, to: Loc): ScheduleViewModel {
        val viewModel = ScheduleViewModel(
            scheduleService = scheduleService,
            bookmarkService = bookmarkService,
            currentTimeProvider = ::nowAsTrainTime
        )
        viewModel.processIntent(com.commuter.intent.ScheduleIntent.LoadScheduleIntent(from, to))
        return viewModel
    }

    suspend fun preloadStations() {
        locationService.getAllStations()
    }

    private fun nowAsTrainTime(): TrainTime {
        return TrainTime(year = 2026, month = 5, day = 3, hour = 8, minute = 30)
    }

    companion object {
        fun create(): AppContainer = createDefaultContainer()
    }
}

private fun createDefaultContainer(): AppContainer {
    val locationRepository = LocationRepository(LocationRemoteDataSource(), LocationLocalDataSource())
    val scheduleLocal = ScheduleLocalDataSource()
    val scheduleRepository = ScheduleRepository(ScheduleRemoteDataSource(), scheduleLocal)
    val bookmarkRepository = BookmarkRepository(scheduleLocal)
    val locationService = LocationService(locationRepository)
    val scheduleService = ScheduleService(scheduleRepository)
    val bookmarkService = BookmarkService(bookmarkRepository, scheduleRepository)
    val mainViewModel = MainViewModel(locationService, bookmarkService)
    return AppContainer(mainViewModel, scheduleService, bookmarkService, locationService)
}
