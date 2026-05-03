package com.commuter.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.commuter.model.BookmarkedRoute
import com.commuter.model.TrainTime

@Composable
fun RouteCard(route: BookmarkedRoute, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            renderRouteHeader(route)
            renderNextDepartures(route.nextTrains)
        }
    }
}

@Composable
private fun renderRouteHeader(route: BookmarkedRoute) {
    Text(
        text = "${route.from.name} → ${route.to.name}",
        style = MaterialTheme.typography.titleMedium
    )
}

@Composable
private fun renderNextDepartures(trains: List<TrainTime>) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        trains.forEach { Text(text = formatHourMinute(it)) }
    }
}

private fun formatHourMinute(time: TrainTime): String {
    return "${pad(time.hour)}:${pad(time.minute)}"
}

private fun pad(value: Int): String = if (value < 10) "0$value" else value.toString()
