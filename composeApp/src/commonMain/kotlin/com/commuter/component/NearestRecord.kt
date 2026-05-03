package com.commuter.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.commuter.model.Record
import com.commuter.model.TrainTime

@Composable
fun NearestRecord(record: Record) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = formatTime(record.departure), style = MaterialTheme.typography.titleLarge)
            Text(text = "NEAREST", style = MaterialTheme.typography.labelLarge)
            Text(text = formatTime(record.arrival), style = MaterialTheme.typography.titleLarge)
        }
    }
}

private fun formatTime(time: TrainTime): String {
    return "${pad(time.hour)}:${pad(time.minute)}"
}

private fun pad(value: Int): String = if (value < 10) "0$value" else value.toString()
