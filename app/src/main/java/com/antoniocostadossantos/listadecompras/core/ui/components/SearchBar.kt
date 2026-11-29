package com.antoniocostadossantos.listadecompras.core.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import com.antoniocostadossantos.listadecompras.R
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun SearchBar(
    modifier: Modifier = Modifier,
    searchValue: String,
    showFilterMenu: Boolean,
    onSearchBarValueChange: (String) -> Unit,
    onClearSearchBar: () -> Unit,
    onShowFilterMenu: () -> Unit,
    onHideFilterMenu: () -> Unit,
    onFirstOptionClicked: () -> Unit,
    onSecondOptionClicked: () -> Unit,
) {
    var localValue by remember { mutableStateOf(searchValue) }

    LaunchedEffect(localValue) {
        delay(200.milliseconds)
        if (localValue != searchValue) {
            if (localValue.isNotEmpty()) {
                onSearchBarValueChange(localValue)
            } else {
                onClearSearchBar()
            }
        }
    }

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        OutlinedTextField(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            leadingIcon = {
                Icon(
                    Icons.Outlined.Search,
                    contentDescription = null
                )
            },
            trailingIcon = {
                if (localValue.isNotEmpty()) {
                    IconButton(
                        onClick = {
                            localValue = ""
                            onClearSearchBar()
                        }
                    ) {
                        Icon(
                            Icons.Outlined.Delete,
                            contentDescription = null
                        )
                    }
                }
            },
            value = localValue,
            label = {
                Text(
                    modifier = Modifier
                        .fillMaxWidth(),
                    text = "Pesquise os produtos listados",
                    maxLines = 1
                )
            },
            onValueChange = {
                localValue = it
            },
        )

        Box {
            IconButton(
                onClick = {
                    onShowFilterMenu()
                }
            ) {
                Icon(
                    painterResource(R.drawable.ic_filter),
                    contentDescription = "Filtro"
                )
            }

            DropdownMenu(
                expanded = showFilterMenu,
                onDismissRequest = onHideFilterMenu,
            ) {
                DropdownMenuItem(
                    text = { Text("Todos os produtos") },
                    onClick = onFirstOptionClicked
                )

                DropdownMenuItem(
                    text = { Text("Sem quantidade") },
                    onClick = onSecondOptionClicked
                )
            }
        }
    }
}

@Preview(
    showBackground = true
)
@Composable
private fun SearchBarColorsPreview() {
    SearchBar(
        searchValue = "",
        showFilterMenu = false,
        onSearchBarValueChange = {},
        onClearSearchBar = {},
        onShowFilterMenu = {},
        onHideFilterMenu = {},
        onFirstOptionClicked = {},
        onSecondOptionClicked = {}
    )
}
