package com.example.team07application

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.HolidayVillage
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.team07application.bills.BillsScreen
import com.example.team07application.properties.PropertiesScreen
import com.example.team07application.ui.theme.Team07ApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Team07ApplicationTheme {
                NavigationScaffold()
            }
        }
    }
}

enum class ScreenID {
    PROPERTIES,
    BILLS
}

data class NavigationComponent(
    val title: String,
    val iconFilled: ImageVector,
    val iconOutline: ImageVector,
    val screenID: ScreenID

) {
    @Composable
    fun iconStyled(selectedScreenID: ScreenID) {
        if (selectedScreenID == screenID)
            Icon(iconFilled, contentDescription = title)
        else
            Icon(iconOutline, contentDescription = title)

    }
}

val navigationList = listOf(
    NavigationComponent("Properties", Icons.Filled.HolidayVillage, Icons.Outlined.Home, ScreenID.PROPERTIES),
    NavigationComponent("Bills", Icons.Filled.Description, Icons.Outlined.Description, ScreenID.BILLS)
)


@Composable
fun NavigationComponents(
    selectedScreenID: ScreenID,
    updateSelected: (screenID: ScreenID, newTitle: String) -> Unit
) {
    NavigationBar {
        navigationList.forEach { navigation ->
            NavigationBarItem(
                label = { Text(navigation.title) },
                icon = { navigation.iconStyled(selectedScreenID) },
                selected = (selectedScreenID == navigation.screenID),
                onClick = { updateSelected(navigation.screenID, navigation.title) }
            )
        }

    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NavigationScaffold() {
    var selectedScreenID by remember { mutableStateOf(ScreenID.PROPERTIES) }
    var title by remember { mutableStateOf("Properties") }
    var showBackButton by remember { mutableStateOf(false) }
    var onBackPressed: (() -> Unit)? by remember { mutableStateOf(null) }
    fun updateSelectedID(id: ScreenID, newTitle: String) {
        selectedScreenID = id
        title = newTitle
        showBackButton = false
        onBackPressed = null
    }
    fun updateTopBar(newTitle: String, showBack: Boolean, backHandler: (() -> Unit)?) {
        title = newTitle
        showBackButton = showBack
        onBackPressed = backHandler
    }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title) },
                navigationIcon = {
                    if (showBackButton) {
                        IconButton(onClick = { onBackPressed?.invoke() }) {
                            Icon(Icons.Filled.ArrowBackIosNew, contentDescription = "Back")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        },
        bottomBar = {
            NavigationComponents(
                selectedScreenID,
                updateSelected = ::updateSelectedID
            )
        },
        modifier = Modifier.fillMaxSize(),
    ) { innerPadding ->
        when (selectedScreenID) {
            ScreenID.PROPERTIES -> PropertiesScreen(
                innerPadding = innerPadding,
                onTopBarChange = ::updateTopBar,
                onBackToScreen = ::updateSelectedID,
            )
            ScreenID.BILLS -> BillsScreen(innerPadding)
        }
    }
}
