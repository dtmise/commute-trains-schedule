package com.commuter.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.commuter.model.Loc

@Composable
fun LocationPicker(
    label: String,
    selected: Loc,
    suggestions: List<Loc>,
    isOpen: Boolean,
    onOpen: () -> Unit,
    onQueryChange: (String) -> Unit,
    onLocationSelected: (Loc) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        renderField(label, selected, onOpen)
        if (isOpen) renderSuggestionsPanel(suggestions, onQueryChange, onLocationSelected)
    }
}

@Composable
private fun renderField(label: String, selected: Loc, onOpen: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onOpen).padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = "$label:")
        Text(text = displayName(selected))
    }
}

@Composable
private fun renderSuggestionsPanel(
    suggestions: List<Loc>,
    onQueryChange: (String) -> Unit,
    onLocationSelected: (Loc) -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth().padding(top = 4.dp)) {
        Column(modifier = Modifier.padding(8.dp)) {
            OutlinedTextField(
                value = "",
                onValueChange = onQueryChange,
                label = { Text("Type to search") },
                modifier = Modifier.fillMaxWidth()
            )
            suggestions.forEach { suggestion ->
                renderSuggestionRow(suggestion, onLocationSelected)
            }
        }
    }
}

@Composable
private fun renderSuggestionRow(suggestion: Loc, onLocationSelected: (Loc) -> Unit) {
    Text(
        text = suggestion.name,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onLocationSelected(suggestion) }
            .padding(vertical = 8.dp)
    )
}

private fun displayName(location: Loc): String {
    return if (location.name.isEmpty()) "Select" else location.name
}
