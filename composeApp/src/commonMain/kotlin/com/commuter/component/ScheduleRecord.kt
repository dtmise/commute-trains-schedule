package com.commuter.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.commuter.model.Record
import com.commuter.model.TrainTime

@Composable
fun ScheduleRecord(record: Record) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp, horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = formatTime(record.departure), color = textColor(record))
        Text(text = "→", color = textColor(record))
        Text(text = formatTime(record.arrival), color = textColor(record))
    }
}

@Composable
private fun textColor(record: Record): Color {
    return if (record.isPast) MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.onBackground
}

private fun formatTime(time: TrainTime): String {
    return "${pad(time.hour)}:${pad(time.minute)}"
}

private fun pad(value: Int): String = if (value < 10) "0$value" else value.toString()
