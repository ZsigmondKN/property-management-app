package com.example.team07application.utilitybills

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun UtilityBillsListScreen(innerPadding: PaddingValues) {
    Text(
        modifier = Modifier.padding(innerPadding),
        text = "This is the utility bills list screen."
    )
}