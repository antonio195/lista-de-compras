package com.antoniocostadossantos.listadecompras.core.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun FilterDropdownMenu(
    modifier: Modifier = Modifier,
    onHideMenu: () -> Unit,
    onFirstOptionClicked: () -> Unit,
    onSecondOptionClicked: () -> Unit,
) {
    Box(
        modifier = modifier.fillMaxSize()
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 16.dp, end = 16.dp)
        ) {
            DropdownMenu(
                expanded = true,
                onDismissRequest = onHideMenu
            ) {
                DropdownMenuItem(
                    text = { Text("Todos os produtos") },
                    onClick = onFirstOptionClicked
                )

                DropdownMenuItem(
                    text = { Text("Todos sem quantidade") },
                    onClick = onSecondOptionClicked
                )
            }
        }
    }
}