package com.example.medicineproject.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.medicineproject.resources.Res
import com.example.medicineproject.resources.favorites
import com.example.medicineproject.resources.favorites_empty
import org.jetbrains.compose.resources.stringResource

@Composable
fun FavoritesMenu(items: Map<String, String>, onOpen: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        TextButton(onClick = { expanded = true }) { Text(stringResource(Res.string.favorites)) }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            if (items.isEmpty()) {
                DropdownMenuItem(
                    text = { Text(stringResource(Res.string.favorites_empty)) },
                    onClick = {},
                    enabled = false,
                )
            }
            items.forEach { (id, title) ->
                DropdownMenuItem(text = { Text(title) }, onClick = {
                    expanded = false
                    onOpen(id)
                })
            }
        }
    }
}
